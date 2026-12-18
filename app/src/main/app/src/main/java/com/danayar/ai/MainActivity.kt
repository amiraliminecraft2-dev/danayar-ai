package com.danayar.ai

import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.widget.*

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.setPadding(24, 24, 24, 24)
        layout.layoutDirection = LinearLayout.RTL

        val title = TextView(this)
        title.text = "دانایار AI"
        title.textSize = 28f
        title.gravity = Gravity.CENTER

        val result = TextView(this)
        result.text = "سلام! من دانایار هستم. سوال درسی‌ات را بپرس."
        result.textSize = 18f

        val input = EditText(this)
        input.hint = "سوالت را بنویس"

        val button = Button(this)
        button.text = "پاسخ"

        button.setOnClickListener {
            val q = input.text.toString()
            result.text = answer(q)
        }

        layout.addView(title)
        layout.addView(result)
        layout.addView(input)
        layout.addView(button)

        setContentView(layout)
    }

    private fun answer(q: String): String {
        return when {
            q.contains("فتوسنتز") ->
                "فتوسنتز فرایندی است که گیاه با نور خورشید غذا می‌سازد."

            q.contains("اتم") ->
                "اتم کوچک‌ترین واحد سازنده یک عنصر است."

            q.contains("نیرو") ->
                "نیرو می‌تواند حرکت یا شکل اجسام را تغییر دهد."

            else ->
                "این نسخه آزمایشی دانایار است. هنوز هوش مصنوعی آفلاین به آن متصل نشده است."
        }
    }
}
