/**
 * JVM JNI bridge for the project's native C bindings.
 *
 * Transliterated from the libc-kotlin pattern
 * (kotlinmania/libc-kotlin/src/jvmMain/kotlin/.../internal/LibcJni.kt),
 * generalized and deliberately kept small.
 *
 * Three deliberate deviations from libc-kotlin's version:
 * - This bridge is `internal`. Per SWIFT.md §"internal expect fun symbols
 *   leak into the Swift Export bridge," public external surfaces on the JVM
 *   side can leak into generated Swift output. `internal` keeps Swift Export
 *   from emitting a bridge for it; Swift consumers never need JNI.
 * - No fallback "compile the C source at runtime from a Kotlin string"
 *   path. If the dylib is not on `java.library.path`, that is a build
 *   failure (the compileFfiJni task or the jvmTest wiring is broken) and the
 *   test should fail loudly, not silently produce a recompiled copy with
 *   different contents. A Kotlin string copy of C source is also a second
 *   source of truth.
 * - File name is `<Lib>Jni.kt`, unique per source set, per SWIFT.md §"JVM
 *   class name clashes between commonMain and platform source sets." Do
 *   NOT name this the same as a commonMain expect file.
 *
 * Renaming for a real port: change the object name and the library name
 * together, and re-mangle every JNI symbol in the matching
 * `src/jvm/jvmMain/c/<lowername>_jni.c` to
 * `Java_<namespace_with_underscores>_internal_<Lib>Jni_<method>`. The two
 * sides must move atomically — drift fails only at jvmTest time.
 */
package io.github.kotlinmania.untrusted.internal

internal object FfiJni {
    init {
        loadNativeLibrary()
    }

    private fun loadNativeLibrary() {
        val osRaw = System.getProperty("os.name", "").lowercase()
        val archRaw = System.getProperty("os.arch", "").lowercase()
        val hostPlatform =
            when {
                osRaw.contains("win") -> "windows"
                osRaw.contains("mac") || osRaw.contains("darwin") -> "macos"
                else -> "linux"
            }
        val hostArch =
            when {
                archRaw == "aarch64" || archRaw == "arm64" -> "aarch64"
                archRaw == "amd64" || archRaw == "x86_64" -> "x86_64"
                else -> archRaw
            }
        val libFileName =
            when (hostPlatform) {
                "windows" -> "ffi_jni.dll"
                "macos" -> "libffi_jni.dylib"
                else -> "libffi_jni.so"
            }
        val preferDebug =
            System.getProperty("kotlinmania.ffi.debug", "").equals("true", ignoreCase = true) ||
                System.getenv("KOTLINMANIA_FFI_DEBUG")?.let { it == "1" || it.equals("true", ignoreCase = true) } == true
        val resourcePaths =
            if (preferDebug) {
                listOf(
                    "io/github/kotlinmania/untrusted/native/$hostPlatform-$hostArch/debug/$libFileName",
                    "io/github/kotlinmania/untrusted/native/$hostPlatform-$hostArch/$libFileName",
                )
            } else {
                listOf(
                    "io/github/kotlinmania/untrusted/native/$hostPlatform-$hostArch/$libFileName",
                    "io/github/kotlinmania/untrusted/native/$hostPlatform-$hostArch/debug/$libFileName",
                )
            }
        val stream =
            resourcePaths.firstNotNullOfOrNull { path ->
                FfiJni::class.java.classLoader?.getResourceAsStream(path)
            }
        if (stream != null) {
            val suffix = "." + libFileName.substringAfterLast('.')
            val extracted =
                java.nio.file.Files
                    .createTempFile("ffi_jni-", suffix)
                    .toFile()
            extracted.deleteOnExit()
            stream.use { input ->
                extracted.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            System.load(extracted.absolutePath)
            return
        }
        System.loadLibrary("ffi_jni")
    }

    /**
     * Returns the calling process ID. Hello-world export matching
     * `Java_io_github_kotlinmania_untrusted_internal_FfiJni_getpid` in
     * `src/jvm/jvmMain/c/ffi_jni.c`.
     */
    @JvmStatic
    external fun getpid(): Int
}
