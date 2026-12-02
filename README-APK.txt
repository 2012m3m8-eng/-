حزمة تطبيق المتجر — فحفحه
================================
المتجر منشور على GitHub Pages:
   المتجر:        https://2012m3m8-eng.github.io/fahfaha/store.html
   لوحة التحكم:   https://2012m3m8-eng.github.io/fahfaha/admin.html

إخراج تطبيق أندرويد (APK):
1) افتح https://www.pwabuilder.com والصق رابط المتجر أعلاه ثم Start.
2) Package For Stores ← Android ← اكتب اسم الحزمة (مثل com.fahfaha.store) ← Download Package.
3) ستجد APK للتثبيت المباشر و AAB لـ Google Play ومفتاح التوقيع signing.keystore — احتفظ به وبكلمات مروره.
4) ملف assetlinks.json يجب أن يكون على جذر النطاق: https://2012m3m8-eng.github.io/.well-known/assetlinks.json
   (يوضع في مستودع باسم 2012m3m8-eng.github.io). بدونه يعمل التطبيق لكن يظهر شريط العنوان أعلاه.
تحديث المنتجات لاحقًا: يتم تلقائيًا — أي تعديل في لوحة التحكم يُنشر لكل العملاء من قاعدة البيانات، ولا حاجة لإعادة رفع الملفات أو بناء التطبيق.

Store app kit — Fahfaha
================================
The store is live on GitHub Pages:
   Store:        https://2012m3m8-eng.github.io/fahfaha/store.html
   Admin panel:  https://2012m3m8-eng.github.io/fahfaha/admin.html

Android app (APK):
1) Open https://www.pwabuilder.com, paste the store link above and press Start.
2) Package For Stores → Android → set a package ID (e.g. com.fahfaha.store) → Download Package.
3) You get an APK to install directly, an AAB for Google Play and signing.keystore — keep it and its passwords safe.
4) assetlinks.json must sit at the domain root: https://2012m3m8-eng.github.io/.well-known/assetlinks.json
   (in a repository named 2012m3m8-eng.github.io). Without it the app works but shows the address bar.
Updating products later: automatic — every change in the admin panel is published to all customers from the database.
