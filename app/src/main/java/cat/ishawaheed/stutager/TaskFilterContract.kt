package cat.ishawaheed.stutager

import android.content.Intent

/** Transporta els filtres entre pantalles amb extres de text, booleans i enters. */
object TaskFilterContract {
    private const val PREFIX = "cat.ishawaheed.stutager.filters."
    private const val EXTRA_QUERY = PREFIX + "QUERY"
    private const val EXTRA_MODULE = PREFIX + "MODULE"
    private const val EXTRA_IS_EXAM = PREFIX + "IS_EXAM"
    private const val EXTRA_STATUS = PREFIX + "STATUS"
    private const val EXTRA_PRIORITY_INDEX = PREFIX + "PRIORITY_INDEX"
    private val priorityIndices = 0..2

    /** Actualitza el mateix [Intent] i esborra els extres dels selectors desactivats. */
    fun write(intent: Intent, filters: TaskFilters): Intent {
        intent.putExtra(EXTRA_QUERY, filters.query)
        intent.removeExtra(EXTRA_MODULE)
        intent.removeExtra(EXTRA_IS_EXAM)
        intent.removeExtra(EXTRA_STATUS)
        intent.removeExtra(EXTRA_PRIORITY_INDEX)

        filters.module?.let { intent.putExtra(EXTRA_MODULE, it) }
        filters.isExam?.let { intent.putExtra(EXTRA_IS_EXAM, it) }
        filters.status?.let { intent.putExtra(EXTRA_STATUS, it) }
        filters.priorityIndex?.takeIf { it in priorityIndices }?.let {
            intent.putExtra(EXTRA_PRIORITY_INDEX, it)
        }
        return intent
    }

    /** Un selector absent o una prioritat fora de rang admet tots els valors del camp. */
    fun read(intent: Intent?): TaskFilters {
        if (intent == null) return TaskFilters()
        return TaskFilters(
            query = intent.getStringExtra(EXTRA_QUERY).orEmpty(),
            module = intent.getStringExtra(EXTRA_MODULE),
            isExam = if (intent.hasExtra(EXTRA_IS_EXAM)) {
                intent.getBooleanExtra(EXTRA_IS_EXAM, false)
            } else {
                null
            },
            status = intent.getStringExtra(EXTRA_STATUS),
            priorityIndex = intent.getIntExtra(EXTRA_PRIORITY_INDEX, -1)
                .takeIf { it in priorityIndices }
        )
    }
}
