package com.example.vpnapi

enum class VpnState {
    DISCONNECTED,
    CONNECTING,
    CONNECTED
}

enum class VpnProtocol(val displayName: String, val description: String) {
    WIREGUARD("WireGuard", "Modern, reliable, and high-performance UDP network tunnel."),
    OPEN_VPN_UDP("OpenVPN UDP", "Highly customizable open source protocol, optimized for speed."),
    OPEN_VPN_TCP("OpenVPN TCP", "Max stability protocols, works through strict firewalls.")
}
