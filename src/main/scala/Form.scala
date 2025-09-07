import scalafx.geometry.Insets
import scalafx.scene.control.ButtonBar.ButtonData.{CancelClose, OKDone}
import scalafx.scene.control.{ButtonType, Dialog, Label, TextField}
import scalafx.scene.layout.GridPane
import CalendarScene.instance
import java.time.LocalDate
import ValidationMethods.*

/** User can add a session by filling out an information form. */

class Form:

  def newSession(): Unit = {

    val dialog = new Dialog[Session]() {
    title = "Add new session"
    headerText = "Add session information, slots marked with * compulsory"
    width = 300 }

    val okButton = new ButtonType("OK", OKDone)
    val cancelButton = new ButtonType("Cancel", CancelClose)

    dialog.dialogPane().getButtonTypes.addAll{
     okButton}
    dialog.dialogPane().getButtonTypes.addAll{
     cancelButton }

    val showError = new Label { text = "" }

    /** Create textfields where session information can be written by the user. */
    
    val dateField = new TextField {
      promptText = "yyyy-mm-dd"
      textFormatter = dateFormatter(showError)
    }
    val lengthField = new TextField {
      promptText = "length in minutes"
      textFormatter = intFormatter(showError)
    }
    val typeField = new TextField {
      promptText = "practice type, e.g. solo"
      textFormatter = stringFormatter(showError)
    }
    val pieceField = new TextField {
      promptText = "pieces"
      textFormatter = stringFormatter(showError)
    }
    val commentField = new TextField { promptText = "comments" }
    val peopleField = new TextField { promptText = "people" }

    /** Make a new gridpane that contains everything. */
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
         val newSession = new Session(date, length, pType, pieces)

         /** Adding comments and people is optional, so they are added separately. */
         if commentField.text.value.nonEmpty then
           for i <- commentField.text.value.split(",").toBuffer do
             newSession.addComment(i)
         if peopleField.text.value.nonEmpty then
           for p <- peopleField.text.value.split(",").toBuffer do
             newSession.addPeople(new Person(p))

         val thisDay = new Day(date.getDayOfMonth, date)
         thisDay.addSession(newSession)

         newSession

       } catch {
         case _: Exception => null }
       else null


     /** If conversion into session was successful, add the session to the calendar.  */
     
     val result = dialog.showAndWait()
     result match {
       case Some(session: Session) =>
         instance.sessionBuffer = instance.sessionBuffer += session
         instance.rebuild()
       case _ =>
         None
     }

  }