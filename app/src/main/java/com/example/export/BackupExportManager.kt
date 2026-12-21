package com.example.export

import android.content.Context
import com.example.core.FormatUtils
import com.example.data.AuditLogEntity
import com.example.data.BackupPayload
import com.example.data.BillEntity
import com.example.data.CustomerEntity
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream

object BackupExportManager {
    private const val BACKUP_VERSION = 1

    fun writeJsonBackup(outputStream: OutputStream, payload: BackupPayload) {
        val root = JSONObject().apply {
            put("app", "Bill Collect")
            put("version", BACKUP_VERSION)
            put("exportedAt", System.currentTimeMillis())

            put("customers", JSONArray().apply {
                payload.customers.forEach { c ->
                    put(JSONObject().apply {
                        put("customerId", c.customerId)
                        put("name", c.name)
                        put("address", c.address)
                        put("previousBillAmount", c.previousBillAmount)
                        put("updatedAt", c.updatedAt)
                    })
                }
            })

            put("bills", JSONArray().apply {
                payload.bills.forEach { b ->
                    put(JSONObject().apply {
                        put("id", b.id)
                        put("customerId", b.customerId)
                        put("customerName", b.customerName)
                        put("address", b.address)
                        put("billAmount", b.billAmount)
                        put("isPreviousPaid", b.isPreviousPaid)
                        put("collectionDate", b.collectionDate)
                        put("billingMonth", b.billingMonth)
                        put("billingYear", b.billingYear)
                        put("collectedAt", b.collectedAt)
                        put("isHandedOver", b.isHandedOver)
                        put("handedOverAt", b.handedOverAt ?: JSONObject.NULL)
                        put("isDuplicate", b.isDuplicate)
                        put("notes", b.notes)
                    })
                }
            })

            put("auditLogs", JSONArray().apply {
                payload.auditLogs.forEach { a ->
                    put(JSONObject().apply {
                        put("id", a.id)
                        put("action", a.action)
                        put("billId", a.billId)
                        put("oldCustomerId", a.oldCustomerId)
                        put("oldCustomerName", a.oldCustomerName)
                        put("oldAddress", a.oldAddress)
                        put("oldBillAmount", a.oldBillAmount)
                        put("oldIsPreviousPaid", a.oldIsPreviousPaid)
                        put("oldCollectionDate", a.oldCollectionDate)
                        put("newCustomerId", a.newCustomerId ?: JSONObject.NULL)
                        put("newCustomerName", a.newCustomerName ?: JSONObject.NULL)
                        put("newAddress", a.newAddress ?: JSONObject.NULL)
                        put("newBillAmount", a.newBillAmount ?: JSONObject.NULL)
                        put("newIsPreviousPaid", a.newIsPreviousPaid ?: JSONObject.NULL)
                        put("newCollectionDate", a.newCollectionDate ?: JSONObject.NULL)
                        put("changedAt", a.changedAt)
                    })
                }
            })
        }
        outputStream.write(root.toString(2).toByteArray(Charsets.UTF_8))
    }

    fun parseJsonBackup(jsonText: String): BackupPayload {
        val root = JSONObject(jsonText)
        val customers = mutableListOf<CustomerEntity>()
        val customersArr = root.optJSONArray("customers") ?: JSONArray()
        for (i in 0 until customersArr.length()) {
            val o = customersArr.getJSONObject(i)
            customers.add(
                CustomerEntity(
                    customerId = o.getString("customerId"),
                    name = o.optString("name", ""),
                    address = o.optString("address", ""),
                    previousBillAmount = o.optInt("previousBillAmount", 0),
                    updatedAt = o.optLong("updatedAt", System.currentTimeMillis())
                )
            )
        }

        val bills = mutableListOf<BillEntity>()
        val billsArr = root.optJSONArray("bills") ?: JSONArray()
        for (i in 0 until billsArr.length()) {
            val o = billsArr.getJSONObject(i)
            val dateKey = o.getString("collectionDate")
            bills.add(
                BillEntity(
                    id = o.optLong("id", 0L),
                    customerId = o.getString("customerId"),
                    customerName = o.optString("customerName", ""),
                    address = o.optString("address", ""),
                    billAmount = o.optInt("billAmount", 0),
                    isPreviousPaid = o.optBoolean("isPreviousPaid", false),
                    collectionDate = dateKey,
                    billingMonth = o.optString("billingMonth", FormatUtils.monthKeyFromDateKey(dateKey)),
                    billingYear = o.optInt("billingYear", FormatUtils.yearFromDateKey(dateKey)),
                    collectedAt = o.optLong("collectedAt", System.currentTimeMillis()),
                    isHandedOver = o.optBoolean("isHandedOver", false),
                    handedOverAt = if (o.isNull("handedOverAt")) null else o.optLong("handedOverAt"),
                    isDuplicate = o.optBoolean("isDuplicate", false),
                    notes = o.optString("notes", "")
                )
            )
        }

        val auditLogs = mutableListOf<AuditLogEntity>()
        val auditArr = root.optJSONArray("auditLogs") ?: JSONArray()
        for (i in 0 until auditArr.length()) {
            val o = auditArr.getJSONObject(i)
            auditLogs.add(
                AuditLogEntity(
                    id = o.optLong("id", 0L),
                    action = o.optString("action", "EDIT"),
                    billId = o.optLong("billId", 0L),
                    oldCustomerId = o.optString("oldCustomerId", ""),
                    oldCustomerName = o.optString("oldCustomerName", ""),
                    oldAddress = o.optString("oldAddress", ""),
                    oldBillAmount = o.optInt("oldBillAmount", 0),
                    oldIsPreviousPaid = o.optBoolean("oldIsPreviousPaid", false),
                    oldCollectionDate = o.optString("oldCollectionDate", ""),
                    newCustomerId = o.optStringOrNull("newCustomerId"),
                    newCustomerName = o.optStringOrNull("newCustomerName"),
                    newAddress = o.optStringOrNull("newAddress"),
                    newBillAmount = if (o.isNull("newBillAmount")) null else o.optInt("newBillAmount"),
                    newIsPreviousPaid = if (o.isNull("newIsPreviousPaid")) null else o.optBoolean("newIsPreviousPaid"),
                    newCollectionDate = o.optStringOrNull("newCollectionDate"),
                    changedAt = o.optLong("changedAt", System.currentTimeMillis())
                )
            )
        }

        return BackupPayload(customers = customers, bills = bills, auditLogs = auditLogs)
    }

    fun writeCsvExport(outputStream: OutputStream, bills: List<BillEntity>) {
        // UTF-8 BOM ensures Excel opens Bengali characters cleanly
        outputStream.write(byteArrayOf(0xEF.toByte(), 0xBB.toByte(), 0xBF.toByte()))
        val header = "Customer ID,Customer Name,Address,Bill Amount,Previous Payment Status,Collection Date,Month,Office Handover,Duplicate,Notes\n"
        outputStream.write(header.toByteArray(Charsets.UTF_8))
        bills.forEach { b ->
            val line = listOf(
                csvEscape(b.customerId),
                csvEscape(b.customerName),
                csvEscape(b.address),
                b.billAmount.toString(),
                csvEscape(b.previousPaymentLabel),
                csvEscape(b.collectionDate),
                csvEscape(b.billingMonth),
                csvEscape(if (b.isHandedOver) "Handed Over" else "Pending"),
                csvEscape(if (b.isDuplicate) "Duplicate" else "Regular"),
                csvEscape(b.notes)
            ).joinToString(",") + "\n"
            outputStream.write(line.toByteArray(Charsets.UTF_8))
        }
    }

    fun writeCsvCacheFile(context: Context, bills: List<BillEntity>): File {
        val dir = File(context.cacheDir, "reports").apply { mkdirs() }
        val file = File(dir, "BillCollect_Export_${FormatUtils.todayDateKey()}.csv")
        FileOutputStream(file).use { writeCsvExport(it, bills) }
        return file
    }

    private fun csvEscape(value: String): String {
        val escaped = value.replace("\"", "\"\"")
        return "\"$escaped\""
    }

    private fun JSONObject.optStringOrNull(key: String): String? {
        return if (isNull(key)) null else optString(key)
    }
}
