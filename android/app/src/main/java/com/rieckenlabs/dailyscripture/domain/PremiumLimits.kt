package com.rieckenlabs.dailyscripture.domain

object PremiumLimits {
    const val FREE_FAVORITE_LIMIT = 12
    const val FREE_JOURNAL_LIMIT = 7
    const val FREE_COMPARE_PASSAGES = 1
    const val PREMIUM_COMPARE_PASSAGES = 5
    const val PRODUCT_ID = "com.rieckenlabs.dailyscripture.premium.lifetime"

    fun canAddFavorite(currentCount: Int, premium: Boolean): Boolean =
        premium || currentCount < FREE_FAVORITE_LIMIT

    fun canAddJournal(currentCount: Int, premium: Boolean, editingExisting: Boolean): Boolean =
        premium || editingExisting || currentCount < FREE_JOURNAL_LIMIT

    fun visibleCompareCount(premium: Boolean): Int =
        if (premium) PREMIUM_COMPARE_PASSAGES else FREE_COMPARE_PASSAGES

    fun lockedCompareCount(total: Int, premium: Boolean): Int =
        (total - visibleCompareCount(premium)).coerceAtLeast(0)
}
