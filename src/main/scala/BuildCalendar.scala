import CalendarScene.{currentDate, filterSwitch, gridPane, switch}
import java.time.temporal.TemporalAdjusters
import java.time.{DayOfWeek, LocalDate}
import scala.collection.mutable.Buffer

/** Calculates the monthly and weekly calendar views for the UI. */
/** Adds sessions to the right days. */

class BuildCalendar:

  /** Two-dimensional arrays for storing days. */

  private val Mdays = Array.ofDim[Day](6, 7) // rows, columns
  private val Wdays = Array.ofDim[Day](7)

  var sessionBuffer = Buffer[Session]()

  /** By calling this method, the calendar view can be refreshed.*/

  def rebuild(): Unit = {

    gridPane.children.clear()

    val rows = if switch == "monthly" then 6 else 7
    val columns = 7
    val startingColumn = LocalDate.of(currentDate.getYear, currentDate.getMonthValue, 1).getDayOfWeek.getValue - 1
    val totalDays = currentDate.lengthOfMonth()


    /** MONTHLY VIEW: */

    if switch == "monthly" then {

      var tracker = 1
      val date = currentDate

    /** Add days into the array and panes into the calendar.*/
    
      for (row <- 0 until rows)
        for (column <- 0 until columns) do
          if column < startingColumn && row == 0 then None
          else if tracker <= totalDays then
            val day = new Day(tracker, date)
            Mdays(row)(column) = day
            gridPane.add(day.pane, column, row)
            tracker += 1

      /** Sessions are added into the days. */

      var filteredSessions = sessionBuffer.filter { s => (s.date.getYear == currentDate.getYear) && (s.date.getMonthValue == currentDate.getMonthValue)}
      if filterSwitch then filteredSessions = filteredSessions.filter(s => s.length > 60)
      for session <- filteredSessions do
        val (r, c) = getLocation(session.date)
        Mdays(r)(c).addSession(session)

    }

    /** WEEKLY VIEW: */

    else if switch == "weekly" then {

      var tracker = 0

      /** Calculates a sequence with each day that week. */
      val daysSeq = {
         val start = currentDate.`with`(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
         (0.toLong until 7.toLong).map(start.plusDays) }

      /** Adds days into the array and panes into the calendar. */
      
      for (column <- 0 until columns) do
        if tracker < 7 then

          val day0 = daysSeq(tracker) // Use the previously calculated sequence of weekdays.

          val day = new Day(day0.getDayOfMonth, day0)
          Wdays(column) = day
          gridPane.add(day.pane, column, 0)
          tracker += 1

      /** Sessions added to the days. */

      val filteredSessions = sessionBuffer.filter {s => daysSeq.contains(s.date)}
      for session <- filteredSessions do
        val c = daysSeq.indexOf(session.date)
        Wdays(c).addSession(session)

    }

  }

  /** Calculates the correct row and column values of a date, for the calendar. */
  
  def getLocation(date: LocalDate): (Int, Int) = {

    val dayNumber = date.getDayOfMonth
    val firstDayofMonth = LocalDate.of(date.getYear, date.getMonth, 1).getDayOfWeek.getValue
    val startCol = firstDayofMonth-1

    val index = dayNumber + startCol - 1
    val column = index % 7
    val row = index / 7

    (row, column) }