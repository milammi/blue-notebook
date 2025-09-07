import scala.collection.mutable.Buffer
import scala.collection
import java.time.LocalDate

/** A class describing a session. Its information is in the class parameters.
 * Parameter information: Date, practice length, practice type, pieces, comments, people. */

/** Note: 'Expected' values set for comments and people (empty Buffers) so that they can be disregarded if necessary. */

class Session(var date: LocalDate,
              var length: Int,
              var pType: String,
              var pieces: Buffer[Piece],
              var comments: Buffer[String] = Buffer(),
              var people: Buffer[Person] = Buffer()
             ):

  
  def addComment(comment: String) = comments += comment
  def addPeople(person: Person) = people += person
    
  override def toString =
    "date: " + date.toString + "\n"
    + "length: " + length.toString + " minutes\n"
    + "practice type: " + pType + "\n"
    + "pieces: " + pieces.mkString(", ") + "\n"
    + "comments: " + (if comments.nonEmpty then comments.mkString(", ") else "None") + "\n"
    + "people: " + (if people.nonEmpty then people.mkString(", ") else "None")

  def compactToString() = "date: " + date.toString + ", "
    + length.toString + " minutes, "
    + pType + ", "
    + "pieces: " + pieces.mkString(", ") + ", "
    + "comments: " + (if comments.nonEmpty then comments.mkString(", ") else "None") + ", "
    + "people: " + (if people.nonEmpty then people.mkString(", ") else "None")

end Session

