package cat.ishawaheed.stutager

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData

data class TaskEditUiState(
    val titleRequired: Boolean = false,
    val saveResult: TaskSaveResult? = null
)

enum class TaskSaveResult {
    CREATED,
    UPDATED,
    UNAVAILABLE
}

/** Valida el títol, desa la tasca al repositori i comunica el resultat al formulari. */
class TaskEditViewModel(application: Application) : AndroidViewModel(application) {
    private val _uiState = MutableLiveData(TaskEditUiState())

    val uiState: LiveData<TaskEditUiState> = _uiState

    fun findTask(taskId: String): TaskItem? {
        return TaskRepository.find(
            getApplication<Application>(),
            taskId
        )
    }

    fun validateTitle(rawTitle: String): Boolean {
        // Detecta si el títol queda buit després de treure els espais dels extrems.
        val titleRequired = rawTitle.trim().isEmpty()

        _uiState.value = TaskEditUiState(
            titleRequired = titleRequired
        )

        return !titleRequired
    }

    /** Evita repetir el missatge i el tancament quan es torna a observar l’estat. */
    fun onSaveHandled() {
        val currentState = _uiState.value ?: return

        _uiState.value = currentState.copy(
            saveResult = null
        )
    }

    fun saveTask(task: TaskItem, isEditing: Boolean) {
        if (!validateTitle(task.title)) return

        val context = getApplication<Application>()

        val result = if (isEditing) {
            if (TaskRepository.update(context, task)) {
                TaskSaveResult.UPDATED
            } else {
                TaskSaveResult.UNAVAILABLE
            }
        } else {
            TaskRepository.add(context, task)
            TaskSaveResult.CREATED
        }

        _uiState.value = TaskEditUiState(
            saveResult = result
        )
    }

    fun badgeForStatus(statusPosition: Int): BadgeType {
        return when (statusPosition) {
            1 -> BadgeType.BLUE
            2 -> BadgeType.GREEN
            else -> BadgeType.YELLOW
        }
    }

    fun buildTask(
        title: String,
        module: String,
        date: String,
        status: String,
        isExam: Boolean,
        badgeType: BadgeType,
        id: String,
        notes: String,
        priorityIndex: Int
    ): TaskItem {
        return TaskItem(
            title = title.trim(),
            module = module,
            date = date.trim(),
            status = status,
            isExam = isExam,
            badgeType = badgeType,
            id = id,
            notes = notes.trim(),
            priorityIndex = priorityIndex
        )
    }
}
