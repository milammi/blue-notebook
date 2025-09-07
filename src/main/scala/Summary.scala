import scalafx.scene.control.*
import scalafx.scene.control.Alert.AlertType
import java.time.LocalDate

/** User can obtain an overview of the month's practice amounts. */

class Summary:

  def openSummary(forDate: LocalDate): Unit = {

    val sessionsThisMonth = CalendarScene.instance.sessionBuffer.filter(s => s.date.getYear == forDate.getYear && s.date.getMonth == forDate.getMonth)

    /** Returns minutes as minutes+hours. */

    def help(minutes: Int): (String, String) = ( (minutes/60).toString, (minutes % 60).toString )

    /** Note: the "-" symbols don't show in UI, but they prevent any calculations from trying to be made
     * if there are no sessions for this month. */

    val averageHours: String =
      if sessionsThisMonth.nonEmpty then {
      val minutes = sessionsThisMonth.map(s => s.length).sum / sessionsThisMonth.length
      "Average daily practice time: " + help(minutes)._1 + " hours " + help(minutes)._2 + " minutes" }
      else "-"

    val shortestTime: String =
      if sessionsThisMonth.nonEmpty then {
      val minutes = sessionsThisMonth.map(s => s.length).min
      "Shortest practice time: " + help(minutes)._1 + " hours " + help(minutes)._2 + " minutes" }
      else "-"

    val longestTime: String =
      if sessionsThisMonth.nonEmpty then {
      val minutes = sessionsThisMonth.map(s => s.length).max
      "Longest practice time: " + help(minutes)._1 + " hours " + help(minutes)._2 + " minutes" }
      else "-"

    val daysPracticing: String =
      val practiceDays = sessionsThisMonth.map(s => s.date).distinct
      val number = practiceDays.length
      "Days practiced: " + number

    val altogether: String =
      val minutes = sessionsThisMonth.map(s => s.length).sum
      "Whole time spent practicing: " + help(minutes)._1 + " hours " + help(minutes)._2 + " minutes"

    val alert = new Alert(AlertType.Information) {
    title = "Monthly practice summary"
    headerText = "SUMMARY " + forDate.getMonth + " " + forDate.getYear
    contentText =
      if sessionsThisMonth.nonEmpty then (daysPracticing + "\n\n" + altogether + "\n\n" + averageHours + "\n\n" + shortestTime + "\n\n" + longestTime)
      else "No session data for this month."}

    alert.show()

  }