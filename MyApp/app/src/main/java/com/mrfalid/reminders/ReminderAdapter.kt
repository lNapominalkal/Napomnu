package com.mrfalid.reminders

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ReminderAdapter(initial: List<Reminder>, private val onDelete: (Reminder) -> Unit) : RecyclerView.Adapter<ReminderAdapter.VH>() {
    private val items = mutableListOf<Reminder>().apply { addAll(initial) }
    fun update(newItems: List<Reminder>) { items.clear(); items.addAll(newItems); notifyDataSetChanged() }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        return VH(LayoutInflater.from(parent.context).inflate(R.layout.item_reminder, parent, false))
    }
    override fun onBindViewHolder(holder: VH, position: Int) {
        val r = items[position]
        holder.tvTitle.text = r.title
        holder.tvDate.text = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(Date(r.timeMillis))

        val (text, color) = when (r.urgency) {
            0 -> "🟢 Не срочно" to Color.parseColor("#00B894")
            1 -> "🟡 50/50" to Color.parseColor("#FDCB6E")
            else -> "🔴 Срочно" to Color.parseColor("#E17055")
        }
        holder.tvUrgency.text = text
        holder.tvUrgency.background = GradientDrawable().apply { cornerRadius = 30f; setColor(color) }

        holder.itemView.setOnLongClickListener {
            AlertDialog.Builder(it.context).setMessage("Удалить?").setPositiveButton("Да") { _, _ -> onDelete(r) }.setNegativeButton("Нет", null).show()
            true
        }
    }
    override fun getItemCount() = items.size
    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val tvTitle: TextView = v.findViewById(R.id.tvTitle)
        val tvDate: TextView = v.findViewById(R.id.tvDate)
        val tvUrgency: TextView = v.findViewById(R.id.tvUrgency)
    }
}
