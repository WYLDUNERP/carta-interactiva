@file:JvmName("Main")
package com.eggproduccion.egg

import java.io.File
import kotlin.system.exitProcess

// ANSI Color Codes for a professional console look
const val ANSI_RESET = "\u001B[0m"
const val ANSI_BRIGHT_WHITE = "\u001B[97m"
const val ANSI_CYAN = "\u001B[36m"
const val ANSI_YELLOW = "\u001B[33m"
const val ANSI_RED = "\u001B[31m"

fun main(args: Array<String>) {
    displayBanner()
    createRequiredDirectories()
    if (!checkEula()) {
        exitProcess(1)
    }
    startForgeServer(args)
}

fun displayBanner() {
    val banner = """
    $ANSI_BRIGHT_WHITE
    ████████████████████████████████████████████████████████████████
    █$ANSI_YELLOW EEEEEEE GGGGGGG   GGGGGGG RRRRRRR   PPPPPP  $ANSI_BRIGHT_WHITE         █
    █$ANSI_YELLOW EEE     GGG       GGG     RRR  RRR  PPP  PP $ANSI_BRIGHT_WHITE         █
    █$ANSI_YELLOW EEEEE   GGG GGG   GGG GGG RRRRRRR   PPPPPP  $ANSI_BRIGHT_WHITE         █
    █$ANSI_YELLOW EEE     GGG  GGG  GGG  GGG RRR RRR   PPP     $ANSI_BRIGHT_WHITE         █
    █$ANSI_YELLOW EEEEEEE GGGGGGG   GGGGGGG RRR  RRR  PPP     $ANSI_BRIGHT_WHITE         █
    █$ANSI_CYAN                S O F T W A R E                $ANSI_BRIGHT_WHITE         █
    ████████████████████████████████████████████████████████████████
    █$ANSI_CYAN           EGG PRODUCCION OFICIAL SERVER v0.1          $ANSI_BRIGHT_WHITE █
    █$ANSI_CYAN                HYBRID LAUNCHER - 1.20.1              $ANSI_BRIGHT_WHITE █
    ████████████████████████████████████████████████████████████████
    $ANSI_RESET
    """.trimIndent()
    println(banner)
}

fun createRequiredDirectories() {
    val directories = listOf(
        "mods",
        "plugins",
        "egg_plugins",
        "config",
        "reports",
        "logs",
        "compatibility"
    )

    println("$ANSI_YELLOW[EGGRP] Initializing... Checking directory structure...$ANSI_RESET")
    directories.forEach { dirName ->
        val directory = File(dirName)
        if (!directory.exists()) {
            println("$ANSI_CYAN[EGGRP] Creating missing directory: './$dirName'$ANSI_RESET")
            directory.mkdirs()
        }
    }
    println("$ANSI_YELLOW[EGGRP] Directory structure verified.$ANSI_RESET")
}

fun checkEula(): Boolean {
    val eulaFile = File("eula.txt")
    if (!eulaFile.exists()) {
        println("$ANSI_YELLOW[EGGRP] Missing eula.txt. Creating a new one...$ANSI_RESET")
        eulaFile.writeText(
            """
            #By changing the setting below to TRUE you are indicating your agreement to our EULA (https://aka.ms/MinecraftEULA).
            #You also agree that tacos are delicious, and that you will not blame us if your server melts.
            eula=false
            """.trimIndent()
        )
    }

    val eulaAccepted = eulaFile.readLines().any { it.trim() == "eula=true" }

    if (!eulaAccepted) {
        println("$ANSI_RED[EGGRP] You need to agree to the EULA in order to run the server.")
        println("$ANSI_RED[EGGRP] Please open eula.txt and change eula=false to eula=true.$ANSI_RESET")
        return false
    }

    println("$ANSI_CYAN[EGGRP] EULA accepted. Continuing startup...$ANSI_RESET")
    return true
}

fun startForgeServer(programArgs: Array<String>) {
    println("$ANSI_YELLOW[EGGRP] Starting Forge server...$ANSI_RESET")

    val userJvmArgs = File("user_jvm_args.txt").readLines()
        .map { it.trim() }
        .filter { !it.startsWith("#") && it.isNotEmpty() }

    val forgeJvmArgs = File("libraries/net/minecraftforge/forge/1.20.1-47.4.10/unix_args.txt").readLines()
        .flatMap { it.split(" ") }

    val command = mutableListOf<String>()
    command.add("java")
    command.addAll(userJvmArgs)
    command.addAll(forgeJvmArgs)
    command.addAll(programArgs)

    val processBuilder = ProcessBuilder(command)
    processBuilder.redirectErrorStream(true) // Combine output and error streams
    val process = processBuilder.start()

    val inputStream = process.inputStream.bufferedReader()
    while (true) {
        val line = inputStream.readLine() ?: break
        println(line)
    }

    val exitCode = process.waitFor()
    println("$ANSI_YELLOW[EGGRP] Server process exited with code: $exitCode$ANSI_RESET")
}
