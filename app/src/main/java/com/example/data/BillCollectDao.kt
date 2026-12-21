package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface BillCollectDao {
    // --- Customers ---
    @Query("SELECT * FROM customers ORDER BY customerId ASC")
    fun observeAllCustomers(): Flow<List<CustomerEntity>>

    @Query("SELECT * FROM customers WHERE customerId = :customerId LIMIT 1")
    suspend fun getCustomerById(customerId: String): CustomerEntity?

    @Query("SELECT * FROM customers")
    suspend fun getAllCustomersOnce(): List<CustomerEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCustomer(customer: CustomerEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCustomers(customers: List<CustomerEntity>)

    // --- Bills ---
    @Query("SELECT * FROM bills ORDER BY collectionDate DESC, collectedAt DESC, id DESC")
    fun observeAllBills(): Flow<List<BillEntity>>

    @Query("SELECT * FROM bills")
    suspend fun getAllBillsOnce(): List<BillEntity>

    @Query("SELECT * FROM bills WHERE id = :id LIMIT 1")
    suspend fun getBillById(id: Long): BillEntity?

    @Query("SELECT * FROM bills WHERE customerId = :customerId AND billingMonth = :month")
    suspend fun findBillsForCustomerInMonth(customerId: String, month: String): List<BillEntity>

    @Query("SELECT * FROM bills WHERE customerId = :customerId ORDER BY collectionDate DESC, collectedAt DESC")
    suspend fun getBillsForCustomerOnce(customerId: String): List<BillEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBill(bill: BillEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBills(bills: List<BillEntity>)

    @Update
    suspend fun updateBill(bill: BillEntity)

    @Query("UPDATE bills SET isHandedOver = :handedOver, handedOverAt = :handedOverAt WHERE id = :billId")
    suspend fun setBillHandedOver(billId: Long, handedOver: Boolean, handedOverAt: Long?)

    @Query("UPDATE bills SET isHandedOver = :handedOver, handedOverAt = :handedOverAt WHERE collectionDate = :dateKey")
    suspend fun setAllHandedOverForDate(dateKey: String, handedOver: Boolean, handedOverAt: Long?)

    @Query("DELETE FROM bills WHERE id = :billId")
    suspend fun deleteBillById(billId: Long)

    // --- Audit Logs ---
    @Query("SELECT * FROM audit_logs ORDER BY changedAt DESC, id DESC")
    fun observeAuditLogs(): Flow<List<AuditLogEntity>>

    @Query("SELECT * FROM audit_logs")
    suspend fun getAllAuditLogsOnce(): List<AuditLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAuditLog(log: AuditLogEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAuditLogs(logs: List<AuditLogEntity>)

    // --- Clear for Restore ---
    @Query("DELETE FROM bills")
    suspend fun clearBills()

    @Query("DELETE FROM customers")
    suspend fun clearCustomers()

    @Query("DELETE FROM audit_logs")
    suspend fun clearAuditLogs()
}
