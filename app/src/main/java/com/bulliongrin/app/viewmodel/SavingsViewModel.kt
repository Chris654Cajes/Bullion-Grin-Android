package com.bulliongrin.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.bulliongrin.app.data.database.AppDatabase
import com.bulliongrin.app.data.entity.SavingsRecord
import com.bulliongrin.app.data.entity.UserStats
import com.bulliongrin.app.data.repository.DepositResult
import com.bulliongrin.app.data.repository.SavingsRepository
import com.bulliongrin.app.gamification.Event
import kotlinx.coroutines.launch

class SavingsViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: SavingsRepository
    val allRecords: LiveData<List<SavingsRecord>>
    val totalSaved: LiveData<Double>
    val userStats: LiveData<UserStats>

    private val _depositEvent = MutableLiveData<Event<DepositResult>>()
    val depositEvent: LiveData<Event<DepositResult>> = _depositEvent

    private val _unlockedAchievements = MutableLiveData<Set<String>>()
    val unlockedAchievements: LiveData<Set<String>> = _unlockedAchievements

    init {
        val dao = AppDatabase.getDatabase(application).savingsDao()
        repository = SavingsRepository(dao)
        allRecords = repository.allRecords
        totalSaved = repository.totalSaved
        userStats = repository.userStats
    }

    fun insertRecord(amount: Double, frequency: String, note: String?) {
        viewModelScope.launch {
            val record = SavingsRecord(
                amount = amount,
                date = System.currentTimeMillis(),
                frequency = frequency,
                note = note,
            )
            val result = repository.insertRecord(record)
            _depositEvent.value = Event(result)
        }
    }

    /** Re-evaluates achievements against the current DB state and exposes the unlocked set. */
    fun loadAchievements() {
        viewModelScope.launch {
            _unlockedAchievements.value = repository.reconcileAchievements()
        }
    }
}
