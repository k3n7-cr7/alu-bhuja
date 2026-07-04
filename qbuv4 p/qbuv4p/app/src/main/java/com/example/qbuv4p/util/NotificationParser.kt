package com.example.qbuv4p.util

import android.util.Log
import java.util.regex.Pattern

object NotificationParser {
    private const val TAG = "NotificationParser"

    // More robust pattern for amounts: Handles ₹, Rs, rs., and space variations
    private val AMOUNT_PATTERN = Pattern.compile("(?i)(?:rs\\.?|₹)\\s*([\\d,]+\\.?\\d*)")
    
    fun parseAmount(text: String): Double? {
        val matcher = AMOUNT_PATTERN.matcher(text)
        if (matcher.find()) {
            return try {
                val amountStr = matcher.group(1)?.replace(",", "")
                val amount = amountStr?.toDouble()
                Log.d(TAG, "Parsed amount: $amount from text: \"$text\"")
                amount
            } catch (e: Exception) {
                Log.e(TAG, "Error parsing amount from text: \"$text\"", e)
                null
            }
        }
        return null
    }

    fun parsePayerName(text: String, packageName: String): String {
        // Refined extraction logic based on common patterns for GPay, PhonePe, and Paytm
        val patterns = listOf(
            // Handles: "Received ₹100 from Rahul", "You received ₹100 from Rahul", "₹100 received from Rahul"
            Pattern.compile("(?i)from\\s+([a-zA-Z\\s]{2,30}?)(?:\\s+via|\\s+on|\\.|!|$)"),
            
            // Handles: "Payment of ₹100 received from Rahul"
            Pattern.compile("(?i)payment\\s+of\\s+.*?from\\s+([a-zA-Z\\s]{2,30}?)(?:\\.|!|$)"),
            
            // Handles PhonePe specific: "₹100 credited to your account from Rahul"
            Pattern.compile("(?i)credited\\s+to\\s+.*?from\\s+([a-zA-Z\\s]{2,30}?)(?:\\.|!|$)"),
            
            // Fallback for simple "to [Name]" or "by [Name]" if "from" is missing (less common in UPI)
            Pattern.compile("(?i)by\\s+([a-zA-Z\\s]{2,30}?)(?:\\.|!|$)")
        )

        for (pattern in patterns) {
            val matcher = pattern.matcher(text)
            if (matcher.find()) {
                val name = matcher.group(1)?.trim()
                if (!name.isNullOrEmpty() && !name.equals("Unknown", ignoreCase = true)) {
                    // Check if name is actually a keyword (common false positive)
                    val keywords = listOf("bank", "account", "wallet", "via", "your")
                    if (keywords.none { name.equals(it, ignoreCase = true) }) {
                        Log.d(TAG, "Extracted name: $name using pattern: ${pattern.pattern()}")
                        return name
                    }
                }
            }
        }
        
        Log.d(TAG, "Could not extract name from: \"$text\". Defaulting to Unknown.")
        return "Unknown"
    }

    fun isUpiNotification(text: String, packageName: String): Boolean {
        val upiApps = listOf(
            "com.google.android.apps.nbu.paisa.user", // GPay
            "com.phonepe.app",                       // PhonePe
            "net.one97.paytm"                        // Paytm
        )
        
        val isUpiApp = packageName in upiApps
        if (!isUpiApp) return false

        val amount = parseAmount(text)
        if (amount == null) return false
        
        val textLower = text.lowercase()

        // 1. Strict Debit/Outgoing Indicators (Ignore these immediately)
        val debitKeywords = listOf(
            "paid", "sent", "debited", "transfer successful", 
            "purchase successful", "bill paid", "upi payment successful", 
            "spent", "withdrawal", "payment to", "merchant payment", "request"
        )
        
        if (debitKeywords.any { textLower.contains(it) }) {
            Log.d(TAG, "isUpiNotification: false (Debit/Ignore keyword found) [Text: \"$text\"]")
            return false
        }

        // 2. Strong Credit/Incoming Indicators (Only process these)
        val creditKeywords = listOf(
            "received", "credited", "deposit received", "payment received", 
            "money received", "inr credited", "upi credit", "account credited", 
            "credit alert", "cash received"
        )
        
        val isCredit = creditKeywords.any { textLower.contains(it) }

        Log.d(TAG, "isUpiNotification: $isCredit [App: $packageName, Text: \"$text\"]")
        return isCredit
    }
}
