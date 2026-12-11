package com.parameshwaran.cashcounter.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.parameshwaran.cashcounter.data.HistoryEntry
import com.parameshwaran.cashcounter.data.HistoryRepository
import com.parameshwaran.cashcounter.model.CashKind
import com.parameshwaran.cashcounter.model.Denominations
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class CounterState(
    val counts: Map<String, Int> = emptyMap(),
    val memo: String = "",
    val history: List<HistoryEntry> = emptyList(),
) {
    fun count(key: String) = counts[key] ?: 0

    val total: Long
        get() = Denominations.all.sumOf { it.value.toLong() * count(it.key) }

    val noteCount: Int
        get() = Denominations.all.filter { it.kind == CashKind.NOTE }.sumOf { count(it.key) }

    val coinCount: Int
        get() = Denominations.all.filter { it.kind == CashKind.COIN }.sumOf { count(it.key) }
}

class CashCounterViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = HistoryRepository(app)
    private val _state = MutableStateFlow(CounterState(history = repo.load()))
    val state: StateFlow<CounterState> = _state.asStateFlow()

    fun setCount(key: String, value: Int) = _state.update {
        it.copy(counts = it.counts + (key to value.coerceIn(0, 99_999)))
    }

    fun increment(key: String, by: Int) = setCount(key, _state.value.count(key) + by)

    fun setMemo(text: String) = _state.update { it.copy(memo = text) }

    fun clear() = _state.update { it.copy(counts = emptyMap(), memo = "") }

    /** Returns false when there is nothing to save. */
    fun save(): Boolean {
        val s = _state.value
        if (s.total == 0L) return false
        val now = System.currentTimeMillis()
        val entry = HistoryEntry(
            id = now,
            timestamp = now,
            counts = s.counts.filterValues { it > 0 },
            total = s.total,
            memo = s.memo.trim(),
        )
        _state.update { it.copy(history = repo.add(entry)) }
        return true
    }

    fun load(entry: HistoryEntry) = _state.update {
        it.copy(counts = entry.counts, memo = entry.memo)
    }

    fun delete(entry: HistoryEntry) = _state.update { it.copy(history = repo.delete(entry.id)) }

    fun refreshHistory() = _state.update { it.copy(history = repo.load()) }
}
