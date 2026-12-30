
package com.karryon.app

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.widget.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.auth.PhoneAuthCredential
import java.util.concurrent.TimeUnit

class MainActivity : Activity() {

    private val auth = FirebaseAuth.getInstance()
    private val adminNumber = "+919136740714"
    private var verificationId: String? = null

    private lateinit var phoneInput: EditText
    private lateinit var otpInput: EditText
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showLogin()
    }

    private fun showLogin() {
        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.gravity = Gravity.CENTER
        layout.setPadding(30, 40, 30, 40)

        val title = TextView(this)
        title.text = "KARRY-ON"
        title.textSize = 30f
        title.setTextColor(Color.rgb(90, 60, 190))
        title.gravity = Gravity.CENTER

        phoneInput = EditText(this)
        phoneInput.hint = "Mobile Number (+91...)"
        phoneInput.setSingleLine(true)
        phoneInput.setText("+91")

        val sendButton = Button(this)
        sendButton.text = "SEND OTP"

        otpInput = EditText(this)
        otpInput.hint = "Enter 6 Digit OTP"
        otpInput.inputType = 2
        otpInput.visibility = View.GONE

        val verifyButton = Button(this)
        verifyButton.text = "VERIFY OTP"
        verifyButton.visibility = View.GONE

        status = TextView(this)
        status.gravity = Gravity.CENTER
        status.text = "Admin / Driver Login"

        sendButton.setOnClickListener {
            val phone = phoneInput.text.toString().trim()

            if (!phone.matches(Regex("^\\+[1-9]\\d{7,14}$"))) {
                status.text = "Enter valid number with country code"
            } else {
                sendOtp(phone)
            }
        }

        verifyButton.setOnClickListener {
            val code = otpInput.text.toString().trim()
            val id = verificationId

            if (id != null && code.length == 6) {
                val credential =
                    PhoneAuthProvider.getCredential(id, code)
                signIn(credential)
            } else {
                status.text = "Enter valid 6 digit OTP"
            }
        }

        layout.addView(title)
        layout.addView(phoneInput)
        layout.addView(sendButton)
        layout.addView(otpInput)
        layout.addView(verifyButton)
        layout.addView(status)

        setContentView(layout)
    }

    private fun sendOtp(phone: String) {
        status.text = "Sending OTP..."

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
                    otpInput.visibility = View.VISIBLE
                    status.text = "OTP sent successfully"
                    val verifyButton =
                        (otpInput.parent as LinearLayout).getChildAt(3)
                    verifyButton.visibility = View.VISIBLE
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
                    val number = auth.currentUser?.phoneNumber

                    if (number == adminNumber) {
                        status.text = "Welcome Admin!"
                    } else {
                        status.text = "Welcome Driver!"
                    }
                } else {
                    status.text = "OTP verification failed"
                }
            }
    }
}
