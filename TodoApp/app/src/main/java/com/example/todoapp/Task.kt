package com.example.todoapp

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

enum class Priority(val label: String, val order: Int) {
    HIGH("Hoch", 0),
    MEDIUM("Mittel", 1),
    LOW("Niedrig", 2)
}

@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val priority: Priority = Priority.MEDIUM,
    val dueDate: LocalDate? = null,
    val isDone: Boolean = false
)
