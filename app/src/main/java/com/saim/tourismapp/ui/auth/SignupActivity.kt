package com.saim.tourismapp.ui.auth

import android.app.ProgressDialog
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.saim.tourismapp.MainActivity
import com.saim.tourismapp.databinding.ActivitySignupBinding
import com.saim.tourismapp.viewmodel.AuthViewModel
import kotlinx.coroutines.launch

class SignupActivity : AppCompatActivity() {

    lateinit var progressDialog: ProgressDialog
    lateinit var binding: ActivitySignupBinding;

    lateinit var viewModel : AuthViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySignupBinding.inflate(layoutInflater)
        setContentView(binding.root)


        viewModel= AuthViewModel()
        viewModel.checkUser()

        progressDialog = ProgressDialog(this)
        progressDialog.setMessage("Please wait while we create your account...")
        progressDialog.setCancelable(false)


//        if (FirebaseAuth.getInstance().currentUser != null) {
//            startActivity(Intent(this, MainActivity::class.java))
//            finish()
//            return
//        }

        lifecycleScope.launch {
            viewModel.failureMessage.collect{
                if(progressDialog!=null)progressDialog.dismiss()
                if(it!=null){
                    Toast.makeText(this@SignupActivity,it,Toast.LENGTH_SHORT).show()
                }
            }
        }

        lifecycleScope.launch {
            viewModel.currentUser.collect{
                if(it!=null){
                    progressDialog.dismiss()
                    startActivity(Intent(this@SignupActivity, MainActivity::class.java))
                    finish()
                }
            }
        }

        binding.signupTxt.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()

        }

        binding.loginbtn.setOnClickListener {

            val email = binding.email.editText?.text.toString()
            val password = binding.password.editText?.text.toString()
            val confirmpassword = binding.confirmPassword.editText?.text.toString()
            val name = binding.name.editText?.text.toString()

            if (!email.contains("@")) {
                Toast.makeText(this, "Invalid Email", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (name.toString().trim().isEmpty()) {
                Toast.makeText(this, "Enter Name", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (password.length < 6) {
                Toast.makeText(this, "Password must be atleast 6 characters.", Toast.LENGTH_SHORT)
                    .show()
                return@setOnClickListener
            }

            if (!password.equals(confirmpassword)) {
                Toast.makeText(this, "Confirm password doesnot match with password.", Toast.LENGTH_SHORT)
                    .show()
                return@setOnClickListener
            }



//            FirebaseAuth.getInstance().signInWithEmailAndPassword(email, password)
//                .addOnCompleteListener {
//                    progressDialog.dismiss()
//                    if (it.isSuccessful) {
//
//                        Toast.makeText(this, "Login Successful", Toast.LENGTH_SHORT).show()
//                        startActivity(Intent(this, MainActivity::class.java))
//                        finish()
//                    } else {
//                        Toast.makeText(
//                            this,
//                            "Login Failed  ${it.exception?.message}",
//                            Toast.LENGTH_SHORT
//                        ).show()
//
//                    }
//                }

            progressDialog.show()

            viewModel.signUp(email,password,name)


        }



    }

}
