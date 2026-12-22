package com.s2511530020.myapplication.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.s2511530020.myapplication.databinding.ItemMahasiswaBinding
import com.s2511530020.myapplication.model.Mahasiswa

class MahasiswaAdapter(
    private var listMahasiswa: List<Mahasiswa> = emptyList(),
    private val onItemClick: ((Mahasiswa) -> Unit)? = null,
    private val onEdit: ((Mahasiswa) -> Unit)? = null,
    private val onHapus: ((Mahasiswa) -> Unit)? = null
) : RecyclerView.Adapter<MahasiswaAdapter.MahasiswaViewHolder>() {

    class MahasiswaViewHolder(private val binding: ItemMahasiswaBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(
            mahasiswa: Mahasiswa,
            onItemClick: ((Mahasiswa) -> Unit)?,
            onEdit: ((Mahasiswa) -> Unit)?,
            onHapus: ((Mahasiswa) -> Unit)?
        ) {
            binding.tvNama.text = mahasiswa.nama
            binding.tvNim.text = "NIM: ${mahasiswa.nim}"
            binding.tvJurusan.text = mahasiswa.jurusan

            binding.root.setOnClickListener {
                onItemClick?.invoke(mahasiswa)
            }
            binding.btnEdit.setOnClickListener {
                onEdit?.invoke(mahasiswa)
            }
            binding.btnHapus.setOnClickListener {
                onHapus?.invoke(mahasiswa)
            }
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
        holder.bind(listMahasiswa[position], onItemClick, onEdit, onHapus)
    }

    override fun getItemCount(): Int = listMahasiswa.size

    fun updateData(newList: List<Mahasiswa>) {
        listMahasiswa = newList
        notifyDataSetChanged()
    }

    fun setData(newList: List<Mahasiswa>) {
        updateData(newList)
    }
}