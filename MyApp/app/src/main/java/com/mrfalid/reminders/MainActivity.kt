package com.mrfalid.reminders

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText

class MainActivity : AppCompatActivity() {
    private lateinit var db: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (getSharedPreferences("app", MODE_PRIVATE).getBoolean("logged_in", false)) {
            startActivity(Intent(this, RemindersActivity::class.java)); finish(); return
        }
        setContentView(R.layout.activity_main)
        db = DatabaseHelper(this)

        val etEmail = findViewById<TextInputEditText>(R.id.etEmail)
        val etPassword = findViewById<TextInputEditText>(R.id.etPassword)

        findViewById<MaterialButton>(R.id.btnLogin).setOnClickListener {
            val email = etEmail.text?.toString()?.trim() ?: ""
            val pass = etPassword.text?.toString() ?: ""
            if (email.isEmpty() || pass.isEmpty()) { Toast.makeText(this, "Заполни поля", Toast.LENGTH_SHORT).show() }
            else if (!db.login(email, pass)) { Toast.makeText(this, "Неверный email или пароль", Toast.LENGTH_SHORT).show() }
            else { sendCodeAndVerify(email) }
        }
        findViewById<MaterialButton>(R.id.btnRegister).setOnClickListener { startActivity(Intent(this, RegisterActivity::class.java)) }
    }

    private fun sendCodeAndVerify(email: String) {
        val code = (100000..999999).random().toString()
        val progress = AlertDialog.Builder(this).setMessage("Отправляем код...").setCancelable(false).show()

        EmailSender.sendCode(email, code) { ok, err ->
            progress.dismiss()
            if (ok) {
                AlertDialog.Builder(this)
                    .setTitle("Код отправлен 📧")
                    .setMessage("Проверь почту $email (и папку Спам)")
                    .setPositiveButton("Ввести код") { _, _ ->
                        val i = Intent(this, VerifyActivity::class.java)
                        i.putExtra("email", email); i.putExtra("code", code); startActivity(i)
                    }.show()
            } else { Toast.makeText(this, "Ошибка: $err", Toast.LENGTH_LONG).show() }
        }
    }
}
