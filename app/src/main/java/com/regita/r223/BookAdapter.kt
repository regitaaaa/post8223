package com.regita.r223

import android.graphics.Paint
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.regita.r223.databinding.ItemBookBinding

class BookAdapter(
    private val onEdit: (Book) -> Unit,
    private val onDelete: (Book) -> Unit,
    private val onCheckChanged: (Book, Boolean) -> Unit
) : ListAdapter<Book, BookAdapter.BookViewHolder>(DiffCallback()) {

    inner class BookViewHolder(val binding: ItemBookBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BookViewHolder {
        val binding = ItemBookBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return BookViewHolder(binding)
    }

    override fun onBindViewHolder(holder: BookViewHolder, position: Int) {
        val item = getItem(position)
        with(holder.binding) {
            // Set data
            tvTitle.text = item.title
            tvDesc.text = item.description
            chipDate.text = item.date

            // Set checkbox state tanpa trigger listener
            cbComplete.setOnCheckedChangeListener(null)
            cbComplete.isChecked = item.isCompleted

            // Update tampilan berdasarkan status
            updateVisuals(item.isCompleted)

            // Set listener untuk checkbox
            cbComplete.setOnCheckedChangeListener { _, isChecked ->
                Log.d("Adapter", "Checkbox diubah: ${item.title} -> $isChecked")
                updateVisuals(isChecked)
                onCheckChanged(item, isChecked)
            }

            // Click pada card untuk edit
            root.setOnClickListener {
                Log.d("Adapter", "Edit buku: ${item.title}")
                onEdit(item)
            }

            // Click delete button
            btnDelete.setOnClickListener {
                Log.d("Adapter", "Hapus buku: ${item.title}")
                onDelete(item)
            }
        }
    }

    private fun ItemBookBinding.updateVisuals(isCompleted: Boolean) {
        if (isCompleted) {
            // Tampilan untuk tugas selesai
            tvTitle.paintFlags = tvTitle.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
            tvTitle.setTextColor(android.graphics.Color.GRAY)
            tvDesc.setTextColor(android.graphics.Color.LTGRAY)

            root.setCardBackgroundColor(android.graphics.Color.parseColor("#F3F4F6"))
            root.cardElevation = 0f

            chipDate.chipBackgroundColor = android.content.res.ColorStateList.valueOf(
                android.graphics.Color.parseColor("#E5E7EB")
            )
            chipDate.setTextColor(android.graphics.Color.GRAY)

        } else {
            // Tampilan untuk tugas belum selesai
            tvTitle.paintFlags = tvTitle.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
            tvTitle.setTextColor(android.graphics.Color.parseColor("#1F2937"))
            tvDesc.setTextColor(android.graphics.Color.parseColor("#6B7280"))

            root.setCardBackgroundColor(android.graphics.Color.WHITE)
            root.cardElevation = 4f

            chipDate.chipBackgroundColor = android.content.res.ColorStateList.valueOf(
                android.graphics.Color.parseColor("#EEF2FF")
            )
            chipDate.setTextColor(android.graphics.Color.parseColor("#4F46E5"))
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<Book>() {
        override fun areItemsTheSame(oldItem: Book, newItem: Book): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Book, newItem: Book): Boolean {
            return oldItem == newItem
        }
    }
}