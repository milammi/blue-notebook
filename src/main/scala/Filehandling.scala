import io.circe.syntax.*
import io.circe.*

import java.time.LocalDate
import io.circe.Encoder.*
import io.circe.Decoder.*
import io.circe.parser.decode

import scala.collection.mutable.Buffer
import CalendarScene.instance
import scalafx.stage.FileChooser
import scalafx.stage.FileChooser.ExtensionFilter
import java.io.File

/** File handling for sessions with JSON and Circe. */

object FileHandler:

  /** ENCODING: */

  implicit val pieceEncoder: Encoder[Piece] = Encoder.instance { piece => Json.obj(
    "name" -> piece.name.asJson) }

  implicit val personEncoder: Encoder[Person] = Encoder.instance { person => Json.obj(
    "name" -> person.name.asJson) }

  implicit val sessionEncoder: Encoder[Session] = session => Json.obj(
    "date" -> encodeLocalDate(session.date),
    "length" -> encodeInt(session.length),
    "pType" -> encodeString(session.pType),
    "pieces" -> (session.pieces).asJson,
    "comments" -> (session.comments).asJson,
    "people" -> (session.people).asJson
  )

  /** DECODING: */

  implicit val pieceDecoder: Decoder[Piece] = Decoder.forProduct1("name")(Piece.apply)
  implicit val personDecoder: Decoder[Person] = Decoder.forProduct1("name")(Person.apply)

  implicit val sessionDecoder: Decoder[Session] = Decoder.instance { session =>

    /** Notes: Have to use List and then later turn it to Buffer, because circe wants an immutable collection. */
    /** Mapping is necessary because we're dealing with information like Result[List[Piece]].  */

    for {
      date <- session.get[LocalDate]("date")
      length <- session.get[Int]("length")
      pType <- session.get[String]("pType")
      pieces <- session.get[List[Piece]]("pieces").map(_.toBuffer)
      comments <- session.get[List[String]]("comments").map(_.toBuffer)
      people <- session.get[List[Person]]("people").map(_.toBuffer)
    } yield new Session(date, length, pType, pieces, comments, people)
  }

  /** Method for reading through a Json (String) file.*/

  def reader(written: String) =
    val decoded = decode[Buffer[Session]](written)
    decoded match {
      case Right(sessions) =>
        instance.sessionBuffer ++= sessions
        instance.rebuild()
        println("Added sessions!!!!")
      case Left(uhm: Error) => println("failed") }

  /** Sessions encoder. */

  def encoder(sessions: Buffer[Session]) =
    sessions.asJson
  
  val filechooser = new FileChooser:
    title = "Select JSON file to open"
    initialDirectory = File("./src/main/resources")
    extensionFilters.add(ExtensionFilter("JSON", "*.json"))
    extensionFilters.add(ExtensionFilter("YAML and XML", Seq("*.yaml", "*.xml")))