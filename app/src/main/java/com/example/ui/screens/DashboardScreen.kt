package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.FactCheck
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PendingActions
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.FormatUtils
import com.example.data.BillEntity
import com.example.ui.AppScreen
import com.example.ui.DashboardStats
import com.example.ui.components.BillCard
import com.example.ui.components.EmptyStateCard
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.SkyAccent
import com.example.ui.theme.SkyContainer
import com.example.ui.theme.SkyLight
import com.example.ui.theme.StatusPaid
import com.example.ui.theme.StatusPaidBg
import com.example.ui.theme.StatusPending
import com.example.ui.theme.StatusPendingBg

@Composable
fun DashboardScreen(
    stats: DashboardStats,
    recentBills: List<BillEntity>,
    onNavigate: (AppScreen) -> Unit,
    onCustomerClick: (String) -> Unit,
    onToggleHandedOver: (BillEntity, Boolean) -> Unit,
    onEditBill: (BillEntity) -> Unit,
    onDeleteBill: (BillEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val today = FormatUtils.todayDateKey()
    val monthLabel = FormatUtils.displayMonthBn(FormatUtils.currentYear(), FormatUtils.currentMonth())
    val handoverProgress = if (stats.todayTotal > 0) {
        (stats.todayHandedOverAmount.toFloat() / stats.todayTotal.toFloat()).coerceIn(0f, 1f)
    } else 0f

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Hero Banner Card (Today + Monthly Total)
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                shadowElevation = 4.dp,
                color = NavyPrimary
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_wifi_bg),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.matchParentSize()
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        NavyDeep.copy(alpha = 0.88f),
                                        NavyPrimary.copy(alpha = 0.65f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(SkyAccent.copy(alpha = 0.25f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Wifi,
                                        contentDescription = null,
                                        tint = SkyContainer,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = "আজকের মোট বিল সংগ্রহ",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = SkyContainer
                                    )
                                    Text(
                                        text = FormatUtils.displayDateBn(today),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CrispWhite.copy(alpha = 0.78f)
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = CrispWhite.copy(alpha = 0.16f)
                            ) {
                                Text(
                                    text = "${stats.todayBillsCount} টি বিল",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = CrispWhite,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(Modifier.height(14.dp))

                        Text(
                            text = FormatUtils.formatTaka(stats.todayTotal),
                            style = MaterialTheme.typography.displaySmall.copy(fontSize = 34.sp),
                            fontWeight = FontWeight.Bold,
                            color = CrispWhite
                        )
                        Text(
                            text = "চলতি মাস ($monthLabel): ${FormatUtils.formatTaka(stats.monthTotal)}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SkyContainer
                        )

                        Spacer(Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            HeroMiniStat(
                                label = "আজ অফিসে জমা",
                                value = FormatUtils.formatTaka(stats.todayHandedOverAmount),
                                accent = Color(0xFF6EE7B7),
                                modifier = Modifier.weight(1f)
                            )
                            HeroMiniStat(
                                label = "জমা বাকি আছে",
                                value = FormatUtils.formatTaka(stats.todayPendingAmount),
                                accent = Color(0xFFFCD34D),
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(Modifier.height(14.dp))
                        Button(
                            onClick = { onNavigate(AppScreen.NEW_BILL) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CrispWhite,
                                contentColor = NavyPrimary
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("dashboard_add_bill_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.AddCircleOutline,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "নতুন বিল সংগ্রহ করুন (New Bill)",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // 2. Quick Actions Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickActionTile(
                    icon = Icons.Outlined.FactCheck,
                    label = "অফিসে জমা",
                    onClick = { onNavigate(AppScreen.OFFICE_HANDOVER) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quick_handover_button")
                )
                QuickActionTile(
                    icon = Icons.Outlined.Today,
                    label = "দৈনিক রিপোর্ট",
                    onClick = { onNavigate(AppScreen.DAILY_REPORT) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quick_daily_button")
                )
                QuickActionTile(
                    icon = Icons.Outlined.CalendarMonth,
                    label = "মাসিক রিপোর্ট",
                    onClick = { onNavigate(AppScreen.MONTHLY_REPORT) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quick_monthly_button")
                )
                QuickActionTile(
                    icon = Icons.Outlined.PictureAsPdf,
                    label = "PDF রিপোর্ট",
                    onClick = { onNavigate(AppScreen.PDF_REPORTS) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quick_pdf_button")
                )
            }
        }

        // 3. Complete 8-metric Dashboard Grid
        item {
            Text(
                text = "হিসাব সংক্ষিপ্ত বিবরণ (Live Summary)",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MetricCard(
                        title = "আজকের মোট বিল সংগ্রহ",
                        value = FormatUtils.formatTaka(stats.todayTotal),
                        icon = Icons.Outlined.AccountBalanceWallet,
                        iconTint = NavyPrimary,
                        iconBg = SkyLight,
                        modifier = Modifier.weight(1f)
                    )
                    MetricCard(
                        title = "চলতি মাসের মোট সংগ্রহ",
                        value = FormatUtils.formatTaka(stats.monthTotal),
                        icon = Icons.Outlined.CalendarMonth,
                        iconTint = SkyAccent,
                        iconBg = SkyLight,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MetricCard(
                        title = "আজ বিল দিয়েছেন",
                        value = "${stats.todayCustomersCount} জন",
                        icon = Icons.Outlined.Group,
                        iconTint = NavyPrimary,
                        iconBg = SkyLight,
                        modifier = Modifier.weight(1f)
                    )
                    MetricCard(
                        title = "চলতি মাসে মোট বিল",
                        value = "${stats.monthBillsCount} টি",
                        icon = Icons.Outlined.ReceiptLong,
                        iconTint = NavyPrimary,
                        iconBg = SkyLight,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MetricCard(
                        title = "অফিসে বুঝিয়ে দেওয়া (আজ)",
                        value = FormatUtils.formatTaka(stats.todayHandedOverAmount),
                        icon = Icons.Rounded.CheckCircle,
                        iconTint = StatusPaid,
                        iconBg = StatusPaidBg,
                        modifier = Modifier.weight(1f)
                    )
                    MetricCard(
                        title = "জমা হয়নি (আজ বাকি)",
                        value = FormatUtils.formatTaka(stats.todayPendingAmount),
                        icon = Icons.Rounded.PendingActions,
                        iconTint = StatusPending,
                        iconBg = StatusPendingBg,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MetricCard(
                        title = "আজকের মোট বিলের সংখ্যা",
                        value = "${stats.todayBillsCount} টি",
                        icon = Icons.Outlined.TaskAlt,
                        iconTint = NavyPrimary,
                        iconBg = SkyLight,
                        modifier = Modifier.weight(1f)
                    )
                    MetricCard(
                        title = "মাসিক মোট সংগ্রহ",
                        value = FormatUtils.formatTakaBn(stats.monthTotal),
                        icon = Icons.Outlined.AccountBalanceWallet,
                        iconTint = NavyPrimary,
                        iconBg = SkyContainer.copy(alpha = 0.6f),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 4. Daily Closing Summary Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "আজকের ডেইলি ক্লোজিং (Daily Closing)",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = FormatUtils.displayDateBn(today),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        TextButton(onClick = { onNavigate(AppScreen.OFFICE_HANDOVER) }) {
                            Text("বিস্তারিত")
                            Icon(
                                imageVector = Icons.Rounded.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { handoverProgress },
                        color = StatusPaid,
                        trackColor = StatusPendingBg,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(999.dp))
                    )
                    Spacer(Modifier.height(10.dp))

                    ClosingRow("মোট বিল সংগ্রহ", FormatUtils.formatTaka(stats.todayTotal), MaterialTheme.colorScheme.primary)
                    ClosingRow("মোট গ্রাহক সংখ্যা", "${stats.todayCustomersCount} জন", MaterialTheme.colorScheme.onSurface)
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 6.dp),
                        color = MaterialTheme.colorScheme.outlineVariant
                    )
                    ClosingRow(
                        "অফিসে বুঝিয়ে দেওয়া (${stats.todayHandedOverCount} টি বিল)",
                        FormatUtils.formatTaka(stats.todayHandedOverAmount),
                        StatusPaid
                    )
                    ClosingRow(
                        "বাকি থাকা বিল (${stats.todayPendingCount} টি বিল)",
                        FormatUtils.formatTaka(stats.todayPendingAmount),
                        StatusPending
                    )
                }
            }
        }

        // 5. Recent Collections Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "সাম্প্রতিক বিলসমূহ (Recent Bills)",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                TextButton(onClick = { onNavigate(AppScreen.ALL_BILLS) }) {
                    Text("সব দেখুন")
                }
            }
        }

        if (recentBills.isEmpty()) {
            item {
                EmptyStateCard(
                    title = "এখনো কোনো বিল এন্ট্রি নেই",
                    subtitle = "প্রথম WiFi বিল সংগ্রহ করতে নিচের বাটনে ট্যাপ করুন। সব হিসাব ফোনের অফলাইন ডাটাবেসে নিরাপদে জমা থাকবে।",
                    actionLabel = "প্রথম বিল যোগ করুন",
                    onAction = { onNavigate(AppScreen.NEW_BILL) }
                )
            }
        } else {
            items(recentBills.take(5), key = { it.id }) { bill ->
                BillCard(
                    bill = bill,
                    onCustomerClick = { onCustomerClick(bill.customerId) },
                    onToggleHandedOver = { checked -> onToggleHandedOver(bill, checked) },
                    onEditClick = { onEditBill(bill) },
                    onDeleteClick = { onDeleteBill(bill) }
                )
            }
        }

        item { Spacer(Modifier.height(8.dp)) }
    }
}

@Composable
private fun HeroMiniStat(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = CrispWhite.copy(alpha = 0.12f)
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = CrispWhite.copy(alpha = 0.85f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun QuickActionTile(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.secondaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun MetricCard(
    title: String,
    value: String,
    icon: ImageVector,
    iconTint: Color,
    iconBg: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.8f))
    ) {
        Column(modifier = Modifier.padding(13.dp)) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(fontSize = 18.sp),
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ClosingRow(label: String, value: String, valueColor: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = valueColor
        )
    }
}
