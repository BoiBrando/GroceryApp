package com.example.grocerymanagementapp

import android.content.ContentValues.TAG
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.grocerymanagementapp.databinding.ActivitySignupBinding
import com.google.firebase.auth.FirebaseAuth

class SignupActivity : AppCompatActivity() {
    private lateinit var binding: ActivitySignupBinding
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivitySignupBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()

        binding.continueBtn.setOnClickListener {
            val inputEmail = binding.email.text.toString().trim()
            val inputPassword = binding.password.text.toString().trim()
            if(inputEmail.isEmpty())
                Toast.makeText(baseContext, "Authentication Failed: Email Too Short", Toast.LENGTH_LONG).show()
            else if(inputEmail.length > 64)
                Toast.makeText(baseContext, "Authentication Failed: Email Too Long", Toast.LENGTH_LONG).show()
            else if(!android.util.Patterns.EMAIL_ADDRESS.matcher(inputEmail).matches())
                Toast.makeText(baseContext, "Authentication Failed: Email Not Valid", Toast.LENGTH_LONG).show()
            else if(inputPassword.isEmpty() || inputPassword.length < 6)
                Toast.makeText(baseContext, "Authentication Failed: Password Too Short", Toast.LENGTH_LONG).show()
            else if(inputPassword.length > 32)
                Toast.makeText(baseContext, "Authentication Failed: Password Too Long", Toast.LENGTH_LONG).show()
            else {
                auth.createUserWithEmailAndPassword(
                    binding.email.getText().toString().trim(), binding.password.getText()
                        .toString().trim()
                )
                    .addOnCompleteListener(this) { task ->
                        if (task.isSuccessful) {
                            // Sign in success, update UI with the signed-in user's information
                            Log.d(TAG, "createUserWithEmail:success")
                            val user = auth.currentUser
                            val intent = Intent(this, MainActivity::class.java)
                            startActivity(intent)
                        } else {
                            // If sign in fails, display a message to the user.
                            Log.w(TAG, "createUserWithEmail:failure", task.exception)
                            Toast.makeText(baseContext, "Authentication failed: Internet Failure", Toast.LENGTH_LONG,).show()
                        }
                    }
            }
        }
        binding.move.setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
        }
    }


    public override fun onStart() {
        super.onStart()
        val currentUser = auth.currentUser
        if (currentUser != null) {
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
        }
    }
}