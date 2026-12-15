package com.example.projekmobileyohana

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.projekmobileyohana.databinding.ActivityWorkshopDetailBinding

class WorkshopDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityWorkshopDetailBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityWorkshopDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val toolbar = binding.toolbarWorkshopDetail
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener {
            finish()
        }

        val sharedPref = getSharedPreferences("user_pref", Context.MODE_PRIVATE)
        val isAdmin = sharedPref.getString("userRole", "customer") == "admin"

        val workshopId = intent.getStringExtra("WORKSHOP_ID") ?: ""
        val title = intent.getStringExtra("WORKSHOP_TITLE") ?: "Workshop Clay"
        val desc = intent.getStringExtra("WORKSHOP_DESC") ?: ""
        val location = intent.getStringExtra("WORKSHOP_LOCATION") ?: ""
        val schedule = intent.getStringExtra("WORKSHOP_SCHEDULE") ?: ""
        val price = intent.getIntExtra("WORKSHOP_PRICE", 0)

        binding.tvWorkshopDetailTitle.text = title
        binding.tvWorkshopDetailPrice.text = "Rp$price / Peserta"
        binding.tvWorkshopDetailSchedule.text = "🕐 Jadwal: $schedule"
        binding.tvWorkshopDetailLocation.text = "📍 Lokasi: $location"
        binding.tvWorkshopDetailDesc.text = desc.ifEmpty { "Kelas workshop clay seru interaktif bersama instruktur berpengalaman. Alat dan bahan sudah disediakan!" }

        if (isAdmin) {
            binding.btnRegisterWorkshop.text = "Edit Jadwal ✏️"
            binding.btnRegisterWorkshop.setOnClickListener {
                Toast.makeText(this, "Silakan kelola jadwal di halaman manajemen Workshop", Toast.LENGTH_SHORT).show()
                val intent = Intent(this, WorkshopActivity::class.java)
                startActivity(intent)
                finish()
            }
        } else {
            binding.btnRegisterWorkshop.text = "Daftar Kelas 🎨"
            binding.btnRegisterWorkshop.setOnClickListener {
                val intent = Intent(this, BookingWorkshopActivity::class.java).apply {
                    putExtra("WORKSHOP_ID", workshopId)
                    putExtra("WORKSHOP_TITLE", title)
                    putExtra("WORKSHOP_SCHEDULE", schedule)
                    putExtra("WORKSHOP_LOCATION", location)
                    putExtra("WORKSHOP_PRICE", price)
                }
                startActivity(intent)
            }
        }
    }
}
