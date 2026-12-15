package com.decoutkhanqindev.hoadang.feature.calendar.di

import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.calendar.CalendarViewModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.deceasedform.DeceasedFormArgs
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.model.eventform.EventFormArgs
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.dateconverter.DateConverterViewModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.deceasedform.DeceasedFormViewModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.eventform.EventFormViewModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.holidays.HolidaysViewModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.memorial.MemorialViewModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.memorials.MemorialsViewModel
import com.decoutkhanqindev.hoadang.feature.calendar.presentation.screens.portraitcrop.PortraitCropViewModel
import kotlinx.datetime.TimeZone
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val featureCalendarModule = module {
    viewModel {
        CalendarViewModel(
            observeMonthGridUseCase = get(),
            getCalendarDayUseCase = get(),
            observeDayItemsUseCase = get(),
            observeDayAnniversariesUseCase = get(),
            observeUpcomingUseCase = get(),
            observeAnniversariesUseCase = get(),
            portraitManager = get(),
            analytics = get(),
            clock = get(),
            timeZone = { TimeZone.currentSystemDefault() },
        )
    }
    viewModel { (direction: String) ->
        DateConverterViewModel(
            direction = direction,
            convertSolarToLunarUseCase = get(),
            convertLunarToSolarUseCase = get(),
            analytics = get(),
            clock = get(),
            timeZone = { TimeZone.currentSystemDefault() },
        )
    }
    viewModel {
        HolidaysViewModel(
            getHolidaysUseCase = get(),
            getContentInfoUseCase = get(),
            clock = get(),
            timeZone = { TimeZone.currentSystemDefault() },
        )
    }
    viewModel {
        MemorialsViewModel(
            observeAnniversariesUseCase = get(),
            observePersonalEventsUseCase = get(),
            deleteDeceasedUseCase = get(),
            restoreDeceasedUseCase = get(),
            deletePersonalEventUseCase = get(),
            restorePersonalEventUseCase = get(),
            portraitManager = get(),
            clock = get(),
            timeZone = { TimeZone.currentSystemDefault() },
        )
    }
    viewModel { (deceasedId: Long) ->
        MemorialViewModel(
            deceasedId = deceasedId,
            observeMemorialUseCase = get(),
            getAnniversaryPrayerUseCase = get(),
            observeOfferingChecklistUseCase = get(),
            toggleOfferingItemUseCase = get(),
            observeCustomOfferingsUseCase = get(),
            addCustomOfferingUseCase = get(),
            removeCustomOfferingUseCase = get(),
            saveDeceasedUseCase = get(),
            portraitManager = get(),
            clock = get(),
            timeZone = { TimeZone.currentSystemDefault() },
        )
    }
    viewModel { (args: DeceasedFormArgs) ->
        DeceasedFormViewModel(
            args = args,
            getDeceasedUseCase = get(),
            saveDeceasedUseCase = get(),
            previewAnniversaryUseCase = get(),
            convertLunarToSolarUseCase = get(),
            convertSolarToLunarUseCase = get(),
            portraitManager = get(),
            analytics = get(),
            clock = get(),
            timeZone = { TimeZone.currentSystemDefault() },
        )
    }
    viewModel { (sourcePath: String) ->
        PortraitCropViewModel(
            sourcePath = sourcePath,
            portraitManager = get(),
        )
    }
    viewModel { (args: EventFormArgs) ->
        EventFormViewModel(
            args = args,
            getPersonalEventUseCase = get(),
            savePersonalEventUseCase = get(),
            convertLunarToSolarUseCase = get(),
            convertSolarToLunarUseCase = get(),
            clock = get(),
            timeZone = { TimeZone.currentSystemDefault() },
        )
    }
}
