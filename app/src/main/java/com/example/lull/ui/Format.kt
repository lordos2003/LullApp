package com.example.lull.ui

import java.time.DayOfWeek
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")

fun formatTime(time: LocalTime): String = time.format(timeFormatter)

fun formatTimeRange(start: LocalTime, end: LocalTime): String =
    "${formatTime(start)} – ${formatTime(end)}"

fun formatDay(day: DayOfWeek): String =
    day.getDisplayName(TextStyle.SHORT, Locale.getDefault())

fun formatDays(days: Set<DayOfWeek>): String =
    DayOfWeek.entries.filter { it in days }.joinToString(", ") { formatDay(it) }
