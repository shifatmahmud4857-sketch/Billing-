package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.FormatUtils
import com.example.data.BillEntity
import com.example.ui.components.BillCard
import com.example.ui.components.DateNavigatorBar
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.SummaryMiniTile
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.SkyLight
import com.example.ui.theme.StatusPaid
import com.example.ui.theme.StatusPaidBg
import com.example.ui.theme.StatusPending
import com.example.ui.theme.StatusPendingBg

@Composable
fun DailyReportScreen(
    selectedDate: String,
    allBills: List<BillEntity>,
    onDateChanged: (String) -> Unit,
    onCustomerClick: (String) -> Unit,
    onToggleHandedOver: (BillEntity, Boolean) -> Unit,
    onEditBill: (BillEntity) -> Unit,
    onDeleteBill: (BillEntity) -> Unit,
    onSaveDailyPdf: (String, List<BillEntity>) -> Unit,
    onShareDailyPdf: (String, List<BillEntity>) -> Unit,
    modifier: Modifier = Modifier
) {
    val dailyBills = remember(allBills, selectedDate) {
        allBills.filter { it.collectionDate == selectedDate }
    }
    val totalAmount = remember(dailyBills) { dailyBills.sumOf { it.billAmount } }
    val customerCount = remember(dailyBills) { dailyBills.map { it.customerId }.distinct().size }
    val handedBills = remember(dailyBills) { dailyBills.filter { it.isHandedOver } }
    val pendingBills = remember(dailyBills) { dailyBills.filter { !it.isHandedOver } }
    val handedAmount = handedBills.sumOf { it.billAmount }
    val pendingAmount = pendingBills.sumOf { it.billAmount }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            DateNavigatorBar(
                dateKey = selectedDate,
                onDateChanged = onDateChanged
            )
        }

        // Daily Closing Summary Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "দৈনিক ক্লোজিং সামারি (Daily Closing)",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        SummaryMiniTile(
                            label = "মোট সংগ্রহ",
                            value = FormatUtils.formatTaka(totalAmount),
                            accentColor = NavyPrimary,
                            containerColor = SkyLight,
                            modifier = Modifier.weight(1f)
                        )
                        SummaryMiniTile(
                            label = "মোট গ্রাহক",
                            value = "$customerCount জন (${dailyBills.size} বিল)",
                            accentColor = NavyPrimary,
                            containerColor = SkyLight,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        SummaryMiniTile(
                            label = "অফিসে জমা (${handedBills.size} টি)",
                            value = FormatUtils.formatTaka(handedAmount),
                            accentColor = StatusPaid,
                            containerColor = StatusPaidBg,
                            modifier = Modifier.weight(1f)
                        )
                        SummaryMiniTile(
                            label = "বাকি (${pendingBills.size} টি)",
                            value = FormatUtils.formatTaka(pendingAmount),
                            accentColor = StatusPending,
                            containerColor = StatusPendingBg,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { onSaveDailyPdf(selectedDate, dailyBills) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("save_daily_pdf_button")
                        ) {
                            Icon(Icons.Outlined.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Save PDF")
                        }
                        OutlinedButton(
                            onClick = { onShareDailyPdf(selectedDate, dailyBills) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("share_daily_pdf_button")
                        ) {
                            Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Share PDF")
                        }
                    }
                }
            }
        }

        if (dailyBills.isEmpty()) {
            item {
                EmptyStateCard(
                    title = "এই তারিখে কোনো বিল সংগ্রহ হয়নি",
                    subtitle = "${FormatUtils.displayDateBn(selectedDate)} তারিখে কোনো বিল রেকর্ড নেই।",
                    icon = Icons.Outlined.Today
                )
            }
        } else {
            item {
                Text(
                    text = "বিলের তালিকা (${dailyBills.size} টি বিল)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
            items(dailyBills, key = { it.id }) { bill ->
                BillCard(
                    bill = bill,
                    onCustomerClick = { onCustomerClick(bill.customerId) },
                    onToggleHandedOver = { checked -> onToggleHandedOver(bill, checked) },
                    onEditClick = { onEditBill(bill) },
                    onDeleteClick = { onDeleteBill(bill) }
                )
            }
        }
    }
}
