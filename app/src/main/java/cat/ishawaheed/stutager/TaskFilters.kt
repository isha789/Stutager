package cat.ishawaheed.stutager

/**
 * Criteris de la llista de tasques. Una cerca buida i un selector amb valor `null`
 * admeten tots els valors del camp corresponent.
 *
 * [module] i [status] són els textos de la tasca. [isExam] val `true` per als exàmens
 * i `false` per als treballs. [priorityIndex] val 0 per a baixa, 1 per a mitjana i 2 per a alta.
 */
data class TaskFilters(
    val query: String = "",
    val module: String? = null,
    val isExam: Boolean? = null,
    val status: String? = null,
    val priorityIndex: Int? = null
) {
    val hasActiveFilters: Boolean
        get() = query.isNotBlank() || module != null || isExam != null ||
            status != null || priorityIndex != null
}
