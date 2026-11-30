package com.example.elementtrail.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.elementtrail.data.StudyRepository
import com.example.elementtrail.model.Mode
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class TrailViewModel(private val repo: StudyRepository) : ViewModel() {
    val turn = repo.turn
    val totals = repo.totals
    val review = repo.review
    val mode = repo.mode
    val deckSize = repo.deckSize
    private val busy = MutableStateFlow(false)
    val isUpdating = busy.asStateFlow()
    private val notice = MutableStateFlow<String?>(null)
    val message = notice.asStateFlow()

    fun refresh() {
        if (busy.value) return
        busy.value = true
        notice.value = null
        viewModelScope.launch {
            try {
                repo.refresh()
                notice.value = "36 elements saved for offline practice."
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                notice.value = "Download unavailable. Your current deck is ready. Try again later."
            } finally {
                busy.value = false
            }
        }
    }

    fun openPractice() { viewModelScope.launch { repo.ensureTurn() } }
    fun next(id: Long) { viewModelScope.launch { repo.advance(id) } }
    fun answer(id: Long, choice: String) { viewModelScope.launch { repo.answer(id, choice) } }
    fun setMode(mode: Mode) { viewModelScope.launch { repo.setMode(mode) } }
    fun clearHistory() { viewModelScope.launch { repo.clearHistory() } }
}
