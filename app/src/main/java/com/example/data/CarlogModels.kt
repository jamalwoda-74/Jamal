package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Keep
@IgnoreExtraProperties
data class CarlogSheet(
    @DocumentId val id: String = "",
    val userId: String = "",
    val bulan: String = "",
    val bulanKey: String = "",
    val lokasiKerja: String = "",
    val namaDriver: String = "",
    val defaultNoKendaraan: String = "",
    val dibuatOleh: String = "",
    val diperiksaOleh: String = "",
    val disetujuiOleh: String = "",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CarlogEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val sheetId: String = "",
    val rowOrder: Long = 0L,
    val hariTanggal: String = "",
    val noKendaraan: String = "",
    val jamBerangkat: String = "",
    val kmBerangkat: Long = 0L,
    val jamTiba: String = "",
    val kmTiba: Long = 0L,
    val destinasiDari: String = "",
    val destinasiKe: String = "",
    val biayaTol: Long = 0L,
    val biayaParkir: Long = 0L,
    val namaUser: String = "",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    val jarakKm: Long
        get() = (kmTiba - kmBerangkat).coerceAtLeast(0L)
}

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

data class MonthSelection(
    val sheetId: String,
    val displayLabel: String
)

object CarlogFormatters {
    private val indonesiaLocale = Locale.forLanguageTag("id-ID")
    private val numberFormat: NumberFormat = NumberFormat.getIntegerInstance(indonesiaLocale)

    fun formatNumber(value: Long): String = numberFormat.format(value)

    fun formatRupiah(value: Long): String = "Rp ${numberFormat.format(value)}"

    fun currentMonthSelection(): MonthSelection {
        val cal = Calendar.getInstance()
        return fromYearMonth(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH))
    }

    fun shiftMonth(sheetId: String, deltaMonths: Int): MonthSelection {
        val parts = sheetId.split("-")
        val year = parts.getOrNull(0)?.toIntOrNull() ?: Calendar.getInstance().get(Calendar.YEAR)
        val monthZeroBased = (parts.getOrNull(1)?.toIntOrNull()?.minus(1))
            ?: Calendar.getInstance().get(Calendar.MONTH)
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthZeroBased)
            set(Calendar.DAY_OF_MONTH, 1)
            add(Calendar.MONTH, deltaMonths)
        }
        return fromYearMonth(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH))
    }

    fun fromYearMonth(year: Int, monthZeroBased: Int): MonthSelection {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthZeroBased)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        val key = String.format(Locale.US, "%04d-%02d", year, monthZeroBased + 1)
        val label = SimpleDateFormat("MMMM yyyy", indonesiaLocale)
            .format(cal.time)
            .replaceFirstChar { it.uppercaseChar() }
        return MonthSelection(sheetId = key, displayLabel = label)
    }

    fun todayHariTanggal(): String {
        val sdf = SimpleDateFormat("EEE, dd MMM yyyy", indonesiaLocale)
        return sdf.format(Date())
    }

    fun formatDateMillis(millis: Long): String {
        val sdf = SimpleDateFormat("EEE, dd MMM yyyy", indonesiaLocale)
        return sdf.format(Date(millis))
    }

    fun currentTimeHm(): String {
        val sdf = SimpleDateFormat("HH:mm", Locale.US)
        return sdf.format(Date())
    }
}
