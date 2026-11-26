package app.datalatch.ui

import android.content.Context
import android.util.LruCache
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import app.datalatch.R
import app.datalatch.data.Rule
import app.datalatch.ui.theme.LocalRuleColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@get:DrawableRes
val Rule.icon: Int
    get() = when (this) {
        Rule.BOTH -> R.drawable.ic_rule_both
        Rule.WIFI_ONLY -> R.drawable.ic_rule_wifi
        Rule.BLOCKED -> R.drawable.ic_rule_blocked
    }

@get:StringRes
val Rule.label: Int
    get() = when (this) {
        Rule.BOTH -> R.string.rule_both
        Rule.WIFI_ONLY -> R.string.rule_wifi
        Rule.BLOCKED -> R.string.rule_blocked
    }

@Composable
fun Rule.color(): Color {
    val c = LocalRuleColors.current
    return when (this) {
        Rule.BOTH -> c.both
        Rule.WIFI_ONLY -> c.wifi
        Rule.BLOCKED -> c.blocked
    }
}

/** The small three-way control on each row of the app list. */
@Composable
fun RuleSelector(rule: Rule, onChange: (Rule) -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(2.dp)
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Rule.entries.forEach { r ->
            val selected = r == rule
            val name = stringResource(r.label)
            Box(
                Modifier
                    .size(width = 44.dp, height = 40.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (selected) r.color() else Color.Transparent)
                    .selectable(selected = selected, role = Role.RadioButton, onClick = { onChange(r) })
                    .semantics { contentDescription = name },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painterResource(r.icon), contentDescription = null, modifier = Modifier.size(18.dp),
                    tint = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/** The large version on the app detail screen, with words under each icon. */
@Composable
fun RuleCards(rule: Rule, onChange: (Rule) -> Unit) {
    // IntrinsicSize.Min + fillMaxHeight: all three cards take the height of the tallest,
    // so a label that wraps to two lines (common in Bangla) doesn't make one card bigger.
    Row(
        Modifier.fillMaxWidth().height(IntrinsicSize.Min).selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Rule.entries.forEach { r ->
            val selected = r == rule
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .selectable(selected = selected, role = Role.RadioButton, onClick = { onChange(r) }),
                shape = RoundedCornerShape(14.dp),
                color = if (selected) r.color() else MaterialTheme.colorScheme.surfaceContainer,
                border = if (selected) null else androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            ) {
                Column(
                    Modifier.fillMaxSize().padding(vertical = 12.dp, horizontal = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically),
                ) {
                    val fg = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                    Icon(painterResource(r.icon), null, tint = fg, modifier = Modifier.size(22.dp))
                    Text(
                        stringResource(r.label), color = fg, fontSize = 13.sp, lineHeight = 17.sp, textAlign = TextAlign.Center,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    )
                }
            }
        }
    }
}

@Composable
fun Card(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Surface(modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surfaceContainer) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp), content = content)
    }
}

@Composable
fun SectionLabel(@StringRes text: Int) {
    Text(
        stringResource(text).uppercase(),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(top = 8.dp, start = 4.dp),
    )
}

private object IconCache {
    private val cache = LruCache<String, ImageBitmap>(300)

    fun get(context: Context, pkg: String): ImageBitmap? = cache.get(pkg) ?: runCatching {
        context.packageManager.getApplicationIcon(pkg).toBitmap(96, 96).asImageBitmap()
    }.getOrNull()?.also { cache.put(pkg, it) }
}

@Composable
fun AppIcon(pkg: String?, size: Dp = 40.dp) {
    val context = LocalContext.current
    val bitmap by produceState<ImageBitmap?>(null, pkg) {
        val loaded = if (pkg == null) null else withContext(Dispatchers.IO) { IconCache.get(context, pkg) }
        value = loaded
    }
    val b = bitmap
    if (b != null) {
        Image(b, contentDescription = null, modifier = Modifier.size(size))
    } else {
        Box(Modifier.size(size).clip(RoundedCornerShape(10.dp)).background(MaterialTheme.colorScheme.surfaceVariant))
    }
}

fun formatBytes(bytes: Long): String = when {
    bytes >= 1L shl 30 -> "%.1f GB".format(bytes / (1L shl 30).toDouble())
    bytes >= 1L shl 20 -> "%.0f MB".format(bytes / (1L shl 20).toDouble())
    bytes >= 1L shl 10 -> "%.0f KB".format(bytes / (1L shl 10).toDouble())
    else -> "$bytes B"
}
