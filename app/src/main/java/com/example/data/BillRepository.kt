package com.example.data

import androidx.room.withTransaction
import com.example.core.FormatUtils
import kotlinx.coroutines.flow.Flow

class BillRepository(
    private val db: AppDatabase,
    private val dao: BillCollectDao = db.dao()
) {
    val allBills: Flow<List<BillEntity>> = dao.observeAllBills()
    val allCustomers: Flow<List<CustomerEntity>> = dao.observeAllCustomers()
    val auditLogs: Flow<List<AuditLogEntity>> = dao.observeAuditLogs()

    suspend fun getCustomer(customerId: String): CustomerEntity? =
        dao.getCustomerById(customerId)

    suspend fun checkDuplicateForMonth(customerId: String, dateKey: String): Boolean {
        val month = FormatUtils.monthKeyFromDateKey(dateKey)
        return dao.findBillsForCustomerInMonth(customerId, month).isNotEmpty()
    }

    suspend fun saveNewBill(
        customerId: String,
        customerName: String,
        address: String,
        amount: Int,
        isPreviousPaid: Boolean,
        collectionDate: String,
        isDuplicate: Boolean,
        notes: String = ""
    ): Long {
        val monthKey = FormatUtils.monthKeyFromDateKey(collectionDate)
        val year = FormatUtils.yearFromDateKey(collectionDate)
        val now = System.currentTimeMillis()
        return db.withTransaction {
            val billId = dao.insertBill(
                BillEntity(
                    customerId = customerId,
                    customerName = customerName.trim(),
                    address = address,
                    billAmount = amount,
                    isPreviousPaid = isPreviousPaid,
                    collectionDate = collectionDate,
                    billingMonth = monthKey,
                    billingYear = year,
                    collectedAt = now,
                    isHandedOver = false,
                    handedOverAt = null,
                    isDuplicate = isDuplicate,
                    notes = notes.trim()
                )
            )
            dao.upsertCustomer(
                CustomerEntity(
                    customerId = customerId,
                    name = customerName.trim(),
                    address = address,
                    previousBillAmount = amount,
                    updatedAt = now
                )
            )
            billId
        }
    }

    suspend fun editBill(
        original: BillEntity,
        newCustomerId: String,
        newCustomerName: String,
        newAddress: String,
        newAmount: Int,
        newIsPreviousPaid: Boolean,
        newCollectionDate: String,
        updateCustomerProfile: Boolean = true
    ) {
        val now = System.currentTimeMillis()
        val monthKey = FormatUtils.monthKeyFromDateKey(newCollectionDate)
        val year = FormatUtils.yearFromDateKey(newCollectionDate)
        db.withTransaction {
            dao.insertAuditLog(
                AuditLogEntity(
                    action = "EDIT",
                    billId = original.id,
                    oldCustomerId = original.customerId,
                    oldCustomerName = original.customerName,
                    oldAddress = original.address,
                    oldBillAmount = original.billAmount,
                    oldIsPreviousPaid = original.isPreviousPaid,
                    oldCollectionDate = original.collectionDate,
                    newCustomerId = newCustomerId,
                    newCustomerName = newCustomerName.trim(),
                    newAddress = newAddress,
                    newBillAmount = newAmount,
                    newIsPreviousPaid = newIsPreviousPaid,
                    newCollectionDate = newCollectionDate,
                    changedAt = now
                )
            )
            dao.updateBill(
                original.copy(
                    customerId = newCustomerId,
                    customerName = newCustomerName.trim(),
                    address = newAddress,
                    billAmount = newAmount,
                    isPreviousPaid = newIsPreviousPaid,
                    collectionDate = newCollectionDate,
                    billingMonth = monthKey,
                    billingYear = year
                )
            )
            if (updateCustomerProfile) {
                dao.upsertCustomer(
                    CustomerEntity(
                        customerId = newCustomerId,
                        name = newCustomerName.trim(),
                        address = newAddress,
                        previousBillAmount = newAmount,
                        updatedAt = now
                    )
                )
            }
        }
    }

    suspend fun deleteBillWithAudit(bill: BillEntity) {
        db.withTransaction {
            dao.insertAuditLog(
                AuditLogEntity(
                    action = "DELETE",
                    billId = bill.id,
                    oldCustomerId = bill.customerId,
                    oldCustomerName = bill.customerName,
                    oldAddress = bill.address,
                    oldBillAmount = bill.billAmount,
                    oldIsPreviousPaid = bill.isPreviousPaid,
                    oldCollectionDate = bill.collectionDate,
                    changedAt = System.currentTimeMillis()
                )
            )
            dao.deleteBillById(bill.id)
        }
    }

    suspend fun toggleHandedOver(billId: Long, handedOver: Boolean) {
        val ts = if (handedOver) System.currentTimeMillis() else null
        dao.setBillHandedOver(billId, handedOver, ts)
    }

    suspend fun markAllForDateHandedOver(dateKey: String, handedOver: Boolean) {
        val ts = if (handedOver) System.currentTimeMillis() else null
        dao.setAllHandedOverForDate(dateKey, handedOver, ts)
    }

    suspend fun getBackupSnapshot(): BackupPayload {
        return BackupPayload(
            customers = dao.getAllCustomersOnce(),
            bills = dao.getAllBillsOnce(),
            auditLogs = dao.getAllAuditLogsOnce()
        )
    }

    suspend fun restoreSnapshot(payload: BackupPayload) {
        db.withTransaction {
            dao.clearBills()
            dao.clearCustomers()
            dao.clearAuditLogs()
            if (payload.customers.isNotEmpty()) dao.upsertCustomers(payload.customers)
            if (payload.bills.isNotEmpty()) dao.insertBills(payload.bills)
            if (payload.auditLogs.isNotEmpty()) dao.insertAuditLogs(payload.auditLogs)
        }
    }

    suspend fun getAllBillsOnce(): List<BillEntity> = dao.getAllBillsOnce()
}

data class BackupPayload(
    val customers: List<CustomerEntity>,
    val bills: List<BillEntity>,
    val auditLogs: List<AuditLogEntity>
)
