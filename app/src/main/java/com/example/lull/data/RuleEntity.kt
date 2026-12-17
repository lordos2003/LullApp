package com.example.lull.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.DayOfWeek
import java.time.LocalTime

data class ScheduleRule(
    val id: Long = 0,
    val name: String,
    val days: Set<DayOfWeek>,
    val vibrateStart: LocalTime,
    val vibrateEnd: LocalTime,
    val enabled: Boolean,
)

@Entity(tableName = "rules")
data class RuleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val days: String,
    val startTimeMinutes: Int,
    val endTimeMinutes: Int,
    val enabled: Boolean,
) {
    fun toDomain(): ScheduleRule = ScheduleRule(
        id = id,
        name = name,
        days = days.split(',')
            .filter { it.isNotBlank() }
            .map { DayOfWeek.of(it.trim().toInt()) }
            .toSet(),
        vibrateStart = LocalTime.of(startTimeMinutes / 60, startTimeMinutes % 60),
        vibrateEnd = LocalTime.of(endTimeMinutes / 60, endTimeMinutes % 60),
        enabled = enabled,
    )

    companion object {
        fun fromDomain(rule: ScheduleRule): RuleEntity = RuleEntity(
            id = rule.id,
            name = rule.name,
            days = rule.days.map { it.value }.sorted().joinToString(","),
            startTimeMinutes = rule.vibrateStart.hour * 60 + rule.vibrateStart.minute,
            endTimeMinutes = rule.vibrateEnd.hour * 60 + rule.vibrateEnd.minute,
            enabled = rule.enabled,
        )
    }
}
