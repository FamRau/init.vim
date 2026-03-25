package com.example.todoapp

import android.content.Intent
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.todoapp.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: TaskViewModel by viewModels()
    private lateinit var adapter: TaskAdapter

    private val addEditLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val data = result.data ?: return@registerForActivityResult
            val id        = data.getLongExtra(AddEditTaskActivity.EXTRA_TASK_ID, 0L)
            val title     = data.getStringExtra(AddEditTaskActivity.EXTRA_TITLE) ?: return@registerForActivityResult
            val priority  = Priority.valueOf(data.getStringExtra(AddEditTaskActivity.EXTRA_PRIORITY) ?: Priority.MEDIUM.name)
            val dueDateStr = data.getStringExtra(AddEditTaskActivity.EXTRA_DUE_DATE)
            val dueDate   = dueDateStr?.let { java.time.LocalDate.parse(it) }
            val isDone    = data.getBooleanExtra(AddEditTaskActivity.EXTRA_IS_DONE, false)

            val task = Task(id = id, title = title, priority = priority, dueDate = dueDate, isDone = isDone)
            if (id == 0L) viewModel.insert(task) else viewModel.update(task)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)

        adapter = TaskAdapter(
            onCheckedChange = { viewModel.toggleDone(it) },
            onItemClick     = { openEditTask(it) },
            onItemLongClick = { confirmDelete(it) }
        )
        binding.recyclerView.adapter = adapter

        viewModel.allTasks.observe(this) { tasks ->
            adapter.submitList(tasks)
            binding.emptyView.visibility =
                if (tasks.isEmpty()) android.view.View.VISIBLE else android.view.View.GONE
        }

        binding.fabAdd.setOnClickListener { openAddTask() }
    }

    private fun openAddTask() {
        addEditLauncher.launch(Intent(this, AddEditTaskActivity::class.java))
    }

    private fun openEditTask(task: Task) {
        val intent = Intent(this, AddEditTaskActivity::class.java).apply {
            putExtra(AddEditTaskActivity.EXTRA_TASK_ID, task.id)
            putExtra(AddEditTaskActivity.EXTRA_TITLE, task.title)
            putExtra(AddEditTaskActivity.EXTRA_PRIORITY, task.priority.name)
            putExtra(AddEditTaskActivity.EXTRA_DUE_DATE, task.dueDate?.toString())
            putExtra(AddEditTaskActivity.EXTRA_IS_DONE, task.isDone)
        }
        addEditLauncher.launch(intent)
    }

    private fun confirmDelete(task: Task) {
        AlertDialog.Builder(this)
            .setTitle("Aufgabe löschen")
            .setMessage("\"${task.title}\" wirklich löschen?")
            .setPositiveButton("Löschen") { _, _ -> viewModel.delete(task) }
            .setNegativeButton("Abbrechen", null)
            .show()
    }
}
