package com.example.grocerymanagementapp

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.grocerymanagementapp.databinding.ActivityPasswordBinding
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth

class PasswordActivity : AppCompatActivity() {
    private lateinit var binding: ActivityPasswordBinding
    private lateinit var auth: FirebaseAuth
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityPasswordBinding.inflate(layoutInflater)
        setContentView(binding.root)
        auth = FirebaseAuth.getInstance()
        binding.changePasswordBtn.setOnClickListener {
            val currentPassword = binding.currentPasswordInput.text.toString()
            val newPassword = binding.newPasswordInput.text.toString()
            val confirmPassword = binding.confirmNewPasswordInput.text.toString()
            if (currentPassword.isBlank() || newPassword.isBlank() || confirmPassword.isBlank()) {
                Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (newPassword != confirmPassword) {
                Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (newPassword.length !in 6..32) {
                Toast.makeText(
                    this,
                    "Passwords must be between 6 to 32 characters",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }
            val user = auth.currentUser
            if (user == null) {
                Toast.makeText(this, "No user is signed in", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val email = user.email
            if (email == null) {
                Toast.makeText(this, "Unable to retrieve email", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val credential = EmailAuthProvider.getCredential(email, currentPassword)
            user.reauthenticate(credential)
                .addOnSuccessListener {
                    user.updatePassword(newPassword)
                        .addOnSuccessListener {
                            Toast.makeText(this, "Password updated successfully", Toast.LENGTH_SHORT
                            ).show()
                            val intent = Intent(this, MainActivity::class.java).apply {
                                flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                                        Intent.FLAG_ACTIVITY_CLEAR_TASK
                            }
                            startActivity(intent)
                        }
                        .addOnFailureListener { Toast.makeText(this, "Failed to update password", Toast.LENGTH_SHORT
                            ).show()
                        }
                }
                .addOnFailureListener {Toast.makeText(this, "Current password is incorrect", Toast.LENGTH_SHORT
                    ).show()
                }
            binding.goBackButton.setOnClickListener {
                Toast.makeText(this, "Returned Successful", Toast.LENGTH_SHORT).show()
                val intent = Intent(this, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                }
                startActivity(intent)
            }
        }
    }
}