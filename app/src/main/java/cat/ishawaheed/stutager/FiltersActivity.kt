package cat.ishawaheed.stutager

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.ImageButton
import android.widget.TextView
import android.widget.LinearLayout
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import com.google.android.material.button.MaterialButton
import com.google.android.material.button.MaterialButtonToggleGroup
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat


/**
 * FiltersActivity
 *
 * Activity responsible for managing the search and filter screen for activities.
 *
 * Allows filtering tasks by search text, Module, Type, Status, and Priority,
 * providing options to reset form fields and apply active filters.
 */
class FiltersActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_filters)
        findViewById<MaterialButtonToggleGroup>(R.id.typeFilterToggleGroup).allowLabelWrapping()
        //findViewById<LinearLayout>(R.id.firstFilterResult).stackResultWhenConstrained()
        //findViewById<LinearLayout>(R.id.secondFilterResult).stackResultWhenConstrained()

        val initialFilters = TaskFilterContract.read(intent)

        val filtersContent = findViewById<View>(R.id.filtersContent)

// Guardem el padding definit a l’XML abans d’aplicar els insets.
        val initialLeft = filtersContent.paddingLeft
        val initialTop = filtersContent.paddingTop
        val initialRight = filtersContent.paddingRight
        val initialBottom = filtersContent.paddingBottom

        ViewCompat.setOnApplyWindowInsetsListener(filtersContent) { v, insets ->
            val systemBars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime()
            )

            v.setPadding(
                initialLeft + systemBars.left,
                initialTop + systemBars.top,
                initialRight + systemBars.right,
                initialBottom + systemBars.bottom
            )

            insets
        }

        // Referències als elements del formulari de filtres
        val filterSearchEditText = findViewById<EditText>(R.id.filterSearchEditText)
        if (savedInstanceState == null) {
            filterSearchEditText.setText(initialFilters.query)
        }

        val moduleFilterSpinner = findViewById<Spinner>(R.id.moduleFilterSpinner)
        if (savedInstanceState == null) {
            val modulePosition = (0 until moduleFilterSpinner.count)
                .firstOrNull { position ->
                    val option = moduleFilterSpinner
                        .getItemAtPosition(position)
                        .toString()

                    getString(R.string.form_module_value, option) ==
                            initialFilters.module
                } ?: 1

            moduleFilterSpinner.setSelection(modulePosition)

        }
            val statusFilterSpinner = findViewById<Spinner>(R.id.statusFilterSpinner)

        val statusOptions = resources
            .getStringArray(R.array.filter_status_options)
            .drop(1)

        val statusAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            statusOptions
        )

        statusAdapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        statusFilterSpinner.adapter = statusAdapter
        if (savedInstanceState == null) {
            val statusPosition = statusOptions
                .indexOf(initialFilters.status)
                .let { position ->
                    if (position == -1) 0 else position
                }

            statusFilterSpinner.setSelection(statusPosition)
        }
        val priorityFilterSpinner = findViewById<Spinner>(R.id.priorityFilterSpinner)
        if (savedInstanceState == null) {
            val priorityPosition = when (initialFilters.priorityIndex) {
                2 -> 1    // Alta
                1 -> 2    // Mitjana
                0 -> 3    // Baixa
                else -> 0 // Totes
            }

            priorityFilterSpinner.setSelection(priorityPosition)
        }
        val typeFilterToggleGroup = findViewById<MaterialButtonToggleGroup>(R.id.typeFilterToggleGroup)
        if (savedInstanceState == null) {
            val typeButtonId = when (initialFilters.isExam) {
                true -> R.id.typeFilterExamsButton
                false -> R.id.typeFilterWorksButton
                null -> R.id.typeFilterAllButton
            }

            typeFilterToggleGroup.check(typeButtonId)
        }

        // Botó de retorn enrere
        findViewById<ImageButton>(R.id.backFiltersButton)?.setOnClickListener {
            finish()
        }

        // Botó de netejar filtres
        findViewById<MaterialButton>(R.id.clearFiltersButton)?.setOnClickListener {
            filterSearchEditText?.setText("")
            moduleFilterSpinner?.setSelection(1)
            statusFilterSpinner?.setSelection(0)
            priorityFilterSpinner?.setSelection(0)
            typeFilterToggleGroup?.check(R.id.typeFilterAllButton)
            Toast.makeText(this, R.string.form_filters_reset, Toast.LENGTH_SHORT).show()
        }

        // Botó d'aplicar filtres
        findViewById<MaterialButton>(R.id.applyFiltersButton)?.setOnClickListener {
            // 1. Llegim la cerca
            val query = filterSearchEditText.text.toString().trim()
            // 2. Llegim el mòdul seleccionat
            val selectedModule = moduleFilterSpinner.selectedItem.toString()

            val module = if (moduleFilterSpinner.selectedItemPosition == 1) {
                null
            } else {
                selectedModule
            }

            val isExam = when (typeFilterToggleGroup.checkedButtonId) {
                R.id.typeFilterWorksButton -> false
                R.id.typeFilterExamsButton -> true
                else -> null
            }

            val priorityIndex = when (priorityFilterSpinner.selectedItemPosition) {
                1 -> 2    // Alta
                2 -> 1    // Mitjana
                3 -> 0    // Baixa
                else -> null  // Totes
            }

            val status = if (statusFilterSpinner.selectedItemPosition == 0) {
                null
            } else {
                statusFilterSpinner.selectedItem.toString()
            }
            // 3. Creem les opcions de filtratge
            //val filters = TaskFilters(query = query)
            val filters = TaskFilters(
                query = query,
                module = module?.let {
                    getString(R.string.form_module_value, it)
                },
                isExam = isExam,
                priorityIndex = priorityIndex,
                status = status
            )
            /*
            Toast.makeText(this, R.string.form_filters_demo, Toast.LENGTH_SHORT).show()
            * */
            setResult(RESULT_OK, TaskFilterContract.write(Intent(), filters))

            finish()
        }
    }
/*
    override fun onResume() {
        super.onResume()
        val results = listOf(R.id.firstFilterResult to "prototip", R.id.secondFilterResult to "accessibility")
        var count = 0
        for ((viewId, taskId) in results) {
            val row = findViewById<View>(viewId)
            val exists = TaskRepository.find(this, taskId) != null
            row.visibility = if (exists) View.VISIBLE else View.GONE
            if (exists) count++
        }
        findViewById<TextView>(R.id.tvFilterResultsCount).text = resources.getQuantityString(
            R.plurals.filter_result_count, count, count
        )
    }

 */
}
