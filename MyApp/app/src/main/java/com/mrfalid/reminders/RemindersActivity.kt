package com.mrfalid.reminders

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton

class RemindersActivity : AppCompatActivity() {
    companion object { const val CHANNEL_ID = "reminders_channel" }
    private lateinit var db: DatabaseHelper
    private lateinit var adapter: ReminderAdapter
    private var email: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_reminders)
        db = DatabaseHelper(this)
        email = getSharedPreferences("app", MODE_PRIVATE).getString("email", "") ?: ""

        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1)
        }
        createChannel()
        findViewById<TextView>(R.id.tvUser).text = "by MrFalid · $email"

        val rv = findViewById<RecyclerView>(R.id.recyclerView)
        rv.layoutManager = LinearLayoutManager(this)
        adapter = ReminderAdapter(db.getReminders(email)) { db.deleteReminder(it.id); refresh() }
        rv.adapter = adapter

        findViewById<MaterialButton>(R.id.btnAdd).setOnClickListener { startActivity(Intent(this, AddReminderActivity::class.java)) }
        findViewById<MaterialButton>(R.id.btnLogout).setOnClickListener {
            getSharedPreferences("app", MODE_PRIVATE).edit().clear().apply()
            val i = Intent(this, MainActivity::class.java); i.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK; startActivity(i)
        }
    }
    override fun onResume() { super.onResume(); if (::adapter.isInitialized) refresh() }
    private fun refresh() { adapter.update(db.getReminders(email)) }
    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            getSystemService(NotificationManager::class.java).createNotificationChannel(NotificationChannel(CHANNEL_ID, "Напоминания", NotificationManager.IMPORTANCE_HIGH))
        }
    }
}
