import scalafx.scene.Scene
import scalafx.scene.control.{Button, Label, MenuButton, MenuItem, TextField}
import scalafx.scene.layout.GridPane
import scalafx.scene.text.Font
import scalafx.geometry.Insets
import FileHandler.*
import java.time.LocalDate

// Code base modeled by chapter 15.5 of OS2

/** The 'UI hotspot' that contains all the components and ties the calendar together. */
/** A.k.a.: Makes sure that when an important button is pressed, the important thing happens. */

object CalendarScene extends Scene:

  var currentDate = LocalDate.now()

  var monthString = "length"

  val calendar = new Label {
    id = "calendar"
    text = currentDate.getMonth.toString + " " + currentDate.getYear
    font = Font.font(25.0) }

  val session = new TextField {
    id = "session"
    text = "input session information" }

  val userDate = new TextField {
    id = "userDate"
    text = LocalDate.now.toString }

  val newSessionButton = new Button {
    id = "newSessionButton"
    text = "add session"
    style = "-fx-background-color: #4c8bf5; -fx-text-fill: white; -fx-background-radius: 8; -fx-padding: 5 15 5 15;"}

  /** Button to toggle refreshing the view. */
  val headerButton = new Button {
    id = "headerButton"
    text = "refresh"
    style = "-fx-background-radius: 8; -fx-padding: 5 15 5 15;"}

  val summaryButton = new Button {
    id = "summaryButton"
    text = "monthly summary"
    style = "-fx-background-radius: 8; -fx-padding: 5 15 5 15;" }

  val filterButton = new MenuButton {
    id = "filterButton"
    text = "monthly view: session info"
    style = "-fx-background-radius: 8; -fx-padding: 2 8 2 8;"

    val lengthItem = new MenuItem {text = "length" }
    lengthItem.onAction = _ =>
      monthString = "length"
      instance.rebuild()

    val typeItem = new MenuItem {text = "practice type" }
    typeItem.onAction = _ =>
      monthString = "type"
      instance.rebuild()

    val pieceItem = new MenuItem {text = "pieces" }
    pieceItem.onAction = _ =>
      monthString = "pieces"
      instance.rebuild()

    val peopleItem = new MenuItem {text = "people" }
    peopleItem.onAction = _ =>
      monthString = "people"
      instance.rebuild()

    items = Seq(lengthItem, typeItem, pieceItem, peopleItem)

  }

  newSessionButton.onAction = _ => {
    val thisForm = new Form
    thisForm.newSession()
    }

  headerButton.onAction = _ => {

    val parsedDate = LocalDate.parse(userDate.text.value)
    currentDate = parsedDate
    CalendarScene.calendar.text = parsedDate.getMonth.toString + " " + parsedDate.getYear
    instance.rebuild()
    }

  summaryButton.onAction = _ => {
    val currentSummary = new Summary
    currentSummary.openSummary(currentDate)

  }

  /** Switch for filtering the sessions by time (>60 minutes). */
  var filterSwitch = false
  var filterSwitchOpposite = !filterSwitch

  filterButton.onAction = _ => {
    instance.rebuild()
  }

  val gridPane = new GridPane {
     hgap = 10
     vgap = 10
     padding = Insets(10)
     style = "-fx-background-color: white;"
  }

  /** Switch for alternating between monthly and weekly view. */

  var switch = "monthly"
  var switchopposite = if switch == "monthly" then "weekly" else "monthly"

  val switchButton = new Button {
    id = "switchbutton"
    text = switch
    style = "-fx-background-radius: 8; -fx-padding: 5 15 5 15;"}

  switchButton.onAction = _ => {
    val a = switch
    switch = switchopposite
    switchopposite = a
    switchButton.text = switch
    instance.rebuild() }

  val visButton = new Button {
    id = "visButton"
    text = "visualize"
    style = "-fx-background-radius: 8; -fx-padding: 5 15 5 15;" }

  visButton.onAction = _ => {
    Visualization.openVis()
  }

  val searchButton = new Button {
    id = "searchButton"
    text = "session search"
    style = "-fx-background-radius: 8; -fx-padding: 5 15 5 15;" }

  searchButton.onAction = _ => {
    Filtered.openFiltered()
  }

  /** Saving+importing files using os2 scalafx guide and java.nio */

  val fileButton = new MenuButton {
    text = " < Import/Save >"
    style = "-fx-background-radius: 8; -fx-padding: 2 8 2 8;"

    val saver = new MenuItem("Save as Json file")
    saver.onAction = _ =>
      val file = filechooser.showSaveDialog(Main.stage)
      java.nio.file.Files.write(file.toPath, encoder(instance.sessionBuffer).toString.getBytes)

    val importer = new MenuItem ("Import from file")
    importer.onAction = _ =>
      val file = filechooser.showOpenDialog(Main.stage)
      val stuffToRead = java.nio.file.Files.readString(file.toPath)
      reader(stuffToRead)

    items = Seq(saver, importer)


  }
  /** Create new buildCalendar instance. */

  val instance = new BuildCalendar
  instance.rebuild()

  this.root = new GridPane {
    hgap = 8
    vgap = 8
    padding = Insets(20)
    style = "-fx-background-color: white;"

    add(calendar, 0, 0, 2, 1)
    add(newSessionButton, 0, 2)
    add(userDate, 0, 1)
    add(headerButton, 1, 1)
    add(switchButton, 1, 2)
    add(gridPane, 0, 3, 2, 1)
    add(filterButton, 0, 4)
    add(visButton, 0, 5)
    add(fileButton, 0, 6)
    add(summaryButton, 2,1)
    add(searchButton, 2, 2)

  }