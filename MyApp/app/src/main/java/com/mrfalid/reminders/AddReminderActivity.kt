package com.mrfalid.reminders

import android.app.AlarmManager
import android.app.DatePickerDialog
import android.app.PendingIntent
import android.app.TimePickerDialog
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class AddReminderActivity : AppCompatActivity() {
    private lateinit var db: DatabaseHelper
    private var urgency = 0
    private val selected = Calendar.getInstance()
    private lateinit var btnGreen: MaterialButton
    private lateinit var btnYellow: MaterialButton
    private lateinit var btnRed: MaterialButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_reminder)
        db = DatabaseHelper(this)

        val etTitle = findViewById<TextInputEditText>(R.id.etTitle)
        val tvDate = findViewById<TextView>(R.id.tvDate)
        btnGreen = findViewById(R.id.btnGreen)
        btnYellow = findViewById(R.id.btnYellow)
        btnRed = findViewById(R.id.btnRed)
        updateUrgencyButtons()

        findViewById<MaterialButton>(R.id.btnPickDate).setOnClickListener {
            DatePickerDialog(this, { _, y, m, d ->
                selected.set(Calendar.YEAR, y); selected.set(Calendar.MONTH, m); selected.set(Calendar.DAY_OF_MONTH, d)
                TimePickerDialog(this, { _, h, min ->
                    selected.set(Calendar.HOUR_OF_DAY, h); selected.set(Calendar.MINUTE, min); selected.set(Calendar.SECOND, 0)
                    tvDate.text = "Дата: " + SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(selected.time)
                }, selected.get(Calendar.HOUR_OF_DAY), selected.get(Calendar.MINUTE), true).show()
            }, selected.get(Calendar.YEAR), selected.get(Calendar.MONTH), selected.get(Calendar.DAY_OF_MONTH)).show()
        }

        btnGreen.setOnClickListener { urgency = 0; updateUrgencyButtons() }
        btnYellow.setOnClickListener { urgency = 1; updateUrgencyButtons() }
        btnRed.setOnClickListener { urgency = 2; updateUrgencyButtons() }

        findViewById<MaterialButton>(R.id.btnSave).setOnClickListener {
            val title = etTitle.text?.toString()?.trim() ?: ""
            if (title.isEmpty()) { Toast.makeText(this, "Введи текст", Toast.LENGTH_SHORT).show(); return@setOnClickListener }
            val id = db.addReminder(getSharedPreferences("app", MODE_PRIVATE).getString("email", "") ?: "", title, selected.timeInMillis, urgency)
            scheduleAlarm(id.toInt(), title, selected.timeInMillis)
            finish()
        }
    }

    private fun updateUrgencyButtons() {
        btnGreen.alpha = if (urgency == 0) 1f else 0.4f
        btnYellow.alpha = if (urgency == 1) 1f else 0.4f
        btnRed.alpha = if (urgency == 2) 1f else 0.4f
    }

    private fun scheduleAlarm(id: Int, title: String, time: Long) {
        val am = getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pi = PendingIntent.getBroadcast(this, id, Intent(this, NotificationReceiver::class.java).apply { putExtra("title", title); putExtra("id", id) }, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        if (Build.VERSION.SDK_INT >= 31 && !am.canScheduleExactAlarms()) am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, time, pi)
        else am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, time, pi)
    }
}
