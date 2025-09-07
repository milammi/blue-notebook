import scalafx.application.JFXApp3
import scalafx.application.JFXApp3.PrimaryStage

object Main extends JFXApp3:

  def start() =

    stage = new JFXApp3.PrimaryStage:
      title = "Practice Calendar"
      width = 800
      height = 600

    stage.scene = CalendarScene

  end start

end Main

