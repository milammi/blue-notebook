import scalafx.scene.shape.Rectangle
import scalafx.stage.Stage
import scalafx.scene.Scene
import CalendarScene.instance
import scalafx.scene.control.*
import scalafx.scene.layout.{GridPane, VBox}
import scalafx.geometry.Insets
import scalafx.scene.paint.Color

/** Visualizes the month's daily practice amounts as colorful blocks. */
/** By bringing the cursor over a block, the user can get information on the sessions.  */

object Visualization:

  val visualStage = new Stage {
        title = "Data visualization"
        height = 400 }

  def openVis() =
        visualStage.scene = Visualization()
        visualStage.show()

class Visualization extends Scene:

  val visLabel = new Label {
    id = "visLabel"
    text = "Visualization of monthly practices"
    style = "-fx-background-radius: 8; -fx-padding: 5 15 5 15;"}

  val closeButton = new Button {
    id = "closeButton"
    text = "Close"
    style = "-fx-background-radius: 8; -fx-padding: 5 15 5 15;"}

  closeButton.onAction = _ => Visualization.visualStage.close()

  /** All the components will eventually be added in this VBox. */

  val visBox = new VBox()
  this.root = visBox

  val visPane = new GridPane {
    hgap = 10
    vgap = 100
    padding = Insets(5)
    gridLinesVisible = false

    add(closeButton, 33, 0)

    for i <- (1 to CalendarScene.currentDate.getMonth.length(false)) do
      add(new Label {text = i.toString}, i, 0)
      add(makeRectangle(i), i, 1)

    }

  val explanation = new Label {
    text = "   Practice time of each day visualized as blocks. Move cursor on top of blocks for more info." }

  val sessionInfo = new Label {
    text = "" }

  visBox.children.add(visPane)
  visBox.children.add(explanation)
  visBox.children.add(sessionInfo)

  /** Method for creating blocks with their height based on session lengths. */
  
  def makeRectangle(day: Int): Rectangle =
    val sessions = instance.sessionBuffer.filter(s => s.date.getMonth == CalendarScene.currentDate.getMonth && s.date.getYear == CalendarScene.currentDate.getYear)
    val thatDaySessions = sessions.filter(s => s.date.getDayOfMonth == day)
    val practiceTime = if sessions.nonEmpty then thatDaySessions.map(s => s.length).sum else 1
    val block = new Rectangle()
    block.setX( day)
    block.setY( 1 )
    block.setWidth( 8 )
    block.setHeight(practiceTime)
    block.setStroke(Color.Black)
    block.setFill(Color.LightBlue)

    block.onMouseMoved = _ =>
      sessionInfo.text = "\n" + thatDaySessions.map(s => s.toString).mkString("\n   ")
    block.onMouseExited = _ =>
      sessionInfo.text = ""

    block

