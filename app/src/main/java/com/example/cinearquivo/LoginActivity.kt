package com.example.cinearquivo

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.textfield.TextInputEditText

class LoginActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        val emailInput = findViewById<TextInputEditText>(R.id.emailInput)
        val passwordInput = findViewById<TextInputEditText>(R.id.passwordInput)

        findViewById<Button>(R.id.loginButton).setOnClickListener {
            val email = emailInput.text?.toString()?.trim().orEmpty()
            val password = passwordInput.text?.toString().orEmpty()
            when {
                !Patterns.EMAIL_ADDRESS.matcher(email).matches() ->
                    emailInput.error = "Digite um e-mail válido"
                password.length < 4 -> passwordInput.error = "Use pelo menos 4 caracteres"
                else -> {
                    Toast.makeText(this, "Bem-vindo(a)!", Toast.LENGTH_SHORT).show()
                    startActivity(Intent(this, MainActivity::class.java).putExtra("email", email))
                    finish()
                }
            }
        }
    }
}
