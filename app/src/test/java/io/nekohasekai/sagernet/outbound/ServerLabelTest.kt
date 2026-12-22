package io.nekohasekai.sagernet.outbound

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ServerLabelTest {
    @Test
    fun headingsInSubscriptionsAreLabels() {
        assertTrue(ServerLabel.isLabel("flozvpn", 443))
        assertTrue(ServerLabel.isLabel("0.0.0.0", 443))
        assertTrue(ServerLabel.isLabel("::", 443))
        assertTrue(ServerLabel.isLabel("[::]", 8443))
        assertTrue(ServerLabel.isLabel("example.com", 1))
        assertTrue(ServerLabel.isLabel("1.2.3.4", 0))
    }

    @Test
    fun realServersAreNot() {
        assertFalse(ServerLabel.isLabel("fin.th3web.com", 443))
        assertFalse(ServerLabel.isLabel("1.2.3.4", 443))
        assertFalse(ServerLabel.isLabel("2001:db8::1", 443))
        assertFalse(ServerLabel.isLabel("[2001:db8::1]", 443))
        assertFalse(ServerLabel.isLabel("localhost", 1080))
        assertFalse(ServerLabel.isLabel("127.0.0.1", 10808))
        // No address: a chain or a full config, not a heading.
        assertFalse(ServerLabel.isLabel("", 0))
    }
}
