package app.datalatch.vpn

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import app.datalatch.data.NetType
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged

/**
 * Tells whether the phone is on Wi-Fi or mobile data right now.
 *
 * It watches the real networks only (not our own VPN), and counts Wi-Fi only
 * when Android has confirmed it reaches the internet. On Wi-Fi with no
 * internet, Android sends traffic over mobile data, so we report MOBILE.
 */
class NetworkMonitor(context: Context) {
    private val cm = context.getSystemService(ConnectivityManager::class.java)

    val netType: Flow<NetType> = callbackFlow {
        val networks = HashMap<Network, NetworkCapabilities>()
        fun publish() {
            trySend(classify(synchronized(networks) { networks.values.toList() }))
        }
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onCapabilitiesChanged(network: Network, caps: NetworkCapabilities) {
                synchronized(networks) { networks[network] = caps }
                publish()
            }

            override fun onLost(network: Network) {
                synchronized(networks) { networks.remove(network) }
                publish()
            }
        }
        val request = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .addCapability(NetworkCapabilities.NET_CAPABILITY_NOT_VPN)
            .build()
        cm.registerNetworkCallback(request, callback)
        publish()
        awaitClose { cm.unregisterNetworkCallback(callback) }
    }.distinctUntilChanged()

    companion object {
        fun classify(all: List<NetworkCapabilities>): NetType {
            fun NetworkCapabilities.isWifi() =
                hasTransport(NetworkCapabilities.TRANSPORT_WIFI) || hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
            val cellular = all.any { it.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) }
            val wifiWorking = all.any { it.isWifi() && it.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) }
            return when {
                wifiWorking -> NetType.WIFI
                cellular -> NetType.MOBILE
                all.any { it.isWifi() } -> NetType.WIFI
                else -> NetType.NONE
            }
        }
    }
}
