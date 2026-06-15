package com.example.vpnapi

data class VpnServer(
    val id: String,
    val countryName: String,
    val city: String,
    val flagEmoji: String,
    val ipAddress: String,
    val basePing: Int,
    val loadPercent: Int,
    val isPremium: Boolean = false
) {
    // Dynamically calculate actual ping based on small random jitter of simulation
    fun getRandomPing(): Int {
        val jitter = (-5..5).random()
        return (basePing + jitter).coerceAtLeast(10)
    }

    companion object {
        val DEFAULT_SERVERS = listOf(
            VpnServer("us_ny", "United States", "New York", "🇺🇸", "104.244.42.1", 38, 42),
            VpnServer("us_sf", "United States", "San Francisco", "🇺🇸", "198.51.100.82", 65, 58),
            VpnServer("uk_lon", "United Kingdom", "London", "🇬🇧", "109.224.11.12", 74, 38),
            VpnServer("de_fra", "Germany", "Frankfurt", "🇩🇪", "80.241.218.42", 82, 31),
            VpnServer("nl_ams", "Netherlands", "Amsterdam", "🇳🇱", "46.19.38.12", 71, 25),
            VpnServer("sg_sin", "Singapore", "Changi", "🇸🇬", "192.0.2.222", 92, 53),
            VpnServer("jp_tok", "Japan", "Tokyo", "🇯🇵", "203.0.113.84", 114, 69)
        )
    }
}
