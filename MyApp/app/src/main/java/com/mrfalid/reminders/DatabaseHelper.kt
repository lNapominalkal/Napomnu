package com.mrfalid.reminders

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, "mrfalid_v2.db", null, 1) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE reminders (id INTEGER PRIMARY KEY AUTOINCREMENT, title TEXT, time INTEGER, urgency INTEGER)")
    }
    override fun onUpgrade(db: SQLiteDatabase, o: Int, n: Int) {
        db.execSQL("DROP TABLE IF EXISTS reminders"); onCreate(db)
    }

    fun addReminder(title: String, time: Long, urgency: Int): Long {
        val v = ContentValues().apply { put("title", title); put("time", time); put("urgency", urgency) }
        return writableDatabase.insert("reminders", null, v)
    }

    fun getReminders(): List<Reminder> {
        val list = mutableListOf<Reminder>()
        val c = readableDatabase.rawQuery("SELECT id, title, time, urgency FROM reminders ORDER BY time ASC", null)
        while (c.moveToNext()) list.add(Reminder(c.getLong(0), c.getString(1), c.getLong(2), c.getInt(3)))
        c.close(); return list
    }

    fun deleteReminder(id: Long) { writableDatabase.delete("reminders", "id=?", arrayOf(id.toString())) }
}
