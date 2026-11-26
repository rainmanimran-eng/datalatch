package app.datalatch.vpn

import android.content.Context
import android.net.ConnectivityManager
import android.os.Process
import app.datalatch.app
import app.datalatch.data.today
import java.net.InetAddress
import java.net.InetSocketAddress
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger

/**
 * Counts blocked connection attempts per app. Apps retry the same connection
 * many times, so each connection is counted once per [WINDOW_MS].
 */
class BlockCounter(private val context: Context) {
    private val cm = context.getSystemService(ConnectivityManager::class.java)
    private val pending = ConcurrentHashMap<String, AtomicInteger>()
    private val seen = object : LinkedHashMap<String, Long>(512, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, Long>) = size > 2000
    }
    private val packageCache = HashMap<Int, String?>()

    /** Called from the packet reader thread for every packet. */
    @Synchronized
    fun onPacket(buf: ByteArray, len: Int) {
        val flow = PacketParser.newConnection(buf, len) ?: return
        val now = System.currentTimeMillis()
        val last = seen[flow.key]
        if (last != null && now - last < WINDOW_MS) return
        seen[flow.key] = now
        val pkg = ownerPackage(flow) ?: return
        pending.getOrPut(pkg) { AtomicInteger() }.incrementAndGet()
    }

    private fun ownerPackage(flow: Flow): String? {
        val uid = try {
            cm.getConnectionOwnerUid(
                flow.protocol,
                InetSocketAddress(InetAddress.getByAddress(flow.src), flow.srcPort),
                InetSocketAddress(InetAddress.getByAddress(flow.dst), flow.dstPort),
            )
        } catch (_: Exception) {
            return null
        }
        if (uid == Process.INVALID_UID || uid == Process.myUid()) return null
        return packageCache.getOrPut(uid) { context.packageManager.getPackagesForUid(uid)?.firstOrNull() }
    }

    /** Saves the counts so far. */
    suspend fun flush() {
        if (pending.isEmpty()) return
        val day = today()
        val stats = context.app.db.stats()
        for (pkg in pending.keys.toList()) {
            val n = pending.remove(pkg)?.get() ?: continue
            if (n > 0) stats.add(day, pkg, n)
        }
        stats.deleteBefore(day - KEEP_DAYS)
    }

    private companion object {
        const val WINDOW_MS = 30_000L
        const val KEEP_DAYS = 60
    }
}
