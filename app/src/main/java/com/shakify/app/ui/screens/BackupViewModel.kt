package com.shakify.app.ui.screens

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.shakify.app.data.repository.BackupRepository
import com.shakify.app.di.AppContainer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface BackupOperationState {
    data object Idle : BackupOperationState
    data object Processing : BackupOperationState
    data class Success(val message: String) : BackupOperationState
    data class Error(val message: String) : BackupOperationState
}

class BackupViewModel(
    private val backupRepository: BackupRepository
) : ViewModel() {

    private val _operationState = MutableStateFlow<BackupOperationState>(BackupOperationState.Idle)
    val operationState: StateFlow<BackupOperationState> = _operationState.asStateFlow()

    fun exportBackup(destinationUri: Uri) {
        viewModelScope.launch {
            _operationState.value = BackupOperationState.Processing
            val result = backupRepository.exportDatabaseToUri(destinationUri)
            _operationState.value = result.fold(
                onSuccess = { byteCount ->
                    val kb = (byteCount / 1024L).coerceAtLeast(1L)
                    BackupOperationState.Success("Backup berhasil disimpan ($kb KB).")
                },
                onFailure = { err ->
                    BackupOperationState.Error(err.localizedMessage ?: "Gagal mengekspor backup.")
                }
            )
        }
    }

    fun restoreBackup(
        sourceUri: Uri,
        onRestored: () -> Unit
    ) {
        viewModelScope.launch {
            _operationState.value = BackupOperationState.Processing
            val result = backupRepository.restoreDatabaseFromUri(sourceUri)
            result.fold(
                onSuccess = {
                    _operationState.value = BackupOperationState.Success("Database berhasil dipulihkan.")
                    onRestored()
                },
                onFailure = { err ->
                    _operationState.value = BackupOperationState.Error(
                        err.localizedMessage ?: "Gagal memulihkan database."
                    )
                }
            )
        }
    }

    fun clearMessage() {
        _operationState.value = BackupOperationState.Idle
    }

    class Factory(private val container: AppContainer) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return BackupViewModel(backupRepository = container.backupRepository) as T
        }
    }
}
