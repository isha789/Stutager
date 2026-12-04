package cat.ishawaheed.stutager

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData

/**
 * ViewModel managing Task List state and filter criteria.
 */
class TaskListViewModel(application: Application) : AndroidViewModel(application) {

    private val _activeFilters = MutableLiveData(TaskFilters())
    val activeFilters: LiveData<TaskFilters> get() = _activeFilters

    private val _allTasks = MutableLiveData<List<TaskItem>>()
    val allTasks: LiveData<List<TaskItem>> get() = _allTasks

    private val _summaryTasks = MutableLiveData<List<TaskItem>>()
    val summaryTasks: LiveData<List<TaskItem>> get() = _summaryTasks

    init {
        refresh()
    }

    fun setFilters(filters: TaskFilters) {
        _activeFilters.value = filters
        refresh()
    }

    fun refresh() {
        val context = getApplication<Application>()
        val currentFilters = _activeFilters.value ?: TaskFilters()
        val all = TaskRepository.tasks(context)
        _summaryTasks.value = TaskRepository.tasks(context, summary = true)

        val filtered = all.filter { task ->
            val matchQuery = currentFilters.query.isBlank() ||
                    task.title.contains(currentFilters.query, ignoreCase = true) ||
                    task.module.contains(currentFilters.query, ignoreCase = true)
            val matchModule = currentFilters.module.isNullOrBlank() ||
                    task.module.contains(currentFilters.module, ignoreCase = true)
            val matchExam = currentFilters.isExam == null || task.isExam == currentFilters.isExam
            val matchStatus = currentFilters.status.isNullOrBlank() ||
                    task.status.contains(currentFilters.status, ignoreCase = true)
            val matchPriority = currentFilters.priorityIndex == null ||
                    task.priorityIndex == currentFilters.priorityIndex

            matchQuery && matchModule && matchExam && matchStatus && matchPriority
        }
        _allTasks.value = filtered
    }
}
