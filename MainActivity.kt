package com.danayar.offline

import android.app.Activity
import android.os.Bundle
import android.graphics.Typeface
import android.view.Gravity
import android.widget.*
import android.graphics.Color

class MainActivity : Activity() {
    private lateinit var chat: LinearLayout
    private lateinit var input: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(18, 30, 48)
        window.navigationBarColor = Color.rgb(18, 30, 48)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18, 18, 18, 12)
            setBackgroundColor(Color.rgb(245, 247, 251))
        }
        val header = TextView(this).apply {
            text = "دانایار"
            textSize = 25f
            setTextColor(Color.rgb(20, 42, 70))
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setPadding(8, 10, 8, 4)
        }
        val subtitle = TextView(this).apply {
            text = "دستیار علمی فارسی • نسخه آزمایشی آفلاین"
            textSize = 13f
            gravity = Gravity.CENTER
            setTextColor(Color.DKGRAY)
            setPadding(8, 0, 8, 14)
        }
        chat = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(12, 12, 12, 12)
        }
        val scroll = ScrollView(this).apply {
            addView(chat)
            isFillViewport = true
        }
        val note = TextView(this).apply {
            text = "این نسخه آزمایشی هنوز مدل زبانی هوش مصنوعی ندارد. فعلاً محاسبات ساده و چند پاسخ آموزشی داخلی را بدون اینترنت انجام می‌دهد."
            textSize = 12f
            setTextColor(Color.rgb(110, 75, 20))
            setBackgroundColor(Color.rgb(255, 244, 220))
            setPadding(12, 10, 12, 10)
        }
        input = EditText(this).apply {
            hint = "سؤالت را بنویس…"
            textSize = 16f
            setSingleLine(false)
            minLines = 1
            maxLines = 3
            layoutDirection = android.view.View.LAYOUT_DIRECTION_RTL
        }
        val send = Button(this).apply {
            text = "ارسال"
            setOnClickListener { answer() }
        }
        val bottom = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            addView(input, LinearLayout.LayoutParams(0, -2, 1f))
            addView(send)
        }
        root.addView(header)
        root.addView(subtitle)
        root.addView(note)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f).apply {
            topMargin = 10
            bottomMargin = 8
        })
        root.addView(bottom)
        setContentView(root)
        addMessage("سلام! من دانایار هستم. یک سؤال ریاضی یا علمی بپرس.", false)
    }

    private fun answer() {
        val q = input.text.toString().trim()
        if (q.isEmpty()) return
        input.setText("")
        addMessage(q, true)
        val a = localAnswer(q)
        addMessage(a, false)
    }

    private fun localAnswer(q: String): String {
        val s = q.replace(" ", "").replace("×", "*").replace("÷", "/")
            .replace("−", "-").replace("٫", ".")
        val mathChars = s.isNotEmpty() && s.all { it.isDigit() || it in "+-*/()." }
        if (mathChars && s.any { it in "+-*/" }) {
            return try {
                val result = SimpleMath(s).parse()
                "نتیجه: $result\n\nاین محاسبه با موتور داخلی انجام شد."
            } catch (_: Exception) {
                "عبارت ریاضی قابل محاسبه نیست. از عدد و عملگرهای +، −، × و ÷ استفاده کن."
            }
        }
        val lower = q.lowercase()
        return when {
            lower.contains("سلام") -> "سلام! خوشحالم که اینجایی. سؤال علمی‌ات را بپرس."
            q.contains("سرعت") && q.contains("فرمول") -> "فرمول سرعت متوسط: سرعت = مسافت ÷ زمان"
            q.contains("چگالی") -> "چگالی برابر است با جرم تقسیم بر حجم: ρ = m ÷ V"
            q.contains("نیرو") && q.contains("فرمول") -> "طبق قانون دوم نیوتن: نیرو = جرم × شتاب (F = ma)"
            q.contains("آب") && (q.contains("فرمول") || q.contains("شیمی")) -> "فرمول شیمیایی آب H₂O است؛ هر مولکول آب از دو اتم هیدروژن و یک اتم اکسیژن تشکیل شده است."
            else -> "برای پاسخ کامل به این پرسش، مدل هوش مصنوعی آفلاین هنوز باید به برنامه اضافه شود. در این نسخه می‌توانم محاسبات ساده و چند موضوع پایه را پاسخ بدهم."
        }
    }

    private fun addMessage(text: String, user: Boolean) {
        val bubble = TextView(this).apply {
            this.text = text
            textSize = 15f
            setTextColor(if (user) Color.WHITE else Color.rgb(30, 42, 58))
            setBackgroundColor(if (user) Color.rgb(38, 104, 170) else Color.WHITE)
            setPadding(14, 11, 14, 11)
            layoutDirection = android.view.View.LAYOUT_DIRECTION_RTL
        }
        val params = LinearLayout.LayoutParams(
            (resources.displayMetrics.widthPixels * 0.84).toInt(), -2
        ).apply {
            gravity = if (user) Gravity.END else Gravity.START
            bottomMargin = 9
        }
        chat.addView(bubble, params)
    }

    private class SimpleMath(private val input: String) {
        private var pos = 0
        fun parse(): Double {
            val value = expression()
            if (pos != input.length || !value.isFinite()) throw IllegalArgumentException()
            return value
        }
        private fun expression(): Double {
            var v = term()
            while (pos < input.length) {
                when (input[pos]) {
                    '+' -> { pos++; v += term() }
                    '-' -> { pos++; v -= term() }
                    else -> return v
                }
            }
            return v
        }
        private fun term(): Double {
            var v = factor()
            while (pos < input.length) {
                when (input[pos]) {
                    '*' -> { pos++; v *= factor() }
                    '/' -> { pos++; val d = factor(); if (d == 0.0) throw ArithmeticException(); v /= d }
                    else -> return v
                }
            }
            return v
        }
        private fun factor(): Double {
            if (pos >= input.length) throw IllegalArgumentException()
            if (input[pos] == '+') { pos++; return factor() }
            if (input[pos] == '-') { pos++; return -factor() }
            if (input[pos] == '(') {
                pos++
                val v = expression()
                if (pos >= input.length || input[pos] != ')') throw IllegalArgumentException()
                pos++
                return v
            }
            val start = pos
            while (pos < input.length && (input[pos].isDigit() || input[pos] == '.')) pos++
            if (start == pos) throw IllegalArgumentException()
            return input.substring(start, pos).toDouble()
        }
    }
}
