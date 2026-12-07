package com.trabalho.oscarapp.controller

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import com.trabalho.oscarapp.controller.MainActivity
import com.trabalho.oscarapp.model.Sessao

fun AppCompatActivity.irParaLogin() {
    val intent = Intent(this, MainActivity::class.java)
    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
    startActivity(intent)
    finish()
}

fun AppCompatActivity.exigirLogin(): Boolean {
    if (Sessao.logado) return true
    irParaLogin()
    return false
}
