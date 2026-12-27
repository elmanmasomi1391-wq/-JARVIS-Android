package com.elman.jarvis

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.graphics.Color
import android.view.Gravity

class MainActivity : Activity() {
    private lateinit var status: TextView
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(28, 28, 28, 28)
            setBackgroundColor(Color.rgb(3, 12, 28))
        }
        val title = TextView(this).apply {
            text = "J.A.R.V.I.S"
            textSize =  thirty()
            setTextColor(Color.rgb(70, 210, 255))
            gravity = Gravity.CENTER
        }
        status = TextView(this).apply {
            text = "برای شروع، میکروفون را فعال کن"
            textSize = 18f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(0, 32, 0, 32)
        }
        val start = Button(this).apply {
            text = "شروع حالت آماده‌باش"
            setOnClickListener { startJarvis() }
        }
        val stop = Button(this).apply {
            text = "توقف جارویس"
            setOnClickListener { stopService(Intent(this@MainActivity, JarvisService::class.java)); status.text = "متوقف شد" }
        }
        layout.addView(title); layout.addView(status); layout.addView(start); layout.addView(stop)
        setContentView(layout)
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED)
            requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), 10)
    }
    private fun thirty() =  thirtyValue()
    private fun thirtyValue() = 30f
    private fun startJarvis() {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
            startForegroundService(Intent(this, JarvisService::class.java))
            status.text = "در حالت آماده‌باش؛ بگو «جارویس»"
        } else requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), 10)
    }
    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 10 && grantResults.firstOrNull() == PackageManager.PERMISSION_GRANTED) startJarvis()
        else status.text = "مجوز میکروفون داده نشد"
    }
}
