package com.regita.r223

data class Book(
    var id: String? = null,
    var title: String = "",
    var description: String = "",
    var date: String = "",
    var isCompleted: Boolean = false
)