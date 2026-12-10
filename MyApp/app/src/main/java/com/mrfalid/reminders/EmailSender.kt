package com.mrfalid.reminders

import android.os.Handler
import android.os.Looper
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.IOException

object EmailSender {
    // ==========================================
    // ТВОИ КЛЮЧИ ИЗ EMAILJS
    // ==========================================
    private const val SERVICE_ID = "service_c6xbflt"
    private const val TEMPLATE_ID = "template_5f7ldja"
    private const val PUBLIC_KEY = "G2I6mkduNljkWzFjA"
    // ==========================================

    private val uiHandler = Handler(Looper.getMainLooper())

    fun sendCode(toEmail: String, code: String, callback: (Boolean, String?) -> Unit) {
        val client = OkHttpClient()
        val json = JSONObject().apply {
            put("service_id", SERVICE_ID)
            put("template_id", TEMPLATE_ID)
            put("user_id", PUBLIC_KEY)

            // В твоем шаблоне EmailJS в поле "Кому" стоит {{email}},
            // поэтому мы передаем переменную email. И код {{otp_code}}
            put("template_params", JSONObject().apply {
                put("email", toEmail)
                put("otp_code", code)
            })
        }

        val request = Request.Builder()
            .url("https://api.emailjs.com/api/v1.0/email/send")
            .addHeader("Content-Type", "application/json")
            .post(json.toString().toRequestBody("application/json".toMediaType()))
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                uiHandler.post { callback(false, e.message ?: "Ошибка сети") }
            }
            override fun onResponse(call: Call, response: Response) {
                response.use {
                    if (it.isSuccessful) {
                        uiHandler.post { callback(true, null) }
                    } else {
                        val errorBody = it.body?.string() ?: "Unknown error"
                        uiHandler.post { callback(false, "HTTP ${it.code}: $errorBody") }
                    }
                }
            }
        })
    }
}
