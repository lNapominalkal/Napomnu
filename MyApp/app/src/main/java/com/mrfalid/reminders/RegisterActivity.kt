package com.mrfalid.reminders

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText

class RegisterActivity : AppCompatActivity() {
    private lateinit var db: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)
        db = DatabaseHelper(this)

        val etEmail = findViewById<TextInputEditText>(R.id.etEmail)
        val etPassword = findViewById<TextInputEditText>(R.id.etPassword)
        val etPassword2 = findViewById<TextInputEditText>(R.id.etPassword2)

        findViewById<MaterialButton>(R.id.btnCreate).setOnClickListener {
            val email = etEmail.text?.toString()?.trim() ?: ""
            val p1 = etPassword.text?.toString() ?: ""
            val p2 = etPassword2.text?.toString() ?: ""

            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) { Toast.makeText(this, "Неверный email", Toast.LENGTH_SHORT).show() }
            else if (p1.length < 6) { Toast.makeText(this, "Пароль от 6 символов", Toast.LENGTH_SHORT).show() }
            else if (p1 != p2) { Toast.makeText(this, "Пароли не совпадают", Toast.LENGTH_SHORT).show() }
            else if (db.userExists(email)) { Toast.makeText(this, "Уже есть такой аккаунт", Toast.LENGTH_SHORT).show() }
            else if (db.register(email, p1)) { sendCodeAndVerify(email) }
        }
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
