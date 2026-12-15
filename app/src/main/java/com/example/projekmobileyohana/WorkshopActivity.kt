
package com.example.projekmobileyohana

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.projekmobileyohana.databinding.ActivityWorkshopBinding
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class WorkshopActivity : AppCompatActivity() {

    private lateinit var binding: ActivityWorkshopBinding
    private lateinit var adapter: WorkshopAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityWorkshopBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Toolbar
        setSupportActionBar(binding.toolbarWorkshop)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val sharedPref = getSharedPreferences("user_pref", MODE_PRIVATE)
        val isAdmin = sharedPref.getString("userRole", "customer") == "admin"

        if (!isAdmin) {
            binding.btnAddWorkshop.visibility = View.GONE
        } else {
            binding.btnAddWorkshop.visibility = View.VISIBLE
        }

        // Adapter Workshop
        adapter = WorkshopAdapter(
            emptyList(),
            isAdmin = isAdmin,
            onEditClick = { workshop ->
                showWorkshopDialog(workshop)
            },
            onDeleteClick = { workshop ->
                deleteWorkshop(workshop)
            },
            onItemClick = { workshop ->
                val intent = Intent(
                    this,
                    WorkshopDetailActivity::class.java
                ).apply {
                    putExtra("WORKSHOP_ID", workshop.id)
                    putExtra("WORKSHOP_TITLE", workshop.judul_workshop)
                    putExtra("WORKSHOP_DESC", workshop.deskripsi)
                    putExtra("WORKSHOP_LOCATION", workshop.lokasi)
                    putExtra("WORKSHOP_SCHEDULE", workshop.jadwal)
                    putExtra("WORKSHOP_PRICE", workshop.harga)
                }
                startActivity(intent)
            }
        )

        // RecyclerView
        binding.rvWorkshops.layoutManager = LinearLayoutManager(this)
        binding.rvWorkshops.adapter = adapter

        // Tombol Tambah Workshop
        binding.btnAddWorkshop.setOnClickListener {
            showWorkshopDialog()
        }

        // Tombol Kalender
        binding.btnCalendarWorkshop.setOnClickListener {
            val intent = Intent(
                this,
                CalendarWorkshopActivity::class.java
            )
            startActivity(intent)
        }

        // Ambil data dari Supabase
        loadWorkshops()
    }

    // READ: Menampilkan data workshop
    private fun loadWorkshops() {
        SupabaseClient.apiService.getWorkshops()
            .enqueue(object : Callback<List<Workshop>> {

                override fun onResponse(
                    call: Call<List<Workshop>>,
                    response: Response<List<Workshop>>
                ) {
                    if (response.isSuccessful) {
                        adapter.updateData(response.body() ?: emptyList())
                    } else {
                        showMessage("Gagal memuat workshop: ${response.code()}")
                    }
                }

                override fun onFailure(
                    call: Call<List<Workshop>>,
                    t: Throwable
                ) {
                    showMessage("Koneksi gagal: ${t.message}")
                }
            })
    }

    // FORM TAMBAH DAN EDIT WORKSHOP
    private fun showWorkshopDialog(workshop: Workshop? = null) {

        val form = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(8), dp(20), dp(8))
        }

        // Membuat input teks
        fun createInput(
            hintText: String,
            value: String = "",
            inputType: Int = InputType.TYPE_CLASS_TEXT
        ): EditText {
            return EditText(this).apply {
                hint = hintText
                setText(value)
                this.inputType = inputType

                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
            }.also {
                form.addView(it)
            }
        }

        // Format jadwal yang disimpan di Supabase
        val scheduleFormat = SimpleDateFormat(
            "yyyy-MM-dd HH:mm",
            Locale.US
        ).apply {
            isLenient = false
        }

        // Menyimpan pilihan tanggal dan waktu
        val selectedDate = Calendar.getInstance()
        val selectedTime = Calendar.getInstance()

        // Mengambil jadwal lama ketika edit workshop
        val oldSchedule = try {
            workshop?.jadwal?.let {
                scheduleFormat.parse(it)
            }
        } catch (e: Exception) {
            null
        }

        if (oldSchedule != null) {
            selectedDate.time = oldSchedule
            selectedTime.time = oldSchedule
        }

        // Format tanggal untuk tampilan
        val displayDateFormat = SimpleDateFormat(
            "d MMMM yyyy",
            Locale("id", "ID")
        )

        // Judul Workshop
        val etTitle = createInput(
            "Judul Workshop",
            workshop?.judul_workshop ?: ""
        )

        // Deskripsi Workshop
        val etDescription = createInput(
            "Deskripsi Workshop",
            workshop?.deskripsi ?: ""
        )

        // Tanggal Workshop
        val etDate = createInput(
            "Tanggal Workshop",
            displayDateFormat.format(selectedDate.time),
            InputType.TYPE_NULL
        ).apply {
            isFocusable = false
            isClickable = true
            isFocusableInTouchMode = false
        }

        // Waktu Workshop
        val etTime = createInput(
            "Waktu Workshop",
            String.format(
                Locale.US,
                "%02d:%02d WIB",
                selectedTime.get(Calendar.HOUR_OF_DAY),
                selectedTime.get(Calendar.MINUTE)
            ),
            InputType.TYPE_NULL
        ).apply {
            isFocusable = false
            isClickable = true
            isFocusableInTouchMode = false
        }

        // DatePicker: memilih tanggal
        etDate.setOnClickListener {

            DatePickerDialog(
                this,
                { _, year, month, dayOfMonth ->

                    selectedDate.set(
                        year,
                        month,
                        dayOfMonth
                    )

                    etDate.setText(
                        displayDateFormat.format(selectedDate.time)
                    )
                },
                selectedDate.get(Calendar.YEAR),
                selectedDate.get(Calendar.MONTH),
                selectedDate.get(Calendar.DAY_OF_MONTH)
            ).show()
        }

        // TimePicker: memilih jam dan menit
        etTime.setOnClickListener {

            TimePickerDialog(
                this,
                { _, hourOfDay, minute ->

                    selectedTime.set(Calendar.HOUR_OF_DAY, hourOfDay)
                    selectedTime.set(Calendar.MINUTE, minute)

                    etTime.setText(
                        String.format(
                            Locale.US,
                            "%02d:%02d WIB",
                            hourOfDay,
                            minute
                        )
                    )
                },
                selectedTime.get(Calendar.HOUR_OF_DAY),
                selectedTime.get(Calendar.MINUTE),
                true
            ).show()
        }

        // Lokasi Workshop
        val etLocation = createInput(
            "Lokasi Workshop",
            workshop?.lokasi ?: ""
        )

        // Harga Workshop
        val etPrice = createInput(
            "Harga Workshop",
            workshop?.harga?.toString() ?: "",
            InputType.TYPE_CLASS_NUMBER
        )

        // Dialog Tambah/Edit
        val dialog = AlertDialog.Builder(this)
            .setTitle(
                if (workshop == null) {
                    "Tambah Workshop"
                } else {
                    "Edit Workshop"
                }
            )
            .setView(form)
            .setPositiveButton("Simpan", null)
            .setNegativeButton("Batal", null)
            .create()

        dialog.setOnShowListener {

            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener {

                    val title = etTitle.text.toString().trim()
                    val description = etDescription.text.toString().trim()
                    val location = etLocation.text.toString().trim()
                    val price = etPrice.text.toString().toIntOrNull()

                    // Format penyimpanan: yyyy-MM-dd HH:mm
                    val schedule = String.format(
                        Locale.US,
                        "%04d-%02d-%02d %02d:%02d",
                        selectedDate.get(Calendar.YEAR),
                        selectedDate.get(Calendar.MONTH) + 1,
                        selectedDate.get(Calendar.DAY_OF_MONTH),
                        selectedTime.get(Calendar.HOUR_OF_DAY),
                        selectedTime.get(Calendar.MINUTE)
                    )

                    // Validasi input
                    if (
                        title.isEmpty() ||
                        description.isEmpty() ||
                        location.isEmpty() ||
                        price == null
                    ) {
                        showMessage("Lengkapi semua data dengan benar")
                        return@setOnClickListener
                    }

                    // Membuat objek Workshop
                    val newWorkshop = Workshop(
                        id = workshop?.id,
                        judul_workshop = title,
                        deskripsi = description,
                        lokasi = location,
                        jadwal = schedule,
                        harga = price
                    )

                    // CREATE atau UPDATE
                    if (workshop == null) {
                        createWorkshop(newWorkshop)
                    } else {
                        updateWorkshop(newWorkshop)
                    }

                    dialog.dismiss()
                }
        }

        dialog.show()
    }

    // CREATE: Menambahkan workshop
    private fun createWorkshop(workshop: Workshop) {

        SupabaseClient.apiService.createWorkshop(workshop)
            .enqueue(object : Callback<Void> {

                override fun onResponse(
                    call: Call<Void>,
                    response: Response<Void>
                ) {
                    if (response.isSuccessful) {
                        showMessage("Workshop berhasil ditambahkan")
                        loadWorkshops()
                    } else {
                        showMessage("Gagal menambahkan: ${response.code()}")
                    }
                }

                override fun onFailure(
                    call: Call<Void>,
                    t: Throwable
                ) {
                    showMessage("Koneksi gagal: ${t.message}")
                }
            })
    }

    // UPDATE: Mengubah workshop
    private fun updateWorkshop(workshop: Workshop) {

        val workshopId = workshop.id

        if (workshopId == null) {
            showMessage("ID workshop tidak ditemukan")
            return
        }

        SupabaseClient.apiService.updateWorkshop(
            "eq.$workshopId",
            workshop
        ).enqueue(object : Callback<Void> {

            override fun onResponse(
                call: Call<Void>,
                response: Response<Void>
            ) {
                if (response.isSuccessful) {
                    showMessage("Workshop berhasil diperbarui")
                    loadWorkshops()
                } else {
                    showMessage("Gagal memperbarui: ${response.code()}")
                }
            }

            override fun onFailure(
                call: Call<Void>,
                t: Throwable
            ) {
                showMessage("Koneksi gagal: ${t.message}")
            }
        })
    }

    // DELETE: Menghapus workshop
    private fun deleteWorkshop(workshop: Workshop) {

        val workshopId = workshop.id

        if (workshopId == null) {
            showMessage("ID workshop tidak ditemukan")
            return
        }

        AlertDialog.Builder(this)
            .setTitle("Hapus Workshop")
            .setMessage(
                "Yakin ingin menghapus ${workshop.judul_workshop}?"
            )
            .setPositiveButton("Hapus") { _, _ ->

                SupabaseClient.apiService.deleteWorkshop(
                    "eq.$workshopId"
                ).enqueue(object : Callback<Void> {

                    override fun onResponse(
                        call: Call<Void>,
                        response: Response<Void>
                    ) {
                        if (response.isSuccessful) {
                            showMessage("Workshop berhasil dihapus")
                            loadWorkshops()
                        } else {
                            showMessage("Gagal menghapus: ${response.code()}")
                        }
                    }

                    override fun onFailure(
                        call: Call<Void>,
                        t: Throwable
                    ) {
                        showMessage("Koneksi gagal: ${t.message}")
                    }
                })
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    // Menampilkan pesan
    private fun showMessage(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    // Mengubah dp menjadi pixel
    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }

    // Tombol Back Toolbar
    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
