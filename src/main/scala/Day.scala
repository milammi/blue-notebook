import scala.collection.mutable.Buffer
import scalafx.scene.text.{Font, Text}
import scalafx.scene.layout.Pane
import java.time.LocalDate

/** Days that can hold multiple sessions. */
/** Can also build the UI view of said sessions. */

class Day(val day: Int, val date: LocalDate):

  private val sessions: Buffer[Session] = Buffer()

  /** Add a new session (if it's not already there; prevent duplicates!!) */
  def addSession(s: Session) =
    if !(sessions.contains(s)) then
      sessions += s
      refreshSessionBlocks()

  /** For each day there can be an individual pane. Width varies depending on view type.
   * Day number displayed on each day slot.*/

  val pane = new Pane {
    prefWidth = 560
    prefHeight = if CalendarScene.switch == "monthly" then 90 else 400 // 50
    style = "-fx-background-color: linear-gradient(to bottom, #f9f9f9, #e6f0ff); " +
        "-fx-border-color: #b0c4de; " +
        "-fx-border-width: 1; " +
        "-fx-border-radius: 10; " +
        "-fx-background-radius: 10;"}

  val number = new Text {
    text = day.toString }

  pane.children.add(number)

  /** Method for creating session blocks. */
  private def refreshSessionBlocks(): Unit =

    var currentY = 5
    val blockWidth = if CalendarScene.switch == "monthly" then 60 else 70
    val blockHeight = if CalendarScene.switch == "monthly" then 20 else 80

    for session <- sessions do

      /** Each block is a pane sized to the view. Blocks can be color coded by practice type. */
      val block = new Pane {
        prefWidth = blockWidth
        prefHeight = blockHeight
        style =
          if session.pType.toLowerCase == "solo" then "-fx-background-color: #a0c4ff; -fx-background-radius: 8; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 2, 0.5, 0, 1);"
          else if session.pType.toLowerCase == "orchestra" then "-fx-background-color: #ffb347; -fx-background-radius: 8; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 2, 0.5, 0, 1);"
          else if session.pType.toLowerCase == "accompaniment" then "-fx-background-color: #ffb6c1; -fx-background-radius: 8; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 2, 0.5, 0, 1);"
          else if session.pType.toLowerCase == "chamber music" then "-fx-background-color: #fffacd; -fx-background-radius: 8; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 2, 0.5, 0, 1);"
          else "-fx-background-color: #d3d3d3; -fx-background-radius: 8; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 2, 0.5, 0, 1);"


        translateY = currentY
        translateX = 5
        children.add(new Text {
        text =
          if CalendarScene.switch == "monthly" then
            if (CalendarScene.monthString == "length") then session.length.toString + " min"
            else if (CalendarScene.monthString == "type") then session.pType.toString
            else if (CalendarScene.monthString == "pieces") then session.pieces.mkString(", ")
            else session.people.mkString(", ")

          else session.length.toString + " min" + "\n" + session.pType + "\n" + "\n" + session.pieces.mkString("\n")
        translateY = 10 } )

        onMouseClicked = _ =>
          /** Same logic as with Form; create new EditForm instance, then call its method. */
          val thisEditForm = new EditForm
          thisEditForm.openSession(session) }

      currentY += (blockHeight+1)

      pane.children.add(block)