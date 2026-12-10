package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CarlogEntry
import com.example.data.CarlogFormatters
import com.example.data.CarlogSheet
import com.example.data.MonthSelection
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CarlogEntryEditorSheet(
    existingEntry: CarlogEntry?,
    defaultVehicleNo: String,
    suggestedKmBerangkat: Long,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onSave: (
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
        namaUser: String
    ) -> Unit,
    onDelete: (() -> Unit)?
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var hariTanggal by remember(existingEntry) {
        mutableStateOf(existingEntry?.hariTanggal ?: CarlogFormatters.todayHariTanggal())
    }
    var noKendaraan by remember(existingEntry) {
        mutableStateOf(existingEntry?.noKendaraan ?: defaultVehicleNo)
    }
    var jamBerangkat by remember(existingEntry) {
        mutableStateOf(existingEntry?.jamBerangkat ?: CarlogFormatters.currentTimeHm())
    }
    var kmBerangkatText by remember(existingEntry) {
        val initial = existingEntry?.kmBerangkat ?: suggestedKmBerangkat
        mutableStateOf(if (initial > 0L || existingEntry != null) initial.toString() else "")
    }
    var jamTiba by remember(existingEntry) {
        mutableStateOf(existingEntry?.jamTiba ?: "")
    }
    var kmTibaText by remember(existingEntry) {
        val initial = existingEntry?.kmTiba ?: 0L
        mutableStateOf(if (initial > 0L || existingEntry != null) initial.toString() else "")
    }
    var destinasiDari by remember(existingEntry) {
        mutableStateOf(existingEntry?.destinasiDari ?: "")
    }
    var destinasiKe by remember(existingEntry) {
        mutableStateOf(existingEntry?.destinasiKe ?: "")
    }
    var biayaTolText by remember(existingEntry) {
        val initial = existingEntry?.biayaTol ?: 0L
        mutableStateOf(if (initial > 0L) initial.toString() else "")
    }
    var biayaParkirText by remember(existingEntry) {
        val initial = existingEntry?.biayaParkir ?: 0L
        mutableStateOf(if (initial > 0L) initial.toString() else "")
    }
    var namaUser by remember(existingEntry) {
        mutableStateOf(existingEntry?.namaUser ?: "")
    }
    var validationError by remember { mutableStateOf<String?>(null) }

    var showDatePicker by remember { mutableStateOf(false) }
    var timePickerTarget by remember { mutableStateOf<String?>(null) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val kmStartVal = kmBerangkatText.toLongOrNull() ?: 0L
    val kmEndVal = kmTibaText.toLongOrNull() ?: 0L
    val distancePreview = if (kmEndVal >= kmStartVal && kmTibaText.isNotBlank()) kmEndVal - kmStartVal else null

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (existingEntry == null) "Tambah Catatan Perjalanan" else "Edit Catatan Perjalanan",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                if (distancePreview != null) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = "Jarak: ${CarlogFormatters.formatNumber(distancePreview)} km",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            if (validationError != null) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = validationError ?: "",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = hariTanggal,
                    onValueChange = { if (it.length <= 60) hariTanggal = it },
                    label = { Text(stringResource(R.string.col_date)) },
                    singleLine = true,
                    trailingIcon = {
                        IconButton(onClick = { showDatePicker = true }) {
                            Icon(
                                imageVector = Icons.Filled.CalendarToday,
                                contentDescription = "Pilih tanggal"
                            )
                        }
                    },
                    modifier = Modifier
                        .weight(1.25f)
                        .testTag("input_hari_tanggal")
                )
                OutlinedTextField(
                    value = noKendaraan,
                    onValueChange = { if (it.length <= 30) noKendaraan = it.uppercase() },
                    label = { Text(stringResource(R.string.col_vehicle_no)) },
                    placeholder = { Text("B 1234 KML") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("input_no_kendaraan")
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Text(
                text = stringResource(R.string.col_depart),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = jamBerangkat,
                    onValueChange = { if (it.length <= 15) jamBerangkat = it },
                    label = { Text("Jam Berangkat") },
                    placeholder = { Text("08:00") },
                    singleLine = true,
                    trailingIcon = {
                        IconButton(onClick = { timePickerTarget = "depart" }) {
                            Icon(
                                imageVector = Icons.Filled.AccessTime,
                                contentDescription = "Pilih jam berangkat"
                            )
                        }
                    },
                    modifier = Modifier
                        .weight(0.9f)
                        .testTag("input_jam_berangkat")
                )
                OutlinedTextField(
                    value = kmBerangkatText,
                    onValueChange = { text ->
                        kmBerangkatText = text.filter { it.isDigit() }.take(7)
                    },
                    label = { Text("KM Berangkat") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .weight(1.1f)
                        .testTag("input_km_berangkat")
                )
            }

            Text(
                text = stringResource(R.string.col_arrive),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = jamTiba,
                    onValueChange = { if (it.length <= 15) jamTiba = it },
                    label = { Text("Jam Tiba") },
                    placeholder = { Text("09:30") },
                    singleLine = true,
                    trailingIcon = {
                        IconButton(onClick = { timePickerTarget = "arrive" }) {
                            Icon(
                                imageVector = Icons.Filled.AccessTime,
                                contentDescription = "Pilih jam tiba"
                            )
                        }
                    },
                    modifier = Modifier
                        .weight(0.9f)
                        .testTag("input_jam_tiba")
                )
                OutlinedTextField(
                    value = kmTibaText,
                    onValueChange = { text ->
                        kmTibaText = text.filter { it.isDigit() }.take(7)
                    },
                    label = { Text("KM Tiba") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .weight(1.1f)
                        .testTag("input_km_tiba")
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Text(
                text = stringResource(R.string.col_destination),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = destinasiDari,
                    onValueChange = { if (it.length <= 120) destinasiDari = it },
                    label = { Text(stringResource(R.string.col_from)) },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("input_destinasi_dari")
                )
                OutlinedTextField(
                    value = destinasiKe,
                    onValueChange = { if (it.length <= 120) destinasiKe = it },
                    label = { Text(stringResource(R.string.col_to)) },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("input_destinasi_ke")
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = biayaTolText,
                    onValueChange = { text ->
                        biayaTolText = text.filter { it.isDigit() }.take(9)
                    },
                    label = { Text("${stringResource(R.string.col_toll_cost)} (Rp)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("input_biaya_tol")
                )
                OutlinedTextField(
                    value = biayaParkirText,
                    onValueChange = { text ->
                        biayaParkirText = text.filter { it.isDigit() }.take(9)
                    },
                    label = { Text("${stringResource(R.string.col_parking_cost)} (Rp)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("input_biaya_parkir")
                )
            }

            OutlinedTextField(
                value = namaUser,
                onValueChange = { if (it.length <= 100) namaUser = it },
                label = { Text(stringResource(R.string.col_user_name)) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_nama_user")
            )

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (existingEntry != null && onDelete != null) {
                    OutlinedButton(
                        onClick = { showDeleteConfirm = true },
                        enabled = !isSaving,
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Delete,
                            contentDescription = stringResource(R.string.action_delete),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                OutlinedButton(
                    onClick = onDismiss,
                    enabled = !isSaving,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Text(stringResource(R.string.action_cancel))
                }
                Button(
                    onClick = {
                        val cleanDate = hariTanggal.trim()
                        val cleanPlate = noKendaraan.trim()
                        val kmStart = kmBerangkatText.toLongOrNull() ?: 0L
                        val kmEnd = kmTibaText.toLongOrNull() ?: kmStart
                        val tol = biayaTolText.toLongOrNull() ?: 0L
                        val parkir = biayaParkirText.toLongOrNull() ?: 0L

                        when {
                            cleanDate.isEmpty() -> {
                                validationError = "Hari/Tanggal wajib diisi."
                            }
                            cleanPlate.isEmpty() -> {
                                validationError = "No. Kendaraan wajib diisi."
                            }
                            kmTibaText.isNotBlank() && kmEnd < kmStart -> {
                                validationError = "KM Tiba tidak boleh lebih kecil dari KM Berangkat."
                            }
                            else -> {
                                validationError = null
                                onSave(
                                    cleanDate,
                                    cleanPlate,
                                    jamBerangkat.trim(),
                                    kmStart,
                                    jamTiba.trim(),
                                    kmEnd,
                                    destinasiDari.trim(),
                                    destinasiKe.trim(),
                                    tol,
                                    parkir,
                                    namaUser.trim()
                                )
                            }
                        }
                    },
                    enabled = !isSaving,
                    modifier = Modifier
                        .weight(1.4f)
                        .height(48.dp)
                        .testTag("save_entry_button")
                ) {
                    if (isSaving) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(stringResource(R.string.action_save))
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = System.currentTimeMillis())
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            hariTanggal = CarlogFormatters.formatDateMillis(millis)
                        }
                        showDatePicker = false
                    }
                ) {
                    Text(stringResource(R.string.action_save))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (timePickerTarget != null) {
        val cal = Calendar.getInstance()
        val timePickerState = rememberTimePickerState(
            initialHour = cal.get(Calendar.HOUR_OF_DAY),
            initialMinute = cal.get(Calendar.MINUTE),
            is24Hour = true
        )
        AlertDialog(
            onDismissRequest = { timePickerTarget = null },
            title = {
                Text(
                    if (timePickerTarget == "depart") "Pilih Jam Berangkat" else "Pilih Jam Tiba"
                )
            },
            text = { TimePicker(state = timePickerState) },
            confirmButton = {
                TextButton(
                    onClick = {
                        val formatted = String.format(
                            Locale.US,
                            "%02d:%02d",
                            timePickerState.hour,
                            timePickerState.minute
                        )
                        if (timePickerTarget == "depart") {
                            jamBerangkat = formatted
                        } else {
                            jamTiba = formatted
                        }
                        timePickerTarget = null
                    }
                ) {
                    Text(stringResource(R.string.action_save))
                }
            },
            dismissButton = {
                TextButton(onClick = { timePickerTarget = null }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }

    if (showDeleteConfirm && onDelete != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Hapus Baris Perjalanan?") },
            text = { Text("Baris tanggal $hariTanggal akan dihapus permanen dari formulir ini.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        onDelete()
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text(stringResource(R.string.action_delete))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CarlogHeaderEditorSheet(
    month: MonthSelection,
    sheet: CarlogSheet,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onSave: (
        lokasiKerja: String,
        namaDriver: String,
        defaultNoKendaraan: String,
        dibuatOleh: String,
        diperiksaOleh: String,
        disetujuiOleh: String
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var lokasiKerja by remember(sheet) { mutableStateOf(sheet.lokasiKerja) }
    var namaDriver by remember(sheet) { mutableStateOf(sheet.namaDriver) }
    var defaultPlate by remember(sheet) { mutableStateOf(sheet.defaultNoKendaraan) }
    var dibuatOleh by remember(sheet) { mutableStateOf(sheet.dibuatOleh) }
    var diperiksaOleh by remember(sheet) { mutableStateOf(sheet.diperiksaOleh) }
    var disetujuiOleh by remember(sheet) { mutableStateOf(sheet.disetujuiOleh) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Info Formulir — ${month.displayLabel}",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )

            OutlinedTextField(
                value = lokasiKerja,
                onValueChange = { if (it.length <= 120) lokasiKerja = it },
                label = { Text(stringResource(R.string.label_work_location)) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_lokasi_kerja")
            )

            OutlinedTextField(
                value = namaDriver,
                onValueChange = { if (it.length <= 100) namaDriver = it },
                label = { Text(stringResource(R.string.label_driver_name)) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_nama_driver")
            )

            OutlinedTextField(
                value = defaultPlate,
                onValueChange = { if (it.length <= 30) defaultPlate = it.uppercase() },
                label = { Text("No. Kendaraan Default") },
                placeholder = { Text("B 1234 KML") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                modifier = Modifier.fillMaxWidth()
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Text(
                text = "Kolom Tanda Tangan / Persetujuan",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )

            OutlinedTextField(
                value = dibuatOleh,
                onValueChange = { if (it.length <= 100) dibuatOleh = it },
                label = { Text("${stringResource(R.string.approval_made_by)} (${stringResource(R.string.role_driver)})") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = diperiksaOleh,
                onValueChange = { if (it.length <= 100) diperiksaOleh = it },
                label = { Text("${stringResource(R.string.approval_checked_by)} (${stringResource(R.string.role_admin)})") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = disetujuiOleh,
                onValueChange = { if (it.length <= 100) disetujuiOleh = it },
                label = { Text("${stringResource(R.string.approval_approved_by)} (${stringResource(R.string.role_coordinator)})") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    enabled = !isSaving,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Text(stringResource(R.string.action_cancel))
                }
                Button(
                    onClick = {
                        onSave(
                            lokasiKerja,
                            namaDriver,
                            defaultPlate,
                            dibuatOleh,
                            diperiksaOleh,
                            disetujuiOleh
                        )
                    },
                    enabled = !isSaving,
                    modifier = Modifier
                        .weight(1.4f)
                        .height(48.dp)
                        .testTag("save_header_button")
                ) {
                    if (isSaving) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(stringResource(R.string.action_save))
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MonthPickerDialog(
    currentSelection: MonthSelection,
    onDismiss: () -> Unit,
    onSelectMonth: (year: Int, monthZeroBased: Int) -> Unit
) {
    val parts = currentSelection.sheetId.split("-")
    val initialYear = parts.getOrNull(0)?.toIntOrNull() ?: Calendar.getInstance().get(Calendar.YEAR)
    val initialMonth = (parts.getOrNull(1)?.toIntOrNull()?.minus(1))
        ?: Calendar.getInstance().get(Calendar.MONTH)

    var selectedYear by remember { mutableIntStateOf(initialYear) }
    val months = remember {
        listOf("Jan", "Feb", "Mar", "Apr", "Mei", "Jun", "Jul", "Agu", "Sep", "Okt", "Nov", "Des")
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Pilih Bulan Formulir") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { selectedYear -= 1 }) {
                        Icon(
                            imageVector = Icons.Filled.ChevronLeft,
                            contentDescription = "Tahun sebelumnya"
                        )
                    }
                    Text(
                        text = selectedYear.toString(),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    IconButton(onClick = { selectedYear += 1 }) {
                        Icon(
                            imageVector = Icons.Filled.ChevronRight,
                            contentDescription = "Tahun berikutnya"
                        )
                    }
                }

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    months.forEachIndexed { index, label ->
                        val isSelected = selectedYear == initialYear && index == initialMonth
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                onSelectMonth(selectedYear, index)
                                onDismiss()
                            },
                            label = { Text(label) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        }
    )
}
