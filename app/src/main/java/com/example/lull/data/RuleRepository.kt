package com.example.lull.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RuleRepository(private val dao: RuleDao) {

    fun observeAll(): Flow<List<ScheduleRule>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }

    suspend fun getById(id: Long): ScheduleRule? = dao.getById(id)?.toDomain()

    suspend fun getEnabled(): List<ScheduleRule> = dao.getEnabledOnce().map { it.toDomain() }

    suspend fun save(rule: ScheduleRule): Long = dao.upsert(RuleEntity.fromDomain(rule))

    suspend fun delete(rule: ScheduleRule) = dao.delete(RuleEntity.fromDomain(rule))
}
