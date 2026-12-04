package cat.ishawaheed.stutager

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton

/**
 * Fragment displaying the active summary task cards list.
 *
 * Observes [TaskListViewModel] scoped to MainActivity to maintain live updates
 * on creation, modification, or deletion of tasks across fragment navigation.
 */
class SummaryFragment : Fragment() {

    private lateinit var viewModel: TaskListViewModel
    private var taskAdapter: TaskAdapter? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_summary, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        view.findViewById<LinearLayout>(R.id.activityTabs).fitTabLabels()

        // Obtain Activity-scoped TaskListViewModel
        viewModel = ViewModelProvider(requireActivity())[TaskListViewModel::class.java]

        val recyclerView = view.findViewById<RecyclerView>(R.id.recyclerViewTasks)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        // Initialize TaskAdapter with click handler passing EXTRA_TASK_ID
        taskAdapter = TaskAdapter(emptyList()) { task ->
            val intent = Intent(requireContext(), TaskDetailActivity::class.java).apply {
                putExtra(TaskRepository.EXTRA_TASK_ID, task.id)
            }
            startActivity(intent)
        }
        recyclerView.adapter = taskAdapter

        // Floating button action opening TaskEditActivity in creation mode
        view.findViewById<FloatingActionButton>(R.id.btnAddActivity).setOnClickListener {
            val intent = Intent(requireContext(), TaskEditActivity::class.java).apply {
                putExtra("is_edit", false)
            }
            startActivity(intent)
        }

        // Observe LiveData summaryTasks from shared TaskListViewModel
        viewModel.summaryTasks.observe(viewLifecycleOwner) { tasks ->
            taskAdapter?.updateTasks(tasks)
            val rv = view.findViewById<View>(R.id.recyclerViewTasks)
            val tvEmpty = view.findViewById<View>(R.id.tvEmptyTasks)
            val tvCount = view.findViewById<TextView>(R.id.tvTasksCount)

            rv?.isVisible = tasks.isNotEmpty()
            tvEmpty?.isVisible = tasks.isEmpty()
            tvCount?.text = resources.getQuantityString(R.plurals.task_count, tasks.size, tasks.size)
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refresh()
    }

    override fun onDestroyView() {
        view?.findViewById<RecyclerView>(R.id.recyclerViewTasks)?.adapter = null
        taskAdapter = null
        super.onDestroyView()
    }
}
