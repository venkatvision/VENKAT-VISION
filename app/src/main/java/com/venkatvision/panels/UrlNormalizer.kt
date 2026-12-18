package com.venkatvision.panels

import java.net.URLEncoder

sealed interface NavTarget {
    data object Empty : NavTarget
    /** Only http/https are ever allowed; javascript:, file:, intent:, data: etc. are blocked. */
    data object Blocked : NavTarget
    data class Url(val value: String) : NavTarget
}

object UrlNormalizer {
    const val HOME = "https://duckduckgo.com/"
    private const val SEARCH = "https://duckduckgo.com/?q="

    private val blockedScheme = Regex("^(javascript|file|data|intent|content|about|blob|ftp|market):", RegexOption.IGNORE_CASE)
    private val hostLike = Regex("^(localhost|[^\\s/:?#]+\\.[a-z]{2,}|\\d{1,3}(\\.\\d{1,3}){3})(:\\d+)?([/?#]\\S*)?$", RegexOption.IGNORE_CASE)

    fun resolve(raw: String): NavTarget {
        val s = raw.trim()
        if (s.isEmpty()) return NavTarget.Empty
        val lower = s.lowercase()
        if (lower.startsWith("http://") || lower.startsWith("https://")) return NavTarget.Url(s)
        if (blockedScheme.containsMatchIn(s)) return NavTarget.Blocked
        if (hostLike.matches(s)) return NavTarget.Url("https://$s")
        return NavTarget.Url(SEARCH + URLEncoder.encode(s, "UTF-8"))
    }

    fun isAllowedScheme(scheme: String?): Boolean {
        val x = scheme?.lowercase()
        return x == "http" || x == "https"
    }
}
