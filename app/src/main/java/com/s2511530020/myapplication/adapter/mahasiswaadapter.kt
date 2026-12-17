package com.s2511530020.myapplication.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.s2511530020.myapplication.databinding.ItemMahasiswaBinding
import com.s2511530020.myapplication.model.Mahasiswa

class MahasiswaAdapter(
    private var listMahasiswa: List<Mahasiswa> = emptyList()
) : RecyclerView.Adapter<MahasiswaAdapter.MahasiswaViewHolder>() {

    inner class MahasiswaViewHolder(val binding: ItemMahasiswaBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(mahasiswa: Mahasiswa) {
            binding.tvNama.text = mahasiswa.nama
            binding.tvNim.text = "NIM: ${mahasiswa.nim}"
            binding.tvJurusan.text = mahasiswa.jurusan
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MahasiswaViewHolder {
        val binding = ItemMahasiswaBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return MahasiswaViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MahasiswaViewHolder, position: Int) {
        holder.bind(listMahasiswa[position])
    }

    override fun getItemCount(): Int = listMahasiswa.size

    fun setData(newList: List<Mahasiswa>) {
        listMahasiswa = newList
        notifyDataSetChanged()
    }
}
