Termux Commander — نسخه سورس 0.2.0

این نسخه یک پروژه Android Studio است و APK آماده محسوب نمی‌شود.

قابلیت‌های موجود در سورس:
- ورودی متنی و تشخیص گفتار فارسی Android.
- تأیید کاربر پیش از اجرای دستور.
- فهرست محدود فرمان‌های آزمایشی و مشاهده‌ای.
- ارسال فرمان به Termux با RUN_COMMAND.
- دریافت نتیجه اجرای فرمان از طریق PendingIntent و PluginResultsService.
- ذخیره آخرین خروجی برای نمایش دوباره پس از بازگشت به برنامه.
- گردش‌کار GitHub Actions برای ساخت APK با Gradle.

مواردی که هنوز پیاده‌سازی نشده‌اند:
- تایپ فیزیکی حروف در پنجره ترمینال با Accessibility.
- دریافت فرمان از GitHub.
- مدیریت فایل‌ها و اجرای عمومی اسکریپت‌ها.
- آزمایش روی گوشی واقعی و تأیید نهایی سازگاری.

پیش‌نیازهای Termux:
1) در فایل ~/.termux/termux.properties مقدار زیر را فعال کنید:
   allow-external-apps = true
2) Termux را کامل ببندید و دوباره باز کنید.
3) مجوز Run commands in Termux environment را برای Termux Commander فعال کنید.
4) برای دریافت خروجی، نسخه Termux باید از RUN_COMMAND result PendingIntent پشتیبانی کند (نسخه 0.109 یا جدیدتر).

ساخت APK:
- پروژه را در Android Studio باز کنید و Gradle Sync را انجام دهید.
- یا GitHub Actions را اجرا کنید؛ خروجی APK در Artifact با نام termux-commander-debug-apk قرار می‌گیرد.

نکته:
RUN_COMMAND دستور را در محیط Termux اجرا می‌کند و نتیجه را پس از پایان اجرا برمی‌گرداند؛ این قابلیت معادل تایپ زنده در پنجره ترمینال نیست.
