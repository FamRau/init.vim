package com.example.todoapp

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class TaskViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = TaskRepository(TaskDatabase.getDatabase(app).taskDao())
    val allTasks: LiveData<List<Task>> = repo.allTasks

    fun insert(task: Task) = viewModelScope.launch { repo.insert(task) }
    fun update(task: Task) = viewModelScope.launch { repo.update(task) }
    fun delete(task: Task) = viewModelScope.launch { repo.delete(task) }

    fun toggleDone(task: Task) = update(task.copy(isDone = !task.isDone))
}
