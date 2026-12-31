
package com.example.socialspark

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.socialspark.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.assignButton.setOnClickListener {
            assignDriver()
        }
    }

    private fun assignDriver() {

        val name = binding.driverNameInput.text.toString().trim()
        val phone = binding.driverPhoneInput.text.toString().trim()
        val vehicle = binding.vehicleInput.text.toString().trim()
        val trip = binding.tripDetailsInput.text.toString().trim()

        if (name.isEmpty() || phone.isEmpty() ||
            vehicle.isEmpty() || trip.isEmpty()) {

            Toast.makeText(
                this,
                "Please fill all details",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        if (phone.length != 10 || !phone.all { it.isDigit() }) {
            Toast.makeText(
                this,
                "Enter valid 10 digit mobile number",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        binding.trackingTitle.text = "Driver Assigned Successfully"

        binding.trackingText.text =
            "Driver: $name\n" +
            "Phone: $phone\n" +
            "Vehicle: $vehicle\n" +
            "Trip: $trip\n\n" +
            "Live tracking: Not connected yet"

        Toast.makeText(
            this,
            "Driver assigned successfully!",
            Toast.LENGTH_LONG
        ).show()
    }
}
