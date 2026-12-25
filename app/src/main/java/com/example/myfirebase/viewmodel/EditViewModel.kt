package com.example.myfirebase.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myfirebase.modeldata.DetailSiswa
import com.example.myfirebase.modeldata.UIStateSiswa
import com.example.myfirebase.modeldata.toDataSiswa
import com.example.myfirebase.modeldata.toUiStateSiswa
import com.example.myfirebase.repositori.RepositorySiswa
import com.example.myfirebase.view.route.DestinasiEdit
import kotlinx.coroutines.launch

class EditViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositorySiswa: RepositorySiswa
) : ViewModel() {
    var uiStateSiswa by mutableStateOf(UIStateSiswa())
        private set

    var isLoading by mutableStateOf(true)
        private set

    var isSaving by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    private val idSiswa: Long =
        savedStateHandle.get<String>(DestinasiEdit.itemIdArg)?.toLongOrNull()
            ?: error("idSiswa tidak ditemukan di SavedStateHandle")

    init {
        loadSiswa()
    }

    private fun loadSiswa() {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                val siswa = repositorySiswa.getSatuSiswa(idSiswa)
                if (siswa != null) {
                    uiStateSiswa = siswa.toUiStateSiswa(true)
                } else {
                    errorMessage = "Data siswa tidak ditemukan"
                }
            } catch (e: Exception) {
                errorMessage = e.localizedMessage ?: "Gagal memuat data siswa"
            } finally {
                isLoading = false
            }
        }
    }

    fun updateUiState(detailsSiswa: DetailSiswa) {
        uiStateSiswa =
            UIStateSiswa(
                detailSiswa = detailsSiswa,
                isEntryValid = validasiInput(detailsSiswa)
            )
        errorMessage = null
    }

    private fun validasiInput(uiState: DetailSiswa = uiStateSiswa.detailSiswa): Boolean {
        return with(uiState) {
            nama.isNotBlank() && alamat.isNotBlank() && telpon.isNotBlank()
        }
    }

    suspend fun editSatuSiswa(): Boolean {
        if (!validasiInput(uiStateSiswa.detailSiswa) || isSaving) return false
        isSaving = true
        errorMessage = null
        return try {
            repositorySiswa.editSatuSiswa(idSiswa, uiStateSiswa.detailSiswa.toDataSiswa())
            true
        } catch (e: Exception) {
            errorMessage = e.localizedMessage ?: "Gagal memperbarui data"
            false
        } finally {
            isSaving = false
        }
    }
}
