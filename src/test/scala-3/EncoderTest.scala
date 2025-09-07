import org.scalatest.funsuite.AnyFunSuite
import java.time.LocalDate
import scala.collection.mutable.Buffer
import FileHandler.encoder

class EncoderTest extends AnyFunSuite:

  test("Test that the session is encoded correctly into JSON string") {

  val testSession = new Session(LocalDate.of(2025, 4, 10), 100, "orchestra", Buffer(new Piece("Sibelius"), new Piece("Mozart")), Buffer("good job!"), Buffer(new Person("Annie")))
  val encodedSession = encoder(Buffer(testSession)).toString.replaceAll("\\s", "")

  val compareSession = (""" [
  { "date": "2025-04-10",
    "length": 100,
    "pType": "orchestra",
    "pieces": [{"name": "Sibelius"}, {"name": "Mozart"}],
    "comments": ["good job!"],
    "people": [{"name": "Annie"}]
  } ]
  """).replaceAll("\\s", "")

  assert(encodedSession == compareSession)

  }
