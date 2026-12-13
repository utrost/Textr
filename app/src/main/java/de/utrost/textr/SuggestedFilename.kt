package de.utrost.textr

/** Suggestions for the system save picker. The user can always edit the result. */
object SuggestedFilename {
    private const val LIMIT = 120

    private fun stem(source: String): String {
        val leaf = source.substringAfterLast('/').substringAfterLast('\\')
        val base = if (leaf.startsWith('.')) leaf.trimStart('.') else leaf.substringBeforeLast('.', leaf)
        val cleaned = buildString {
            base.forEach { character ->
                append(if (character.isLetterOrDigit() || character in " .-_") character else '_')
            }
        }.trim(' ', '.', '-', '_')
        return cleaned.ifEmpty { "document" }
    }

    private fun finish(base: String, suffix: String): String {
        val available = LIMIT - suffix.length
        var short = base.take(available).trimEnd(' ', '.', '-', '_')
        if (short.lastOrNull()?.isHighSurrogate() == true) short = short.dropLast(1)
        return (short.ifEmpty { "document" }) + suffix
    }

    fun copy(source: String): String {
        val extension = if (source.substringAfterLast('.', "").lowercase() in setOf("md", "markdown", "mdown")) "md" else "txt"
        return finish(stem(source), "-copy.$extension")
    }

    fun markdown(source: String) = finish(stem(source), ".md")

    fun patch(left: String?, right: String?): String {
        // Leave room for both names even when the first input has a very long title.
        val first = left?.takeIf { it.isNotBlank() }?.let { stem(it).take(52).trimEnd(' ', '.', '-', '_') }
        val second = right?.takeIf { it.isNotBlank() }?.let { stem(it).take(52).trimEnd(' ', '.', '-', '_') }
        val base = when {
            first == null && second == null -> "changes"
            first == null -> "$second-changes"
            second == null || first == second -> "$first-changes"
            else -> "$first-to-$second"
        }
        return finish(base, ".patch")
    }
}
