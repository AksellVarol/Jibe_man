package com.aksell.jibman

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar

enum class Kind { DEBT, RECEIVABLE, INSTALLMENT, LOAN, INCOME, EXPENSE }

data class Item(
    var id: Long,
    var kind: Kind,
    var title: String,
    /** DEBT/RECEIVABLE/INCOME/EXPENSE: amount. INSTALLMENT/LOAN: monthly amount. */
    var amount: Long,
    /** INSTALLMENT/LOAN: total count. */
    var totalCount: Int = 0,
    /** INSTALLMENT/LOAN: paid count. */
    var paidCount: Int = 0,
    /** LOAN: remaining balance (0 = compute from counts). */
    var remaining: Long = 0,
    /** Due date / next due date / transaction date, epoch millis. */
    var dueMillis: Long = System.currentTimeMillis(),
    var note: String = ""
) {
    fun remainingAmount(): Long = when (kind) {
        Kind.INSTALLMENT -> amount * (totalCount - paidCount).coerceAtLeast(0)
        Kind.LOAN -> if (remaining > 0) remaining else amount * (totalCount - paidCount).coerceAtLeast(0)
        else -> amount
    }
    fun isDone(): Boolean =
        (kind == Kind.INSTALLMENT || kind == Kind.LOAN) && paidCount >= totalCount
}

object Store {
    private const val PREFS = "jibman"
    private const val KEY = "items_json"
    private const val KEY_SEEDED = "seeded"

    fun load(ctx: Context): MutableList<Item> {
        val prefs = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY, null)
        if (raw == null) {
            val seed = seedData()
            save(ctx, seed)
            prefs.edit().putBoolean(KEY_SEEDED, true).apply()
            return seed
        }
        val list = mutableListOf<Item>()
        try {
            val arr = JSONArray(raw)
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                list.add(
                    Item(
                        id = o.optLong("id"),
                        kind = Kind.valueOf(o.optString("kind", "EXPENSE")),
                        title = o.optString("title"),
                        amount = o.optLong("amount"),
                        totalCount = o.optInt("totalCount"),
                        paidCount = o.optInt("paidCount"),
                        remaining = o.optLong("remaining"),
                        dueMillis = o.optLong("dueMillis", System.currentTimeMillis()),
                        note = o.optString("note")
                    )
                )
            }
        } catch (e: Exception) {
            // corrupted data: start empty rather than crash
        }
        return list
    }

    fun save(ctx: Context, items: List<Item>) {
        val arr = JSONArray()
        for (it in items) {
            val o = JSONObject()
            o.put("id", it.id)
            o.put("kind", it.kind.name)
            o.put("title", it.title)
            o.put("amount", it.amount)
            o.put("totalCount", it.totalCount)
            o.put("paidCount", it.paidCount)
            o.put("remaining", it.remaining)
            o.put("dueMillis", it.dueMillis)
            o.put("note", it.note)
            arr.put(o)
        }
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(KEY, arr.toString()).apply()
    }

    fun reset(ctx: Context): MutableList<Item> {
        val seed = seedData()
        save(ctx, seed)
        return seed
    }

    private fun daysFromNow(days: Int): Long {
        val c = Calendar.getInstance()
        c.set(Calendar.HOUR_OF_DAY, 12)
        c.set(Calendar.MINUTE, 0)
        c.set(Calendar.SECOND, 0)
        c.set(Calendar.MILLISECOND, 0)
        c.add(Calendar.DAY_OF_YEAR, days)
        return c.timeInMillis
    }

    /** Sample data exactly as in Akxell's screenshots. */
    fun seedData(): MutableList<Item> {
        var id = 1L
        fun next() = id++
        return mutableListOf(
            Item(next(), Kind.DEBT, "بیبب", 555_600, dueMillis = daysFromNow(5)),
            Item(next(), Kind.RECEIVABLE, "علیرضا", 580_000, dueMillis = daysFromNow(30)),
            Item(next(), Kind.INSTALLMENT, "پاوربانک", 500_000, totalCount = 6, paidCount = 0, dueMillis = daysFromNow(1)),
            Item(next(), Kind.INSTALLMENT, "طلا", 2_000_000, totalCount = 6, paidCount = 0, dueMillis = daysFromNow(2)),
            Item(next(), Kind.INSTALLMENT, "ربع", 500_000, totalCount = 6, paidCount = 0, dueMillis = daysFromNow(3)),
            Item(next(), Kind.INSTALLMENT, "دیجی‌کالا", 1_900_000, totalCount = 10, paidCount = 9, dueMillis = daysFromNow(20)),
            // Remaining tuned so the summary total matches the screenshot: ۲۶۰٬۷۴۵٬۵۵۵ تومان
            Item(next(), Kind.LOAN, "وام بانکی", 10_000_000, totalCount = 25, paidCount = 1, remaining = 240_289_955, dueMillis = daysFromNow(12)),
            Item(next(), Kind.EXPENSE, "خرید روزانه", 350_000, dueMillis = daysFromNow(0)),
            Item(next(), Kind.INCOME, "حقوق", 25_000_000, dueMillis = daysFromNow(-2))
        )
    }
}
