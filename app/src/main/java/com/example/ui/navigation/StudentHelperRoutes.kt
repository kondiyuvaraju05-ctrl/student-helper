package com.example.ui.navigation

object StudentHelperRoutes {
    const val ROUTE_SPLASH = "splash"
    const val ROUTE_DASHBOARD = "dashboard"
    const val ROUTE_TIMETABLE = "timetable"
    const val ROUTE_ADD_TIMETABLE = "add_timetable"
    const val ROUTE_EXAMS = "exams"
    const val ROUTE_ADD_EXAM = "add_exam"
    const val ROUTE_REMINDERS = "reminders"
    const val ROUTE_ADD_REMINDER = "add_reminder"
    const val ARG_REMINDER_ID = "reminderId"
    const val ROUTE_EDIT_REMINDER = "edit_reminder/{$ARG_REMINDER_ID}"
    const val ROUTE_MATERIALS = "materials"
    const val ROUTE_ADD_MATERIAL = "add_material"
    const val ARG_MATERIAL_ID = "materialId"
    const val ROUTE_VIEW_MATERIAL = "view_material/{$ARG_MATERIAL_ID}"

    fun editReminderRoute(reminderId: Int): String = "edit_reminder/$reminderId"
    fun viewMaterialRoute(materialId: Int): String = "view_material/$materialId"

    val TOP_LEVEL_ROUTES = setOf(
        ROUTE_DASHBOARD,
        ROUTE_TIMETABLE,
        ROUTE_EXAMS,
        ROUTE_REMINDERS,
        ROUTE_MATERIALS
    )
}
