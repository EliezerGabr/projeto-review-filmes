package com.example.cinearquivo

import android.database.sqlite.SQLiteConstraintException
import android.database.sqlite.SQLiteException
import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.lifecycleScope
import androidx.room.withTransaction
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

class RegisterActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        setTheme(R.style.Theme_CineArquivo_Diary)
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)
        setupAuthScreen(this)

        val nameInput = findViewById<TextInputEditText>(R.id.nameInput)
        val emailInput = findViewById<TextInputEditText>(R.id.emailInput)
        val passwordInput = findViewById<TextInputEditText>(R.id.passwordInput)
        val confirmInput = findViewById<TextInputEditText>(R.id.confirmPasswordInput)
        val nameLayout = findViewById<TextInputLayout>(R.id.nameLayout)
        val emailLayout = findViewById<TextInputLayout>(R.id.emailLayout)
        val passwordLayout = findViewById<TextInputLayout>(R.id.passwordLayout)
        val confirmLayout = findViewById<TextInputLayout>(R.id.confirmPasswordLayout)
        val registerButton = findViewById<MaterialButton>(R.id.registerButton)
        val backButton = findViewById<View>(R.id.backButton)
        nameInput.doAfterTextChanged { nameLayout.error = null }
        emailInput.doAfterTextChanged { emailLayout.error = null }
        passwordInput.doAfterTextChanged { passwordLayout.error = null }
        confirmInput.doAfterTextChanged { confirmLayout.error = null }
        backButton.setOnClickListener { finish() }

        registerButton.setOnClickListener {
            val name = nameInput.text?.toString()?.trim().orEmpty()
            val email = emailInput.text?.toString()?.trim()?.lowercase(Locale.ROOT).orEmpty()
            val password = passwordInput.text?.toString().orEmpty()
            val confirmation = confirmInput.text?.toString().orEmpty()
            nameLayout.error = null
            emailLayout.error = null
            passwordLayout.error = null
            confirmLayout.error = null
            when {
                name.length < 2 -> { nameLayout.error = getString(R.string.auth_name_error); nameInput.requestFocus(); return@setOnClickListener }
                !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> { emailLayout.error = getString(R.string.auth_email_error); emailInput.requestFocus(); return@setOnClickListener }
                password.length < 8 -> { passwordLayout.error = getString(R.string.auth_password_error); passwordInput.requestFocus(); return@setOnClickListener }
                password != confirmation -> { confirmLayout.error = getString(R.string.auth_confirmation_error); confirmInput.requestFocus(); return@setOnClickListener }
            }
            registerButton.isEnabled = false
            backButton.isEnabled = false
            registerButton.setText(R.string.auth_creating_account)
            lifecycleScope.launch {
                try {
                    val database = AppDatabase.get(applicationContext)
                    if (database.userDao().getByEmail(email) != null) {
                        emailLayout.error = getString(R.string.auth_email_exists)
                        return@launch
                    }
                    val salt = PasswordHasher.createSalt()
                    val hash = withContext(Dispatchers.Default) { PasswordHasher.hash(password, salt) }
                    val user = User(name = name, email = email, passwordHash = hash, passwordSalt = salt)
                    val userId = database.withTransaction {
                        val firstUser = database.userDao().count() == 0
                        val id = database.userDao().insert(user).toInt()
                        // Os registros anteriores ao cadastro pertencem ao primeiro usuario.
                        if (firstUser) database.movieDao().assignLegacyMovies(id)
                        id
                    }
                    Toast.makeText(this@RegisterActivity, R.string.auth_account_created, Toast.LENGTH_SHORT).show()
                    AuthSession(this@RegisterActivity).signIn(this@RegisterActivity, user.copy(id = userId))
                } catch (_: SQLiteConstraintException) {
                    emailLayout.error = getString(R.string.auth_email_exists)
                } catch (_: SQLiteException) {
                    Toast.makeText(this@RegisterActivity, R.string.auth_database_error, Toast.LENGTH_LONG).show()
                } finally {
                    registerButton.isEnabled = true
                    backButton.isEnabled = true
                    registerButton.setText(R.string.auth_create_account)
                }
            }
        }
    }
}
