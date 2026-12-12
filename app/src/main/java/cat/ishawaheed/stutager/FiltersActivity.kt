package cat.ishawaheed.stutager

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButtonToggleGroup

/** Prepara una còpia dels filtres. Només Aplica envia els canvis a la llista. */
class FiltersActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_filters)
        applySystemBarInsets()

        val search = findViewById<EditText>(R.id.filterSearchEditText)
        val module = findViewById<Spinner>(R.id.moduleFilterSpinner)
        val status = findViewById<Spinner>(R.id.statusFilterSpinner)
        val priority = findViewById<Spinner>(R.id.priorityFilterSpinner)
        val type = findViewById<MaterialButtonToggleGroup>(R.id.typeFilterToggleGroup)
        type.allowLabelWrapping()

        // La primera opció de cada selector admet tots els valors.
        fun showFilters(filters: TaskFilters) {
            search.setText(filters.query)
            type.examFilter = filters.isExam
            module.setSelection((1 until module.count).firstOrNull {
                getString(R.string.form_module_value, module.getItemAtPosition(it))
                    .equals(filters.module, ignoreCase = true)
            } ?: 0)
            status.setSelection((1 until status.count).firstOrNull {
                status.getItemAtPosition(it) == filters.status
            } ?: 0)
            priority.setSelection((filters.priorityIndex ?: -1) + 1)
        }

        // En girar la pantalla, Android restaura els camps encara pendents d'aplicar.
        if (savedInstanceState == null) showFilters(TaskFilterContract.read(intent))

        findViewById<View>(R.id.backFiltersButton).setOnClickListener { finish() }
        findViewById<View>(R.id.clearFiltersButton).setOnClickListener {
            showFilters(TaskFilters())
            Toast.makeText(this, R.string.form_filters_reset, Toast.LENGTH_SHORT).show()
        }
        findViewById<View>(R.id.applyFiltersButton).setOnClickListener {
            val filters = TaskFilters(
                query = search.text.toString().trim(),
                module = if (module.selectedItemPosition == 0) null
                    else getString(R.string.form_module_value, module.selectedItem),
                isExam = type.examFilter,
                status = if (status.selectedItemPosition == 0) null else status.selectedItem.toString(),
                priorityIndex = priority.selectedItemPosition.takeIf { it > 0 }?.minus(1)
            )
            setResult(RESULT_OK, TaskFilterContract.write(Intent(), filters))
            finish()
        }
    }
}

/** Comparteix la correspondència entre botons i tipus amb la llista general. */
internal var MaterialButtonToggleGroup.examFilter: Boolean?
    get() = when (checkedButtonId) {
        R.id.typeFilterWorksButton -> false
        R.id.typeFilterExamsButton -> true
        else -> null
    }
    set(value) {
        check(when (value) {
            true -> R.id.typeFilterExamsButton
            false -> R.id.typeFilterWorksButton
            null -> R.id.typeFilterAllButton
        })
    }
