package com.pinkpay.server

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {

    private lateinit var statusText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.parseColor("#FFF0F5")) // হালকা গোলাপি ব্যাকগ্রাউন্ড
            setPadding(48, 48, 48, 48)
        }

        val title = TextView(this).apply {
            text = "PinkPay Auto Server"
            textSize = 26f
            setTextColor(Color.parseColor("#D81B60")) // গাঢ় গোলাপি
            gravity = Gravity.CENTER
        }

        statusText = TextView(this).apply {
            text = "সার্ভার স্ট্যাটাস: SMS পারমিশন চেক করা হচ্ছে..."
            textSize = 16f
            setTextColor(Color.DKGRAY)
            gravity = Gravity.CENTER
            setPadding(0, 32, 0, 48)
        }

        val permBtn = Button(this).apply {
            text = "SMS পারমিশন চালু করুন"
            setBackgroundColor(Color.parseColor("#E91E63"))
            setTextColor(Color.WHITE)
            setOnClickListener { checkAndRequestSmsPermission() }
        }

        layout.addView(title)
        layout.addView(statusText)
        layout.addView(permBtn)
        setContentView(layout)

        checkAndRequestSmsPermission()
    }

    private fun checkAndRequestSmsPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECEIVE_SMS) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.RECEIVE_SMS, Manifest.permission.READ_SMS), 101)
        } else {
            statusText.text = "✅ সার্ভার লাইভ এবং সক্রিয়!\nবিকাশ বা নগদ SMS এলেই অটোমেটিক পেমেন্ট অ্যাপ্রুভ হবে।"
            statusText.setTextColor(Color.parseColor("#2E7D32"))
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 101 && grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            statusText.text = "✅ সার্ভার লাইভ এবং সক্রিয়!\nবিকাশ বা নগদ SMS এলেই অটোমেটিক পেমেন্ট অ্যাপ্রুভ হবে।"
            statusText.setTextColor(Color.parseColor("#2E7D32"))
            Toast.makeText(this, "সার্ভার চালু হয়েছে!", Toast.LENGTH_SHORT).show()
        }
    }
}
