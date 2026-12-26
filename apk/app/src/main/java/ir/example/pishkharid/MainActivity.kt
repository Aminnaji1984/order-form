
package ir.example.pishkharid

import android.app.Activity
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.*
import android.graphics.pdf.PdfDocument
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.*
import org.json.JSONArray
import org.json.JSONObject
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity() {

    private val teal = Color.rgb(8, 126, 128)
    private val ink = Color.rgb(31, 48, 57)
    private val muted = Color.rgb(103, 119, 128)

    private val fields = linkedMapOf<String, EditText>()
    private val itemRows = mutableListOf<List<EditText>>()
    private val selectionChecks = linkedMapOf<String, MutableList<CheckBox>>()

    private lateinit var root: LinearLayout

    private val prefs by lazy {
        getSharedPreferences("offline_form", MODE_PRIVATE)
    }

    private val createPdfCode = 4021

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = Color.rgb(245, 247, 248)
        window.navigationBarColor = Color.rgb(245, 247, 248)

        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or
            View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR

        buildScreen()
        loadForm()
    }

    private fun dp(v: Int): Int {
        return (v * resources.displayMetrics.density).toInt()
    }

    private fun label(text: String): TextView {
        return TextView(this).apply {
            this.text = text
            textSize = 13f
            setTextColor(muted)
            gravity = Gravity.RIGHT
            typeface = Typeface.create(
                "sans-serif-medium",
                Typeface.NORMAL
            )
        }
    }

    private fun edit(
        hint: String,
        key: String? = null,
        single: Boolean = true
    ): EditText {

        val e = EditText(this).apply {
            this.hint = hint
            textSize = 14f
            setTextColor(ink)
            setHintTextColor(Color.LTGRAY)

            gravity = Gravity.RIGHT or Gravity.CENTER_VERTICAL

            textDirection = View.TEXT_DIRECTION_FIRST_STRONG_RTL

            setPadding(
                dp(12),
                dp(8),
                dp(12),
                dp(8)
            )

            background = android.graphics.drawable.GradientDrawable().apply {
                setColor(Color.WHITE)
                cornerRadius = dp(10).toFloat()
                setStroke(
                    dp(1),
                    Color.rgb(222, 230, 232)
                )
            }

            if (!single) {
                minLines = 2
            }
        }

        if (key != null) {
            fields[key] = e
        }

        return e
    }

    private fun buildScreen() {

        val scroll = ScrollView(this).apply {
            isFillViewport = true
        }

        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL

            setPadding(
                dp(16),
                dp(14),
                dp(16),
                dp(28)
            )

            layoutDirection = View.LAYOUT_DIRECTION_RTL
        }

        scroll.addView(root)
        setContentView(scroll)

        val top = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val titleBox = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL

            layoutParams = LinearLayout.LayoutParams(
                0,
                -2,
                1f
            )
        }

        titleBox.addView(TextView(this).apply {
            text = "پیش‌خرید و طعم‌میزبان"
            textSize = 22f
            setTextColor(ink)

            typeface = Typeface.create(
                "sans-serif",
                Typeface.BOLD
            )
        })

        titleBox.addView(TextView(this).apply {
            text = "فرم درخواست کالا"
            textSize = 13f
            setTextColor(muted)
        })

        val mark = TextView(this).apply {
            text = "ط"
            textSize = 24f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)

            background = android.graphics.drawable.GradientDrawable().apply {
                setColor(teal)
                shape = android.graphics.drawable.GradientDrawable.OVAL
            }

            layoutParams = LinearLayout.LayoutParams(
                dp(52),
                dp(52)
            )
        }

        top.addView(titleBox)
        top.addView(mark)
        root.addView(top)

        space(root, 14)

        section("اطلاعات درخواست")

        field("تاریخ", "date", "مثلاً ۱۴۰۵/۰۱/۱۵")
        field("نام شرکت", "company", "نام شرکت یا مجموعه")

        selectionGroup(
            "نام بازاریاب",
            "marketer",
            listOf(
                "دنیا الله وردی",
                "سمیرا فخاریان",
                "الهه آجورلو",
                "ابراهیم پژمان",
                "مسعود عبدالهی",
                "حمزه نوروزی",
                "احسان عابدینی"
            )
        )

        selectionGroup(
            "تأیید کننده",
            "approver",
            listOf(
                "محمدرضا حضرتی",
                "پیمان شهماری"
            )
        )

        field("آدرس", "address", "نشانی کامل")
        field("تلفن", "phone", "شماره تماس")

        space(root, 14)

        section("فهرست کالاها")

        root.addView(TextView(this).apply {
            text = "برای هر کالا، نام، تعداد، قیمت پیشنهادی و توضیحات را وارد کنید."
            textSize = 12f
            setTextColor(muted)
            gravity = Gravity.RIGHT
        })

        space(root, 8)

        for (i in 1..15) {
            addItemCard(i)
        }

        space(root, 12)

        section("توضیحات و شرایط")

        field(
            "شرایط تسویه",
            "payment",
            "شرایط پرداخت و تسویه",
            false
        )

        field(
            "توضیحات تکمیلی",
            "notes",
            "توضیحات دیگر",
            false
        )

        space(root, 14)

        section("تأیید و امضا")

        field(
            "نام و امضای بازاریاب",
            "sign_marketer",
            "نام / محل امضا"
        )

        field(
            "نام و امضای مدیر فروش",
            "sign_manager",
            "نام / محل امضا"
        )

        space(root, 16)

        val save = actionButton(
            "ذخیره اطلاعات",
            teal
        )

        root.addView(save)

        save.setOnClickListener {
            saveForm()
            toast("اطلاعات روی گوشی ذخیره شد.")
        }

        space(root, 8)

        val pdf = actionButton(
            "دریافت خروجی PDF",
            Color.rgb(36, 76, 91)
        )

        root.addView(pdf)

        pdf.setOnClickListener {

            saveForm()

            val intent = Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "application/pdf"

                putExtra(
                    Intent.EXTRA_TITLE,
                    "فرم-پیش-خرید.pdf"
                )
            }

            try {
                startActivityForResult(
                    intent,
                    createPdfCode
                )
            } catch (e: Exception) {
                toast("امکان ایجاد فایل وجود ندارد.")
            }
        }

        space(root, 10)

        root.addView(TextView(this).apply {
            text = "تمام اطلاعات به‌صورت محلی ذخیره می‌شوند؛ این برنامه برای کارکردن به اینترنت نیاز ندارد."
            textSize = 11f
            setTextColor(muted)
            gravity = Gravity.CENTER
        })
    }

    private fun space(
        parent: LinearLayout,
        h: Int
    ) {
        parent.addView(
            View(this),
            LinearLayout.LayoutParams(
                1,
                dp(h)
            )
        )
    }

    private fun section(t: String) {

        val row = LinearLayout(this).apply {
            gravity = Gravity.CENTER_VERTICAL
            orientation = LinearLayout.HORIZONTAL
        }

        val line = View(this).apply {
            setBackgroundColor(teal)

            layoutParams = LinearLayout.LayoutParams(
                dp(4),
                dp(22)
            )
        }

        val tx = TextView(this).apply {
            text = "  $t"
            textSize = 16f
            setTextColor(ink)

            typeface = Typeface.create(
                "sans-serif-medium",
                Typeface.BOLD
            )
        }

        row.addView(line)
        row.addView(tx)

        root.addView(row)

        space(root, 9)
    }

    private fun selectionGroup(
        title: String,
        key: String,
        options: List<String>
    ) {

        root.addView(label(title))

        val selectedValue = EditText(this)
        selectedValue.visibility = View.GONE

        fields[key] = selectedValue

        val group = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL

            setPadding(
                dp(10),
                dp(6),
                dp(10),
                dp(6)
            )

            background = android.graphics.drawable.GradientDrawable().apply {
                setColor(Color.WHITE)
                cornerRadius = dp(10).toFloat()

                setStroke(
                    dp(1),
                    Color.rgb(222, 230, 232)
                )
            }
        }

        val checks = mutableListOf<CheckBox>()

        options.forEach { option ->

            val cb = CheckBox(this).apply {

                text = option
                textSize = 14f
                setTextColor(ink)

                layoutDirection = View.LAYOUT_DIRECTION_RTL
                gravity = Gravity.RIGHT or Gravity.CENTER_VERTICAL

                buttonTintList = ColorStateList.valueOf(teal)
            }

            cb.setOnCheckedChangeListener { button, checked ->

                if (checked) {

                    checks
                        .filter { it !== button }
                        .forEach { it.isChecked = false }

                    selectedValue.setText(option)

                } else if (
                    selectedValue.text.toString() == option
                ) {

                    selectedValue.setText("")
                }
            }

            checks.add(cb)

            group.addView(
                cb,
                LinearLayout.LayoutParams(
                    -1,
                    dp(42)
                )
            )
        }

        selectionChecks[key] = checks

        root.addView(group)

        space(root, 9)
    }

    private fun field(
        title: String,
        key: String,
        hint: String,
        single: Boolean = true
    ) {

        root.addView(label(title))

        val e = edit(
            hint,
            key,
            single
        )

        root.addView(
            e,
            LinearLayout.LayoutParams(
                -1,
                if (single) dp(48) else dp(76)
            )
        )

        space(root, 9)
    }

    private fun addItemCard(index: Int) {

        val card = LinearLayout(this).apply {

            orientation = LinearLayout.VERTICAL

            setPadding(
                dp(12),
                dp(10),
                dp(12),
                dp(12)
            )

            background = android.graphics.drawable.GradientDrawable().apply {
                setColor(Color.WHITE)
                cornerRadius = dp(12).toFloat()

                setStroke(
                    dp(1),
                    Color.rgb(225, 232, 234)
                )
            }
        }

        val head = TextView(this).apply {
            text = "ردیف $index"
            textSize = 13f
            setTextColor(teal)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.RIGHT
        }

        card.addView(head)

        space(card, 6)

        val name = edit("نام کالا")
        val qty = edit("تعداد")
        val price = edit("قیمت پیشنهادی")
        val desc = edit("توضیحات کالا")

        card.addView(label("نام کالا"))

        card.addView(
            name,
            LinearLayout.LayoutParams(
                -1,
                dp(44)
            )
        )

        space(card, 6)

        val pair = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutDirection = View.LAYOUT_DIRECTION_RTL
        }

        pair.addView(
            qty,
            LinearLayout.LayoutParams(
                0,
                dp(44),
                0.8f
            )
        )

        pair.addView(
            View(this),
            LinearLayout.LayoutParams(
                dp(8),
                1
            )
        )

        pair.addView(
            price,
            LinearLayout.LayoutParams(
                0,
                dp(44),
                1.2f
            )
        )

        card.addView(pair)

        space(card, 6)

        card.addView(
            desc,
            LinearLayout.LayoutParams(
                -1,
                dp(44)
            )
        )

        root.addView(card)

        space(root, 8)

        itemRows.add(
            listOf(
                name,
                qty,
                price,
                desc
            )
        )
    }

    private fun actionButton(
        text: String,
        color: Int
    ): TextView {

        return TextView(this).apply {

            this.text = text
            textSize = 15f
            setTextColor(Color.WHITE)

            gravity = Gravity.CENTER

            typeface = Typeface.DEFAULT_BOLD

            setPadding(
                dp(12),
                dp(14),
                dp(12),
                dp(14)
            )

            background = android.graphics.drawable.GradientDrawable().apply {
                setColor(color)
                cornerRadius = dp(12).toFloat()
            }

            isClickable = true
            isFocusable = true
        }
    }

    private fun toast(s: String) {
        Toast.makeText(
            this,
            s,
            Toast.LENGTH_SHORT
        ).show()
    }

    private fun saveForm() {

        val obj = JSONObject()

        fields.forEach { (k, v) ->
            obj.put(k, v.text.toString())
        }

        val arr = JSONArray()

        itemRows.forEach { row ->

            val r = JSONArray()

            row.forEach {
                r.put(it.text.toString())
            }

            arr.put(r)
        }

        obj.put("items", arr)

        prefs.edit()
            .putString("form", obj.toString())
            .apply()
    }

    private fun loadForm() {

        val raw = prefs.getString(
            "form",
            null
        )

        if (raw == null) {

            fields["date"]?.setText(
                SimpleDateFormat(
                    "yyyy/MM/dd",
                    Locale.getDefault()
                ).format(Date())
            )

            return
        }

        try {

            val obj = JSONObject(raw)

            fields.forEach { (k, v) ->
                v.setText(
                    obj.optString(k, "")
                )
            }

            // بازیابی وضعیت گزینه‌های انتخاب‌شده

            selectionChecks.forEach { (key, checks) ->

                val selected = obj.optString(key, "")

                checks.forEach { cb ->
                    cb.isChecked = cb.text.toString() == selected
                }
            }

            val arr = obj.optJSONArray("items") ?: return

            for (i in 0 until minOf(
                arr.length(),
                itemRows.size
            )) {

                val r = arr.optJSONArray(i) ?: continue

                for (j in 0 until minOf(
                    r.length(),
                    4
                )) {

                    itemRows[i][j].setText(
                        r.optString(j)
                    )
                }
            }

        } catch (e: Exception) {
            toast("خطا در بازیابی اطلاعات ذخیره‌شده.")
        }
    }

    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {

        super.onActivityResult(
            requestCode,
            resultCode,
            data
        )

        if (
            requestCode == createPdfCode &&
            resultCode == RESULT_OK
        ) {

            val uri = data?.data ?: return

            try {

                val output = contentResolver.openOutputStream(uri)
                    ?: throw Exception("امکان باز کردن فایل وجود ندارد.")

                output.use {
                    createPdf(it)
                }

                toast("فایل PDF با موفقیت ساخته شد.")

            } catch (e: Exception) {

                toast(
                    "ساخت PDF انجام نشد: ${e.localizedMessage}"
                )
            }
        }
    }

    private fun createPdf(out: OutputStream) {

        val doc = PdfDocument()

        try {

            val pageInfo = PdfDocument.PageInfo.Builder(
                595,
                842,
                1
            ).create()

            val page = doc.startPage(pageInfo)

            val c = page.canvas

            c.drawColor(Color.WHITE)

            val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = ink
                textSize = 10f

                typeface = Typeface.create(
                    "sans-serif",
                    Typeface.NORMAL
                )
            }

            val bold = Paint(p).apply {
                typeface = Typeface.create(
                    "sans-serif",
                    Typeface.BOLD
                )
            }

            val line = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.BLACK
                strokeWidth = 0.8f
                style = Paint.Style.STROKE
            }

            val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(239, 246, 246)
                style = Paint.Style.FILL
            }

            fun txt(
                s: String,
                x: Float,
                y: Float,
                paint: Paint = p
            ) {

                paint.textAlign = Paint.Align.RIGHT

                c.drawText(
                    s.take(90),
                    x,
                    y,
                    paint
                )
            }

            fun wrapped(
                s: String,
                x: Float,
                y: Float,
                max: Int = 75
            ) {

                val chunks = s.chunked(max)

                chunks.take(2).forEachIndexed { i, t ->

                    txt(
                        t,
                        x,
                        y + i * 13f
                    )
                }
            }

            // کادر اصلی

            c.drawRect(
                28f,
                24f,
                567f,
                816f,
                line
            )

            // عنوان

            txt(
                "فرم درخواست پیش‌خرید و طعم‌میزبان",
                550f,
                54f,
                Paint(bold).apply {
                    textSize = 18f
                }
            )

            txt(
                "تاریخ: ${value("date")}",
                550f,
                82f,
                bold
            )

            txt(
                "نام شرکت: ${value("company")}",
                550f,
                103f
            )

            txt(
                "نام بازاریاب: ${value("marketer")}",
                300f,
                103f
            )

            txt(
                "تأیید کننده: ${value("approver")}",
                550f,
                124f
            )

            txt(
                "آدرس: ${value("address")}",
                300f,
                124f
            )

            txt(
                "تلفن: ${value("phone")}",
                550f,
                145f
            )

            // جدول کالاها

            val left = 42f
            val right = 553f

            val top = 172f
            val rowH = 29f

            val xs = floatArrayOf(
                42f,
                225f,
                325f,
                390f,
                505f,
                553f
            )

            c.drawRect(
                left,
                top,
                right,
                top + rowH,
                fill
            )

            for (x in xs) {

                c.drawLine(
                    x,
                    top,
                    x,
                    top + rowH * 16,
                    line
                )
            }

            for (i in 0..16) {

                c.drawLine(
                    left,
                    top + i * rowH,
                    right,
                    top + i * rowH,
                    line
                )
            }

            txt(
                "ردیف",
                548f,
                top + 19,
                bold
            )

            txt(
                "نام کالا",
                500f,
                top + 19,
                bold
            )

            txt(
                "تعداد",
                385f,
                top + 19,
                bold
            )

            txt(
                "قیمت پیشنهادی",
                320f,
                top + 19,
                bold
            )

            txt(
                "توضیحات",
                220f,
                top + 19,
                bold
            )

            itemRows.forEachIndexed { i, row ->

                val y = top + rowH * (i + 1) + 19f

                txt(
                    (i + 1).toString(),
                    548f,
                    y
                )

                txt(
                    row[0].text.toString(),
                    500f,
                    y
                )

                txt(
                    row[1].text.toString(),
                    385f,
                    y
                )

                txt(
                    row[2].text.toString(),
                    320f,
                    y
                )

                txt(
                    row[3].text.toString(),
                    220f,
                    y
                )
            }

            // شرایط و توضیحات

            val fy = top + rowH * 16 + 28

            txt(
                "شرایط تسویه:",
                550f,
                fy,
                bold
            )

            wrapped(
                value("payment"),
                450f,
                fy
            )

            txt(
                "توضیحات:",
                550f,
                fy + 43,
                bold
            )

            wrapped(
                value("notes"),
                450f,
                fy + 43
            )

            // امضاها

            txt(
                "امضای بازاریاب: ${value("sign_marketer")}",
                550f,
                770f,
                bold
            )

            txt(
                "امضای مدیر فروش: ${value("sign_manager")}",
                290f,
                770f,
                bold
            )

            doc.finishPage(page)

            doc.writeTo(out)

        } finally {

            doc.close()
        }
    }

    private fun value(key: String): String {

        return fields[key]
            ?.text
            ?.toString()
            ?.ifBlank {
                "................"
            } ?: "................"
    }
}
