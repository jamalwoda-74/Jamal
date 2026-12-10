package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CarlogEntry
import com.example.data.CarlogFormatters
import com.example.data.CarlogSheet
import com.example.data.MonthSelection
import com.example.ui.theme.RobotoMonoFamily

private object CarlogTableWidths {
    val Date: Dp = 124.dp
    val Vehicle: Dp = 108.dp
    val Time: Dp = 66.dp
    val Km: Dp = 84.dp
    val DestFrom: Dp = 128.dp
    val DestTo: Dp = 128.dp
    val Toll: Dp = 104.dp
    val Parking: Dp = 104.dp
    val User: Dp = 124.dp

    val DepartGroup: Dp = Time + Km
    val ArriveGroup: Dp = Time + Km
    val DestGroup: Dp = DestFrom + DestTo
    val TotalWidth: Dp = Date + Vehicle + DepartGroup + ArriveGroup + DestGroup + Toll + Parking + User
}

@Composable
fun CarlogFormHeaderCard(
    month: MonthSelection,
    sheet: CarlogSheet,
    onEditHeaderClick: () -> Unit,
    onMonthClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        modifier = Modifier.size(42.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.DirectionsCar,
                                contentDescription = stringResource(R.string.cd_company_emblem),
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                    Column {
                        Text(
                            text = stringResource(R.string.company_brand_short),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            text = stringResource(R.string.company_name_full),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = stringResource(R.string.form_title),
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                OutlinedButton(
                    onClick = onEditHeaderClick,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.testTag("edit_header_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Edit,
                        contentDescription = stringResource(R.string.cd_edit_form),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.action_edit_form_info),
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    FormMetadataLine(
                        label = stringResource(R.string.label_work_location),
                        value = sheet.lokasiKerja.ifBlank { "Belum diisi" }
                    )
                    FormMetadataLine(
                        label = stringResource(R.string.label_driver_name),
                        value = sheet.namaDriver.ifBlank { "Belum diisi" }
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Surface(
                    onClick = onMonthClick,
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                    modifier = Modifier.testTag("month_picker_chip")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CalendarMonth,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Column {
                            Text(
                                text = stringResource(R.string.label_month),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f)
                            )
                            Text(
                                text = month.displayLabel,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FormMetadataLine(label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = "$label : ",
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(96.dp)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun CarlogFormTableCard(
    data: CarlogSheetData,
    horizontalScrollState: ScrollState,
    onRowClick: (CarlogEntry) -> Unit,
    modifier: Modifier = Modifier
) {
    val borderColor = MaterialTheme.colorScheme.outline
    val headerBg = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
    val subHeaderBg = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
    val evenRowBg = MaterialTheme.colorScheme.surface
    val oddRowBg = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
    val totalRowBg = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Tabel Catatan Perjalanan",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Geser kanan ↔ untuk kolom lengkap",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(horizontalScrollState)
            ) {
                Column(
                    modifier = Modifier
                        .width(CarlogTableWidths.TotalWidth)
                        .border(1.dp, borderColor)
                ) {
                    // Two-row Grouped Header exactly matching reference photo
                    CarlogTableHeader(
                        borderColor = borderColor,
                        headerBg = headerBg,
                        subHeaderBg = subHeaderBg
                    )

                    if (data.entries.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(evenRowBg)
                                .padding(horizontal = 24.dp, vertical = 32.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.ReceiptLong,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(28.dp)
                                )
                                Column {
                                    Text(
                                        text = stringResource(R.string.empty_table_title),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = stringResource(R.string.empty_table_hint),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    } else {
                        data.entries.forEachIndexed { index, entry ->
                            CarlogTableDataRow(
                                entry = entry,
                                background = if (index % 2 == 0) evenRowBg else oddRowBg,
                                borderColor = borderColor,
                                onClick = { onRowClick(entry) }
                            )
                        }

                        // Summary / Total Row
                        CarlogTableTotalRow(
                            data = data,
                            background = totalRowBg,
                            borderColor = borderColor
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CarlogTableHeader(
    borderColor: Color,
    headerBg: Color,
    subHeaderBg: Color
) {
    val headerTextStyle = MaterialTheme.typography.labelMedium.copy(
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface
    )
    val subHeaderTextStyle = MaterialTheme.typography.labelSmall.copy(
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .background(headerBg)
    ) {
        // 1. Hari/Tanggal (full 2-tier height)
        TableHeaderCell(
            text = stringResource(R.string.col_date),
            width = CarlogTableWidths.Date,
            style = headerTextStyle,
            modifier = Modifier.fillMaxHeight()
        )
        VerticalDivider(thickness = 1.dp, color = borderColor)

        // 2. No. Kendaraan (full 2-tier height)
        TableHeaderCell(
            text = stringResource(R.string.col_vehicle_no),
            width = CarlogTableWidths.Vehicle,
            style = headerTextStyle,
            modifier = Modifier.fillMaxHeight()
        )
        VerticalDivider(thickness = 1.dp, color = borderColor)

        // 3. Berangkat (Jam | KM)
        Column(modifier = Modifier.width(CarlogTableWidths.DepartGroup)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(28.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.col_depart),
                    style = headerTextStyle,
                    textAlign = TextAlign.Center
                )
            }
            HorizontalDivider(thickness = 1.dp, color = borderColor)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(28.dp)
                    .background(subHeaderBg)
            ) {
                TableHeaderCell(
                    text = stringResource(R.string.col_time),
                    width = CarlogTableWidths.Time,
                    style = subHeaderTextStyle,
                    modifier = Modifier.fillMaxHeight()
                )
                VerticalDivider(thickness = 1.dp, color = borderColor)
                TableHeaderCell(
                    text = stringResource(R.string.col_km),
                    width = CarlogTableWidths.Km,
                    style = subHeaderTextStyle,
                    modifier = Modifier.fillMaxHeight()
                )
            }
        }
        VerticalDivider(thickness = 1.dp, color = borderColor)

        // 4. Tiba (Jam | KM)
        Column(modifier = Modifier.width(CarlogTableWidths.ArriveGroup)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(28.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.col_arrive),
                    style = headerTextStyle,
                    textAlign = TextAlign.Center
                )
            }
            HorizontalDivider(thickness = 1.dp, color = borderColor)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(28.dp)
                    .background(subHeaderBg)
            ) {
                TableHeaderCell(
                    text = stringResource(R.string.col_time),
                    width = CarlogTableWidths.Time,
                    style = subHeaderTextStyle,
                    modifier = Modifier.fillMaxHeight()
                )
                VerticalDivider(thickness = 1.dp, color = borderColor)
                TableHeaderCell(
                    text = stringResource(R.string.col_km),
                    width = CarlogTableWidths.Km,
                    style = subHeaderTextStyle,
                    modifier = Modifier.fillMaxHeight()
                )
            }
        }
        VerticalDivider(thickness = 1.dp, color = borderColor)

        // 5. Destinasi (Dari | Ke)
        Column(modifier = Modifier.width(CarlogTableWidths.DestGroup)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(28.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.col_destination),
                    style = headerTextStyle,
                    textAlign = TextAlign.Center
                )
            }
            HorizontalDivider(thickness = 1.dp, color = borderColor)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(28.dp)
                    .background(subHeaderBg)
            ) {
                TableHeaderCell(
                    text = stringResource(R.string.col_from),
                    width = CarlogTableWidths.DestFrom,
                    style = subHeaderTextStyle,
                    modifier = Modifier.fillMaxHeight()
                )
                VerticalDivider(thickness = 1.dp, color = borderColor)
                TableHeaderCell(
                    text = stringResource(R.string.col_to),
                    width = CarlogTableWidths.DestTo,
                    style = subHeaderTextStyle,
                    modifier = Modifier.fillMaxHeight()
                )
            }
        }
        VerticalDivider(thickness = 1.dp, color = borderColor)

        // 6. Biaya Tol (Rp.)
        Column(modifier = Modifier.width(CarlogTableWidths.Toll)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(28.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.col_toll_cost),
                    style = headerTextStyle,
                    textAlign = TextAlign.Center
                )
            }
            HorizontalDivider(thickness = 1.dp, color = borderColor)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(28.dp)
                    .background(subHeaderBg),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.col_currency_rp),
                    style = subHeaderTextStyle,
                    textAlign = TextAlign.Center
                )
            }
        }
        VerticalDivider(thickness = 1.dp, color = borderColor)

        // 7. Biaya Parkir (Rp.)
        Column(modifier = Modifier.width(CarlogTableWidths.Parking)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(28.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.col_parking_cost),
                    style = headerTextStyle,
                    textAlign = TextAlign.Center
                )
            }
            HorizontalDivider(thickness = 1.dp, color = borderColor)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(28.dp)
                    .background(subHeaderBg),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.col_currency_rp),
                    style = subHeaderTextStyle,
                    textAlign = TextAlign.Center
                )
            }
        }
        VerticalDivider(thickness = 1.dp, color = borderColor)

        // 8. Nama User (full 2-tier height)
        TableHeaderCell(
            text = stringResource(R.string.col_user_name),
            width = CarlogTableWidths.User,
            style = headerTextStyle,
            modifier = Modifier.fillMaxHeight()
        )
    }
    HorizontalDivider(thickness = 1.dp, color = borderColor)
}

@Composable
private fun TableHeaderCell(
    text: String,
    width: Dp,
    style: TextStyle,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .width(width)
            .padding(horizontal = 6.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = style,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun CarlogTableDataRow(
    entry: CarlogEntry,
    background: Color,
    borderColor: Color,
    onClick: () -> Unit
) {
    val bodyStyle = MaterialTheme.typography.bodySmall.copy(
        color = MaterialTheme.colorScheme.onSurface
    )
    val monoStyle = bodyStyle.copy(
        fontFamily = RobotoMonoFamily,
        fontFeatureSettings = "tnum"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .background(background)
            .clickable(onClick = onClick)
            .testTag("carlog_row_${entry.id}")
    ) {
        TableDataCell(
            text = entry.hariTanggal,
            width = CarlogTableWidths.Date,
            style = bodyStyle,
            alignment = Alignment.CenterStart,
            textAlign = TextAlign.Start
        )
        VerticalDivider(thickness = 1.dp, color = borderColor)

        TableDataCell(
            text = entry.noKendaraan,
            width = CarlogTableWidths.Vehicle,
            style = monoStyle.copy(fontWeight = FontWeight.Medium),
            alignment = Alignment.Center,
            textAlign = TextAlign.Center
        )
        VerticalDivider(thickness = 1.dp, color = borderColor)

        TableDataCell(
            text = entry.jamBerangkat.ifBlank { "-" },
            width = CarlogTableWidths.Time,
            style = monoStyle,
            alignment = Alignment.Center,
            textAlign = TextAlign.Center
        )
        VerticalDivider(thickness = 1.dp, color = borderColor)

        TableDataCell(
            text = CarlogFormatters.formatNumber(entry.kmBerangkat),
            width = CarlogTableWidths.Km,
            style = monoStyle,
            alignment = Alignment.CenterEnd,
            textAlign = TextAlign.End
        )
        VerticalDivider(thickness = 1.dp, color = borderColor)

        TableDataCell(
            text = entry.jamTiba.ifBlank { "-" },
            width = CarlogTableWidths.Time,
            style = monoStyle,
            alignment = Alignment.Center,
            textAlign = TextAlign.Center
        )
        VerticalDivider(thickness = 1.dp, color = borderColor)

        TableDataCell(
            text = CarlogFormatters.formatNumber(entry.kmTiba),
            width = CarlogTableWidths.Km,
            style = monoStyle,
            alignment = Alignment.CenterEnd,
            textAlign = TextAlign.End
        )
        VerticalDivider(thickness = 1.dp, color = borderColor)

        TableDataCell(
            text = entry.destinasiDari.ifBlank { "-" },
            width = CarlogTableWidths.DestFrom,
            style = bodyStyle,
            alignment = Alignment.CenterStart,
            textAlign = TextAlign.Start
        )
        VerticalDivider(thickness = 1.dp, color = borderColor)

        TableDataCell(
            text = entry.destinasiKe.ifBlank { "-" },
            width = CarlogTableWidths.DestTo,
            style = bodyStyle,
            alignment = Alignment.CenterStart,
            textAlign = TextAlign.Start
        )
        VerticalDivider(thickness = 1.dp, color = borderColor)

        TableDataCell(
            text = if (entry.biayaTol > 0) CarlogFormatters.formatNumber(entry.biayaTol) else "-",
            width = CarlogTableWidths.Toll,
            style = monoStyle,
            alignment = Alignment.CenterEnd,
            textAlign = TextAlign.End
        )
        VerticalDivider(thickness = 1.dp, color = borderColor)

        TableDataCell(
            text = if (entry.biayaParkir > 0) CarlogFormatters.formatNumber(entry.biayaParkir) else "-",
            width = CarlogTableWidths.Parking,
            style = monoStyle,
            alignment = Alignment.CenterEnd,
            textAlign = TextAlign.End
        )
        VerticalDivider(thickness = 1.dp, color = borderColor)

        TableDataCell(
            text = entry.namaUser.ifBlank { "-" },
            width = CarlogTableWidths.User,
            style = bodyStyle,
            alignment = Alignment.CenterStart,
            textAlign = TextAlign.Start
        )
    }
    HorizontalDivider(thickness = 1.dp, color = borderColor)
}

@Composable
private fun CarlogTableTotalRow(
    data: CarlogSheetData,
    background: Color,
    borderColor: Color
) {
    val labelStyle = MaterialTheme.typography.labelMedium.copy(
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface
    )
    val monoBold = MaterialTheme.typography.labelMedium.copy(
        fontFamily = RobotoMonoFamily,
        fontFeatureSettings = "tnum",
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface
    )

    val leftSpanWidth = CarlogTableWidths.Date +
        CarlogTableWidths.Vehicle +
        CarlogTableWidths.DepartGroup +
        CarlogTableWidths.ArriveGroup +
        CarlogTableWidths.DestGroup

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .background(background),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .width(leftSpanWidth)
                .fillMaxHeight()
                .padding(horizontal = 12.dp),
            contentAlignment = Alignment.CenterEnd
        ) {
            Text(
                text = "TOTAL (${data.totalPerjalanan} Perjalanan • ${CarlogFormatters.formatNumber(data.totalJarakKm)} KM)",
                style = labelStyle
            )
        }
        VerticalDivider(thickness = 1.dp, color = borderColor)

        TableDataCell(
            text = CarlogFormatters.formatNumber(data.totalBiayaTol),
            width = CarlogTableWidths.Toll,
            style = monoBold,
            alignment = Alignment.CenterEnd,
            textAlign = TextAlign.End
        )
        VerticalDivider(thickness = 1.dp, color = borderColor)

        TableDataCell(
            text = CarlogFormatters.formatNumber(data.totalBiayaParkir),
            width = CarlogTableWidths.Parking,
            style = monoBold,
            alignment = Alignment.CenterEnd,
            textAlign = TextAlign.End
        )
        VerticalDivider(thickness = 1.dp, color = borderColor)

        TableDataCell(
            text = CarlogFormatters.formatRupiah(data.totalBiayaTol + data.totalBiayaParkir),
            width = CarlogTableWidths.User,
            style = monoBold,
            alignment = Alignment.CenterEnd,
            textAlign = TextAlign.End
        )
    }
}

@Composable
private fun TableDataCell(
    text: String,
    width: Dp,
    style: TextStyle,
    alignment: Alignment,
    textAlign: TextAlign
) {
    Box(
        modifier = Modifier
            .width(width)
            .fillMaxHeight()
            .padding(horizontal = 8.dp, vertical = 12.dp),
        contentAlignment = alignment
    ) {
        Text(
            text = text,
            style = style,
            textAlign = textAlign,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun CarlogApprovalFooterCard(
    sheet: CarlogSheet,
    onEditApprovalClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borderColor = MaterialTheme.colorScheme.outline
    val headerBg = MaterialTheme.colorScheme.surfaceVariant

    Card(
        onClick = onEditApprovalClick,
        modifier = modifier
            .fillMaxWidth()
            .testTag("approval_footer_card"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(headerBg)
                    .height(IntrinsicSize.Min)
            ) {
                ApprovalHeaderCell(
                    text = stringResource(R.string.approval_made_by),
                    modifier = Modifier.weight(1f)
                )
                VerticalDivider(thickness = 1.dp, color = borderColor)
                ApprovalHeaderCell(
                    text = stringResource(R.string.approval_checked_by),
                    modifier = Modifier.weight(1f)
                )
                VerticalDivider(thickness = 1.dp, color = borderColor)
                ApprovalHeaderCell(
                    text = stringResource(R.string.approval_approved_by),
                    modifier = Modifier.weight(1f)
                )
            }
            HorizontalDivider(thickness = 1.dp, color = borderColor)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
            ) {
                ApprovalValueCell(
                    name = sheet.dibuatOleh,
                    role = stringResource(R.string.role_driver),
                    modifier = Modifier.weight(1f)
                )
                VerticalDivider(thickness = 1.dp, color = borderColor)
                ApprovalValueCell(
                    name = sheet.diperiksaOleh,
                    role = stringResource(R.string.role_admin),
                    modifier = Modifier.weight(1f)
                )
                VerticalDivider(thickness = 1.dp, color = borderColor)
                ApprovalValueCell(
                    name = sheet.disetujuiOleh,
                    role = stringResource(R.string.role_coordinator),
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun ApprovalHeaderCell(text: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.padding(horizontal = 8.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun ApprovalValueCell(
    name: String,
    role: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(horizontal = 8.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = name.ifBlank { "—" },
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
            color = if (name.isBlank()) {
                MaterialTheme.colorScheme.onSurfaceVariant
            } else {
                MaterialTheme.colorScheme.primary
            },
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = role,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}
