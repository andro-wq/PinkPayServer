package com.pinkpay.server

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import com.google.firebase.firestore.FirebaseFirestore
import java.util.regex.Pattern

class SmsReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Telephony.Sms.Intents.SMS_RECEIVED_ACTION) {
            val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent)
            for (sms in messages) {
                val sender = sms.originatingAddress ?: ""
                val body = sms.messageBody ?: ""

                // শুধুমাত্র bKash বা Nagad থেকে আসা টাকা রিসিভের মেসেজ চেক করবে
                if ((sender.contains("bKash", ignoreCase = true) || sender.contains("Nagad", ignoreCase = true)) &&
                    (body.contains("received Tk", ignoreCase = true) || body.contains("Money Received", ignoreCase = true))
                ) {
                    processPaymentSms(body)
                }
            }
        }
    }

    private fun processPaymentSms(message: String) {
        // মেসেজ থেকে টাকার পরিমাণ (50) এবং প্রেরকের ১১ ডিজিটের নম্বর (01XXXXXXXXX) বের করা
        val amountMatcher = Pattern.compile("(?:Tk|Amount:)\\s*([0-9,.]+)", Pattern.CASE_INSENSITIVE).matcher(message)
        val phoneMatcher = Pattern.compile("(01[3-9][0-9]{8})").matcher(message)

        if (amountMatcher.find() && phoneMatcher.find()) {
            val amountStr = amountMatcher.group(1)?.replace(",", "") ?: "0"
            val amount = amountStr.toDoubleOrNull() ?: 0.0
            val senderNumber = phoneMatcher.group(1) ?: ""

            // ৫০ টাকা বা তার বেশি হলে Firebase-এ waiting রিকোয়েস্ট খুঁজে approved করবে
            if (amount >= 50.0 && senderNumber.isNotEmpty()) {
                val db = FirebaseFirestore.getInstance()
                db.collection("payment_requests")
                    .whereEqualTo("senderNumber", senderNumber)
                    .whereEqualTo("status", "waiting")
                    .get()
                    .addOnSuccessListener { documents ->
                        for (doc in documents) {
                            doc.reference.update(
                                mapOf(
                                    "status" to "approved",
                                    "secretKey" to "PINK_PAY_SECRET_2026"
                                )
                            )
                        }
                    }
            }
        }
    }
}
