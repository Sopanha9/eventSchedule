package org.example
import java.time.LocalDate
import java.time.LocalTime


data class Event (
    var title: String,
    var description: String,
    var eventDate: LocalDate,
    var eventTime: LocalTime
)

// using val because Events shouldn’t randomly change after creation.