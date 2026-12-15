package com.example.projekmobileyohana

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.projekmobileyohana.databinding.ActivityBookingWorkshopBinding

class BookingWorkshopActivity : AppCompatActivity() {

    private lateinit var binding: ActivityBookingWorkshopBinding

    private var pricePerPerson: Int = 0
    private var participants: Int = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityBookingWorkshopBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val toolbar = binding.toolbarBooking
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener {
            finish()
        }

        val title = intent.getStringExtra("WORKSHOP_TITLE") ?: "Workshop Clay"
        val schedule = intent.getStringExtra("WORKSHOP_SCHEDULE") ?: "-"
        pricePerPerson = intent.getIntExtra("WORKSHOP_PRICE", 0)

        binding.tvBookingWorkshopTitle.text = title
        binding.tvBookingSchedule.text = "Jadwal: $schedule"
        binding.tvBookingPricePerPerson.text = "Harga: Rp$pricePerPerson / orang"

        val userPref = getSharedPreferences("user_pref", Context.MODE_PRIVATE)
        binding.etBookingName.setText(userPref.getString("user_name", ""))
        binding.etBookingPhone.setText(userPref.getString("user_phone", ""))

        updateTotal()

        binding.btnBookingMinus.setOnClickListener {
            if (participants > 1) {
                participants--
                updateTotal()
            }
        }

        binding.btnBookingPlus.setOnClickListener {
            participants++
            updateTotal()
        }

        binding.btnConfirmBooking.setOnClickListener {
            val name = binding.etBookingName.text.toString().trim()
            val phone = binding.etBookingPhone.text.toString().trim()

            if (name.isEmpty()) {
                binding.etBookingName.error = "Nama pendaftar wajib diisi"
                return@setOnClickListener
            }

            if (phone.isEmpty()) {
                binding.etBookingPhone.error = "Nomor WhatsApp wajib diisi"
                return@setOnClickListener
            }

            val total = pricePerPerson * participants

            AlertDialog.Builder(this)
                .setTitle("Konfirmasi Pendaftaran")
                .setMessage(
                    """
                    Pendaftaran Kelas: $title
                    Jumlah Peserta: $participants orang
                    Total Biaya: Rp$total
                    
                    Nomor Kontak: $phone
                    
                    Tiket dan instruksi pembayaran akan dikirimkan melalui WhatsApp. Lanjutkan pendaftaran?
                    """.trimIndent()
                )
                .setPositiveButton("Ya, Daftar") { _, _ ->
                    Toast.makeText(this, "Pendaftaran berhasil dikonfirmasi!", Toast.LENGTH_SHORT).show()
                    val intent = Intent(this, CalendarWorkshopActivity::class.java)
                    startActivity(intent)
                    finish()
                }
                .setNegativeButton("Batal", null)
                .show()
        }
    }

    private fun updateTotal() {
        binding.tvBookingParticipants.text = participants.toString()
        val total = pricePerPerson * participants
        binding.tvBookingTotal.text = "Rp$total"
    }
}
