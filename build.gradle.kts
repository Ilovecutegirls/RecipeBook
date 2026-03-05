plugins {
    id("com.android.application") version "8.5.2" apply false

    // ✅ Kotlin 2.3.10 (чтобы совпало с зависимостями, которые тянутся как 2.2/2.3)
    id("org.jetbrains.kotlin.android") version "2.3.10" apply false
    id("org.jetbrains.kotlin.plugin.serialization") version "2.3.10" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.3.10" apply false
}
