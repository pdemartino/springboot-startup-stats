package com.pdemartino.springstartup

import com.github.ajalt.clikt.core.CliktCommand
import com.github.ajalt.clikt.core.main
import com.github.ajalt.clikt.parameters.arguments.argument
import com.github.ajalt.clikt.parameters.options.default
import com.github.ajalt.clikt.parameters.options.option
import com.github.ajalt.clikt.parameters.types.choice
import com.github.ajalt.clikt.parameters.types.double
import java.net.http.HttpConnectTimeoutException

enum class MODE() {
    STATS,
    TREE
}

fun main(args: Array<String>) {
    StartupStatsCommand().main(args)
}

class StartupStatsCommand: CliktCommand(name = "springboot-startup-stats") {
    companion object {
        const val DEFAULT_OFFENDING_THRESHOLD = Double.MAX_VALUE
    }

    val source: String by argument(
        help = "Startup Actuator source, it can be a JSON file or an URL"
    )

    val mode: MODE by option(
        names = arrayOf( "-m", "--mode"),
        help = "Type of analysis you want to get as output"
    ).choice("stats" to MODE.STATS, "tree" to MODE.TREE).default(MODE.STATS)

    val offendingThreshold: Double by option(
        names = arrayOf( "-o", "--offendingThreshold"),
        help = "Threshold in seconds after which a startup step is considered too slow"
    ).double().default(DEFAULT_OFFENDING_THRESHOLD)

    val treeRoot: String? by option(
        names = arrayOf("-t", "--treeRoot"),
        help = "Consider subtree identified by this root (working only in 'tree' mode)"
    )

    override fun run() {
        try {
            when (mode) {
                MODE.STATS -> statsMode(getTree(source)!!, offendingThreshold)
                MODE.TREE -> treeMode(getTree(source)!!, offendingThreshold, treeRoot)
            }
        } catch (_: HttpConnectTimeoutException) {
            System.err.println("Timeout while connecting to specified endpoint")
        }
    }

    override fun toString(): String = listOf(
        "Source: $source",
        "Mode: $mode",
        "Offending Threshold: $offendingThreshold",
        "Tree Root: ${treeRoot.orEmpty()}"
    ).joinToString("\n")
}
