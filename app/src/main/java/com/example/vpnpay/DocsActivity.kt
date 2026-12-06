package com.example.vpnpay

import android.app.Activity
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

/** In-app integration guide. Examples deliberately use placeholders, never real secrets. */
class DocsActivity : Activity() {
    override fun attachBaseContext(base: Context) {
        super.attachBaseContext(Lang.wrap(base))
    }

    private val fa get() = AppSettings.language(this) == "fa"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val bg = Color.rgb(10, 16, 32)
        val panel = Color.rgb(22, 32, 54)
        val white = Color.rgb(239, 244, 255)
        val muted = Color.rgb(167, 180, 205)
        val accent = Color.rgb(91, 140, 255)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
            setPadding(dp(18), dp(20), dp(18), dp(24))
        }
        root.addView(TextView(this).apply {
            text = if (fa) "راهنمای اتصال و مستندات" else "Integration & API guide"
            textSize = 23f
            setTextColor(white)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.START
            setPadding(0, dp(8), 0, dp(6))
        })
        root.addView(TextView(this).apply {
            text = if (fa) "راهنمای فنی برای اتصال امن برنامه به سرور دریافت پیامک" else "Technical guide for securely connecting this app to your SMS endpoint"
            textSize = 13f
            setTextColor(muted)
            setPadding(0, 0, 0, dp(18))
        })
        val scroll = ScrollView(this)
        val body = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        fun section(title: String, description: String) {
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(16), dp(16), dp(16), dp(16))
                background = GradientDrawable().apply {
                    setColor(panel)
                    cornerRadius = dp(18).toFloat()
                    setStroke(dp(1), Color.rgb(45, 61, 91))
                }
            }
            card.addView(TextView(this).apply {
                text = title
                textSize = 16f
                setTextColor(accent)
                typeface = Typeface.DEFAULT_BOLD
            })
            card.addView(TextView(this).apply {
                text = description
                textSize = 13f
                setTextColor(white)
                setLineSpacing(dp(4).toFloat(), 1f)
                setPadding(0, dp(10), 0, 0)
            })
            body.addView(card, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(12) })
        }
        fun code(title: String, value: String) {
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(16), dp(16), dp(16), dp(16))
                background = GradientDrawable().apply {
                    setColor(Color.rgb(7, 12, 24))
                    cornerRadius = dp(16).toFloat()
                    setStroke(dp(1), Color.rgb(55, 75, 110))
                }
            }
            card.addView(TextView(this).apply {
                text = title
                textSize = 14f
                setTextColor(accent)
                typeface = Typeface.DEFAULT_BOLD
            })
            card.addView(TextView(this).apply {
                text = value
                textSize = 12f
                typeface = Typeface.MONOSPACE
                setTextColor(Color.rgb(190, 220, 255))
                setTextIsSelectable(true)
                setPadding(0, dp(10), 0, 0)
            })
            body.addView(card, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(12) })
        }

        if (fa) {
            section("۱. تنظیمات اولیه", "آدرس کامل endpoint را با HTTPS وارد کنید؛ نمونه: https://your-domain.example/sms\nکلید محرمانه باید دقیقاً با SMS_SECRET سمت سرور یکسان باشد. شناسه فرستنده‌ها را دقیقاً مطابق پیامک و با کاما جدا کنید. ارسال تا زمانی که آدرس، کلید و حداقل یک فرستنده ثبت نشده باشد فعال نمی‌شود.")
            section("۲. الگوی درخواست", "برای هر پیامک مجاز، برنامه یک درخواست POST با بدنه JSON و هدر امنیتی X-Secret ارسال می‌کند. متن پیام فقط به endpoint ذخیره‌شده در تنظیمات ارسال می‌شود.")
            code("HTTP request", "POST /sms HTTP/1.1\nHost: your-domain.example\nContent-Type: application/json; charset=utf-8\nX-Secret: YOUR_SMS_SECRET")
            code("JSON body", """{
  "sender": "BANK_SENDER",
  "body": "پیامک دریافتی",
  "timestamp": "2026-01-01T12:00:00Z"
}""")
            section("۳. پاسخ سرور", "برنامه پاسخ HTTP را بررسی می‌کند. پاسخ 2xx به معنی دریافت موفق درخواست توسط endpoint است؛ اما تأیید تراکنش یا واریز باید در سمت سرور و با منطق معتبر انجام شود. پاسخ 401 معمولاً به معنی اشتباه بودن کلید است.")
            code("نمونه پاسخ پیشنهادی", """{
  "ok": true,
  "result": "received",
  "approved": false
}""")
            section("۴. تست و عیب‌یابی", "ابتدا تنظیمات را ذخیره و سپس «تست اتصال» را اجرا کنید. برای آزمایش واقعی مسیر پیامک، از بخش پیامک‌ها گزینه ارسال آخرین پیامک را فقط با آگاهی از ارسال مجدد همان متن استفاده کنید. خطای HTTPS، کد 401، خطاهای شبکه و محدودیت باتری گوشی را بررسی کنید.")
            section("۵. امنیت و حریم خصوصی", "فقط فرستنده‌های دقیق و شناخته‌شده را مجاز کنید. کلید را در اختیار دیگران قرار ندهید و در صورت افشا آن را تعویض کنید. دسترسی پیامک بسیار حساس است؛ برنامه را فقط روی دستگاهی نصب کنید که کنترل آن را دارید. پیامک بانکی به‌تنهایی اثبات قطعی پرداخت نیست.")
            section("۶. محدودیت‌های نسخه فعلی", "در این نسخه ارسال مجدد شبکه‌ای محدود است و صف دائمی آفلاین برای نگهداری پیامک‌های ارسال‌نشده وجود ندارد. تحویل نهایی، جلوگیری از پردازش تکراری و اعتبارسنجی پرداخت باید در سرور پیاده‌سازی شود.")
        } else {
            section("1. Initial setup", "Enter the full HTTPS endpoint, for example https://your-domain.example/sms. The secret must exactly match SMS_SECRET on your server. Add exact sender IDs separated by commas. Forwarding stays disabled until the URL, secret and at least one sender are configured.")
            section("2. Request format", "For each allowed SMS, the app sends an HTTP POST request with a JSON body and the X-Secret security header. Message content is sent only to the endpoint saved in the app.")
            code("HTTP request", "POST /sms HTTP/1.1\nHost: your-domain.example\nContent-Type: application/json; charset=utf-8\nX-Secret: YOUR_SMS_SECRET")
            code("JSON body", """{
  "sender": "BANK_SENDER",
  "body": "Received SMS text",
  "timestamp": "2026-01-01T12:00:00Z"
}""")
            section("3. Server response", "The app checks the HTTP response. A 2xx response means the endpoint accepted the request; it does not independently prove a payment. Payment validation must happen on the server. HTTP 401 usually indicates a wrong secret.")
            code("Suggested response", """{
  "ok": true,
  "result": "received",
  "approved": false
}""")
            section("4. Testing & troubleshooting", "Save your settings and use Test connection. To test the complete SMS path, use Send latest SMS only when you understand that it resends the selected message. Check HTTPS, HTTP 401, network access and battery restrictions.")
            section("5. Security & privacy", "Allow only exact, trusted sender IDs. Never share your secret; rotate it if exposed. SMS access is highly sensitive, so install the app only on a device you control. A bank SMS alone is not definitive proof of payment.")
            section("6. Current limitations", "This version has limited network retries and no persistent offline queue for unsent messages. Delivery guarantees, duplicate processing protection and payment verification must be implemented server-side.")
        }
        root.addView(body)
        scroll.addView(root)
        setContentView(scroll)
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
}