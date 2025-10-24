package com.example.quizmobile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale
import android.util.Log // Import untuk Log

class TaskViewModel : ViewModel() {

    private val db: FirebaseFirestore = Firebase.firestore
    private val tasksCollection = db.collection("tasks")

    private val _tasks = MutableStateFlow<List<Task>>(emptyList())
    val tasks: StateFlow<List<Task>> = _tasks

    init {
        fetchTasksRealtime()
    }

    private fun fetchTasksRealtime() {
        tasksCollection
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshots, error ->
                if (error != null) {
                    Log.e("DEBUG_CHECK", "Snapshot listener GAGAL: $error") // Log jika error
                    return@addSnapshotListener
                }

                if (snapshots != null) {
                    // vvv INI MATA-MATA #1 vvv
                    Log.d("DEBUG_CHECK", "--- SNAPSHOTLISTENER MENERIMA DATA BARU! Jumlah: ${snapshots.size()} ---")

                    val taskList = snapshots.documents.mapNotNull { doc ->
                        val task = doc.toObject(Task::class.java)
                        task?.id = doc.id
                        task
                    }
                    _tasks.value = taskList
                }
            }
    }

    // (C)reate
    fun addTask(taskName: String) {
        if (taskName.isBlank()) return
        viewModelScope.launch {
            val task = Task(
                taskName = taskName,
                isDone = false,
                timestamp = Timestamp.now()
            )
            tasksCollection.add(task)
                .addOnFailureListener { e ->
                    System.err.println("Error adding document: $e")
                }
        }
    }

    // (U)pdate
    fun updateTaskStatus(taskId: String, isDone: Boolean) {
        Log.d("DEBUG_CHECK", "Mencoba update task ID: $taskId menjadi $isDone")
        viewModelScope.launch {
            tasksCollection.document(taskId)
                .update("isDone", isDone)
                .addOnSuccessListener {
                    // vvv INI MATA-MATA #2 vvv
                    Log.e("DEBUG_CHECK", "--- SUKSES UPDATE! (Write) ---")
                }
                .addOnFailureListener { e ->
                    Log.e("DEBUG_CHECK", "--- GAGAL UPDATE! Error: ${e.message} ---", e)
                }
        }
    } // <-- INI KURUNG } YANG HILANG DI KODEMU

    // (D)elete
    fun deleteTask(taskId: String) {
        viewModelScope.launch {
            tasksCollection.document(taskId)
                .delete()
                .addOnFailureListener { e ->
                    System.err.println("Error deleting document: $e")
                }
        }
    }

    // Helper untuk format tanggal
    fun formatTimestamp(timestamp: Timestamp): String {
        try {
            val sdf = SimpleDateFormat("dd/MM/yyyy - HH:mm", Locale.getDefault())
            return sdf.format(timestamp.toDate())
        } catch (e: Exception) {
            return "Invalid Date"
        }
    }
}