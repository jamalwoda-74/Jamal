package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CarlogEntry
import com.example.data.CarlogFormatters
import com.example.data.CarlogRepository
import com.example.data.CarlogSheet
import com.example.data.MonthSelection
import com.example.data.UiState
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class CarlogSheetData(
    val month: MonthSelection,
    val sheet: CarlogSheet,
    val entries: List<CarlogEntry>
) {
    val totalPerjalanan: Int get() = entries.size
    val totalJarakKm: Long get() = entries.sumOf { it.jarakKm }
    val totalBiayaTol: Long get() = entries.sumOf { it.biayaTol }
    val totalBiayaParkir: Long get() = entries.sumOf { it.biayaParkir }
    val suggestedNextKm: Long get() = entries.lastOrNull()?.kmTiba ?: 0L
    val suggestedVehicleNo: String
        get() = entries.lastOrNull()?.noKendaraan?.takeIf { it.isNotBlank() }
            ?: sheet.defaultNoKendaraan
}

@OptIn(ExperimentalCoroutinesApi::class)
class CarlogViewModel(
    private val repository: CarlogRepository,
    private val currentUserId: String,
    private val defaultDriverName: String
) : ViewModel() {

    private val _selectedMonth = MutableStateFlow(CarlogFormatters.currentMonthSelection())
    val selectedMonth: StateFlow<MonthSelection> = _selectedMonth.asStateFlow()

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    val uiState: StateFlow<UiState<CarlogSheetData>> = _selectedMonth
        .flatMapLatest { month ->
            combine(
                repository.observeSheet(currentUserId, month.sheetId),
                repository.observeEntries(currentUserId, month.sheetId)
            ) { sheetOrNull, entries ->
                val resolvedSheet = sheetOrNull ?: CarlogSheet(
                    id = month.sheetId,
                    userId = currentUserId,
                    bulan = month.displayLabel,
                    bulanKey = month.sheetId,
                    lokasiKerja = "",
                    namaDriver = defaultDriverName,
                    defaultNoKendaraan = "",
                    dibuatOleh = defaultDriverName,
                    diperiksaOleh = "",
                    disetujuiOleh = ""
                )
                CarlogSheetData(
                    month = month,
                    sheet = resolvedSheet,
                    entries = entries
                )
            }
        }
        .map<CarlogSheetData, UiState<CarlogSheetData>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing carlog data", rootError)
            emit(UiState.Error(rootError.localizedMessage ?: "Gagal memuat data carlog."))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    fun shiftMonth(deltaMonths: Int) {
        _selectedMonth.value = CarlogFormatters.shiftMonth(_selectedMonth.value.sheetId, deltaMonths)
    }

    fun selectMonth(year: Int, monthZeroBased: Int) {
        _selectedMonth.value = CarlogFormatters.fromYearMonth(year, monthZeroBased)
    }

    fun clearFeedbackMessage() {
        _feedbackMessage.value = null
    }

    fun showFeedbackMessage(message: String) {
        _feedbackMessage.value = message
    }

    fun saveSheetHeader(
        lokasiKerja: String,
        namaDriver: String,
        defaultNoKendaraan: String,
        dibuatOleh: String,
        diperiksaOleh: String,
        disetujuiOleh: String,
        onSuccess: () -> Unit = {}
    ) {
        val month = _selectedMonth.value
        viewModelScope.launch {
            _isSaving.value = true
            val result = repository.saveSheetHeader(
                userId = currentUserId,
                sheetId = month.sheetId,
                bulan = month.displayLabel,
                lokasiKerja = lokasiKerja,
                namaDriver = namaDriver,
                defaultNoKendaraan = defaultNoKendaraan,
                dibuatOleh = dibuatOleh,
                diperiksaOleh = diperiksaOleh,
                disetujuiOleh = disetujuiOleh
            )
            _isSaving.value = false
            result.onSuccess {
                _feedbackMessage.value = "Info formulir ${month.displayLabel} disimpan."
                onSuccess()
            }.onFailure { err ->
                _feedbackMessage.value = err.localizedMessage ?: "Gagal menyimpan info formulir."
            }
        }
    }

    fun saveEntry(
        existingEntry: CarlogEntry?,
        hariTanggal: String,
        noKendaraan: String,
        jamBerangkat: String,
        kmBerangkat: Long,
        jamTiba: String,
        kmTiba: Long,
        destinasiDari: String,
        destinasiKe: String,
        biayaTol: Long,
        biayaParkir: Long,
        namaUser: String,
        onSuccess: () -> Unit = {}
    ) {
        val month = _selectedMonth.value
        viewModelScope.launch {
            _isSaving.value = true
            val result = if (existingEntry == null || existingEntry.id.isBlank()) {
                repository.addEntry(
                    userId = currentUserId,
                    entry = CarlogEntry(
                        userId = currentUserId,
                        sheetId = month.sheetId,
                        rowOrder = System.currentTimeMillis(),
                        hariTanggal = hariTanggal,
                        noKendaraan = noKendaraan,
                        jamBerangkat = jamBerangkat,
                        kmBerangkat = kmBerangkat,
                        jamTiba = jamTiba,
                        kmTiba = kmTiba,
                        destinasiDari = destinasiDari,
                        destinasiKe = destinasiKe,
                        biayaTol = biayaTol,
                        biayaParkir = biayaParkir,
                        namaUser = namaUser
                    )
                )
            } else {
                repository.updateEntry(
                    userId = currentUserId,
                    entry = existingEntry.copy(
                        hariTanggal = hariTanggal,
                        noKendaraan = noKendaraan,
                        jamBerangkat = jamBerangkat,
                        kmBerangkat = kmBerangkat,
                        jamTiba = jamTiba,
                        kmTiba = kmTiba,
                        destinasiDari = destinasiDari,
                        destinasiKe = destinasiKe,
                        biayaTol = biayaTol,
                        biayaParkir = biayaParkir,
                        namaUser = namaUser
                    )
                )
            }
            _isSaving.value = false
            result.onSuccess {
                _feedbackMessage.value = if (existingEntry == null) {
                    "Baris perjalanan ditambahkan."
                } else {
                    "Baris perjalanan diperbarui."
                }
                onSuccess()
            }.onFailure { err ->
                _feedbackMessage.value = err.localizedMessage ?: "Gagal menyimpan baris perjalanan."
            }
        }
    }

    fun deleteEntry(entryId: String, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _isSaving.value = true
            val result = repository.deleteEntry(currentUserId, entryId)
            _isSaving.value = false
            result.onSuccess {
                _feedbackMessage.value = "Baris perjalanan dihapus."
                onSuccess()
            }.onFailure { err ->
                _feedbackMessage.value = err.localizedMessage ?: "Gagal menghapus baris."
            }
        }
    }

    private companion object {
        const val TAG = "CarlogVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
