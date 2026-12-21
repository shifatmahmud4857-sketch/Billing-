package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.AppConstants
import com.example.core.FormatUtils
import com.example.data.BillEntity
import com.example.ui.MonthlyDaySummary
import com.example.ui.components.SummaryMiniTile
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.SkyLight
import com.example.ui.theme.StatusPaid
import com.example.ui.theme.StatusPaidBg
import com.example.ui.theme.StatusPending
import com.example.ui.theme.StatusPendingBg

@Composable
fun MonthlyReportScreen(
    year: Int,
    month: Int,
    allBills: List<BillEntity>,
    daySummaries: List<MonthlyDaySummary>,
    onShiftMonth: (Int) -> Unit,
    onDayClick: (String) -> Unit,
    onSaveMonthlyPdf: (Int, Int, List<BillEntity>) -> Unit,
    onShareMonthlyPdf: (Int, Int, List<BillEntity>) -> Unit,
    modifier: Modifier = Modifier
) {
    val monthKey = FormatUtils.formatMonthKey(year, month)
    val monthBills = remember(allBills, monthKey) {
        allBills.filter { it.billingMonth == monthKey }
    }
    val monthTotal = remember(monthBills) { monthBills.sumOf { it.billAmount } }
    val handedTotal = remember(monthBills) { monthBills.filter { it.isHandedOver }.sumOf { it.billAmount } }
    val pendingTotal = monthTotal - handedTotal
    val activeDays = remember(daySummaries) { daySummaries.count { it.totalAmount > 0 } }
    val maxDayAmount = remember(daySummaries) { daySummaries.maxOfOrNull { it.totalAmount } ?: 1 }
    val monthBnName = AppConstants.BENGALI_MONTHS[(month - 1).coerceIn(0, 11)]

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Month Switcher Header
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { onShiftMonth(-1) },
                        modifier = Modifier.testTag("prev_month_button")
                    ) {
                        Icon(Icons.Rounded.ChevronLeft, contentDescription = "Previous Month", tint = MaterialTheme.colorScheme.primary)
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = FormatUtils.displayMonthBn(year, month),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = FormatUtils.displayMonthEn(monthKey),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = { onShiftMonth(1) },
                        modifier = Modifier.testTag("next_month_button")
                    ) {
                        Icon(Icons.Rounded.ChevronRight, contentDescription = "Next Month", tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }

        // Monthly Summary Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        SummaryMiniTile(
                            label = "মাসের সর্বমোট সংগ্রহ",
                            value = FormatUtils.formatTaka(monthTotal),
                            accentColor = NavyPrimary,
                            containerColor = SkyLight,
                            modifier = Modifier.weight(1f)
                        )
                        SummaryMiniTile(
                            label = "মোট বিল / সক্রিয় দিন",
                            value = "${monthBills.size} টি • $activeDays দিন",
                            accentColor = NavyPrimary,
                            containerColor = SkyLight,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        SummaryMiniTile(
                            label = "অফিসে জমা",
                            value = FormatUtils.formatTaka(handedTotal),
                            accentColor = StatusPaid,
                            containerColor = StatusPaidBg,
                            modifier = Modifier.weight(1f)
                        )
                        SummaryMiniTile(
                            label = "বাকি টাকা",
                            value = FormatUtils.formatTaka(pendingTotal),
                            accentColor = StatusPending,
                            containerColor = StatusPendingBg,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { onSaveMonthlyPdf(year, month, monthBills) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("save_monthly_pdf_button")
                        ) {
                            Icon(Icons.Outlined.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Save PDF")
                        }
                        OutlinedButton(
                            onClick = { onShareMonthlyPdf(year, month, monthBills) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("share_monthly_pdf_button")
                        ) {
                            Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Share PDF")
                        }
                    }
                }
            }
        }

        // Day-by-Day Sequential Breakdown (1..30/31)
        items(daySummaries, key = { it.dateKey }) { dayItem ->
            val hasData = dayItem.totalAmount > 0
            val barFraction = if (hasData && maxDayAmount > 0) {
                (dayItem.totalAmount.toFloat() / maxDayAmount.toFloat()).coerceIn(0.08f, 1f)
            } else 0f

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { onDayClick(dayItem.dateKey) },
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    1.dp,
                    if (hasData) MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
                    else MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
                )
            ) {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(
                                    if (hasData) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.surfaceVariant
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = FormatUtils.toBengaliDigits(dayItem.day.toString()),
                                style = MaterialTheme.typography.labelLarge,
                                color = if (hasData) MaterialTheme.colorScheme.onPrimary
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            val paddedDay = FormatUtils.toBengaliDigits(dayItem.day.toString().padStart(2, '0'))
                            Text(
                                text = "${FormatUtils.toBengaliDigits(dayItem.day.toString())}. $paddedDay $monthBnName",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (hasData) "${dayItem.customerCount} জন গ্রাহক • ${dayItem.billCount} টি বিল"
                                else "কোনো বিল সংগ্রহ হয়নি",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = FormatUtils.formatTakaBn(dayItem.totalAmount),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (hasData) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = if (hasData) "বিস্তারিত →" else "দেখুন",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }

                    if (hasData) {
                        Spacer(Modifier.height(8.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(SkyLight)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(barFraction)
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(MaterialTheme.colorScheme.primary)
                            )
                        }
                    }
                }
            }
        }
    }
}
