package com.example.quizmobile // <-- PASTIKAN INI SAMA DENGAN NAMA PACKAGE KAMU

import com.google.firebase.Timestamp
import com.google.firebase.firestore.Exclude

data class Task(
    // id akan diisi oleh Firestore,
    // @get:Exclude membuat Firestore mengabaikannya saat menulis data
    @get:Exclude var id: String = "",

    val taskName: String = "",
    val isDone: Boolean = false,
    // Gunakan Timestamp untuk kemudahan query di Firestore
    val timestamp: Timestamp = Timestamp.now()
) {
    // Diperlukan empty constructor agar Firestore bisa .toObject()
    constructor() : this("", "", false, Timestamp.now())
}