package com.example.cinearquivo

import android.content.Intent
import android.database.sqlite.SQLiteException
import android.os.Bundle
import android.util.Patterns
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

class LoginActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        setTheme(R.style.Theme_CineArquivo_Diary)
        super.onCreate(savedInstanceState)
        if (AuthSession(this).userId != 0) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }
        setContentView(R.layout.activity_login)
        setupAuthScreen(this)

        val emailInput = findViewById<TextInputEditText>(R.id.emailInput)
        val passwordInput = findViewById<TextInputEditText>(R.id.passwordInput)
        val emailLayout = findViewById<TextInputLayout>(R.id.emailLayout)
        val passwordLayout = findViewById<TextInputLayout>(R.id.passwordLayout)
        val loginButton = findViewById<MaterialButton>(R.id.loginButton)
        val createAccountButton = findViewById<MaterialButton>(R.id.createAccountButton)
        emailInput.doAfterTextChanged {
            emailLayout.error = null
            passwordLayout.error = null
        }
        passwordInput.doAfterTextChanged { passwordLayout.error = null }

        createAccountButton.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
        loginButton.setOnClickListener {
            val email = emailInput.text?.toString()?.trim()?.lowercase(Locale.ROOT).orEmpty()
            val password = passwordInput.text?.toString().orEmpty()
            emailLayout.error = null
            passwordLayout.error = null
            when {
                !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> {
                    emailLayout.error = getString(R.string.auth_email_error)
                    emailInput.requestFocus()
                    return@setOnClickListener
                }
                password.isEmpty() -> {
                    passwordLayout.error = getString(R.string.auth_password_required)
                    passwordInput.requestFocus()
                    return@setOnClickListener
                }
            }
            loginButton.isEnabled = false
            createAccountButton.isEnabled = false
            loginButton.setText(R.string.auth_signing_in)
            lifecycleScope.launch {
                try {
                    val user = AppDatabase.get(applicationContext).userDao().getByEmail(email)
                    val valid = user != null && withContext(Dispatchers.Default) {
                        PasswordHasher.matches(password, user)
                    }
                    if (valid) {
                        AuthSession(this@LoginActivity).signIn(this@LoginActivity, user)
                    } else {
                        passwordLayout.error = getString(R.string.auth_wrong_credentials)
                    }
                } catch (_: SQLiteException) {
                    Toast.makeText(this@LoginActivity, R.string.auth_database_error, Toast.LENGTH_LONG).show()
                } finally {
                    loginButton.isEnabled = true
                    createAccountButton.isEnabled = true
                    loginButton.setText(R.string.auth_sign_in)
                }
            }
        }
    }
}
