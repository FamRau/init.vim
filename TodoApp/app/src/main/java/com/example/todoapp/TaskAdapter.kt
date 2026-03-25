package com.example.todoapp

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.todoapp.databinding.ItemTaskBinding
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

class TaskAdapter(
    private val onCheckedChange: (Task) -> Unit,
    private val onItemClick: (Task) -> Unit,
    private val onItemLongClick: (Task) -> Unit
) : ListAdapter<Task, TaskAdapter.TaskViewHolder>(DIFF_CALLBACK) {

    companion object {
        private val DATE_FMT = DateTimeFormatter.ofPattern("dd.MM.yyyy", Locale.GERMAN)

        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<Task>() {
            override fun areItemsTheSame(a: Task, b: Task) = a.id == b.id
            override fun areContentsTheSame(a: Task, b: Task) = a == b
        }
    }

    inner class TaskViewHolder(private val binding: ItemTaskBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(task: Task) {
            binding.checkboxDone.setOnCheckedChangeListener(null)
            binding.checkboxDone.isChecked = task.isDone

            binding.textTitle.text = task.title
            binding.textDueDate.text = task.dueDate?.format(DATE_FMT) ?: "Kein Datum"

            // Priority chip color + label
            val (colorRes, icon) = when (task.priority) {
                Priority.HIGH   -> Pair(R.color.priority_high,   "!")
                Priority.MEDIUM -> Pair(R.color.priority_medium, "~")
                Priority.LOW    -> Pair(R.color.priority_low,    "↓")
            }
            binding.chipPriority.text = "${icon} ${task.priority.label}"
            binding.chipPriority.setChipBackgroundColorResource(colorRes)

            // Strike-through + dim for completed tasks
            if (task.isDone) {
                binding.textTitle.paintFlags =
                    binding.textTitle.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
                binding.root.alpha = 0.5f
            } else {
                binding.textTitle.paintFlags =
                    binding.textTitle.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
                binding.root.alpha = 1f
            }

            // Overdue highlight
            val isOverdue = !task.isDone &&
                task.dueDate != null &&
                task.dueDate.isBefore(LocalDate.now())
            binding.textDueDate.setTextColor(
                ContextCompat.getColor(
                    binding.root.context,
                    if (isOverdue) R.color.overdue else R.color.date_normal
                )
            )

            binding.checkboxDone.setOnCheckedChangeListener { _, _ -> onCheckedChange(task) }
            binding.root.setOnClickListener { onItemClick(task) }
            binding.root.setOnLongClickListener { onItemLongClick(task); true }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val binding = ItemTaskBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TaskViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
}
