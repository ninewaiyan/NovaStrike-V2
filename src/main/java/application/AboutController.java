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

public class AboutController implements Initializable {

	private final BackgroundMusic aboutBackgroundMusic = new BackgroundMusic("../audio/homeUIsound.mp3");

	private final SoundEffect buttonClickSound;

	public AboutController() {
		buttonClickSound = new SoundEffect("../audio/bulletreload.mp3");
	}
	
    @FXML
    void processBack(ActionEvent event) throws IOException {
    	if(Onoff.bsSound) {
			buttonClickSound.play();
		}
		aboutBackgroundMusic.stop();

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

	@Override
	public void initialize(URL arg0, ResourceBundle arg1) {
		// TODO Auto-generated method stub
		
		if(Onoff.bgSound) {
			aboutBackgroundMusic.play();
		}
		
	}

}
