
package com.karryon.app

import android.app.Activity
import android.os.Bundle
import android.widget.*
import android.view.Gravity
import android.view.ViewGroup
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.auth.PhoneAuthCredential
import java.util.concurrent.TimeUnit

class MainActivity : Activity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var phoneInput: EditText
    private lateinit var otpInput: EditText
    private lateinit var status: TextView
    private var verificationId: String? = null

    private val adminPhone = "+919136740714"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        auth = FirebaseAuth.getInstance()

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(35, 40, 35, 40)
            setBackgroundColor(0xFFF5F7FA.toInt())
        }

        val heading = TextView(this).apply {
            text = "KARRY-ON"
            textSize = 32f
            gravity = Gravity.CENTER
            setTextColor(0xFF1565C0.toInt())
        }

        val subtitle = TextView(this).apply {
            text = "Driver Assignment & Live Tracking"
            textSize = 16f
            gravity = Gravity.CENTER
        }

        phoneInput = EditText(this).apply {
            hint = "Mobile number with country code"
            setSingleLine()
            inputType = 3
        }

        val sendOtp = Button(this).apply {
            text = "SEND OTP"
        }

        otpInput = EditText(this).apply {
            hint = "Enter OTP"
            inputType = 2
            setSingleLine()
        }

        val verify = Button(this).apply {
            text = "VERIFY OTP"
        }

        status = TextView(this).apply {
            text = "Login as Admin or Driver"
            textSize = 16f
            gravity = Gravity.CENTER
        }

        layout.addView(heading)
        layout.addView(subtitle)
        layout.addView(phoneInput)
        layout.addView(sendOtp)
        layout.addView(otpInput)
        layout.addView(verify)
        layout.addView(status)

        setContentView(layout)

        sendOtp.setOnClickListener {
            val phone = phoneInput.text.toString().trim()

            if (!phone.matches(Regex("^\\+[1-9][0-9]{7,14}$"))) {
                status.text = "Enter valid number with country code"
            } else {
                sendVerificationCode(phone)
            }
        }

        verify.setOnClickListener {
            val otp = otpInput.text.toString().trim()
            val id = verificationId

            if (id != null && otp.length == 6) {
                val credential =
                    PhoneAuthProvider.getCredential(id, otp)
                signIn(credential)
            } else {
                status.text = "Enter the 6 digit OTP"
            }
        }
    }

    private fun sendVerificationCode(phone: String) {
        val callbacks =
            object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {

                override fun onVerificationCompleted(
                    credential: PhoneAuthCredential
                ) {
                    signIn(credential)
                }

                override fun onVerificationFailed(e: Exception) {
                    status.text = "OTP Error: ${e.message}"
                }

                override fun onCodeSent(
                    id: String,
                    token: PhoneAuthProvider.ForceResendingToken
                ) {
                    verificationId = id
                    status.text = "OTP sent successfully!"
                }
            }

        val options = PhoneAuthOptions.newBuilder(auth)
            .setPhoneNumber(phone)
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(this)
            .setCallbacks(callbacks)
            .build()

        PhoneAuthProvider.verifyPhoneNumber(options)
    }

    private fun signIn(credential: PhoneAuthCredential) {
        auth.signInWithCredential(credential)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    val phone = auth.currentUser?.phoneNumber

                    status.text = if (phone == adminPhone) {
                        "Admin Login Successful!"
                    } else {
                        "Driver Login Successful!"
                    }
                } else {
                    status.text = "Invalid OTP. Please try again."
                }
            }
    }
}
