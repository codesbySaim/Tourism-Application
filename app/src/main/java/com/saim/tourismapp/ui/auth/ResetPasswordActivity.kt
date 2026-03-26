package com.saim.tourismapp.ui.auth

import android.app.ProgressDialog
import android.content.DialogInterface
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.saim.tourismapp.databinding.ActivityResetPasswordBinding
import com.saim.tourismapp.viewmodel.AuthViewModel
import kotlinx.coroutines.launch

class ResetPasswordActivity : AppCompatActivity() {

    lateinit var progressDialog: ProgressDialog
    lateinit var binding: ActivityResetPasswordBinding;

    lateinit var viewModel: AuthViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityResetPasswordBinding.inflate(layoutInflater)
        setContentView(binding.root)

        viewModel = AuthViewModel()


        progressDialog = ProgressDialog(this)
        progressDialog.setMessage("Please wait...")
        progressDialog.setCancelable(false)

//        if (FirebaseAuth.getInstance().currentUser != null) {
//            startActivity(Intent(this, MainActivity::class.java))
//            finish()
//            return
//        }

        lifecycleScope.launch {
            viewModel.failureMessage.collect {
                progressDialog.dismiss()
                if (it != null) {
                    Toast.makeText(this@ResetPasswordActivity, it, Toast.LENGTH_SHORT).show()
                }
            }
        }

        lifecycleScope.launch {
            viewModel.resetResponse.collect {
                if (progressDialog != null) progressDialog.dismiss()
                if (it != null) {
                    val builder = MaterialAlertDialogBuilder(this@ResetPasswordActivity)
                    builder.setMessage("We have sent you a link to reset your password! Please check your Inbox.")
                    builder.setCancelable(false)
                    builder.setPositiveButton(
                        "Ok",
                        DialogInterface.OnClickListener { dialogInterface, i ->
                            finish()
                        })
                    builder.show()
                }
            }
        }

        binding.signupTxt.setOnClickListener {
            finish()
        }

        binding.loginbtn.setOnClickListener {
            val email = binding.email.editText?.text.toString()

            if (!email.contains("@")) {
                Toast.makeText(this, "Invalid Email,", Toast.LENGTH_SHORT).show()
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
            viewModel.resetPassword(email)


        }


    }

}
