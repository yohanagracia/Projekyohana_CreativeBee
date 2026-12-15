package com.example.projekmobileyohana

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment

private fun Int.dp(context: Context): Int {
    return (this * context.resources.displayMetrics.density).toInt()
}

class HomeFragment : Fragment() {

    private var tvGreeting: TextView? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val context = requireContext()

        val root = ScrollView(context).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            setBackgroundColor(0xFFFFFDF7.toInt())
            isFillViewport = true
        }

        val layout = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20.dp(context), 20.dp(context), 20.dp(context), 24.dp(context))
        }

        // 1. Header Atas Bersih (Avatar, Nama User)
        val headerLayout = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = 16.dp(context)
            }
        }

        headerLayout.addView(ImageView(context).apply {
            setImageResource(R.drawable.bee_logo)
            layoutParams = LinearLayout.LayoutParams(48.dp(context), 48.dp(context)).apply {
                marginEnd = 12.dp(context)
            }
            scaleType = ImageView.ScaleType.FIT_CENTER
            background = GradientDrawable().apply {
                setColor(0xFFFCE49C.toInt())
                shape = GradientDrawable.OVAL
            }
            setPadding(6, 6, 6, 6)
        })

        val greetingContainer = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
            )
        }

        greetingContainer.addView(TextView(context).apply {
            text = "Welcome Back"
            textSize = 12f
            setTextColor(0xFF757575.toInt())
        })

        val nameView = TextView(context).apply {
            text = "Sahabat Clay"
            textSize = 17f
            setTextColor(0xFF262626.toInt())
            setTypeface(null, Typeface.BOLD)
        }
        tvGreeting = nameView
        greetingContainer.addView(nameView)

        headerLayout.addView(greetingContainer)

        // Catalog quick button top right
        val catalogQuickBtn = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(12.dp(context), 12.dp(context), 12.dp(context), 12.dp(context))
            background = GradientDrawable().apply {
                setColor(0xFFFFFFFF.toInt())
                cornerRadius = 24f
                setStroke(2, 0xFFE5D8B0.toInt())
            }
            elevation = 2f
            setOnClickListener {
                startActivity(Intent(context, CatalogActivity::class.java))
            }
        }
        catalogQuickBtn.addView(TextView(context).apply {
            text = "🏺"
            textSize = 16f
        })
        headerLayout.addView(catalogQuickBtn)

        layout.addView(headerLayout)

        // 2. Search Bar Putih Membulat
        val searchBar = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(16.dp(context), 12.dp(context), 12.dp(context), 12.dp(context))
            background = GradientDrawable().apply {
                setColor(0xFFFFFFFF.toInt())
                cornerRadius = 28f
                setStroke(2, 0xFFE5D8B0.toInt())
            }
            elevation = 2f
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = 20.dp(context)
            }
        }

        searchBar.addView(TextView(context).apply {
            text = "🔍  Cari produk atau workshop clay..."
            textSize = 14f
            setTextColor(0xFF9E9E9E.toInt())
            layoutParams = LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
            )
        })

        searchBar.addView(TextView(context).apply {
            text = "⚙️"
            textSize = 16f
            setPadding(8, 0, 0, 0)
            setOnClickListener {
                startActivity(Intent(context, CatalogActivity::class.java))
            }
        })

        layout.addView(searchBar)

        // 3. Banner Promo Utama (Pure Honey Deals style)
        val promoCard = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22.dp(context), 20.dp(context), 22.dp(context), 20.dp(context))
            background = GradientDrawable().apply {
                setColor(0xFFFCE49C.toInt())
                cornerRadius = 22f
            }
            elevation = 4f
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = 20.dp(context)
            }
        }

        promoCard.addView(TextView(context).apply {
            text = "Pure Clay Deals"
            textSize = 18f
            setTextColor(0xFF262626.toInt())
            setTypeface(null, Typeface.BOLD)
        })

        promoCard.addView(TextView(context).apply {
            text = "Koleksi kerajinan handmade pilihan dengan harga spesial minggu ini."
            textSize = 12f
            setTextColor(0xFF757575.toInt())
            setPadding(0, 4.dp(context), 0, 14.dp(context))
        })

        promoCard.addView(Button(context).apply {
            text = "Shop Now"
            setTextColor(0xFF262626.toInt())
            textSize = 13f
            setTypeface(null, Typeface.BOLD)
            background = GradientDrawable().apply {
                setColor(0xFFF7B731.toInt())
                cornerRadius = 20f
            }
            backgroundTintList = null
            layoutParams = LinearLayout.LayoutParams(
                130.dp(context),
                40.dp(context)
            )
            setOnClickListener {
                startActivity(Intent(context, CatalogActivity::class.java))
            }
        })

        layout.addView(promoCard)

        // 4. Kategori & Menu Akses
        layout.addView(TextView(context).apply {
            text = "Category & Special Features"
            textSize = 16f
            setTextColor(0xFF262626.toInt())
            setTypeface(null, Typeface.BOLD)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = 12.dp(context)
            }
        })

        val categoryRow = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = 20.dp(context)
            }
        }

        val categories: List<Triple<String, String, Class<out Activity>>> = listOf(
            Triple("Katalog", "🏺", CatalogActivity::class.java),
            Triple("Workshop", "🎨", WorkshopActivity::class.java),
            Triple("Custom", "✨", CustomOrderActivity::class.java),
            Triple("Panduan", "📖", ClayCareGuideActivity::class.java)
        )

        for ((title, icon, targetActivity) in categories) {
            val catItem = LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(8.dp(context), 10.dp(context), 8.dp(context), 10.dp(context))
                background = GradientDrawable().apply {
                    setColor(0xFFFFFFFF.toInt())
                    cornerRadius = 18f
                    setStroke(2, 0xFFE5D8B0.toInt())
                }
                layoutParams = LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    1f
                ).apply {
                    setMargins(4.dp(context), 0, 4.dp(context), 0)
                }
                setOnClickListener {
                    startActivity(Intent(context, targetActivity))
                }
            }

            catItem.addView(TextView(context).apply {
                text = icon
                textSize = 22f
                gravity = Gravity.CENTER
            })

            catItem.addView(TextView(context).apply {
                text = title
                textSize = 11f
                setTextColor(0xFF262626.toInt())
                setTypeface(null, Typeface.BOLD)
                gravity = Gravity.CENTER
                setPadding(0, 4.dp(context), 0, 0)
            })

            categoryRow.addView(catItem)
        }

        layout.addView(categoryRow)

        // 5. Best Offer / Rekomendasi Panel (Soft Sky Blue Pastel #DCEBFA)
        val bestOfferCard = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20.dp(context), 18.dp(context), 20.dp(context), 18.dp(context))
            background = GradientDrawable().apply {
                setColor(0xFFDCEBFA.toInt())
                cornerRadius = 24f
                setStroke(2, 0xFFE5D8B0.toInt())
            }
        }

        bestOfferCard.addView(TextView(context).apply {
            text = "Best Offer & Custom Order"
            textSize = 16f
            setTextColor(0xFF262626.toInt())
            setTypeface(null, Typeface.BOLD)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = 12.dp(context)
            }
        })

        bestOfferCard.addView(Button(context).apply {
            text = "🎨 PESAN CLAY CUSTOM"
            setTextColor(0xFF262626.toInt())
            textSize = 13f
            setTypeface(null, Typeface.BOLD)
            background = GradientDrawable().apply {
                setColor(0xFFF7B731.toInt())
                cornerRadius = 24f
            }
            backgroundTintList = null
            setOnClickListener {
                startActivity(Intent(context, CustomOrderActivity::class.java))
            }
        })

        layout.addView(bestOfferCard)

        root.addView(layout)
        return root
    }

    override fun onResume() {
        super.onResume()
        val context = context ?: return
        val pref = context.getSharedPreferences("user_pref", Context.MODE_PRIVATE)
        val name = pref.getString("user_name", null)
            ?.ifEmpty { null }
            ?: pref.getString("username", "Sahabat Clay")
            ?: "Sahabat Clay"
        tvGreeting?.text = name
    }
}

class CatalogFragment : Fragment() {
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val context = requireContext()
        val root = ScrollView(context).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            setBackgroundColor(0xFFFFFDF7.toInt())
            isFillViewport = true
        }
        val layout = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20.dp(context), 20.dp(context), 20.dp(context), 20.dp(context))
            gravity = Gravity.CENTER_HORIZONTAL
        }
        layout.addView(ImageView(context).apply {
            setImageResource(R.drawable.bee_logo)
            layoutParams = LinearLayout.LayoutParams(120.dp(context), 120.dp(context)).apply {
                bottomMargin = 16.dp(context)
            }
            scaleType = ImageView.ScaleType.FIT_CENTER
        })
        layout.addView(TextView(context).apply {
            text = "Katalog Produk"
            textSize = 22f
            setTextColor(0xFF262626.toInt())
            setTypeface(null, Typeface.BOLD)
            gravity = Gravity.CENTER
        })
        layout.addView(TextView(context).apply {
            text = "Koleksi kerajinan tanah liat eksklusif buatan tangan Creative Bee."
            textSize = 14f
            setTextColor(0xFF757575.toInt())
            gravity = Gravity.CENTER
            setPadding(0, 6.dp(context), 0, 24.dp(context))
        })
        layout.addView(Button(context).apply {
            text = "🛒 Buka Katalog Lengkap"
            setTextColor(0xFF262626.toInt())
            textSize = 15f
            setTypeface(null, Typeface.BOLD)
            background = GradientDrawable().apply {
                setColor(0xFFF7B731.toInt())
                cornerRadius = 28f
            }
            backgroundTintList = null
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                52.dp(context)
            ).apply { bottomMargin = 12.dp(context) }
            setOnClickListener {
                startActivity(Intent(context, CatalogActivity::class.java))
            }
        })
        layout.addView(Button(context).apply {
            text = "🎨 Pesan Clay Custom"
            setTextColor(0xFF262626.toInt())
            textSize = 15f
            setTypeface(null, Typeface.BOLD)
            background = GradientDrawable().apply {
                setColor(0xFFFCE49C.toInt())
                cornerRadius = 28f
            }
            backgroundTintList = null
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                52.dp(context)
            )
            setOnClickListener {
                startActivity(Intent(context, CustomOrderActivity::class.java))
            }
        })
        root.addView(layout)
        return root
    }
}

class WorkshopFragment : Fragment() {
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val context = requireContext()
        val root = ScrollView(context).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            setBackgroundColor(0xFFFFFDF7.toInt())
            isFillViewport = true
        }
        val layout = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20.dp(context), 20.dp(context), 20.dp(context), 20.dp(context))
            gravity = Gravity.CENTER_HORIZONTAL
        }
        layout.addView(ImageView(context).apply {
            setImageResource(R.drawable.bee_logo)
            layoutParams = LinearLayout.LayoutParams(120.dp(context), 120.dp(context)).apply {
                bottomMargin = 16.dp(context)
            }
            scaleType = ImageView.ScaleType.FIT_CENTER
        })
        layout.addView(TextView(context).apply {
            text = "Workshop & Kelas Clay"
            textSize = 22f
            setTextColor(0xFF262626.toInt())
            setTypeface(null, Typeface.BOLD)
            gravity = Gravity.CENTER
        })
        layout.addView(TextView(context).apply {
            text = "Ikuti kelas interaktif dan kembangkan kreativitas clay bersama kami."
            textSize = 14f
            setTextColor(0xFF757575.toInt())
            gravity = Gravity.CENTER
            setPadding(0, 6.dp(context), 0, 24.dp(context))
        })
        layout.addView(Button(context).apply {
            text = "🎨 Lihat Daftar Workshop"
            setTextColor(0xFF262626.toInt())
            textSize = 15f
            setTypeface(null, Typeface.BOLD)
            background = GradientDrawable().apply {
                setColor(0xFFF7B731.toInt())
                cornerRadius = 28f
            }
            backgroundTintList = null
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                52.dp(context)
            ).apply { bottomMargin = 16.dp(context) }
            setOnClickListener {
                startActivity(Intent(context, WorkshopActivity::class.java))
            }
        })
        layout.addView(Button(context).apply {
            text = "🎟️ E-Ticket Workshop"
            setTextColor(0xFF262626.toInt())
            textSize = 15f
            setTypeface(null, Typeface.BOLD)
            background = GradientDrawable().apply {
                setColor(0xFFFCE49C.toInt())
                cornerRadius = 28f
            }
            backgroundTintList = null
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                52.dp(context)
            ).apply { bottomMargin = 16.dp(context) }
            setOnClickListener {
                startActivity(Intent(context, WorkshopTicketActivity::class.java))
            }
        })
        layout.addView(Button(context).apply {
            text = "📅 Kalender & Jadwal Workshop"
            setTextColor(0xFF262626.toInt())
            textSize = 15f
            setTypeface(null, Typeface.BOLD)
            background = GradientDrawable().apply {
                setColor(0xFFFFF3C4.toInt())
                cornerRadius = 28f
            }
            backgroundTintList = null
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                52.dp(context)
            )
            setOnClickListener {
                startActivity(Intent(context, CalendarWorkshopActivity::class.java))
            }
        })
        root.addView(layout)
        return root
    }
}

class ProfileFragment : Fragment() {

    private var tvName: TextView? = null
    private var tvBio: TextView? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val context = requireContext()
        val root = ScrollView(context).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            setBackgroundColor(0xFFFFFDF7.toInt())
            isFillViewport = true
        }

        val layout = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20.dp(context), 20.dp(context), 20.dp(context), 24.dp(context))
            gravity = Gravity.CENTER_HORIZONTAL
        }

        layout.addView(ImageView(context).apply {
            setImageResource(R.drawable.bee_logo)
            layoutParams = LinearLayout.LayoutParams(100.dp(context), 100.dp(context)).apply {
                bottomMargin = 12.dp(context)
            }
            scaleType = ImageView.ScaleType.FIT_CENTER
        })

        val nameView = TextView(context).apply {
            textSize = 20f
            setTextColor(0xFF262626.toInt())
            setTypeface(null, Typeface.BOLD)
            gravity = Gravity.CENTER
        }
        tvName = nameView
        layout.addView(nameView)

        val bioView = TextView(context).apply {
            textSize = 13f
            setTextColor(0xFF757575.toInt())
            gravity = Gravity.CENTER
            setPadding(0, 4.dp(context), 0, 20.dp(context))
        }
        tvBio = bioView
        layout.addView(bioView)

        fun addButton(text: String, bgColor: Int, onClick: () -> Unit) {
            layout.addView(Button(context).apply {
                this.text = text
                setTextColor(0xFF262626.toInt())
                textSize = 14f
                setTypeface(null, Typeface.BOLD)
                background = GradientDrawable().apply {
                    setColor(bgColor)
                    cornerRadius = 28f
                }
                backgroundTintList = null
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    48.dp(context)
                ).apply { bottomMargin = 12.dp(context) }
                setOnClickListener { onClick() }
            })
        }

        val pref = context.getSharedPreferences("user_pref", Context.MODE_PRIVATE)
        val isAdmin = pref.getString("userRole", "customer") == "admin"

        if (isAdmin) {
            addButton("📦 Manajemen Pesanan (Admin)", 0xFFF7B731.toInt()) {
                startActivity(Intent(context, AdminOrderManagementActivity::class.java))
            }
        } else {
            addButton("🎨 Pesan Clay Custom", 0xFFF7B731.toInt()) {
                startActivity(Intent(context, CustomOrderActivity::class.java))
            }
            addButton("🍯 Honey Rewards & Voucher", 0xFFFCE49C.toInt()) {
                startActivity(Intent(context, BeeRewardsActivity::class.java))
            }
            addButton("📖 Panduan & Tips Clay", 0xFFDCEBFA.toInt()) {
                startActivity(Intent(context, ClayCareGuideActivity::class.java))
            }
            addButton("🎟️ E-Ticket Workshop", 0xFFFFF3C4.toInt()) {
                startActivity(Intent(context, WorkshopTicketActivity::class.java))
            }
        }

        addButton("👨‍💻 Profil Developer", 0xFFDCEBFA.toInt()) {
            startActivity(Intent(context, ProfileDeveloperActivity::class.java))
        }
        addButton("🌐 Website Creative Bee", 0xFFFFF3C4.toInt()) {
            startActivity(Intent(context, WebsiteActivity::class.java))
        }
        addButton("🚪 Keluar / Logout", 0xFFFAD2D2.toInt()) {
            showLogoutDialog()
        }

        root.addView(layout)
        return root
    }

    override fun onResume() {
        super.onResume()
        updateUserData()
    }

    private fun updateUserData() {
        val context = context ?: return
        val pref = context.getSharedPreferences("user_pref", Context.MODE_PRIVATE)
        val name = pref.getString("user_name", null)
            ?.ifEmpty { null }
            ?: pref.getString("username", "Sahabat Clay")
            ?: "Sahabat Clay"
        val bio = pref.getString("user_bio", null)
            ?.ifEmpty { "Pencinta Kerajinan Clay" }
            ?: "Pencinta Kerajinan Clay"

        tvName?.text = name
        tvBio?.text = bio
    }

    private fun showLogoutDialog() {
        val context = requireContext()
        AlertDialog.Builder(context)
            .setTitle("Konfirmasi Logout")
            .setMessage("Apakah kamu yakin ingin keluar dari aplikasi?")
            .setNegativeButton("Batal", null)
            .setPositiveButton("Ya, Keluar") { _, _ ->
                requireActivity()
                    .getSharedPreferences("user_pref", Context.MODE_PRIVATE)
                    .edit()
                    .clear()
                    .apply()

                val intent = Intent(context, AuthActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                }
                startActivity(intent)
                requireActivity().finish()
            }
            .show()
    }
}
