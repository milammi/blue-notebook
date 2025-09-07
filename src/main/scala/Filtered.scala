import scalafx.scene.paint.Color
import scalafx.scene.shape.{Circle, Rectangle}
import scalafx.stage.Stage
import scalafx.scene.Scene
import scalafx.scene.control.*
import scalafx.scene.layout.{ColumnConstraints, GridPane, RowConstraints, VBox}
import scalafx.geometry.Insets
import scalafx.scene.paint.Color
import java.time.LocalDate
import scala.collection.mutable.Buffer

/** User can search for sessions by date, length or people. */

object Filtered:

  val filterStage = new Stage {
        title = "Session search"
        height = 400 }

  def openFiltered() =
        filterStage.scene = Filtered()
        filterStage.show()

class Filtered extends Scene:

  val filterLabel = new Label {
    id = "filterLabel"
    text = "Search for specific sessions by filling the fields\n" +
      "If you don't want to search with a specific option then leave that field empty."}

  val closeButton = new Button {
    id = "closeButton"
    text = "Close"
    style = "-fx-background-radius: 8; -fx-padding: 5 15 5 15;"}

  closeButton.onAction = _ => Filtered.filterStage.close()

  val filterBox = new VBox()
  this.root = filterBox

  private var approvedSessions = Buffer[Session]()

  private var somethingThere: Boolean = false

  val inputPane = new GridPane {
    hgap = 10
    vgap = 10
    padding = Insets(5)
    gridLinesVisible = false

    val minLabel = new Label { text = "Practice length minimum time" }

    val minTime = new TextField {
      promptText = "time as min" }

    val maxLabel = new Label { text = "Practice length max time" }

    val maxTime = new TextField {
      promptText = "time as min" }

    val practiceLabel = new Label { text = "Practice session type" }

    val practiceType = new TextField {
      promptText = "type as text" }

    val peopleLabel = new Label { text = "People in session" }

    val people = new TextField {
      promptText = "type names separated with ," }

    val afterLabel = new Label {
      text = "Sessions after date" }

    val after = new TextField {
      promptText = "type date as yyyy-mm-dd" }

    val beforeLabel = new Label {
      text = "Sessions before date" }

    val before = new TextField {
      promptText = "type date as yyyy-mm-dd" }

    /** Method for applying filters and updating the approved sessions correctly.  */

    def refreshApproval(): Unit = {
      var filtered = CalendarScene.instance.sessionBuffer

      if minTime.text.get().nonEmpty then filtered = filtered.filter(s => s.length >= minTime.text.get().toInt)
      if maxTime.text.get().nonEmpty then filtered = filtered.filter(s => s.length <= maxTime.text.get().toInt)
      if practiceType.text.get().nonEmpty then filtered = filtered.filter(s => s.pType.toLowerCase == practiceType.text.get().toLowerCase)
      if after.text.get().nonEmpty then filtered = filtered.filter(s => s.date.isAfter(LocalDate.parse(after.text.get())))
      if before.text.get().nonEmpty then filtered = filtered.filter(s => s.date.isAfter(LocalDate.parse(before.text.get())))
      filtered = if people.text.get().nonEmpty then
                    val separatedPersons = people.text.get().toLowerCase.split(",")
                    filtered.filter(s => s.people.map(p => p.name.toLowerCase).exists( a => separatedPersons.contains(a) ) )
                    else filtered

      approvedSessions = filtered
    }

    val filter = new Button {
      text = "filter"
      style = "-fx-background-radius: 8; -fx-padding: 5 15 5 15;"}

    filter.onAction = _ => {

      somethingThere = minTime.text.get().nonEmpty | maxTime.text.get().nonEmpty | practiceType.text.get().nonEmpty | people.text.get().nonEmpty | after.text.get().nonEmpty | before.text.get().nonEmpty

      refreshApproval()
      refreshOutput()

    }

    add(filterLabel, 0, 0, 3, 1)
    add(minLabel, 0, 1)
    add(minTime, 0, 2)
    add(maxLabel, 1, 1)
    add(maxTime, 1, 2)
    add(practiceLabel, 2, 1)
    add(practiceType, 2, 2)
    add(peopleLabel, 3, 1)
    add(people, 3, 2)
    add(afterLabel, 0, 3)
    add(after, 0, 4)
    add(beforeLabel, 1, 3)
    add(before, 1, 4)

    add(filter, 0, 6)

  }

  val outputPane = new GridPane

  /** Method for giving out the approved sessions in the UI. */
  
  def refreshOutput(): Unit = {

    outputPane.children.clear()

    if somethingThere && approvedSessions.nonEmpty then
      var counter = 0
      for session <- approvedSessions do
        outputPane.add(new Label { text = session.compactToString() }, 0, counter)
        counter += 1
    else if approvedSessions.isEmpty then
      outputPane.add(new Label { text = "No sessions found with that filter!" }, 0, 0)
    else
      outputPane.add(new Label { text = "Try adding a filter first." }, 0, 0 )
  }

  filterBox.children.add(inputPane)
  filterBox.children.add(outputPane)
  filterBox.children.add(closeButton)


