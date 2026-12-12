package cat.ishawaheed.stutager

import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.onData
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.replaceText
import androidx.test.espresso.action.ViewActions.scrollTo
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.*
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.hamcrest.Matchers.equalTo
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TaskFiltersTest {
    @Test
    fun applyingExamFilterUpdatesTheListSelector() {
        ActivityScenario.launch(MainActivity::class.java).use {
            onView(withId(R.id.btnAllTasks)).perform(click())
            onView(withId(R.id.btnFilters)).perform(click())
            onView(withId(R.id.typeFilterExamsButton)).perform(scrollTo(), click())
            onView(withId(R.id.applyFiltersButton)).perform(scrollTo(), click())
            onView(withText(R.string.filter_exams)).check(matches(isChecked()))
            onView(withId(R.id.btnFilters)).perform(click())
            onView(withId(R.id.clearFiltersButton)).perform(scrollTo(), click())
            onView(withId(R.id.applyFiltersButton)).perform(scrollTo(), click())
            onView(withText(R.string.filter_all)).check(matches(isChecked()))
        }
    }

    @Test
    fun quickTypeFilterPreservesSearchAcrossNavigation() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                TaskRepository.add(activity, TaskItem("Prova ACT072", "DSAM", "", "Pendent", false))
            }
            onView(withId(R.id.btnAllTasks)).perform(click())
            onView(withId(R.id.taskSearch)).perform(replaceText("act072"))
            onView(withText("Prova ACT072")).check(matches(isDisplayed()))
            onView(withText(R.string.filter_exams)).perform(click())
            scenario.recreate()
            onView(withId(R.id.tvEmptyTasks)).check(matches(isDisplayed()))
            onView(withId(R.id.btnSummary)).perform(click())
            onView(withText("Prova ACT072")).check(matches(isDisplayed()))
            onView(withId(R.id.btnAllTasks)).perform(click())
            onView(withText(R.string.filter_works)).perform(click())
            onView(withText("Prova ACT072")).check(matches(isDisplayed()))
            onView(withId(R.id.btnFilters)).perform(click())
            onView(withId(R.id.filterSearchEditText)).check(matches(withText("act072")))
            onView(withId(R.id.typeFilterWorksButton)).check(matches(isChecked()))
            onView(withId(R.id.backFiltersButton)).perform(click())
        }
    }

    @Test
    fun combinedFiltersSurviveReopeningAndCancellingReset() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                val task = TaskItem("Test DSAM", "Mòdul: DSAM", "", "Pendent", true, priorityIndex = 2)
                TaskRepository.add(activity, task)
                TaskRepository.add(activity, task.copy(title = "Test baixa", priorityIndex = 0))
                TaskRepository.add(activity, task.copy(title = "Test altre", module = "Mòdul: Programació"))
                TaskRepository.add(activity, task.copy(title = "Test acabat", status = "Completada"))
            }
            onView(withId(R.id.btnAllTasks)).perform(click())
            onView(withId(R.id.btnFilters)).perform(click())
            onView(withId(R.id.filterSearchEditText)).perform(replaceText("test"))
            onView(withId(R.id.typeFilterExamsButton)).perform(scrollTo(), click())
            onView(withId(R.id.moduleFilterSpinner)).perform(scrollTo(), click())
            onData(equalTo("DSAM")).perform(click())
            onView(withId(R.id.statusFilterSpinner)).perform(scrollTo(), click())
            onData(equalTo("Pendent")).perform(click())
            onView(withId(R.id.priorityFilterSpinner)).perform(scrollTo(), click())
            onData(equalTo("Alta")).perform(click())
            onView(withId(R.id.applyFiltersButton)).perform(scrollTo(), click())
            onView(withText("Test DSAM")).check(matches(isDisplayed()))
            onView(withId(R.id.tvTasksCount)).check(matches(withText("1 tasca · Filtres actius")))
            onView(withId(R.id.btnFilters)).perform(click())
            onView(withId(R.id.priorityFilterSpinner)).check(matches(withSpinnerText("Alta")))
            onView(withId(R.id.clearFiltersButton)).perform(scrollTo(), click())
            onView(withId(R.id.backFiltersButton)).perform(scrollTo(), click())
            onView(withId(R.id.tvTasksCount)).check(matches(withText("1 tasca · Filtres actius")))
        }
    }

    @Test
    fun longTitleLeavesCancelAndDeleteReachableAfterEditing() {
        ActivityScenario.launch(MainActivity::class.java).use {
            onView(withId(R.id.btnAllTasks)).perform(click())
            onView(withId(R.id.taskSearch)).perform(replaceText("ACT072 CRUD"))
            onView(withId(R.id.btnAddActivity)).perform(click())
            onView(withId(R.id.etTitle)).perform(replaceText("ACT072 CRUD"))
            onView(withId(R.id.btnSave)).perform(scrollTo(), click())
            onView(withId(R.id.tvTaskTitle)).perform(click())
            onView(withId(R.id.btnEdit)).perform(scrollTo(), click())
            val title = "ACT072 CRUD " + "lliurament ".repeat(120).trim()
            onView(withId(R.id.etTitle)).perform(replaceText(title))
            onView(withId(R.id.btnSave)).perform(scrollTo(), click())
            onView(withId(R.id.tvTaskTitle)).check(matches(withText(title)))
            onView(withId(R.id.btnDelete)).perform(scrollTo(), click())
            onView(withText(R.string.cancel_btn)).perform(click())
            onView(withId(R.id.btnDelete)).perform(scrollTo(), click())
            onView(withText(R.string.delete_btn)).perform(click())
            onView(withId(R.id.tvEmptyTasks)).check(matches(isDisplayed()))
        }
    }
}
