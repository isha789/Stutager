package cat.ishawaheed.stutager

import android.content.Intent

/**
 * Transport helpers for encoding and decoding TaskFilters in Intent extras.
 */
object TaskFilterContract {
    const val EXTRA_QUERY = "extra_filter_query"
    const val EXTRA_MODULE = "extra_filter_module"
    const val EXTRA_IS_EXAM = "extra_filter_is_exam"
    const val EXTRA_STATUS = "extra_filter_status"
    const val EXTRA_PRIORITY = "extra_filter_priority"

    fun write(intent: Intent, filters: TaskFilters): Intent {
        return intent.apply {
            putExtra(EXTRA_QUERY, filters.query)
            putExtra(EXTRA_MODULE, filters.module)
            if (filters.isExam != null) putExtra(EXTRA_IS_EXAM, filters.isExam)
            putExtra(EXTRA_STATUS, filters.status)
            if (filters.priorityIndex != null) putExtra(EXTRA_PRIORITY, filters.priorityIndex)
        }
    }

    fun read(intent: Intent?): TaskFilters {
        if (intent == null) return TaskFilters()
        val query = intent.getStringExtra(EXTRA_QUERY) ?: ""
        val module = intent.getStringExtra(EXTRA_MODULE)
        val isExam = if (intent.hasExtra(EXTRA_IS_EXAM)) intent.getBooleanExtra(EXTRA_IS_EXAM, false) else null
        val status = intent.getStringExtra(EXTRA_STATUS)
        val priorityIndex = if (intent.hasExtra(EXTRA_PRIORITY)) intent.getIntExtra(EXTRA_PRIORITY, -1) else null
        return TaskFilters(
            query = query,
            module = if (module == "Tots els mòduls") null else module,
            isExam = isExam,
            status = if (status == "Tots els estats") null else status,
            priorityIndex = if (priorityIndex == -1) null else priorityIndex
        )
    }
}
