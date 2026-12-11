package com.parameshwaran.cashcounter.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.parameshwaran.cashcounter.data.HistoryEntry
import com.parameshwaran.cashcounter.data.HistoryRepository
import com.parameshwaran.cashcounter.data.SettingsRepository
import com.parameshwaran.cashcounter.model.CashKind
import com.parameshwaran.cashcounter.model.Denomination
import com.parameshwaran.cashcounter.model.Denominations
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class CounterState(
    val counts: Map<String, Int> = emptyMap(),
    val memo: String = "",
    val history: List<HistoryEntry> = emptyList(),
    /** Notes shown on the main screen: built-in plus the user's extra notes. */
    val notes: List<Denomination> = Denominations.notes,
    /** Denomination key -> photo path, for notes with a custom photo. */
    val noteImages: Map<String, String> = emptyMap(),
    /** Bumped whenever a photo changes so the UI reloads it. */
    val imageVersion: Int = 0,
) {
    fun count(key: String) = counts[key] ?: 0

    private fun sumBy(kind: CashKind, valueOf: (Int, Int) -> Long): Long =
        counts.entries.sumOf { (key, n) ->
            val parsed = Denomination.parse(key)
            if (parsed != null && parsed.first == kind) valueOf(parsed.second, n) else 0L
        }

    val total: Long
        get() = sumBy(CashKind.NOTE) { v, n -> v.toLong() * n } + sumBy(CashKind.COIN) { v, n -> v.toLong() * n }

    val noteCount: Int get() = sumBy(CashKind.NOTE) { _, n -> n.toLong() }.toInt()

    val coinCount: Int get() = sumBy(CashKind.COIN) { _, n -> n.toLong() }.toInt()
}

class CashCounterViewModel(app: Application) : AndroidViewModel(app) {

    private val history = HistoryRepository(app)
    private val settings = SettingsRepository(app)

    private val _state = MutableStateFlow(
        CounterState(
            history = history.load(),
            notes = Denominations.notesWith(settings.customNotes()),
            noteImages = settings.noteImages(),
        )
    )
    val state: StateFlow<CounterState> = _state.asStateFlow()

    fun setCount(key: String, value: Int) = _state.update {
        it.copy(counts = it.counts + (key to value.coerceIn(0, 99_999)))
    }

    fun increment(key: String, by: Int) = setCount(key, _state.value.count(key) + by)

    fun setMemo(text: String) = _state.update { it.copy(memo = text) }

    fun clear() = _state.update { it.copy(counts = emptyMap(), memo = "") }

    /** Saves the current count to history and clears the counter. Returns false when there is nothing to save. */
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
        _state.update { it.copy(history = history.add(entry), counts = emptyMap(), memo = "") }
        return true
    }

    fun load(entry: HistoryEntry) = _state.update {
        it.copy(counts = entry.counts, memo = entry.memo)
    }

    fun delete(entry: HistoryEntry) = _state.update { it.copy(history = history.delete(entry.id)) }

    fun refreshHistory() = _state.update { it.copy(history = history.load()) }

    /* ---------------------------------------------------------- Settings */

    enum class AddNoteResult { ADDED, INVALID, EXISTS }

    fun addNote(value: Int): AddNoteResult {
        if (value !in 1..100_000) return AddNoteResult.INVALID
        if (_state.value.notes.any { it.value == value }) return AddNoteResult.EXISTS
        val custom = settings.customNotes() + value
        settings.setCustomNotes(custom)
        _state.update { it.copy(notes = Denominations.notesWith(custom)) }
        return AddNoteResult.ADDED
    }

    fun removeNote(value: Int) {
        val custom = settings.customNotes() - value
        settings.setCustomNotes(custom)
        val key = Denomination.keyOf(CashKind.NOTE, value)
        settings.removeNoteImage(key)
        _state.update {
            it.copy(
                notes = Denominations.notesWith(custom),
                counts = it.counts - key,
                noteImages = it.noteImages - key,
            )
        }
    }

    fun setNoteImage(key: String, uri: Uri, onDone: (Boolean) -> Unit) {
        viewModelScope.launch {
            val ok = withContext(Dispatchers.IO) { settings.saveNoteImage(key, uri) }
            if (ok) {
                _state.update {
                    it.copy(noteImages = settings.noteImages(), imageVersion = it.imageVersion + 1)
                }
            }
            onDone(ok)
        }
    }

    fun resetNoteImage(key: String) {
        settings.removeNoteImage(key)
        _state.update { it.copy(noteImages = it.noteImages - key, imageVersion = it.imageVersion + 1) }
    }
}
