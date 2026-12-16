package com.venkatvision.panels

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UrlNormalizerTest {
    private fun url(s: String) = (UrlNormalizer.resolve(s) as NavTarget.Url).value

    @Test fun blankIsEmpty() = assertEquals(NavTarget.Empty, UrlNormalizer.resolve("   "))
    @Test fun httpsKept() = assertEquals("https://example.com/a", url("https://example.com/a"))
    @Test fun httpKeptWhenTyped() = assertEquals("http://example.com", url("http://example.com"))
    @Test fun bareDomainGetsHttps() = assertEquals("https://kotlinlang.org/docs", url("kotlinlang.org/docs"))
    @Test fun localhostWithPort() = assertEquals("https://localhost:8080", url("localhost:8080"))
    @Test fun textBecomesSearch() = assertEquals("https://duckduckgo.com/?q=hello+world", url("hello world"))
    @Test fun searchEncodesSpecials() = assertEquals("https://duckduckgo.com/?q=a%26b+c", url("a&b c"))

    @Test fun dangerousSchemesBlocked() {
        listOf("javascript:alert(1)", "file:///etc/passwd", "data:text/html,hi", "intent://x#Intent;end", "content://x", "JAVASCRIPT:alert(1)", "about:blank")
            .forEach { assertEquals(it, NavTarget.Blocked, UrlNormalizer.resolve(it)) }
    }

    @Test fun allowedSchemes() {
        assertTrue(UrlNormalizer.isAllowedScheme("https"))
        assertTrue(UrlNormalizer.isAllowedScheme("HTTP"))
        assertFalse(UrlNormalizer.isAllowedScheme("intent"))
        assertFalse(UrlNormalizer.isAllowedScheme(null))
    }
}
