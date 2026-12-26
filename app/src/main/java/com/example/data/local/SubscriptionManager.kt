package com.example.data.local

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.ceil

/**
 * Immutable Creator Paisa Ad-Free subscription pricing.
 * Prices are compile-time constants and cannot be modified by any user, admin, or remote payload.
 */
object CreatorPaisaPricing {
    const val MONTHLY_PRICE_INR: Int = 99
    const val MONTHLY_DURATION_DAYS: Int = 30
    const val YEARLY_PRICE_INR: Int = 499
    const val YEARLY_DURATION_DAYS: Int = 365
    const val YEARLY_SAVINGS_INR: Int = (MONTHLY_PRICE_INR * 12) - YEARLY_PRICE_INR
}

enum class SubscriptionPlan(
    val id: String,
    val title: String,
    val shortLabel: String,
    val priceInr: Int,
    val durationDays: Int,
    val billingCycleLabel: String,
    val isBestValue: Boolean = false
) {
    MONTHLY(
        id = "cp_monthly_99",
        title = "Monthly Ad-Free",
        shortLabel = "Monthly",
        priceInr = CreatorPaisaPricing.MONTHLY_PRICE_INR,
        durationDays = CreatorPaisaPricing.MONTHLY_DURATION_DAYS,
        billingCycleLabel = "1 month (30 days)"
    ),
    YEARLY(
        id = "cp_yearly_499",
        title = "Yearly Ad-Free",
        shortLabel = "Yearly",
        priceInr = CreatorPaisaPricing.YEARLY_PRICE_INR,
        durationDays = CreatorPaisaPricing.YEARLY_DURATION_DAYS,
        billingCycleLabel = "1 year (365 days)",
        isBestValue = true
    );

    companion object {
        fun fromId(id: String?): SubscriptionPlan? = entries.firstOrNull { it.id == id }
    }
}

data class SubscriptionState(
    val userId: String = "",
    val activePlan: SubscriptionPlan? = null,
    val purchasedAtMs: Long = 0L,
    val expiresAtMs: Long = 0L,
    val pricePaidInr: Int = 0
) {
    val isAdFreeActive: Boolean
        get() = activePlan != null && expiresAtMs > System.currentTimeMillis()

    val daysRemaining: Int
        get() {
            if (!isAdFreeActive) return 0
            val diffMs = (expiresAtMs - System.currentTimeMillis()).coerceAtLeast(0L)
            return ceil(diffMs / 86_400_000.0).toInt().coerceAtLeast(1)
        }

    val formattedExpiryDate: String
        get() {
            if (expiresAtMs <= 0L) return ""
            return SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(expiresAtMs))
        }
}

/**
 * Manages the user's ad-free Creator Paisa subscription with strictly locked prices:
 * ₹99 for 1 month (30 days) and ₹499 for 1 year (365 days).
 * No API or control exists to modify these prices.
 */
object SubscriptionManager {
    private const val PREFS_NAME = "cp_subscription_locked_v1"
    private const val KEY_PREFIX = "sub_"
    private const val DAY_MS = 86_400_000L

    private var prefs: SharedPreferences? = null
    private var currentUserId: String = ""

    private val _state = MutableStateFlow(SubscriptionState())
    val state: StateFlow<SubscriptionState> = _state.asStateFlow()

    fun init(context: Context, userId: String = "") {
        if (prefs == null) {
            prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        }
        val resolvedUser = userId.ifBlank { currentUserId }
        if (resolvedUser.isNotBlank()) {
            currentUserId = resolvedUser
            loadForUser(resolvedUser)
        }
    }

    fun setActiveUser(userId: String) {
        if (userId.isBlank() || userId == currentUserId) return
        currentUserId = userId
        loadForUser(userId)
    }

    fun isAdFreeNow(): Boolean = _state.value.isAdFreeActive

    /**
     * Activates (or extends) the selected locked-price plan for the given user.
     * Price is always pulled from the immutable [SubscriptionPlan] constant.
     */
    fun activatePlan(userId: String, plan: SubscriptionPlan): SubscriptionState {
        val targetUser = userId.ifBlank { currentUserId.ifBlank { "default_user" } }
        currentUserId = targetUser
        val now = System.currentTimeMillis()
        val existing = readFromPrefs(targetUser)
        val baseTime = if (existing.isAdFreeActive && existing.expiresAtMs > now) {
            existing.expiresAtMs
        } else {
            now
        }
        val next = SubscriptionState(
            userId = targetUser,
            activePlan = plan,
            purchasedAtMs = now,
            expiresAtMs = baseTime + (plan.durationDays * DAY_MS),
            pricePaidInr = plan.priceInr
        )
        persist(next)
        _state.value = next
        return next
    }

    fun resetForTests() {
        prefs?.edit()?.clear()?.commit()
        prefs = null
        currentUserId = ""
        _state.value = SubscriptionState()
    }

    private fun loadForUser(userId: String) {
        val loaded = readFromPrefs(userId)
        _state.value = loaded
    }

    private fun readFromPrefs(userId: String): SubscriptionState {
        val raw = prefs?.getString("$KEY_PREFIX$userId", null) ?: return SubscriptionState(userId = userId)
        return runCatching {
            val obj = JSONObject(raw)
            val plan = SubscriptionPlan.fromId(obj.optString("planId")) ?: return SubscriptionState(userId = userId)
            val purchasedAt = obj.optLong("purchasedAtMs", 0L)
            val expiresAt = obj.optLong("expiresAtMs", 0L)
            // Always enforce immutable locked price regardless of any stored value
            val maxAllowedExpiry = purchasedAt + (365L * 3L * DAY_MS)
            val safeExpiry = if (purchasedAt > 0L && expiresAt <= maxAllowedExpiry) expiresAt else 0L
            SubscriptionState(
                userId = userId,
                activePlan = if (safeExpiry > System.currentTimeMillis()) plan else null,
                purchasedAtMs = purchasedAt,
                expiresAtMs = safeExpiry,
                pricePaidInr = plan.priceInr
            )
        }.getOrDefault(SubscriptionState(userId = userId))
    }

    private fun persist(state: SubscriptionState) {
        val plan = state.activePlan ?: return
        val obj = JSONObject().apply {
            put("planId", plan.id)
            put("purchasedAtMs", state.purchasedAtMs)
            put("expiresAtMs", state.expiresAtMs)
            put("lockedPriceInr", plan.priceInr)
        }
        prefs?.edit()?.putString("$KEY_PREFIX${state.userId}", obj.toString())?.apply()
    }
}
