package cat.ishawaheed.stutager

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.map

/**
 * Comparteix l'estat de les dues llistes. Usa [Application] per inicialitzar
 * el repositori amb el context de l'aplicació, sense retenir cap pantalla.
 */
class TaskListViewModel(application: Application) : AndroidViewModel(application) {
    private val _activeFilters = MutableLiveData(TaskFilters())
    private val _allTasks = MediatorLiveData<List<TaskItem>>()

    /** Els filtres actuals es consulten aquí i es canvien amb [setFilters]. */
    val activeFilters: LiveData<TaskFilters> = _activeFilters
    val allTasks: LiveData<List<TaskItem>> = _allTasks

    /** El resum es calcula amb totes les tasques, independentment dels filtres actius. */
    val summaryTasks: LiveData<List<TaskItem>> =
        TaskRepository.taskChanges.map { TaskRepository.summaryOf(it) }

    init {
        TaskRepository.tasks(application)
        _allTasks.addSource(TaskRepository.taskChanges) { refreshAllTasks() }
        _allTasks.addSource(activeFilters) { refreshAllTasks() }
    }

    /** Publica els filtres seleccionats perquè es torni a calcular la llista general. */
    fun setFilters(filters: TaskFilters) {
        if (_activeFilters.value != filters) _activeFilters.value = filters
    }

    /** Amb observadors actius, torna a filtrar el conjunt complet quan canvia una font. */
    private fun refreshAllTasks() {
        val tasks = TaskRepository.taskChanges.value ?: return
        val filters = _activeFilters.value ?: return
        _allTasks.value = filterTasks(tasks, filters)
    }

    /**
     * La cerca pot coincidir amb el títol o el mòdul. Cada selector actiu
     * també ha de coincidir. [filter] conserva l'ordre de la llista original.
     */
    private fun filterTasks(tasks: List<TaskItem>, filters: TaskFilters): List<TaskItem> {
        val query = filters.query.trim()
        return tasks.filter { task ->
            val matchesQuery = query.isEmpty() ||
                task.title.contains(query, ignoreCase = true) ||
                task.module.contains(query, ignoreCase = true)
            val matchesModule = filters.module == null ||
                task.module.equals(filters.module, ignoreCase = true)
            val matchesType = filters.isExam == null || task.isExam == filters.isExam
            val matchesStatus = filters.status == null ||
                task.status.equals(filters.status, ignoreCase = true)
            val matchesPriority = filters.priorityIndex == null ||
                task.priorityIndex == filters.priorityIndex
            matchesQuery && matchesModule && matchesType && matchesStatus && matchesPriority
        }
    }
}
