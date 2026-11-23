
package com.example.projekmobileyohana

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.CalendarView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.fragment.app.Fragment
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.Calendar
import java.util.Locale

class CalendarWorkshopFragment : Fragment() {

    private val schedules = mutableListOf<Workshop>()

    private lateinit var scheduleContainer: LinearLayout
    private lateinit var selectedDateTitle: TextView
    private lateinit var calendarView: CalendarView

    private var selectedDate = ""

    private val isAdmin: Boolean
        get() = requireContext()
            .getSharedPreferences("user_pref", Context.MODE_PRIVATE)
            .getString("userRole", "customer") == "admin"

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        val context = requireContext()

        val mainLayout = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 20, 20, 20)
            setBackgroundColor(Color.rgb(255, 249, 232))
        }

        val title = TextView(context).apply {
            text = "Kalender Workshop"
            textSize = 24f
            setTextColor(Color.rgb(128, 85, 45))
            gravity = Gravity.CENTER
            setPadding(0, 16, 0, 20)
        }

        calendarView = CalendarView(context)

        selectedDateTitle = TextView(context).apply {
            text = "Jadwal Workshop"
            textSize = 19f
            setTextColor(Color.rgb(128, 85, 45))
            setPadding(0, 24, 0, 12)
        }

        scheduleContainer = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
        }

        mainLayout.addView(title)

        mainLayout.addView(
            calendarView,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        )

        // Tombol Admin untuk mengelola workshop
        if (isAdmin) {
            val manageButton = Button(context).apply {
                text = "Kelola Workshop"
                setOnClickListener {
                    startActivity(
                        Intent(requireContext(), WorkshopActivity::class.java)
                    )
                }
            }

            mainLayout.addView(manageButton)
        }

        mainLayout.addView(selectedDateTitle)
        mainLayout.addView(scheduleContainer)

        calendarView.setOnDateChangeListener { _, year, month, day ->

            selectedDate = String.format(
                Locale.US,
                "%04d-%02d-%02d",
                year,
                month + 1,
                day
            )

            showSchedule(year, month, day)
        }

        val today = Calendar.getInstance()

        selectedDate = String.format(
            Locale.US,
            "%04d-%02d-%02d",
            today.get(Calendar.YEAR),
            today.get(Calendar.MONTH) + 1,
            today.get(Calendar.DAY_OF_MONTH)
        )

        showSchedule(
            today.get(Calendar.YEAR),
            today.get(Calendar.MONTH),
            today.get(Calendar.DAY_OF_MONTH)
        )

        return ScrollView(context).apply {
            addView(mainLayout)
        }
    }

    override fun onResume() {
        super.onResume()
        loadSchedules()
    }

    // Mengambil data workshop dari Supabase
    private fun loadSchedules() {

        scheduleContainer.removeAllViews()

        val loadingText = TextView(requireContext()).apply {
            text = "Memuat jadwal workshop..."
            textSize = 15f
            setTextColor(Color.DKGRAY)
        }

        scheduleContainer.addView(loadingText)

        SupabaseClient.apiService.getWorkshops()
            .enqueue(object : Callback<List<Workshop>> {

                override fun onResponse(
                    call: Call<List<Workshop>>,
                    response: Response<List<Workshop>>
                ) {

                    if (!isAdded) return

                    scheduleContainer.removeAllViews()

                    if (response.isSuccessful) {

                        schedules.clear()
                        schedules.addAll(response.body() ?: emptyList())

                        refreshSchedule()

                    } else {

                        scheduleContainer.addView(
                            TextView(requireContext()).apply {
                                text = "Gagal mengambil data workshop. Kode: ${response.code()}"
                                textSize = 15f
                                setTextColor(Color.RED)
                            }
                        )
                    }
                }

                override fun onFailure(
                    call: Call<List<Workshop>>,
                    t: Throwable
                ) {

                    if (!isAdded) return

                    scheduleContainer.removeAllViews()

                    scheduleContainer.addView(
                        TextView(requireContext()).apply {
                            text = "Koneksi gagal: ${t.message}"
                            textSize = 15f
                            setTextColor(Color.RED)
                        }
                    )
                }
            })
    }

    // Menampilkan workshop berdasarkan tanggal yang dipilih
    private fun showSchedule(year: Int, month: Int, day: Int) {

        selectedDateTitle.text = "Jadwal: $day/${month + 1}/$year"

        scheduleContainer.removeAllViews()

        val dateSchedules = schedules.filter { workshop ->

            workshop.jadwal.take(10) == selectedDate

        }

        if (dateSchedules.isEmpty()) {

            scheduleContainer.addView(
                TextView(requireContext()).apply {
                    text = "Belum ada jadwal workshop pada tanggal ini."
                    textSize = 16f
                    setTextColor(Color.DKGRAY)
                    setPadding(12, 12, 12, 12)
                }
            )

            return
        }

        dateSchedules.forEach { workshop ->

            val itemLayout = LinearLayout(requireContext()).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(16, 16, 16, 16)
                setBackgroundColor(Color.rgb(255, 255, 255))
            }

            val time = workshop.jadwal
                .substringAfter(" ", "")
                .ifEmpty { "-" }

            val details = TextView(requireContext()).apply {

                text = """
                    ${workshop.judul_workshop}
                    
                    Jam: $time WIB
                    
                    Lokasi: ${workshop.lokasi}
                """.trimIndent()

                textSize = 16f
                setTextColor(Color.DKGRAY)
            }

            itemLayout.addView(details)

            val params = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = 12
            }

            scheduleContainer.addView(itemLayout, params)
        }
    }

    private fun refreshSchedule() {

        val parts = selectedDate.split("-")

        if (parts.size == 3) {

            showSchedule(
                parts[0].toInt(),
                parts[1].toInt() - 1,
                parts[2].toInt()
            )
        }
    }
}
