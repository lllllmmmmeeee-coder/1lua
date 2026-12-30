# RJTool Open

نسخة مفتوحة بالكامل من أداة **RJTool** مبنية بـ **Kotlin + Jetpack Compose** (بدون مكتبات `.so` مغلقة).

## المكونات الرئيسية
- **محرك PAK مفتوح (`PakTool.kt`):** قراءة وكتابة متدفقة عبر `RandomAccessFile` (magic `0x5A6F12E1`، ضغط `zlib`، حماية Path Traversal، كتابة ذرّية `.tmp` + `rename`).
- **مجمّع Lua فعلي (`LuaTool.kt`):** تجميع إلى Lua 5.2 Bytecode عبر **LuaJ 3.0.1** مع خيارات `stripDebug` و`verifyBytecode` و`emitDisassembly`.
- **مفكّك Lua (`LuaTool.kt` + `LuaBytecodeParser.kt` + `LuaDecompiler.kt`):** دعم `unluac.jar` الرسمي تلقائياً عند توفره، مع محرك Kotlin بديل (Lua 5.1–5.4) كـ fallback.
- **فحص السلامة (`IntegrityChecker.kt`):** تجزئة SHA-256 ومؤشرات البيئة بشكل معلوماتي فقط.

## تفعيل unluac

يمكنك تفعيل مكتبة **`unluac.jar`** الرسمية بسهولة دون تعديل أي كود:

1. ضع ملف `unluac.jar` الرسمي في المسار:
   ```text
   app/libs/unluac.jar
   ```
2. أعد المزامنة (**Sync Gradle**) ثم أعد بناء المشروع (**Rebuild Project** أو `./gradlew :app:assembleDebug`).
3. سيكتشف ملف `app/build.gradle.kts` وجود `libs/unluac.jar` تلقائياً ويضمّنه في APK، وسيعمل `UnluacRunner` داخل `LuaTool.kt` تلقائياً عبر **reflection** (باستدعاء واجهة `BHeader` + `Decompiler` + `Output` مباشرة لتجنّب `System.exit(1)` في `Main.main()`).
4. يبقى محرك Kotlin البديل (`LuaBytecodeParser` + `LuaDecompiler`) مفعّلاً كـ **fallback** إذا لم يكن `unluac.jar` موجوداً أو في حال فشل `unluac` على ملفات محمية/مموَّهة (عند تفعيل الوضع المتسامح).

## البناء والاختبار

```bash
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest
```
