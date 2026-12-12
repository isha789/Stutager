package cat.ishawaheed.stutager

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

/** Mostra fins a tres tasques, independentment dels filtres de la llista general. */
class SummaryFragment : Fragment(R.layout.fragment_summary) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val viewModel = ViewModelProvider(requireActivity())[TaskListViewModel::class.java]
        val list = view.findViewById<RecyclerView>(R.id.recyclerViewTasks)
        val empty = view.findViewById<View>(R.id.tvEmptyTasks)
        val count = view.findViewById<TextView>(R.id.tvTasksCount)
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

        viewModel.summaryTasks.observe(viewLifecycleOwner) { tasks ->
            adapter.updateTasks(tasks)
            list.isVisible = tasks.isNotEmpty()
            empty.isVisible = tasks.isEmpty()
            count.text = resources.getQuantityString(R.plurals.task_count, tasks.size, tasks.size)
        }
    }

    override fun onDestroyView() {
        view?.findViewById<RecyclerView>(R.id.recyclerViewTasks)?.adapter = null
        super.onDestroyView()
    }
}
