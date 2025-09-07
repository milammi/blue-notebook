import scalafx.scene.control.{Label, TextFormatter}
import scalafx.scene.control.TextFormatter.Change
import java.time.LocalDate
import java.time.format.DateTimeParseException

// Heavily modeled by os2 scalafx guide.
/** For validating user input in the forms (Form, EditForm). */

trait ValidationError

case object EmptyField extends ValidationError
case object NotDate extends ValidationError
case object NotInt extends ValidationError

object ValidationMethods:
  
  def validateText(str: String): Option[ValidationError] =
    str match
      case str if str.isEmpty => Some(EmptyField)
      case _ => None
  
  /** Check the date validity by attempting to parse it to LocalDate.*/
  
  def validateDate(str: String): Option[ValidationError] =
    if str.isEmpty then Some(EmptyField)
    else try {
      LocalDate.parse(str)
      None }
    catch case something: DateTimeParseException => Some(NotDate)
  
  def validateInt(str: String): Option[ValidationError] =
    str match
      case str if str.isEmpty => Some(EmptyField)
      case str if !(str.forall(char => char.isDigit)) => Some(NotInt)
      case _ => None
  
  /** Formatters. */
  
  def stringFormatter(infoLabel: Label) = TextFormatter(
    filter = (change: Change) =>
      if change.isContentChange then
        val validationResult = validateText(change.controlNewText)
        validationResult match
          case Some(EmptyField) =>
            infoLabel.text = "Mandatory information required"
            change
          case None =>
            infoLabel.text = "Write session details"
            change
          case _ =>
            null
      else change
  )
  
  def dateFormatter(infoLabel: Label) = TextFormatter(
    filter = (change: Change) =>
      if change.isContentChange then
        val validationResult = validateDate(change.controlNewText)
        validationResult match
          case Some(NotDate) =>
            infoLabel.text = "Use date format yyyy-mm-dd!"
            change
          case Some(EmptyField) =>
            infoLabel.text = "Mandatory information required"
            change
          case None =>
            infoLabel.text = "Write session details"
            change
          case _ =>
            null
      else change
  )
  
  def intFormatter(infoLabel: Label) = TextFormatter(
    filter = (change: Change) =>
      if change.isContentChange then
        val validationResult = validateInt(change.controlNewText)
        validationResult match
          case Some(NotInt) =>
            infoLabel.text = "Length is invalid"
            null
          case Some(EmptyField) =>
            infoLabel.text = "Mandatory information required"
            change
          case None =>
            infoLabel.text = "Write session details"
            change
          case _ =>
            null
      else change
)