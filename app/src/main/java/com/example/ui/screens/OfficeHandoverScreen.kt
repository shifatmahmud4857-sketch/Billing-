package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FactCheck
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.FormatUtils
import com.example.data.BillEntity
import com.example.ui.components.DateNavigatorBar
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.StatusPill
import com.example.ui.components.SummaryMiniTile
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.SkyLight
import com.example.ui.theme.StatusPaid
import com.example.ui.theme.StatusPaidBg
import com.example.ui.theme.StatusPending
import com.example.ui.theme.StatusPendingBg

@Composable
fun OfficeHandoverScreen(
    selectedDate: String,
    allBills: List<BillEntity>,
    onDateChanged: (String) -> Unit,
    onToggleHandedOver: (BillEntity, Boolean) -> Unit,
    onMarkAllForDate: (String, Boolean) -> Unit,
    onCustomerClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    // 0 = Selected Date, 1 = All Pending, 2 = All Bills
    var filterMode by remember { mutableIntStateOf(0) }

    val filteredBills = remember(allBills, selectedDate, filterMode) {
        when (filterMode) {
            0 -> allBills.filter { it.collectionDate == selectedDate }
            1 -> allBills.filter { !it.isHandedOver }
            else -> allBills
        }
    }

    val totalCount = filteredBills.size
    val handedBills = remember(filteredBills) { filteredBills.filter { it.isHandedOver } }
    val pendingBills = remember(filteredBills) { filteredBills.filter { !it.isHandedOver } }
    val totalAmount = filteredBills.sumOf { it.billAmount }
    val handedAmount = handedBills.sumOf { it.billAmount }
    val pendingAmount = pendingBills.sumOf { it.billAmount }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = filterMode == 0,
                    onClick = { filterMode = 0 },
                    label = { Text("তারিখ অনুযায়ী") },
                    modifier = Modifier.testTag("handover_filter_date")
                )
                FilterChip(
                    selected = filterMode == 1,
                    onClick = { filterMode = 1 },
                    label = { Text("সব বাকি") },
                    modifier = Modifier.testTag("handover_filter_pending")
                )
                FilterChip(
                    selected = filterMode == 2,
                    onClick = { filterMode = 2 },
                    label = { Text("সকল বিল") },
                    modifier = Modifier.testTag("handover_filter_all")
                )
            }
        }

        if (filterMode == 0) {
            item {
                DateNavigatorBar(dateKey = selectedDate, onDateChanged = onDateChanged)
            }
        }

        // Complete 6-metric Office Handover Summary
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "অফিসে জমা সারসংক্ষেপ (Handover Summary)",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SummaryMiniTile(
                            label = "মোট বিল",
                            value = "$totalCount টি",
                            accentColor = NavyPrimary,
                            containerColor = SkyLight,
                            modifier = Modifier.weight(1f)
                        )
                        SummaryMiniTile(
                            label = "বুঝিয়ে দেওয়া বিল",
                            value = "${handedBills.size} টি",
                            accentColor = StatusPaid,
                            containerColor = StatusPaidBg,
                            modifier = Modifier.weight(1f)
                        )
                        SummaryMiniTile(
                            label = "বাকি বিল",
                            value = "${pendingBills.size} টি",
                            accentColor = StatusPending,
                            containerColor = StatusPendingBg,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SummaryMiniTile(
                            label = "মোট সংগ্রহ",
                            value = FormatUtils.formatTaka(totalAmount),
                            accentColor = NavyPrimary,
                            containerColor = SkyLight,
                            modifier = Modifier.weight(1f)
                        )
                        SummaryMiniTile(
                            label = "বুঝিয়ে দেওয়া টাকা",
                            value = FormatUtils.formatTaka(handedAmount),
                            accentColor = StatusPaid,
                            containerColor = StatusPaidBg,
                            modifier = Modifier.weight(1f)
                        )
                        SummaryMiniTile(
                            label = "বাকি টাকা",
                            value = FormatUtils.formatTaka(pendingAmount),
                            accentColor = StatusPending,
                            containerColor = StatusPendingBg,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    if (filterMode == 0 && filteredBills.isNotEmpty()) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            TextButton(
                                onClick = { onMarkAllForDate(selectedDate, false) },
                                modifier = Modifier.testTag("unmark_all_handover")
                            ) {
                                Text("সব আনচেক করুন", color = StatusPending)
                            }
                            OutlinedButton(
                                onClick = { onMarkAllForDate(selectedDate, true) },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.testTag("mark_all_handover")
                            ) {
                                Text("সব জমা দিন ✓", color = StatusPaid)
                            }
                        }
                    }
                }
            }
        }

        // Table Header
        if (filteredBills.isNotEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Customer ID",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.width(86.dp)
                        )
                        Text(
                            "নাম",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            "বিল",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.width(66.dp)
                        )
                        Text(
                            "অফিসে জমা",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            items(filteredBills, key = { it.id }) { bill ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        1.dp,
                        if (bill.isHandedOver) StatusPaid.copy(alpha = 0.3f)
                        else MaterialTheme.colorScheme.outline
                    )
                ) {
                    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = bill.customerId,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .width(86.dp)
                                    .clickable { onCustomerClick(bill.customerId) }
                            )
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { onCustomerClick(bill.customerId) }
                            ) {
                                Text(
                                    text = bill.customerName,
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = FormatUtils.displayShortDateBn(bill.collectionDate),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = FormatUtils.formatTaka(bill.billAmount),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.width(66.dp)
                            )
                            Checkbox(
                                checked = bill.isHandedOver,
                                onCheckedChange = { checked -> onToggleHandedOver(bill, checked) },
                                colors = CheckboxDefaults.colors(checkedColor = StatusPaid),
                                modifier = Modifier.testTag("office_tick_${bill.id}")
                            )
                        }
                        Spacer(Modifier.height(2.dp))
                        StatusPill(
                            label = if (bill.isHandedOver) "হিসাব বুঝিয়ে দেওয়া হয়েছে" else "বাকি আছে",
                            fgColor = if (bill.isHandedOver) StatusPaid else StatusPending,
                            bgColor = if (bill.isHandedOver) StatusPaidBg else StatusPendingBg
                        )
                    }
                }
            }
        } else {
            item {
                EmptyStateCard(
                    title = "কোনো বিল তালিকা নেই",
                    subtitle = "এই ফিল্টারে কোনো বিল পাওয়া যায়নি।",
                    icon = Icons.Outlined.FactCheck
                )
            }
        }
    }
}
