package com.example.projekmobileyohana

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.projekmobileyohana.databinding.ActivityRegisterBinding
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnRegister.setOnClickListener {

            val name = binding.etName.text.toString().trim()
            val phone = binding.etPhone.text.toString().trim()
            val username = binding.etRegisterUsername.text.toString().trim()
            val password = binding.etRegisterPassword.text.toString()

            // Validasi input
            if (name.isEmpty() || phone.isEmpty() ||
                username.isEmpty() || password.isEmpty()
            ) {
                Toast.makeText(
                    this,
                    "Semua input wajib diisi",
                    Toast.LENGTH_SHORT
                ).show()

                return@setOnClickListener
            }

            // Nonaktifkan tombol sementara
            binding.btnRegister.isEnabled = false
            binding.btnRegister.text = "Mendaftarkan..."

            // Membuat objek User
            val newUser = User(
                nama = name,
                email = username,
                password = password,
                no_hp = phone
            )

            // Mengirim data ke Supabase
            SupabaseClient.apiService.registerUser(newUser)
                .enqueue(object : Callback<Void> {

                    override fun onResponse(
                        call: Call<Void>,
                        response: Response<Void>
                    ) {
                        binding.btnRegister.isEnabled = true
                        binding.btnRegister.text = "Register"

                        if (response.isSuccessful) {

                            Log.d(
                                "REGISTER_SUCCESS",
                                "Registrasi berhasil disimpan"
                            )

                            Toast.makeText(
                                this@RegisterActivity,
                                "Registrasi berhasil disimpan ke database!",
                                Toast.LENGTH_SHORT
                            ).show()

                            val intent = Intent(
                                this@RegisterActivity,
                                VerificationActivity::class.java
                            )

                            intent.putExtra("name", name)
                            intent.putExtra("phone", phone)
                            intent.putExtra("username", username)
                            intent.putExtra("password", password)

                            startActivity(intent)

                        } else {

                            val errorMessage =
                                response.errorBody()?.string()

                            Log.e(
                                "REGISTER_ERROR",
                                "Kode: ${response.code()} | Detail: $errorMessage"
                            )

                            Toast.makeText(
                                this@RegisterActivity,
                                "Gagal mendaftar (Kode: ${response.code()}). Periksa Logcat.",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }

                    override fun onFailure(
                        call: Call<Void>,
                        t: Throwable
                    ) {
                        binding.btnRegister.isEnabled = true
                        binding.btnRegister.text = "Register"

                        Log.e(
                            "REGISTER_ERROR",
                            "Koneksi gagal: ${t.message}",
                            t
                        )

                        Toast.makeText(
                            this@RegisterActivity,
                            "Koneksi gagal: ${t.message}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                })
        }

        // Tombol kembali ke Login
        binding.tvBackToLogin.setOnClickListener {
            finish()
        }
    }
}
