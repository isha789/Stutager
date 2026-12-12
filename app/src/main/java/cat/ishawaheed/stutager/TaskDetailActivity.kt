package cat.ishawaheed.stutager

import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.TextViewCompat
import androidx.lifecycle.ViewModelProvider
import com.google.android.material.color.MaterialColors
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder

/** Mostra la tasca seleccionada i ofereix les accions d’edició i eliminació. */
class TaskDetailActivity : AppCompatActivity() {
    private lateinit var task: TaskItem
    private var deleteDialog: AlertDialog? = null
    private lateinit var viewModel: TaskDetailViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel = ViewModelProvider(this)[TaskDetailViewModel::class.java]
        val taskId = intent.getStringExtra(TaskRepository.EXTRA_TASK_ID)
        viewModel.load(taskId)
        val selectedTask = viewModel.uiState.value?.task
        if (selectedTask == null) {
            Toast.makeText(this, R.string.form_task_unavailable, Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        task = selectedTask
        setContentView(R.layout.activity_task_detail)
        applySystemBarInsets()
        viewModel.uiState.observe(this) { state ->
            val deleted = state.deleteSucceeded

            if (deleted != null) {
                val message = if (deleted) {
                    getString(R.string.form_task_deleted, state.task?.title.orEmpty())
                } else {
                    getString(R.string.form_task_unavailable)
                }

                deleteDialog?.dismiss()
                viewModel.onDeleteHandled()
                Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
                finish()

                return@observe
            }
            if (state.unavailable) {
                Toast.makeText(
                    this,
                    R.string.form_task_unavailable,
                    Toast.LENGTH_SHORT
                ).show()
                finish()
            } else {
                state.task?.let { loadedTask ->
                    task = loadedTask
                    renderTask()
                }
            }
        }
        findViewById<ImageView>(R.id.btnBack).setOnClickListener {
            finish()
        }

        findViewById<MaterialButton>(R.id.btnEdit).setOnClickListener {
            val intent = Intent(this, TaskEditActivity::class.java)
            intent.putExtra("is_edit", true)
            intent.putExtra(TaskRepository.EXTRA_TASK_ID, task.id)
            startActivity(intent)
        }

        findViewById<MaterialButton>(R.id.btnDelete).setOnClickListener {
            showDeleteDialog()
        }
        if (savedInstanceState?.getBoolean("delete_dialog_open") == true) showDeleteDialog()
    }

    /** Mostra les dades de la tasca actual: textos, icona, prioritat i estat. */
    private fun renderTask() {
        findViewById<TextView>(R.id.tvTaskTitle).text = task.title
        findViewById<TextView>(R.id.tvTaskStatus).text = task.status
        findViewById<TextView>(R.id.tvTaskDate).text = task.date
        findViewById<TextView>(R.id.tvTaskModule).text = task.module
        findViewById<TextView>(R.id.tvTaskNotes).text = task.notes

        findViewById<ImageView>(R.id.ivDetailTaskType).apply {
            setImageResource(
                if (task.isExam) R.drawable.ic_exam else R.drawable.ic_task
            )
            contentDescription = getString(
                if (task.isExam) R.string.type_examen else R.string.type_treball
            )
        }

        findViewById<TextView>(R.id.tvTaskPriority).apply {
            text = getString(
                R.string.priority_detail,
                getString(task.priorityLabel)
            )

            val priorityColor = themeColor(
                if (task.priorityIndex == 2) {
                    androidx.appcompat.R.attr.colorError
                } else {
                    com.google.android.material.R.attr.colorOnSurfaceVariant
                }
            )

            setTextColor(priorityColor)
            TextViewCompat.setCompoundDrawableTintList(this, ColorStateList.valueOf(priorityColor))
        }

        val (badgeBackground, badgeText) = when (task.badgeType) {
            BadgeType.BLUE -> R.drawable.badge_blue to R.color.badge_blue_text
            BadgeType.GREEN -> R.drawable.badge_green to R.color.badge_green_text
            BadgeType.RED -> R.drawable.badge_red to R.color.badge_red_text
            BadgeType.YELLOW -> R.drawable.badge_yellow to R.color.badge_yellow_text
        }

        findViewById<TextView>(R.id.tvTaskStatus).apply {
            setBackgroundResource(badgeBackground)
            setTextColor(getColor(badgeText))
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putBoolean("delete_dialog_open", deleteDialog?.isShowing == true)
        super.onSaveInstanceState(outState)
    }

    override fun onDestroy() {
        deleteDialog?.dismiss()
        super.onDestroy()
    }

    /** Manté la confirmació oberta després d’un gir i només elimina si es confirma. */
    private fun showDeleteDialog() {
        if (deleteDialog?.isShowing == true) return
        deleteDialog = MaterialAlertDialogBuilder(this)
            .setTitle(R.string.delete_dialog_title_q)
            .setMessage(getString(R.string.delete_dialog_message_target, task.title))
            .setNegativeButton(R.string.cancel_btn, null)
            .setPositiveButton(R.string.delete_btn) { _, _ -> viewModel.deleteTask() }
            .setOnDismissListener { deleteDialog = null }
            .show()
    }

    private fun themeColor(attribute: Int): Int = MaterialColors.getColor(this, attribute, javaClass.simpleName)
}
