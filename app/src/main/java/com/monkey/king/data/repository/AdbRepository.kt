package com.monkey.king.data.repository

import android.content.Context
import android.os.Build
import com.monkey.king.di.IoDispatcher
import com.monkey.king.data.models.ConnectionMode
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.File
import java.io.InputStreamReader
import dadb.AdbKeyPair
import dadb.AdbShellResponse
import dadb.Dadb
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AdbRepository @Inject constructor(
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
    @ApplicationContext private val context: Context
) {

    suspend fun executeShellCommand(command: String): Result<String> =
        withContext(ioDispatcher) {
            try {
                android.util.Log.d("AdbRepository", "执行命令: $command")

                val process = Runtime.getRuntime().exec(arrayOf("sh", "-c", command))
                handleProcessResult(process)
            } catch (e: Exception) {
                android.util.Log.e("AdbRepository", "异常: ${e.message}", e)
                Result.failure(Exception("执行命令失败: ${e.message}"))
            }
        }

    suspend fun executeShellCommand(command: String, connectionMode: ConnectionMode): Result<String> =
        withContext(ioDispatcher) {
            when (connectionMode) {
                ConnectionMode.WIRELESS, ConnectionMode.USB -> executeWithLocalAdb(command)
            }
        }

    suspend fun checkEnvironment(connectionMode: ConnectionMode): Result<String> =
        withContext(ioDispatcher) {
            val command = "monkey -h 2>&1"
            when (connectionMode) {
                ConnectionMode.WIRELESS, ConnectionMode.USB -> executeEnvCheckWithLocalAdb(command)
            }
        }

    suspend fun stopMonkey(connectionMode: ConnectionMode): Result<Unit> =
        withContext(ioDispatcher) {
            val command =
                "pidof com.android.commands.monkey 2>/dev/null | xargs kill -9 2>/dev/null; " +
                    "pkill -f com.android.commands.monkey 2>/dev/null; " +
                    "killall -9 com.android.commands.monkey 2>/dev/null; " +
                    "am force-stop com.android.commands.monkey 2>/dev/null; " +
                    "echo STOPPED"
            val result = runRawShellCommand(command, connectionMode)
            result.onSuccess { shell ->
                if (shell.error.isNotBlank()) {
                    android.util.Log.w("AdbRepository", "停止 monkey 时有错误输出: ${shell.error}")
                }
            }
            result.map { }
        }

    private fun handleProcessResult(process: Process): Result<String> {
        val reader = BufferedReader(InputStreamReader(process.inputStream))
        val errorReader = BufferedReader(InputStreamReader(process.errorStream))

        // 读取输出和错误流
        val output = StringBuilder()
        val error = StringBuilder()

        var line: String?
        while (reader.readLine().also { line = it } != null) {
            output.append(line).append("\n")
            android.util.Log.d("AdbRepository", "输出: $line")
        }

        while (errorReader.readLine().also { line = it } != null) {
            error.append(line).append("\n")
            android.util.Log.e("AdbRepository", "错误: $line")
        }

        reader.close()
        errorReader.close()

        val exitCode = process.waitFor()
        android.util.Log.d("AdbRepository", "退出码: $exitCode")

        val outputStr = output.toString()
        val errorStr = error.toString()

        // 严格的成功判断：必须有有效的monkey输出
        return when {
            errorStr.isNotEmpty() && !isIgnorableMonkeyStderr(errorStr) -> {
                android.util.Log.e("AdbRepository", "命令失败: $errorStr")
                val hint = if (errorStr.contains("Unable to connect to window manager", ignoreCase = true)) {
                    "\n\n可能原因：未使用 Shizuku/shell 权限，monkey 无法连接 WindowManager。请切换为 Shizuku/LADB 模式并授权。"
                } else ""
                Result.failure(Exception("执行失败: $errorStr$hint"))
            }
            outputStr.contains("Unable to connect to window manager", ignoreCase = true) -> {
                Result.failure(Exception("执行失败: Unable to connect to window manager。\n\n可能原因：未使用 Shizuku/shell 权限，monkey 无法连接 WindowManager。请切换为 Shizuku/LADB 模式并授权。"))
            }
            // monkey命令成功执行的标志
            outputStr.contains("Monkey") || outputStr.contains("Events injected") -> {
                android.util.Log.d("AdbRepository", "命令执行成功，输出长度: ${outputStr.length}")
                Result.success(outputStr)
            }
            // 只有可忽略的stderr输出
            outputStr.isEmpty() && isIgnorableMonkeyStderr(errorStr) && exitCode == 0 -> {
                Result.success(errorStr)
            }
            // 输出为空
            outputStr.isEmpty() -> {
                android.util.Log.e("AdbRepository", "命令无输出，可能没有执行权限")
                Result.failure(Exception("Monkey命令无输出。可能原因：\n1. 应用没有执行monkey的权限\n2. 只能测试应用自己（Android安全限制）\n3. 需要通过PC端ADB执行\n\n建议：选择'monkey测试'自己作为测试目标"))
            }
            // 其他情况
            else -> {
                android.util.Log.e("AdbRepository", "未知错误，exitCode: $exitCode")
                Result.failure(Exception("命令执行异常 (exit code: $exitCode)"))
            }
        }
    }


    suspend fun isAdbAvailable(): Boolean = withContext(ioDispatcher) {
        try {
            val process = Runtime.getRuntime().exec("adb version")
            val exitCode = process.waitFor()
            exitCode == 0
        } catch (e: Exception) {
            false
        }
    }

    suspend fun getConnectedDevices(): List<String> = withContext(ioDispatcher) {
        try {
            val result = executeShellCommand("adb devices").getOrNull() ?: return@withContext emptyList()
            result.lines()
                .drop(1)
                .filter { it.isNotBlank() && it.contains("\t") }
                .map { it.split("\t")[0] }
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun getDeviceInfo(): DeviceInfo {
        return DeviceInfo(
            model = "${Build.BRAND}_${Build.MODEL}",
            androidVersion = Build.VERSION.RELEASE,
            sdkVersion = Build.VERSION.SDK_INT
        )
    }

    private fun executeEnvCheckWithLocalAdb(command: String): Result<String> {
        return try {
            android.util.Log.d("AdbRepository", "本地ADB环境检查: $command")
            val response = executeWithLocalAdbInternal(command)
            handleAdbShellResponseForEnvCheck(response)
        } catch (e: Exception) {
            android.util.Log.e("AdbRepository", "本地ADB环境检查异常: ${e.message}", e)
            Result.failure(Exception("环境检查失败: ${e.message}\n\n请先在电脑执行 adb tcpip 5555，并在手机上授权调试。"))
        }
    }
    private fun executeWithLocalAdb(command: String): Result<String> {
        return try {
            android.util.Log.d("AdbRepository", "本地ADB执行命令: $command")
            val response = executeWithLocalAdbInternal(command)
            handleAdbShellResponse(response)
        } catch (e: Exception) {
            android.util.Log.e("AdbRepository", "本地ADB执行异常: ${e.message}", e)
            Result.failure(Exception("执行失败: ${e.message}\n\n请先在电脑执行 adb tcpip 5555，并在手机上授权调试。"))
        }
    }

    private fun executeWithLocalAdbInternal(command: String): AdbShellResponse {
        val keyPair = getOrCreateAdbKeyPair()
        val dadb = Dadb.create("127.0.0.1", 5555, keyPair)
        dadb.use {
            return it.shell(command)
        }
    }

    private fun getOrCreateAdbKeyPair(): AdbKeyPair {
        val adbDir = File(context.filesDir, "adb")
        if (!adbDir.exists()) {
            adbDir.mkdirs()
        }
        val privateKey = File(adbDir, "adbkey")
        val publicKey = File(adbDir, "adbkey.pub")

        if (!privateKey.exists() || !publicKey.exists()) {
            AdbKeyPair.generate(privateKey, publicKey)
        }

        return AdbKeyPair.read(privateKey, publicKey)
    }
    private fun handleAdbShellResponseForEnvCheck(response: AdbShellResponse): Result<String> {
        val outputStr = response.output
        val errorStr = response.errorOutput
        val combined = response.allOutput

        return when {
            combined.contains("usage: monkey", ignoreCase = true) ||
                combined.contains("monkey", ignoreCase = true) -> {
                Result.success(combined.ifBlank { "monkey 可用" })
            }
            errorStr.isNotEmpty() -> Result.failure(Exception("环境检查失败: $errorStr"))
            outputStr.isNotEmpty() -> Result.success(outputStr)
            else -> Result.failure(Exception("环境检查无输出，可能没有执行权限"))
        }
    }
    private fun handleAdbShellResponse(response: AdbShellResponse): Result<String> {
        val errorStr = response.errorOutput
        val combined = response.allOutput
        val exitCode = response.exitCode

        return when {
            errorStr.isNotEmpty() && !isIgnorableMonkeyStderr(errorStr) -> {
                val hint = if (combined.contains("Unable to connect to window manager", ignoreCase = true)) {
                    "\n\n可能原因：未获取 shell 权限。请确认已 adb tcpip 5555 并授权。"
                } else ""
                Result.failure(Exception("执行失败: $errorStr$hint"))
            }
            combined.contains("Unable to connect to window manager", ignoreCase = true) -> {
                Result.failure(Exception("执行失败: Unable to connect to window manager。\n\n可能原因：未获取 shell 权限。请确认已 adb tcpip 5555 并授权。"))
            }
            combined.contains("Monkey") || combined.contains("Events injected") -> {
                Result.success(combined)
            }
            combined.isNotEmpty() && exitCode == 0 -> Result.success(combined)
            combined.isNotEmpty() && isIgnorableMonkeyStderr(errorStr) -> Result.success(combined)
            else -> Result.failure(Exception("命令无输出，可能没有执行权限"))
        }
    }

    private fun isIgnorableMonkeyStderr(errorStr: String): Boolean {
        if (errorStr.isBlank()) return false
        val lines = errorStr.lineSequence().map { it.trim() }.filter { it.isNotEmpty() }.toList()
        if (lines.isEmpty()) return false
        return lines.all {
            it.startsWith("args:") ||
                it.startsWith("arg:") ||
                it.startsWith("Command failed:")
        }
    }

    private data class ShellResult(
        val output: String,
        val error: String,
        val exitCode: Int
    )

    private fun runRawShellCommand(command: String, connectionMode: ConnectionMode): Result<ShellResult> {
        return when (connectionMode) {
            ConnectionMode.WIRELESS, ConnectionMode.USB -> runRawWithLocalAdb(command)
        }
    }

    private fun runRawWithLocalAdb(command: String): Result<ShellResult> {
        return try {
            val response = executeWithLocalAdbInternal("sh -c \"$command\"")
            Result.success(
                ShellResult(
                    output = response.output,
                    error = response.errorOutput,
                    exitCode = response.exitCode
                )
            )
        } catch (e: Exception) {
            Result.failure(Exception("本地ADB执行失败: ${e.message}\n\n请先在电脑执行 adb tcpip 5555，并在手机上授权调试。"))
        }
    }

    private fun readProcessOutput(process: Process): ShellResult {
        val reader = BufferedReader(InputStreamReader(process.inputStream))
        val errorReader = BufferedReader(InputStreamReader(process.errorStream))

        val output = StringBuilder()
        val error = StringBuilder()

        var line: String?
        while (reader.readLine().also { line = it } != null) {
            output.append(line).append("\n")
        }

        while (errorReader.readLine().also { line = it } != null) {
            error.append(line).append("\n")
        }

        reader.close()
        errorReader.close()

        val exitCode = process.waitFor()
        return ShellResult(
            output = output.toString(),
            error = error.toString(),
            exitCode = exitCode
        )
    }
}

data class DeviceInfo(
    val model: String,
    val androidVersion: String,
    val sdkVersion: Int
)
