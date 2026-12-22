package com.rotarylauncher.feature.notepad

data class ChecklistLine(
    val lineIndex: Int,
    val checked: Boolean,
    val text: String
)

object NotepadChecklistHelper {
    private val uncheckedRegex = Regex("""^(\s*-\s*)\[\s*](\s*.*)$""")
    private val checkedRegex = Regex("""^(\s*-\s*)\[[xX]](\s*.*)$""")

    fun extractChecklistLines(body: String): List<ChecklistLine> {
        return body.lines().mapIndexedNotNull { idx, line ->
            uncheckedRegex.matchEntire(line)?.let { m ->
                ChecklistLine(idx, checked = false, text = m.groupValues[2].trim())
            } ?: checkedRegex.matchEntire(line)?.let { m ->
                ChecklistLine(idx, checked = true, text = m.groupValues[2].trim())
            }
        }
    }

    /**
     * Returns all checklist items plus any plain non-blank note lines so toggling
     * checklist mode on any note immediately exposes interactive checkboxes.
     */
    fun extractInteractiveLines(body: String): List<ChecklistLine> {
        if (body.isEmpty()) return emptyList()
        return body.lines().mapIndexedNotNull { idx, line ->
            uncheckedRegex.matchEntire(line)?.let { m ->
                ChecklistLine(idx, checked = false, text = m.groupValues[2].trim())
            } ?: checkedRegex.matchEntire(line)?.let { m ->
                ChecklistLine(idx, checked = true, text = m.groupValues[2].trim())
            } ?: line.trim().takeIf { it.isNotEmpty() }?.let { trimmed ->
                ChecklistLine(idx, checked = false, text = trimmed)
            }
        }
    }

    fun toggleLine(body: String, lineIndex: Int): String {
        val lines = body.lines().toMutableList()
        if (lineIndex !in lines.indices) return body
        val line = lines[lineIndex]
        lines[lineIndex] = when {
            uncheckedRegex.matches(line) -> uncheckedRegex.replace(line, "$1[x]$2")
            checkedRegex.matches(line) -> checkedRegex.replace(line, "$1[ ]$2")
            line.isNotBlank() -> "- [x] ${line.trim()}"
            else -> line
        }
        return lines.joinToString("\n")
    }

    fun addChecklistItem(body: String, itemText: String): String {
        val trimmed = itemText.trim()
        if (trimmed.isEmpty()) return body
        val prefix = if (body.isBlank() || body.endsWith("\n")) "" else "\n"
        val base = if (body.isBlank()) "" else body
        return "$base$prefix- [ ] $trimmed"
    }

    fun removeLine(body: String, lineIndex: Int): String {
        val lines = body.lines().toMutableList()
        if (lineIndex !in lines.indices) return body
        lines.removeAt(lineIndex)
        return lines.joinToString("\n")
    }

    fun appendChecklistItem(body: String): String {
        val prefix = if (body.isEmpty() || body.endsWith("\n")) "" else "\n"
        return "$body$prefix- [ ] "
    }
}
