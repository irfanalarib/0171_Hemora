package com.example.hemora.viewmodel.stok

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.hemora.modeldata.StokData
import com.example.hemora.repositori.RepositoryStok
import com.example.hemora.repositori.SessionManager
import kotlinx.coroutines.launch
import java.io.IOException
import java.net.HttpURLConnection

// # Status halaman daftar stok
sealed interface StatusUiStok {
    data class Success(val stok: List<StokData> = listOf()) : StatusUiStok
    object Error : StatusUiStok
    object Loading : StatusUiStok
    object Unauthorized : StatusUiStok
}

// # ViewModel daftar dan pencarian stok (UC-08, UC-14)
class StokViewModel(
    private val repositoryStok: RepositoryStok,
    private val sessionManager: SessionManager
) : ViewModel() {

    var statusUiStok: StatusUiStok by mutableStateOf(StatusUiStok.Loading)
        private set

    var searchQuery by mutableStateOf("")
        private set

    private var semuaStok: List<StokData> = emptyList()

    // # Memuat semua stok dari API (REQ-30)
    fun loadStok() {
        viewModelScope.launch {
            statusUiStok = StatusUiStok.Loading
            statusUiStok = try {
                val response = repositoryStok.getStok(null)
                when {
                    response.isSuccessful -> {
                        semuaStok = response.body()?.data ?: emptyList()
                        StatusUiStok.Success(filterList(semuaStok, searchQuery))
                    }
                    response.code() == HttpURLConnection.HTTP_UNAUTHORIZED -> {
                        sessionManager.clearSession()
                        StatusUiStok.Unauthorized
                    }
                    else -> StatusUiStok.Error
                }
            } catch (e: IOException) {
                StatusUiStok.Error
            } catch (e: Exception) {
                StatusUiStok.Error
            }
        }
    }

    // # Memperbarui kata kunci pencarian (REQ-31)
    fun updateSearchQuery(query: String) {
        searchQuery = query
        if (statusUiStok is StatusUiStok.Success) {
            statusUiStok = StatusUiStok.Success(filterList(semuaStok, query))
        }
    }

    // # Memfilter stok berdasarkan golongan darah
    private fun filterList(list: List<StokData>, query: String): List<StokData> {
        if (query.isBlank()) return list
        val keyword = query.trim().uppercase()
        return list.filter { it.golonganDarah.contains(keyword) }
    }
}