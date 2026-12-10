package application;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.ResourceBundle;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;

public class HistoryController implements Initializable{
	
	HomeUIController homeLink = new HomeUIController();
	
	private final SoundEffect buttonClickSound;
	private final SoundEffect chooseClickSound;

	private final BackgroundMusic HBackgroundMusic = new BackgroundMusic("../audio/menuUIsound.mp3");

	public HistoryController() {
		// TODO Auto-generated constructor stub
		buttonClickSound = new SoundEffect("../audio/bulletreload.mp3");
		chooseClickSound = new SoundEffect("../audio/buttonSound.wav");

	}
	
	@FXML
    private Label lbSkill;

    @FXML
    private Label lbmatch;
    @FXML
    private Label lbBulletNumber;
    
    @FXML
    private Label lbRank;

    @FXML
    private Label lbKilled;

    @FXML
    private Label lbLongTime;
    
    @FXML
    private Label lbexperience;

    
    int index = 0;
    int maxIndex;
    
    List<Integer> numKilled;
    List<Integer>  numBullet;
	List<Integer>longTime;
    
    
    
    

    @FXML
    void processNext(ActionEvent event) {
    	if(Onoff.bsSound) {
    		chooseClickSound.play();
    	}

    	if (maxIndex < 0 || numKilled == null) {
    		return;
    	}

    	index++;
    	if(index >= maxIndex) {
    		index=maxIndex;
    	}
    	
    	lbmatch.setText(index + 1 + " ");

    	showRecord(index);
    }

    @FXML
    void processPrevious(ActionEvent event) {
    	
    	if(Onoff.bsSound) {
    		chooseClickSound.play();
    	}

    	if (maxIndex < 0 || numKilled == null) {
    		return;
    	}
    	
    	index--;
    	if(index < 0) {
    		index = 0;
    	}
    	
    	lbmatch.setText(index + 1 + " ");
    	
    	showRecord(index);
    }

    private void showRecord(int recordIndex) {
    	int kills = numKilled.get(recordIndex);
		int numBullets = numBullet.get(recordIndex);
		int skill = skillPerKill(numBullets, kills);
		if(kills >= 100 && skill < 8) {
	        	lbRank.setText("LEGEND OF SPACE");
	        }else if (kills >=80) {
	        	lbRank.setText("MASTER OF SPACE");
	        }else if (kills >= 40) {
	        	lbRank.setText("SPACE DEFENDER");
	        }else if(kills >=25){
	        	lbRank.setText("SPACE Ranger");
	        }else {
	        	lbRank.setText("SPACE WARRIOR");
	        }
    
		lbSkill.setText(skill +" per kill ");
		lbKilled.setText(String.valueOf(kills));
		lbBulletNumber.setText(String.valueOf(numBullets));
		timeString(longTime.get(recordIndex));
    }

    private static int skillPerKill(int bullets, int kills) {
    	return kills <= 0 ? 0 : bullets / kills;
    }
    
    
    private void timeString(int t) {
    	
    	int hours = t/ 3600;
	    int minutes =  (t % 3600) / 60;
	    int seconds =  (t% 60);
	    String timeFormatted = String.format("%02d:%02d:%02d", hours, minutes, seconds);
	    lbLongTime.setText(timeFormatted);
    }
    
    @FXML
    void processBack(ActionEvent event) throws IOException {
    	
    	HBackgroundMusic.stop();
    	
    	if(Onoff.bsSound) {
    		buttonClickSound.play();
    	}
    	
    	homeLink.processMenu(event);

    }

	@Override
	public void initialize(URL arg0, ResourceBundle arg1) {
		// TODO Auto-generated method stub
		
		if(Onoff.bgSound) {
			HBackgroundMusic.play();
		}
		
		List<String> recordList = FileDatabase.readRecords();
		System.out.println( "RecordList size"+recordList.size());
		
		index = maxIndex = recordList.size() - 1;

		if (recordList.size() == 0) {
			lbKilled.setText("0");
			lbBulletNumber.setText("0");
			lbLongTime.setText("00:00:00");
			lbSkill.setText("0 per Kill");
			lbRank.setText("SPACE WARRIOR");
			lbmatch.setText("0");
			lbexperience.setText("0 matchs");
		} else {
			
			 numKilled= FileDatabase.getKilledList(recordList);
			 numBullet= FileDatabase.getnumBulletList(recordList);
			 longTime= FileDatabase.getLongTimeList(recordList);
			 
			int kills = numKilled.get(numKilled.size()-1);
			int numBullets = numBullet.get(numBullet.size()-1);
			int skill = skillPerKill(numBullets, kills);
			 if(kills >= 100 && skill < 8) {
		        	lbRank.setText("LEGEND OF SPACE");
		        }else if (kills >=80) {
		        	lbRank.setText("MASTER OF SPACE");
		        }else if (kills >= 40) {
		        	lbRank.setText("SPACE DEFENDER");
		        }else if(kills >= 25) {
		        	lbRank.setText("SPACE RANGER");
		        }else 
			  {
		        	lbRank.setText("SPACE WARRIOR");
		        }
			lbmatch.setText(numKilled.size() + "");
			lbexperience.setText(numKilled.size()+ " matchs");
			lbKilled.setText(String.valueOf(numKilled.get(numKilled.size()-1)));
			lbBulletNumber.setText(String.valueOf(numBullet.get(numBullet.size()-1)));
			lbSkill.setText(skill +" per Kill");
			timeString(longTime.get(longTime.size()-1));
		}
	
		
	}

}
