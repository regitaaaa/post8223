package com.regita.r223

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.database.*
import com.regita.r223.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var database: DatabaseReference
    private lateinit var adapter: BookAdapter
    private val bookList = mutableListOf<Book>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        database = FirebaseDatabase.getInstance().getReference("Books")

        setupRecyclerView()
        fetchData()

        // Hapus atau comment addDummyData jika tidak perlu
        // addDummyData()

        binding.fabAdd.setOnClickListener {
            AddOrEditBookDialog(this) { newBook ->
                saveDataToFirebase(newBook)
            }.show()
        }
    }

    private fun setupRecyclerView() {
        adapter = BookAdapter(
            onEdit = { book ->
                AddOrEditBookDialog(this) { updatedBook ->
                    updateDataInFirebase(updatedBook)
                }.show(book)
            },
            onDelete = { book ->
                deleteDataFromFirebase(book)
            },
            onCheckChanged = { book, isChecked ->
                val updatedBook = book.copy(isCompleted = isChecked)
                updateDataInFirebase(updatedBook)
            }
        )
        binding.rvBook.layoutManager = LinearLayoutManager(this)
        binding.rvBook.adapter = adapter
    }

    private fun addDummyData() {
        database.get().addOnSuccessListener { snapshot ->
            if (!snapshot.exists()) {
                Log.d("Firebase", "Database kosong, menambahkan dummy data")
                val dummyList = listOf(
                    Book(
                        title = "Postes 8",
                        description = "Menyelesaikan postes 8",
                        date = "08 Dec 2025",
                        isCompleted = false
                    ),
                    Book(
                        title = "Makan Malam",
                        description = "Yuk makannn",
                        date = "07 Januari 2026",
                        isCompleted = true
                    ),
                    Book(
                        title = "Olahraga",
                        description = "Lari santai keliling lapangan selama 30 menit",
                        date = "07 Dec 2025",
                        isCompleted = true
                    )
                )

                dummyList.forEach { book ->
                    val key = database.push().key ?: return@forEach
                    val bookWithId = book.copy(id = key)
                    database.child(key).setValue(bookWithId)
                        .addOnSuccessListener {
                            Log.d("Firebase", "Dummy data ditambahkan: ${book.title}")
                        }
                        .addOnFailureListener { e ->
                            Log.e("Firebase", "Gagal menambahkan dummy: ${e.message}")
                            Toast.makeText(this, "Gagal menambahkan", Toast.LENGTH_SHORT).show()
                        }
                }
            } else {
                Log.d("Firebase", "Database sudah berisi data")
            }
        }.addOnFailureListener { e ->
            Log.e("Firebase", "Gagal cek database: ${e.message}")
            Toast.makeText(this, "Gagal menghubungi database", Toast.LENGTH_SHORT).show()
        }
    }

    private fun saveDataToFirebase(book: Book) {
        val key = database.push().key ?: return
        val bookWithId = book.copy(id = key)

        Log.d("Firebase", "Menyimpan data: $bookWithId")

        database.child(key).setValue(bookWithId)
            .addOnSuccessListener {
                Log.d("Firebase", "Berhasil menyimpan ke Firebase")
                Toast.makeText(this, "Tugas ditambahkan", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { e ->
                Log.e("Firebase", "Gagal menyimpan: ${e.message}")
                Toast.makeText(this, "Gagal menambahkan: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun fetchData() {
        database.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                Log.d("Firebase", "Data berubah, jumlah data: ${snapshot.childrenCount}")

                bookList.clear()
                if (snapshot.exists()) {
                    for (item in snapshot.children) {
                        val book = item.getValue(Book::class.java)
                        if (book != null) {
                            bookList.add(book)
                            Log.d("Firebase", "Data ditemukan: ${book.title}")
                        }
                    }

                    val sortedList = bookList.sortedWith(
                        compareBy<Book> { it.isCompleted }
                            .thenBy { it.date }
                    )

                    adapter.submitList(sortedList)
                    toggleEmptyState(false)
                } else {
                    Log.d("Firebase", "Tidak ada data di database")
                    adapter.submitList(emptyList())
                    toggleEmptyState(true)
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("Firebase", "Error fetch data: ${error.message}")
                Toast.makeText(this@MainActivity, "Error: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun updateDataInFirebase(book: Book) {
        if (book.id != null) {
            Log.d("Firebase", "Memperbarui data ID: ${book.id}")
            database.child(book.id!!).setValue(book)
                .addOnSuccessListener {
                    Log.d("Firebase", "Berhasil memperbarui data")
                    Toast.makeText(this, "Tugas diperbarui", Toast.LENGTH_SHORT).show()
                }
                .addOnFailureListener { e ->
                    Log.e("Firebase", "Gagal memperbarui: ${e.message}")
                }
        } else {
            Log.e("Firebase", "ID buku null, tidak bisa update")
        }
    }

    private fun deleteDataFromFirebase(book: Book) {
        if (book.id != null) {
            Log.d("Firebase", "Menghapus data ID: ${book.id}")
            database.child(book.id!!).removeValue()
                .addOnSuccessListener {
                    Log.d("Firebase", "Berhasil menghapus data")
                    Toast.makeText(this, "Tugas dihapus", Toast.LENGTH_SHORT).show()
                }
                .addOnFailureListener { e ->
                    Log.e("Firebase", "Gagal menghapus: ${e.message}")
                }
        } else {
            Log.e("Firebase", "ID buku null, tidak bisa hapus")
        }
    }

    private fun toggleEmptyState(isEmpty: Boolean) {
        if (isEmpty) {
            binding.layoutEmptyState.visibility = View.VISIBLE
        } else {
            binding.layoutEmptyState.visibility = View.GONE
        }
    }
}