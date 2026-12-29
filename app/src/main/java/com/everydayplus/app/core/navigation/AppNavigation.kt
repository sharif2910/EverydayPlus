package com.everydayplus.app.core.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.NavType
import com.everydayplus.app.core.theme.Motion
import com.everydayplus.app.features.backup.ui.BackupScreen
import com.everydayplus.app.features.bmi.ui.BmiScreen
import com.everydayplus.app.features.calculator.ui.CalculatorScreen
import com.everydayplus.app.features.doctools.ui.DocumentToolsScreen
import com.everydayplus.app.features.emergency.ui.EmergencyContactsScreen
import com.everydayplus.app.features.expense.ui.ExpenseScreen
import com.everydayplus.app.features.feedback.ui.FeedbackScreen
import com.everydayplus.app.features.flashlight.ui.FlashlightScreen
import com.everydayplus.app.features.habit.ui.HabitsScreen
import com.everydayplus.app.features.home.ui.HomeScreen
import com.everydayplus.app.features.journal.ui.JournalScreen
import com.everydayplus.app.features.medicine.ui.AddMedicineScreen
import com.everydayplus.app.features.medicine.ui.MedicineListScreen
import com.everydayplus.app.features.medicine.ui.MedicineViewModel
import com.everydayplus.app.features.notes.ui.NoteEditorScreen
import com.everydayplus.app.features.notes.ui.NotesListScreen
import com.everydayplus.app.features.notes.ui.NotesViewModel
import com.everydayplus.app.features.qrtools.ui.QrToolsScreen
import com.everydayplus.app.features.quotes.ui.QuotesScreen
import com.everydayplus.app.features.reminders.ui.RemindersScreen
import com.everydayplus.app.features.savings.ui.SavingsScreen
import com.everydayplus.app.features.security.ui.SecuritySettingsScreen
import com.everydayplus.app.features.shopping.ui.ShoppingListScreen
import com.everydayplus.app.features.sleep.ui.SleepScreen
import com.everydayplus.app.features.sos.ui.SosScreen
import com.everydayplus.app.features.symptomguide.ui.SymptomGuideScreen
import com.everydayplus.app.features.timer.ui.TimerScreen
import com.everydayplus.app.features.todo.ui.TasksListScreen
import com.everydayplus.app.features.unitconverter.ui.UnitConverterScreen
import com.everydayplus.app.features.vault.ui.VaultScreen
import com.everydayplus.app.features.voicenotes.ui.VoiceNotesScreen
import com.everydayplus.app.features.water.ui.WaterScreen

@Composable
fun AppNavigation(
    startDestination: String = "home",
    isDarkTheme: Boolean = false,
    onToggleTheme: (Boolean) -> Unit = {},
    autoAddTask: Boolean = false
) {
    val navController = rememberNavController()
    // Activity-scoped so list screens see changes made on their add/edit screens
    val activityOwner = checkNotNull(LocalViewModelStoreOwner.current)

    NavHost(
        navController = navController,
        startDestination = startDestination,
        enterTransition = {
            slideInHorizontally(initialOffsetX = { it / 4 }, animationSpec = Motion.standard()) +
                fadeIn(animationSpec = Motion.standard())
        },
        exitTransition = {
            fadeOut(animationSpec = Motion.standard(Motion.SCREEN_TRANSITION_DURATION / 2))
        },
        popEnterTransition = {
            fadeIn(animationSpec = Motion.standard())
        },
        popExitTransition = {
            slideOutHorizontally(targetOffsetX = { it / 4 }, animationSpec = Motion.standard()) +
                fadeOut(animationSpec = Motion.standard())
        }
    ) {
        composable("home") {
            HomeScreen(onOpenTool = { toolId -> navController.navigate(toolId) })
        }

        composable("notes") {
            val viewModel: NotesViewModel = viewModel(viewModelStoreOwner = activityOwner)
            NotesListScreen(
                viewModel = viewModel,
                onAddNote = { navController.navigate("note_editor") },
                onOpenNote = { note -> navController.navigate("note_editor?noteId=${note.id}") }
            )
        }

        composable(
            route = "note_editor?noteId={noteId}",
            arguments = listOf(navArgument("noteId") {
                type = NavType.StringType
                nullable = true
                defaultValue = null
            })
        ) { backStackEntry ->
            val noteId = backStackEntry.arguments?.getString("noteId")
            val viewModel: NotesViewModel = viewModel(viewModelStoreOwner = activityOwner)
            val existingNote = viewModel.notes.find { it.id == noteId }

            NoteEditorScreen(
                existingNote = existingNote,
                onBack = { navController.popBackStack() },
                onSave = { title, content ->
                    if (existingNote != null) {
                        viewModel.updateNote(existingNote.copy(title = title, content = content))
                    } else if (title.isNotBlank() || content.isNotBlank()) {
                        viewModel.addNote(title, content)
                    }
                },
                onDelete = if (existingNote != null) {
                    {
                        viewModel.deleteNote(existingNote.id)
                        navController.popBackStack()
                    }
                } else null
            )
        }

        composable("todo") {
            TasksListScreen(autoOpenAdd = autoAddTask)
        }

        composable("calculator") {
            CalculatorScreen()
        }

        composable("flashlight") {
            FlashlightScreen()
        }

        composable("timer") {
            TimerScreen()
        }

        composable("shopping") {
            ShoppingListScreen()
        }

        composable("unitconverter") {
            UnitConverterScreen()
        }

        composable("qrtools") {
            QrToolsScreen()
        }

        composable("habits") {
            HabitsScreen()
        }

        composable("expenses") {
            ExpenseScreen()
        }

        composable("savings") {
            SavingsScreen()
        }

        composable("water") {
            WaterScreen()
        }

        composable("medicine_list") {
            val medicineViewModel: MedicineViewModel = viewModel(viewModelStoreOwner = activityOwner)
            MedicineListScreen(
                onAddMedicine = { navController.navigate("add_medicine") },
                viewModel = medicineViewModel
            )
        }

        composable("add_medicine") {
            val medicineViewModel: MedicineViewModel = viewModel(viewModelStoreOwner = activityOwner)
            AddMedicineScreen(onBack = { navController.popBackStack() }, viewModel = medicineViewModel)
        }

        composable("symptomguide") {
            SymptomGuideScreen()
        }

        composable("bmi") {
            BmiScreen()
        }

        composable("sleep") {
            SleepScreen()
        }

        composable("journal") {
            JournalScreen()
        }

        composable("vault") {
            VaultScreen()
        }

        composable("security_settings") {
            SecuritySettingsScreen(isDarkTheme = isDarkTheme, onToggleTheme = onToggleTheme)
        }

        composable("doctools") {
            DocumentToolsScreen()
        }

        composable("reminders") {
            RemindersScreen()
        }

        composable("quotes") {
            QuotesScreen()
        }

        composable("emergency") {
            EmergencyContactsScreen()
        }

        composable("sos") {
            SosScreen()
        }

        composable("backup") {
            BackupScreen()
        }

        composable("feedback") {
            FeedbackScreen()
        }

        composable("voicenotes") {
            VoiceNotesScreen()
        }
    }
}
