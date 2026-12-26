package com.example.moonly.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.moonly.AppContainer
import com.example.moonly.model.Symptom
import com.example.moonly.repository.SymptomRepository
import com.example.moonly.util.ApiResult
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SymptomListState(
    val isLoading: Boolean = true,
    val symptoms: List<Symptom> = emptyList(),
    val error: String? = null,
    val query: String = "",
    val isFiltered: Boolean = false
)

data class SymptomDialogState(
    val id: Int? = null,
    val name: String = "",
    val error: String? = null,
    val isSaving: Boolean = false
)

class SymptomViewModel(private val repository: SymptomRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(SymptomListState())
    val uiState: StateFlow<SymptomListState> = _uiState.asStateFlow()

    private val _dialog = MutableStateFlow<SymptomDialogState?>(null)
    val dialog: StateFlow<SymptomDialogState?> = _dialog.asStateFlow()

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val events: SharedFlow<String> = _events.asSharedFlow()

    // REQ-SYM-03 dan REQ-SYM-04
    fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val query = _uiState.value.query
            when (val result = repository.getSymptoms(query)) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(
                        isLoading = false,
                        symptoms = result.data,
                        isFiltered = query.isNotBlank()
                    )
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isLoading = false, error = result.message)
                }
            }
        }
    }

    // REQ-SYM-09 dan REQ-SYM-10
    fun onQueryChange(query: String) = _uiState.update { it.copy(query = query) }

    fun search() = load()

    fun resetSearch() {
        _uiState.update { it.copy(query = "") }
        load()
    }

    fun openAdd() {
        _dialog.value = SymptomDialogState()
    }

    fun openEdit(symptom: Symptom) {
        _dialog.value = SymptomDialogState(id = symptom.id, name = symptom.name)
    }

    fun onNameChange(name: String) = _dialog.update { it?.copy(name = name, error = null) }

    fun dismissDialog() {
        _dialog.value = null
    }

    // REQ-SYM-01, 02, 05, 06
    fun save() {
        val d = _dialog.value ?: return
        val name = d.name.trim()
        val error = when {
            name.isEmpty() -> "Nama gejala wajib diisi"
            name.length > 100 -> "Nama gejala maksimal 100 karakter"
            _uiState.value.symptoms.any { it.id != d.id && it.name.equals(name, ignoreCase = true) } ->
                "Nama gejala sudah dipakai"
            else -> null
        }
        if (error != null) {
            _dialog.update { it?.copy(error = error) }
            return
        }

        viewModelScope.launch {
            _dialog.update { it?.copy(isSaving = true) }
            val result: ApiResult<Any> =
                if (d.id == null) repository.create(name) else repository.update(d.id, name)
            when (result) {
                is ApiResult.Success -> {
                    _dialog.value = null
                    _events.emit(if (d.id == null) "Gejala berhasil ditambahkan" else "Gejala berhasil diubah")
                    load()
                }
                is ApiResult.Error -> {
                    if (result.code == 400 || result.code == 409) {
                        _dialog.update { it?.copy(isSaving = false, error = result.message) }
                    } else {
                        _dialog.update { it?.copy(isSaving = false) }
                        _events.emit(result.message)
                    }
                }
            }
        }
    }

    // REQ-SYM-07 dan REQ-SYM-08 (konfirmasi dilakukan di layar)
    fun delete(id: Int) {
        viewModelScope.launch {
            when (val result = repository.delete(id)) {
                is ApiResult.Success -> {
                    _events.emit("Gejala berhasil dihapus")
                    load()
                }
                is ApiResult.Error -> _events.emit(result.message)
            }
        }
    }

    companion object {
        fun factory(container: AppContainer) = viewModelFactory {
            initializer { SymptomViewModel(SymptomRepository(container.api)) }
        }
    }
}