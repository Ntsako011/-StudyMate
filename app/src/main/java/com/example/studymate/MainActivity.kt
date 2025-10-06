package com.example.studymate

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class MainActivity : AppCompatActivity() {
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        auth = FirebaseAuth.getInstance()

        val emailField = findViewById<EditText>(R.id.emailInput)
        val passwordField = findViewById<EditText>(R.id.passwordInput)
        val registerBtn = findViewById<Button>(R.id.registerBtn)
        val loginBtn = findViewById<Button>(R.id.loginBtn)

        // 🔹 Register new user
        registerBtn.setOnClickListener {
            val email = emailField.text.toString().trim()
            val pw = passwordField.text.toString().trim()

            if (email.isEmpty() || pw.isEmpty()) {
                Toast.makeText(this, "Please fill in both fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Firebase requires minimum 6‑character passwords
            if (pw.length < 6) {
                Toast.makeText(this, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            auth.createUserWithEmailAndPassword(email, pw).addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    // Save user record in DB
                    val id = auth.currentUser?.uid ?: ""
                    val db = FirebaseDatabase.getInstance().getReference("users")
                    db.child(id).child("email").setValue(email)
                    Toast.makeText(this, "Registered Successfully!", Toast.LENGTH_SHORT).show()

                    startActivity(Intent(this, TasksActivity::class.java))
                    finish()
                } else {
                    val msg = task.exception?.message ?: "Registration failed"
                    Toast.makeText(this, msg, Toast.LENGTH_LONG).show()
                }
            }
        }

        // 🔹 Login existing user
        loginBtn.setOnClickListener {
            val email = emailField.text.toString().trim()
            val pw = passwordField.text.toString().trim()

            if (email.isEmpty() || pw.isEmpty()) {
                Toast.makeText(this, "Please fill in both fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            auth.signInWithEmailAndPassword(email, pw).addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    Toast.makeText(this, "Login Successful!", Toast.LENGTH_SHORT).show()
                    // Go to your Tasks page
                    startActivity(Intent(this, TasksActivity::class.java))
                    finish()
                } else {
                    val msg = task.exception?.message ?: "Login failed"
                    Toast.makeText(this, msg, Toast.LENGTH_LONG).show()
                }
            }
        }

        // 🔹 Auto login if a user is already signed in
        val currentUser = auth.currentUser
        if (currentUser != null) {
            startActivity(Intent(this, TasksActivity::class.java))
            finish()
        }
    }
}