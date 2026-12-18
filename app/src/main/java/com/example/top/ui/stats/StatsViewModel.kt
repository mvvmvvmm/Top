package com.example.top.ui.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.top.data.entity.CategoryStat
import com.example.top.data.repository.CollectionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class StatsUi(
    val total: Double = 0.0,
    val count: Int = 0,
    val byCategory: List<CategoryStat> = emptyList()
)

@HiltViewModel
class StatsViewModel @Inject constructor(
    repo: CollectionRepository
) : ViewModel() {
    val state: StateFlow<StatsUi> = combine(
        repo.observeTotalPrice(),
        repo.observeCount(),
        repo.observeStats()
    ) { total, count, stats ->
        StatsUi(total ?: 0.0, count, stats)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), StatsUi())
}