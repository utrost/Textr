package de.utrost.textr

data class NavigationPosition(val mode: DisplayMode, val scroll: Int, val query: String = "", val searching: Boolean = false,
    val sourceSearch: SourceSearchOptions = SourceSearchOptions())

/** Session-only, bounded locations; no source contents or persisted search queries. */
class ReadingNavigation {
    private data class History(val fingerprint: String, val positions: ArrayDeque<NavigationPosition> = ArrayDeque(),
        val forward: ArrayDeque<NavigationPosition> = ArrayDeque())
    private val documents = linkedMapOf<String, History>()
    fun bind(key: String, fingerprint: String) {
        val previous = documents.remove(key)
        documents[key] = previous?.takeIf { it.fingerprint == fingerprint } ?: History(fingerprint)
        while (documents.size > 5) documents.remove(documents.keys.first())
    }
    fun push(key: String, position: NavigationPosition) {
        val history = documents[key] ?: return
        val positions = history.positions
        if (positions.lastOrNull() != position) positions.addLast(position)
        while (positions.size > 20) positions.removeFirst()
        history.forward.clear()
    }
    fun hasPrevious(key: String) = documents[key]?.positions?.isNotEmpty() == true
    fun hasNext(key: String) = documents[key]?.forward?.isNotEmpty() == true
    fun back(key: String, current: NavigationPosition): NavigationPosition? {
        val history = documents[key] ?: return null
        val previous = history.positions.removeLastOrNull() ?: return null
        if (previous != current) history.forward.addLast(current)
        while (history.forward.size > 20) history.forward.removeFirst()
        return previous
    }
    fun next(key: String, current: NavigationPosition): NavigationPosition? {
        val history = documents[key] ?: return null
        val destination = history.forward.removeLastOrNull() ?: return null
        if (destination != current) history.positions.addLast(current)
        while (history.positions.size > 20) history.positions.removeFirst()
        return destination
    }
    fun pop(key: String) = documents[key]?.positions?.removeLastOrNull()
    fun clear(key: String) { documents.remove(key) }
}

object RecentFiltering {
    fun filter(files: List<RecentFile>, query: String, kind: FileKind?): List<RecentFile> = files.filter {
        it.name.contains(query, ignoreCase = true) && (kind == null || (it.reading.format ?: it.knownFormat ?: TextDocuments.kind(it.name, null)) == kind)
    }.sortedWith(compareByDescending<RecentFile> { it.pinned }.thenByDescending { it.openedAt })
}
