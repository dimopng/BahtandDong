package com.travel.bahtanddong.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class AppStateData(
    val thbPerEur: Double = 36.44,
    val vndPerEur: Double = 27955.0,
    val rateUpdatedLabel: String = "Preloaded (Offline ready)",
    val fxMarkupPercent: Double = 0.0,
    val tripBudgetEur: Double = 850.0,
    val tripDays: Int = 35,
    val cashThb: Double = 0.0,
    val cashVnd: Double = 0.0,
    val expenses: List<ExpenseItem> = emptyList(),
    val emergency: EmergencyProfile = EmergencyProfile()
)

class TravelRepository(context: Context) {
    private val prefs = context.getSharedPreferences("baht_and_dong_prefs", Context.MODE_PRIVATE)

    fun load(): AppStateData {
        val expensesJson = prefs.getString("expenses_json", null)
        val expenses = mutableListOf<ExpenseItem>()
        if (!expensesJson.isNullOrBlank()) {
            runCatching {
                val arr = JSONArray(expensesJson)
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    expenses.add(
                        ExpenseItem(
                            id = o.getString("id"),
                            country = TripCountry.valueOf(o.getString("country")),
                            localAmount = o.getDouble("localAmount"),
                            eurAmount = o.getDouble("eurAmount"),
                            category = ExpenseCategory.valueOf(o.getString("category")),
                            paymentMethod = PaymentMethod.valueOf(o.getString("paymentMethod")),
                            note = o.optString("note", ""),
                            timestampMillis = o.getLong("timestampMillis")
                        )
                    )
                }
            }
        }

        val emergency = EmergencyProfile(
            insuranceProvider = prefs.getString("ins_provider", "Univé Reisverzekering") ?: "Univé Reisverzekering",
            policyNumber = prefs.getString("ins_policy", "Tap Edit to add policy #") ?: "",
            insurancePhone = prefs.getString("ins_phone", "+31 592 349 349") ?: "",
            hotelName = prefs.getString("hotel_name", "Current Stay") ?: "",
            hotelLocalAddress = prefs.getString(
                "hotel_addr",
                "Tap Edit to add address in Thai or Vietnamese for taxi/Grab drivers"
            ) ?: ""
        )

        return AppStateData(
            thbPerEur = prefs.getFloat("thb_rate", 36.44f).toDouble(),
            vndPerEur = prefs.getFloat("vnd_rate", 27955.0f).toDouble(),
            rateUpdatedLabel = prefs.getString("rate_updated", "Preloaded (Offline ready)") ?: "Preloaded",
            fxMarkupPercent = prefs.getFloat("fx_markup", 0.0f).toDouble(),
            tripBudgetEur = prefs.getFloat("budget_eur", 850.0f).toDouble(),
            tripDays = prefs.getInt("trip_days", 35),
            cashThb = prefs.getFloat("cash_thb", 0.0f).toDouble(),
            cashVnd = prefs.getFloat("cash_vnd", 0.0f).toDouble(),
            expenses = expenses,
            emergency = emergency
        )
    }

    fun save(state: AppStateData) {
        val arr = JSONArray()
        state.expenses.forEach { e ->
            arr.put(
                JSONObject().apply {
                    put("id", e.id)
                    put("country", e.country.name)
                    put("localAmount", e.localAmount)
                    put("eurAmount", e.eurAmount)
                    put("category", e.category.name)
                    put("paymentMethod", e.paymentMethod.name)
                    put("note", e.note)
                    put("timestampMillis", e.timestampMillis)
                }
            )
        }

        prefs.edit()
            .putFloat("thb_rate", state.thbPerEur.toFloat())
            .putFloat("vnd_rate", state.vndPerEur.toFloat())
            .putString("rate_updated", state.rateUpdatedLabel)
            .putFloat("fx_markup", state.fxMarkupPercent.toFloat())
            .putFloat("budget_eur", state.tripBudgetEur.toFloat())
            .putInt("trip_days", state.tripDays)
            .putFloat("cash_thb", state.cashThb.toFloat())
            .putFloat("cash_vnd", state.cashVnd.toFloat())
            .putString("expenses_json", arr.toString())
            .putString("ins_provider", state.emergency.insuranceProvider)
            .putString("ins_policy", state.emergency.policyNumber)
            .putString("ins_phone", state.emergency.insurancePhone)
            .putString("hotel_name", state.emergency.hotelName)
            .putString("hotel_addr", state.emergency.hotelLocalAddress)
            .apply()
    }

    suspend fun fetchLiveRates(): Pair<Double, Double>? = withContext(Dispatchers.IO) {
        runCatching {
            val url = URL("https://open.er-api.com/v6/latest/EUR")
            val conn = (url.openConnection() as HttpURLConnection).apply {
                connectTimeout = 6000
                readTimeout = 6000
                requestMethod = "GET"
            }
            if (conn.responseCode == 200) {
                val body = conn.inputStream.bufferedReader().use { it.readText() }
                val json = JSONObject(body)
                val rates = json.getJSONObject("rates")
                val thb = rates.getDouble("THB")
                val vnd = rates.getDouble("VND")
                Pair(thb, vnd)
            } else {
                null
            }
        }.getOrNull()
    }

    fun formatNowLabel(): String {
        val fmt = SimpleDateFormat("MMM d, HH:mm", Locale.getDefault())
        return "Live • ${fmt.format(Date())}"
    }

    fun buildCsv(expenses: List<ExpenseItem>): String {
        val sb = StringBuilder()
        sb.appendLine("Date,Country,Category,Payment,LocalAmount,Currency,EurAmount,Note")
        val fmt = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)
        expenses.forEach { e ->
            val cleanNote = e.note.replace("\"", "\"\"")
            sb.appendLine(
                "${fmt.format(Date(e.timestampMillis))},${e.country.label},${e.category.label}," +
                    "${e.paymentMethod.label},${String.format(Locale.US, "%.2f", e.localAmount)}," +
                    "${e.country.code},${String.format(Locale.US, "%.2f", e.eurAmount)},\"$cleanNote\""
            )
        }
        return sb.toString()
    }
}

