package com.decoutkhanqindev.hoadang.core.platform

import com.decoutkhanqindev.hoadang.core.platform.reminder.ReminderDiff
import kotlin.test.Test
import kotlin.test.assertEquals

class ReminderDiffTest {
    @Test
    fun `a new plan sets the added one cancels the dropped one and leaves the same one alone`() {
        val scheduled = mapOf("keep" to "a", "drop" to "b")
        val planned = mapOf("keep" to "a", "add" to "c")

        assertEquals(ReminderDiff(toSchedule = setOf("add"), toCancel = setOf("drop")), ReminderDiff.of(scheduled, planned))
    }

    @Test
    fun `a reminder whose time or text changed is set again`() {
        val diff = ReminderDiff.of(mapOf("same_id" to "18:00"), mapOf("same_id" to "06:00"))

        assertEquals(setOf("same_id"), diff.toSchedule)
        assertEquals(emptySet(), diff.toCancel)
    }

    @Test
    fun `an empty plan cancels everything`() {
        assertEquals(ReminderDiff(emptySet(), setOf("a", "b")), ReminderDiff.of(mapOf("a" to "1", "b" to "2"), emptyMap()))
    }
}
