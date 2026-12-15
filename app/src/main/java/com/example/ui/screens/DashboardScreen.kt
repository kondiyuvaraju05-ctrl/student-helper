package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.utils.AcademicDateUtils
import com.example.ui.viewmodel.DashboardSummary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    summary: DashboardSummary,
    onOpenTimetable: () -> Unit,
    onOpenExams: () -> Unit,
    onOpenReminders: () -> Unit,
    onOpenMaterials: () -> Unit,
    onQuickAddTimetable: () -> Unit,
    onQuickAddExam: () -> Unit,
    onQuickAddReminder: () -> Unit,
    onQuickAddMaterial: () -> Unit,
    modifier: Modifier = Modifier
) {
    val greetingRes = when (AcademicDateUtils.currentHourOfDay()) {
        in 5..11 -> R.string.dashboard_welcome_morning
        in 12..17 -> R.string.dashboard_welcome_afternoon
        else -> R.string.dashboard_welcome_evening
    }

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.size(34.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_student_helper_icon_1797240725857),
                                contentDescription = stringResource(R.string.cd_app_logo),
                                contentScale = ContentScale.Crop
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 720.dp),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                item {
                    DashboardHeroBanner(
                        greeting = stringResource(greetingRes),
                        dateText = AcademicDateUtils.todayDisplayDate(),
                        todayClassesCount = summary.todayClasses.size,
                        todayWeekday = summary.todayWeekday
                    )
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = stringResource(R.string.dashboard_today_overview),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OverviewMetricCard(
                                value = summary.todayClasses.size.toString(),
                                label = stringResource(R.string.dashboard_stat_classes_today),
                                accentColor = MaterialTheme.colorScheme.primary,
                                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                                modifier = Modifier.weight(1f)
                            )
                            OverviewMetricCard(
                                value = summary.upcomingExams.size.toString(),
                                label = stringResource(R.string.dashboard_stat_upcoming_exams),
                                accentColor = MaterialTheme.colorScheme.secondary,
                                containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                                modifier = Modifier.weight(1f)
                            )
                            OverviewMetricCard(
                                value = summary.activeRemindersCount.toString(),
                                label = stringResource(R.string.dashboard_stat_active_reminders),
                                accentColor = MaterialTheme.colorScheme.tertiary,
                                containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                item {
                    Text(
                        text = stringResource(R.string.dashboard_modules_header),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                item {
                    val timetablePreview = summary.todayClasses.firstOrNull()?.let { first ->
                        "${first.subjectName} • ${AcademicDateUtils.formatTime12h(first.startTime)}"
                    } ?: if (summary.totalClassesCount > 0) {
                        "${summary.totalClassesCount} classes saved across the week"
                    } else {
                        stringResource(R.string.dashboard_timetable_desc)
                    }

                    AcademicModuleCard(
                        title = stringResource(R.string.nav_timetable),
                        subtitle = timetablePreview,
                        badgeText = "${summary.todayClasses.size} today",
                        icon = Icons.Filled.CalendarMonth,
                        accentColor = MaterialTheme.colorScheme.primary,
                        iconContainer = MaterialTheme.colorScheme.primaryContainer,
                        onClick = onOpenTimetable,
                        testTag = "dashboard_timetable_card"
                    )
                }

                item {
                    val examPreview = summary.nextExam?.let { next ->
                        val countdown = AcademicDateUtils.countdownBadgeText(next.examDate)
                        "${next.subjectName} • ${AcademicDateUtils.isoDateToDisplay(next.examDate)} at ${AcademicDateUtils.formatTime12h(next.examTime)} ($countdown)"
                    } ?: stringResource(R.string.dashboard_exams_desc)

                    AcademicModuleCard(
                        title = stringResource(R.string.nav_exams),
                        subtitle = examPreview,
                        badgeText = "${summary.upcomingExams.size} upcoming",
                        icon = Icons.Filled.EventNote,
                        accentColor = MaterialTheme.colorScheme.secondary,
                        iconContainer = MaterialTheme.colorScheme.secondaryContainer,
                        onClick = onOpenExams,
                        testTag = "dashboard_exams_card"
                    )
                }

                item {
                    val reminderPreview = summary.nextReminder?.let { next ->
                        "${next.title} • ${AcademicDateUtils.isoDateToDisplay(next.reminderDate)} at ${AcademicDateUtils.formatTime12h(next.reminderTime)}"
                    } ?: stringResource(R.string.dashboard_reminders_desc)

                    AcademicModuleCard(
                        title = stringResource(R.string.nav_reminders),
                        subtitle = reminderPreview,
                        badgeText = "${summary.activeRemindersCount} active",
                        icon = Icons.Filled.NotificationsActive,
                        accentColor = MaterialTheme.colorScheme.tertiary,
                        iconContainer = MaterialTheme.colorScheme.tertiaryContainer,
                        onClick = onOpenReminders,
                        testTag = "dashboard_reminders_card"
                    )
                }

                item {
                    val materialPreview = summary.latestMaterial?.let { latest ->
                        "${latest.title} • ${latest.subjectName}"
                    } ?: stringResource(R.string.dashboard_materials_desc)

                    AcademicModuleCard(
                        title = stringResource(R.string.screen_materials),
                        subtitle = materialPreview,
                        badgeText = "${summary.studyMaterialsCount} files",
                        icon = Icons.Filled.MenuBook,
                        accentColor = MaterialTheme.colorScheme.primary,
                        iconContainer = MaterialTheme.colorScheme.primaryContainer,
                        onClick = onOpenMaterials,
                        testTag = "dashboard_materials_card"
                    )
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = stringResource(R.string.dashboard_quick_actions),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            QuickAddPill(
                                label = "Class",
                                onClick = onQuickAddTimetable,
                                testTag = "quick_add_timetable_button",
                                modifier = Modifier.weight(1f)
                            )
                            QuickAddPill(
                                label = "Exam",
                                onClick = onQuickAddExam,
                                testTag = "quick_add_exam_button",
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            QuickAddPill(
                                label = "Reminder",
                                onClick = onQuickAddReminder,
                                testTag = "quick_add_reminder_button",
                                modifier = Modifier.weight(1f)
                            )
                            QuickAddPill(
                                label = "PDF / Notes",
                                onClick = onQuickAddMaterial,
                                testTag = "quick_add_material_button",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }
}

@Composable
private fun DashboardHeroBanner(
    greeting: String,
    dateText: String,
    todayClassesCount: Int,
    todayWeekday: String
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        tonalElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .height(182.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = R.drawable.img_dashboard_hero_1797240726828),
                contentDescription = stringResource(R.string.cd_dashboard_hero),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            0.0f to MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.96f),
                            0.52f to MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.88f),
                            0.78f to MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.25f),
                            1.0f to Color.Transparent
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(0.68f)
                    .padding(20.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = dateText.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = greeting,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (todayClassesCount == 0) {
                            "No classes logged for $todayWeekday yet."
                        } else if (todayClassesCount == 1) {
                            "1 class scheduled for $todayWeekday."
                        } else {
                            "$todayClassesCount classes scheduled for $todayWeekday."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2
                    )
                }
            }
        }
    }
}

@Composable
private fun OverviewMetricCard(
    value: String,
    label: String,
    accentColor: Color,
    containerColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = containerColor,
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.16f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                color = accentColor,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun AcademicModuleCard(
    title: String,
    subtitle: String,
    badgeText: String,
    icon: ImageVector,
    accentColor: Color,
    iconContainer: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = iconContainer,
                modifier = Modifier.size(54.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Surface(
                        shape = CircleShape,
                        color = iconContainer.copy(alpha = 0.7f)
                    ) {
                        Text(
                            text = badgeText,
                            style = MaterialTheme.typography.labelSmall,
                            color = accentColor,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun QuickAddPill(
    label: String,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    FilledTonalButton(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp),
        modifier = modifier
            .height(48.dp)
            .testTag(testTag)
    ) {
        Icon(
            imageVector = Icons.Filled.Add,
            contentDescription = null,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
