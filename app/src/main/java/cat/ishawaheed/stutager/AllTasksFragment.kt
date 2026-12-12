package cat.ishawaheed.stutager

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButtonToggleGroup

/** Mostra la llista filtrada i sincronitza la cerca i el tipus amb el formulari de filtres. */
class AllTasksFragment : Fragment(R.layout.fragment_all_tasks) {
    private lateinit var viewModel: TaskListViewModel

    private val filterLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        if (it.resultCode == Activity.RESULT_OK) {
            viewModel.setFilters(TaskFilterContract.read(it.data))
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel = ViewModelProvider(requireActivity())[TaskListViewModel::class.java]

        val list = view.findViewById<RecyclerView>(R.id.recyclerViewAllTasks)
        val empty = view.findViewById<TextView>(R.id.tvEmptyTasks)
        val count = view.findViewById<TextView>(R.id.tvTasksCount)
        val search = view.findViewById<EditText>(R.id.taskSearch)
        val type = view.findViewById<MaterialButtonToggleGroup>(R.id.typeFilterToggleGroup)
        type.allowLabelWrapping()

        val adapter = TaskAdapter(emptyList()) { task ->
            startActivity(Intent(requireContext(), TaskDetailActivity::class.java).apply {
                putExtra(TaskRepository.EXTRA_TASK_ID, task.id)
            })
        }
        list.layoutManager = LinearLayoutManager(requireContext())
        list.adapter = adapter
        view.findViewById<View>(R.id.btnAddActivity).setOnClickListener {
            startActivity(Intent(requireContext(), TaskEditActivity::class.java))
        }

        fun currentFilters() = viewModel.activeFilters.value ?: TaskFilters()

        view.findViewById<View>(R.id.btnFilters).setOnClickListener {
            val intent = Intent(requireContext(), FiltersActivity::class.java)
            filterLauncher.launch(TaskFilterContract.write(intent, currentFilters()))
        }

        // Canviar un filtre ràpid conserva la resta de criteris.
        search.doAfterTextChanged { text ->
            viewModel.setFilters(currentFilters().copy(query = text.toString()))
        }
        type.addOnButtonCheckedListener { group, _, checked ->
            if (checked) viewModel.setFilters(currentFilters().copy(isExam = group.examFilter))
        }
        viewModel.activeFilters.observe(viewLifecycleOwner) { filters ->
            if (search.text.toString() != filters.query) search.setText(filters.query)
            if (type.examFilter != filters.isExam) type.examFilter = filters.isExam
        }
        viewModel.allTasks.observe(viewLifecycleOwner) { tasks ->
            adapter.updateTasks(tasks)
            list.isVisible = tasks.isNotEmpty()
            empty.isVisible = tasks.isEmpty()
            val filtered = currentFilters().hasActiveFilters
            empty.setText(if (filtered) R.string.list_empty_filter_results else R.string.list_empty_tasks)
            val total = resources.getQuantityString(R.plurals.task_count, tasks.size, tasks.size)
            count.text = if (filtered) getString(R.string.filtered_count, total) else total
        }
    }

    override fun onDestroyView() {
        view?.findViewById<RecyclerView>(R.id.recyclerViewAllTasks)?.adapter = null
        super.onDestroyView()
    }
}
