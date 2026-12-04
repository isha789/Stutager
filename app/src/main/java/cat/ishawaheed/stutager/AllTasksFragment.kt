package cat.ishawaheed.stutager

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton

/**
 * Fragment displaying all tasks list with filter result integration.
 *
 * Observes [TaskListViewModel] for dataset changes, manages empty state feedback
 * for unfiltered vs filtered lists, and handles FiltersActivity result callbacks.
 */
class AllTasksFragment : Fragment() {

    private lateinit var viewModel: TaskListViewModel
    private var taskAdapter: TaskAdapter? = null
    private lateinit var filterLauncher: ActivityResultLauncher<Intent>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Register Activity Result launcher for FiltersActivity
        filterLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val filters = TaskFilterContract.read(result.data)
                viewModel.setFilters(filters)
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_all_tasks, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        view.findViewById<LinearLayout>(R.id.activityTabs).fitTabLabels()

        // Obtain Activity-scoped TaskListViewModel
        viewModel = ViewModelProvider(requireActivity())[TaskListViewModel::class.java]

        val recyclerView = view.findViewById<RecyclerView>(R.id.recyclerViewAllTasks)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        // Initialize TaskAdapter with click handler passing EXTRA_TASK_ID
        taskAdapter = TaskAdapter(emptyList()) { task ->
            val intent = Intent(requireContext(), TaskDetailActivity::class.java).apply {
                putExtra(TaskRepository.EXTRA_TASK_ID, task.id)
            }
            startActivity(intent)
        }
        recyclerView.adapter = taskAdapter

        // Floating action button opening TaskEditActivity
        view.findViewById<FloatingActionButton>(R.id.btnAddActivity).setOnClickListener {
            val intent = Intent(requireContext(), TaskEditActivity::class.java).apply {
                putExtra("is_edit", false)
            }
            startActivity(intent)
        }

        // Filters button opening FiltersActivity via Activity Result launcher
        view.findViewById<View>(R.id.btnFilters)?.setOnClickListener {
            val currentFilters = viewModel.activeFilters.value ?: TaskFilters()
            val intent = Intent(requireContext(), FiltersActivity::class.java)
            TaskFilterContract.write(intent, currentFilters)
            filterLauncher.launch(intent)
        }

        // Observe LiveData allTasks from shared TaskListViewModel
        viewModel.allTasks.observe(viewLifecycleOwner) { tasks ->
            taskAdapter?.updateTasks(tasks)
            val rv = view.findViewById<View>(R.id.recyclerViewAllTasks)
            val tvEmpty = view.findViewById<TextView>(R.id.tvEmptyTasks)
            val tvCount = view.findViewById<TextView>(R.id.tvTasksCount)

            rv?.isVisible = tasks.isNotEmpty()
            tvEmpty?.isVisible = tasks.isEmpty()

            // Distinguish empty states: no system tasks vs no matching filter results
            if (tasks.isEmpty() && tvEmpty != null) {
                val currentFilters = viewModel.activeFilters.value ?: TaskFilters()
                val isFilterActive = currentFilters.query.isNotBlank() ||
                        currentFilters.module != null ||
                        currentFilters.isExam != null ||
                        currentFilters.status != null ||
                        currentFilters.priorityIndex != null

                tvEmpty.text = getString(
                    if (isFilterActive) R.string.list_empty_filter_results
                    else R.string.list_empty_tasks
                )
            }

            tvCount?.text = resources.getQuantityString(R.plurals.task_count, tasks.size, tasks.size)
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refresh()
    }

    override fun onDestroyView() {
        view?.findViewById<RecyclerView>(R.id.recyclerViewAllTasks)?.adapter = null
        taskAdapter = null
        super.onDestroyView()
    }
}
