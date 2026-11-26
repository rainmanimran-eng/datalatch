package app.datalatch.vpn

/** The parts of a blocked packet we need to find out which app sent it. */
data class Flow(
    val protocol: Int,
    val src: ByteArray,
    val srcPort: Int,
    val dst: ByteArray,
    val dstPort: Int,
) {
    /** Same app, same connection: used to count each attempt only once. */
    val key: String
        get() = "$protocol|${src.joinToString(".")}|$srcPort|${dst.joinToString(".")}|$dstPort"

    override fun equals(other: Any?) = other is Flow && key == other.key
    override fun hashCode() = key.hashCode()
}

object PacketParser {
    const val TCP = 6
    const val UDP = 17
    private const val TCP_SYN = 0x02
    private const val TCP_ACK = 0x10

    /**
     * Returns the flow for a new connection attempt: a TCP SYN or a UDP packet.
     * Anything else (retransmits, ACKs, ICMP, IPv6 extension headers) gives null.
     */
    fun newConnection(buf: ByteArray, len: Int): Flow? {
        if (len < 20) return null
        val version = (buf[0].toInt() shr 4) and 0xF
        val protocol: Int
        val src: ByteArray
        val dst: ByteArray
        val payload: Int
        when (version) {
            4 -> {
                val ihl = (buf[0].toInt() and 0xF) * 4
                if (ihl < 20 || len < ihl + 8) return null
                protocol = buf[9].toInt() and 0xFF
                src = buf.copyOfRange(12, 16)
                dst = buf.copyOfRange(16, 20)
                payload = ihl
            }
            6 -> {
                if (len < 48) return null
                protocol = buf[6].toInt() and 0xFF
                src = buf.copyOfRange(8, 24)
                dst = buf.copyOfRange(24, 40)
                payload = 40
            }
            else -> return null
        }
        if (protocol != TCP && protocol != UDP) return null
        val srcPort = u16(buf, payload)
        val dstPort = u16(buf, payload + 2)
        if (protocol == TCP) {
            if (len < payload + 14) return null
            val flags = buf[payload + 13].toInt() and 0xFF
            if (flags and TCP_SYN == 0 || flags and TCP_ACK != 0) return null
        }
        return Flow(protocol, src, srcPort, dst, dstPort)
    }

    private fun u16(buf: ByteArray, at: Int) =
        ((buf[at].toInt() and 0xFF) shl 8) or (buf[at + 1].toInt() and 0xFF)
}
