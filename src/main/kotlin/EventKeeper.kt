package org.example
import java.io.BufferedReader
import java.io.InputStreamReader
import java.time.LocalDate
import java.time.LocalTime


class EventKeeper {
    private val events = mutableListOf<Event>()
    private val reader = BufferedReader(InputStreamReader(System.`in`))

    fun start() {
        loadFromFile()
        while (true) {
            showMenu()

            when (reader.readLine()) {
                "1" -> addEvent()
                "2" -> viewEvents()
                "3" -> deleteEvent()
                "4" -> updateEvent()
                "5" -> return
                else -> println("Invalid option. Try again.")
            }
        }
    }

    private fun showMenu() {
        println("\n===== EventKeeper Menu =====")
        println("1. Add Event")
        println("2. View Events")
        println("3. Delete Event")
        println("4. Update Events")
        println("5. Exit")
        print("Choose option: ")
    }

    private fun addEvent() {
        print("Enter title: ")
        val title = reader.readLine()

        print("Enter description: ")
        val description = reader.readLine()

//        print("Enter date (YYYY-MM-DD): ")
        val date = readDate()

//        print("Enter time (HH:MM): ")
        val time = readTime()

        if(hasConflict(date, time)){
            println("❌ Conflict! An event already exists at this date and time.")
            return
        }

        val event = Event(title, description, date, time)
        events.add(event)
        saveToFile()

        println("Event added successfully!")
    }

    private fun viewEvents() {
        if (events.isEmpty()) {
            println("No events found.")
            return
        }

        println("\n--- Your Events ---")
        events.forEachIndexed { index, event ->
            println("${index + 1}. ${event.title} - ${event.eventDate} ${event.eventTime}")
        }

    }

    private fun hasConflict(date: LocalDate, time: LocalTime): Boolean {
        return events.any { event ->
            event.eventDate == date && event.eventTime == time
        }
    }

    private fun deleteEvent() {
        if (events.isEmpty()) {
            println("No events to delete.")
            return
        }

        viewEvents()

        print("Enter event number to delete: ")
        val input = reader.readLine()

        try{
            val index = input.toInt() - 1

            if (index in events.indices) {
                val removed = events.removeAt(index)
                println("✅ Deleted: ${removed.title}")
            } else {
                println("Invalid event number.")
            }
        }catch (e: Exception) {
            println("Invalid number")
        }
    }
    private fun updateEvent() {
        if (events.isEmpty()) {
            println("No events to update.")
            return
        }

        viewEvents()

        print("Enter event number to update: ")
        val input = reader.readLine()

        try {
            val index = input.toInt() - 1

            if (index !in events.indices) {
                println("Invalid event number.")
                return
            }

            val event = events[index]

            print("New title (leave blank to keep '${event.title}'): ")
            val newTitle = reader.readLine()
            if (newTitle.isNotBlank()) {
                event.title = newTitle
            }

            print("New description (leave blank to keep current): ")
            val newDescription = reader.readLine()
            if (newDescription.isNotBlank()) {
                event.description = newDescription
            }

            println("Update date and time? (y/n)")
            if (reader.readLine().lowercase() == "y") {
                val newDate = readDate()
                val newTime = readTime()

                if (hasConflict(newDate, newTime)) {
                    println("❌ Conflict! Another event exists at this time.")
                    return
                }

                event.eventDate = newDate
                event.eventTime = newTime
                saveToFile()
            }


            println("✅ Event updated successfully!")

        } catch (e: Exception) {
            println("Please enter a valid number.")
        }
    }

    private fun readDate(): LocalDate {
        while (true) {
            print("Enter date (YYYY-MM-DD): ")
            val input = reader.readLine()

            try {
                return LocalDate.parse(input)
            } catch (e: Exception) {
                println("Invalid date format. Please use YYYY-MM-DD.")
            }
        }
    }

    private fun readTime(): LocalTime {
        while (true) {
            print("Enter time (HH:MM): ")
            val input = reader.readLine()

            try {
                return LocalTime.parse(input)
            } catch (e: Exception) {
                println("Invalid time format. Please use HH:MM.")
            }
        }
    }

    private val fileName = "event.txt"

    private fun saveToFile() {
        val file = java.io.File(fileName)

        file.printWriter().use { out ->
            events.forEach { event ->
                out.println("${event.title}|${event.description}|${event.eventDate}|${event.eventTime}")
            }
        }
    }

    private fun loadFromFile() {
        val file = java.io.File(fileName)

        if (!file.exists()) return

        file.forEachLine { line ->
            val parts = line.split("|")

            if (parts.size == 4) {
                val event = Event(
                    parts[0],
                    parts[1],
                    LocalDate.parse(parts[2]),
                    LocalTime.parse(parts[3])
                )
                events.add(event)
            }
        }
    }


}