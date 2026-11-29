package com.nusapersonal.finance.domain

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast

data class PaymentAppInfo(
    val id: String,
    val name: String,
    val packageName: String,
    val category: String, // E-Wallet, Bank
    val emoji: String
)

object PaymentIntegrationManager {

    val supportedApps = listOf(
        PaymentAppInfo("GOPAY", "GoPay / Gojek", "com.gojek.app", "E-Wallet", "💚"),
        PaymentAppInfo("SHOPEE", "ShopeePay / Shopee", "com.shopee.id", "E-Wallet", "🟠"),
        PaymentAppInfo("DANA", "DANA Indonesia", "id.dana", "E-Wallet", "💙"),
        PaymentAppInfo("OVO", "OVO", "ovo.id", "E-Wallet", "💜"),
        PaymentAppInfo("LINKAJA", "LinkAja", "com.telkom.tokOPPS", "E-Wallet", "🔴"),
        PaymentAppInfo("MANDIRI", "Livin' by Mandiri", "com.bankmandiri.moulpay", "Bank", "🏦"),
        PaymentAppInfo("BCA", "BCA Mobile", "com.bca", "Bank", "🏦"),
        PaymentAppInfo("MYBCA", "myBCA", "com.bca.mybca", "Bank", "🏦"),
        PaymentAppInfo("BRIMO", "BRImo BRI", "id.co.bri.brimo", "Bank", "🏦"),
        PaymentAppInfo("BNI", "BNI Mobile Banking", "src.com.bni", "Bank", "🏦")
    )

    fun isAppInstalled(context: Context, packageName: String): Boolean {
        return try {
            context.packageManager.getLaunchIntentForPackage(packageName) != null
        } catch (e: Exception) {
            false
        }
    }

    fun launchPaymentApp(context: Context, app: PaymentAppInfo) {
        try {
            val launchIntent = context.packageManager.getLaunchIntentForPackage(app.packageName)
            if (launchIntent != null) {
                launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(launchIntent)
                Toast.makeText(context, "Membuka ${app.name}...", Toast.LENGTH_SHORT).show()
            } else {
                // Open Play Store if app is not installed
                val playStoreIntent = Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("market://details?id=${app.packageName}")
                ).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(playStoreIntent)
                Toast.makeText(context, "${app.name} belum terpasang. Membuka Play Store...", Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) {
            // Fallback web play store link
            val webIntent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse("https://play.google.com/store/apps/details?id=${app.packageName}")
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            try {
                context.startActivity(webIntent)
            } catch (ex: Exception) {
                Toast.makeText(context, "Gagal membuka ${app.name}", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
