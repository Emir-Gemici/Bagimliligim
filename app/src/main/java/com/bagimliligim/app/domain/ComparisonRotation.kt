package com.bagimliligim.app.domain

/** Expired, future-dated or unavailable offers must never masquerade as current prices. */
object ComparisonRotation {
    const val MAX_AGE_MILLIS = 24 * 60 * 60 * 1000L
    fun fresh(checkedAt: Long, now: Long): Boolean = now - checkedAt in 0..MAX_AGE_MILLIS
    fun next(ids: List<String>, recentlyShown: List<String>): String? {
        if (ids.isEmpty()) return null
        val unseen = ids.filterNot { it in recentlyShown }
        return unseen.randomOrNull() ?: ids.filterNot { it == recentlyShown.lastOrNull() }.randomOrNull() ?: ids.first()
    }
}

/** Pure freshness and coverage rules shared by catalog sync and UI filters. */
object CatalogPolicy {
    const val MAX_TOBACCO_AGE_MILLIS = 14 * ComparisonRotation.MAX_AGE_MILLIS
    const val MIN_REMOTE_COVERAGE = 10

    fun isFreshComparison(available: Boolean, checkedAt: Long, now: Long): Boolean =
        available && ComparisonRotation.fresh(checkedAt, now)

    fun isAffordableFreshComparison(available: Boolean, checkedAt: Long, priceKurus: Long, costMicros: Long, now: Long): Boolean =
        isFreshComparison(available, checkedAt, now) && priceKurus > 0 && priceKurus * 10_000L <= costMicros

    fun isFreshTobaccoPrice(validFrom: String, observedAt: Long, today: String, now: Long): Boolean =
        validFrom <= today && now - observedAt in 0..MAX_TOBACCO_AGE_MILLIS
}
