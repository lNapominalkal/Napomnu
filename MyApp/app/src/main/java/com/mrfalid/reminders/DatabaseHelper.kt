package com.mrfalid.reminders

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, "mrfalid.db", null, 1) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE users (email TEXT PRIMARY KEY, password TEXT)")
        db.execSQL("CREATE TABLE reminders (id INTEGER PRIMARY KEY AUTOINCREMENT, email TEXT, title TEXT, time INTEGER, urgency INTEGER)")
    }
    override fun onUpgrade(db: SQLiteDatabase, o: Int, n: Int) {
        db.execSQL("DROP TABLE IF EXISTS users"); db.execSQL("DROP TABLE IF EXISTS reminders"); onCreate(db)
    }

    fun register(email: String, pass: String): Boolean {
        val v = ContentValues().apply { put("email", email); put("password", pass) }
        return writableDatabase.insertWithOnConflict("users", null, v, SQLiteDatabase.CONFLICT_IGNORE) != -1L
    }
    fun login(email: String, pass: String): Boolean {
        val c = readableDatabase.rawQuery("SELECT 1 FROM users WHERE email=? AND password=?", arrayOf(email, pass))
        val ok = c.count > 0; c.close(); return ok
    }
    fun userExists(email: String): Boolean {
        val c = readableDatabase.rawQuery("SELECT 1 FROM users WHERE email=?", arrayOf(email))
        val ok = c.count > 0; c.close(); return ok
    }
    fun addReminder(email: String, title: String, time: Long, urgency: Int): Long {
        val v = ContentValues().apply { put("email", email); put("title", title); put("time", time); put("urgency", urgency) }
        return writableDatabase.insert("reminders", null, v)
    }
    fun getReminders(email: String): List<Reminder> {
        val list = mutableListOf<Reminder>()
        val c = readableDatabase.rawQuery("SELECT id, title, time, urgency FROM reminders WHERE email=? ORDER BY time ASC", arrayOf(email))
        while (c.moveToNext()) list.add(Reminder(c.getLong(0), c.getString(1), c.getLong(2), c.getInt(3)))
        c.close(); return list
    }
    fun deleteReminder(id: Long) { writableDatabase.delete("reminders", "id=?", arrayOf(id.toString())) }
}
