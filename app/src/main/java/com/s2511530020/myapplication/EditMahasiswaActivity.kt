package com.s2511530020.myapplication

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.s2511530020.myapplication.api.ApiConfig
import com.s2511530020.myapplication.databinding.ActivityEditMahasiswaBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import retrofit2.Response
import java.io.IOException
import java.net.SocketTimeoutException

class EditMahasiswaActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_ID = "EXTRA_ID"
        const val EXTRA_NAMA = "EXTRA_NAMA"
        const val EXTRA_NIM = "EXTRA_NIM"
        const val EXTRA_JURUSAN = "EXTRA_JURUSAN"
    }

    private lateinit var binding: ActivityEditMahasiswaBinding
    private var mahasiswaId: String = ""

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

        binding = ActivityEditMahasiswaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar?.title = "Edit Mahasiswa"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        mahasiswaId = intent.getStringExtra(EXTRA_ID).orEmpty()

        binding.tvIdInfo.text = "ID: $mahasiswaId"
        binding.etNama.setText(intent.getStringExtra(EXTRA_NAMA).orEmpty())
        binding.etNim.setText(intent.getStringExtra(EXTRA_NIM).orEmpty())

        if (mahasiswaId.isEmpty()) {
            Toast.makeText(this, "ID mahasiswa tidak valid", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        binding.btnSimpan.setOnClickListener {
            update()
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    private fun update() {

        val nama = binding.etNama.text.toString().trim()
        val nim = binding.etNim.text.toString().trim()
        val jurusanId = binding.etJurusanId.text.toString().trim()

        if (nama.isEmpty()) {
            binding.etNama.error = "Nama harus diisi"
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
        binding.btnSimpan.text = "Mengupdate..."
        binding.progressBar.visibility = View.VISIBLE

        lifecycleScope.launch {
            try {

                val body = mapOf(
                    "nama" to nama,
                    "nim" to nim,
                    "jurusan_id" to jurusanId
                )

                val response = withContext(Dispatchers.IO) {
                    ApiConfig.getApiService()
                        .updateMahasiswa(mahasiswaId, body)
                }

                if (response.isSuccessful && response.body()?.status == true) {

                    Toast.makeText(
                        this@EditMahasiswaActivity,
                        "Data mahasiswa berhasil diupdate",
                        Toast.LENGTH_SHORT
                    ).show()

                    setResult(RESULT_OK)
                    finish()

                } else {

                    val message = response.body()?.message
                        ?: parseErrorMessage(response)

                    Toast.makeText(
                        this@EditMahasiswaActivity,
                        "Gagal (${response.code()}): $message",
                        Toast.LENGTH_LONG
                    ).show()
                }

            } catch (e: SocketTimeoutException) {

                Toast.makeText(
                    this@EditMahasiswaActivity,
                    "Koneksi timeout. Periksa server dan IP API.",
                    Toast.LENGTH_LONG
                ).show()

            } catch (e: IOException) {

                Toast.makeText(
                    this@EditMahasiswaActivity,
                    "Gagal terhubung. Periksa koneksi dan alamat IP server.",
                    Toast.LENGTH_LONG
                ).show()

            } catch (e: Exception) {

                Toast.makeText(
                    this@EditMahasiswaActivity,
                    "Terjadi kesalahan: ${e.localizedMessage}",
                    Toast.LENGTH_LONG
                ).show()

            } finally {

                binding.btnSimpan.isEnabled = true
                binding.btnSimpan.text = "UPDATE"
                binding.progressBar.visibility = View.GONE
            }
        }
    }
}