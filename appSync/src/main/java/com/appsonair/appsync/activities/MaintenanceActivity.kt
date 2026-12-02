package com.appsonair.appsync.activities

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import com.appsonair.appsync.R
import com.appsonair.appsync.services.DownloadImageTask
import org.json.JSONObject

class MaintenanceActivity : AppCompatActivity() {
    private lateinit var callback: OnBackPressedCallback
    private var imageTask: DownloadImageTask? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Close quietly if started without maintenance data (e.g. launched directly by the system).
        val data = intent.getStringExtra("res")
        if (data.isNullOrEmpty()) {
            finish()
            return
        }
        setContentView(R.layout.activity_maintenance)
        try {
            val jsonObject = JSONObject(data)
            val isMaintenance = jsonObject.getBoolean("isMaintenance")
            if (isMaintenance) {
                val linearLayout = findViewById<LinearLayout>(R.id.ll_root)
                val imgIcon = findViewById<ImageView>(R.id.img_icon)
                val txtTitleMaintain = findViewById<TextView>(R.id.txt_title_maintain)
                val txtDesMaintain = findViewById<TextView>(R.id.txt_des_maintain)

                val maintenanceData = jsonObject.getJSONObject("maintenanceData")
                if (maintenanceData.toString() != "{}") {
                    val title = maintenanceData.optString("title", "")
                    val description = maintenanceData.optString("description", "")
                    val image = maintenanceData.optString("image", "")
                    val textColorCode = maintenanceData.optString("textColorCode", "")
                    val backgroundColorCode = maintenanceData.optString("backgroundColorCode", "")

                    if (backgroundColorCode.isNotEmpty()) {
                        linearLayout.setBackgroundColor(
                            Color.parseColor(
                                backgroundColorCode
                            )
                        )
                    }
                    if (textColorCode.isNotEmpty()) {
                        txtTitleMaintain.setTextColor(Color.parseColor(textColorCode))
                        txtDesMaintain.setTextColor(Color.parseColor(textColorCode))
                    }
                    if (image.isNotEmpty()) {
                        imageTask = DownloadImageTask(imgIcon).also { it.execute(image) }
                    } else {
                        imgIcon.visibility = View.VISIBLE
                    }
                    if (description.isNotEmpty()) {
                        txtDesMaintain.text = description
                    }
                    if (title.isNotEmpty()) {
                        txtTitleMaintain.text = title
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        callback = object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {}
        }

        onBackPressedDispatcher.addCallback(this, callback)
    }

    // singleTop: a relaunch reuses this instance; redraw only if the maintenance data changed.
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        val data = intent.getStringExtra("res")
        if (!data.isNullOrEmpty() && data != this.intent.getStringExtra("res")) {
            setIntent(intent)
            recreate()
        }
    }

    override fun onDestroy() {
        imageTask?.cancel()
        imageTask = null
        super.onDestroy()
    }
}
