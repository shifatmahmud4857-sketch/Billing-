package com.example.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "customers")
data class CustomerEntity(
    @PrimaryKey val customerId: String, // e.g., "DI-001"
    val name: String,
    val address: String,
    val previousBillAmount: Int,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "bills",
    indices = [
        Index("customerId"),
        Index("collectionDate"),
        Index("billingMonth"),
        Index("billingYear")
    ]
)
data class BillEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val customerId: String,
    val customerName: String,
    val address: String,
    val billAmount: Int,
    val isPreviousPaid: Boolean, // true = Paid (হ্যাঁ), false = Not Paid (না)
    val collectionDate: String, // "yyyy-MM-dd"
    val billingMonth: String,   // "yyyy-MM"
    val billingYear: Int,       // e.g., 2026
    val collectedAt: Long = System.currentTimeMillis(),
    val isHandedOver: Boolean = false,
    val handedOverAt: Long? = null,
    val isDuplicate: Boolean = false,
    val notes: String = ""
) {
    val previousPaymentLabel: String
        get() = if (isPreviousPaid) "Paid" else "Not Paid"

    val previousPaymentLabelBn: String
        get() = if (isPreviousPaid) "Paid (হ্যাঁ)" else "Not Paid (না)"
}

@Entity(tableName = "audit_logs")
data class AuditLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val action: String, // "EDIT" or "DELETE"
    val billId: Long,
    val oldCustomerId: String,
    val oldCustomerName: String,
    val oldAddress: String,
    val oldBillAmount: Int,
    val oldIsPreviousPaid: Boolean,
    val oldCollectionDate: String,
    val newCustomerId: String? = null,
    val newCustomerName: String? = null,
    val newAddress: String? = null,
    val newBillAmount: Int? = null,
    val newIsPreviousPaid: Boolean? = null,
    val newCollectionDate: String? = null,
    val changedAt: Long = System.currentTimeMillis()
)
