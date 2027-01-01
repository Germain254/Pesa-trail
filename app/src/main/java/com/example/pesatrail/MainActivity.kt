package com.example.pesatrail

import android.app.DatePickerDialog
import android.app.Activity
import android.app.TimePickerDialog
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings as AndroidSettings
import android.widget.Toast
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowInsetsControllerCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.example.pesatrail.ui.theme.PesaTrailTheme
import android.util.Log
import org.json.JSONException
import org.json.JSONArray
import org.json.JSONObject
import java.math.BigDecimal
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID
import kotlinx.coroutines.delay

private data class AppPalette(
    val ink: Color,
    val panel: Color,
    val panelRaised: Color,
    val accent: Color,
    val muted: Color,
    val text: Color,
    val secondary: Color,
    val tertiary: Color,
    val isDark: Boolean
)

private val LocalAppPalette = staticCompositionLocalOf {
    AppPalette(
        ink = Color(0xFF0C1110),
        panel = Color(0xFF151D1A),
        panelRaised = Color(0xFF1C2722),
        accent = Color(0xFFB7F36B),
        muted = Color(0xFF92A098),
        text = Color(0xFFF4F7F1),
        secondary = Color(0xFF79C6E8),
        tertiary = Color(0xFFFFB45C),
        isDark = true
    )
}

private val Ink: Color @Composable get() = LocalAppPalette.current.ink
private val Panel: Color @Composable get() = LocalAppPalette.current.panel
private val PanelRaised: Color @Composable get() = LocalAppPalette.current.panelRaised
private val Mint: Color @Composable get() = LocalAppPalette.current.accent
private val Muted: Color @Composable get() = LocalAppPalette.current.muted
private val White: Color @Composable get() = LocalAppPalette.current.text
private val Orange = Color(0xFFFFB45C)
private val defaultCategories = listOf("Food", "Transport", "Shopping", "Bills", "Health", "Airtime", "Home", "Other")
private val defaultMethods = listOf("M-Pesa", "Cash", "Bank")
private val themeNames = listOf("Trail Green", "Ocean Blue", "Sunset", "Violet")
private val defaultIncomeCategories = listOf("Salary", "Business", "Freelance", "Investment", "Gift", "Refund", "Other")

private fun themeAccent(name: String, darkMode: Boolean): Color = when (name) {
    "Ocean Blue" -> if (darkMode) Color(0xFF74C5FF) else Color(0xFF156E9C)
    "Sunset" -> if (darkMode) Color(0xFFFFA66E) else Color(0xFFB9531F)
    "Violet" -> if (darkMode) Color(0xFFB9A0FF) else Color(0xFF6840AD)
    else -> if (darkMode) Color(0xFFB7F36B) else Color(0xFF4F7F24)
}

private fun createPalette(darkMode: Boolean, theme: String): AppPalette {
    val accent = themeAccent(theme, darkMode)
    val secondary = when (theme) {
        "Ocean Blue" -> Color(0xFF55C8C4)
        "Sunset" -> Color(0xFFFF8B87)
        "Violet" -> Color(0xFF8DD3C3)
        else -> Color(0xFF79C6E8)
    }
    return if (darkMode) {
        AppPalette(
            ink = Color(0xFF0C1110),
            panel = Color(0xFF151D1A),
            panelRaised = Color(0xFF1C2722),
            accent = accent,
            muted = Color(0xFF92A098),
            text = Color(0xFFF4F7F1),
            secondary = secondary,
            tertiary = Color(0xFFFFB45C),
            isDark = true
        )
    } else {
        AppPalette(
            ink = Color(0xFFF3F5F0),
            panel = Color(0xFFFFFFFF),
            panelRaised = Color(0xFFE7ECE5),
            accent = accent,
            muted = Color(0xFF68756C),
            text = Color(0xFF1B241E),
            secondary = secondary,
            tertiary = Color(0xFFB9531F),
            isDark = false
        )
    }
}

internal data class Expense(
    val id: String,
    val amount: Double,
    val category: String,
    val method: String,
    val date: Long,
    val note: String,
    val recipient: String = "",
    val transactionFee: Double = 0.0
)

private data class AccountTransaction(
    val id: String,
    val type: String,
    val amount: Double,
    val source: String?,
    val destination: String?,
    val date: Long,
    val category: String = "Other",
    val note: String = ""
)

private data class ActivityEntry(
    val id: String,
    val type: String,
    val amount: Double,
    val date: Long,
    val title: String,
    val detail: String,
    val expense: Expense? = null,
    val transaction: AccountTransaction? = null
)

private enum class Page { Dashboard, History, Budgets, Loans, Add, Settings }

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PesaTrailApp(this)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
    }
}

@Composable
private fun PesaTrailApp(context: Context) {
    var expenses by remember { mutableStateOf(loadExpenses(context)) }
    var accountBalances by remember { mutableStateOf(loadAccountBalances(context)) }
    var accountTransactions by remember { mutableStateOf(loadAccountTransactions(context)) }
    var loans by remember { mutableStateOf(loadLoans(context)) }
    var budgets by remember { mutableStateOf(loadBudgets(context)) }
    var categories by remember { mutableStateOf(loadOptions(context, "categories", defaultCategories)) }
    var methods by remember { mutableStateOf(loadOptions(context, "methods", defaultMethods)) }
    var incomeCategories by remember { mutableStateOf(loadOptions(context, "income_categories", defaultIncomeCategories)) }
    val preferences = remember { context.getSharedPreferences("pesa_trail", Context.MODE_PRIVATE) }
    var appLockEnabled by remember { mutableStateOf(preferences.getBoolean("app_lock_enabled", false)) }
    var biometricEnabled by remember { mutableStateOf(preferences.getBoolean("biometric_enabled", false)) }
    var appPinConfigured by remember { mutableStateOf(preferences.getString("app_pin_hash", null) != null) }
    var isAuthenticated by remember { mutableStateOf(!preferences.getBoolean("app_lock_enabled", false)) }
    var biometricError by remember { mutableStateOf<String?>(null) }
    var darkMode by remember { mutableStateOf(preferences.getBoolean("dark_mode", true)) }
    var userName by remember { mutableStateOf(preferences.getString("user_name", "").orEmpty()) }
    var selectedTheme by remember {
        mutableStateOf(preferences.getString("color_theme", themeNames.first())?.takeIf { it in themeNames } ?: themeNames.first())
    }
    var page by remember {
        mutableStateOf(if ((context as? Activity)?.intent?.action == ACTION_REVIEW_BALANCES) Page.Settings else Page.Dashboard)
    }
    var dailyReminderEnabled by remember { mutableStateOf(preferences.getBoolean("daily_reminder_enabled", false)) }
    var reminderHour by remember { mutableIntStateOf(preferences.getInt("daily_reminder_hour", 8)) }
    var reminderMinute by remember { mutableIntStateOf(preferences.getInt("daily_reminder_minute", 0)) }
    var reminderPermissionMessage by remember { mutableStateOf<String?>(null) }
    var backStack by remember { mutableStateOf(emptyList<Page>()) }
    var editing by remember { mutableStateOf<Expense?>(null) }
    var deleting by remember { mutableStateOf<Expense?>(null) }
    var editingIncome by remember { mutableStateOf<AccountTransaction?>(null) }
    var deletingIncome by remember { mutableStateOf<AccountTransaction?>(null) }
    var showingAddMoney by remember { mutableStateOf(false) }
    var showingTransfer by remember { mutableStateOf(false) }
    var budgetDialogOpen by remember { mutableStateOf(false) }
    var editingBudget by remember { mutableStateOf<Budget?>(null) }
    var loanDialogOpen by remember { mutableStateOf(false) }
    var loanToRepay by remember { mutableStateOf<Loan?>(null) }
    var showSplash by remember { mutableStateOf(true) }

    DisposableEffect(context) {
        val activity = context as? ComponentActivity
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP && preferences.getBoolean("app_lock_enabled", false)) {
                isAuthenticated = false
            }
            if (event == Lifecycle.Event.ON_RESUME) {
                if (preferences.getBoolean("daily_reminder_enabled", false)) {
                    val hour = preferences.getInt("daily_reminder_hour", 8)
                    val minute = preferences.getInt("daily_reminder_minute", 0)
                    if (scheduleDailyBalanceReminder(context, hour, minute)) {
                        reminderPermissionMessage = null
                    } else {
                        reminderPermissionMessage = "Allow Alarms & reminders access to receive this at your chosen time."
                    }
                }
            }
        }
        activity?.lifecycle?.addObserver(observer)
        onDispose { activity?.lifecycle?.removeObserver(observer) }
    }

    LaunchedEffect(Unit) {
        delay(1_100)
        showSplash = false
    }

    LaunchedEffect(budgets, expenses) {
        checkBudgetNotifications(context, budgets, expenses, System.currentTimeMillis())
    }

    fun persist(updated: List<Expense>) {
        expenses = updated.sortedByDescending { it.date }
        saveExpenses(context, expenses)
    }

    fun resetAllData() {
        cancelDailyBalanceReminder(context)
        preferences.edit().clear().apply()
        expenses = emptyList()
        accountBalances = emptyMap()
        accountTransactions = emptyList()
        loans = emptyList()
        budgets = emptyList()
        categories = defaultCategories
        methods = defaultMethods
        incomeCategories = defaultIncomeCategories
        appLockEnabled = false
        biometricEnabled = false
        appPinConfigured = false
        isAuthenticated = true
        biometricError = null
        darkMode = true
        userName = ""
        selectedTheme = themeNames.first()
        dailyReminderEnabled = false
        reminderHour = 8
        reminderMinute = 0
        reminderPermissionMessage = null
        editing = null
        deleting = null
        editingIncome = null
        deletingIncome = null
        showingAddMoney = false
        showingTransfer = false
        budgetDialogOpen = false
        editingBudget = null
        loanDialogOpen = false
        loanToRepay = null
        backStack = emptyList()
        page = Page.Dashboard
    }

    fun saveBudget(budget: Budget) {
        budgets = if (budgets.any { it.id == budget.id }) {
            budgets.map { if (it.id == budget.id) budget else it }
        } else {
            listOf(budget) + budgets
        }
        saveBudgets(context, budgets)
    }

    fun deleteBudget(budget: Budget) {
        budgets = budgets.filterNot { it.id == budget.id }
        saveBudgets(context, budgets)
    }

    fun addAccount(name: String, startingBalance: Double): Boolean {
        if ((methods + accountBalances.keys).any { it.equals(name, ignoreCase = true) }) return false
        methods = methods + name
        saveOptions(context, "methods", methods)
        accountBalances = accountBalances + (name to startingBalance)
        saveAccountBalances(context, accountBalances)
        return true
    }

    fun lendMoney(person: String, amount: Double, account: String, dueAt: Long): Boolean {
        val updatedBalances = accountBalancesAfterLending(accountBalances, account, amount) ?: return false
        val now = System.currentTimeMillis()
        val loan = Loan(UUID.randomUUID().toString(), person.trim(), amount, account, now, dueAt)
        accountBalances = updatedBalances
        saveAccountBalances(context, updatedBalances)
        loans = listOf(loan) + loans
        saveLoans(context, loans)
        accountTransactions = listOf(
            AccountTransaction(UUID.randomUUID().toString(), "loan_out", amount, account, person.trim(), now)
        ) + accountTransactions
        saveAccountTransactions(context, accountTransactions)
        return true
    }

    fun recordLoanPayment(loanId: String, amount: Double, account: String): Boolean {
        val existing = loans.firstOrNull { it.id == loanId } ?: return false
        val updatedLoan = loanAfterRepayment(existing, amount, account, System.currentTimeMillis()) ?: return false
        val updatedBalances = accountBalances + (account to ((accountBalances[account] ?: 0.0) + amount))
        accountBalances = updatedBalances
        saveAccountBalances(context, updatedBalances)
        loans = loans.map { if (it.id == loanId) updatedLoan else it }
        saveLoans(context, loans)
        accountTransactions = listOf(
            AccountTransaction(UUID.randomUUID().toString(), "loan_repayment", amount, existing.person, account, updatedLoan.repayments.last().date)
        ) + accountTransactions
        saveAccountTransactions(context, accountTransactions)
        return true
    }

    fun setAppLockEnabled(enabled: Boolean) {
        appLockEnabled = enabled
        preferences.edit().putBoolean("app_lock_enabled", enabled).apply()
        if (!enabled) isAuthenticated = true
    }

    fun saveAppPin(pin: String, enableLock: Boolean) {
        val credential = createPinCredential(pin)
        val editor = preferences.edit()
            .putString("app_pin_salt", credential.salt)
            .putString("app_pin_hash", credential.hash)
            .remove("app_pin_failed_attempts")
            .remove("app_pin_lockout_until")
        if (enableLock) editor.putBoolean("app_lock_enabled", true)
        editor.apply()
        appPinConfigured = true
        if (enableLock) {
            appLockEnabled = true
            isAuthenticated = true
        }
    }

    fun authenticateWithPin(pin: String): String? {
        val now = System.currentTimeMillis()
        val lockoutUntil = preferences.getLong("app_pin_lockout_until", 0L)
        if (now < lockoutUntil) {
            val seconds = ((lockoutUntil - now + 999) / 1000).coerceAtLeast(1)
            return "Too many attempts. Try again in $seconds seconds."
        }
        val salt = preferences.getString("app_pin_salt", null)
            ?: return "PIN data is unavailable. Reset app data to regain access."
        val hash = preferences.getString("app_pin_hash", null)
            ?: return "PIN data is unavailable. Reset app data to regain access."
        if (verifyPin(pin, PinCredential(salt, hash))) {
            preferences.edit()
                .remove("app_pin_failed_attempts")
                .remove("app_pin_lockout_until")
                .apply()
            isAuthenticated = true
            return null
        }
        val failures = preferences.getInt("app_pin_failed_attempts", 0) + 1
        if (failures >= 5) {
            val blockedUntil = now + 30_000L
            preferences.edit()
                .putInt("app_pin_failed_attempts", 0)
                .putLong("app_pin_lockout_until", blockedUntil)
                .apply()
            return "Too many attempts. Try again in 30 seconds."
        }
        preferences.edit().putInt("app_pin_failed_attempts", failures).apply()
        return "Incorrect PIN. ${5 - failures} attempts remaining."
    }

    fun setBiometricEnabled(enabled: Boolean) {
        biometricEnabled = enabled
        preferences.edit().putBoolean("biometric_enabled", enabled).apply()
    }

    val fragmentActivity = context as? FragmentActivity
    val biometricManager = remember(context) { BiometricManager.from(context) }
    val canAuthenticateBiometrically = biometricManager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG) ==
        BiometricManager.BIOMETRIC_SUCCESS
    val promptInfo = remember {
        BiometricPrompt.PromptInfo.Builder()
            .setTitle("Unlock Pesa Trail")
            .setSubtitle("Confirm your identity to continue")
            .setNegativeButtonText("Cancel")
            .build()
    }
    val biometricPrompt = remember(fragmentActivity) {
        fragmentActivity?.let { activity ->
            BiometricPrompt(
                activity,
                ContextCompat.getMainExecutor(context),
                object : BiometricPrompt.AuthenticationCallback() {
                    override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                        preferences.edit()
                            .remove("app_pin_failed_attempts")
                            .remove("app_pin_lockout_until")
                            .apply()
                        isAuthenticated = true
                        biometricError = null
                    }

                    override fun onAuthenticationFailed() {
                        biometricError = "Biometric not recognized. Try again or use your PIN."
                    }

                    override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                        if (
                            errorCode != BiometricPrompt.ERROR_USER_CANCELED &&
                            errorCode != BiometricPrompt.ERROR_NEGATIVE_BUTTON &&
                            errorCode != BiometricPrompt.ERROR_CANCELED
                        ) {
                            biometricError = errString.toString()
                        }
                    }
                }
            )
        }
    }

    fun authenticateBiometrically() {
        biometricError = null
        if (!canAuthenticateBiometrically || biometricPrompt == null) {
            biometricError = "Biometric unlock is unavailable. Use your PIN."
        } else {
            biometricPrompt.authenticate(promptInfo)
        }
    }

    fun setAccountBalance(method: String, balance: Double) {
        accountBalances = accountBalances + (method to balance)
        saveAccountBalances(context, accountBalances)
    }

    fun adjustAccountBalance(method: String, delta: Double) {
        setAccountBalance(method, (accountBalances[method] ?: 0.0) + delta)
    }

    fun addMoney(transaction: AccountTransaction) {
        val method = transaction.destination ?: return
        val amount = transaction.amount
        setAccountBalance(method, (accountBalances[method] ?: 0.0) + amount)
        accountTransactions = listOf(transaction) + accountTransactions
        saveAccountTransactions(context, accountTransactions)
    }

    fun updateIncome(updated: AccountTransaction) {
        val original = accountTransactions.firstOrNull { it.id == updated.id && it.type == "deposit" } ?: return
        val oldAccount = original.destination ?: return
        val newAccount = updated.destination ?: return
        val balances = accountBalances.toMutableMap()
        balances[oldAccount] = (balances[oldAccount] ?: 0.0) - original.amount
        balances[newAccount] = (balances[newAccount] ?: 0.0) + updated.amount
        accountBalances = balances
        saveAccountBalances(context, balances)
        accountTransactions = accountTransactions.map { if (it.id == updated.id) updated else it }.sortedByDescending { it.date }
        saveAccountTransactions(context, accountTransactions)
    }

    fun deleteIncome(transaction: AccountTransaction) {
        val account = transaction.destination ?: return
        adjustAccountBalance(account, -transaction.amount)
        accountTransactions = accountTransactions.filterNot { it.id == transaction.id }
        saveAccountTransactions(context, accountTransactions)
    }

    fun transferMoney(source: String, destination: String, amount: Double): Boolean {
        val updatedBalances = accountBalancesAfterTransfer(accountBalances, source, destination, amount) ?: return false
        accountBalances = updatedBalances
        saveAccountBalances(context, updatedBalances)
        accountTransactions = listOf(
            AccountTransaction(UUID.randomUUID().toString(), "transfer", amount, source, destination, System.currentTimeMillis())
        ) + accountTransactions
        saveAccountTransactions(context, accountTransactions)
        return true
    }

    fun addExpense(expense: Expense, reportedMpesaBalance: Double?) {
        if (expense.method == "M-Pesa" && reportedMpesaBalance != null) {
            val laterExpenses = (expenses + expense)
                .filter { it.method == "M-Pesa" && it.date > expense.date }
                .map { it.amount + it.transactionFee }
            setAccountBalance("M-Pesa", balanceFromMpesaReport(reportedMpesaBalance, laterExpenses))
        } else {
            setAccountBalance(
                expense.method,
                balanceAfterExpense(accountBalances[expense.method], expense.amount, expense.transactionFee)
            )
        }
        persist(listOf(expense) + expenses)
    }

    fun updateExpense(updated: Expense) {
        val original = expenses.firstOrNull { it.id == updated.id } ?: return
        val oldTotal = original.amount + original.transactionFee
        val newTotal = updated.amount + updated.transactionFee
        if (original.method == updated.method) {
            adjustAccountBalance(original.method, oldTotal - newTotal)
        } else {
            adjustAccountBalance(original.method, oldTotal)
            adjustAccountBalance(updated.method, -newTotal)
        }
        persist(expenses.map { if (it.id == updated.id) updated else it })
    }

    fun deleteExpense(expense: Expense) {
        adjustAccountBalance(expense.method, expense.amount + expense.transactionFee)
        persist(expenses.filterNot { it.id == expense.id })
    }

    fun addCategory(name: String) {
        categories = categories + name
        saveOptions(context, "categories", categories)
    }

    fun addIncomeCategory(name: String) {
        if (incomeCategories.any { it.equals(name, ignoreCase = true) }) return
        incomeCategories = incomeCategories + name
        saveOptions(context, "income_categories", incomeCategories)
    }

    fun renameIncomeCategory(oldName: String, newName: String) {
        val cleanedName = newName.trim()
        if (cleanedName.isBlank() || incomeCategories.any { it.equals(cleanedName, ignoreCase = true) && it != oldName }) return
        incomeCategories = incomeCategories.map { if (it == oldName) cleanedName else it }
        saveOptions(context, "income_categories", incomeCategories)
        accountTransactions = accountTransactions.map { transaction ->
            if (transaction.type == "deposit" && transaction.category == oldName) transaction.copy(category = cleanedName) else transaction
        }
        saveAccountTransactions(context, accountTransactions)
    }

    fun removeIncomeCategory(name: String) {
        incomeCategories = incomeCategories.filterNot { it == name }
        saveOptions(context, "income_categories", incomeCategories)
    }

    fun addMethod(name: String) {
        methods = methods + name
        saveOptions(context, "methods", methods)
    }

    fun enableDailyReminder() {
        dailyReminderEnabled = true
        preferences.edit().putBoolean("daily_reminder_enabled", true).apply()
        if (!scheduleDailyBalanceReminder(context, reminderHour, reminderMinute) && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            reminderPermissionMessage = "Allow Alarms & reminders access to receive this at your chosen time."
            val request = Intent(AndroidSettings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
                .setData(Uri.parse("package:${context.packageName}"))
            context.startActivity(request)
        } else {
            reminderPermissionMessage = null
        }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            reminderPermissionMessage = null
            enableDailyReminder()
        } else {
            reminderPermissionMessage = "Allow notifications to receive your daily balance reminder."
            Toast.makeText(context, "Allow notifications to receive your daily balance reminder.", Toast.LENGTH_LONG).show()
        }
    }

    val budgetNotificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            checkBudgetNotifications(context, budgets, expenses, System.currentTimeMillis())
        } else {
            Toast.makeText(context, "Allow notifications to receive budget warnings.", Toast.LENGTH_LONG).show()
        }
    }

    fun setDailyReminderEnabled(enabled: Boolean) {
        if (!enabled) {
            dailyReminderEnabled = false
            reminderPermissionMessage = null
            preferences.edit().putBoolean("daily_reminder_enabled", false).apply()
            cancelDailyBalanceReminder(context)
            return
        }

        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
        } else {
            enableDailyReminder()
        }
    }

    fun setDailyReminderTime(hour: Int, minute: Int) {
        reminderHour = hour
        reminderMinute = minute
        preferences.edit()
            .putInt("daily_reminder_hour", hour)
            .putInt("daily_reminder_minute", minute)
            .apply()
        if (dailyReminderEnabled) enableDailyReminder()
    }

    fun removeCategory(name: String) {
        categories = categories.filterNot { it == name }
        saveOptions(context, "categories", categories)
    }

    fun removeMethod(name: String) {
        methods = methods.filterNot { it == name }
        saveOptions(context, "methods", methods)
    }

    fun navigateTo(destination: Page) {
        if (destination != page) {
            backStack = backStack + page
            page = destination
        }
    }

    fun goBack() {
        if (backStack.isNotEmpty()) {
            page = backStack.last()
            backStack = backStack.dropLast(1)
        } else if (page != Page.Dashboard) {
            page = Page.Dashboard
        }
    }

    BackHandler(enabled = (appLockEnabled && !isAuthenticated) || backStack.isNotEmpty() || page != Page.Dashboard) {
        if (!appLockEnabled || isAuthenticated) goBack()
    }

    val palette = remember(darkMode, selectedTheme) { createPalette(darkMode, selectedTheme) }
    SideEffect {
        val activity = context as Activity
        WindowInsetsControllerCompat(activity.window, activity.window.decorView).apply {
            isAppearanceLightStatusBars = !darkMode
            isAppearanceLightNavigationBars = !darkMode
        }
    }

    PesaTrailTheme(
        darkTheme = darkMode,
        accent = palette.accent,
        secondary = palette.secondary,
        tertiary = palette.tertiary
    ) {
        CompositionLocalProvider(LocalAppPalette provides palette) {
            Crossfade(targetState = showSplash, animationSpec = tween(450), label = "launch transition") { showingSplash ->
                if (showingSplash) {
                    SplashScreen()
                } else if (appLockEnabled && !isAuthenticated) {
                    AppLockScreen(
                        biometricEnabled = biometricEnabled && canAuthenticateBiometrically,
                        biometricError = biometricError,
                        onBiometric = ::authenticateBiometrically,
                        onUnlockWithPin = ::authenticateWithPin
                    )
                } else {
                    Surface(modifier = Modifier.fillMaxSize(), color = Ink) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .statusBarsPadding()
                                .displayCutoutPadding()
                                .navigationBarsPadding()
                                .imePadding()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().height(64.dp).padding(horizontal = 18.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (backStack.isNotEmpty()) {
                                    IconButton(onClick = ::goBack) {
                                        Text("←", color = Mint, fontSize = 24.sp)
                                    }
                                }
                                Text(
                                    when (page) {
                                        Page.Dashboard -> "Home"
                                        Page.History -> "Activity"
                                        Page.Budgets -> "Budgets"
                                        Page.Loans -> "Loans"
                                        Page.Add -> "Add expense"
                                        Page.Settings -> "Settings"
                                    },
                                    color = White,
                                    fontSize = 28.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(onClick = { navigateTo(Page.Settings) }) {
                                    Text("⚙", color = Mint, fontSize = 25.sp)
                                }
                            }
                            Box(modifier = Modifier.weight(1f)) {
                                when (page) {
                                    Page.Dashboard -> DashboardScreen(
                                        expenses = expenses,
                                        accountBalances = accountBalances,
                                        methods = methods,
                                        accountTransactions = accountTransactions,
                                        userName = userName
                                    )
                                    Page.History -> HistoryScreen(
                                        expenses = expenses,
                                        accountTransactions = accountTransactions,
                                        onEdit = { editing = it },
                                        onDelete = { deleting = it },
                                        onEditIncome = { editingIncome = it },
                                        onDeleteIncome = { deletingIncome = it }
                                    )
                                    Page.Budgets -> BudgetsScreen(
                                        budgets = budgets,
                                        expenses = expenses,
                                        onAddBudget = {
                                            editingBudget = null
                                            budgetDialogOpen = true
                                        },
                                        onEditBudget = {
                                            editingBudget = it
                                            budgetDialogOpen = true
                                        },
                                        onDeleteBudget = ::deleteBudget
                                    )
                                    Page.Loans -> LoansScreen(
                                        loans = loans,
                                        onRepay = { loanToRepay = it }
                                    )
                                    Page.Add -> AddExpenseScreen(
                                        categories = categories,
                                        methods = methods,
                                        onAddCategory = ::addCategory,
                                        onAddMethod = ::addMethod,
                                        onSave = { expense, reportedBalance ->
                                            addExpense(expense, reportedBalance)
                                            navigateTo(Page.Dashboard)
                                        }
                                    )
                                    Page.Settings -> SettingsScreen(
                                        darkMode = darkMode,
                                        selectedTheme = selectedTheme,
                                        categories = categories,
                                        incomeCategories = incomeCategories,
                                        methods = methods,
                                        accountBalances = accountBalances,
                                        onAddAccount = ::addAccount,
                                        appLockEnabled = appLockEnabled,
                                        appPinConfigured = appPinConfigured,
                                        biometricEnabled = biometricEnabled,
                                        biometricAvailable = canAuthenticateBiometrically,
                                        onSetAccountBalance = ::setAccountBalance,
                                        onAppLockEnabledChange = ::setAppLockEnabled,
                                        onSavePin = ::saveAppPin,
                                        onBiometricEnabledChange = ::setBiometricEnabled,
                                        reminderEnabled = dailyReminderEnabled,
                                        reminderHour = reminderHour,
                                        reminderMinute = reminderMinute,
                                        reminderPermissionMessage = reminderPermissionMessage,
                                        onResetAllData = ::resetAllData,
                                        onReminderEnabledChange = ::setDailyReminderEnabled,
                                        onReminderTimeChange = ::setDailyReminderTime,
                                        onDarkModeChange = { enabled ->
                                            darkMode = enabled
                                            preferences.edit().putBoolean("dark_mode", enabled).apply()
                                        },
                                        onThemeChange = { theme ->
                                            selectedTheme = theme
                                            preferences.edit().putString("color_theme", theme).apply()
                                        },
                                        userName = userName,
                                        onSaveUserName = { name ->
                                            userName = name.trim()
                                            preferences.edit().putString("user_name", userName).apply()
                                        },
                                        onAddCategory = ::addCategory,
                                        onAddIncomeCategory = ::addIncomeCategory,
                                        onRenameIncomeCategory = ::renameIncomeCategory,
                                        onRemoveIncomeCategory = ::removeIncomeCategory,
                                        onAddMethod = ::addMethod,
                                        onRemoveCategory = ::removeCategory,
                                        onRemoveMethod = ::removeMethod
                                    )
                                }
                            }
                            BottomAppShell(
                                page = page,
                                onNavigate = ::navigateTo,
                                onAdd = { navigateTo(Page.Add) },
                                onAddMoney = { showingAddMoney = true },
                                onTransfer = { showingTransfer = true },
                                onNewBudget = {
                                    editingBudget = null
                                    budgetDialogOpen = true
                                },
                                onNewLoan = { loanDialogOpen = true }
                            )
                        }
                    }
                }
            }

            if (!appLockEnabled || isAuthenticated) {
            editing?.let { expense ->
                ExpenseEditDialog(
                    expense = expense,
                    categories = categories,
                    methods = methods,
                    onAddCategory = ::addCategory,
                    onAddMethod = ::addMethod,
                    onDismiss = { editing = null },
                    onSave = { updated ->
                        updateExpense(updated)
                        editing = null
                    }
                )
            }
            deleting?.let { expense ->
                AlertDialog(
                    onDismissRequest = { deleting = null },
                    containerColor = PanelRaised,
                    title = { Text("Delete this expense?", color = White, fontWeight = FontWeight.Bold) },
                    text = { Text("KSh ${money(expense.amount)} · ${expense.category}", color = Muted) },
                    confirmButton = {
                        TextButton(onClick = {
                            deleteExpense(expense)
                            deleting = null
                        }) { Text("Delete", color = Color(0xFFFF7777)) }
                    },
                    dismissButton = { TextButton(onClick = { deleting = null }) { Text("Keep", color = White) }
                    }
                )
            }
            editingIncome?.let { transaction ->
                IncomeDialog(
                    accounts = (methods + accountBalances.keys).distinct(),
                    categories = incomeCategories,
                    transaction = transaction,
                    onAddCategory = ::addIncomeCategory,
                    onDismiss = { editingIncome = null },
                    onSave = { updated ->
                        updateIncome(updated)
                        editingIncome = null
                    }
                )
            }
            deletingIncome?.let { transaction ->
                AlertDialog(
                    onDismissRequest = { deletingIncome = null },
                    containerColor = PanelRaised,
                    title = { Text("Delete this income?", color = White, fontWeight = FontWeight.Bold) },
                    text = { Text("KSh ${money(transaction.amount)} · ${transaction.category}", color = Muted) },
                    confirmButton = {
                        TextButton(onClick = {
                            deleteIncome(transaction)
                            deletingIncome = null
                        }) { Text("Delete", color = Color(0xFFFF7777)) }
                    },
                    dismissButton = { TextButton(onClick = { deletingIncome = null }) { Text("Keep", color = Muted) } }
                )
            }
            if (showingAddMoney) {
                IncomeDialog(
                    accounts = (methods + accountBalances.keys).distinct(),
                    categories = incomeCategories,
                    transaction = null,
                    onAddCategory = ::addIncomeCategory,
                    onDismiss = { showingAddMoney = false },
                    onSave = { transaction ->
                        addMoney(transaction)
                        showingAddMoney = false
                    }
                )
            }
            if (showingTransfer) {
                TransferMoneyDialog(
                    accounts = (methods + accountBalances.keys).distinct(),
                    accountBalances = accountBalances,
                    onDismiss = { showingTransfer = false },
                    onSave = { source, destination, amount ->
                        if (transferMoney(source, destination, amount)) {
                            showingTransfer = false
                        } else {
                            Toast.makeText(context, "Transfer could not be completed. Check the source balance.", Toast.LENGTH_LONG).show()
                        }
                    }
                )
            }
            if (budgetDialogOpen) {
                BudgetEditDialog(
                    categories = categories,
                    budget = editingBudget,
                    existingBudgets = budgets,
                    onDismiss = { budgetDialogOpen = false },
                    onSave = { updated ->
                        saveBudget(updated)
                        budgetDialogOpen = false
                        if (
                            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                            context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                        ) {
                            budgetNotificationPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                        }
                    }
                )
            }
            if (loanDialogOpen) {
                LendMoneyDialog(
                    accounts = (methods + accountBalances.keys).distinct(),
                    accountBalances = accountBalances,
                    onDismiss = { loanDialogOpen = false },
                    onSave = { person, amount, account, dueAt ->
                        val saved = lendMoney(person, amount, account, dueAt)
                        if (saved) loanDialogOpen = false
                        saved
                    }
                )
            }
            loanToRepay?.let { loan ->
                LoanRepaymentDialog(
                    loan = loan,
                    accounts = (methods + accountBalances.keys).distinct(),
                    onDismiss = { loanToRepay = null },
                    onSave = { account, amount ->
                        val saved = recordLoanPayment(loan.id, amount, account)
                        if (saved) loanToRepay = null
                        saved
                    }
                )
            }
            }
        }
    }
}

@Composable
private fun AppLockScreen(
    biometricEnabled: Boolean,
    biometricError: String?,
    onBiometric: () -> Unit,
    onUnlockWithPin: (String) -> String?
) {
    var pin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(biometricEnabled) {
        if (biometricEnabled) onBiometric()
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Ink
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("Pesa Trail", color = White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text("Unlock to continue", color = Muted, fontSize = 14.sp)
            Spacer(Modifier.height(28.dp))
            OutlinedTextField(
                value = pin,
                onValueChange = {
                    if (it.matches(Regex("^\\d{0,8}$"))) {
                        pin = it
                        error = null
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("App PIN") },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                singleLine = true,
                colors = fieldColors()
            )
            error?.let {
                Spacer(Modifier.height(8.dp))
                Text(it, color = Color(0xFFFF7777), fontSize = 12.sp)
            }
            biometricError?.let {
                Spacer(Modifier.height(8.dp))
                Text(it, color = Color(0xFFFFB45C), fontSize = 12.sp)
            }
            Spacer(Modifier.height(14.dp))
            Button(
                onClick = {
                    error = onUnlockWithPin(pin)
                    if (error == null) pin = ""
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Mint, contentColor = Ink),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("Unlock with PIN", fontWeight = FontWeight.Bold)
            }
            if (biometricEnabled) {
                Spacer(Modifier.height(8.dp))
                TextButton(onClick = onBiometric) {
                    Text("Try biometric again", color = Mint)
                }
            }
        }
    }
}

@Composable
private fun PinSetupDialog(
    title: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var pin by remember { mutableStateOf("") }
    var confirmation by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PanelRaised,
        title = { Text(title, color = White, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Choose a 4–8 digit PIN. You can use it whenever biometric unlock is unavailable.", color = Muted, fontSize = 12.sp)
                OutlinedTextField(
                    value = pin,
                    onValueChange = {
                        if (it.matches(Regex("^\\d{0,8}$"))) {
                            pin = it
                            error = null
                        }
                    },
                    label = { Text("New PIN") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                    colors = fieldColors()
                )
                OutlinedTextField(
                    value = confirmation,
                    onValueChange = {
                        if (it.matches(Regex("^\\d{0,8}$"))) {
                            confirmation = it
                            error = null
                        }
                    },
                    label = { Text("Confirm PIN") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                    colors = fieldColors()
                )
                error?.let { Text(it, color = Color(0xFFFF7777), fontSize = 12.sp) }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                when {
                    !pin.matches(Regex("^\\d{4,8}$")) -> error = "PIN must contain 4 to 8 digits."
                    pin != confirmation -> error = "PINs do not match."
                    else -> onSave(pin)
                }
            }) { Text("Save PIN", color = Mint, fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = Muted) } }
    )
}

@Composable
private fun SplashScreen() {
    var entered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { entered = true }
    val catScale by animateFloatAsState(
        targetValue = if (entered) 1f else 0.72f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 320f),
        label = "cat entrance"
    )
    Box(
        modifier = Modifier.fillMaxSize().background(Ink),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Image(
                painter = painterResource(R.drawable.pesa_trail_logo),
                contentDescription = "Pesa Trail logo",
                modifier = Modifier.size(190.dp).graphicsLayer { scaleX = catScale; scaleY = catScale }
            )
            Spacer(Modifier.height(22.dp))
            Text("PESA TRAIL", color = White, fontSize = 25.sp, fontWeight = FontWeight.Black, letterSpacing = 3.sp)
            Spacer(Modifier.height(7.dp))
            Text("Your money, your trail.", color = Muted, fontSize = 14.sp)
        }
    }
}

@Composable
private fun SettingsScreen(
    darkMode: Boolean,
    selectedTheme: String,
    categories: List<String>,
    incomeCategories: List<String>,
    methods: List<String>,
    accountBalances: Map<String, Double>,
    onAddAccount: (String, Double) -> Boolean,
    appLockEnabled: Boolean,
    appPinConfigured: Boolean,
    biometricEnabled: Boolean,
    biometricAvailable: Boolean,
    reminderEnabled: Boolean,
    reminderHour: Int,
    reminderMinute: Int,
    reminderPermissionMessage: String?,
    onDarkModeChange: (Boolean) -> Unit,
    onThemeChange: (String) -> Unit,
    userName: String,
    onSaveUserName: (String) -> Unit,
    onSetAccountBalance: (String, Double) -> Unit,
    onAppLockEnabledChange: (Boolean) -> Unit,
    onSavePin: (String, Boolean) -> Unit,
    onBiometricEnabledChange: (Boolean) -> Unit,
    onReminderEnabledChange: (Boolean) -> Unit,
    onReminderTimeChange: (Int, Int) -> Unit,
    onResetAllData: () -> Unit,
    onAddCategory: (String) -> Unit,
    onAddIncomeCategory: (String) -> Unit,
    onRenameIncomeCategory: (String, String) -> Unit,
    onRemoveIncomeCategory: (String) -> Unit,
    onAddMethod: (String) -> Unit,
    onRemoveCategory: (String) -> Unit,
    onRemoveMethod: (String) -> Unit
) {
    var pendingRemoval by remember { mutableStateOf<Pair<String, String>?>(null) }
    var addingOption by remember { mutableStateOf<String?>(null) }
    var editingIncomeCategory by remember { mutableStateOf<String?>(null) }
    var userNameText by remember(userName) { mutableStateOf(userName) }
    var editingAccount by remember { mutableStateOf<String?>(null) }
    var addingAccount by remember { mutableStateOf(false) }
    var showPinDialog by remember { mutableStateOf(false) }
    var showResetConfirmation by remember { mutableStateOf(false) }
    var enableLockAfterPin by remember { mutableStateOf(false) }
    val context = androidx.compose.ui.platform.LocalContext.current
    val accountMethods = (methods + accountBalances.keys).distinct()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 78.dp)
    ) {
        Text("MAKE IT YOURS", color = Mint, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.8.sp)
        Text("Appearance", color = White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(18.dp))
        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(20.dp)) {
            Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Your profile", color = White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text("Your name appears in the Home greeting.", color = Muted, fontSize = 12.sp)
                OutlinedTextField(
                    value = userNameText,
                    onValueChange = { if (it.length <= 40) userNameText = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Your name") },
                    singleLine = true,
                    colors = fieldColors()
                )
                Button(
                    onClick = { onSaveUserName(userNameText) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Mint, contentColor = Ink)
                ) { Text("Save name", fontWeight = FontWeight.Bold) }
            }
        }
        Spacer(Modifier.height(14.dp))
        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(20.dp)) {
            Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                Text("Display mode", color = White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(Modifier.height(5.dp))
                Text("Choose the look that feels right.", color = Muted, fontSize = 12.sp)
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    SelectChip("Dark", selected = darkMode, modifier = Modifier.weight(1f)) { onDarkModeChange(true) }
                    SelectChip("Light", selected = !darkMode, modifier = Modifier.weight(1f)) { onDarkModeChange(false) }
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(20.dp)) {
            Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                Text("App lock", color = White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(Modifier.height(5.dp))
                Text("Protect Pesa Trail with a PIN and optional biometric unlock.", color = Muted, fontSize = 12.sp)
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Require authentication", color = White, fontSize = 13.sp, modifier = Modifier.weight(1f))
                    Switch(
                        checked = appLockEnabled,
                        onCheckedChange = { enabled ->
                            if (!enabled) {
                                onAppLockEnabledChange(false)
                            } else if (appPinConfigured) {
                                onAppLockEnabledChange(true)
                            } else {
                                enableLockAfterPin = true
                                showPinDialog = true
                            }
                        }
                    )
                }
                if (appLockEnabled) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Use biometric unlock", color = White, fontSize = 13.sp, modifier = Modifier.weight(1f))
                        Switch(
                            checked = biometricEnabled,
                            enabled = biometricAvailable || biometricEnabled,
                            onCheckedChange = onBiometricEnabledChange
                        )
                    }
                    if (!biometricAvailable) {
                        Text("Enroll a strong biometric on this device to enable it.", color = Muted, fontSize = 11.sp)
                    }
                    TextButton(onClick = {
                        enableLockAfterPin = false
                        showPinDialog = true
                    }) { Text("Change app PIN", color = Mint) }
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(20.dp)) {
            Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Accounts", color = White, fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.weight(1f))
                    TextButton(onClick = { addingAccount = true }) { Text("+ Add account", color = Mint) }
                }
                Spacer(Modifier.height(5.dp))
                Text("Set a starting balance; expenses and fees update it automatically.", color = Muted, fontSize = 12.sp)
                Spacer(Modifier.height(10.dp))
                if (accountMethods.isEmpty()) {
                    Text("Add a payment method to create an account.", color = Muted, fontSize = 12.sp)
                } else {
                    accountMethods.forEach { method ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(method, color = White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                Text(
                                    accountBalances[method]?.let { "KSh ${money(it)}" } ?: "Starting balance not set",
                                    color = Muted,
                                    fontSize = 11.sp
                                )
                            }
                            TextButton(onClick = { editingAccount = method }) {
                                Text(if (accountBalances.containsKey(method)) "Edit" else "Set balance", color = Mint)
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(20.dp)) {
            Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                Text("Daily balance reminder", color = White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(Modifier.height(5.dp))
                Text("Get a morning reminder to check and correct your balances.", color = Muted, fontSize = 12.sp)
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Switch(checked = reminderEnabled, onCheckedChange = onReminderEnabledChange)
                    Spacer(Modifier.width(10.dp))
                    Text(if (reminderEnabled) "On" else "Off", color = White, fontSize = 13.sp)
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = {
                        TimePickerDialog(
                            context,
                            { _, hour, minute -> onReminderTimeChange(hour, minute) },
                            reminderHour,
                            reminderMinute,
                            android.text.format.DateFormat.is24HourFormat(context)
                        ).show()
                    }) {
                        Text(
                            String.format(Locale.getDefault(), "%02d:%02d", reminderHour, reminderMinute),
                            color = Mint,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Text("Tap the notification to review or edit any account balance.", color = Muted, fontSize = 11.sp)
                reminderPermissionMessage?.let {
                    Spacer(Modifier.height(6.dp))
                    Text(it, color = Orange, fontSize = 11.sp)
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        ManageOptionsCard(
            title = "Expense categories",
            options = categories,
            onAdd = { addingOption = "category" },
            onRemove = { pendingRemoval = "category" to it }
        )
        Spacer(Modifier.height(14.dp))
        ManageOptionsCard(
            title = "Income categories",
            options = incomeCategories,
            onAdd = { addingOption = "income_category" },
            onEdit = { editingIncomeCategory = it },
            onRemove = { pendingRemoval = "income_category" to it }
        )
        Spacer(Modifier.height(14.dp))
        ManageOptionsCard(
            title = "Payment methods",
            options = methods,
            onAdd = { addingOption = "method" },
            onRemove = { pendingRemoval = "method" to it }
        )
        Spacer(Modifier.height(14.dp))
        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(20.dp)) {
            Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                Text("Color theme", color = White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(Modifier.height(5.dp))
                Text("Pick an accent for buttons and highlights.", color = Muted, fontSize = 12.sp)
                Spacer(Modifier.height(14.dp))
                themeNames.chunked(2).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(9.dp), modifier = Modifier.padding(bottom = 9.dp)) {
                        row.forEach { name ->
                            ThemeOption(
                                name = name,
                                accent = themeAccent(name, darkMode),
                                selected = name == selectedTheme,
                                modifier = Modifier.weight(1f),
                                onClick = { onThemeChange(name) }
                            )
                        }
                        if (row.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PixelCat(Modifier.size(42.dp), dark = !darkMode)
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("Pesa Trail", color = White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text("${if (darkMode) "Dark" else "Light"} · $selectedTheme", color = Muted, fontSize = 12.sp)
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(20.dp)) {
            Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                Text("Reset app data", color = White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(Modifier.height(5.dp))
                Text("Clear all accounts, activity, budgets, loans, and preferences. This cannot be undone.", color = Muted, fontSize = 12.sp)
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = { showResetConfirmation = true },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8F3030), contentColor = Color.White)
                ) {
                    Text("Reset all app data", fontWeight = FontWeight.Bold)
                }
            }
        }
        Spacer(Modifier.height(18.dp))
    }

    pendingRemoval?.let { (type, name) ->
        AlertDialog(
            onDismissRequest = { pendingRemoval = null },
            containerColor = PanelRaised,
            title = { Text("Remove $name?", color = White, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "This removes it from future selections. Existing records keep their saved label.",
                    color = Muted
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    when (type) {
                        "category" -> onRemoveCategory(name)
                        "income_category" -> onRemoveIncomeCategory(name)
                        else -> onRemoveMethod(name)
                    }
                    pendingRemoval = null
                }) { Text("Remove", color = Color(0xFFFF8585)) }
            },
            dismissButton = { TextButton(onClick = { pendingRemoval = null }) { Text("Cancel", color = Muted) } }
        )
    }

    if (showResetConfirmation) {
        AlertDialog(
            onDismissRequest = { showResetConfirmation = false },
            containerColor = PanelRaised,
            title = { Text("Reset all app data?", color = White, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "This permanently deletes every saved expense and income entry, balance, account, budget, loan, and setting. The app will return to its fresh-install state.",
                    color = Muted
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showResetConfirmation = false
                    onResetAllData()
                }) { Text("Reset everything", color = Color(0xFFFF7777), fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirmation = false }) { Text("Cancel", color = White) }
            }
        )
    }

    addingOption?.let { type ->
        AddOptionDialog(
            title = when (type) {
                "category" -> "Add an expense category"
                "income_category" -> "Add an income category"
                else -> "Add a payment method"
            },
            existing = when (type) {
                "category" -> categories
                "income_category" -> incomeCategories
                else -> methods
            },
            onDismiss = { addingOption = null },
            onAdd = { name ->
                when (type) {
                    "category" -> onAddCategory(name)
                    "income_category" -> onAddIncomeCategory(name)
                    else -> onAddMethod(name)
                }
                addingOption = null
            }
        )
    }

    editingIncomeCategory?.let { category ->
        RenameIncomeCategoryDialog(
            category = category,
            existing = incomeCategories,
            onDismiss = { editingIncomeCategory = null },
            onSave = { newName ->
                onRenameIncomeCategory(category, newName)
                editingIncomeCategory = null
            }
        )
    }

    editingAccount?.let { method ->
        AccountBalanceDialog(
            method = method,
            currentBalance = accountBalances[method],
            onDismiss = { editingAccount = null },
            onSave = { balance ->
                onSetAccountBalance(method, balance)
                editingAccount = null
            }
        )
    }

    if (addingAccount) {
        AddAccountDialog(
            existingAccounts = accountMethods,
            onDismiss = { addingAccount = false },
            onSave = { name, startingBalance ->
                val added = onAddAccount(name, startingBalance)
                if (added) {
                    addingAccount = false
                }
                added
            }
        )
    }

    if (showPinDialog) {
        PinSetupDialog(
            title = if (appPinConfigured) "Set a new PIN" else "Create an app PIN",
            onDismiss = { showPinDialog = false },
            onSave = { pin ->
                onSavePin(pin, enableLockAfterPin)
                showPinDialog = false
            }
        )
    }
}

@Composable
private fun AccountBalanceDialog(
    method: String,
    currentBalance: Double?,
    onDismiss: () -> Unit,
    onSave: (Double) -> Unit
) {
    var value by remember(method) { mutableStateOf(currentBalance?.let(::decimalInput).orEmpty()) }
    var error by remember { mutableStateOf<String?>(null) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PanelRaised,
        title = { Text("$method balance", color = White, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.heightIn(max = 280.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Enter the current balance. This replaces the saved amount.", color = Muted, fontSize = 12.sp)
                OutlinedTextField(
                    value = value,
                    onValueChange = { input ->
                        if (input.matches(Regex("^-?\\d{0,10}(\\.\\d{0,2})?$"))) {
                            value = input
                            error = null
                        }
                    },
                    label = { Text("Balance (KSh)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    colors = fieldColors()
                )
                error?.let { Text(it, color = Color(0xFFFF7777), fontSize = 12.sp) }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val balance = value.toDoubleOrNull()
                if (balance == null || !balance.isFinite()) error = "Enter a valid balance."
                else onSave(balance)
            }) { Text("Save balance", color = Mint, fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = Muted) } }
    )
}

@Composable
private fun AddAccountDialog(
    existingAccounts: List<String>,
    onDismiss: () -> Unit,
    onSave: (String, Double) -> Boolean
) {
    var name by remember { mutableStateOf("") }
    var balanceText by remember { mutableStateOf("0") }
    var error by remember { mutableStateOf<String?>(null) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PanelRaised,
        title = { Text("Add account", color = White, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("This account can be used for expenses, transfers, and lending.", color = Muted, fontSize = 12.sp)
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        if (it.length <= 24) {
                            name = it
                            error = null
                        }
                    },
                    label = { Text("Account name") },
                    singleLine = true,
                    colors = fieldColors()
                )
                OutlinedTextField(
                    value = balanceText,
                    onValueChange = {
                        if (it.matches(Regex("^\\d{0,10}(\\.\\d{0,2})?$"))) {
                            balanceText = it
                            error = null
                        }
                    },
                    label = { Text("Starting balance (KES)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    colors = fieldColors()
                )
                error?.let { Text(it, color = Color(0xFFFF7777), fontSize = 12.sp) }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val accountName = name.trim()
                val startingBalance = balanceText.toDoubleOrNull()
                when {
                    accountName.isBlank() -> error = "Enter an account name."
                    existingAccounts.any { it.equals(accountName, ignoreCase = true) } -> error = "An account with that name already exists."
                    startingBalance == null || !startingBalance.isFinite() || startingBalance < 0.0 -> error = "Enter a valid starting balance."
                    !onSave(accountName, startingBalance) -> error = "Couldn't add the account. Check that the name is unique."
                }
            }) { Text("Add account", color = Mint, fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = Muted) } }
    )
}

@Composable
private fun IncomeDialog(
    accounts: List<String>,
    categories: List<String>,
    transaction: AccountTransaction?,
    onAddCategory: (String) -> Unit,
    onDismiss: () -> Unit,
    onSave: (AccountTransaction) -> Unit
) {
    var account by remember(transaction?.id) { mutableStateOf(transaction?.destination ?: accounts.firstOrNull().orEmpty()) }
    var category by remember(transaction?.id) { mutableStateOf(transaction?.category ?: categories.firstOrNull().orEmpty()) }
    var amountText by remember(transaction?.id) { mutableStateOf(transaction?.let { decimalInput(it.amount) }.orEmpty()) }
    var source by remember(transaction?.id) { mutableStateOf(transaction?.source.orEmpty()) }
    var note by remember(transaction?.id) { mutableStateOf(transaction?.note.orEmpty()) }
    var date by remember(transaction?.id) { mutableStateOf(transaction?.date ?: System.currentTimeMillis()) }
    var error by remember { mutableStateOf<String?>(null) }
    var addingCategory by remember { mutableStateOf(false) }
    val context = androidx.compose.ui.platform.LocalContext.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PanelRaised,
        title = { Text(if (transaction == null) "Record income" else "Edit income", color = White, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.heightIn(max = 480.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (accounts.isEmpty()) {
                    Text("Add an account in Settings before recording income.", color = Muted)
                } else {
                    Text("INCOME CATEGORY", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        categories.forEach { item -> SelectChip(item, category == item, modifier = Modifier.width(92.dp)) { category = item } }
                        AddOptionPill("Category") { addingCategory = true }
                    }
                    AccountPicker("Received into account", account, accounts) { account = it }
                    OutlinedTextField(
                        value = amountText,
                        onValueChange = {
                            if (it.matches(Regex("^\\d{0,10}(\\.\\d{0,2})?$"))) {
                                amountText = it
                                error = null
                            }
                        },
                        label = { Text("Amount (KES)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        colors = fieldColors()
                    )
                    TextButton(onClick = {
                        val calendar = Calendar.getInstance().apply { timeInMillis = date }
                        DatePickerDialog(context, { _, year, month, day ->
                            date = Calendar.getInstance().apply {
                                set(year, month, day, 12, 0, 0)
                                set(Calendar.MILLISECOND, 0)
                            }.timeInMillis
                        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show()
                    }) { Text("Date: ${formatDate(date)}  ·  Change", color = Mint) }
                    OutlinedTextField(
                        value = source,
                        onValueChange = { if (it.length <= 100) source = it },
                        label = { Text("Source or received from (optional)") },
                        singleLine = true,
                        colors = fieldColors()
                    )
                    OutlinedTextField(
                        value = note,
                        onValueChange = { if (it.length <= 80) note = it },
                        label = { Text("Transaction details / note (optional)") },
                        singleLine = true,
                        colors = fieldColors()
                    )
                    error?.let { Text(it, color = Color(0xFFFF7777), fontSize = 12.sp) }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = accounts.isNotEmpty() && categories.isNotEmpty(),
                onClick = {
                    val amount = amountText.toDoubleOrNull()
                    if (categories.isEmpty() || category !in categories) error = "Choose or add an income category."
                    else if (account.isBlank()) error = "Choose an account."
                    else if (amount == null || !amount.isFinite() || amount <= 0.0) error = "Enter an amount greater than zero."
                    else onSave(
                        transaction?.copy(
                            amount = amount,
                            source = source.trim().takeIf(String::isNotEmpty),
                            destination = account,
                            date = date,
                            category = category,
                            note = note.trim()
                        ) ?: AccountTransaction(
                            id = UUID.randomUUID().toString(),
                            type = "deposit",
                            amount = amount,
                            source = source.trim().takeIf(String::isNotEmpty),
                            destination = account,
                            date = date,
                            category = category,
                            note = note.trim()
                        )
                    )
                }
            ) { Text(if (transaction == null) "Record income" else "Save changes", color = Mint, fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = Muted) } }
    )

    if (addingCategory) {
        AddOptionDialog(
            title = "Add an income category",
            existing = categories,
            onDismiss = { addingCategory = false },
            onAdd = { name ->
                onAddCategory(name)
                category = name
                addingCategory = false
            }
        )
    }
}

@Composable
private fun TransferMoneyDialog(
    accounts: List<String>,
    accountBalances: Map<String, Double>,
    onDismiss: () -> Unit,
    onSave: (String, String, Double) -> Unit
) {
    var source by remember(accounts) { mutableStateOf(accounts.firstOrNull().orEmpty()) }
    var destination by remember(accounts) { mutableStateOf(accounts.getOrNull(1).orEmpty()) }
    var amountText by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PanelRaised,
        title = { Text("Transfer money", color = White, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (accounts.size < 2) {
                    Text("You need at least two accounts to make a transfer.", color = Muted)
                } else {
                    AccountPicker("From account", source, accounts) { source = it; error = null }
                    Text("Available: KES ${money(accountBalances[source] ?: 0.0)}", color = Muted, fontSize = 12.sp)
                    AccountPicker("To account", destination, accounts.filterNot { it == source }) {
                        destination = it
                        error = null
                    }
                    OutlinedTextField(
                        value = amountText,
                        onValueChange = {
                            if (it.matches(Regex("^\\d{0,10}(\\.\\d{0,2})?$"))) {
                                amountText = it
                                error = null
                            }
                        },
                        label = { Text("Amount (KES)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        colors = fieldColors()
                    )
                    error?.let { Text(it, color = Color(0xFFFF7777), fontSize = 12.sp) }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = accounts.size >= 2,
                onClick = {
                    val amount = amountText.toDoubleOrNull()
                    when {
                        source == destination -> error = "Choose two different accounts."
                        amount == null || !amount.isFinite() || amount <= 0.0 -> error = "Enter an amount greater than zero."
                        amount > (accountBalances[source] ?: 0.0) -> error = "The source account does not have enough money."
                        else -> onSave(source, destination, amount)
                    }
                }
            ) { Text("Transfer", color = Mint, fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = Muted) } }
    )
}

@Composable
private fun AccountPicker(
    label: String,
    selected: String,
    accounts: List<String>,
    onSelect: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, color = Muted, fontSize = 12.sp)
        Box {
            SelectChip(selected.ifBlank { "Choose account" } + "  ▾", selected = false, modifier = Modifier.fillMaxWidth()) {
                expanded = true
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                accounts.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option) },
                        onClick = {
                            onSelect(option)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun ManageOptionsCard(
    title: String,
    options: List<String>,
    onAdd: () -> Unit,
    onRemove: (String) -> Unit,
    onEdit: ((String) -> Unit)? = null
) {
    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(20.dp)) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(title, color = White, fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.weight(1f))
                TextButton(onClick = onAdd) { Text("+ Add", color = Mint) }
            }
            options.forEach { option ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(option, color = White, fontSize = 14.sp, modifier = Modifier.weight(1f))
                    if (onEdit != null) {
                        TextButton(onClick = { onEdit(option) }) {
                            Text("Edit", color = Mint, fontSize = 12.sp)
                        }
                    }
                    TextButton(onClick = { onRemove(option) }) {
                        Text("Remove", color = Color(0xFFFF8585), fontSize = 12.sp)
                    }
                }
            }
            if (options.isEmpty()) {
                Text("No options yet. Add one before logging a new expense.", color = Muted, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun RenameIncomeCategoryDialog(
    category: String,
    existing: List<String>,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var name by remember(category) { mutableStateOf(category) }
    var error by remember { mutableStateOf<String?>(null) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PanelRaised,
        title = { Text("Edit income category", color = White, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { if (it.length <= 24) { name = it; error = null } },
                    label = { Text("Category name") },
                    singleLine = true,
                    colors = fieldColors()
                )
                error?.let { Text(it, color = Color(0xFFFF7777), fontSize = 12.sp) }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val cleanedName = name.trim()
                when {
                    cleanedName.isBlank() -> error = "Enter a category name."
                    existing.any { it.equals(cleanedName, ignoreCase = true) && it != category } -> error = "That category already exists."
                    else -> onSave(cleanedName)
                }
            }) { Text("Save changes", color = Mint, fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = Muted) } }
    )
}

@Composable
private fun ThemeOption(
    name: String,
    accent: Color,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) accent.copy(alpha = 0.15f) else PanelRaised)
            .clickable(onClick = onClick)
            .padding(horizontal = 11.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(Modifier.size(13.dp).clip(CircleShape).background(accent))
        Text(name, color = if (selected) accent else White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun AddExpenseScreen(
    categories: List<String>,
    methods: List<String>,
    onAddCategory: (String) -> Unit,
    onAddMethod: (String) -> Unit,
    onSave: (Expense, Double?) -> Unit
) {
    var amount by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(categories.firstOrNull().orEmpty()) }
    var method by remember { mutableStateOf(methods.firstOrNull().orEmpty()) }
    var recipient by remember { mutableStateOf("") }
    var feeText by remember { mutableStateOf("0") }
    var note by remember { mutableStateOf("") }
    var date by remember { mutableStateOf(System.currentTimeMillis()) }
    var error by remember { mutableStateOf<String?>(null) }
    var mpesaFeedback by remember { mutableStateOf<String?>(null) }
    var showMpesaPaste by remember { mutableStateOf(false) }
    var mpesaMessage by remember { mutableStateOf("") }
    var mpesaError by remember { mutableStateOf<String?>(null) }
    var mpesaAccountBalance by remember { mutableStateOf<Double?>(null) }
    var optionDialog by remember { mutableStateOf<String?>(null) }
    val context = androidx.compose.ui.platform.LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
            .padding(bottom = 78.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text("TRACK YOUR SPENDING", color = Mint, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.8.sp)
        Text("Add an expense", color = White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Text("Enter the amount, category, and account used.", color = Muted, fontSize = 12.sp)
        Spacer(Modifier.height(12.dp))
        Card(colors = CardDefaults.cardColors(containerColor = PanelRaised), shape = RoundedCornerShape(15.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(start = 14.dp, top = 8.dp, bottom = 8.dp, end = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Paid with M-Pesa?", color = White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    Text("Paste a confirmation to fill in the details.", color = Muted, fontSize = 11.sp)
                }
                TextButton(onClick = {
                    mpesaError = null
                    showMpesaPaste = true
                }) { Text("Paste message", color = Mint, fontWeight = FontWeight.Bold) }
            }
        }
        mpesaFeedback?.let { Text(it, color = Mint, fontSize = 11.sp, modifier = Modifier.padding(top = 7.dp)) }
        Spacer(Modifier.height(12.dp))
        Card(
            colors = CardDefaults.cardColors(containerColor = Panel),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text("EXPENSE AMOUNT", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 5.dp, bottom = 13.dp)) {
                    Text("KES", color = Mint, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(10.dp))
                    BasicTextField(
                        value = amount,
                        onValueChange = { input ->
                            if (input.matches(Regex("^\\d{0,9}(\\.\\d{0,2})?$"))) {
                                amount = input
                                error = null
                            }
                        },
                        modifier = Modifier.weight(1f),
                        textStyle = MaterialTheme.typography.headlineLarge.copy(color = White, fontWeight = FontWeight.Bold),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        decorationBox = { inner ->
                            Box {
                                if (amount.isEmpty()) Text("0", color = Muted.copy(alpha = 0.65f), fontSize = 34.sp, fontWeight = FontWeight.Bold)
                                inner()
                            }
                        }
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Text("QUICK AMOUNTS · KES", color = Muted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(100, 200, 500, 1000).forEach { quick ->
                            QuickAmount("+${quick}") {
                                amount = quick.toString()
                                error = null
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(17.dp))
        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
            Column(modifier = Modifier.fillMaxWidth().padding(15.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Expense category", color = White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        Text("Used for reports and budgets", color = Muted, fontSize = 11.sp)
                    }
                    TextButton(onClick = { optionDialog = "category" }) { Text("+ Add", color = Mint) }
                }
                Spacer(Modifier.height(10.dp))
                if (categories.isEmpty()) {
                    Text("Add a category to continue.", color = Muted, fontSize = 12.sp)
                } else {
                    ChipGrid(items = categories, selected = category, onSelect = { category = it })
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
            Column(modifier = Modifier.fillMaxWidth().padding(15.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Paid from account", color = White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        Text("This account balance will be reduced", color = Muted, fontSize = 11.sp)
                    }
                    TextButton(onClick = { optionDialog = "method" }) { Text("+ Add", color = Mint) }
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())
                ) {
                    if (method.isNotBlank() && method !in methods) {
                        SelectChip("$method · pasted", selected = true, modifier = Modifier.width(145.dp)) { }
                    }
                    methods.forEach { item ->
                        SelectChip(item, selected = method == item, modifier = Modifier.width(104.dp)) { method = item }
                    }
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(15.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                Text("Transaction details", color = White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Date", color = White, fontSize = 13.sp)
                        Text("When the expense happened", color = Muted, fontSize = 10.sp)
                    }
                    TextButton(onClick = {
                        val cal = Calendar.getInstance().apply { timeInMillis = date }
                        DatePickerDialog(
                            context,
                            { _, year, month, day ->
                                val chosen = Calendar.getInstance().apply {
                                    set(year, month, day, 12, 0, 0)
                                    set(Calendar.MILLISECOND, 0)
                                }
                                date = chosen.timeInMillis
                            },
                            cal.get(Calendar.YEAR),
                            cal.get(Calendar.MONTH),
                            cal.get(Calendar.DAY_OF_MONTH)
                        ).show()
                    }) {
                        Text("▦  ${formatDate(date)}", color = Mint, fontWeight = FontWeight.SemiBold)
                    }
                }
                OutlinedTextField(
                    value = recipient,
                    onValueChange = { if (it.length <= 100) recipient = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Merchant or recipient (optional)") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors()
                )
                OutlinedTextField(
                    value = feeText,
                    onValueChange = { input ->
                        if (input.matches(Regex("^\\d{0,9}(\\.\\d{0,2})?$"))) feeText = input
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Transaction fee (KES)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors()
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { if (it.length <= 80) note = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Note (optional)") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors()
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        val amountNumber = amount.toDoubleOrNull() ?: 0.0
        val feeNumber = feeText.toDoubleOrNull() ?: 0.0
        Card(colors = CardDefaults.cardColors(containerColor = PanelRaised), shape = RoundedCornerShape(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Total account impact", color = Muted, fontSize = 12.sp, modifier = Modifier.weight(1f))
                Text("KES ${money(amountNumber + feeNumber)}", color = White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(Modifier.height(12.dp))
        error?.let { Text(it, color = Color(0xFFFF7777), fontSize = 12.sp, modifier = Modifier.padding(bottom = 6.dp)) }
        Button(
            onClick = {
                val value = amount.toDoubleOrNull()
                if (value == null || value <= 0.0) {
                    error = "Enter an amount greater than zero."
                } else if (category !in categories) {
                    error = "Choose or add a category before saving."
                } else if (method.isBlank()) {
                    error = "Choose or add a payment method before saving."
                } else {
                    onSave(
                        Expense(
                            id = UUID.randomUUID().toString(),
                            amount = value,
                            category = category,
                            method = method,
                            date = date,
                            note = note.trim(),
                            recipient = recipient.trim(),
                            transactionFee = feeText.toDoubleOrNull() ?: 0.0
                        ),
                        mpesaAccountBalance
                    )
                }
            },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Mint, contentColor = Ink)
        ) {
            Text("Save expense", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.width(8.dp))
            Text("→", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(12.dp))
    }

    optionDialog?.let { type ->
        AddOptionDialog(
            title = if (type == "category") "Add a category" else "Add a payment method",
            existing = if (type == "category") categories else methods,
            onDismiss = { optionDialog = null },
            onAdd = { name ->
                if (type == "category") {
                    onAddCategory(name)
                    category = name
                } else {
                    onAddMethod(name)
                    method = name
                }
                optionDialog = null
            }
        )
    }

    if (showMpesaPaste) {
        AlertDialog(
            onDismissRequest = { showMpesaPaste = false },
            containerColor = PanelRaised,
            title = { Text("Paste M-Pesa message", color = White, fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier.heightIn(max = 300.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Parsed on-device when you tap Fill expense; the message itself isn't saved.", color = Muted, fontSize = 12.sp)
                    OutlinedTextField(
                        value = mpesaMessage,
                        onValueChange = {
                            mpesaMessage = it
                            mpesaError = null
                        },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Paste the full M-Pesa confirmation here", color = Muted) },
                        minLines = 4,
                        maxLines = 7,
                        colors = fieldColors()
                    )
                    TextButton(onClick = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                        mpesaMessage = clipboard?.primaryClip
                            ?.takeIf { it.itemCount > 0 }
                            ?.getItemAt(0)
                            ?.coerceToText(context)
                            ?.toString()
                            .orEmpty()
                        mpesaError = if (mpesaMessage.isBlank()) "The clipboard is empty." else null
                    }) { Text("Paste from clipboard", color = Mint) }
                    mpesaError?.let { Text(it, color = Color(0xFFFF7777), fontSize = 12.sp) }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val parsed = parseMpesaMessage(mpesaMessage)
                    if (parsed == null) {
                        mpesaError = "Couldn't find a transaction amount. Paste a complete M-Pesa confirmation."
                    } else {
                        amount = decimalInput(parsed.amount)
                        recipient = parsed.recipient.orEmpty()
                        date = parsed.date ?: date
                        feeText = decimalInput(parsed.transactionFee ?: 0.0)
                        mpesaAccountBalance = parsed.accountBalance
                        method = "M-Pesa"
                        mpesaFeedback = buildList {
                            add("M-Pesa details filled.")
                            if (parsed.date == null) add("Date not found; current date kept.")
                            if (parsed.recipient.isNullOrBlank()) add("Recipient not found.")
                            if (parsed.transactionFee == null) add("Fee not found; set to KSh 0.")
                            if (parsed.accountBalance != null) add("M-Pesa balance updated.")
                        }.joinToString(" ")
                        error = null
                        showMpesaPaste = false
                    }
                }) { Text("Fill expense", color = Mint, fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { showMpesaPaste = false }) { Text("Cancel", color = Muted) } }
        )
    }
}

@Composable
private fun QuickAmount(label: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(PanelRaised)
            .clickable(onClick = onClick)
            .padding(horizontal = 13.dp, vertical = 9.dp)
    ) {
        Text(label, color = White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun FieldLabel(value: String) {
    Text(value, color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp, modifier = Modifier.padding(bottom = 8.dp))
}

@Composable
private fun AddOptionPill(label: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(11.dp))
            .background(PanelRaised)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Text("+ $label", color = Mint, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun AddOptionDialog(
    title: String,
    existing: List<String>,
    onDismiss: () -> Unit,
    onAdd: (String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PanelRaised,
        title = { Text(title, color = White, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { value ->
                        if (value.length <= 24) {
                            name = value
                            error = null
                        }
                    },
                    placeholder = { Text("Enter a name", color = Muted) },
                    singleLine = true,
                    colors = fieldColors()
                )
                error?.let { Text(it, color = Color(0xFFFF7777), fontSize = 12.sp) }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val value = name.trim()
                when {
                    value.isEmpty() -> error = "Enter a name first."
                    existing.any { it.equals(value, ignoreCase = true) } -> error = "That name already exists."
                    else -> onAdd(value)
                }
            }) { Text("Add", color = Mint, fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = Muted) } }
    )
}

@Composable
private fun ChipGrid(items: List<String>, selected: String, onSelect: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items.chunked(4).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { item ->
                    SelectChip(item, selected == item, modifier = Modifier.weight(1f)) { onSelect(item) }
                }
                repeat(4 - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun SelectChip(label: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(11.dp))
            .background(if (selected) Mint.copy(alpha = 0.16f) else Panel)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 11.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            label,
            color = if (selected) Mint else Muted,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun BottomAppShell(
    page: Page,
    onNavigate: (Page) -> Unit,
    onAdd: () -> Unit,
    onAddMoney: () -> Unit,
    onTransfer: () -> Unit,
    onNewBudget: () -> Unit,
    onNewLoan: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        if (page == Page.Dashboard) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, end = 12.dp, bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                listOf(
                    Triple("Add expense", onAdd, if (LocalAppPalette.current.isDark) Color.White else Mint),
                    Triple("Transfer", onTransfer, Panel),
                    Triple("Add income", onAddMoney, Panel)
                ).forEach { (label, action, color) ->
                    Button(
                        onClick = action,
                        modifier = Modifier.weight(1f).height(54.dp),
                        shape = RoundedCornerShape(28.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = color, contentColor = if (color == Panel) White else Ink),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 4.dp)
                    ) {
                        Text(label, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, maxLines = 1)
                    }
                }
            }
        } else if (page == Page.History) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(start = 18.dp, end = 18.dp, bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onAdd,
                    modifier = Modifier.weight(1f).height(54.dp),
                    shape = RoundedCornerShape(28.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = if (LocalAppPalette.current.isDark) Color.White else Mint, contentColor = Ink)
                ) { Text("Add expense", fontWeight = FontWeight.Bold) }
                Button(
                    onClick = onAddMoney,
                    modifier = Modifier.weight(1f).height(54.dp),
                    shape = RoundedCornerShape(28.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Panel, contentColor = White)
                ) { Text("Add income", fontWeight = FontWeight.Medium) }
            }
        } else if (page == Page.Budgets || page == Page.Loans) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(start = 18.dp, end = 18.dp, bottom = 10.dp),
                horizontalArrangement = Arrangement.End
            ) {
                Button(
                    onClick = if (page == Page.Budgets) onNewBudget else onNewLoan,
                    modifier = Modifier.height(58.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PanelRaised, contentColor = White)
                ) {
                    Text("+", fontSize = 24.sp)
                    Spacer(Modifier.width(10.dp))
                    Text(if (page == Page.Budgets) "New budget" else "Lend money", fontSize = 16.sp)
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(74.dp)
                .background(PanelRaised),
            verticalAlignment = Alignment.CenterVertically
        ) {
            listOf(
                Page.Dashboard to ("▦" to "Home"),
                Page.History to ("↕" to "Activity"),
                Page.Budgets to ("▣" to "Budgets"),
                Page.Loans to ("↗" to "Loans")
            ).forEach { (target, item) ->
                val selected = page == target
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .clickable { onNavigate(target) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(item.first, color = if (selected) Mint else Muted, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(3.dp))
                    Text(item.second, color = if (selected) White else Muted, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
private fun BudgetsScreen(
    budgets: List<Budget>,
    expenses: List<Expense>,
    onAddBudget: () -> Unit,
    onEditBudget: (Budget) -> Unit,
    onDeleteBudget: (Budget) -> Unit
) {
    val today = startOfToday()
    val usageById = remember(budgets, expenses, today) {
        budgets.associate { budget -> budget.id to budgetUsage(budget, expenses, System.currentTimeMillis()) }
    }
    if (budgets.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("▦+", color = Muted, fontSize = 64.sp, lineHeight = 58.sp)
                Spacer(Modifier.height(24.dp))
                Text("No budgets set", color = White, fontSize = 21.sp)
                Spacer(Modifier.height(10.dp))
                Text(
                    "Create daily, weekly, monthly, or yearly limits and track spending by category.",
                    color = Muted,
                    fontSize = 14.sp,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text("Your category limits", color = Muted, fontSize = 13.sp, modifier = Modifier.padding(vertical = 4.dp))
            }
            items(budgets, key = { it.id }) { budget ->
                val used = usageById[budget.id] ?: 0.0
                val progress = (used / budget.limit).toFloat().coerceIn(0f, 1f)
                val warning = used >= budget.limit
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { onEditBudget(budget) },
                    colors = CardDefaults.cardColors(containerColor = Panel),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(budget.category, color = White, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                                Text("${budget.period.label} budget", color = Muted, fontSize = 12.sp)
                            }
                            IconButton(onClick = { onDeleteBudget(budget) }) {
                                Text("×", color = Muted, fontSize = 22.sp)
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("KES ${money(used)} used", color = if (warning) Color(0xFFFF8585) else White, fontSize = 14.sp)
                            Spacer(Modifier.weight(1f))
                            Text("of KES ${money(budget.limit)}", color = Muted, fontSize = 13.sp)
                        }
                        Spacer(Modifier.height(9.dp))
                        Box(
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape).background(PanelRaised)
                        ) {
                            Box(
                                modifier = Modifier.fillMaxWidth(progress).height(8.dp).clip(CircleShape)
                                    .background(if (warning) Color(0xFFFF7777) else Mint)
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            if (warning) "Over budget by KES ${money(used - budget.limit)}"
                            else "KES ${money(budget.limit - used)} remaining · ${(progress * 100).toInt()}%",
                            color = if (warning) Color(0xFFFF8585) else Muted,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BudgetEditDialog(
    categories: List<String>,
    budget: Budget?,
    existingBudgets: List<Budget>,
    onDismiss: () -> Unit,
    onSave: (Budget) -> Unit
) {
    val selectableCategories = (categories + listOfNotNull(budget?.category)).distinct()
    var category by remember(budget?.id) { mutableStateOf(budget?.category ?: categories.firstOrNull().orEmpty()) }
    var period by remember(budget?.id) { mutableStateOf(budget?.period ?: BudgetPeriod.Monthly) }
    var limitText by remember(budget?.id) { mutableStateOf(budget?.limit?.let(::decimalInput).orEmpty()) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PanelRaised,
        title = { Text(if (budget == null) "New budget" else "Edit budget", color = White, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.heightIn(max = 440.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (selectableCategories.isEmpty()) {
                    Text("Add an expense category in Settings before creating a budget.", color = Muted)
                } else {
                    Text("CATEGORY", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        selectableCategories.forEach { option ->
                            SelectChip(option, category == option, modifier = Modifier.widthIn(min = 82.dp)) {
                                category = option
                                error = null
                            }
                        }
                    }
                    Text("PERIOD", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        BudgetPeriod.values().forEach { option ->
                            SelectChip(option.label, period == option, modifier = Modifier.widthIn(min = 76.dp)) {
                                period = option
                                error = null
                            }
                        }
                    }
                    OutlinedTextField(
                        value = limitText,
                        onValueChange = {
                            if (it.matches(Regex("^\\d{0,10}(\\.\\d{0,2})?$"))) {
                                limitText = it
                                error = null
                            }
                        },
                        label = { Text("Limit (KES)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        colors = fieldColors()
                    )
                    error?.let { Text(it, color = Color(0xFFFF7777), fontSize = 12.sp) }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = selectableCategories.isNotEmpty(),
                onClick = {
                    val limit = limitText.toDoubleOrNull()
                    if (category !in selectableCategories) error = "Choose a category."
                    else if (limit == null || !limit.isFinite() || limit <= 0.0) error = "Enter a limit greater than zero."
                    else if (existingBudgets.any { it.id != budget?.id && it.category == category && it.period == period }) {
                        error = "A ${period.label.lowercase()} budget already exists for $category."
                    } else onSave(Budget(budget?.id ?: UUID.randomUUID().toString(), category, period, limit))
                }
            ) { Text("Save budget", color = Mint, fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = Muted) } }
    )
}

@Composable
private fun LoansScreen(
    loans: List<Loan>,
    onRepay: (Loan) -> Unit
) {
    var selectedTab by remember { mutableStateOf("Owed to you") }
    val activeLoans = loans.filter { loanOutstanding(it) > 0.005 }.sortedBy { it.dueAt }
    val paidLoans = loans.filter { loanOutstanding(it) <= 0.005 }
        .sortedByDescending { it.repayments.lastOrNull()?.date ?: it.lentAt }
    val visibleLoans = if (selectedTab == "Paid") paidLoans else activeLoans

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 13.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Total still owed", color = Muted, fontSize = 12.sp)
                    Text("KES ${money(activeLoans.sumOf { loanOutstanding(it) })}", color = White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                }
                Text("${activeLoans.size} active", color = Mint, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(Panel).padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            listOf("Owed to you", "Paid").forEach { tab ->
                Text(
                    tab,
                    color = if (selectedTab == tab) Ink else White,
                    modifier = Modifier.weight(1f)
                        .clip(RoundedCornerShape(20.dp))
                        .background(if (selectedTab == tab) Mint else Color.Transparent)
                        .clickable { selectedTab = tab }
                        .padding(vertical = 11.dp),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        if (visibleLoans.isEmpty()) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                val typeName = selectedTab.lowercase(Locale.getDefault())
                EmptyState(
                    if (typeName == "paid") "No paid loans yet" else "No one owes you yet",
                    if (typeName == "paid") "Loans move here once they're fully repaid." else "Lend money to someone to track the amount and expected payback date."
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 10.dp)
            ) {
                items(visibleLoans, key = { it.id }) { loan ->
                    LoanCard(loan, isPaid = selectedTab == "Paid", onRepay = { onRepay(loan) })
                }
            }
        }
    }
}

@Composable
private fun LoanCard(loan: Loan, isPaid: Boolean, onRepay: () -> Unit) {
    val outstanding = loanOutstanding(loan)
    val paidAmount = loan.amount - outstanding
    val overdue = !isPaid && loan.dueAt < startOfToday()
    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(20.dp)) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(loan.person, color = White, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                    Text("Lent from ${loan.lentFrom}", color = Muted, fontSize = 12.sp)
                }
                Text(
                    if (isPaid) "PAID" else if (overdue) "OVERDUE" else "ACTIVE",
                    color = if (isPaid) Mint else if (overdue) Color(0xFFFF8585) else Muted,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.height(13.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(if (isPaid) "Repaid in full" else "Still owed", color = Muted, fontSize = 11.sp)
                    Text("KES ${money(outstanding)}", color = White, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Original loan", color = Muted, fontSize = 11.sp)
                    Text("KES ${money(loan.amount)}", color = White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                }
            }
            Spacer(Modifier.height(8.dp))
            if (isPaid) {
                Text(
                    "Paid in full on ${formatLongDate(loan.repayments.lastOrNull()?.date ?: loan.dueAt)}",
                    color = Mint,
                    fontSize = 12.sp
                )
            } else {
                Text(
                    "Expected by ${formatLongDate(loan.dueAt)}",
                    color = if (overdue) Color(0xFFFF8585) else Muted,
                    fontSize = 12.sp
                )
            }
            Text(
                "KES ${money(paidAmount)} repaid · ${loan.repayments.size} payment${if (loan.repayments.size == 1) "" else "s"}",
                color = Muted,
                fontSize = 11.sp,
                modifier = Modifier.padding(top = 4.dp)
            )
            loan.repayments.lastOrNull()?.let { repayment ->
                Text(
                    "Latest payment: KES ${money(repayment.amount)} into ${repayment.account}",
                    color = Muted,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(top = 3.dp)
                )
            }
            if (!isPaid) {
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = onRepay,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PanelRaised, contentColor = White)
                ) { Text("Record repayment", fontWeight = FontWeight.SemiBold) }
            }
        }
    }
}

@Composable
private fun LendMoneyDialog(
    accounts: List<String>,
    accountBalances: Map<String, Double>,
    onDismiss: () -> Unit,
    onSave: (String, Double, String, Long) -> Boolean
) {
    var person by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var account by remember(accounts) { mutableStateOf(accounts.firstOrNull().orEmpty()) }
    var dueAt by remember { mutableStateOf(System.currentTimeMillis()) }
    var error by remember { mutableStateOf<String?>(null) }
    val context = androidx.compose.ui.platform.LocalContext.current

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PanelRaised,
        title = { Text("Lend money", color = White, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.heightIn(max = 440.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (accounts.isEmpty()) {
                    Text("Add an account in Settings before lending money.", color = Muted)
                } else {
                    OutlinedTextField(
                        value = person,
                        onValueChange = { if (it.length <= 60) person = it },
                        label = { Text("Who are you lending to?") },
                        singleLine = true,
                        colors = fieldColors()
                    )
                    OutlinedTextField(
                        value = amountText,
                        onValueChange = {
                            if (it.matches(Regex("^\\d{0,10}(\\.\\d{0,2})?$"))) {
                                amountText = it
                                error = null
                            }
                        },
                        label = { Text("Amount (KES)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        colors = fieldColors()
                    )
                    AccountPicker("Lend from", account, accounts) { account = it; error = null }
                    Text("Available: KES ${money(accountBalances[account] ?: 0.0)}", color = Muted, fontSize = 12.sp)
                    TextButton(onClick = {
                        val selected = Calendar.getInstance().apply { timeInMillis = dueAt }
                        DatePickerDialog(
                            context,
                            { _, year, month, day ->
                                dueAt = Calendar.getInstance().apply {
                                    set(year, month, day, 12, 0, 0)
                                    set(Calendar.MILLISECOND, 0)
                                }.timeInMillis
                            },
                            selected.get(Calendar.YEAR),
                            selected.get(Calendar.MONTH),
                            selected.get(Calendar.DAY_OF_MONTH)
                        ).show()
                    }) { Text("Expected repayment: ${formatLongDate(dueAt)} · Change", color = Mint) }
                    error?.let { Text(it, color = Color(0xFFFF7777), fontSize = 12.sp) }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = accounts.isNotEmpty(),
                onClick = {
                    val amount = amountText.toDoubleOrNull()
                    when {
                        person.isBlank() -> error = "Enter the person's name."
                        amount == null || !amount.isFinite() || amount <= 0.0 -> error = "Enter an amount greater than zero."
                        amount > (accountBalances[account] ?: 0.0) -> error = "That account doesn't have enough money."
                        !onSave(person.trim(), amount, account, dueAt) -> error = "The loan couldn't be saved. Check the account balance."
                    }
                }
            ) { Text("Lend", color = Mint, fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = Muted) } }
    )
}

@Composable
private fun LoanRepaymentDialog(
    loan: Loan,
    accounts: List<String>,
    onDismiss: () -> Unit,
    onSave: (String, Double) -> Boolean
) {
    val outstanding = loanOutstanding(loan)
    var amountText by remember(loan.id) { mutableStateOf(decimalInput(outstanding)) }
    var account by remember(accounts) { mutableStateOf(accounts.firstOrNull().orEmpty()) }
    var error by remember { mutableStateOf<String?>(null) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PanelRaised,
        title = { Text("Record repayment · ${loan.person}", color = White, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Still owed: KES ${money(outstanding)}", color = Muted, fontSize = 12.sp)
                if (accounts.isEmpty()) {
                    Text("Add an account in Settings to receive this repayment.", color = Muted)
                } else {
                    OutlinedTextField(
                        value = amountText,
                        onValueChange = {
                            if (it.matches(Regex("^\\d{0,10}(\\.\\d{0,2})?$"))) {
                                amountText = it
                                error = null
                            }
                        },
                        label = { Text("Amount received (KES)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        colors = fieldColors()
                    )
                    AccountPicker("Received into", account, accounts) { account = it; error = null }
                    error?.let { Text(it, color = Color(0xFFFF7777), fontSize = 12.sp) }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = accounts.isNotEmpty(),
                onClick = {
                    val amount = amountText.toDoubleOrNull()
                    when {
                        amount == null || !amount.isFinite() || amount <= 0.0 -> error = "Enter an amount greater than zero."
                        amount > outstanding -> error = "The repayment can't exceed the remaining amount."
                        !onSave(account, amount) -> error = "The repayment couldn't be recorded."
                    }
                }
            ) { Text("Save repayment", color = Mint, fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = Muted) } }
    )
}

@Composable
private fun DashboardScreen(
    expenses: List<Expense>,
    accountBalances: Map<String, Double>,
    methods: List<String>,
    accountTransactions: List<AccountTransaction>,
    userName: String
) {
    val month = startOfMonth()
    val year = Calendar.getInstance().apply {
        set(Calendar.MONTH, Calendar.JANUARY)
        set(Calendar.DAY_OF_MONTH, 1)
        set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
    }.timeInMillis
    val spendingTotals = remember(expenses, month, year) {
        var thisMonth = 0.0
        var thisYear = 0.0
        expenses.forEach { expense ->
            val total = expense.amount + expense.transactionFee
            if (expense.date >= month) thisMonth += total
            if (expense.date >= year) thisYear += total
        }
        thisMonth to thisYear
    }
    val incomeTotals = remember(accountTransactions, month, year) {
        var thisMonth = 0.0
        var thisYear = 0.0
        accountTransactions.forEach { transaction ->
            if (transaction.type == "deposit") {
                if (transaction.date >= month) thisMonth += transaction.amount
                if (transaction.date >= year) thisYear += transaction.amount
            }
        }
        thisMonth to thisYear
    }
    val monthTotal = spendingTotals.first
    val yearTotal = spendingTotals.second
    val monthIncome = incomeTotals.first
    val accountNames by remember(methods, accountBalances) {
        derivedStateOf { (methods + accountBalances.keys).distinct() }
    }
    val totalBalance by remember(accountNames, accountBalances) {
        derivedStateOf { accountNames.sumOf { accountBalances[it] ?: 0.0 } }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
            val greeting = when (hour) {
                in 5..11 -> "Good morning"
                in 12..16 -> "Good afternoon"
                in 17..20 -> "Good evening"
                else -> "Good night"
            }
            Column(modifier = Modifier.fillMaxWidth().padding(top = 4.dp)) {
                Text(
                    if (userName.isBlank()) greeting else "$greeting, ${userName.trim()}",
                    color = White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
                Text("Here's your money snapshot.", color = Muted, fontSize = 12.sp)
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    SummaryCard("Income this month", monthIncome, Modifier.weight(1f))
                    SummaryCard("Spent this month", monthTotal, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    SummaryCard("Net this month", monthIncome - monthTotal, Modifier.weight(1f))
                    SummaryCard("Spent this year", yearTotal, Modifier.weight(1f))
                }
            }
        }
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Panel),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("▣", color = Muted, fontSize = 20.sp)
                        Spacer(Modifier.width(10.dp))
                        Text("Accounts", color = White, fontSize = 17.sp)
                        Spacer(Modifier.weight(1f))
                        Text("›", color = White, fontSize = 24.sp)
                    }
                    Spacer(Modifier.height(12.dp))
                    Text("Total balance", color = Muted, fontSize = 12.sp)
                    Text("KES ${money(totalBalance)}", color = White, fontSize = 27.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(10.dp))
                    if (accountNames.isEmpty()) {
                        Text("No accounts yet", color = Muted, fontSize = 13.sp)
                    } else {
                        accountNames.forEach { account ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(PanelRaised),
                                    contentAlignment = Alignment.Center
                                ) { Text(account.firstOrNull()?.uppercase() ?: "•", color = Mint, fontSize = 16.sp) }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(account, color = White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                                    Text("Account · ${accountBalances.containsKey(account).let { if (it) "tracked" else "No entries" }}", color = Muted, fontSize = 12.sp)
                                }
                                Text("KES ${money(accountBalances[account] ?: 0.0)}", color = Muted, fontSize = 13.sp)
                            }
                        }
                    }
                }
            }
        }
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Panel),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                    Text("Income overview", color = White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(3.dp))
                    Text("Daily income added to your accounts · KES", color = Muted, fontSize = 11.sp)
                    Spacer(Modifier.height(12.dp))
                    DailyIncomeChart(accountTransactions)
                }
            }
        }
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Panel),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                    Text("Spending overview", color = White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(3.dp))
                    Text("Daily total, including transaction fees · KES", color = Muted, fontSize = 11.sp)
                    Spacer(Modifier.height(12.dp))
                    DailySpendingChart(expenses)
                }
            }
        }
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Panel),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                    Text("Spending by category", color = White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(3.dp))
                    Text("Amount and share of spending", color = Muted, fontSize = 11.sp)
                    Spacer(Modifier.height(12.dp))
                    CategorySpendingChart(expenses)
                }
            }
        }
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Panel),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                    Text("Income by category", color = White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(3.dp))
                    Text("Amount and share of income", color = Muted, fontSize = 11.sp)
                    Spacer(Modifier.height(12.dp))
                    CategoryIncomeChart(accountTransactions)
                }
            }
        }
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Panel),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                    Text("Monthly cash flow", color = White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(3.dp))
                    Text("Money in, money out, and net profit · KES", color = Muted, fontSize = 11.sp)
                    Spacer(Modifier.height(12.dp))
                    MonthlyCashFlowChart(expenses, accountTransactions)
                }
            }
        }
    }
}

@Composable
private fun chartPeriodRange(period: String): Pair<Long, Long> {
    val start = Calendar.getInstance()
    when (period) {
        "Today" -> {
            start.timeInMillis = startOfToday()
        }
        "This week" -> {
            start.timeInMillis = startOfToday()
            start.firstDayOfWeek = Calendar.MONDAY
            start.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
        }
        "This month" -> start.timeInMillis = startOfMonth()
        else -> {
            start.set(Calendar.MONTH, Calendar.JANUARY)
            start.set(Calendar.DAY_OF_MONTH, 1)
            start.set(Calendar.HOUR_OF_DAY, 0)
            start.set(Calendar.MINUTE, 0)
            start.set(Calendar.SECOND, 0)
            start.set(Calendar.MILLISECOND, 0)
        }
    }
    start.set(Calendar.HOUR_OF_DAY, 0)
    start.set(Calendar.MINUTE, 0)
    start.set(Calendar.SECOND, 0)
    start.set(Calendar.MILLISECOND, 0)
    val end = start.clone() as Calendar
    when (period) {
        "Today" -> end.add(Calendar.DAY_OF_YEAR, 1)
        "This week" -> end.add(Calendar.DAY_OF_YEAR, 7)
        "This month" -> end.add(Calendar.MONTH, 1)
        else -> end.add(Calendar.YEAR, 1)
    }
    return start.timeInMillis to end.timeInMillis
}

private fun chartBucketCount(period: String, start: Long): Int = when (period) {
    "Today" -> 24
    "This week" -> 7
    "This month" -> Calendar.getInstance().apply { timeInMillis = start }.getActualMaximum(Calendar.DAY_OF_MONTH)
    else -> 12
}

private fun chartBucketIndex(timestamp: Long, period: String): Int {
    val date = Calendar.getInstance().apply { timeInMillis = timestamp }
    return when (period) {
        "Today" -> date.get(Calendar.HOUR_OF_DAY)
        "This week" -> (date.get(Calendar.DAY_OF_WEEK) + 5) % 7
        "This month" -> date.get(Calendar.DAY_OF_MONTH) - 1
        else -> date.get(Calendar.MONTH)
    }
}

private fun chartAxisLabels(period: String, count: Int): List<String> = when (period) {
    "Today" -> listOf("12a", "6a", "12p", "6p")
    "This week" -> listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    "This month" -> listOf("1", "10", "20", count.toString())
    else -> listOf("Jan", "Apr", "Jul", "Oct", "Dec")
}

@Composable
private fun GraphPeriodPicker(selected: String, onSelect: (String) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        listOf("Today", "This week", "This month", "This year").forEach { option ->
            SelectChip(option, selected == option, modifier = Modifier.widthIn(min = 76.dp)) { onSelect(option) }
        }
    }
}

@Composable
private fun ActivityLineGraph(values: List<Double>, labels: List<String>, color: Color, emptyMessage: String) {
    val maxValue = (values.maxOrNull() ?: 0.0).toFloat().takeIf { it > 0f } ?: 1f
    val axisLevels = (4 downTo 0).map { maxValue * it / 4f }
    val gridColor = Muted.copy(alpha = .15f)
    val emptyColor = Muted.copy(alpha = .5f)
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.width(42.dp).height(128.dp), verticalArrangement = Arrangement.SpaceBetween) {
                axisLevels.forEach { value -> Text(shortAxisAmount(value.toDouble()), color = Muted, fontSize = 9.sp, maxLines = 1) }
            }
            Canvas(modifier = Modifier.weight(1f).height(128.dp)) {
                val top = 4f
                val bottom = size.height - 4f
                val chartHeight = bottom - top
                for (index in 0..4) {
                    val y = top + chartHeight * index / 4f
                    drawLine(gridColor, androidx.compose.ui.geometry.Offset(0f, y), androidx.compose.ui.geometry.Offset(size.width, y), 1f)
                }
                if (values.any { it > 0.0 }) {
                    var previous: androidx.compose.ui.geometry.Offset? = null
                    values.forEachIndexed { index, value ->
                        val x = size.width * index / (values.size - 1).coerceAtLeast(1)
                        val y = bottom - chartHeight * (value.toFloat() / maxValue)
                        val point = androidx.compose.ui.geometry.Offset(x, y)
                        previous?.let { drawLine(color, it, point, 3f, StrokeCap.Round) }
                        previous = point
                    }
                } else {
                    drawLine(emptyColor, androidx.compose.ui.geometry.Offset(0f, bottom), androidx.compose.ui.geometry.Offset(size.width, bottom), 2f)
                }
            }
        }
        Spacer(Modifier.height(5.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            Spacer(Modifier.width(42.dp))
            labels.forEachIndexed { index, label ->
                Text(
                    label,
                    color = Muted,
                    fontSize = 9.sp,
                    maxLines = 1,
                    modifier = Modifier.weight(1f),
                    textAlign = when (index) {
                        0 -> androidx.compose.ui.text.style.TextAlign.Start
                        labels.lastIndex -> androidx.compose.ui.text.style.TextAlign.End
                        else -> androidx.compose.ui.text.style.TextAlign.Center
                    }
                )
            }
        }
        if (values.none { it > 0.0 }) {
            Text(emptyMessage, color = Muted, fontSize = 11.sp, modifier = Modifier.padding(start = 42.dp, top = 7.dp))
        }
    }
}

@Composable
private fun DailySpendingChart(expenses: List<Expense>) {
    var period by remember { mutableStateOf("This month") }
    GraphPeriodPicker(period) { period = it }
    Spacer(Modifier.height(10.dp))
    val (start, end) = chartPeriodRange(period)
    val count = chartBucketCount(period, start)
    val buckets = remember(expenses, period, start, end) {
        val totals = MutableList(count) { 0.0 }
        expenses.filter { it.date >= start && it.date < end }.forEach { expense ->
            val bucket = chartBucketIndex(expense.date, period)
            if (bucket in totals.indices) totals[bucket] += expense.amount + expense.transactionFee
        }
        totals
    }
    ActivityLineGraph(buckets, chartAxisLabels(period, count), Mint, "No expenses recorded in this period yet.")
}

@Composable
private fun DailyIncomeChart(accountTransactions: List<AccountTransaction>) {
    var period by remember { mutableStateOf("This month") }
    GraphPeriodPicker(period) { period = it }
    Spacer(Modifier.height(10.dp))
    val (start, end) = chartPeriodRange(period)
    val count = chartBucketCount(period, start)
    val buckets = remember(accountTransactions, period, start, end) {
        val totals = MutableList(count) { 0.0 }
        accountTransactions.filter { it.type == "deposit" && it.date >= start && it.date < end }.forEach { transaction ->
            val bucket = chartBucketIndex(transaction.date, period)
            if (bucket in totals.indices) totals[bucket] += transaction.amount
        }
        totals
    }
    ActivityLineGraph(buckets, chartAxisLabels(period, count), LocalAppPalette.current.secondary, "No income recorded in this period yet.")
}

@Composable
private fun CategorySpendingChart(expenses: List<Expense>) {
    var period by remember { mutableStateOf("This month") }
    GraphPeriodPicker(period) { period = it }
    Spacer(Modifier.height(12.dp))
    val (start, end) = chartPeriodRange(period)
    val totals = remember(expenses, period, start, end) {
        expenses.asSequence()
            .filter { it.date >= start && it.date < end }
            .groupBy { it.category }
            .mapValues { (_, rows) -> rows.sumOf { it.amount + it.transactionFee } }
            .entries
            .sortedByDescending { it.value }
    }
    val totalSpent = totals.sumOf { it.value }

    if (totals.isEmpty() || totalSpent <= 0.0) {
        Text("No spending recorded in this period yet.", color = Muted, fontSize = 12.sp)
    } else {
        val visible = totals.take(5).map { it.key to it.value }
        val remainder = totals.drop(5).sumOf { it.value }
        val rows = if (remainder > 0.0) visible + ("Other categories" to remainder) else visible
        val slices = rows.map { (category, amount) ->
            Triple(category, (amount / totalSpent).toFloat().coerceAtLeast(0f), if (category == "Other categories") Muted else categoryColor(category))
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Canvas(modifier = Modifier.size(136.dp)) {
                var startAngle = -90f
                slices.forEach { (_, share, tint) ->
                    val sweepAngle = share * 360f
                    drawArc(color = tint, startAngle = startAngle, sweepAngle = sweepAngle, useCenter = true)
                    startAngle += sweepAngle
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                rows.forEachIndexed { index, (category, amount) ->
                    val share = slices[index].second
                    val tint = slices[index].third
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(9.dp).clip(CircleShape).background(tint))
                        Spacer(Modifier.width(7.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(category, color = White, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("KES ${money(amount)} · ${(share * 100).toInt()}%", color = Muted, fontSize = 10.sp, maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryIncomeChart(accountTransactions: List<AccountTransaction>) {
    var period by remember { mutableStateOf("This month") }
    GraphPeriodPicker(period) { period = it }
    Spacer(Modifier.height(12.dp))
    val (start, end) = chartPeriodRange(period)
    val totals = remember(accountTransactions, period, start, end) {
        accountTransactions.asSequence()
            .filter { it.type == "deposit" && it.date >= start && it.date < end }
            .groupBy { it.category }
            .mapValues { (_, rows) -> rows.sumOf { it.amount } }
            .entries
            .sortedByDescending { it.value }
    }
    val totalIncome = totals.sumOf { it.value }

    if (totals.isEmpty() || totalIncome <= 0.0) {
        Text("No income recorded in this period yet.", color = Muted, fontSize = 12.sp)
    } else {
        val visible = totals.take(5).map { it.key to it.value }
        val remainder = totals.drop(5).sumOf { it.value }
        val rows = if (remainder > 0.0) visible + ("Other categories" to remainder) else visible
        val colors = listOf(
            LocalAppPalette.current.secondary,
            Mint,
            LocalAppPalette.current.tertiary,
            Color(0xFFB29CFF),
            Color(0xFFE88AC8),
            Muted
        )
        val slices = rows.mapIndexed { index, (_, amount) ->
            (amount / totalIncome).toFloat().coerceAtLeast(0f) to colors[index % colors.size]
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Canvas(modifier = Modifier.size(136.dp)) {
                var startAngle = -90f
                slices.forEach { (share, tint) ->
                    val sweepAngle = share * 360f
                    drawArc(color = tint, startAngle = startAngle, sweepAngle = sweepAngle, useCenter = true)
                    startAngle += sweepAngle
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                rows.forEachIndexed { index, (category, amount) ->
                    val share = slices[index].first
                    val tint = slices[index].second
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(9.dp).clip(CircleShape).background(tint))
                        Spacer(Modifier.width(7.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(category, color = White, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("KES ${money(amount)} · ${(share * 100).toInt()}%", color = Muted, fontSize = 10.sp, maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MonthlyCashFlowChart(expenses: List<Expense>, accountTransactions: List<AccountTransaction>) {
    val months = remember {
        val currentMonth = Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        (11 downTo 0).map { offset ->
            (currentMonth.clone() as Calendar).apply { add(Calendar.MONTH, -offset) }
        }
    }
    val start = months.first().timeInMillis
    val end = (months.last().clone() as Calendar).apply { add(Calendar.MONTH, 1) }.timeInMillis
    val monthlyTotals = remember(expenses, accountTransactions, start, end) {
        val income = MutableList(months.size) { 0.0 }
        val outflow = MutableList(months.size) { 0.0 }
        expenses.filter { it.date >= start && it.date < end }.forEach { expense ->
            val index = monthIndex(expense.date, start)
            if (index in outflow.indices) outflow[index] += expense.amount + expense.transactionFee
        }
        accountTransactions.filter { it.type == "deposit" && it.date >= start && it.date < end }.forEach { transaction ->
            val index = monthIndex(transaction.date, start)
            if (index in income.indices) income[index] += transaction.amount
        }
        Triple(income, outflow, income.indices.map { income[it] - outflow[it] })
    }
    val (income, outflow, net) = monthlyTotals
    val maximum = (income + outflow + net).maxOrNull()?.coerceAtLeast(0.0) ?: 0.0
    val minimum = net.minOrNull()?.coerceAtMost(0.0) ?: 0.0
    val upperBound = maximum.takeIf { it > 0.0 } ?: 1.0
    val lowerBound = minimum
    val range = (upperBound - lowerBound).takeIf { it > 0.0 } ?: 1.0
    val incomeColor = LocalAppPalette.current.secondary
    val outflowColor = LocalAppPalette.current.tertiary
    val netColor = Mint
    val gridColor = Muted
    val hasData = income.any { it > 0.0 } || outflow.any { it > 0.0 }

    Canvas(modifier = Modifier.fillMaxWidth().height(158.dp)) {
        val top = 8f
        val bottom = size.height - 8f
        val chartHeight = bottom - top
        val zeroY = top + (upperBound / range).toFloat() * chartHeight
        for (index in 0..4) {
            val y = top + chartHeight * index / 4f
            drawLine(gridColor.copy(alpha = if (index == 4) .3f else .15f), androidx.compose.ui.geometry.Offset(0f, y), androidx.compose.ui.geometry.Offset(size.width, y), 1f)
        }
        drawLine(gridColor.copy(alpha = .55f), androidx.compose.ui.geometry.Offset(0f, zeroY), androidx.compose.ui.geometry.Offset(size.width, zeroY), 1.5f)
        if (hasData) {
            val groupWidth = size.width / months.size
            val barWidth = groupWidth * .22f
            var previousNet: androidx.compose.ui.geometry.Offset? = null
            months.indices.forEach { index ->
                val centerX = groupWidth * (index + .5f)
                val incomeY = top + ((upperBound - income[index]) / range).toFloat() * chartHeight
                val outflowY = top + ((upperBound - outflow[index]) / range).toFloat() * chartHeight
                drawLine(incomeColor, androidx.compose.ui.geometry.Offset(centerX - barWidth * .65f, zeroY), androidx.compose.ui.geometry.Offset(centerX - barWidth * .65f, incomeY), barWidth, StrokeCap.Square)
                drawLine(outflowColor, androidx.compose.ui.geometry.Offset(centerX + barWidth * .65f, zeroY), androidx.compose.ui.geometry.Offset(centerX + barWidth * .65f, outflowY), barWidth, StrokeCap.Square)
                val netY = top + ((upperBound - net[index]) / range).toFloat() * chartHeight
                val point = androidx.compose.ui.geometry.Offset(centerX, netY)
                previousNet?.let { drawLine(netColor, it, point, 2.5f, StrokeCap.Round) }
                drawCircle(netColor, radius = 2.5f, center = point)
                previousNet = point
            }
        }
    }
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        listOf(
            Triple("In", incomeColor, false),
            Triple("Out", outflowColor, false),
            Triple("Net", netColor, true)
        ).forEach { (label, color, isLine) ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (isLine) {
                    Canvas(Modifier.width(12.dp).height(10.dp)) {
                        drawLine(color, androidx.compose.ui.geometry.Offset(0f, size.height / 2), androidx.compose.ui.geometry.Offset(size.width, size.height / 2), 2f)
                    }
                } else {
                    Box(Modifier.size(8.dp).clip(CircleShape).background(color))
                }
                Spacer(Modifier.width(5.dp))
                Text(label, color = Muted, fontSize = 9.sp)
            }
        }
    }
    Spacer(Modifier.height(4.dp))
    Row(modifier = Modifier.fillMaxWidth()) {
        months.forEach { month ->
            Text(
                SimpleDateFormat("MMM", Locale.getDefault()).format(month.time),
                color = Muted,
                fontSize = 8.sp,
                maxLines = 1,
                modifier = Modifier.weight(1f),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
    if (!hasData) {
        Text("No income or expenses recorded in the past 12 months.", color = Muted, fontSize = 11.sp, modifier = Modifier.padding(top = 7.dp))
    }
}

private fun monthIndex(timestamp: Long, start: Long): Int {
    val startCalendar = Calendar.getInstance().apply { timeInMillis = start }
    val dateCalendar = Calendar.getInstance().apply { timeInMillis = timestamp }
    return (dateCalendar.get(Calendar.YEAR) - startCalendar.get(Calendar.YEAR)) * 12 +
        dateCalendar.get(Calendar.MONTH) - startCalendar.get(Calendar.MONTH)
}

private fun shortAxisAmount(value: Double): String = when {
    value >= 1_000_000 -> "${DecimalFormat("0.#").format(value / 1_000_000)}m"
    value >= 1_000 -> "${DecimalFormat("0.#").format(value / 1_000)}k"
    else -> money(value)
}

@Composable
private fun SummaryCard(label: String, amount: Double, modifier: Modifier = Modifier) {
    Card(modifier = modifier, colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(label, color = Muted, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
            Spacer(Modifier.height(7.dp))
            Text("KES ${money(amount)}", color = White, fontWeight = FontWeight.Bold, fontSize = 17.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun SectionHeading(title: String, eyebrow: String?, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        if (eyebrow != null) Text(eyebrow, color = Muted, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.1.sp)
        Text(title, color = White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun HistoryScreen(
    expenses: List<Expense>,
    accountTransactions: List<AccountTransaction>,
    onEdit: (Expense) -> Unit,
    onDelete: (Expense) -> Unit,
    onEditIncome: (AccountTransaction) -> Unit,
    onDeleteIncome: (AccountTransaction) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var typeFilter by remember { mutableStateOf("All") }
    var sortBy by remember { mutableStateOf("Recent") }
    var sortMenuExpanded by remember { mutableStateOf(false) }
    val entries = remember(expenses, accountTransactions) {
        buildList {
            expenses.forEach { expense ->
                add(
                    ActivityEntry(
                        id = "expense:${expense.id}",
                        type = "Expense",
                        amount = expense.amount,
                        date = expense.date,
                        title = expense.note.ifBlank { expense.recipient.ifBlank { expense.category } },
                        detail = buildList {
                            add(expense.category)
                            add(expense.method)
                            add(formatDate(expense.date))
                            if (expense.note.isNotBlank() && expense.recipient.isNotBlank()) add(expense.recipient)
                        }.joinToString("  ·  "),
                        expense = expense
                    )
                )
            }
            accountTransactions.filter { it.type == "deposit" }.forEach { transaction ->
                add(
                    ActivityEntry(
                        id = "income:${transaction.id}",
                        type = "Income",
                        amount = transaction.amount,
                        date = transaction.date,
                        title = transaction.note.ifBlank { transaction.source?.takeIf(String::isNotBlank) ?: transaction.category },
                        detail = buildList {
                            add(transaction.category)
                            add(transaction.destination ?: "Account")
                            transaction.source?.takeIf(String::isNotBlank)?.let(::add)
                            add(formatDate(transaction.date))
                            if (transaction.note.isNotBlank() && transaction.source.isNullOrBlank()) add(transaction.note)
                        }.joinToString("  ·  "),
                        transaction = transaction
                    )
                )
            }
        }
    }
    val filtered by remember(entries, query, typeFilter, sortBy) {
        derivedStateOf {
            val normalizedQuery = query.trim()
            val normalizedAmountQuery = normalizedQuery.replace(",", "")
            entries.filter { entry ->
                (typeFilter == "All" || entry.type == typeFilter) &&
                    (normalizedQuery.isBlank() ||
                        entry.title.contains(normalizedQuery, true) ||
                        entry.detail.contains(normalizedQuery, true) ||
                        money(entry.amount).contains(normalizedAmountQuery))
            }.let { matching ->
                when (sortBy) {
                    "Category" -> matching.sortedWith(compareBy<ActivityEntry> {
                        (it.expense?.category ?: it.transaction?.category.orEmpty()).lowercase(Locale.getDefault())
                    }.thenByDescending { it.date })
                    "Month" -> matching.sortedWith(compareByDescending<ActivityEntry> { monthSortKey(it.date) }.thenByDescending { it.date })
                    "Payment method" -> matching.sortedWith(compareBy<ActivityEntry> {
                        (it.expense?.method ?: it.transaction?.destination.orEmpty()).lowercase(Locale.getDefault())
                    }.thenByDescending { it.date })
                    else -> matching.sortedByDescending { it.date }
                }
            }
        }
    }
    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Search...", color = Muted, fontSize = 16.sp) },
            leadingIcon = { Text("⌕", color = Mint, fontSize = 22.sp) },
            singleLine = true,
            shape = RoundedCornerShape(24.dp),
            colors = fieldColors()
        )
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(25.dp)).background(Panel).padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            listOf("All", "Expense", "Income").forEach { type ->
                Text(
                    text = type,
                    color = if (typeFilter == type) Ink else White,
                    modifier = Modifier
                        .weight(1f)
                        .height(42.dp)
                        .clip(RoundedCornerShape(21.dp))
                        .background(if (typeFilter == type) Mint else Color.Transparent)
                        .clickable { typeFilter = type }
                        .padding(top = 11.dp),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box {
                SelectChip("▦  $sortBy", selected = sortBy != "Recent", modifier = Modifier.width(118.dp)) {
                    sortMenuExpanded = true
                }
                DropdownMenu(expanded = sortMenuExpanded, onDismissRequest = { sortMenuExpanded = false }) {
                    listOf("Recent", "Category", "Month", "Payment method").forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option) },
                            onClick = {
                                sortBy = option
                                sortMenuExpanded = false
                            }
                        )
                    }
                }
            }
            SelectChip("△  Category", selected = false, modifier = Modifier.width(118.dp)) { sortBy = "Category"; sortMenuExpanded = false }
            SelectChip("▣  Payment method", selected = false, modifier = Modifier.width(134.dp)) { sortBy = "Payment method"; sortMenuExpanded = false }
        }
        Spacer(Modifier.height(8.dp))
        if (filtered.isEmpty()) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                val typeName = typeFilter.lowercase(Locale.getDefault())
                EmptyState(
                    if (query.isNotBlank()) "No matching activity" else if (typeFilter == "All") "No activity yet" else "No $typeName yet",
                    if (query.isNotBlank()) "Try another search." else if (typeFilter == "All") "Your income and expenses will show up here." else "Your $typeName entries will show up here."
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(9.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 100.dp)
            ) {
                items(filtered, key = { it.id }) { entry ->
                    val expense = entry.expense
                    if (expense != null) {
                        ExpenseRow(expense, onEdit = { onEdit(expense) }, onDelete = { onDelete(expense) })
                    } else {
                        val transaction = entry.transaction
                        IncomeActivityRow(
                            entry,
                            onEdit = transaction?.let { { onEditIncome(it) } },
                            onDelete = transaction?.let { { onDeleteIncome(it) } }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun IncomeActivityRow(entry: ActivityEntry, onEdit: (() -> Unit)? = null, onDelete: (() -> Unit)? = null) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Panel),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(39.dp).clip(RoundedCornerShape(13.dp)).background(LocalAppPalette.current.secondary.copy(alpha = .14f)),
                contentAlignment = Alignment.Center
            ) {
                Text("+", color = LocalAppPalette.current.secondary, fontSize = 21.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(11.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(entry.title, color = White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Spacer(Modifier.height(3.dp))
                Text("Income  ·  ${entry.detail}", color = Muted, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Spacer(Modifier.width(5.dp))
                Column(horizontalAlignment = Alignment.End) {
                    Text("+${money(entry.amount)}", color = LocalAppPalette.current.secondary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    if (onEdit != null && onDelete != null) {
                        Row {
                            Text("Edit", color = Mint, fontSize = 10.sp, modifier = Modifier.clickable(onClick = onEdit).padding(5.dp))
                            Text("Delete", color = Color(0xFFFF8585), fontSize = 10.sp, modifier = Modifier.clickable(onClick = onDelete).padding(5.dp))
                        }
                    }
                }
        }
    }
}

@Composable
private fun ExpenseRow(expense: Expense, onEdit: (() -> Unit)? = null, onDelete: (() -> Unit)? = null) {
    val color = categoryColor(expense.category)
    Card(
        colors = CardDefaults.cardColors(containerColor = Panel),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 12.dp, top = 11.dp, end = 10.dp, bottom = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(39.dp).clip(RoundedCornerShape(13.dp)).background(color.copy(alpha = .14f)),
                contentAlignment = Alignment.Center
            ) {
                Text(categoryMark(expense.category), color = color, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(11.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    expense.note.ifBlank { expense.recipient.ifBlank { expense.category } },
                    color = White,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    buildList {
                        add(expense.category)
                        add(expense.method)
                        add(formatDate(expense.date))
                        if (expense.note.isNotBlank() && expense.recipient.isNotBlank()) add(expense.recipient)
                    }.joinToString("  ·  "),
                    color = Muted,
                    fontSize = 10.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(5.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text("−${money(expense.amount)}", color = White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                if (expense.transactionFee > 0) {
                    Text("Fee ${money(expense.transactionFee)}", color = Muted, fontSize = 9.sp)
                }
                if (onEdit != null && onDelete != null) {
                    Row {
                        Text("Edit", color = Mint, fontSize = 10.sp, modifier = Modifier.clickable(onClick = onEdit).padding(5.dp))
                        Text("Delete", color = Color(0xFFFF8585), fontSize = 10.sp, modifier = Modifier.clickable(onClick = onDelete).padding(5.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyState(title: String, message: String) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        PixelCat(Modifier.size(72.dp), dark = false)
        Spacer(Modifier.height(12.dp))
        Text(title, color = White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Spacer(Modifier.height(4.dp))
        Text(message, color = Muted, fontSize = 12.sp)
    }
}

@Composable
private fun ExpenseEditDialog(
    expense: Expense,
    categories: List<String>,
    methods: List<String>,
    onAddCategory: (String) -> Unit,
    onAddMethod: (String) -> Unit,
    onDismiss: () -> Unit,
    onSave: (Expense) -> Unit
) {
    var amount by remember(expense.id) { mutableStateOf(money(expense.amount)) }
    var category by remember(expense.id) { mutableStateOf(expense.category) }
    var method by remember(expense.id) { mutableStateOf(expense.method) }
    var recipient by remember(expense.id) { mutableStateOf(expense.recipient) }
    var feeText by remember(expense.id) { mutableStateOf(decimalInput(expense.transactionFee)) }
    var note by remember(expense.id) { mutableStateOf(expense.note) }
    var date by remember(expense.id) { mutableStateOf(expense.date) }
    var error by remember { mutableStateOf<String?>(null) }
    var optionDialog by remember { mutableStateOf<String?>(null) }
    val context = androidx.compose.ui.platform.LocalContext.current

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PanelRaised,
        title = { Text("Edit expense", color = White, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.heightIn(max = 480.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    amount,
                    { value -> if (value.matches(Regex("^\\d{0,9}(\\.\\d{0,2})?$"))) amount = value },
                    label = { Text("Amount (KSh)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    colors = fieldColors()
                )
                Text("CATEGORY", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    categories.forEach { SelectChip(it, category == it, modifier = Modifier.width(90.dp)) { category = it } }
                    AddOptionPill("Add") { optionDialog = "category" }
                }
                Text("PAYMENT METHOD", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    methods.forEach { SelectChip(it, method == it, modifier = Modifier.width(90.dp)) { method = it } }
                    AddOptionPill("Add") { optionDialog = "method" }
                }
                TextButton(onClick = {
                    val cal = Calendar.getInstance().apply { timeInMillis = date }
                    DatePickerDialog(context, { _, year, month, day ->
                        date = Calendar.getInstance().apply {
                            set(year, month, day, 12, 0, 0)
                            set(Calendar.MILLISECOND, 0)
                        }.timeInMillis
                    }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
                }) { Text("Date: ${formatDate(date)}  ·  Change", color = Mint) }
                OutlinedTextField(
                    recipient,
                    { if (it.length <= 100) recipient = it },
                    label = { Text("Recipient") },
                    singleLine = true,
                    colors = fieldColors()
                )
                OutlinedTextField(
                    feeText,
                    { value -> if (value.matches(Regex("^\\d{0,9}(\\.\\d{0,2})?$"))) feeText = value },
                    label = { Text("Transaction fee (KSh)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    colors = fieldColors()
                )
                OutlinedTextField(note, { if (it.length <= 80) note = it }, label = { Text("Note") }, singleLine = true, colors = fieldColors())
                error?.let { Text(it, color = Color(0xFFFF7777), fontSize = 12.sp) }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val value = amount.toDoubleOrNull()
                if (value == null || value <= 0.0) error = "Enter a valid amount."
                else onSave(
                    expense.copy(
                        amount = value,
                        category = category,
                        method = method,
                        date = date,
                        note = note.trim(),
                        recipient = recipient.trim(),
                        transactionFee = feeText.toDoubleOrNull() ?: 0.0
                    )
                )
            }) { Text("Save changes", color = Mint, fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = Muted) } }
    )

    optionDialog?.let { type ->
        AddOptionDialog(
            title = if (type == "category") "Add a category" else "Add a payment method",
            existing = if (type == "category") categories else methods,
            onDismiss = { optionDialog = null },
            onAdd = { name ->
                if (type == "category") {
                    onAddCategory(name)
                    category = name
                } else {
                    onAddMethod(name)
                    method = name
                }
                optionDialog = null
            }
        )
    }
}

@Composable
private fun fieldColors() = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
    focusedTextColor = White,
    unfocusedTextColor = White,
    focusedBorderColor = Mint,
    unfocusedBorderColor = Color(0xFF35423A),
    focusedLabelColor = Mint,
    unfocusedLabelColor = Muted,
    cursorColor = Mint
)

@Composable
private fun PixelCat(modifier: Modifier = Modifier, dark: Boolean) {
    val fur = if (dark) Ink else if (LocalAppPalette.current.isDark) Color(0xFFF0F2E9) else Ink
    val eye = if (dark) Mint else if (LocalAppPalette.current.isDark) Ink else Mint
    Canvas(modifier = modifier.aspectRatio(1f)) {
        val unit = size.minDimension / 10f
        fun pixel(x: Int, y: Int, w: Int = 1, h: Int = 1, color: Color = fur) {
            drawRect(color, androidx.compose.ui.geometry.Offset(x * unit, y * unit), androidx.compose.ui.geometry.Size(w * unit, h * unit))
        }
        pixel(1, 1, 3, 3)
        pixel(6, 1, 3, 3)
        pixel(2, 2, 6, 6)
        pixel(1, 4, 8, 3)
        pixel(3, 8, 4, 1)
        pixel(3, 4, 1, 1, eye)
        pixel(6, 4, 1, 1, eye)
        pixel(4, 6, 2, 1, if (dark) Orange else Color(0xFFE88AC8))
    }
}

@Composable
private fun categoryColor(category: String): Color = when (category) {
    "Food" -> Mint
    "Transport" -> Color(0xFF79C6E8)
    "Shopping" -> Color(0xFFE88AC8)
    "Bills" -> Orange
    "Health" -> Color(0xFFB29CFF)
    "Airtime" -> Color(0xFF73D9C1)
    "Home" -> Color(0xFFFFD16C)
    else -> Color(0xFFB5C2BA)
}

private fun categoryMark(category: String): String = when (category) {
    "Food" -> "F"
    "Transport" -> "T"
    "Shopping" -> "S"
    "Bills" -> "B"
    "Health" -> "H"
    "Airtime" -> "A"
    "Home" -> "⌂"
    else -> "•"
}

private fun money(value: Double): String = DecimalFormat("#,##0.##").format(value)

private fun decimalInput(value: Double): String = BigDecimal.valueOf(value).stripTrailingZeros().toPlainString()

private fun formatDate(time: Long): String =
    SimpleDateFormat("EEE, d MMM", Locale.getDefault()).format(Date(time))

private fun formatLongDate(time: Long): String =
    SimpleDateFormat("EEE, d MMM yyyy", Locale.getDefault()).format(Date(time))

private fun startOfToday(): Long = Calendar.getInstance().apply {
    set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
}.timeInMillis

private fun startOfWeek(): Long = Calendar.getInstance().apply {
    firstDayOfWeek = Calendar.MONDAY
    set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
    set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
}.timeInMillis

private fun startOfMonth(): Long = Calendar.getInstance().apply {
    set(Calendar.DAY_OF_MONTH, 1)
    set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
}.timeInMillis

private fun monthSortKey(time: Long): Int {
    val calendar = Calendar.getInstance().apply { timeInMillis = time }
    return calendar.get(Calendar.YEAR) * 12 + calendar.get(Calendar.MONTH)
}

private fun loadAccountBalances(context: Context): Map<String, Double> {
    val raw = context.getSharedPreferences("pesa_trail", Context.MODE_PRIVATE)
        .getString("account_balances", null) ?: return emptyMap()
    return try {
        val json = JSONObject(raw)
        buildMap {
            val keys = json.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                val value = json.optDouble(key, Double.NaN)
                if (value.isFinite()) put(key, value)
            }
        }
    } catch (exception: JSONException) {
        Log.e("PesaTrail", "Could not read locally saved account balances", exception)
        emptyMap()
    }
}

private fun saveAccountBalances(context: Context, balances: Map<String, Double>) {
    val json = JSONObject()
    balances.forEach { (method, balance) -> json.put(method, balance) }
    context.getSharedPreferences("pesa_trail", Context.MODE_PRIVATE)
        .edit()
        .putString("account_balances", json.toString())
        .apply()
}

private fun loadAccountTransactions(context: Context): List<AccountTransaction> {
    val raw = context.getSharedPreferences("pesa_trail", Context.MODE_PRIVATE)
        .getString("account_transactions", null) ?: return emptyList()
    return try {
        val json = JSONArray(raw)
        (0 until json.length()).mapNotNull { index ->
            val item = json.optJSONObject(index) ?: return@mapNotNull null
            val amount = item.optDouble("amount", Double.NaN)
            val type = item.optString("type")
            if (item.optString("id").isBlank() || !amount.isFinite() || amount <= 0.0 ||
                type !in setOf("deposit", "transfer", "loan_out", "loan_repayment")
            ) {
                return@mapNotNull null
            }
            AccountTransaction(
                id = item.optString("id"),
                type = type,
                amount = amount,
                source = if (item.isNull("source")) null else item.optString("source"),
                destination = if (item.isNull("destination")) null else item.optString("destination"),
                date = item.optLong("date", System.currentTimeMillis()),
                category = item.optString("category", "Other"),
                note = item.optString("note", "")
            )
        }.sortedByDescending { it.date }
    } catch (exception: JSONException) {
        Log.e("PesaTrail", "Could not read locally saved account transactions", exception)
        emptyList()
    }
}

private fun saveAccountTransactions(context: Context, transactions: List<AccountTransaction>) {
    val json = JSONArray()
    transactions.forEach { transaction ->
        json.put(JSONObject().apply {
            put("id", transaction.id)
            put("type", transaction.type)
            put("amount", transaction.amount)
            put("source", transaction.source)
            put("destination", transaction.destination)
            put("date", transaction.date)
            put("category", transaction.category)
            put("note", transaction.note)
        })
    }
    context.getSharedPreferences("pesa_trail", Context.MODE_PRIVATE)
        .edit()
        .putString("account_transactions", json.toString())
        .apply()
}

private fun loadBudgets(context: Context): List<Budget> {
    val raw = context.getSharedPreferences("pesa_trail", Context.MODE_PRIVATE)
        .getString("budgets", null) ?: return emptyList()
    return try {
        val json = JSONArray(raw)
        (0 until json.length()).mapNotNull { index ->
            val item = json.optJSONObject(index) ?: return@mapNotNull null
            val period = BudgetPeriod.values().firstOrNull { it.name == item.optString("period") }
                ?: return@mapNotNull null
            val limit = item.optDouble("limit", Double.NaN)
            if (item.optString("id").isBlank() || item.optString("category").isBlank() || !limit.isFinite() || limit <= 0.0) {
                return@mapNotNull null
            }
            Budget(item.optString("id"), item.optString("category"), period, limit)
        }
    } catch (exception: JSONException) {
        Log.e("PesaTrail", "Could not read locally saved budgets", exception)
        emptyList()
    }
}

private fun saveBudgets(context: Context, budgets: List<Budget>) {
    val json = JSONArray()
    budgets.forEach { budget ->
        json.put(JSONObject().apply {
            put("id", budget.id)
            put("category", budget.category)
            put("period", budget.period.name)
            put("limit", budget.limit)
        })
    }
    context.getSharedPreferences("pesa_trail", Context.MODE_PRIVATE)
        .edit()
        .putString("budgets", json.toString())
        .apply()
}

private fun loadLoans(context: Context): List<Loan> {
    val raw = context.getSharedPreferences("pesa_trail", Context.MODE_PRIVATE)
        .getString("loans", null) ?: return emptyList()
    return try {
        val json = JSONArray(raw)
        (0 until json.length()).mapNotNull { index ->
            val item = json.optJSONObject(index) ?: return@mapNotNull null
            val amount = item.optDouble("amount", Double.NaN)
            val id = item.optString("id")
            val person = item.optString("person").trim()
            val lentFrom = item.optString("lentFrom")
            if (id.isBlank() || person.isBlank() || lentFrom.isBlank() || !amount.isFinite() || amount <= 0.0) {
                return@mapNotNull null
            }
            val repaymentJson = item.optJSONArray("repayments") ?: JSONArray()
            val repayments = (0 until repaymentJson.length()).mapNotNull { paymentIndex ->
                val payment = repaymentJson.optJSONObject(paymentIndex) ?: return@mapNotNull null
                val paymentAmount = payment.optDouble("amount", Double.NaN)
                val account = payment.optString("account")
                if (!paymentAmount.isFinite() || paymentAmount <= 0.0 || account.isBlank()) return@mapNotNull null
                LoanRepayment(paymentAmount, account, payment.optLong("date", 0L))
            }
            Loan(
                id = id,
                person = person,
                amount = amount,
                lentFrom = lentFrom,
                lentAt = item.optLong("lentAt", System.currentTimeMillis()),
                dueAt = item.optLong("dueAt", item.optLong("lentAt", System.currentTimeMillis())),
                repayments = repayments
            )
        }.sortedByDescending { it.lentAt }
    } catch (exception: JSONException) {
        Log.e("PesaTrail", "Could not read locally saved loans", exception)
        emptyList()
    }
}

private fun saveLoans(context: Context, loans: List<Loan>) {
    val json = JSONArray()
    loans.forEach { loan ->
        val repayments = JSONArray()
        loan.repayments.forEach { repayment ->
            repayments.put(JSONObject().apply {
                put("amount", repayment.amount)
                put("account", repayment.account)
                put("date", repayment.date)
            })
        }
        json.put(JSONObject().apply {
            put("id", loan.id)
            put("person", loan.person)
            put("amount", loan.amount)
            put("lentFrom", loan.lentFrom)
            put("lentAt", loan.lentAt)
            put("dueAt", loan.dueAt)
            put("repayments", repayments)
        })
    }
    context.getSharedPreferences("pesa_trail", Context.MODE_PRIVATE)
        .edit()
        .putString("loans", json.toString())
        .apply()
}

private fun loadOptions(context: Context, key: String, defaults: List<String>): List<String> {
    val raw = context.getSharedPreferences("pesa_trail", Context.MODE_PRIVATE).getString(key, null)
        ?: return defaults
    return try {
        val json = JSONArray(raw)
        (0 until json.length())
            .mapNotNull { json.optString(it).trim().takeIf(String::isNotEmpty) }
            .distinctBy { it.lowercase(Locale.ROOT) }
    } catch (exception: JSONException) {
        Log.e("PesaTrail", "Could not read locally saved $key", exception)
        defaults
    }
}

private fun saveOptions(context: Context, key: String, options: List<String>) {
    val json = JSONArray()
    options.forEach(json::put)
    context.getSharedPreferences("pesa_trail", Context.MODE_PRIVATE)
        .edit()
        .putString(key, json.toString())
        .apply()
}

private fun loadExpenses(context: Context): List<Expense> {
    val raw = context.getSharedPreferences("pesa_trail", Context.MODE_PRIVATE).getString("expenses", null) ?: return emptyList()
    return try {
        val json = JSONArray(raw)
        (0 until json.length()).mapNotNull { index ->
            val item = json.optJSONObject(index) ?: return@mapNotNull null
            Expense(
                id = item.optString("id"),
                amount = item.optDouble("amount", 0.0),
                category = item.optString("category", "Other"),
                method = item.optString("method", "Cash"),
                date = item.optLong("date", System.currentTimeMillis()),
                note = item.optString("note"),
                recipient = item.optString("recipient"),
                transactionFee = item.optDouble("transactionFee", 0.0)
            )
        }.filter { it.id.isNotBlank() && it.amount > 0.0 }
    } catch (exception: JSONException) {
        Log.e("PesaTrail", "Could not read locally saved expenses", exception)
        emptyList()
    }
}

private fun saveExpenses(context: Context, expenses: List<Expense>) {
    val json = JSONArray()
    expenses.forEach { expense ->
        json.put(JSONObject().apply {
            put("id", expense.id)
            put("amount", expense.amount)
            put("category", expense.category)
            put("method", expense.method)
            put("date", expense.date)
            put("note", expense.note)
            put("recipient", expense.recipient)
            put("transactionFee", expense.transactionFee)
        })
    }
    context.getSharedPreferences("pesa_trail", Context.MODE_PRIVATE)
        .edit()
        .putString("expenses", json.toString())
        .apply()
}
