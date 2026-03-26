package com.saim.tourismapp.ui.auth

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.saim.tourismapp.databinding.ActivityForgotPasswordBinding
import com.saim.tourismapp.viewmodel.AuthViewModel
import kotlinx.coroutines.launch

class ForgotPasswordActivity : AppCompatActivity() {

    private lateinit var binding: ActivityForgotPasswordBinding
    private lateinit var authViewModel: AuthViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize binding
        binding = ActivityForgotPasswordBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Initialize ViewModel
        authViewModel = ViewModelProvider(this).get(AuthViewModel::class.java)

        // Handle reset password button click
        binding.btnResetPassword.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()

            if (email.isEmpty()) {
                Toast.makeText(this, "Please enter your email", Toast.LENGTH_SHORT).show()
            } else {
                resetPassword(email)
            }
        }


        lifecycleScope.launch {
            authViewModel.resetResponse.collect { response ->
                if(response == true){
                    Toast.makeText(this@ForgotPasswordActivity, "Reset Email had been sent.", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun resetPassword(email: String) {
        authViewModel.resetPassword(email)
    }
}

