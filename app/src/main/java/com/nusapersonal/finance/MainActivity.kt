package com.nusapersonal.finance

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.fragment.app.FragmentActivity
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nusapersonal.finance.ui.components.*
import com.nusapersonal.finance.ui.screens.*
import com.nusapersonal.finance.ui.theme.*
import com.nusapersonal.finance.viewmodel.FinanceViewModel
import com.nusapersonal.finance.viewmodel.FinanceViewModelFactory
import com.nusapersonal.finance.viewmodel.ReportPeriodType

class MainActivity : FragmentActivity() {

    private val viewModel: FinanceViewModel by viewModels {
        FinanceViewModelFactory((application as NusaFinanceApp).repository)
    }

    private fun authenticateUser(onResult: (Boolean) -> Unit) {
        val biometricManager = BiometricManager.from(this)
        when (biometricManager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.DEVICE_CREDENTIAL)) {
            BiometricManager.BIOMETRIC_SUCCESS -> {
                val executor = ContextCompat.getMainExecutor(this)
                val biometricPrompt = BiometricPrompt(this, executor,
                    object : BiometricPrompt.AuthenticationCallback() {
                        override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                            super.onAuthenticationError(errorCode, errString)
                            Toast.makeText(applicationContext, "Autentikasi Error: $errString", Toast.LENGTH_SHORT).show()
                            onResult(false)
                        }

                        override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                            super.onAuthenticationSucceeded(result)
                            onResult(true)
                        }

                        override fun onAuthenticationFailed() {
                            super.onAuthenticationFailed()
                            Toast.makeText(applicationContext, "Autentikasi Gagal", Toast.LENGTH_SHORT).show()
                            onResult(false)
                        }
                    })

                val promptInfo = BiometricPrompt.PromptInfo.Builder()
                    .setTitle("Keamanan Aplikasi")
                    .setSubtitle("Konfirmasi biometrik / PIN untuk membuka aplikasi")
                    .setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.DEVICE_CREDENTIAL)
                    .build()

                biometricPrompt.authenticate(promptInfo)
            }
            else -> {
                // If device does not have biometric or PIN, just let them in
                onResult(true)
            }
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            var isAuthenticated by remember { mutableStateOf(false) }

            // Trigger authentication on app start
            LaunchedEffect(Unit) {
                authenticateUser { success ->
                    isAuthenticated = success
                }
            }

            NusaFinanceTheme {
                if (!isAuthenticated) {
                    // Show a locked screen / loading state
                    Box(modifier = Modifier.fillMaxSize().background(BackgroundDark), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            Text("Aplikasi Terkunci", color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                            Button(
                                onClick = { authenticateUser { isAuthenticated = it } },
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                            ) {
                                Text("Buka Kunci (Biometrik/PIN)")
                            }
                        }
                    }
                } else {
                    val uiState by viewModel.uiState.collectAsState()
                    var currentRoute by remember { mutableStateOf(Screen.Dashboard.route) }

                    var showAddDialog by remember { mutableStateOf(false) }
                    var showScanDialog by remember { mutableStateOf(false) }
                    var showReconcileDialog by remember { mutableStateOf(false) }
                    var showRecurringDialog by remember { mutableStateOf(false) }
                    var showCustomDateDialog by remember { mutableStateOf(false) }
                    var showPaymentAppDialog by remember { mutableStateOf(false) }

                    Scaffold(
                        topBar = {
                            TopAppBar(
                                title = {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(EmeraldPrimary),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text("N", fontWeight = FontWeight.Black, color = Color.White, fontSize = 20.sp)
                                        }
                                        Column {
                                            Text("NusaweSolution", fontWeight = FontWeight.Black, fontSize = 16.sp, color = TextPrimary)
                                            Text("Finance System", fontSize = 10.sp, color = TextMuted)
                                        }
                                    }
                                },
                                actions = {
                                    var expanded by remember { mutableStateOf(false) }

                                    // Period Selector Pill
                                    Surface(
                                        color = SurfaceDark,
                                        shape = RoundedCornerShape(12.dp),
                                        border = androidx.compose.foundation.BorderStroke(1.dp, BorderDark),
                                        modifier = Modifier.padding(end = 12.dp).clickable { expanded = true }
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                uiState.activePeriodLabel,
                                                modifier = Modifier.padding(start = 10.dp, top = 6.dp, bottom = 6.dp),
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = EmeraldLight
                                            )
                                            Text(
                                                " ▼",
                                                modifier = Modifier.padding(end = 10.dp),
                                                fontSize = 10.sp,
                                                color = TextMuted
                                            )
                                        }
                                        DropdownMenu(
                                            expanded = expanded,
                                            onDismissRequest = { expanded = false },
                                            modifier = Modifier.background(SurfaceDark)
                                        ) {
                                            ReportPeriodType.entries.forEach { periodType ->
                                                DropdownMenuItem(
                                                    text = { Text(periodType.label, color = TextPrimary) },
                                                    onClick = {
                                                        expanded = false
                                                        if (periodType == ReportPeriodType.CUSTOM) {
                                                            showCustomDateDialog = true
                                                        } else {
                                                            viewModel.setPeriodType(periodType)
                                                        }
                                                    }
                                                )
                                            }
                                        }
                                    }
                                },
                                colors = TopAppBarDefaults.topAppBarColors(
                                    containerColor = BackgroundDark,
                                    titleContentColor = TextPrimary
                                )
                            )
                        },
                        bottomBar = {
                            BottomNavBar(
                                currentRoute = currentRoute,
                                onNavigate = { currentRoute = it }
                            )
                        },
                        floatingActionButton = {
                            Column(
                                horizontalAlignment = Alignment.End,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                // Quick Scan Floating Button
                                ExtendedFloatingActionButton(
                                    onClick = { showScanDialog = true },
                                    containerColor = SurfaceCard,
                                    contentColor = EmeraldLight,
                                    shape = CircleShape,
                                    elevation = FloatingActionButtonDefaults.elevation(6.dp)
                                ) {
                                    Icon(Icons.Default.CameraAlt, contentDescription = "Scan Nota")
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Scan Nota", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }

                                // Manual Add Floating Button
                                FloatingActionButton(
                                    onClick = { showAddDialog = true },
                                    containerColor = EmeraldPrimary,
                                    contentColor = Color.White,
                                    shape = CircleShape,
                                    elevation = FloatingActionButtonDefaults.elevation(8.dp)
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = "Catat Manual")
                                }
                            }
                        },
                        containerColor = BackgroundDark
                    ) { paddingValues ->
                        Box(modifier = Modifier.padding(paddingValues)) {
                            when (currentRoute) {
                                Screen.Dashboard.route -> DashboardScreen(
                                    state = uiState,
                                    onOpenScan = { showScanDialog = true },
                                    onOpenReconcile = { showReconcileDialog = true },
                                    onOpenRecurring = { showRecurringDialog = true },
                                    onOpenPaymentApps = { showPaymentAppDialog = true },
                                    onShiftPeriod = { amount -> viewModel.shiftPeriod(amount) },
                                    onNavigateTransactions = { currentRoute = Screen.Transactions.route }
                                )
                                Screen.Transactions.route -> TransactionsScreen(
                                    transactions = uiState.transactions,
                                    onDeleteTransaction = { viewModel.deleteTransaction(it) }
                                )
                                Screen.Budget.route -> BudgetScreen(
                                    budgets = uiState.budgets,
                                    goals = uiState.goals,
                                    expenseByCategory = uiState.expenseByCategory,
                                    onAddFundsToGoal = { id, amt -> viewModel.addFundsToGoal(id, amt) }
                                )
                                Screen.AssetsDebts.route -> AssetsDebtsScreen(
                                    debts = uiState.debts,
                                    investments = uiState.investments,
                                    assets = uiState.assets
                                )
                                Screen.Reports.route -> ReportsScreen(
                                    state = uiState,
                                    onResetSimulation = { viewModel.resetToDefaultSimulation() },
                                    onExportBackup = { viewModel.getBackupJsonString() },
                                    onRestoreBackup = { json -> viewModel.restoreFromJson(json) }
                                )
                            }
                        }

                        // Dialogs
                        if (showAddDialog) {
                            AddTransactionDialog(
                                accounts = uiState.accounts,
                                onDismiss = { showAddDialog = false },
                                onSave = { type, cat, accId, date, amt, desc, party, notes, destId ->
                                    viewModel.addTransaction(type, cat, accId, date, amt, desc, party, notes, transferId = destId)
                                }
                            )
                        }

                        if (showScanDialog) {
                            ScanReceiptDialog(
                                accounts = uiState.accounts,
                                onDismiss = { showScanDialog = false },
                                onSaveScanned = { party, amt, date, cat, accId, desc, notes, img ->
                                    viewModel.addTransaction("Expense", cat, accId, date, amt, desc, party, notes, img)
                                }
                            )
                        }

                        if (showReconcileDialog) {
                            ReconcileBalanceDialog(
                                accounts = uiState.accounts,
                                accountBalances = uiState.accountBalances,
                                onDismiss = { showReconcileDialog = false },
                                onReconcile = { accId, actual, notes ->
                                    viewModel.reconcileAccountBalance(accId, actual, notes)
                                }
                            )
                        }

                        if (showRecurringDialog) {
                            RecurringTransactionDialog(
                                recurringList = uiState.recurringTransactions,
                                accounts = uiState.accounts,
                                onDismiss = { showRecurringDialog = false },
                                onAddRecurring = { desc, amt, type, cat, accId, freq, nextDate, party ->
                                    viewModel.addRecurringTransaction(desc, amt, type, cat, accId, freq, nextDate, party)
                                },
                                onDeleteRecurring = { rec ->
                                    viewModel.deleteRecurringTransaction(rec)
                                },
                                onProcessNow = {
                                    viewModel.processDueRecurringTransactions()
                                    Toast.makeText(applicationContext, "Transaksi berulang diproses", Toast.LENGTH_SHORT).show()
                                }
                            )
                        }

                        if (showCustomDateDialog) {
                            DateRangePickerDialog(
                                initialStartDate = uiState.customStartDate,
                                initialEndDate = uiState.customEndDate,
                                onDismiss = { showCustomDateDialog = false },
                                onApply = { start, end ->
                                    viewModel.setCustomPeriod(start, end)
                                }
                            )
                        }

                        if (showPaymentAppDialog) {
                            PaymentAppSelectorDialog(
                                onDismiss = { showPaymentAppDialog = false }
                            )
                        }
                    }
                }
            }
        }
    }
}
