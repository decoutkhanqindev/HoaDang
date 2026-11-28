package com.decoutkhanqindev.hoadang.core.domain.usecase.memorial

import com.decoutkhanqindev.hoadang.core.domain.fake.FakePersonalEventRepository
import com.decoutkhanqindev.hoadang.core.domain.model.EventDate
import com.decoutkhanqindev.hoadang.core.domain.model.EventReminder
import com.decoutkhanqindev.hoadang.core.domain.model.PersonalEvent
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ObservePersonalEventsUseCaseTest {
    private val personalEventRepository = FakePersonalEventRepository()
    private val useCase = ObservePersonalEventsUseCase(personalEventRepository)

    @Test
    fun `yearly and non yearly events sorted correctly`() = runTest {
        val today = LocalDate(2026, 12, 8)
        val event1 = PersonalEvent(
            id = 1,
            title = "Su kien hang nam",
            date = EventDate.Solar(LocalDate(2026, 12, 25)),
            isYearly = true,
            reminder = EventReminder()
        )
        val event2 = PersonalEvent(
            id = 2,
            title = "Su kien mot lan",
            date = EventDate.Solar(LocalDate(2026, 11, 1)),
            isYearly = false,
            reminder = EventReminder()
        )
        personalEventRepository.setEvents(listOf(event1, event2))

        val result = useCase(today).first()

        assertEquals(2, result.size)
        val past = result.filter { it.isPast }
        val upcoming = result.filter { !it.isPast }
        assertTrue(past.all { !it.event.isYearly })
        assertTrue(upcoming.all { !it.isPast })
    }

    @Test
    fun `past non yearly event at end sorted by nextDate descending`() = runTest {
        val today = LocalDate(2026, 12, 8)
        val pastEvent1 = PersonalEvent(
            id = 1,
            title = "Su kien cu 1",
            date = EventDate.Solar(LocalDate(2026, 10, 15)),
            isYearly = false,
            reminder = EventReminder()
        )
        val pastEvent2 = PersonalEvent(
            id = 2,
            title = "Su kien cu 2",
            date = EventDate.Solar(LocalDate(2026, 11, 20)),
            isYearly = false,
            reminder = EventReminder()
        )
        personalEventRepository.setEvents(listOf(pastEvent1, pastEvent2))

        val result = useCase(today).first()

        assertEquals(2, result.size)
        assertTrue(result.all { it.isPast })
        assertTrue(result[0].nextDate >= result[1].nextDate)
    }
}
