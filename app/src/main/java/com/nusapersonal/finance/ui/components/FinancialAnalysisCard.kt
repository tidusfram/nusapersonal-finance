package com.nusapersonal.finance.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nusapersonal.finance.ui.theme.*
import com.nusapersonal.finance.viewmodel.FinancialHealthAnalysis

@Composable
fun FinancialAnalysisCard(analysis: FinancialHealthAnalysis) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
        shape = RoundedCornerShape(20.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderDark)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {

            // Header: Financial Health Score & MoM Comparison
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "ANALISIS KESEHATAN KEUANGAN",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextSecondary,
                        letterSpacing = 1.sp
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            "Status: ${analysis.healthRating}",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Black,
                            color = when (analysis.healthRating) {
                                "Prima" -> EmeraldLight
                                "Baik" -> EmeraldPrimary
                                "Waspada" -> AmberWarning
                                else -> RoseExpense
                            }
                        )
                        if (analysis.momExpenseChangePct != 0.0) {
                            val isHigher = analysis.momExpenseChangePct > 0
                            Surface(
                                color = if (isHigher) RoseExpense.copy(alpha = 0.2f) else EmeraldPrimary.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    (if (isHigher) "▲ +" else "▼ ") + String.format(java.util.Locale.US, "%.1f", analysis.momExpenseChangePct) + "% vs bln lalu",
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isHigher) RoseExpense else EmeraldLight
                                )
                            }
                        }
                    }
                }

                Surface(
                    color = when (analysis.healthRating) {
                        "Prima" -> EmeraldPrimary.copy(alpha = 0.2f)
                        "Baik" -> EmeraldPrimary.copy(alpha = 0.15f)
                        "Waspada" -> AmberWarning.copy(alpha = 0.2f)
                        else -> RoseExpense.copy(alpha = 0.2f)
                    },
                    shape = CircleShape,
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        when (analysis.healthRating) {
                            "Prima", "Baik" -> EmeraldLight
                            "Waspada" -> AmberWarning
                            else -> RoseExpense
                        }
                    )
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .padding(4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("${analysis.healthScore}", fontWeight = FontWeight.Black, fontSize = 16.sp, color = TextPrimary)
                            Text("/100", fontSize = 9.sp, color = TextMuted)
                        }
                    }
                }
            }

            HorizontalDivider(color = BorderDark)

            // 1. End-of-Month Forecast & Top Expenses Card Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Forecast Card
                Surface(
                    modifier = Modifier.weight(1f),
                    color = BackgroundDark,
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, BorderDark)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text("🔮 Prediksi Saldo Akhir", fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = TextSecondary)
                        Text(
                            CurrencyFormatter.formatRupiah(analysis.projectedEomBalance),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (analysis.projectedEomBalance >= 0) EmeraldLight else RoseExpense
                        )
                        Text("Berdasarkan burn-rate harian", fontSize = 9.sp, color = TextMuted)
                    }
                }

                // Emergency Fund Card
                Surface(
                    modifier = Modifier.weight(1f),
                    color = BackgroundDark,
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, BorderDark)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text("🛡️ Dana Darurat", fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = TextSecondary)
                        Text(
                            "${String.format(java.util.Locale.US, "%.1f", analysis.emergencyFundMonths)} Bulan",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = when (analysis.emergencyFundStatus) {
                                "Aman" -> EmeraldLight
                                "Waspada" -> AmberWarning
                                else -> RoseExpense
                            }
                        )
                        Text("Target ideal: 6 bulan", fontSize = 9.sp, color = TextMuted)
                    }
                }
            }

            // 2. Top Expenses List
            if (analysis.topExpenses.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("📊 Pengeluaran Terbesar Periode Ini:", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = TextPrimary)
                    analysis.topExpenses.forEach { (cat, amt) ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("• $cat", fontSize = 11.sp, color = TextSecondary)
                            Text(CurrencyFormatter.formatRupiah(amt), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = RoseExpense)
                        }
                    }
                }

                HorizontalDivider(color = BorderDark)
            }

            // 3. Budget Rule 50/30/20 Breakdown
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Alokasi Anggaran (Aturan 50 / 30 / 20)", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = TextPrimary)

                // Progress Bar Stack
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .background(BackgroundDark, shape = RoundedCornerShape(5.dp))
                ) {
                    val nWeight = (analysis.needsPct / 100.0).toFloat().coerceIn(0f, 1f)
                    val wWeight = (analysis.wantsPct / 100.0).toFloat().coerceIn(0f, 1f)
                    val sWeight = (analysis.savingsPct / 100.0).toFloat().coerceIn(0f, 1f)

                    if (nWeight > 0) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .weight(nWeight.coerceAtLeast(0.01f))
                                .background(IndigoAccent, shape = RoundedCornerShape(topStart = 5.dp, bottomStart = 5.dp))
                        )
                    }
                    if (wWeight > 0) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .weight(wWeight.coerceAtLeast(0.01f))
                                .background(AmberWarning)
                        )
                    }
                    if (sWeight > 0) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .weight(sWeight.coerceAtLeast(0.01f))
                                .background(EmeraldLight, shape = RoundedCornerShape(topEnd = 5.dp, bottomEnd = 5.dp))
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    RuleIndicator("Kebutuhan (50%)", "${analysis.needsPct.toInt()}%", IndigoAccent)
                    RuleIndicator("Keinginan (30%)", "${analysis.wantsPct.toInt()}%", AmberWarning)
                    RuleIndicator("Tabungan/Inv (20%)", "${analysis.savingsPct.toInt()}%", EmeraldLight)
                }
            }

            HorizontalDivider(color = BorderDark)

            // 4. Automated Actionable Recommendations
            if (analysis.recommendations.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("💡 Saran Penghematan & Rekomendasi:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = EmeraldLight)
                    analysis.recommendations.forEach { rec ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Text("•", fontSize = 11.sp, color = EmeraldLight)
                            Text(rec, fontSize = 11.sp, color = TextSecondary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RuleIndicator(label: String, valStr: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .background(color, CircleShape)
        )
        Text(label, fontSize = 10.sp, color = TextMuted)
        Text(valStr, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
    }
}
