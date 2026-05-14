package com.sahyadri.samrakshane

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.sahyadri.samrakshane.databinding.ActivityMainBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        loadStats()
        loadRecentAlerts()

        binding.btnReportAlert.setOnClickListener {
            startActivity(Intent(this, ReportAlertActivity::class.java))
        }
        binding.btnMyReports.setOnClickListener {
            startActivity(Intent(this, MyReportsActivity::class.java))
        }
        binding.btnEducation.setOnClickListener {
            startActivity(Intent(this, EducationActivity::class.java))
        }
    }

    private fun loadStats() {
        FirebaseDatabase.getInstance().getReference("alerts")
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    var total = 0
                    var active = 0
                    for (child in snapshot.children) {
                        total++
                        if (child.child("status").getValue(String::class.java) == "Reported") active++
                    }
                    binding.tvTotalReports.text = total.toString()
                    binding.tvActiveReports.text = active.toString()
                }
                override fun onCancelled(error: DatabaseError) {}
            })
    }

    private fun loadRecentAlerts() {
        FirebaseDatabase.getInstance().getReference("alerts")
            .limitToLast(3)
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val alerts = mutableListOf<Alert>()
                    for (child in snapshot.children) {
                        val alert = child.getValue(Alert::class.java)
                        if (alert != null) alerts.add(0, alert)
                    }

                    val cards = listOf(
                        Triple(binding.alertCard1, binding.tvAlert1Type, binding.tvAlert1Status to binding.tvAlert1Time),
                        Triple(binding.alertCard2, binding.tvAlert2Type, binding.tvAlert2Status to binding.tvAlert2Time),
                        Triple(binding.alertCard3, binding.tvAlert3Type, binding.tvAlert3Status to binding.tvAlert3Time)
                    )

                    cards.forEach { it.first.visibility = View.GONE }

                    if (alerts.isEmpty()) {
                        binding.tvNoAlerts.visibility = View.VISIBLE
                    } else {
                        binding.tvNoAlerts.visibility = View.GONE
                        alerts.forEachIndexed { index, alert ->
                            if (index < cards.size) {
                                val (card, tvType, statusTime) = cards[index]
                                val (tvStatus, tvTime) = statusTime
                                card.visibility = View.VISIBLE
                                tvType.text = alert.alertType
                                tvStatus.text = "Status: ${alert.status}"
                                tvStatus.setTextColor(
                                    when (alert.status) {
                                        "Verified" -> 0xFF1565C0.toInt()
                                        "Team Dispatched" -> 0xFF2E7D32.toInt()
                                        else -> 0xFFFF6F00.toInt()
                                    }
                                )
                                tvTime.text = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
                                    .format(Date(alert.timestamp))
                            }
                        }
                    }
                }
                override fun onCancelled(error: DatabaseError) {}
            })
    }

    override fun onResume() {
        super.onResume()
        loadStats()
        loadRecentAlerts()
    }
}