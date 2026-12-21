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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.FormatUtils
import com.example.data.BillEntity
import com.example.data.CustomerEntity
import com.example.ui.components.BillCard
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.SummaryMiniTile
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.SkyLight
import com.example.ui.theme.StatusPaid
import com.example.ui.theme.StatusPaidBg

@Composable
fun CustomerHistoryScreen(
    allCustomers: List<CustomerEntity>,
    allBills: List<BillEntity>,
    selectedCustomerId: String?,
    onSelectCustomer: (String) -> Unit,
    onClearSelection: () -> Unit,
    onToggleHandedOver: (BillEntity, Boolean) -> Unit,
    onEditBill: (BillEntity) -> Unit,
    onDeleteBill: (BillEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    if (selectedCustomerId != null) {
        val customer = allCustomers.find { it.customerId == selectedCustomerId }
        val customerBills = remember(allBills, selectedCustomerId) {
            allBills.filter { it.customerId == selectedCustomerId }
        }
        val totalCollected = customerBills.sumOf { it.billAmount }
        val latestName = customer?.name ?: customerBills.firstOrNull()?.customerName ?: selectedCustomerId
        val latestAddress = customer?.address ?: customerBills.firstOrNull()?.address ?: "-"
        val previousBillAmt = customer?.previousBillAmount ?: customerBills.firstOrNull()?.billAmount ?: 0

        LazyColumn(
            modifier = modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = onClearSelection,
                                modifier = Modifier.testTag("customer_history_back")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "Back to Customer List",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = MaterialTheme.colorScheme.secondaryContainer
                                ) {
                                    Text(
                                        text = selectedCustomerId,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = latestName,
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.LocationOn,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = latestAddress,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            SummaryMiniTile(
                                label = "আগের বিলের পরিমাণ",
                                value = FormatUtils.formatTakaBn(previousBillAmt),
                                accentColor = NavyPrimary,
                                containerColor = SkyLight,
                                modifier = Modifier.weight(1f)
                            )
                            SummaryMiniTile(
                                label = "মোট সংগ্রহ (${customerBills.size} বার)",
                                value = FormatUtils.formatTaka(totalCollected),
                                accentColor = StatusPaid,
                                containerColor = StatusPaidBg,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            if (customerBills.isEmpty()) {
                item {
                    EmptyStateCard(
                        title = "কোনো বিল ইতিহাস নেই",
                        subtitle = "এই গ্রাহকের জন্য এখনো কোনো বিল রেকর্ড সংরক্ষিত নেই।",
                        icon = Icons.Outlined.Group
                    )
                }
            } else {
                item {
                    Text(
                        text = "মাসিক ও তারিখভিত্তিক পেমেন্ট ইতিহাস (${customerBills.size} টি)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                items(customerBills, key = { it.id }) { bill ->
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = FormatUtils.monthNameFromDateKey(bill.collectionDate),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(start = 6.dp)
                        )
                        BillCard(
                            bill = bill,
                            onCustomerClick = {},
                            onToggleHandedOver = { checked -> onToggleHandedOver(bill, checked) },
                            onEditClick = { onEditBill(bill) },
                            onDeleteClick = { onDeleteBill(bill) }
                        )
                    }
                }
            }
        }
    } else {
        var searchQuery by remember { mutableStateOf("") }
        val billCountByCustomer = remember(allBills) {
            allBills.groupBy { it.customerId }.mapValues { it.value.size to it.value.sumOf { b -> b.billAmount } }
        }
        val filteredCustomers = remember(allCustomers, searchQuery) {
            val q = searchQuery.trim()
            if (q.isEmpty()) allCustomers
            else allCustomers.filter {
                it.customerId.contains(q, ignoreCase = true) ||
                    it.name.contains(q, ignoreCase = true) ||
                    it.address.contains(q, ignoreCase = true)
            }
        }

        LazyColumn(
            modifier = modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Customer ID, নাম বা ঠিকানা লিখুন...") },
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Outlined.Clear, contentDescription = "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("customer_search_input")
                )
            }

            if (filteredCustomers.isEmpty()) {
                item {
                    EmptyStateCard(
                        title = "কোনো গ্রাহক পাওয়া যায়নি",
                        subtitle = "নতুন বিল সংগ্রহ করলে গ্রাহকের তথ্য ও ইতিহাস স্বয়ংক্রিয়ভাবে এখানে তৈরি হবে।",
                        icon = Icons.Outlined.Group
                    )
                }
            } else {
                items(filteredCustomers, key = { it.customerId }) { c ->
                    val stats = billCountByCustomer[c.customerId] ?: (0 to 0)
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onSelectCustomer(c.customerId) }
                            .testTag("customer_row_${c.customerId}"),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.secondaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = c.name.take(1).uppercase(),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = c.customerId,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "• ${stats.first} বিল",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = c.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${c.address} • আগের বিল: ${FormatUtils.formatTaka(c.previousBillAmount)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = FormatUtils.formatTaka(stats.second),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = StatusPaid
                                )
                                Icon(
                                    imageVector = Icons.Rounded.ChevronRight,
                                    contentDescription = "Open Customer History",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
