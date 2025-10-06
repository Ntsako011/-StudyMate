package com.example.studymate

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class TasksActivity : AppCompatActivity() {

    private lateinit var db: DatabaseReference
    private lateinit var tasksAdapter: ArrayAdapter<String>
    private val tasks = mutableListOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tasks)

        val taskInput = findViewById<EditText>(R.id.taskInput)
        val addTaskBtn = findViewById<Button>(R.id.addTaskBtn)
        val openSettingsBtn = findViewById<Button>(R.id.openSettingsBtn)
        val logoutBtn = findViewById<Button>(R.id.logoutBtn)
        val tasksList = findViewById<ListView>(R.id.tasksList)

        tasksAdapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, tasks)
        tasksList.adapter = tasksAdapter

        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: ""
        db = FirebaseDatabase.getInstance().getReference("users").child(uid).child("tasks")

        // 🔹 Show current tasks from Firebase
        db.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                tasks.clear()
                for (taskSnap in snapshot.children) {
                    val task = taskSnap.getValue(String::class.java)
                    task?.let { tasks.add(it) }
                }
                tasksAdapter.notifyDataSetChanged()
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@TasksActivity, "Failed to load tasks", Toast.LENGTH_SHORT).show()
            }
        })

        // 🔹 Add new task
        addTaskBtn.setOnClickListener {
            val text = taskInput.text.toString().trim()
            if (text.isNotEmpty()) {
                db.push().setValue(text).addOnSuccessListener {
                    Toast.makeText(this, "Task added!", Toast.LENGTH_SHORT).show()
                    taskInput.text.clear()
                }.addOnFailureListener {
                    Toast.makeText(this, "Failed to add task: ${it.message}", Toast.LENGTH_LONG).show()
                }
            } else {
                Toast.makeText(this, "Enter a task first", Toast.LENGTH_SHORT).show()
            }
        }

        // 🔹 Open settings
        openSettingsBtn.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        // 🔹 Logout
        logoutBtn.setOnClickListener {
            FirebaseAuth.getInstance().signOut()
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }
    }
}