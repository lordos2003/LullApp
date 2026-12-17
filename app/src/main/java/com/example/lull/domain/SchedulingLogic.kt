package com.example.lull.domain

import com.example.lull.data.ScheduleRule
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime

enum class RingerMode { VIBRATE, NORMAL }

data class RuleWindow(val start: ZonedDateTime, val end: ZonedDateTime) {
    fun contains(t: ZonedDateTime): Boolean = !t.isBefore(start) && t.isBefore(end)
}

fun windowForAnchor(rule: ScheduleRule, anchor: LocalDate, zone: ZoneId): RuleWindow? {
    if (rule.vibrateStart == rule.vibrateEnd) return null
    if (anchor.dayOfWeek !in rule.days) return null
    val endDate = if (rule.vibrateStart <= rule.vibrateEnd) anchor else anchor.plusDays(1)
    return RuleWindow(
        start = ZonedDateTime.of(anchor, rule.vibrateStart, zone),
        end = ZonedDateTime.of(endDate, rule.vibrateEnd, zone),
    )
}

fun isCovered(rules: List<ScheduleRule>, t: ZonedDateTime): Boolean =
    rules.any { rule ->
        windowForAnchor(rule, t.toLocalDate(), t.zone)?.contains(t) == true ||
            windowForAnchor(rule, t.toLocalDate().minusDays(1), t.zone)?.contains(t) == true
    }

fun nextBoundary(rules: List<ScheduleRule>, from: ZonedDateTime): ZonedDateTime? {
    var best: ZonedDateTime? = null
    for (offset in -1..8) {
        val anchor = from.toLocalDate().plusDays(offset.toLong())
        for (rule in rules) {
            val window = windowForAnchor(rule, anchor, from.zone) ?: continue
            if (window.start > from && (best == null || window.start < best)) best = window.start
            if (window.end > from && (best == null || window.end < best)) best = window.end
        }
    }
    return best
}

fun desiredMode(rules: List<ScheduleRule>, now: ZonedDateTime): RingerMode =
    if (isCovered(rules, now)) RingerMode.VIBRATE else RingerMode.NORMAL
