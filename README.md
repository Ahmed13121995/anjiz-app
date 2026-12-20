<p align="center">
  <img src="logo.svg" width="160" alt="شعار أنجز" />
</p>

# تطبيق أنجز (Anjiz) — مشروع أندرويد جاهز لاستخراج APK

هذا المشروع مبني بلغة **Kotlin + Jetpack Compose** ومجهّز بملف **GitHub Actions** لبناء ملف **`app-debug.apk`** سحابياً تلقائياً دون الحاجة لتثبيت Android Studio.

## خطوات الحصول على ملف APK من GitHub (خلال دقيقتين)

1. فك الضغط عن هذا الملف المضغوط (`anjiz-android-github.zip`).
2. افتح [github.com/new](https://github.com/new) وأنشئ مستودعاً جديداً (مثلاً: `anjiz-app`).
3. ارفع جميع الملفات والمجلدات (بما فيها المجلد المخفي `.github/workflows/build-apk.yml`).
4. ادخل إلى تبويب **Actions** داخل المستودع، وانتظر حتى ينتهي تشغيل **Build Anjiz APK** (يستغرق نحو 2–3 دقائق).
5. اضغط على اسم التشغيل المكتمل، ثم من قسم **Artifacts** بالأسفل حمّل **`anjiz-debug-apk`** وفك الضغط لتحصل على **`app-debug.apk`** وثبته على هاتفك مباشرة.

## إضافة الذكاء الاصطناعي الحقيقي (اختياري لاحقاً)
يعمل محرك `BurnoutCalculator` وتقييم الواقعية وتفكيك المهام محلياً فورياً بدون إنترنت أو مفاتيح API.
إذا أردت لاحقاً ربط **Gemini عبر Firebase AI Logic**، أضف ملف `google-services.json` داخل مجلد `app/` وفعّل مكتبة `com.google.firebase:firebase-ai` في `app/build.gradle.kts`.
