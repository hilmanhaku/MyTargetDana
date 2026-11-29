package com.example.mytargetdana.utils

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

object DateUtils {
    private val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale("in", "ID"))
    private val displayDateFormat = SimpleDateFormat("dd MMM yyyy", Locale("in", "ID"))
    private val monthYearFormat = SimpleDateFormat("MMMM yyyy", Locale("in", "ID"))

    fun getCurrentDateFormatted(): String {
        return displayDateFormat.format(Date())
    }

    fun formatDateForDisplay(dateString: String): String {
        return try {
            val date = dateFormat.parse(dateString) ?: return dateString
            displayDateFormat.format(date)
        } catch (e: Exception) {
            dateString
        }
    }

    fun getDaysRemaining(deadlineString: String): Long {
        return try {
            val date = dateFormat.parse(deadlineString) ?: return 0
            val today = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.time
            val diffInMillis = date.time - today.time
            TimeUnit.DAYS.convert(diffInMillis, TimeUnit.MILLISECONDS)
        } catch (e: Exception) {
            0
        }
    }

    fun predictCompletionDate(remainingAmount: Double, planAmount: Double, frequency: String = "Bulanan"): String {
        if (remainingAmount <= 0) return "Tercapai!"
        if (planAmount <= 0) return "Perlu atur rencana nabung"

        val calendar = Calendar.getInstance()
        return when (frequency.lowercase()) {
            "harian" -> {
                val daysNeeded = Math.ceil(remainingAmount / planAmount).toInt()
                calendar.add(Calendar.DAY_OF_YEAR, daysNeeded)
                displayDateFormat.format(calendar.time)
            }
            "mingguan" -> {
                val weeksNeeded = Math.ceil(remainingAmount / planAmount).toInt()
                calendar.add(Calendar.DAY_OF_YEAR, weeksNeeded * 7)
                displayDateFormat.format(calendar.time)
            }
            else -> {
                val monthsNeeded = Math.ceil(remainingAmount / planAmount).toInt()
                calendar.add(Calendar.MONTH, monthsNeeded)
                monthYearFormat.format(calendar.time)
            }
        }
    }
}
