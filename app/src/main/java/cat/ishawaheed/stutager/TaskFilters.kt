package cat.ishawaheed.stutager

/**
 * Filter parameters for querying task lists.
 */
data class TaskFilters(
    val query: String = "",
    val module: String? = null,
    val isExam: Boolean? = null,
    val status: String? = null,
    val priorityIndex: Int? = null
)
