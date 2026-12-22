package io.nekohasekai.sagernet.outbound

/**
 * Subscriptions often carry entries that are not servers at all but headings for the list: "🔻 Reserve servers 🔻",
 * "Expires 01.12", "Support: @someone". They point at no real address — a single word such as `flozvpn`, `0.0.0.0` or
 * `::`, or port 0 or 1 — and often carry a made-up SNI. They are imported quietly (their address checks would only be
 * noise) and shown as headings, not as servers to choose or ping.
 */
object ServerLabel {
    fun isLabel(outbound: Outbound): Boolean = isLabel(outbound.server, outbound.serverPort)

    fun isLabel(server: String, port: Int): Boolean {
        val host = server.trim().removePrefix("[").removeSuffix("]").lowercase()
        // No address at all belongs to entries that are not servers (a chain, a full config): not a heading.
        if (host.isEmpty()) return false
        if (port in 0..1) return true
        if (host == "0.0.0.0" || host == "::") return true
        if (host == "localhost") return false
        // A real server is a domain with a dot, or an IP address.
        return '.' !in host && ':' !in host
    }
}
