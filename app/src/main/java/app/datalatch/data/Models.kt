package app.datalatch.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Which networks an app may use. */
enum class Rule {
    BOTH,
    WIFI_ONLY,
    BLOCKED;

    fun allows(net: NetType): Boolean = when (this) {
        BOTH -> true
        WIFI_ONLY -> net != NetType.MOBILE
        BLOCKED -> false
    }
}

enum class NetType { WIFI, MOBILE, NONE }

/**
 * The saved rule for one app. Apps with no row are allowed everywhere (BOTH).
 * [offline] is the Offline mode switch: it cuts mobile data on top of [rule]
 * until it is turned off again, without losing the saved rule.
 */
@Entity(tableName = "rules")
data class AppRule(
    @PrimaryKey val packageName: String,
    val rule: Rule = Rule.BOTH,
    val offline: Boolean = false,
) {
    fun effective(): Rule = if (offline && rule == Rule.BOTH) Rule.WIFI_ONLY else rule
}

/** How many connection attempts from one app were blocked on one day. */
@Entity(tableName = "block_stats", primaryKeys = ["day", "packageName"])
data class BlockStat(
    /** Days since 1970-01-01 in the phone's time zone. */
    val day: Long,
    val packageName: String,
    val count: Int,
)

/** Package names whose traffic must be blocked on [net], given these rules. */
fun blockedPackages(rules: List<AppRule>, net: NetType): Set<String> =
    rules.filterNot { it.effective().allows(net) }.mapTo(HashSet()) { it.packageName }
