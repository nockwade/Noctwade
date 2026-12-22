package io.nekohasekai.sagernet.ui.noctwade

import android.content.Context

/** Persist only explicit folds, never a search, a favorite filter or a subscription URL. */
internal class ServerListState(context: Context) {
    private val prefs = ServerListOrder.prefs(context)
    private val key = "collapsed_groups"
    private val transient = mutableSetOf<Long>()
    private var collapsed = read()

    private fun read() = prefs.getStringSet(key, null).orEmpty().mapNotNullTo(mutableSetOf()) { it.toLongOrNull() }

    fun reload() { collapsed = read() }
    fun resetFilter() = transient.clear()
    fun expanded(id: Long, filtering: Boolean) = id !in (if (filtering) transient else collapsed)

    fun toggle(id: Long, filtering: Boolean) {
        if (!filtering) reload() // The Home sheet and the full list share the same preference.
        val set = if (filtering) transient else collapsed
        if (!set.add(id)) set.remove(id)
        if (!filtering) prefs.edit().putStringSet(key, set.mapTo(mutableSetOf()) { it.toString() }).apply()
    }

    fun matches(rows: List<ServerListItem.Server>, needle: String, favoritesOnly: Boolean) =
        rows.filter { (!favoritesOnly || it.favorite && !it.label) && needle in it.search }
}
