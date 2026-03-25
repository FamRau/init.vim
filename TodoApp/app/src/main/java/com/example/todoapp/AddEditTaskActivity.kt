package com.example.todoapp

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatActivity
import com.example.todoapp.databinding.ActivityAddEditTaskBinding
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Calendar
import java.util.Locale

class AddEditTaskActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_TASK_ID  = "task_id"
        const val EXTRA_TITLE    = "title"
        const val EXTRA_PRIORITY = "priority"
        const val EXTRA_DUE_DATE = "due_date"
        const val EXTRA_IS_DONE  = "is_done"
    }

    private lateinit var binding: ActivityAddEditTaskBinding
    private var selectedDate: LocalDate? = null
    private val dateFmt = DateTimeFormatter.ofPattern("dd.MM.yyyy", Locale.GERMAN)
    private var editingId = 0L
    private var isDone = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddEditTaskBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Priority spinner
        val priorities = Priority.values().map { it.label }
        val spinnerAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, priorities)
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerPriority.adapter = spinnerAdapter

        // Populate fields if editing
        intent?.let { i ->
            editingId = i.getLongExtra(EXTRA_TASK_ID, 0L)
            isDone    = i.getBooleanExtra(EXTRA_IS_DONE, false)

            i.getStringExtra(EXTRA_TITLE)?.let { binding.editTitle.setText(it) }

            val priorityName = i.getStringExtra(EXTRA_PRIORITY) ?: Priority.MEDIUM.name
            val idx = Priority.values().indexOfFirst { it.name == priorityName }
            if (idx >= 0) binding.spinnerPriority.setSelection(idx)

            i.getStringExtra(EXTRA_DUE_DATE)?.let { ds ->
                selectedDate = LocalDate.parse(ds)
                binding.buttonPickDate.text = selectedDate!!.format(dateFmt)
            }
        }

        val isEdit = editingId != 0L
        title = if (isEdit) "Aufgabe bearbeiten" else "Neue Aufgabe"

        binding.buttonPickDate.setOnClickListener { showDatePicker() }

        binding.buttonClearDate.setOnClickListener {
            selectedDate = null
            binding.buttonPickDate.text = "Datum wählen"
        }

        binding.buttonSave.setOnClickListener { save() }
        binding.buttonCancel.setOnClickListener { finish() }
    }

    private fun showDatePicker() {
        val cal = Calendar.getInstance()
        selectedDate?.let {
            cal.set(it.year, it.monthValue - 1, it.dayOfMonth)
        }
        DatePickerDialog(
            this,
            { _, year, month, day ->
                selectedDate = LocalDate.of(year, month + 1, day)
                binding.buttonPickDate.text = selectedDate!!.format(dateFmt)
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun save() {
        val title = binding.editTitle.text.toString().trim()
        if (title.isEmpty()) {
            binding.editTitle.error = "Bitte Bezeichnung eingeben"
            return
        }
        val priority = Priority.values()[binding.spinnerPriority.selectedItemPosition]

        val result = Intent().apply {
            putExtra(EXTRA_TASK_ID,  editingId)
            putExtra(EXTRA_TITLE,    title)
            putExtra(EXTRA_PRIORITY, priority.name)
            putExtra(EXTRA_DUE_DATE, selectedDate?.toString())
            putExtra(EXTRA_IS_DONE,  isDone)
        }
        setResult(RESULT_OK, result)
        finish()
    }
}
