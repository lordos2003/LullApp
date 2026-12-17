package com.example.lull.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.lull.LullApp
import com.example.lull.data.RuleRepository
import com.example.lull.data.ScheduleRule
import com.example.lull.domain.isCovered
import com.example.lull.schedule.ScheduleCoordinator
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.ZonedDateTime

class RulesViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: RuleRepository = (application as LullApp).container.ruleRepository

    val rules: StateFlow<List<ScheduleRule>> = repository.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            ScheduleCoordinator(application).resync(applyCoveredModeNow = false)
        }
    }

    suspend fun getRule(id: Long): ScheduleRule? = repository.getById(id)

    fun save(rule: ScheduleRule, onSaved: () -> Unit) {
        viewModelScope.launch {
            repository.save(rule)
            ScheduleCoordinator(getApplication()).handleAlarm()
            onSaved()
        }
    }

    fun delete(rule: ScheduleRule) {
        viewModelScope.launch {
            repository.delete(rule)
            ScheduleCoordinator(getApplication()).handleAlarm()
        }
    }

    fun setEnabled(rule: ScheduleRule, enabled: Boolean) {
        viewModelScope.launch {
            repository.save(rule.copy(enabled = enabled))
            ScheduleCoordinator(getApplication()).handleAlarm()
        }
    }

    fun reapplyIfCovered() {
        viewModelScope.launch {
            val rules = repository.getEnabled()
            if (isCovered(rules, ZonedDateTime.now())) {
                ScheduleCoordinator(getApplication()).handleAlarm()
            }
        }
    }
}
