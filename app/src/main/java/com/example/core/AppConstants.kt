package com.example.core

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object AppConstants {
    const val CUSTOMER_ID_PREFIX = "DI-"

    val ADDRESSES = listOf(
        "চিন্নি পুকুর",
        "মিয়ার বাজার",
        "পাইরাং",
        "বণিক পাড়া / লস্কর পাড়া",
        "নেয়াজর পাড়া",
        "চুম্মা পাড়া",
        "নোয়া পাড়া",
        "ফকিরা মুড়া / বালুর চর",
        "বাহার উল্লাহ"
    )

    val PRESET_AMOUNTS = listOf(
        500, 600, 700, 800, 900, 1000, 1100, 1200, 1300, 1400, 1500
    )

    val AUTO_LOCK_OPTIONS = listOf(10, 15, 30, 60)

    const val DEVELOPER_BY = "Developer By"
    const val DEVELOPER_NAME = "Shifat Mahmud"
    const val DEVELOPER_CONTACT = "Contact: 01859214857"
    const val DEVELOPER_LOCATION = "Banskhali, Chittagong, Bangladesh"

    const val DUPLICATE_ALERT_MESSAGE =
        "এই গ্রাহকের এই মাসের বিল ইতিমধ্যে জমা হয়েছে। আপনি কি দ্বিতীয়বার বিল এন্ট্রি করতে চান?"
    const val DELETE_CONFIRM_MESSAGE =
        "আপনি কি নিশ্চিতভাবে এই বিলটি মুছে ফেলতে চান?"

    val BENGALI_MONTHS = listOf(
        "জানুয়ারি", "ফেব্রুয়ারি", "মার্চ", "এপ্রিল", "মে", "জুন",
        "জুলাই", "আগস্ট", "সেপ্টেম্বর", "অক্টোবর", "নভেম্বর", "ডিসেম্বর"
    )

    val ENGLISH_MONTHS = listOf(
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"
    )
}

object FormatUtils {
    private val bnDigits = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')
    private val amountFormat = DecimalFormat("#,##0", DecimalFormatSymbols(Locale.US))

    fun toBengaliDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            if (ch in '0'..'9') sb.append(bnDigits[ch - '0']) else sb.append(ch)
        }
        return sb.toString()
    }

    fun formatTaka(amount: Int, useBengaliDigits: Boolean = false): String {
        val formatted = amountFormat.format(amount)
        return if (useBengaliDigits) "${toBengaliDigits(formatted)} টাকা" else "৳ $formatted"
    }

    fun formatTakaBn(amount: Int): String = "${toBengaliDigits(amountFormat.format(amount))} টাকা"

    fun normalizeCustomerDigits(raw: String): String {
        return raw.replace(AppConstants.CUSTOMER_ID_PREFIX, "", ignoreCase = true)
            .filter { it.isDigit() }
            .take(8)
    }

    fun buildCustomerId(digitsOnly: String): String {
        val clean = normalizeCustomerDigits(digitsOnly)
        return if (clean.isEmpty()) AppConstants.CUSTOMER_ID_PREFIX else "${AppConstants.CUSTOMER_ID_PREFIX}$clean"
    }

    fun todayDateKey(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    fun currentMonthKey(): String = SimpleDateFormat("yyyy-MM", Locale.US).format(Date())

    fun currentYear(): Int = Calendar.getInstance().get(Calendar.YEAR)

    fun currentMonth(): Int = Calendar.getInstance().get(Calendar.MONTH) + 1

    fun dateKeyFromMillis(millis: Long): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(millis))

    fun monthKeyFromDateKey(dateKey: String): String =
        if (dateKey.length >= 7) dateKey.substring(0, 7) else currentMonthKey()

    fun yearFromDateKey(dateKey: String): Int =
        dateKey.take(4).toIntOrNull() ?: currentYear()

    fun formatMonthKey(year: Int, month: Int): String =
        String.format(Locale.US, "%04d-%02d", year, month)

    fun formatDateKey(year: Int, month: Int, day: Int): String =
        String.format(Locale.US, "%04d-%02d-%02d", year, month, day)

    fun displayDateBn(dateKey: String): String {
        val parts = dateKey.split("-")
        if (parts.size != 3) return dateKey
        val y = parts[0]
        val m = (parts[1].toIntOrNull() ?: 1).coerceIn(1, 12)
        val d = parts[2]
        return "${toBengaliDigits(d)} ${AppConstants.BENGALI_MONTHS[m - 1]} ${toBengaliDigits(y)}"
    }

    fun displayShortDateBn(dateKey: String): String {
        val parts = dateKey.split("-")
        if (parts.size != 3) return dateKey
        val m = (parts[1].toIntOrNull() ?: 1).coerceIn(1, 12)
        val d = parts[2]
        return "${toBengaliDigits(d)} ${AppConstants.BENGALI_MONTHS[m - 1]}"
    }

    fun displayMonthBn(year: Int, month: Int): String {
        val safeMonth = month.coerceIn(1, 12)
        return "${AppConstants.BENGALI_MONTHS[safeMonth - 1]} ${toBengaliDigits(year.toString())}"
    }

    fun displayMonthEn(monthKey: String): String {
        val parts = monthKey.split("-")
        if (parts.size != 2) return monthKey
        val m = (parts[1].toIntOrNull() ?: 1).coerceIn(1, 12)
        return "${AppConstants.ENGLISH_MONTHS[m - 1]} ${parts[0]}"
    }

    fun displayTimestamp(millis: Long): String {
        return SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US).format(Date(millis))
    }

    fun shiftDateKey(dateKey: String, deltaDays: Int): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val cal = Calendar.getInstance()
        try {
            cal.time = sdf.parse(dateKey) ?: Date()
        } catch (_: Exception) {
            cal.time = Date()
        }
        cal.add(Calendar.DAY_OF_MONTH, deltaDays)
        return sdf.format(cal.time)
    }

    fun daysInMonth(year: Int, month: Int): Int {
        val cal = Calendar.getInstance()
        cal.set(Calendar.YEAR, year)
        cal.set(Calendar.MONTH, (month - 1).coerceIn(0, 11))
        cal.set(Calendar.DAY_OF_MONTH, 1)
        return cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    }

    fun monthNameFromDateKey(dateKey: String): String {
        val parts = dateKey.split("-")
        if (parts.size < 2) return ""
        val y = parts[0].toIntOrNull() ?: currentYear()
        val m = parts[1].toIntOrNull() ?: 1
        return displayMonthBn(y, m)
    }
}
