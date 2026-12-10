package application;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

public class GameEndController implements Initializable{
	
	
	HomeUIController homeLink = new HomeUIController();
	 private final SoundEffect buttonClickSound;

		private final BackgroundMusic gameendBackgroundMusic = new BackgroundMusic("../audio/oneDaycut.mp3");
		
	 public GameEndController() {
		// TODO Auto-generated constructor stub
	        buttonClickSound = new SoundEffect("../audio/buttonSound.wav");
	    }
	  @FXML
	    void processBack(ActionEvent event) throws IOException {
		  
		  buttonClickSound.play();
		  gameendBackgroundMusic.stop();
			Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
	        stage.hide();

	        // Create a new stage for the game
	        Stage HomeStage = new Stage();
	        Parent root = FXMLLoader.load(Resources.url("homeUI.fxml"));
	        Scene scene = new Scene(root);
	        Image icon = new Image(Resources.stream("../images/logo/ship.png"));
			HomeStage.getIcons().add(icon);
			HomeStage.setTitle("NovaStrike");
	        HomeStage.setScene(scene);
	        HomeStage.setResizable(false);
	        HomeStage.show();

	    }

	    @FXML
	    void processStart(ActionEvent event) {
	    	
	    	gameendBackgroundMusic.stop();
	    	
	    	homeLink.processPeaceMode(event);

	    }
		@Override
		public void initialize(URL arg0, ResourceBundle arg1) {
			// TODO Auto-generated method stub
			if(Onoff.bgSound) {
				gameendBackgroundMusic.play();
			}
			
		}
  

}
