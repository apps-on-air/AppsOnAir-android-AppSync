package com.appsonair.appsync.services

import android.app.Activity
import android.app.Application
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import com.appsonair.appsync.activities.AppUpdateActivity
import com.appsonair.appsync.activities.MaintenanceActivity
import java.lang.ref.WeakReference

/**
 * Shows the update / maintenance screen inside the host app's own task and keeps a blocking
 * screen in front of the host app.
 *
 * - The screen is started from the host's resumed activity without FLAG_ACTIVITY_NEW_TASK, so it
 *   joins whatever task the host uses. A NEW_TASK launch opens a second task (and a second
 *   Recents entry) when the host's task affinity differs from the package name, e.g. Flutter's
 *   default android:taskAffinity="".
 * - A host launcher activity with launchMode="singleTask" clears every activity above it when the
 *   app is reopened, which would remove the screen. Whenever a host activity resumes while a
 *   blocking screen is required, start it again.
 */
internal object BlockingScreenGuard : Application.ActivityLifecycleCallbacks {

    private class Target(val activityClass: Class<out Activity>, val response: String)

    private val mainHandler = Handler(Looper.getMainLooper())

    // Blocking screen that must stay in front; written from the network thread.
    @Volatile
    private var target: Target? = null

    // The fields below are only touched on the main thread.
    private var installed = false
    private var resumed: WeakReference<Activity>? = null
    private var seenResume = false
    // One-shot screen (optional update) waiting for a host activity to resume.
    private var pending: Target? = null

    fun install(application: Application) {
        if (installed) return
        application.registerActivityLifecycleCallbacks(this)
        installed = true
    }

    fun require(activityClass: Class<out Activity>, response: String) {
        target = Target(activityClass, response)
    }

    fun clear() {
        target = null
        mainHandler.post { pending = null }
    }

    /** Shows [activityClass] once, in the task of the host's resumed activity. */
    fun show(context: Context, activityClass: Class<out Activity>, response: String) {
        mainHandler.post {
            val host = resumed?.get()?.takeUnless { it.isFinishing || it.isDestroyed }
            when {
                host != null -> host.startActivity(intentFor(host, activityClass, response))
                // Between activities: show it when the next host activity resumes.
                installed && seenResume -> pending = Target(activityClass, response)
                // Current activity unknown (guard registered late): fall back to a new-task launch.
                else -> context.startActivity(
                    intentFor(context, activityClass, response).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                )
            }
        }
    }

    private fun intentFor(context: Context, activityClass: Class<out Activity>, response: String) =
        Intent(context, activityClass).putExtra("res", response)

    override fun onActivityResumed(activity: Activity) {
        resumed = WeakReference(activity)
        seenResume = true
        if (activity is AppUpdateActivity || activity is MaintenanceActivity) {
            pending = null
            return
        }
        if (activity.isFinishing) return
        val next = target ?: pending ?: return
        pending = null
        // Started from the resumed activity, so it lands on top of the host's current task.
        activity.startActivity(intentFor(activity, next.activityClass, next.response))
    }

    override fun onActivityPaused(activity: Activity) {
        if (resumed?.get() === activity) resumed = null
    }

    override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {}
    override fun onActivityStarted(activity: Activity) {}
    override fun onActivityStopped(activity: Activity) {}
    override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {}
    override fun onActivityDestroyed(activity: Activity) {}
}
