package com.aksell.jibman

import android.app.Activity
import android.app.AlertDialog
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import java.util.Calendar

class MainActivity : Activity() {

    private lateinit var items: MutableList<Item>
    private lateinit var content: LinearLayout
    private lateinit var navRow: LinearLayout
    private var screen = "today" // today, tx, report, more
    private var hubTab = Kind.INSTALLMENT

    companion object {
        val BLUE = Color.parseColor("#1E63E9")
        val DARK_BLUE = Color.parseColor("#123A8F")
        val BG = Color.parseColor("#EEF3FE")
        val CARD = Color.WHITE
        val TEXT = Color.parseColor("#14213D")
        val MUTED = Color.parseColor("#7A8699")
        val LIGHT_BLUE = Color.parseColor("#E4EDFE")
        val AMBER_BG = Color.parseColor("#FFF3D6")
        val AMBER = Color.parseColor("#C47F00")
        val GREEN = Color.parseColor("#159947")
        val RED = Color.parseColor("#D64545")
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        items = Store.load(this)
        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.layoutDirection = View.LAYOUT_DIRECTION_RTL
        root.setBackgroundColor(BG)
        root.addView(header())
        val scroll = ScrollView(this)
        scroll.layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
        )
        content = LinearLayout(this)
        content.orientation = LinearLayout.VERTICAL
        content.setPadding(dp(16), dp(14), dp(16), dp(20))
        scroll.addView(content)
        root.addView(scroll)
        navRow = LinearLayout(this)
        navRow.orientation = LinearLayout.HORIZONTAL
        navRow.layoutDirection = View.LAYOUT_DIRECTION_RTL
        navRow.setBackgroundColor(Color.WHITE)
        navRow.setPadding(dp(6), dp(6), dp(6), dp(8))
        root.addView(navRow)
        setContentView(root)
        render()
    }

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()

    private fun save() = Store.save(this, items)

    // ---------- view helpers ----------

    private fun tv(text: String, size: Float = 15f, color: Int = TEXT, bold: Boolean = false): TextView {
        val t = TextView(this)
        t.text = text
        t.textSize = size
        t.setTextColor(color)
        if (bold) t.typeface = Typeface.DEFAULT_BOLD
        return t
    }

    private fun rounded(color: Int, radius: Int = 18): GradientDrawable {
        val g = GradientDrawable()
        g.setColor(color)
        g.cornerRadius = dp(radius).toFloat()
        return g
    }

    private fun card(): LinearLayout {
        val c = LinearLayout(this)
        c.orientation = LinearLayout.VERTICAL
        c.background = rounded(CARD, 20)
        c.setPadding(dp(16), dp(14), dp(16), dp(14))
        c.elevation = dp(2).toFloat()
        val lp = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        )
        lp.bottomMargin = dp(12)
        c.layoutParams = lp
        return c
    }

    private fun row(): LinearLayout {
        val r = LinearLayout(this)
        r.orientation = LinearLayout.HORIZONTAL
        r.layoutDirection = View.LAYOUT_DIRECTION_RTL
        r.gravity = Gravity.CENTER_VERTICAL
        r.layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        )
        return r
    }

    private fun spacer(w: Int = 0, h: Int = 0): View {
        val v = View(this)
        v.layoutParams = LinearLayout.LayoutParams(dp(w), dp(h))
        return v
    }

    private fun weightSpacer(): View {
        val v = View(this)
        v.layoutParams = LinearLayout.LayoutParams(0, 1, 1f)
        return v
    }

    private fun chip(text: String, bg: Int, fg: Int): TextView {
        val t = tv(text, 13f, fg, true)
        t.background = rounded(bg, 14)
        t.setPadding(dp(12), dp(5), dp(12), dp(5))
        return t
    }

    private fun iconBox(emoji: String, bg: Int = LIGHT_BLUE): TextView {
        val t = tv(emoji, 20f)
        t.gravity = Gravity.CENTER
        t.background = rounded(bg, 14)
        t.layoutParams = LinearLayout.LayoutParams(dp(48), dp(48))
        return t
    }

    private fun actionBtn(text: String, bg: Int, fg: Int, onClick: () -> Unit): TextView {
        val t = tv(text, 14f, fg, true)
        t.gravity = Gravity.CENTER
        t.background = rounded(bg, 14)
        t.setPadding(dp(14), dp(10), dp(14), dp(10))
        t.setOnClickListener { onClick() }
        return t
    }

    private fun header(): LinearLayout {
        val h = LinearLayout(this)
        h.orientation = LinearLayout.HORIZONTAL
        h.layoutDirection = View.LAYOUT_DIRECTION_RTL
        h.gravity = Gravity.CENTER_VERTICAL
        h.setBackgroundColor(BLUE)
        h.setPadding(dp(18), dp(16), dp(18), dp(16))
        h.addView(tv("جیب من", 20f, Color.WHITE, true))
        h.addView(weightSpacer())
        val menu = tv("⋮", 22f, Color.WHITE, true)
        menu.setPadding(dp(10), 0, dp(10), 0)
        menu.setOnClickListener { showAddMenu() }
        h.addView(menu)
        return h
    }

    // ---------- navigation ----------

    private fun render() {
        content.removeAllViews()
        when (screen) {
            "today" -> renderToday()
            "tx" -> renderTransactions()
            "report" -> renderReport()
            else -> renderMore()
        }
        renderNav()
    }

    private fun navItem(icon: String, label: String, key: String): LinearLayout {
        val box = LinearLayout(this)
        box.orientation = LinearLayout.VERTICAL
        box.gravity = Gravity.CENTER
        box.layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        box.setPadding(0, dp(6), 0, dp(4))
        val active = screen == key
        if (active) box.background = rounded(LIGHT_BLUE, 16)
        val color = if (active) BLUE else MUTED
        val i = tv(icon, 20f, color)
        i.gravity = Gravity.CENTER
        val l = tv(label, 12f, color, active)
        l.gravity = Gravity.CENTER
        box.addView(i)
        box.addView(l)
        box.setOnClickListener { screen = key; render() }
        return box
    }

    private fun renderNav() {
        navRow.removeAllViews()
        navRow.addView(navItem("☀", "امروز", "today"))
        navRow.addView(navItem("▤", "تراکنش‌ها", "tx"))
        val plusBox = LinearLayout(this)
        plusBox.gravity = Gravity.CENTER
        plusBox.layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        val plus = tv("+", 30f, Color.WHITE, true)
        plus.gravity = Gravity.CENTER
        plus.background = rounded(BLUE, 18)
        plus.layoutParams = LinearLayout.LayoutParams(dp(58), dp(58))
        plus.elevation = dp(4).toFloat()
        plus.setOnClickListener { showAddMenu() }
        plusBox.addView(plus)
        navRow.addView(plusBox)
        navRow.addView(navItem("▥", "گزارش", "report"))
        navRow.addView(navItem("⊞", "بیشتر", "more"))
    }

    // ---------- shared pieces ----------

    private fun sectionHeader(title: String, onAll: (() -> Unit)? = null) {
        val r = row()
        val bar = View(this)
        bar.background = rounded(BLUE, 3)
        bar.layoutParams = LinearLayout.LayoutParams(dp(4), dp(22))
        r.addView(bar)
        r.addView(spacer(8, 0))
        r.addView(tv(title, 18f, TEXT, true))
        r.addView(weightSpacer())
        if (onAll != null) {
            val all = tv("همه ‹", 13f, BLUE, true)
            all.setOnClickListener { onAll() }
            r.addView(all)
        }
        val lp = r.layoutParams as LinearLayout.LayoutParams
        lp.bottomMargin = dp(10)
        lp.topMargin = dp(6)
        content.addView(r)
    }

    private fun emptyCard(text: String) {
        val c = card()
        val t = tv(text, 14f, MUTED)
        t.gravity = Gravity.CENTER
        c.addView(t)
        content.addView(c)
    }

    private fun kindEmoji(kind: Kind): String = when (kind) {
        Kind.DEBT -> "🤝"
        Kind.RECEIVABLE -> "📥"
        Kind.INSTALLMENT -> "💳"
        Kind.LOAN -> "🏦"
        Kind.INCOME -> "⬆"
        Kind.EXPENSE -> "⬇"
    }

    private fun kindName(kind: Kind): String = when (kind) {
        Kind.DEBT -> "بدهی"
        Kind.RECEIVABLE -> "طلب"
        Kind.INSTALLMENT -> "قسط"
        Kind.LOAN -> "وام"
        Kind.INCOME -> "درآمد"
        Kind.EXPENSE -> "هزینه"
    }

    private fun simpleCard(item: Item, amountBg: Int = LIGHT_BLUE, amountFg: Int = BLUE) {
        val c = card()
        val r = row()
        r.addView(iconBox(kindEmoji(item.kind), if (amountBg == AMBER_BG) AMBER_BG else LIGHT_BLUE))
        r.addView(spacer(12, 0))
        val mid = LinearLayout(this)
        mid.orientation = LinearLayout.VERTICAL
        mid.layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        mid.addView(tv(item.title, 16f, TEXT, true))
        val sub = row()
        sub.addView(chip("یادآوری 🔔", LIGHT_BLUE, BLUE))
        sub.addView(spacer(8, 0))
        sub.addView(tv(Fa.dueText(item.dueMillis), 13f, MUTED))
        mid.addView(sub)
        r.addView(mid)
        r.addView(chip(Fa.short(item.amount), amountBg, amountFg))
        c.addView(r)
        c.setOnClickListener { showEditDialog(item) }
        content.addView(c)
    }

    // ---------- today ----------

    private fun renderToday() {
        val debts = items.filter { it.kind == Kind.DEBT }.sortedBy { it.dueMillis }
        sectionHeader("بدهی‌ها") { hubTab = Kind.DEBT; screen = "more"; render() }
        if (debts.isEmpty()) emptyCard("بدهی نداری 🎉")
        debts.take(3).forEach { simpleCard(it) }

        val recs = items.filter { it.kind == Kind.RECEIVABLE }.sortedBy { it.dueMillis }
        sectionHeader("طلب‌ها") { hubTab = Kind.RECEIVABLE; screen = "more"; render() }
        if (recs.isEmpty()) emptyCard("طلبی نداری")
        recs.take(3).forEach { simpleCard(it) }

        sectionHeader("یادت نره هااا")
        val reminders = items.filter {
            (it.kind == Kind.INSTALLMENT || it.kind == Kind.LOAN || it.kind == Kind.DEBT) && !it.isDone()
        }.sortedBy { it.dueMillis }
        if (reminders.isEmpty()) {
            emptyCard("سررسیدی نزدیکت نیست 🎉")
        } else {
            val c = card()
            reminders.take(6).forEachIndexed { idx, item ->
                if (idx > 0) {
                    val div = View(this)
                    div.setBackgroundColor(Color.parseColor("#E8EDF5"))
                    div.layoutParams = LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, dp(1)
                    ).apply { topMargin = dp(10); bottomMargin = dp(10) }
                    c.addView(div)
                }
                val r = row()
                r.addView(iconBox(kindEmoji(item.kind), AMBER_BG))
                r.addView(spacer(12, 0))
                val mid = LinearLayout(this)
                mid.orientation = LinearLayout.VERTICAL
                mid.layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                val title = if (item.kind == Kind.INSTALLMENT) "قسط " + item.title else item.title
                mid.addView(tv(title, 16f, TEXT, true))
                mid.addView(tv(Fa.dueText(item.dueMillis), 13f, MUTED))
                r.addView(mid)
                r.addView(chip(Fa.short(item.amount), AMBER_BG, AMBER))
                r.setOnClickListener { showEditDialog(item) }
                c.addView(r)
            }
            content.addView(c)
        }
    }

    // ---------- more / finance hub (screenshot 2) ----------

    private fun totalRemaining(): Long = items.filter {
        it.kind == Kind.INSTALLMENT || it.kind == Kind.LOAN || it.kind == Kind.DEBT
    }.sumOf { it.remainingAmount() }

    private fun renderMore() {
        val instMonthly = items.filter { it.kind == Kind.INSTALLMENT && !it.isDone() }.sumOf { it.amount }
        val loanMonthly = items.filter { it.kind == Kind.LOAN && !it.isDone() }.sumOf { it.amount }
        val recTotal = items.filter { it.kind == Kind.RECEIVABLE }.sumOf { it.amount }

        val summary = LinearLayout(this)
        summary.orientation = LinearLayout.VERTICAL
        val grad = GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            intArrayOf(DARK_BLUE, BLUE)
        )
        grad.cornerRadius = dp(24).toFloat()
        summary.background = grad
        summary.setPadding(dp(18), dp(18), dp(18), dp(18))
        summary.elevation = dp(3).toFloat()
        summary.layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply { bottomMargin = dp(14) }

        summary.addView(tv("مانده‌ی اقساط، وام‌ها و بدهی‌ها", 14f, Color.parseColor("#C9D9FB")))
        val totalRow = row()
        totalRow.addView(tv(Fa.num(totalRemaining()), 28f, Color.WHITE, true))
        totalRow.addView(spacer(8, 0))
        totalRow.addView(tv("تومان", 15f, Color.WHITE))
        summary.addView(totalRow)
        summary.addView(spacer(0, 14))

        val boxes = row()
        fun statBox(label: String, value: Long): LinearLayout {
            val b = LinearLayout(this)
            b.orientation = LinearLayout.VERTICAL
            b.background = rounded(Color.parseColor("#2A55B8"), 16)
            b.setPadding(dp(12), dp(12), dp(12), dp(12))
            b.layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            b.addView(tv(label, 12f, Color.parseColor("#C9D9FB")))
            b.addView(spacer(0, 8))
            b.addView(tv(Fa.short(value), 16f, Color.WHITE, true))
            return b
        }
        boxes.addView(statBox("پرداخت ماهانه اقساط دیجی", instMonthly))
        boxes.addView(spacer(8, 0))
        boxes.addView(statBox("پرداخت ماهانه وام بانکی", loanMonthly))
        boxes.addView(spacer(8, 0))
        boxes.addView(statBox("مجموع طلب‌ها", recTotal))
        summary.addView(boxes)

        val nearest = items.filter {
            (it.kind == Kind.INSTALLMENT || it.kind == Kind.LOAN || it.kind == Kind.DEBT) && !it.isDone()
        }.minByOrNull { it.dueMillis }
        if (nearest != null) {
            summary.addView(spacer(0, 14))
            val nr = row()
            nr.background = rounded(Color.WHITE, 16)
            nr.setPadding(dp(14), dp(12), dp(14), dp(12))
            nr.addView(tv("🔔", 20f))
            nr.addView(spacer(10, 0))
            val mid = LinearLayout(this)
            mid.orientation = LinearLayout.VERTICAL
            mid.layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            mid.addView(tv("نزدیک‌ترین سررسید", 12f, MUTED))
            val t = if (nearest.kind == Kind.INSTALLMENT) "قسط " + nearest.title else nearest.title
            mid.addView(tv(t, 16f, TEXT, true))
            nr.addView(mid)
            nr.addView(chip(Fa.dueText(nearest.dueMillis), AMBER_BG, AMBER))
            nr.addView(spacer(8, 0))
            nr.addView(tv(Fa.short(nearest.amount), 15f, TEXT, true))
            nr.setOnClickListener { showEditDialog(nearest) }
            summary.addView(nr)
        }
        content.addView(summary)

        // tabs
        val tabs = row()
        fun tab(kind: Kind, label: String) {
            val count = items.count { it.kind == kind }
            val active = hubTab == kind
            val t = tv(label + " " + Fa.num(count), 14f, if (active) BLUE else MUTED, active)
            t.gravity = Gravity.CENTER
            if (active) t.background = rounded(Color.WHITE, 14)
            t.setPadding(dp(6), dp(10), dp(6), dp(10))
            t.layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            t.setOnClickListener { hubTab = kind; render() }
            tabs.addView(t)
        }
        tab(Kind.INSTALLMENT, "اقساط")
        tab(Kind.LOAN, "وام‌ها")
        tab(Kind.DEBT, "بدهی‌ها")
        tab(Kind.RECEIVABLE, "طلب‌ها")
        content.addView(tabs)
        content.addView(spacer(0, 8))

        sectionHeader(when (hubTab) {
            Kind.INSTALLMENT -> "اقساط"
            Kind.LOAN -> "وام‌ها"
            Kind.DEBT -> "بدهی‌ها"
            else -> "طلب‌ها"
        })
        val list = items.filter { it.kind == hubTab }.sortedBy { it.dueMillis }
        if (list.isEmpty()) emptyCard("چیزی ثبت نشده. با دکمه + اضافه کن")
        for (item in list) {
            if (item.kind == Kind.INSTALLMENT || item.kind == Kind.LOAN) installmentCard(item)
            else simpleCard(item)
        }

        sectionHeader("تنظیمات")
        val setCard = card()
        val reset = tv("بازنشانی داده‌ها به نمونه عکس‌ها", 15f, RED)
        reset.setPadding(0, dp(8), 0, dp(8))
        reset.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("بازنشانی؟")
                .setMessage("همه داده‌های فعلی پاک و نمونه عکس‌ها برگردانده می‌شود.")
                .setPositiveButton("بله") { _, _ ->
                    items = Store.reset(this)
                    render()
                    toast("بازنشانی شد")
                }
                .setNegativeButton("نه", null)
                .show()
        }
        setCard.addView(reset)
        val about = tv("جیب من — نسخه ۰/۱/۰", 13f, MUTED)
        about.setPadding(0, dp(8), 0, dp(4))
        setCard.addView(about)
        content.addView(setCard)
    }

    private fun installmentCard(item: Item) {
        val c = card()
        val top = row()
        top.addView(iconBox(kindEmoji(item.kind)))
        top.addView(spacer(12, 0))
        val mid = LinearLayout(this)
        mid.orientation = LinearLayout.VERTICAL
        mid.layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        mid.addView(tv(item.title, 17f, TEXT, true))
        mid.addView(tv(
            Fa.short(item.amount) + " تومان · روز " + Fa.num(Fa.dayOfMonth(item.dueMillis)) + " هر ماه",
            13f, MUTED
        ))
        top.addView(mid)
        top.addView(chip(
            if (item.isDone()) "تمام شد ✓" else Fa.dueText(item.dueMillis),
            AMBER_BG, AMBER
        ))
        c.addView(top)
        c.addView(spacer(0, 12))

        // progress segments
        val segRow = row()
        val total = item.totalCount.coerceAtLeast(1)
        for (i in 0 until total) {
            val seg = View(this)
            val done = i < item.paidCount
            val current = i == item.paidCount
            seg.background = rounded(
                when { done -> BLUE; current -> Color.WHITE; else -> Color.parseColor("#DCE5F2") }, 6
            )
            if (current) {
                val g = seg.background as GradientDrawable
                g.setStroke(dp(2), BLUE)
            }
            seg.layoutParams = LinearLayout.LayoutParams(0, dp(8), 1f).apply {
                if (i > 0) marginStart = dp(5)
            }
            segRow.addView(seg)
        }
        c.addView(segRow)
        c.addView(spacer(0, 8))

        val info = row()
        info.addView(tv(
            "قسط " + Fa.num((item.paidCount + 1).coerceAtMost(total)) + " از " + Fa.num(total),
            13f, MUTED
        ))
        info.addView(weightSpacer())
        info.addView(tv("مانده " + Fa.short(item.remainingAmount()), 13f, MUTED))
        c.addView(info)
        c.addView(spacer(0, 12))

        val btns = row()
        val status = tv(
            if (item.isDone()) "همه پرداخت شده ✓" else "⏳ قسط این ماه\nپرداخت نشده",
            13f, AMBER, true
        )
        status.gravity = Gravity.CENTER
        status.background = rounded(AMBER_BG, 14)
        status.setPadding(dp(10), dp(8), dp(10), dp(8))
        status.layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.4f)
        btns.addView(status)
        btns.addView(spacer(8, 0))
        val pay = actionBtn("پرداخت شد ✓", BLUE, Color.WHITE) { markPaid(item) }
        pay.layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        btns.addView(pay)
        btns.addView(spacer(8, 0))
        val del = actionBtn("حذف", LIGHT_BLUE, MUTED) { confirmDelete(item) }
        btns.addView(del)
        c.addView(btns)
        c.setOnClickListener { showEditDialog(item) }
        content.addView(c)
    }

    private fun markPaid(item: Item) {
        if (item.isDone()) { toast("این مورد تمام شده"); return }
        item.paidCount += 1
        if (item.kind == Kind.LOAN && item.remaining > 0) {
            item.remaining = (item.remaining - item.amount).coerceAtLeast(0)
        }
        val cal = Calendar.getInstance()
        cal.timeInMillis = item.dueMillis
        cal.add(Calendar.MONTH, 1)
        item.dueMillis = cal.timeInMillis
        items.add(Item(
            id = System.currentTimeMillis(),
            kind = Kind.EXPENSE,
            title = "پرداخت " + kindName(item.kind) + " " + item.title,
            amount = item.amount,
            dueMillis = System.currentTimeMillis()
        ))
        save()
        render()
        toast("ثبت شد ✓")
    }

    private fun confirmDelete(item: Item) {
        AlertDialog.Builder(this)
            .setTitle("حذف شود؟")
            .setMessage("«" + item.title + "» حذف می‌شود.")
            .setPositiveButton("حذف") { _, _ ->
                items.remove(item)
                save()
                render()
                toast("حذف شد")
            }
            .setNegativeButton("نه", null)
            .show()
    }

    // ---------- transactions ----------

    private fun renderTransactions() {
        val txs = items.filter { it.kind == Kind.INCOME || it.kind == Kind.EXPENSE }
            .sortedByDescending { it.dueMillis }
        val income = txs.filter { it.kind == Kind.INCOME }.sumOf { it.amount }
        val expense = txs.filter { it.kind == Kind.EXPENSE }.sumOf { it.amount }

        val sum = card()
        val r = row()
        fun stat(label: String, value: Long, color: Int): LinearLayout {
            val b = LinearLayout(this)
            b.orientation = LinearLayout.VERTICAL
            b.layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            b.addView(tv(label, 13f, MUTED))
            b.addView(tv(Fa.short(value), 17f, color, true))
            return b
        }
        r.addView(stat("مجموع درآمد", income, GREEN))
        r.addView(stat("مجموع هزینه", expense, RED))
        r.addView(stat("مانده", income - expense, BLUE))
        sum.addView(r)
        content.addView(sum)

        sectionHeader("تراکنش‌ها")
        if (txs.isEmpty()) emptyCard("تراکنشی ثبت نشده. با دکمه + اضافه کن")
        for (item in txs) {
            val c = card()
            val rr = row()
            val isIncome = item.kind == Kind.INCOME
            rr.addView(iconBox(if (isIncome) "⬆" else "⬇",
                if (isIncome) Color.parseColor("#E2F5E9") else Color.parseColor("#FDE8E8")))
            rr.addView(spacer(12, 0))
            val mid = LinearLayout(this)
            mid.orientation = LinearLayout.VERTICAL
            mid.layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            mid.addView(tv(item.title, 16f, TEXT, true))
            mid.addView(tv(kindName(item.kind), 13f, MUTED))
            rr.addView(mid)
            rr.addView(tv(
                (if (isIncome) "+ " else "- ") + Fa.short(item.amount),
                15f, if (isIncome) GREEN else RED, true
            ))
            c.addView(rr)
            c.setOnClickListener { showEditDialog(item) }
            content.addView(c)
        }
    }

    // ---------- report ----------

    private fun renderReport() {
        sectionHeader("گزارش")
        val income = items.filter { it.kind == Kind.INCOME }.sumOf { it.amount }
        val expense = items.filter { it.kind == Kind.EXPENSE }.sumOf { it.amount }
        val instMonthly = items.filter { it.kind == Kind.INSTALLMENT && !it.isDone() }.sumOf { it.amount }
        val loanMonthly = items.filter { it.kind == Kind.LOAN && !it.isDone() }.sumOf { it.amount }
        val debtTotal = items.filter { it.kind == Kind.DEBT }.sumOf { it.amount }
        val recTotal = items.filter { it.kind == Kind.RECEIVABLE }.sumOf { it.amount }

        fun reportCard(title: String, rows: List<Pair<String, Long>>) {
            val c = card()
            c.addView(tv(title, 16f, TEXT, true))
            c.addView(spacer(0, 10))
            val max = rows.maxOfOrNull { it.second }?.coerceAtLeast(1) ?: 1
            for ((label, value) in rows) {
                val r = row()
                r.addView(tv(label, 14f, MUTED))
                r.addView(weightSpacer())
                r.addView(tv(Fa.short(value), 14f, TEXT, true))
                c.addView(r)
                val barBg = LinearLayout(this)
                barBg.orientation = LinearLayout.HORIZONTAL
                barBg.layoutDirection = View.LAYOUT_DIRECTION_RTL
                barBg.background = rounded(Color.parseColor("#E8EDF5"), 6)
                barBg.layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(8)
                ).apply { topMargin = dp(4); bottomMargin = dp(10) }
                val frac = (value.toFloat() / max.toFloat()).coerceIn(0.02f, 1f)
                val fill = View(this)
                fill.background = rounded(BLUE, 6)
                fill.layoutParams = LinearLayout.LayoutParams(0, dp(8), frac)
                val rest = View(this)
                rest.layoutParams = LinearLayout.LayoutParams(0, dp(8), 1f - frac)
                barBg.addView(fill)
                barBg.addView(rest)
                c.addView(barBg)
            }
            content.addView(c)
        }

        reportCard("درآمد و هزینه", listOf(
            "مجموع درآمد" to income,
            "مجموع هزینه" to expense,
            "مانده" to (income - expense).coerceAtLeast(0)
        ))
        reportCard("پرداخت ماهانه", listOf(
            "اقساط" to instMonthly,
            "وام بانکی" to loanMonthly,
            "مجموع ماهانه" to (instMonthly + loanMonthly)
        ))
        reportCard("بدهی و طلب", listOf(
            "مجموع بدهی‌ها" to debtTotal,
            "مجموع طلب‌ها" to recTotal,
            "مانده کل اقساط و وام و بدهی" to totalRemaining()
        ))
    }

    // ---------- add / edit ----------

    private fun toast(msg: String) = Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()

    private fun showAddMenu() {
        val options = arrayOf("قسط جدید", "وام جدید", "بدهی جدید", "طلب جدید", "درآمد", "هزینه")
        val kinds = arrayOf(
            Kind.INSTALLMENT, Kind.LOAN, Kind.DEBT, Kind.RECEIVABLE, Kind.INCOME, Kind.EXPENSE
        )
        AlertDialog.Builder(this)
            .setTitle("چی اضافه کنم؟")
            .setItems(options) { _, which -> showFormDialog(kinds[which], null) }
            .show()
    }

    private fun field(label: String, initial: String, numeric: Boolean): Pair<LinearLayout, EditText> {
        val box = LinearLayout(this)
        box.orientation = LinearLayout.VERTICAL
        box.setPadding(dp(20), dp(6), dp(20), 0)
        box.addView(tv(label, 13f, MUTED))
        val e = EditText(this)
        e.setText(initial)
        e.textSize = 16f
        if (numeric) e.inputType = InputType.TYPE_CLASS_NUMBER
        box.addView(e)
        return box to e
    }

    private fun showEditDialog(item: Item) = showFormDialog(item.kind, item)

    private fun showFormDialog(kind: Kind, existing: Item?) {
        val isInstallmentLike = kind == Kind.INSTALLMENT || kind == Kind.LOAN
        val isTx = kind == Kind.INCOME || kind == Kind.EXPENSE

        val form = LinearLayout(this)
        form.orientation = LinearLayout.VERTICAL
        form.layoutDirection = View.LAYOUT_DIRECTION_RTL

        val (titleBox, titleEt) = field("عنوان", existing?.title ?: "", false)
        form.addView(titleBox)
        val amountLabel = if (isInstallmentLike) "مبلغ هر قسط (تومان)" else "مبلغ (تومان)"
        val (amountBox, amountEt) = field(
            amountLabel, existing?.amount?.toString() ?: "", true
        )
        form.addView(amountBox)

        var totalEt: EditText? = null
        var paidEt: EditText? = null
        if (isInstallmentLike) {
            val (b1, e1) = field("تعداد کل اقساط", (existing?.totalCount ?: 12).toString(), true)
            form.addView(b1); totalEt = e1
            val (b2, e2) = field("تعداد پرداخت‌شده", (existing?.paidCount ?: 0).toString(), true)
            form.addView(b2); paidEt = e2
        }

        var daysEt: EditText? = null
        if (!isTx) {
            val days = existing?.let { Fa.daysUntil(it.dueMillis) } ?: 30
            val (b, e) = field("سررسید چند روز دیگر؟", days.toString(), true)
            form.addView(b); daysEt = e
        }

        val scroll = ScrollView(this)
        scroll.addView(form)

        val builder = AlertDialog.Builder(this)
            .setTitle((if (existing == null) "افزودن " else "ویرایش ") + kindName(kind))
            .setView(scroll)
            .setPositiveButton("ذخیره") { _, _ ->
                val title = titleEt.text.toString().trim()
                val amount = Fa.parseAmount(amountEt.text.toString())
                if (title.isEmpty() || amount <= 0) {
                    toast("عنوان و مبلغ رو درست وارد کن")
                    return@setPositiveButton
                }
                val dueMillis = if (isTx) {
                    existing?.dueMillis ?: System.currentTimeMillis()
                } else {
                    val days = daysEt?.text.toString().toIntOrNull() ?: 30
                    val cal = Calendar.getInstance()
                    cal.set(Calendar.HOUR_OF_DAY, 12)
                    cal.set(Calendar.MINUTE, 0)
                    cal.set(Calendar.SECOND, 0)
                    cal.add(Calendar.DAY_OF_YEAR, days)
                    cal.timeInMillis
                }
                if (existing == null) {
                    items.add(Item(
                        id = System.currentTimeMillis(),
                        kind = kind,
                        title = title,
                        amount = amount,
                        totalCount = totalEt?.text.toString().toIntOrNull() ?: 0,
                        paidCount = paidEt?.text.toString().toIntOrNull() ?: 0,
                        dueMillis = dueMillis
                    ))
                } else {
                    existing.title = title
                    existing.amount = amount
                    if (isInstallmentLike) {
                        existing.totalCount = totalEt?.text.toString().toIntOrNull() ?: existing.totalCount
                        existing.paidCount = paidEt?.text.toString().toIntOrNull() ?: existing.paidCount
                        if (existing.kind == Kind.LOAN) existing.remaining = 0
                    }
                    existing.dueMillis = dueMillis
                }
                save()
                render()
                toast("ذخیره شد ✓")
            }
            .setNegativeButton("لغو", null)
        if (existing != null) {
            builder.setNeutralButton("حذف") { _, _ -> confirmDelete(existing) }
        }
        builder.show()
    }
}
