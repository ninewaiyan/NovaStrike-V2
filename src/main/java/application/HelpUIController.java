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
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;

public class HelpUIController implements Initializable {

	
	private final BackgroundMusic helpBackgroundMusic = new BackgroundMusic("../audio/homeUIsound.mp3");

	private final SoundEffect buttonClickSound;

	public HelpUIController() {
		buttonClickSound = new SoundEffect("../audio/bulletreload.mp3");
	}
	
	 @FXML
	 void processController(ActionEvent event) throws IOException {
		 if(Onoff.bsSound) {
	    		buttonClickSound.play();
	    	}
		 helpBackgroundMusic.stop();
		 Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
         stage.hide();

         // Create a new stage for the game
         Stage HelpStage = new Stage();
         Parent root = FXMLLoader.load(Resources.url("Control.fxml"));
         Scene scene = new Scene(root);
         Image icon = new Image(Resources.stream("../images/logo/ship.png"));
         HelpStage.getIcons().add(icon);
         HelpStage.setTitle("NovaStrike");
         HelpStage.setScene(scene);
         HelpStage.setResizable(false);
         HelpStage.show();
	    }

    @FXML
    void processBack(ActionEvent event) throws IOException {
    	
    	if(Onoff.bsSound) {
    		buttonClickSound.play();
    	}
    	
    	helpBackgroundMusic.stop();
    	Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.hide();

        // Create a new stage for the game
        Stage HelpStage = new Stage();
        Parent root = FXMLLoader.load(Resources.url("homeUI.fxml"));
        Scene scene = new Scene(root);
        Image icon = new Image(Resources.stream("../images/logo/ship.png"));
        HelpStage.getIcons().add(icon);
        HelpStage.setTitle("NovaStrike");
        HelpStage.setScene(scene);
        HelpStage.setResizable(false);
        HelpStage.show();
    	
    }

	@Override
	public void initialize(URL arg0, ResourceBundle arg1) {
		// TODO Auto-generated method stub
		if(Onoff.bgSound) {
			helpBackgroundMusic.play();
		}
	}

}
