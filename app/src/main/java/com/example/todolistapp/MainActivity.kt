package com.example.todolistapp

import android.annotation.SuppressLint
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : AppCompatActivity() {

    private lateinit var taskDbHelper: TaskDatabaseHelper
    private lateinit var taskList: RecyclerView
    private lateinit var taskAdapter: TaskAdapter
    private lateinit var tasks: MutableList<Task>

    @SuppressLint("NotifyDataSetChanged")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        taskDbHelper = TaskDatabaseHelper(this)

        val inputTask: EditText = findViewById(R.id.editTextTask)
        val addButton: Button = findViewById(R.id.buttonAdd)
        taskList = findViewById(R.id.task_list)

        tasks = taskDbHelper.getAllTasks().toMutableList()

        taskAdapter = TaskAdapter(tasks,
            onDeleteClick = { task -> showDeleteConfirmationDialog(task) },
            onEditClick = { task -> showEditTaskDialog(task) }
        )

        taskList.layoutManager = LinearLayoutManager(this)
        taskList.adapter = taskAdapter

        addButton.setOnClickListener {
            val taskTitle = inputTask.text.toString().trim()
            if (taskTitle.isNotEmpty()) {
                taskDbHelper.addTask(taskTitle)
                inputTask.text.clear()
                refreshTaskList()
            }
        }
    }

    private fun showEditTaskDialog(task: Task) {
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Edit Task")

        val input = EditText(this)
        input.setText(task.title)
        input.setSelection(task.title.length)
        builder.setView(input)

        builder.setPositiveButton("Save") { dialog, _ ->
            val newTitle = input.text.toString().trim()
            if (newTitle.isNotEmpty()) {
                taskDbHelper.updateTask(task.id, newTitle)
                refreshTaskList()
            }
            dialog.dismiss()
        }

        builder.setNegativeButton("Cancel") { dialog, _ -> dialog.cancel() }

        builder.show()
    }

    private fun showDeleteConfirmationDialog(task: Task) {
        AlertDialog.Builder(this)
            .setTitle("Delete Task")
            .setMessage("Are you sure you want to delete this task?")
            .setPositiveButton("Delete") { dialog, _ ->
                taskDbHelper.deleteTask(task.id)
                refreshTaskList()
                dialog.dismiss()
            }
            .setNegativeButton("Cancel") { dialog, _ -> dialog.cancel() }
            .show()
    }

    @SuppressLint("NotifyDataSetChanged")
    private fun refreshTaskList() {
        tasks.clear()
        tasks.addAll(taskDbHelper.getAllTasks())
        taskAdapter.notifyDataSetChanged()
    }
}
