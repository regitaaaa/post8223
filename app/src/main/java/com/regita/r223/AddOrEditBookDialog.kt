package com.regita.r223

import android.app.DatePickerDialog
import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.widget.Toast
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.regita.r223.databinding.DialogAddBookBinding
import java.util.Calendar

class AddOrEditBookDialog(
    private val context: Context,
    private val onSave: (Book) -> Unit
) {
    private lateinit var binding: DialogAddBookBinding

    fun show(bookToEdit: Book? = null) { // Ganti nama parameter dari 'Book' ke 'bookToEdit'
        binding = DialogAddBookBinding.inflate(LayoutInflater.from(context))

        val calendar = Calendar.getInstance()

        // Setup date picker
        binding.etDate.setOnClickListener {
            showDatePickerDialog(calendar)
        }

        // Jika mode edit, isi data
        if (bookToEdit != null) {
            fillDataForEdit(bookToEdit)
        }

        showDialog(bookToEdit)
    }

    private fun fillDataForEdit(bookToEdit: Book) {
        binding.tvDialogTitle.text = "Edit Tugas"
        binding.etTitle.setText(bookToEdit.title)
        binding.etDesc.setText(bookToEdit.description)
        binding.etDate.setText(bookToEdit.date)
        Log.d("Dialog", "Mode edit untuk buku: ${bookToEdit.title}")
    }

    private fun showDatePickerDialog(calendar: Calendar) {
        val datePickerDialog = DatePickerDialog(
            context,
            { _, year, month, day ->
                // Format: DD/MM/YYYY
                val formattedDay = String.format("%02d", day)
                val formattedMonth = String.format("%02d", month + 1)
                binding.etDate.setText("$formattedDay/$formattedMonth/$year")
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )
        datePickerDialog.datePicker.minDate = System.currentTimeMillis() - 1000
        datePickerDialog.show()
    }

    private fun showDialog(bookToEdit: Book?) {
        MaterialAlertDialogBuilder(context)
            .setView(binding.root)
            .setPositiveButton("Simpan") { dialog, _ ->
                val title = binding.etTitle.text.toString().trim()
                val desc = binding.etDesc.text.toString().trim()
                val date = binding.etDate.text.toString().trim()

                if (title.isEmpty()) {
                    Toast.makeText(context, "Judul tidak boleh kosong!", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                if (date.isEmpty()) {
                    Toast.makeText(context, "Tanggal tidak boleh kosong!", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                val newBook = if (bookToEdit != null) {
                    // Mode edit: gunakan ID yang sama
                    bookToEdit.copy(
                        title = title,
                        description = desc,
                        date = date
                    )
                } else {
                    // Mode tambah: buat buku baru
                    Book(
                        id = null, // Akan di-generate di MainActivity
                        title = title,
                        description = desc,
                        date = date,
                        isCompleted = false
                    )
                }

                Log.d("Dialog", "Menyimpan buku: $newBook")
                onSave(newBook)
                dialog.dismiss()
            }
            .setNegativeButton("Batal") { dialog, _ ->
                dialog.dismiss()
            }
            .setCancelable(true)
            .show()
    }
}