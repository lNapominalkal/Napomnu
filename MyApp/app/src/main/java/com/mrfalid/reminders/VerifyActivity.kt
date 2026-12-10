package com.mrfalid.reminders

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText

class VerifyActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_verify)

        val email = intent.getStringExtra("email") ?: ""
        val expectedCode = intent.getStringExtra("code") ?: ""
        findViewById<TextView>(R.id.tvEmail).text = email
        val etCode = findViewById<TextInputEditText>(R.id.etCode)

        findViewById<MaterialButton>(R.id.btnVerify).setOnClickListener {
            if (etCode.text?.toString()?.trim() == expectedCode) {
                getSharedPreferences("app", MODE_PRIVATE).edit().putBoolean("logged_in", true).putString("email", email).apply()
                val i = Intent(this, RemindersActivity::class.java)
                i.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(i)
            } else { Toast.makeText(this, "Неверный код", Toast.LENGTH_SHORT).show() }
        }
    }
}
