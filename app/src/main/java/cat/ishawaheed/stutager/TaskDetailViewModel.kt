package cat.ishawaheed.stutager

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData

data class TaskDetailUiState(
    val task: TaskItem? = null,
    val unavailable: Boolean = false,
    val deleteSucceeded: Boolean? = null
)
/**
 * Gestiona les dades i l'eliminació de la tasca seleccionada.
 *
 * Observa els canvis del repositori i publica l'estat del detall.
 * Durant una eliminació pròpia, evita interpretar la desaparició
 * de la tasca com un error de disponibilitat.
 *
 * L'Activity gestiona la representació, el diàleg i la navegació.
 */
class TaskDetailViewModel(
    application: Application
) : AndroidViewModel(application) {
    private val _uiState = MediatorLiveData(TaskDetailUiState())
    private var selectedTaskId: String? = null
    private var deletionInProgress = false
    val uiState: LiveData<TaskDetailUiState> = _uiState
    init {
        _uiState.addSource(TaskRepository.taskChanges) { tasks ->
            val taskId = selectedTaskId ?: return@addSource
            val currentState = _uiState.value ?: return@addSource

            if (deletionInProgress || currentState.deleteSucceeded != null) {
                return@addSource
            }

            val updatedTask = tasks.firstOrNull { it.id == taskId }

            _uiState.value = currentState.copy(
                task = updatedTask,
                unavailable = updatedTask == null
            )
        }
    }

    fun load(taskId: String?) {
        selectedTaskId = taskId
        val task = taskId?.let { id ->
            TaskRepository.find(
                getApplication<Application>(),
                id
            )
        }

        _uiState.value = TaskDetailUiState(
            task = task,
            unavailable = task == null
        )
    }

    fun deleteTask() {
        val currentState = _uiState.value ?: return
        val currentTask = currentState.task ?: return

        deletionInProgress = true

        try {
            val deleted = TaskRepository.delete(
                getApplication<Application>(),
                currentTask.id
            )

            _uiState.value = currentState.copy(
                deleteSucceeded = deleted
            )
        } finally {
            deletionInProgress = false
        }
    }

    fun onDeleteHandled() {
        val currentState = _uiState.value ?: return

        _uiState.value = currentState.copy(
            deleteSucceeded = null
        )
    }
}