package com.example.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.EventNote
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.R
import com.example.data.model.ExamEntry
import com.example.data.model.ReminderEntry
import com.example.data.model.StudyMaterialEntry
import com.example.data.model.TimetableEntry
import com.example.ui.screens.AddExamScreen
import com.example.ui.screens.AddReminderScreen
import com.example.ui.screens.AddStudyMaterialScreen
import com.example.ui.screens.AddTimetableScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.ExamScreen
import com.example.ui.screens.MaterialViewerScreen
import com.example.ui.screens.ReminderScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.StudyMaterialsScreen
import com.example.ui.screens.TimetableScreen
import com.example.ui.viewmodel.DashboardSummary
import com.example.ui.viewmodel.StudentHelperViewModel

private data class NavItem(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val TopNavItems = listOf(
    NavItem(
        route = StudentHelperRoutes.ROUTE_DASHBOARD,
        labelRes = R.string.nav_home,
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home,
        testTag = "nav_item_home"
    ),
    NavItem(
        route = StudentHelperRoutes.ROUTE_TIMETABLE,
        labelRes = R.string.nav_timetable,
        selectedIcon = Icons.Filled.CalendarMonth,
        unselectedIcon = Icons.Outlined.CalendarMonth,
        testTag = "nav_item_timetable"
    ),
    NavItem(
        route = StudentHelperRoutes.ROUTE_EXAMS,
        labelRes = R.string.nav_exams,
        selectedIcon = Icons.Filled.EventNote,
        unselectedIcon = Icons.Outlined.EventNote,
        testTag = "nav_item_exams"
    ),
    NavItem(
        route = StudentHelperRoutes.ROUTE_REMINDERS,
        labelRes = R.string.nav_reminders,
        selectedIcon = Icons.Filled.NotificationsActive,
        unselectedIcon = Icons.Outlined.NotificationsActive,
        testTag = "nav_item_reminders"
    ),
    NavItem(
        route = StudentHelperRoutes.ROUTE_MATERIALS,
        labelRes = R.string.nav_materials,
        selectedIcon = Icons.Filled.MenuBook,
        unselectedIcon = Icons.Outlined.MenuBook,
        testTag = "nav_item_materials"
    )
)

@Composable
fun StudentHelperApp(
    initialTargetRoute: String? = null,
    viewModel: StudentHelperViewModel = viewModel()
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: StudentHelperRoutes.ROUTE_SPLASH
    val showChrome = currentRoute in StudentHelperRoutes.TOP_LEVEL_ROUTES

    androidx.compose.runtime.LaunchedEffect(initialTargetRoute) {
        if (initialTargetRoute == StudentHelperRoutes.ROUTE_EXAMS ||
            initialTargetRoute == StudentHelperRoutes.ROUTE_REMINDERS
        ) {
            navController.navigate(initialTargetRoute) {
                popUpTo(StudentHelperRoutes.ROUTE_DASHBOARD) {
                    saveState = true
                }
                launchSingleTop = true
            }
        }
    }

    val dashboardSummary by viewModel.dashboardSummary.collectAsStateWithLifecycle()
    val allTimetable by viewModel.allTimetableEntries.collectAsStateWithLifecycle()
    val selectedDay by viewModel.selectedDay.collectAsStateWithLifecycle()
    val selectedDayClasses by viewModel.selectedDayClasses.collectAsStateWithLifecycle()
    val classCountsByDay by viewModel.classCountsByDay.collectAsStateWithLifecycle()
    val exams by viewModel.exams.collectAsStateWithLifecycle()
    val reminders by viewModel.reminders.collectAsStateWithLifecycle()
    val studyMaterials by viewModel.studyMaterials.collectAsStateWithLifecycle()

    val suggestedSubjects = remember(allTimetable, exams, studyMaterials) {
        (allTimetable.map { it.subjectName } +
            exams.map { it.subjectName } +
            studyMaterials.map { it.subjectName })
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
            .sorted()
    }

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(StudentHelperRoutes.ROUTE_DASHBOARD) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        if (useNavRail && showChrome) {
            Row(modifier = Modifier.fillMaxSize()) {
                NavigationRail(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxHeight()
                ) {
                    TopNavItems.forEach { item ->
                        val selected = currentRoute == item.route
                        NavigationRailItem(
                            selected = selected,
                            onClick = { navigateTopLevel(item.route) },
                            icon = {
                                Icon(
                                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = stringResource(item.labelRes)
                                )
                            },
                            label = {
                                Text(
                                    text = stringResource(item.labelRes),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            modifier = Modifier.testTag(item.testTag)
                        )
                    }
                }
                Box(modifier = Modifier.weight(1f)) {
                    StudentHelperNavHost(
                        navController = navController,
                        viewModel = viewModel,
                        dashboardSummary = dashboardSummary,
                        selectedDay = selectedDay,
                        selectedDayClasses = selectedDayClasses,
                        classCountsByDay = classCountsByDay,
                        exams = exams,
                        reminders = reminders,
                        studyMaterials = studyMaterials,
                        suggestedSubjects = suggestedSubjects,
                        onNavigateTopLevel = ::navigateTopLevel
                    )
                }
            }
        } else {
            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                bottomBar = {
                    if (showChrome) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                            tonalElevation = 3.dp
                        ) {
                            TopNavItems.forEach { item ->
                                val selected = currentRoute == item.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateTopLevel(item.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = stringResource(item.labelRes)
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = stringResource(item.labelRes),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    modifier = Modifier.testTag(item.testTag)
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    StudentHelperNavHost(
                        navController = navController,
                        viewModel = viewModel,
                        dashboardSummary = dashboardSummary,
                        selectedDay = selectedDay,
                        selectedDayClasses = selectedDayClasses,
                        classCountsByDay = classCountsByDay,
                        exams = exams,
                        reminders = reminders,
                        studyMaterials = studyMaterials,
                        suggestedSubjects = suggestedSubjects,
                        onNavigateTopLevel = ::navigateTopLevel
                    )
                }
            }
        }
    }
}

@Composable
private fun StudentHelperNavHost(
    navController: NavHostController,
    viewModel: StudentHelperViewModel,
    dashboardSummary: DashboardSummary,
    selectedDay: String,
    selectedDayClasses: List<TimetableEntry>,
    classCountsByDay: Map<String, Int>,
    exams: List<ExamEntry>,
    reminders: List<ReminderEntry>,
    studyMaterials: List<StudyMaterialEntry>,
    suggestedSubjects: List<String>,
    onNavigateTopLevel: (String) -> Unit
) {
    NavHost(
        navController = navController,
        startDestination = StudentHelperRoutes.ROUTE_SPLASH
    ) {
        composable(StudentHelperRoutes.ROUTE_SPLASH) {
            SplashScreen(
                onFinished = {
                    navController.navigate(StudentHelperRoutes.ROUTE_DASHBOARD) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(StudentHelperRoutes.ROUTE_DASHBOARD) {
            DashboardScreen(
                summary = dashboardSummary,
                onOpenTimetable = { onNavigateTopLevel(StudentHelperRoutes.ROUTE_TIMETABLE) },
                onOpenExams = { onNavigateTopLevel(StudentHelperRoutes.ROUTE_EXAMS) },
                onOpenReminders = { onNavigateTopLevel(StudentHelperRoutes.ROUTE_REMINDERS) },
                onOpenMaterials = { onNavigateTopLevel(StudentHelperRoutes.ROUTE_MATERIALS) },
                onQuickAddTimetable = { navController.navigate(StudentHelperRoutes.ROUTE_ADD_TIMETABLE) },
                onQuickAddExam = { navController.navigate(StudentHelperRoutes.ROUTE_ADD_EXAM) },
                onQuickAddReminder = { navController.navigate(StudentHelperRoutes.ROUTE_ADD_REMINDER) },
                onQuickAddMaterial = { navController.navigate(StudentHelperRoutes.ROUTE_ADD_MATERIAL) }
            )
        }

        composable(StudentHelperRoutes.ROUTE_TIMETABLE) {
            TimetableScreen(
                selectedDay = selectedDay,
                dayClasses = selectedDayClasses,
                classCountsByDay = classCountsByDay,
                onSelectDay = viewModel::selectDay,
                onAddTimetableClick = { navController.navigate(StudentHelperRoutes.ROUTE_ADD_TIMETABLE) },
                onDeleteEntry = viewModel::deleteTimetableEntry,
                onRestoreEntry = viewModel::restoreTimetableEntry
            )
        }

        composable(StudentHelperRoutes.ROUTE_ADD_TIMETABLE) {
            AddTimetableScreen(
                initialDay = selectedDay,
                onBack = { navController.popBackStack() },
                onSave = { subject, day, start, end, room ->
                    viewModel.addTimetableEntry(
                        subjectName = subject,
                        day = day,
                        startTime24h = start,
                        endTime24h = end,
                        room = room
                    ) {
                        navController.popBackStack()
                    }
                }
            )
        }

        composable(StudentHelperRoutes.ROUTE_EXAMS) {
            ExamScreen(
                exams = exams,
                onAddExamClick = { navController.navigate(StudentHelperRoutes.ROUTE_ADD_EXAM) },
                onToggleExamAlarm = viewModel::toggleExamAlarm,
                onDeleteExam = viewModel::deleteExam,
                onRestoreExam = viewModel::restoreExam,
                onRescheduleNotifications = viewModel::rescheduleAllActiveNotifications
            )
        }

        composable(StudentHelperRoutes.ROUTE_ADD_EXAM) {
            AddExamScreen(
                onBack = { navController.popBackStack() },
                onSave = { subject, dateIso, time24h, notes ->
                    viewModel.addExam(
                        subjectName = subject,
                        examDateIso = dateIso,
                        examTime24h = time24h,
                        notes = notes
                    ) {
                        navController.popBackStack()
                    }
                }
            )
        }

        composable(StudentHelperRoutes.ROUTE_REMINDERS) {
            ReminderScreen(
                reminders = reminders,
                onAddReminderClick = { navController.navigate(StudentHelperRoutes.ROUTE_ADD_REMINDER) },
                onEditReminder = { reminderId ->
                    navController.navigate(StudentHelperRoutes.editReminderRoute(reminderId))
                },
                onToggleReminder = viewModel::toggleReminder,
                onToggleReminderAlarm = viewModel::toggleReminderAlarm,
                onDeleteReminder = viewModel::deleteReminder,
                onRestoreReminder = viewModel::restoreReminder,
                onRescheduleNotifications = viewModel::rescheduleAllActiveNotifications
            )
        }

        composable(StudentHelperRoutes.ROUTE_ADD_REMINDER) {
            AddReminderScreen(
                onBack = { navController.popBackStack() },
                onSave = { title, dateIso, time24h ->
                    viewModel.addReminder(
                        title = title,
                        reminderDateIso = dateIso,
                        reminderTime24h = time24h
                    ) {
                        navController.popBackStack()
                    }
                }
            )
        }

        composable(
            route = StudentHelperRoutes.ROUTE_EDIT_REMINDER,
            arguments = listOf(
                navArgument(StudentHelperRoutes.ARG_REMINDER_ID) {
                    type = NavType.IntType
                }
            )
        ) { entry ->
            val reminderId = entry.arguments?.getInt(StudentHelperRoutes.ARG_REMINDER_ID) ?: -1
            val existingReminder by remember(reminderId) {
                viewModel.getReminderById(reminderId)
            }.collectAsStateWithLifecycle(initialValue = null)

            AddReminderScreen(
                existingReminder = existingReminder,
                onBack = { navController.popBackStack() },
                onSave = { title, dateIso, time24h ->
                    val current = existingReminder
                    if (current != null) {
                        viewModel.updateReminder(
                            existing = current,
                            title = title,
                            reminderDateIso = dateIso,
                            reminderTime24h = time24h
                        ) {
                            navController.popBackStack()
                        }
                    }
                }
            )
        }

        composable(StudentHelperRoutes.ROUTE_MATERIALS) {
            StudyMaterialsScreen(
                materials = studyMaterials,
                onUploadClick = { navController.navigate(StudentHelperRoutes.ROUTE_ADD_MATERIAL) },
                onOpenMaterial = { materialId ->
                    navController.navigate(StudentHelperRoutes.viewMaterialRoute(materialId))
                },
                onDeleteMaterial = viewModel::deleteStudyMaterial,
                onRestoreMaterial = viewModel::restoreStudyMaterial
            )
        }

        composable(StudentHelperRoutes.ROUTE_ADD_MATERIAL) {
            AddStudyMaterialScreen(
                suggestedSubjects = suggestedSubjects,
                onBack = { navController.popBackStack() },
                onUpload = { uri, title, subject, category, onSuccess, onError ->
                    viewModel.uploadStudyMaterial(
                        sourceUri = uri,
                        title = title,
                        subjectName = subject,
                        category = category,
                        onSuccess = onSuccess,
                        onError = onError
                    )
                }
            )
        }

        composable(
            route = StudentHelperRoutes.ROUTE_VIEW_MATERIAL,
            arguments = listOf(
                navArgument(StudentHelperRoutes.ARG_MATERIAL_ID) {
                    type = NavType.IntType
                }
            )
        ) { entry ->
            val materialId = entry.arguments?.getInt(StudentHelperRoutes.ARG_MATERIAL_ID) ?: -1
            val material by remember(materialId) {
                viewModel.getStudyMaterialById(materialId)
            }.collectAsStateWithLifecycle(initialValue = null)

            MaterialViewerScreen(
                material = material,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
