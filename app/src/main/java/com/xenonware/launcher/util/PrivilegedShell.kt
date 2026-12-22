package com.xenonware.launcher.util

import android.content.pm.PackageManager
import android.os.Looper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import moe.shizuku.server.IShizukuService
import rikka.shizuku.Shizuku
import java.io.DataOutputStream
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume

object PrivilegedShell {

    fun isUsable(): Boolean =
        RootShell.isGranted() || (ShizukuBridge.isInstalled() && ShizukuBridge.hasPermission())

    fun run(command: String): Boolean {
        check(Looper.myLooper() != Looper.getMainLooper()) {
            "PrivilegedShell.run must not be called on the main thread"
        }
        if (RootShell.isGranted()) return RootShell.run(command)
        if (ShizukuBridge.isInstalled() && ShizukuBridge.hasPermission()) {
            return ShizukuBridge.run(command)
        }
        return false
    }

    suspend fun runAsync(command: String): Boolean = withContext(Dispatchers.IO) {
        runCatching { run(command) }.getOrDefault(false)
    }

    /**
     * Runs [command] and returns its stdout, or null when the privileged shell is unusable.
     * Needed for commands whose answer is text rather than an exit code, such as the `desktopmode`
     * queries; the output is capped because the only callers parse a short list of ids.
     */
    suspend fun query(command: String): String? = withContext(Dispatchers.IO) {
        runCatching { runForOutput(command) }.getOrNull()
    }

    private fun runForOutput(command: String): String? {
        if (RootShell.isGranted()) return RootShell.runForOutput(command)
        if (ShizukuBridge.isInstalled() && ShizukuBridge.hasPermission()) {
            return ShizukuBridge.runForOutput(command)
        }
        return null
    }

    suspend fun requestAccess(): Boolean = withContext(Dispatchers.IO) {
        if (RootShell.isAvailable() && RootShell.request()) return@withContext true
        if (!ShizukuBridge.isInstalled()) return@withContext false
        if (ShizukuBridge.hasPermission()) return@withContext true
        ShizukuBridge.requestPermission()
    }
}

private object RootShell {

    private const val CACHE_TTL_MS = 60_000L
    private const val DENIED_TTL_MS = 10_000L

    @Volatile private var available: Boolean? = null
    @Volatile private var availableAt: Long = 0L
    @Volatile private var granted: Boolean? = null
    @Volatile private var grantedAt: Long = 0L

    private fun cacheValid(at: Long, ttl: Long): Boolean =
        at > 0L && System.currentTimeMillis() - at < ttl

    fun isAvailable(): Boolean {
        if (cacheValid(availableAt, CACHE_TTL_MS)) return available == true
        val result = runCatching {
            val process = Runtime.getRuntime().exec(arrayOf("sh", "-c", "which su"))
            val ok = process.waitFor(2, TimeUnit.SECONDS) && process.exitValue() == 0
            process.destroy()
            ok
        }.getOrDefault(false)
        available = result
        availableAt = System.currentTimeMillis()
        return result
    }

    fun isGranted(): Boolean {
        if (cacheValid(grantedAt, if (granted == true) CACHE_TTL_MS else DENIED_TTL_MS)) {
            return granted == true
        }
        return request()
    }

    fun request(): Boolean {
        val result = runCatching {
            val process = Runtime.getRuntime().exec(arrayOf("su", "-c", "id"))
            val ok = process.waitFor(15, TimeUnit.SECONDS) && process.exitValue() == 0
            process.destroy()
            ok
        }.getOrDefault(false)
        granted = result
        grantedAt = System.currentTimeMillis()
        return result
    }

    fun run(command: String): Boolean = runCatching {
        val process = Runtime.getRuntime().exec("su")
        val stdin = DataOutputStream(process.outputStream)
        stdin.writeBytes("$command\n")
        stdin.writeBytes("exit\n")
        stdin.flush()
        val ok = process.waitFor(10, TimeUnit.SECONDS) && process.exitValue() == 0
        runCatching { stdin.close() }
        process.destroy()
        ok
    }.getOrDefault(false)

    fun runForOutput(command: String): String? = runCatching {
        val process = Runtime.getRuntime().exec("su")
        val stdin = DataOutputStream(process.outputStream)
        // Fold stderr into stdout so callers that parse a value never miss it, then echo the
        // command inside a subshell so its own output is what ends up on the stream.
        stdin.writeBytes("{ $command ; } 2>&1\n")
        stdin.writeBytes("exit\n")
        stdin.flush()
        val output = process.inputStream.bufferedReader().readText()
        val finished = process.waitFor(10, TimeUnit.SECONDS)
        runCatching { stdin.close() }
        process.destroy()
        if (finished) output else null
    }.getOrNull()
}

object ShizukuBridge {

    private const val PERMISSION_REQUEST_CODE = 1001

    private var pendingContinuation: ((Boolean) -> Unit)? = null

    private val permissionListener =
        Shizuku.OnRequestPermissionResultListener listener@{ requestCode, grantResult ->
            if (requestCode != PERMISSION_REQUEST_CODE) return@listener
            pendingContinuation?.invoke(grantResult == PackageManager.PERMISSION_GRANTED)
            pendingContinuation = null
        }

    fun initialize() {
        runCatching { Shizuku.addRequestPermissionResultListener(permissionListener) }
    }

    fun isInstalled(): Boolean = runCatching { Shizuku.pingBinder() }.getOrDefault(false)

    fun hasPermission(): Boolean = runCatching {
        isInstalled() && Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
    }.getOrDefault(false)

    suspend fun requestPermission(): Boolean {
        if (hasPermission()) return true
        if (!isInstalled()) return false
        return suspendCancellableCoroutine { continuation ->
            pendingContinuation = { granted ->
                if (continuation.isActive) continuation.resume(granted)
            }
            val requested = runCatching {
                Shizuku.requestPermission(PERMISSION_REQUEST_CODE)
                true
            }.getOrDefault(false)
            if (!requested) {
                pendingContinuation = null
                if (continuation.isActive) continuation.resume(false)
            }
        }
    }

    fun run(command: String): Boolean = runCatching {
        val binder = Shizuku.getBinder() ?: return false
        val service = IShizukuService.Stub.asInterface(binder) ?: return false
        val process = service.newProcess(arrayOf("sh", "-c", command), null, "/") ?: return false
        val exit = try {
            process.waitFor()
        } finally {
            runCatching { process.destroy() }
        }
        exit == 0
    }.getOrDefault(false)

    fun runForOutput(command: String): String? = runCatching {
        val binder = Shizuku.getBinder() ?: return null
        val service = IShizukuService.Stub.asInterface(binder) ?: return null
        val process = service.newProcess(arrayOf("sh", "-c", command), null, "/") ?: return null
        return try {
            // The AIDL process exposes the pipe as a ParcelFileDescriptor, not an InputStream.
            android.os.ParcelFileDescriptor.AutoCloseInputStream(process.inputStream)
                .bufferedReader()
                .readText()
        } finally {
            runCatching { process.waitFor() }
            runCatching { process.destroy() }
        }
    }.getOrNull()
}
