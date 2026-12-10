package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.auth.signOut
import com.example.data.CarlogEntry
import com.example.data.CarlogFormatters
import com.example.data.UiState
import com.example.ui.theme.RobotoMonoFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CarlogScreen(
    viewModel: CarlogViewModel,
    userEmail: String,
    userDisplayName: String
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val selectedMonth by viewModel.selectedMonth.collectAsStateWithLifecycle()
    val isSaving by viewModel.isSaving.collectAsStateWithLifecycle()
    val feedbackMessage by viewModel.feedbackMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val tableHorizontalScroll = rememberScrollState()

    var showAccountMenu by remember { mutableStateOf(false) }
    var showMonthPicker by remember { mutableStateOf(false) }
    var showHeaderEditor by remember { mutableStateOf(false) }
    var editingEntry by remember { mutableStateOf<CarlogEntry?>(null) }
    var isAddingNewEntry by remember { mutableStateOf(false) }

    LaunchedEffect(feedbackMessage) {
        val msg = feedbackMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearFeedbackMessage()
    }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                ),
                title = {
                    Column {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = selectedMonth.displayLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { viewModel.shiftMonth(-1) },
                        modifier = Modifier.testTag("prev_month_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ChevronLeft,
                            contentDescription = stringResource(R.string.cd_month_prev)
                        )
                    }
                    IconButton(
                        onClick = { viewModel.shiftMonth(1) },
                        modifier = Modifier.testTag("next_month_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ChevronRight,
                            contentDescription = stringResource(R.string.cd_month_next)
                        )
                    }

                    val currentSuccess = (uiState as? UiState.Success<CarlogSheetData>)?.data
                    IconButton(
                        onClick = {
                            if (currentSuccess != null) {
                                CarlogPdfExporter.exportAndShare(context, currentSuccess)
                                    .onFailure { err ->
                                        viewModel.showFeedbackMessage(
                                            err.localizedMessage ?: "Gagal mengekspor PDF."
                                        )
                                    }
                            }
                        },
                        enabled = currentSuccess != null,
                        modifier = Modifier.testTag("export_pdf_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PictureAsPdf,
                            contentDescription = stringResource(R.string.cd_export_pdf),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }

                    Box {
                        IconButton(
                            onClick = { showAccountMenu = true },
                            modifier = Modifier.testTag("account_menu_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AccountCircle,
                                contentDescription = stringResource(R.string.cd_account_menu)
                            )
                        }
                        DropdownMenu(
                            expanded = showAccountMenu,
                            onDismissRequest = { showAccountMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = {
                                    Column {
                                        Text(
                                            text = userDisplayName.ifBlank { "Driver" },
                                            style = MaterialTheme.typography.labelLarge
                                        )
                                        if (userEmail.isNotBlank()) {
                                            Text(
                                                text = userEmail,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                },
                                onClick = { showAccountMenu = false },
                                enabled = false
                            )
                            DropdownMenuItem(
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.Logout,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                },
                                text = {
                                    Text(
                                        text = stringResource(R.string.action_sign_out),
                                        color = MaterialTheme.colorScheme.error
                                    )
                                },
                                onClick = {
                                    showAccountMenu = false
                                    signOut(credentialManager = credentialManager, scope = scope)
                                }
                            )
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            if (uiState is UiState.Success) {
                ExtendedFloatingActionButton(
                    onClick = {
                        editingEntry = null
                        isAddingNewEntry = true
                    },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.testTag("add_entry_fab"),
                    icon = {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = null
                        )
                    },
                    text = {
                        Text(
                            text = stringResource(R.string.action_add_trip),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                )
            }
        }
    ) { innerPadding ->
        when (val state = uiState) {
            is UiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator()
                        Text(
                            text = "Memuat formulir carlog...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            is UiState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ErrorOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(44.dp)
                        )
                        Text(
                            text = state.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Button(onClick = { viewModel.shiftMonth(0) }) {
                            Text(stringResource(R.string.action_retry))
                        }
                    }
                }
            }

            is UiState.Success -> {
                val data = state.data
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Column(
                        modifier = Modifier
                            .widthIn(max = 1040.dp)
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 92.dp)),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        CarlogKpiStrip(data = data)

                        CarlogFormHeaderCard(
                            month = data.month,
                            sheet = data.sheet,
                            onEditHeaderClick = { showHeaderEditor = true },
                            onMonthClick = { showMonthPicker = true }
                        )

                        CarlogFormTableCard(
                            data = data,
                            horizontalScrollState = tableHorizontalScroll,
                            onRowClick = { entry ->
                                isAddingNewEntry = false
                                editingEntry = entry
                            }
                        )

                        CarlogApprovalFooterCard(
                            sheet = data.sheet,
                            onEditApprovalClick = { showHeaderEditor = true }
                        )

                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }

                if (isAddingNewEntry || editingEntry != null) {
                    val activeEntry = editingEntry
                    CarlogEntryEditorSheet(
                        existingEntry = activeEntry,
                        defaultVehicleNo = data.suggestedVehicleNo,
                        suggestedKmBerangkat = data.suggestedNextKm,
                        isSaving = isSaving,
                        onDismiss = {
                            isAddingNewEntry = false
                            editingEntry = null
                        },
                        onSave = { hariTanggal, noKendaraan, jamBerangkat, kmBerangkat, jamTiba, kmTiba, dari, ke, tol, parkir, namaUser ->
                            viewModel.saveEntry(
                                existingEntry = activeEntry,
                                hariTanggal = hariTanggal,
                                noKendaraan = noKendaraan,
                                jamBerangkat = jamBerangkat,
                                kmBerangkat = kmBerangkat,
                                jamTiba = jamTiba,
                                kmTiba = kmTiba,
                                destinasiDari = dari,
                                destinasiKe = ke,
                                biayaTol = tol,
                                biayaParkir = parkir,
                                namaUser = namaUser,
                                onSuccess = {
                                    isAddingNewEntry = false
                                    editingEntry = null
                                }
                            )
                        },
                        onDelete = activeEntry?.takeIf { it.id.isNotBlank() }?.let { entry ->
                            {
                                viewModel.deleteEntry(
                                    entryId = entry.id,
                                    onSuccess = {
                                        isAddingNewEntry = false
                                        editingEntry = null
                                    }
                                )
                            }
                        }
                    )
                }

                if (showHeaderEditor) {
                    CarlogHeaderEditorSheet(
                        month = data.month,
                        sheet = data.sheet,
                        isSaving = isSaving,
                        onDismiss = { showHeaderEditor = false },
                        onSave = { lokasi, driver, plat, dibuat, diperiksa, disetujui ->
                            viewModel.saveSheetHeader(
                                lokasiKerja = lokasi,
                                namaDriver = driver,
                                defaultNoKendaraan = plat,
                                dibuatOleh = dibuat,
                                diperiksaOleh = diperiksa,
                                disetujuiOleh = disetujui,
                                onSuccess = { showHeaderEditor = false }
                            )
                        }
                    )
                }

                if (showMonthPicker) {
                    MonthPickerDialog(
                        currentSelection = data.month,
                        onDismiss = { showMonthPicker = false },
                        onSelectMonth = { year, monthZeroBased ->
                            viewModel.selectMonth(year, monthZeroBased)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun CarlogKpiStrip(data: CarlogSheetData) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        KpiPill(
            label = "Trip",
            value = data.totalPerjalanan.toString(),
            modifier = Modifier.weight(0.75f)
        )
        KpiPill(
            label = "Jarak",
            value = "${CarlogFormatters.formatNumber(data.totalJarakKm)} km",
            modifier = Modifier.weight(1f)
        )
        KpiPill(
            label = "Tol",
            value = CarlogFormatters.formatRupiah(data.totalBiayaTol),
            modifier = Modifier.weight(1.15f)
        )
        KpiPill(
            label = "Parkir",
            value = CarlogFormatters.formatRupiah(data.totalBiayaParkir),
            modifier = Modifier.weight(1.1f)
        )
    }
}

@Composable
private fun KpiPill(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = RobotoMonoFamily,
                    fontFeatureSettings = "tnum",
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
