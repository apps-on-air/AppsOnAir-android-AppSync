package com.appsonair.appsync.services

import android.app.Activity
import android.app.Application
import android.content.Intent
import android.os.Bundle
import com.appsonair.appsync.activities.AppUpdateActivity
import com.appsonair.appsync.activities.MaintenanceActivity

/**
 * Keeps the forced update / maintenance screen in front of the host app.
 *
 * The screens are started once, when a sync response arrives. A host launcher activity with
 * launchMode="singleTask" clears every activity above it when the app is reopened from the
 * launcher or a notification, which would remove the screen and leave the app usable.
 * Whenever a host activity resumes while a blocking screen is required, start it again.
 */
internal object BlockingScreenGuard : Application.ActivityLifecycleCallbacks {

    private class Target(val activityClass: Class<out Activity>, val response: String)

    @Volatile
    private var target: Target? = null

    // Only touched on the main thread (sync() runs on the main looper).
    private var installed = false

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
    }

    override fun onActivityResumed(activity: Activity) {
        val current = target ?: return
        if (activity is AppUpdateActivity || activity is MaintenanceActivity) return
        if (activity.isFinishing) return
        // Started from the resumed activity, so it lands on top of the host's current task.
        activity.startActivity(
            Intent(activity, current.activityClass).putExtra("res", current.response)
        )
    }

    override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {}
    override fun onActivityStarted(activity: Activity) {}
    override fun onActivityPaused(activity: Activity) {}
    override fun onActivityStopped(activity: Activity) {}
    override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {}
    override fun onActivityDestroyed(activity: Activity) {}
}
