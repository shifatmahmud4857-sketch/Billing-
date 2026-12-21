package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.RadioButtonChecked
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.core.AppConstants
import com.example.core.FormatUtils
import com.example.data.BillEntity
import com.example.data.CustomerEntity
import com.example.ui.BillCollectViewModel
import com.example.ui.components.showNativeDatePicker
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.SkyLight
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.StatusDangerBg
import com.example.ui.theme.StatusPaid
import com.example.ui.theme.StatusPaidBg
import com.example.ui.theme.StatusPending
import com.example.ui.theme.StatusPendingBg
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewBillScreen(
    viewModel: BillCollectViewModel,
    allCustomers: List<CustomerEntity>,
    editingBill: BillEntity?,
    onSaved: () -> Unit,
    onCancelEdit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var idDigits by remember(editingBill) {
        mutableStateOf(
            if (editingBill != null) FormatUtils.normalizeCustomerDigits(editingBill.customerId) else ""
        )
    }
    var customerName by remember(editingBill) { mutableStateOf(editingBill?.customerName ?: "") }
    var selectedAddress by remember(editingBill) {
        mutableStateOf(editingBill?.address ?: AppConstants.ADDRESSES.first())
    }
    var isCustomAmount by remember(editingBill) {
        mutableStateOf(editingBill != null && editingBill.billAmount !in AppConstants.PRESET_AMOUNTS)
    }
    var selectedPresetAmount by remember(editingBill) {
        mutableStateOf(
            when {
                editingBill == null -> 500
                editingBill.billAmount in AppConstants.PRESET_AMOUNTS -> editingBill.billAmount
                else -> 500
            }
        )
    }
    var customAmountText by remember(editingBill) {
        mutableStateOf(
            if (editingBill != null && editingBill.billAmount !in AppConstants.PRESET_AMOUNTS) {
                editingBill.billAmount.toString()
            } else ""
        )
    }
    // null = not selected yet? Default true (Paid / হ্যাঁ) or let user pick clearly.
    var isPreviousPaid by remember(editingBill) { mutableStateOf(editingBill?.isPreviousPaid ?: true) }
    var collectionDate by remember(editingBill) {
        mutableStateOf(editingBill?.collectionDate ?: FormatUtils.todayDateKey())
    }
    var notes by remember(editingBill) { mutableStateOf(editingBill?.notes ?: "") }

    var matchedCustomer by remember(editingBill) { mutableStateOf<CustomerEntity?>(null) }
    var addressExpanded by remember { mutableStateOf(false) }
    var amountExpanded by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showDuplicateDialog by remember { mutableStateOf(false) }
    var pendingSaveAmount by remember { mutableStateOf(0) }

    val fullCustomerId = FormatUtils.buildCustomerId(idDigits)

    // Auto-lookup whenever digits change (for new bill mode)
    LaunchedEffect(idDigits, editingBill) {
        if (editingBill == null && idDigits.isNotEmpty()) {
            val found = viewModel.findCustomerById(fullCustomerId)
            matchedCustomer = found
            if (found != null) {
                customerName = found.name
                selectedAddress = if (found.address in AppConstants.ADDRESSES) found.address else found.address
                if (found.previousBillAmount in AppConstants.PRESET_AMOUNTS) {
                    isCustomAmount = false
                    selectedPresetAmount = found.previousBillAmount
                    customAmountText = ""
                } else {
                    isCustomAmount = true
                    customAmountText = found.previousBillAmount.toString()
                }
            }
        } else if (idDigits.isEmpty()) {
            matchedCustomer = null
        }
    }

    val customerSuggestions = remember(idDigits, allCustomers) {
        if (idDigits.isEmpty()) emptyList()
        else allCustomers.filter {
            it.customerId.contains(idDigits, ignoreCase = true) ||
                it.name.contains(idDigits, ignoreCase = true)
        }.take(4)
    }

    fun resolveAmount(): Int {
        return if (isCustomAmount) customAmountText.trim().toIntOrNull() ?: 0
        else selectedPresetAmount
    }

    fun attemptSave() {
        errorMessage = null
        if (idDigits.isBlank()) {
            errorMessage = "অনুগ্রহ করে Customer ID-এর সংখ্যা লিখুন (যেমন: 001)"
            return
        }
        if (customerName.isBlank()) {
            errorMessage = "অনুগ্রহ করে গ্রাহকের নাম লিখুন"
            return
        }
        if (selectedAddress.isBlank()) {
            errorMessage = "অনুগ্রহ করে ঠিকানা নির্বাচন করুন"
            return
        }
        val amt = resolveAmount()
        if (amt <= 0) {
            errorMessage = "সঠিক বিলের পরিমাণ লিখুন (০ এর বেশি)"
            return
        }

        if (editingBill != null) {
            viewModel.saveEditedBill(
                original = editingBill,
                newCustomerId = fullCustomerId,
                newCustomerName = customerName,
                newAddress = selectedAddress,
                newAmount = amt,
                newIsPreviousPaid = isPreviousPaid,
                newCollectionDate = collectionDate,
                onDone = onSaved
            )
        } else {
            scope.launch {
                val isDuplicate = viewModel.isDuplicateForMonth(fullCustomerId, collectionDate)
                if (isDuplicate) {
                    pendingSaveAmount = amt
                    showDuplicateDialog = true
                } else {
                    viewModel.saveNewBill(
                        customerId = fullCustomerId,
                        customerName = customerName,
                        address = selectedAddress,
                        amount = amt,
                        isPreviousPaid = isPreviousPaid,
                        collectionDate = collectionDate,
                        isDuplicate = false,
                        notes = notes,
                        onDone = {
                            idDigits = ""
                            customerName = ""
                            customAmountText = ""
                            notes = ""
                            matchedCustomer = null
                            isCustomAmount = false
                            selectedPresetAmount = 500
                            onSaved()
                        }
                    )
                }
            }
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header banner when editing
        if (editingBill != null) {
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = StatusPendingBg,
                    border = BorderStroke(1.dp, StatusPending.copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "বিল Edit মোড (${editingBill.customerId})",
                                style = MaterialTheme.typography.titleSmall,
                                color = StatusPending,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "পরিবর্তনের আগে ও পরের তথ্য Audit History-তে সংরক্ষিত হবে।",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        TextButton(onClick = onCancelEdit) {
                            Text("Cancel")
                        }
                    }
                }
            }
        }

        // Main Form Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // A. Customer ID with locked DI- prefix
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Customer ID (DI- Prefix স্থায়ী)",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        OutlinedTextField(
                            value = idDigits,
                            onValueChange = { raw ->
                                idDigits = FormatUtils.normalizeCustomerDigits(raw)
                                errorMessage = null
                            },
                            label = { Text("শুধু সংখ্যা লিখুন (যেমন: 001)") },
                            prefix = {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                    modifier = Modifier.padding(end = 8.dp)
                                ) {
                                    Text(
                                        text = AppConstants.CUSTOMER_ID_PREFIX,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            },
                            trailingIcon = {
                                IconButton(
                                    onClick = {
                                        scope.launch {
                                            val found = viewModel.findCustomerById(fullCustomerId)
                                            matchedCustomer = found
                                            if (found != null) {
                                                customerName = found.name
                                                selectedAddress = found.address
                                                if (found.previousBillAmount in AppConstants.PRESET_AMOUNTS) {
                                                    isCustomAmount = false
                                                    selectedPresetAmount = found.previousBillAmount
                                                } else {
                                                    isCustomAmount = true
                                                    customAmountText = found.previousBillAmount.toString()
                                                }
                                            } else {
                                                viewModel.emitMessage("$fullCustomerId নতুন গ্রাহক — তথ্য ম্যানুয়ালি লিখুন")
                                            }
                                        }
                                    },
                                    modifier = Modifier.testTag("search_customer_id_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Search,
                                        contentDescription = "Search Customer ID",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("customer_id_input")
                        )

                        // Auto Customer Info matched banner
                        AnimatedVisibility(visible = matchedCustomer != null) {
                            val c = matchedCustomer
                            if (c != null) {
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    color = SkyLight,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.AutoAwesome,
                                            contentDescription = null,
                                            tint = NavyPrimary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Column {
                                            Text(
                                                text = "পুরোনো গ্রাহকের তথ্য স্বয়ংক্রিয়ভাবে লোড হয়েছে",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = NavyPrimary,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = "${c.customerId} • ${c.name} • ${c.address} • আগের বিল: ${FormatUtils.formatTakaBn(c.previousBillAmount)}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Quick suggestion chips when typing
                        if (matchedCustomer == null && customerSuggestions.isNotEmpty() && editingBill == null) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "সংরক্ষিত গ্রাহক থেকে নির্বাচন করুন:",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                customerSuggestions.forEach { s ->
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable {
                                                idDigits = FormatUtils.normalizeCustomerDigits(s.customerId)
                                            }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "${s.customerId} — ${s.name}",
                                                style = MaterialTheme.typography.labelLarge
                                            )
                                            Text(
                                                text = "${s.address} • ${FormatUtils.formatTaka(s.previousBillAmount)}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // C. Customer Name
                    OutlinedTextField(
                        value = customerName,
                        onValueChange = {
                            customerName = it
                            errorMessage = null
                        },
                        label = { Text("গ্রাহকের নাম (Customer Name)") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.Person,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("customer_name_input")
                    )

                    // D. Address Dropdown (exact 9 Banskhali locations)
                    ExposedDropdownMenuBox(
                        expanded = addressExpanded,
                        onExpandedChange = { addressExpanded = !addressExpanded }
                    ) {
                        OutlinedTextField(
                            value = selectedAddress,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("ঠিকানা (Address Selection)") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.LocationOn,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            },
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = addressExpanded)
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                .fillMaxWidth()
                                .testTag("address_dropdown")
                        )
                        ExposedDropdownMenu(
                            expanded = addressExpanded,
                            onDismissRequest = { addressExpanded = false }
                        ) {
                            AppConstants.ADDRESSES.forEachIndexed { idx, addr ->
                                DropdownMenuItem(
                                    text = { Text("${idx + 1}. $addr") },
                                    onClick = {
                                        selectedAddress = addr
                                        addressExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    // E. Bill Amount Dropdown (500..1500 + Custom Amount)
                    ExposedDropdownMenuBox(
                        expanded = amountExpanded,
                        onExpandedChange = { amountExpanded = !amountExpanded }
                    ) {
                        OutlinedTextField(
                            value = if (isCustomAmount) "Custom Amount (নিজের মতো লিখুন)"
                            else FormatUtils.formatTakaBn(selectedPresetAmount),
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("বিলের পরিমাণ (Bill Amount)") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.Payments,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            },
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = amountExpanded)
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                .fillMaxWidth()
                                .testTag("amount_dropdown")
                        )
                        ExposedDropdownMenu(
                            expanded = amountExpanded,
                            onDismissRequest = { amountExpanded = false }
                        ) {
                            AppConstants.PRESET_AMOUNTS.forEach { amt ->
                                DropdownMenuItem(
                                    text = { Text("$amt টাকা") },
                                    onClick = {
                                        isCustomAmount = false
                                        selectedPresetAmount = amt
                                        amountExpanded = false
                                        errorMessage = null
                                    }
                                )
                            }
                            HorizontalDivider()
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = "Custom Amount",
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                },
                                onClick = {
                                    isCustomAmount = true
                                    amountExpanded = false
                                }
                            )
                        }
                    }

                    AnimatedVisibility(visible = isCustomAmount) {
                        OutlinedTextField(
                            value = customAmountText,
                            onValueChange = { raw ->
                                customAmountText = raw.filter { it.isDigit() }.take(7)
                                errorMessage = null
                            },
                            label = { Text("Custom টাকার পরিমাণ লিখুন") },
                            suffix = { Text("টাকা") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("custom_amount_input")
                        )
                    }

                    // F. Previous Payment Status ("আগে পেমেন্ট হয়েছে কি?")
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "আগে পেমেন্ট হয়েছে কি? (Previous Payment Status)",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            PaymentStatusOption(
                                selected = isPreviousPaid,
                                title = "হ্যাঁ",
                                subtitle = "Paid",
                                selectedColor = StatusPaid,
                                selectedBg = StatusPaidBg,
                                onClick = { isPreviousPaid = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("previous_paid_yes")
                            )
                            PaymentStatusOption(
                                selected = !isPreviousPaid,
                                title = "না",
                                subtitle = "Not Paid",
                                selectedColor = StatusDanger,
                                selectedBg = StatusDangerBg,
                                onClick = { isPreviousPaid = false },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("previous_paid_no")
                            )
                        }
                    }

                    // G. Collection Date Picker
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "বিল সংগ্রহের তারিখ (Collection Date)",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    showNativeDatePicker(context, collectionDate) { picked ->
                                        collectionDate = picked
                                    }
                                }
                                .testTag("collection_date_picker"),
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.CalendarToday,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Column {
                                        Text(
                                            text = FormatUtils.displayDateBn(collectionDate),
                                            style = MaterialTheme.typography.titleMedium
                                        )
                                        Text(
                                            text = collectionDate,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Text(
                                    text = "পরিবর্তন করুন",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    // Optional short note
                    if (editingBill == null) {
                        OutlinedTextField(
                            value = notes,
                            onValueChange = { notes = it },
                            label = { Text("মন্তব্য (ঐচ্ছিক / Optional Note)") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    // Inline error
                    AnimatedVisibility(visible = errorMessage != null) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = StatusDangerBg
                        ) {
                            Text(
                                text = errorMessage.orEmpty(),
                                color = StatusDanger,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp)
                            )
                        }
                    }

                    // H. Save Bill Button
                    Button(
                        onClick = { attemptSave() },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("save_bill_button")
                    ) {
                        Icon(
                            imageVector = if (editingBill != null) Icons.Outlined.CheckCircle else Icons.Outlined.Save,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (editingBill != null) "Update Bill (পরিবর্তন সংরক্ষণ)"
                            else "Save Bill (বিল সংরক্ষণ করুন)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (editingBill != null) {
                        OutlinedButton(
                            onClick = onCancelEdit,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Text("বাতিল করুন (Cancel Edit)")
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }

    // Duplicate Bill Alert Dialog
    if (showDuplicateDialog) {
        AlertDialog(
            onDismissRequest = { showDuplicateDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Outlined.WarningAmber,
                    contentDescription = null,
                    tint = StatusPending,
                    modifier = Modifier.size(34.dp)
                )
            },
            title = {
                Text(
                    text = "ডুপ্লিকেট বিল সতর্কবার্তা",
                    style = MaterialTheme.typography.titleLarge,
                    color = StatusPending
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = AppConstants.DUPLICATE_ALERT_MESSAGE,
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = "$fullCustomerId • $customerName • ${FormatUtils.formatTaka(pendingSaveAmount)}",
                            style = MaterialTheme.typography.labelLarge,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDuplicateDialog = false
                        viewModel.saveNewBill(
                            customerId = fullCustomerId,
                            customerName = customerName,
                            address = selectedAddress,
                            amount = pendingSaveAmount,
                            isPreviousPaid = isPreviousPaid,
                            collectionDate = collectionDate,
                            isDuplicate = true,
                            notes = notes,
                            onDone = {
                                idDigits = ""
                                customerName = ""
                                customAmountText = ""
                                notes = ""
                                matchedCustomer = null
                                isCustomAmount = false
                                selectedPresetAmount = 500
                                onSaved()
                            }
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusPending),
                    modifier = Modifier.testTag("duplicate_continue_button")
                ) {
                    Text("Continue")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDuplicateDialog = false },
                    modifier = Modifier.testTag("duplicate_cancel_button")
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun PaymentStatusOption(
    selected: Boolean,
    title: String,
    subtitle: String,
    selectedColor: androidx.compose.ui.graphics.Color,
    selectedBg: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) selectedBg else MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) selectedColor else MaterialTheme.colorScheme.outline
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = if (selected) Icons.Rounded.RadioButtonChecked
                else Icons.Rounded.RadioButtonUnchecked,
                contentDescription = null,
                tint = if (selected) selectedColor else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (selected) selectedColor else MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (selected) selectedColor else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
