package com.s2511530020.myapplication

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.s2511530020.myapplication.api.ApiConfig
import com.s2511530020.myapplication.databinding.ActivityTambahMahasiswaBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import retrofit2.Response
import java.io.IOException
import java.net.SocketTimeoutException

class TambahMahasiswaActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTambahMahasiswaBinding

    private fun parseErrorMessage(response: Response<*>): String {
        return try {
            val raw = response.errorBody()?.string()

            if (raw.isNullOrEmpty()) {
                response.message()
            } else {
                JSONObject(raw).optString("message", response.message())
            }
        } catch (e: Exception) {
            response.message()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityTambahMahasiswaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar?.title = "Form Mahasiswa Baru"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        binding.btnSimpan.setOnClickListener {
            simpan()
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    private fun simpan() {

        val nama = binding.etNama.text.toString().trim()
        val nim = binding.etNim.text.toString().trim()
        val jurusanId = binding.etJurusanId.text.toString().trim()

        if (nama.isEmpty()) {
            binding.etNama.error = "Nama lengkap harus diisi"
            binding.etNama.requestFocus()
            return
        }

        if (nim.isEmpty()) {
            binding.etNim.error = "NIM harus diisi"
            binding.etNim.requestFocus()
            return
        }

        if (nim.length < 8) {
            binding.etNim.error = "NIM minimal 8 karakter"
            binding.etNim.requestFocus()
            return
        }

        if (jurusanId.isEmpty()) {
            binding.etJurusanId.error = "Jurusan ID harus diisi"
            binding.etJurusanId.requestFocus()
            return
        }

        if (jurusanId.toIntOrNull() == null) {
            binding.etJurusanId.error = "Jurusan ID harus berupa angka"
            binding.etJurusanId.requestFocus()
            return
        }

        binding.btnSimpan.isEnabled = false
        binding.btnSimpan.text = "Menyimpan..."
        binding.progressBar.visibility = View.VISIBLE

        lifecycleScope.launch {

            try {

                val body = mapOf(
                    "nama" to nama,
                    "nim" to nim,
                    "jurusan_id" to jurusanId
                )

                val response = withContext(Dispatchers.IO) {
                    ApiConfig.getApiService().addMahasiswa(body)
                }

                if (response.isSuccessful && response.body()?.status == true) {

                    Toast.makeText(
                        this@TambahMahasiswaActivity,
                        "Data mahasiswa berhasil disimpan",
                        Toast.LENGTH_SHORT
                    ).show()

                    setResult(RESULT_OK)
                    finish()

                } else {

                    val message = response.body()?.message
                        ?: parseErrorMessage(response)

                    Toast.makeText(
                        this@TambahMahasiswaActivity,
                        "Gagal (${response.code()}): $message",
                        Toast.LENGTH_LONG
                    ).show()
                }

            } catch (e: SocketTimeoutException) {

                Toast.makeText(
                    this@TambahMahasiswaActivity,
                    "Koneksi timeout. Periksa IP dan port server.",
                    Toast.LENGTH_LONG
                ).show()

            } catch (e: IOException) {

                Toast.makeText(
                    this@TambahMahasiswaActivity,
                    "Gagal terhubung. Periksa koneksi dan alamat IP server.",
                    Toast.LENGTH_LONG
                ).show()

            } catch (e: Exception) {

                Toast.makeText(
                    this@TambahMahasiswaActivity,
                    "Terjadi kesalahan: ${e.localizedMessage}",
                    Toast.LENGTH_LONG
                ).show()

            } finally {

                binding.btnSimpan.isEnabled = true
                binding.btnSimpan.text = "SIMPAN"
                binding.progressBar.visibility = View.GONE
            }
        }
    }
}