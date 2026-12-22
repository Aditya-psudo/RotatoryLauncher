package com.rotarylauncher.feature.notepad

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NotepadChecklistHelperTest {

    @Test
    fun `extractChecklistLines parses checked and unchecked items and toggles cleanly`() {
        val body = "Groceries\n- [ ] Milk\n- [x] Coffee\nNotes"
        val items = NotepadChecklistHelper.extractChecklistLines(body)
        assertEquals(2, items.size)
        assertFalse(items[0].checked)
        assertEquals("Milk", items[0].text)
        assertTrue(items[1].checked)
        assertEquals("Coffee", items[1].text)

        val toggled = NotepadChecklistHelper.toggleLine(body, items[0].lineIndex)
        assertTrue(toggled.contains("- [x] Milk"))

        val toggledBack = NotepadChecklistHelper.toggleLine(toggled, items[0].lineIndex)
        assertTrue(toggledBack.contains("- [ ] Milk"))
    }

    @Test
    fun `interactive lines and add remove work on plain and empty notes`() {
        val plain = "Buy milk\nCall mom"
        val interactive = NotepadChecklistHelper.extractInteractiveLines(plain)
        assertEquals(2, interactive.size)
        assertFalse(interactive[0].checked)
        assertEquals("Buy milk", interactive[0].text)

        val checked = NotepadChecklistHelper.toggleLine(plain, 0)
        assertEquals("- [x] Buy milk\nCall mom", checked)
        assertEquals(2, NotepadChecklistHelper.extractInteractiveLines(checked).size)

        val added = NotepadChecklistHelper.addChecklistItem("", "First task")
        assertEquals("- [ ] First task", added)

        val addedMore = NotepadChecklistHelper.addChecklistItem(added, "Second task")
        assertEquals("- [ ] First task\n- [ ] Second task", addedMore)

        val removed = NotepadChecklistHelper.removeLine(addedMore, 0)
        assertEquals("- [ ] Second task", removed)
    }
}
