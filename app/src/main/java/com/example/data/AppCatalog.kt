package com.example.data

data class CatalogApp(
    val packageName: String,
    val displayName: String,
    val category: String, // "emergency" or "blocked"
    val iconRes: Int = 0
)

object AppCatalog {
    val curatedApps = listOf(
        // Default Emergency Apps (Communication, Payments, Utility)
        CatalogApp("com.whatsapp", "WhatsApp", "emergency"),
        CatalogApp("com.phonepe.app", "PhonePe", "emergency"),
        CatalogApp("org.telegram.messenger", "Telegram", "emergency"),
        CatalogApp("com.truecaller", "Truecaller", "emergency"),
        CatalogApp("com.google.android.dialer", "Phone (Dialer)", "emergency"),
        CatalogApp("com.google.android.apps.messaging", "Messages", "emergency"),
        CatalogApp("com.google.android.gm", "Gmail", "emergency"),
        CatalogApp("com.google.android.apps.maps", "Google Maps", "emergency"),
        CatalogApp("com.google.android.calculator", "Calculator", "emergency"),
        CatalogApp("com.android.chrome", "Chrome Browser", "emergency"),
        CatalogApp("com.google.android.calendar", "Google Calendar", "emergency"),

        // Default Blocked Apps (Social, Video, Distraction)
        CatalogApp("com.instagram.android", "Instagram", "blocked"),
        CatalogApp("com.google.android.youtube", "YouTube", "blocked"),
        CatalogApp("com.zhiliaoapp.musically", "TikTok", "blocked"),
        CatalogApp("com.snapchat.android", "Snapchat", "blocked"),
        CatalogApp("com.facebook.katana", "Facebook", "blocked"),
        CatalogApp("com.reddit.frontpage", "Reddit", "blocked"),
        CatalogApp("com.twitter.android", "X (Twitter)", "blocked"),
        CatalogApp("com.netflix.mediaclient", "Netflix", "blocked"),
        CatalogApp("com.amazon.avod.thirdpartyclient", "Prime Video", "blocked"),
        CatalogApp("com.disney.disneyplus", "Disney+", "blocked"),
        CatalogApp("com.spotify.music", "Spotify", "blocked"),
        CatalogApp("com.discord", "Discord", "blocked"),
        CatalogApp("com.pinterest", "Pinterest", "blocked"),
        CatalogApp("com.twitch.android.app", "Twitch", "blocked"),
        CatalogApp("tv.twitch.android.app", "Twitch Live", "blocked"),
        CatalogApp("com.linkedin.android", "LinkedIn", "blocked")
    )

    fun getDefaultEmergencyPackages(): Set<String> {
        return curatedApps.filter { it.category == "emergency" }.map { it.packageName }.toSet()
    }

    fun getDefaultBlockedPackages(): Set<String> {
        return curatedApps.filter { it.category == "blocked" }.map { it.packageName }.toSet()
    }
}
