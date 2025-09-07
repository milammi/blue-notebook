import scalafx.geometry.Insets
import scalafx.scene.control.ButtonBar.ButtonData.{CancelClose, OKDone}
import scalafx.scene.control.{Button, ButtonType, Dialog, Label, TextField}
import scalafx.scene.layout.GridPane
import CalendarScene.instance
import java.time.LocalDate
import ValidationMethods.*

/** Clicking on a session opens this form. Users can edit the past session or delete it. */

class EditForm:

  def openSession(session: Session): Unit = {
    val dialog = new Dialog[Session]() {
    title = "Session"
    headerText = "View or edit session information"
    height = 450
    width = 300 }

    val okButton = new ButtonType("OK", OKDone)
    val cancelButton = new ButtonType("Cancel", CancelClose)

    dialog.dialogPane().getButtonTypes.addAll{
     okButton}
    dialog.dialogPane().getButtonTypes.addAll{
     cancelButton }

    val customButton = new Button {
      text = "DELETE SESSION" }

    /** If the delete button is pressed, delete session and close the form immediately. */
    customButton.onMouseClicked = _ =>
      instance.sessionBuffer -= session
      instance.rebuild()
      dialog.close()

    val showError = new Label { text = "" }

    /** Create textfields which users can either view, or write in to edit the information. */

    val dateField = new TextField {
      text = session.date.toString
      textFormatter = dateFormatter(showError)
    }
    val lengthField = new TextField {
      text = session.length.toString
      textFormatter = intFormatter(showError)
    }
    val typeField = new TextField {
      text = session.pType
      textFormatter = stringFormatter(showError)
    }
    val pieceField = new TextField {
      text = session.pieces.mkString(",")
      textFormatter = stringFormatter(showError)
    }
    val commentField = new TextField { text = session.comments.mkString(",")}
    val peopleField = new TextField { text = session.people.mkString(",") }

    /** A gridpane to contain everything. */

    val sessionGridpane = new GridPane {
      hgap = 10
      vgap = 10
      padding = Insets(20)
      add(new Label("Date:*"), 0, 0)
      add(dateField, 1, 0)
      add(new Label("Length:*"), 0, 1)
      add(lengthField, 1, 1)
      add(new Label("Practice type:*"), 0, 2)
      add(typeField, 1, 2)
      add(new Label("Pieces:*"), 0, 3)
      add(pieceField, 1, 3)
      add(new Label("Comments:"), 0, 4)
      add(commentField, 1, 4)
      add(new Label("People:"), 0, 5)
      add(peopleField, 1, 5)
      add(new Label("irreversible ━>"), 0, 8)
      add(customButton, 1, 8)
      add(showError, 1, 6)
    }

    dialog.dialogPane().setContent(sessionGridpane)

    /** Convert the user-inputted information into a session. */
     dialog.resultConverter = (button: ButtonType) =>
       if (button == okButton) then try {
         val date = LocalDate.parse(dateField.text.value)
         val length = lengthField.text.value.toInt
         val pType = typeField.text.value
         val pieces = pieceField.text.value.split(",").map(a => new Piece(a)).toBuffer
         instance.sessionBuffer -= session // REMEMBER TO REMOVE OLD UNEDITED SESSION!
         val newSession = new Session(date, length, pType, pieces)

         /** (Comments and people are voluntary information.) */
         if commentField.text.value.nonEmpty then
           for i <- commentField.text.value.split(",").toBuffer do
             newSession.addComment(i)
         if peopleField.text.value.nonEmpty then
           for p <- peopleField.text.value.split(",").toBuffer do
             newSession.addPeople(new Person(p))

         val thisDay = new Day(date.getDayOfMonth, date)
         thisDay.addSession(newSession)

         newSession

       } catch {case _: Exception => null }
       else null

     /** If conversion into a session was successful, add the session into the calendar.*/

     val result = dialog.showAndWait()
     result match {
       case Some(someSession: Session) =>
         instance.sessionBuffer = instance.sessionBuffer += someSession
         instance.rebuild()
       case _ =>
         None
     }

  }
