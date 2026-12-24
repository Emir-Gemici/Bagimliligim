package com.bagimliligim.app.data.remote

import com.bagimliligim.app.data.local.CigaretteBrandEntity
import com.bagimliligim.app.data.local.CigarettePriceEntity
import com.bagimliligim.app.data.local.ComparisonPriceEntity
import com.bagimliligim.app.domain.CatalogPolicy
import com.bagimliligim.app.domain.ComparisonRotation
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.io.IOException
import java.time.LocalDate

class CatalogSyncTest {
    private val now = 1_800_000_000_000L
    private val today = LocalDate.of(2027, 1, 15)

    private fun freshComparison(index: Int, available: Boolean = true, checkedAt: Long = now) = ComparisonPriceEntity(
        id = "item-$index",
        title = "Ürün $index",
        category = "Kahve molası",
        priceKurus = 15_000L,
        source = "IKEA Türkiye",
        url = "https://www.ikea.com.tr/urun/test-$index",
        checkedAt = checkedAt,
        available = available,
    )

    private fun freshPrice(index: Int, validFrom: String = today.toString(), observedAt: Long = now) = CigarettePriceEntity(
        id = "price-$index",
        brandId = "brand-$index",
        packPriceKurus = 12_000L,
        validFrom = validFrom,
        observedAt = observedAt,
        source = "Test",
        sourceUrl = "https://example.org/price-$index",
    )

    private fun freshBrand(index: Int) = CigaretteBrandEntity("brand-$index", "Brand $index", "Family")

    @Test fun `remote unreachable and direct sources failing throws honest error without caching`() = runTest {
        var persisted = 0
        var merchantCalls = 0
        var tobaccoCalls = 0
        val sync = CatalogSync(
            remoteConfigured = { true },
            fetchRemote = { throw IOException("Network unreachable") },
            persistRemote = { persisted++ },
            refreshMerchant = { merchantCalls++; throw IOException("IKEA down") },
            refreshTobacco = { tobaccoCalls++; throw IOException("News down") },
            clock = { now },
            todayProvider = { today },
        )
        try {
            sync.refresh(force = false)
            fail("Expected honest IllegalStateException when all sources fail")
        } catch (error: IllegalStateException) {
            assertEquals("Bazı fiyat kaynakları doğrulanamadı. Önceki kayıtlar korunuyor.", error.message)
        }
        assertEquals(0, persisted)
        assertEquals(1, merchantCalls)
        assertEquals(1, tobaccoCalls)

        // Failed refresh must not start the 1-hour throttle; immediate retry runs again.
        try {
            sync.refresh(force = false)
            fail("Expected immediate retry to run and fail again")
        } catch (_: IllegalStateException) { }
        assertEquals(2, merchantCalls)
        assertEquals(2, tobaccoCalls)
    }

    @Test fun `stale or unavailable remote comparisons fall back to direct merchant`() = runTest {
        var merchantCalls = 0
        var tobaccoCalls = 0
        val staleTime = now - ComparisonRotation.MAX_AGE_MILLIS - 1L
        val snapshot = RemoteCatalogSnapshot(
            brands = (1..10).map(::freshBrand),
            prices = (1..10).map { freshPrice(it) },
            comparisons = (1..9).map { freshComparison(it, checkedAt = staleTime) } +
                freshComparison(10, available = false, checkedAt = now),
        )
        val sync = CatalogSync(
            remoteConfigured = { true },
            fetchRemote = { snapshot },
            persistRemote = { },
            refreshMerchant = { merchantCalls++; throw IOException("Merchant unavailable") },
            refreshTobacco = { tobaccoCalls++; 10 },
            clock = { now },
            todayProvider = { today },
        )
        try {
            sync.refresh()
            fail("Expected failure when stale remote forces merchant fallback that fails")
        } catch (_: IllegalStateException) { }
        assertEquals(1, merchantCalls)
        assertEquals(0, tobaccoCalls)
    }

    @Test fun `stale or future-dated remote tobacco prices fall back to direct tobacco`() = runTest {
        var merchantCalls = 0
        var tobaccoCalls = 0
        val staleObserved = now - CatalogPolicy.MAX_TOBACCO_AGE_MILLIS - 1L
        val snapshot = RemoteCatalogSnapshot(
            brands = (1..10).map(::freshBrand),
            prices = (1..5).map { freshPrice(it, observedAt = staleObserved) } +
                (6..10).map { freshPrice(it, validFrom = today.plusDays(1).toString(), observedAt = now) },
            comparisons = (1..10).map { freshComparison(it) },
        )
        val sync = CatalogSync(
            remoteConfigured = { true },
            fetchRemote = { snapshot },
            persistRemote = { },
            refreshMerchant = { merchantCalls++; 10 },
            refreshTobacco = { tobaccoCalls++; throw IOException("Tobacco feed unavailable") },
            clock = { now },
            todayProvider = { today },
        )
        try {
            sync.refresh()
            fail("Expected failure when stale tobacco remote forces fallback that fails")
        } catch (_: IllegalStateException) { }
        assertEquals(0, merchantCalls)
        assertEquals(1, tobaccoCalls)
    }

    @Test fun `fresh remote coverage skips fallbacks and throttles non-forced refresh for one hour`() = runTest {
        var currentTime = now
        var remoteCalls = 0
        var persisted = 0
        var merchantCalls = 0
        var tobaccoCalls = 0
        val snapshot = RemoteCatalogSnapshot(
            brands = (1..10).map(::freshBrand),
            prices = (1..10).map { freshPrice(it, observedAt = now) },
            comparisons = (1..10).map { freshComparison(it, checkedAt = now) },
        )
        val sync = CatalogSync(
            remoteConfigured = { true },
            fetchRemote = { remoteCalls++; snapshot },
            persistRemote = { persisted++ },
            refreshMerchant = { merchantCalls++; 8 },
            refreshTobacco = { tobaccoCalls++; 12 },
            clock = { currentTime },
            todayProvider = { today },
        )
        sync.refresh(force = false)
        assertEquals(1, remoteCalls)
        assertEquals(1, persisted)
        assertEquals(0, merchantCalls)
        assertEquals(0, tobaccoCalls)

        // Within 1 hour: throttled
        currentTime = now + 59 * 60 * 1000L
        sync.refresh(force = false)
        assertEquals(1, remoteCalls)

        // Force bypasses throttle
        sync.refresh(force = true)
        assertEquals(2, remoteCalls)

        // After 1 hour: runs again
        currentTime += 60 * 60 * 1000L
        sync.refresh(force = false)
        assertEquals(3, remoteCalls)
    }

    @Test fun `unconfigured remote runs direct sources and fails honestly if one fails`() = runTest {
        var remoteCalls = 0
        var merchantCalls = 0
        var tobaccoCalls = 0
        var failTobacco = true
        val sync = CatalogSync(
            remoteConfigured = { false },
            fetchRemote = { remoteCalls++; error("Should not be called") },
            persistRemote = { error("Should not persist") },
            refreshMerchant = { merchantCalls++; 8 },
            refreshTobacco = {
                tobaccoCalls++
                if (failTobacco) throw IOException("Source offline") else 12
            },
            clock = { now },
            todayProvider = { today },
        )
        try {
            sync.refresh()
            fail("Expected error when tobacco fails")
        } catch (_: IllegalStateException) { }
        assertEquals(0, remoteCalls)
        assertEquals(1, merchantCalls)
        assertEquals(1, tobaccoCalls)

        failTobacco = false
        sync.refresh()
        assertEquals(2, merchantCalls)
        assertEquals(2, tobaccoCalls)
    }

    @Test fun `cancellation exception is rethrown from remote and direct sources`() = runTest {
        val remoteCancelled = CatalogSync(
            remoteConfigured = { true },
            fetchRemote = { throw CancellationException("cancelled") },
            persistRemote = { },
            refreshMerchant = { 0 },
            refreshTobacco = { 0 },
        )
        try {
            remoteCancelled.refresh()
            fail("Expected CancellationException from remote")
        } catch (_: CancellationException) { }

        val directCancelled = CatalogSync(
            remoteConfigured = { false },
            fetchRemote = { error("Unused") },
            persistRemote = { },
            refreshMerchant = { throw CancellationException("cancelled") },
            refreshTobacco = { 0 },
        )
        try {
            directCancelled.refresh()
            fail("Expected CancellationException from direct source")
        } catch (_: CancellationException) { }
    }

    @Test fun `merchant source allowlist enforces https, host, path, port, and no credentials`() {
        assertEquals("IKEA Türkiye", MerchantSource.name("https://www.ikea.com.tr/urun/ikea-365--cam-kupa-90279724"))
        assertEquals("Kitapyurdu", MerchantSource.name("https://www.kitapyurdu.com/kitap/ornek-kitap/12345.html"))
        assertNull(MerchantSource.name("http://www.ikea.com.tr/urun/test"))
        assertNull(MerchantSource.name("https://www.ikea.com.tr.evil.test/urun/test"))
        assertNull(MerchantSource.name("https://user:pass@www.ikea.com.tr/urun/test"))
        assertNull(MerchantSource.name("https://www.ikea.com.tr:8443/urun/test"))
        assertNull(MerchantSource.name("https://www.kitapyurdu.com/account/"))
        assertNull(MerchantSource.name("https://www.kitapyurdu.com.evil.test/kitap/test/1.html"))
    }

    @Test fun `tobacco article discovery deduplicates, caps at three, and rejects spoofed hosts`() {
        val u1 = "https://www.medyaradar.net/guncel-sigara-fiyatlari-1-haberi-101"
        val u2 = "https://www.medyaradar.net/zamli-sigara-fiyatlari-2-haberi-102"
        val u3 = "https://www.medyaradar.net/yeni-sigara-listesi-3-haberi-103"
        val u4 = "https://www.medyaradar.net/ek-sigara-listesi-4-haberi-104"
        val evil = "https://www.medyaradar.net.evil.test/sigara-haberi-999"
        val html = """
            <a href="$u1">1</a>
            <a href="$evil">Evil</a>
            <a href="$u1">Dup</a>
            <a href="$u2">2</a>
            <a href="$u3">3</a>
            <a href="$u4">4</a>
        """.trimIndent()
        assertEquals(listOf(u1, u2, u3), TobaccoPriceParser.articleUrls(html))
    }

    @Test fun `catalog policy enforces freshness, availability, future-date, and budget boundaries`() {
        assertTrue(CatalogPolicy.isAffordableFreshComparison(true, now - ComparisonRotation.MAX_AGE_MILLIS, 10_000L, 100_000_000L, now))
        assertFalse(CatalogPolicy.isAffordableFreshComparison(true, now - ComparisonRotation.MAX_AGE_MILLIS - 1L, 10_000L, 100_000_000L, now))
        assertFalse(CatalogPolicy.isAffordableFreshComparison(true, now + 1L, 10_000L, 100_000_000L, now))
        assertFalse(CatalogPolicy.isAffordableFreshComparison(false, now, 10_000L, 100_000_000L, now))
        assertFalse(CatalogPolicy.isAffordableFreshComparison(true, now, 0L, 100_000_000L, now))
        assertFalse(CatalogPolicy.isAffordableFreshComparison(true, now, 10_001L, 100_000_000L, now))

        assertTrue(CatalogPolicy.isFreshTobaccoPrice(today.toString(), now - CatalogPolicy.MAX_TOBACCO_AGE_MILLIS, today.toString(), now))
        assertFalse(CatalogPolicy.isFreshTobaccoPrice(today.toString(), now - CatalogPolicy.MAX_TOBACCO_AGE_MILLIS - 1L, today.toString(), now))
        assertFalse(CatalogPolicy.isFreshTobaccoPrice(today.plusDays(1).toString(), now, today.toString(), now))
        assertFalse(CatalogPolicy.isFreshTobaccoPrice(today.toString(), now + 1L, today.toString(), now))
    }
}
