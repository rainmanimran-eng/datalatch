package app.datalatch.vpn

import app.datalatch.data.AppRule
import app.datalatch.data.NetType
import app.datalatch.data.Rule
import app.datalatch.data.blockedPackages
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class PacketParserTest {

    private fun ipv4Tcp(flags: Int): ByteArray {
        val b = ByteArray(40)
        b[0] = 0x45 // IPv4, 20-byte header
        b[9] = 6 // TCP
        byteArrayOf(10, 111, 222.toByte(), 1).copyInto(b, 12)
        byteArrayOf(142.toByte(), 250.toByte(), 1, 1).copyInto(b, 16)
        b[20] = 0xC3.toByte(); b[21] = 0x50 // src port 50000
        b[22] = 0x01; b[23] = 0xBB.toByte() // dst port 443
        b[33] = flags.toByte()
        return b
    }

    @Test
    fun tcpSynIsANewConnection() {
        val f = PacketParser.newConnection(ipv4Tcp(0x02), 40)
        assertNotNull(f)
        assertEquals(6, f!!.protocol)
        assertEquals(50000, f.srcPort)
        assertEquals(443, f.dstPort)
    }

    @Test
    fun tcpSynAckAndPlainAckAreIgnored() {
        assertNull(PacketParser.newConnection(ipv4Tcp(0x12), 40))
        assertNull(PacketParser.newConnection(ipv4Tcp(0x10), 40))
    }

    @Test
    fun ipv6UdpIsANewConnection() {
        val b = ByteArray(48)
        b[0] = 0x60
        b[6] = 17
        b[40] = 0x30; b[41] = 0x39 // 12345
        b[42] = 0; b[43] = 53
        val f = PacketParser.newConnection(b, 48)
        assertEquals(17, f!!.protocol)
        assertEquals(53, f.dstPort)
    }

    @Test
    fun truncatedPacketsAreIgnored() {
        assertNull(PacketParser.newConnection(ipv4Tcp(0x02), 10))
        assertNull(PacketParser.newConnection(ByteArray(0), 0))
    }

    @Test
    fun rulesDecideWhoIsBlocked() {
        val rules = listOf(
            AppRule("spotify", Rule.BOTH, offline = true),
            AppRule("youtube", Rule.WIFI_ONLY),
            AppRule("temu", Rule.BLOCKED),
            AppRule("whatsapp", Rule.BOTH),
        )
        assertEquals(setOf("spotify", "youtube", "temu"), blockedPackages(rules, NetType.MOBILE))
        assertEquals(setOf("temu"), blockedPackages(rules, NetType.WIFI))
    }
}
