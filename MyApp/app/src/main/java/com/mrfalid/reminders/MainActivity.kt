package com.mrfalid.reminders

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton

class MainActivity : AppCompatActivity() {
    companion object { const val CHANNEL_ID = "reminders_channel" }
    private lateinit var db: DatabaseHelper
    private lateinit var adapter: ReminderAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        db = DatabaseHelper(this)

        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1)
        }
        createChannel()

        val rv = findViewById<RecyclerView>(R.id.recyclerView)
        rv.layoutManager = LinearLayoutManager(this)
        adapter = ReminderAdapter(db.getReminders()) { db.deleteReminder(it.id); refresh() }
        rv.adapter = adapter

        findViewById<MaterialButton>(R.id.btnAdd).setOnClickListener {
            startActivity(Intent(this, AddReminderActivity::class.java))
        }
    }

    override fun onResume() { super.onResume(); if (::adapter.isInitialized) refresh() }
    private fun refresh() { adapter.update(db.getReminders()) }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            getSystemService(NotificationManager::class.java).createNotificationChannel(NotificationChannel(CHANNEL_ID, "Напоминания", NotificationManager.IMPORTANCE_HIGH))
        }
    }
}
