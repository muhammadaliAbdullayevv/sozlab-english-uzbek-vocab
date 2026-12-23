package uz.sozlab.vocab.core.domain.usecase

import uz.sozlab.vocab.core.domain.model.WordListEntry
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

/**
 * Typo-tolerant Damerau-Levenshtein matcher for offline English & Uzbek dictionary suggestions.
 */
object FuzzySearchMatcher {

    fun findBestMatches(
        query: String,
        candidates: List<WordListEntry>,
        maxResults: Int = 6
    ): List<WordListEntry> {
        val clean = query.trim().lowercase()
        if (clean.length < 3 || candidates.isEmpty()) return emptyList()

        val maxAllowedDistance = when {
            clean.length <= 4 -> 1
            clean.length <= 7 -> 2
            else -> 3
        }

        return candidates
            .asSequence()
            .distinctBy { it.id }
            .mapNotNull { entry ->
                val en = entry.english.lowercase()
                val uzTokens = entry.uzbekLatin.lowercase()
                    .split(',', ';', '/')
                    .map { it.trim() }
                    .filter { it.isNotEmpty() }

                val enDist = if (abs(en.length - clean.length) <= maxAllowedDistance + 1) {
                    damerauLevenshtein(clean, en)
                } else {
                    Int.MAX_VALUE
                }

                val bestUzDist = uzTokens.minOfOrNull { token ->
                    if (abs(token.length - clean.length) <= maxAllowedDistance + 1) {
                        damerauLevenshtein(clean, token)
                    } else {
                        Int.MAX_VALUE
                    }
                } ?: Int.MAX_VALUE

                val bestDist = min(enDist, bestUzDist)
                if (bestDist <= maxAllowedDistance) {
                    val samePrefixBonus = if (
                        en.startsWith(clean.take(2)) ||
                        uzTokens.any { it.startsWith(clean.take(2)) }
                    ) 0 else 1
                    Triple(entry, bestDist, samePrefixBonus)
                } else {
                    null
                }
            }
            .sortedWith(
                compareBy<Triple<WordListEntry, Int, Int>> { it.second }
                    .thenBy { it.third }
                    .thenBy { it.first.english.length }
            )
            .take(maxResults)
            .map { it.first }
            .toList()
    }

    fun damerauLevenshtein(a: String, b: String): Int {
        if (a == b) return 0
        if (a.isEmpty()) return b.length
        if (b.isEmpty()) return a.length

        val m = a.length
        val n = b.length
        val dp = Array(m + 1) { IntArray(n + 1) }
        for (i in 0..m) dp[i][0] = i
        for (j in 0..n) dp[0][j] = j

        for (i in 1..m) {
            for (j in 1..n) {
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                var best = min(
                    min(dp[i - 1][j] + 1, dp[i][j - 1] + 1),
                    dp[i - 1][j - 1] + cost
                )
                if (i > 1 && j > 1 && a[i - 1] == b[j - 2] && a[i - 2] == b[j - 1]) {
                    best = min(best, dp[i - 2][j - 2] + 1)
                }
                dp[i][j] = best
            }
        }
        return dp[m][n]
    }
}
