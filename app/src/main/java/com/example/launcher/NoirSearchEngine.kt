package com.example.launcher

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.core.model.AppInfo
import kotlin.math.min

/**
 * NOIR Smart App Search
 * Instant offline search engine with case-insensitive matching, acronym matching,
 * prefix/substring ranking, and practical typo tolerance (edit distance).
 */
object NoirSearchEngine {

    fun searchApps(query: String, apps: List<AppInfo>, hiddenPackages: Set<String> = emptySet()): List<AppInfo> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return apps.filterNot { it.packageName in hiddenPackages }

        return apps
            .filterNot { it.packageName in hiddenPackages }
            .mapNotNull { app ->
                val score = scoreApp(q, app.label.lowercase(), app.packageName.lowercase())
                if (score > 0) app to score else null
            }
            .sortedWith(compareByDescending<Pair<AppInfo, Int>> { it.second }.thenBy { it.first.label.lowercase() })
            .map { it.first }
    }

    fun buildSuggestions(
        query: String,
        apps: List<AppInfo>,
        recentSearches: List<String>,
        hiddenPackages: Set<String> = emptySet()
    ): List<String> {
        val visibleApps = if (hiddenPackages.isEmpty()) apps else apps.filterNot { it.packageName in hiddenPackages }
        val q = query.trim()
        if (q.isEmpty()) {
            val fromRecent = recentSearches.take(4)
            val fromApps = visibleApps.take(4).map { it.label }
            return (fromRecent + fromApps).distinct().take(6)
        }
        val matchingApps = searchApps(q, visibleApps, hiddenPackages).take(4).map { it.label }
        val matchingRecent = recentSearches.filter { it.contains(q, ignoreCase = true) }.take(3)
        return (matchingApps + matchingRecent).distinct().take(6)
    }

    fun openWebSearch(context: Context, query: String): Boolean {
        return try {
            val encoded = Uri.encode(query.trim())
            val intent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse("https://www.google.com/search?q=$encoded")
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun scoreApp(query: String, label: String, packageName: String): Int {
        if (label == query) return 1000
        if (label.startsWith(query)) return 850 - (label.length - query.length).coerceAtMost(100)

        val words = label.split(' ', '-', '_', '.')
        if (words.any { it.startsWith(query) }) return 720

        // Acronym match e.g. "ys" -> "YouTube Studio"
        val initials = words.filter { it.isNotEmpty() }.map { it.first() }.joinToString("")
        if (initials.startsWith(query) && query.length >= 2) return 660

        if (label.contains(query)) return 560
        if (packageName.contains(query)) return 400

        // Typo tolerance via Levenshtein distance
        if (query.length >= 3) {
            val maxDist = if (query.length >= 6) 2 else 1
            val labelPrefix = label.take(query.length + 2)
            val prefixDist = editDistance(query, labelPrefix)
            if (prefixDist <= maxDist) return 340 - prefixDist * 50

            for (word in words) {
                if (word.length >= 3) {
                    val dist = editDistance(query, word)
                    if (dist <= maxDist) return 310 - dist * 50
                }
            }
        }
        return 0
    }

    private fun editDistance(a: String, b: String): Int {
        if (a == b) return 0
        if (a.isEmpty()) return b.length
        if (b.isEmpty()) return a.length
        val dp = IntArray(b.length + 1) { it }
        for (i in 1..a.length) {
            var prev = dp[0]
            dp[0] = i
            for (j in 1..b.length) {
                val temp = dp[j]
                dp[j] = if (a[i - 1] == b[j - 1]) {
                    prev
                } else {
                    1 + min(prev, min(dp[j], dp[j - 1]))
                }
                prev = temp
            }
        }
        return dp[b.length]
    }
}
