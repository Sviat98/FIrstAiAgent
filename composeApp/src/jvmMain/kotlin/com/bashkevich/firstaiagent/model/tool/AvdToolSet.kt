package com.bashkevich.firstaiagent.model.tool

import ai.koog.agents.core.tools.annotations.LLMDescription
import ai.koog.agents.core.tools.annotations.Tool
import ai.koog.agents.core.tools.reflect.ToolSet
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader

@LLMDescription("Инструменты для работы с эмулятором Android")
class AvdToolSet : ToolSet {
    @Tool
    @LLMDescription("Получить список доступных эмуляторов")
    fun getEmulators(
    ): List<String> {
        try {
            val emulatorPath = "D:\\Android\\Sdk\\emulator\\emulator.exe"
            // Try to use `emulator -list-avds` (recommended)
            val process = ProcessBuilder(emulatorPath, "-list-avds")
                .redirectErrorStream(true)
                .start()

            val reader = BufferedReader(InputStreamReader(process.inputStream))
            val avdList = reader.readLines().filter { it.matches(Regex("^[A-Za-z0-9_.-]+$")) }

            if (avdList.isEmpty()) {
                println("No Android emulators (AVDs) found.")
            } else {
                println("Available Android emulators:")
                avdList.forEachIndexed { index, avd ->
                    println("${index + 1}. $avd")
                }
            }

            process.waitFor()
            return avdList
        } catch (e: Exception) {
            println("Error listing emulators: ${e.message}")
            println("Make sure the Android SDK tools are in your PATH.")
        }
        return emptyList()
    }

    @Tool
    @LLMDescription("Запустить эмулятор по его названию")
    suspend fun launchEmulator(
        @LLMDescription("Название эмулятора")
        selectedAvd: String
    ): String = withContext(Dispatchers.IO) {
        val emulatorPath = "D:\\Android\\Sdk\\emulator\\emulator.exe"

        try {
            println("🚀 Starting emulator: $selectedAvd")

            ProcessBuilder(emulatorPath, "-avd", selectedAvd)
                .redirectOutput(ProcessBuilder.Redirect.DISCARD) // detach output
                .redirectError(ProcessBuilder.Redirect.DISCARD)
                .start()

            println("✅ Emulator is starting... (this may take a while)")

            return@withContext "Emulator successfully started"
        } catch (e: Exception) {
            return@withContext "💥 Error launching emulator: ${e.message}"
        }
    }

    @Tool
    @LLMDescription("Получить список из id запущенных эмуляторов")
    fun getWorkingEmulators(
    ): List<String> {
        try {
            val workingEmulatorsPath = "D:\\Android\\Sdk\\platform-tools\\adb.exe"
            // Try to use `emulator -list-avds` (recommended)
            val process = ProcessBuilder(workingEmulatorsPath, "devices", "-l")
                .redirectErrorStream(true)
                .start()

            val reader = BufferedReader(InputStreamReader(process.inputStream))
            val avdList = reader.readLines().filter { it.startsWith("emulator")}.map {
                it.substring(0, it.indexOf(" "))
            }

            if (avdList.isEmpty()) {
                println("No working Android emulators (AVDs) found.")
            } else {
                println("Available working Android emulators:")
                avdList.forEachIndexed { index, avd ->
                    println("${index + 1}. $avd")
                }
            }

            process.waitFor()
            return avdList
        } catch (e: Exception) {
            println("Error listing emulators: ${e.message}")
            println("Make sure the Android SDK tools are in your PATH.")
        }
        return emptyList()
    }

    @Tool
    @LLMDescription("Найти название эмулятора по его id")
    fun findEmulatorNameById(
        @LLMDescription("Id эмулятора")
        selectedAvdId: String
    ): String {
        val workingEmulatorsPath = "D:\\Android\\Sdk\\platform-tools\\adb.exe"

        val process = ProcessBuilder(workingEmulatorsPath, "-s", selectedAvdId, "emu", "avd","name")
            .redirectErrorStream(true)
            .start()

        val reader = BufferedReader(InputStreamReader(process.inputStream))
        val avdName = reader.readLine().trim()

        return avdName
    }

    @Tool
    @LLMDescription("Остановить эмулятор по его id")
    suspend fun stopEmulator(
        @LLMDescription("Id эмулятора")
        selectedAvd: String
    ): String = withContext(Dispatchers.IO) {
        val workingEmulatorsPath = "D:\\Android\\Sdk\\platform-tools\\adb.exe"

        try {
            println("Shut down emulator: $selectedAvd")

            ProcessBuilder(workingEmulatorsPath, "-s", selectedAvd, "emu", "kill")
                .redirectOutput(ProcessBuilder.Redirect.DISCARD) // detach output
                .redirectError(ProcessBuilder.Redirect.DISCARD)
                .start()

            println("✅ Emulator is shutting down... (this may take a while)")

            return@withContext "Emulator successfully shut down"
        } catch (e: Exception) {
            return@withContext "💥 Error shutting down emulator: ${e.message}"
        }
    }
}