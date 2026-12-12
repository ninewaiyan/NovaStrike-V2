package application;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

public class Player extends ImageView {
    private double speed;
    private boolean dead;
   

    public Player(int x, int y, int w, int h, double speed, Image image) {
        this.setImage(image);
        this.setFitWidth(w);
        this.setFitHeight(h);
        this.setTranslateX(x);
        this.setTranslateY(y);
        this.speed = speed;
        this.dead = false;
       
        
    }
    
    public void moveUpperLeft() {
    	face(315);
    	if (getTranslateX() > 0) {
            setTranslateX(getTranslateX() - step());
            
        }
    	
    	 if (getTranslateY() > 0) {
             setTranslateY(getTranslateY() - step());
         }
    	
    
    }
    
    public void moveUnderLeft() {
    	face(225);
    	if (getTranslateX() > 0) {
            setTranslateX(getTranslateX() - step());
            
        }
    	if (getTranslateY() + getFitHeight() < GamePanel.SCREEN_HEIGHT + 60) {
            setTranslateY(getTranslateY() + step());
        }
    	
    	
    }
    
    public void moveUpperRight() {
    	face(45);
    	 if (getTranslateX() + getFitWidth() < GamePanel.SCREEN_WIDTH) {
             setTranslateX(getTranslateX() + step());
         }
    	 
    	 if (getTranslateY() > 0) {
             setTranslateY(getTranslateY() - step());
         }
    	
    }
    
    public void moveUnderRight() {
    	face(135);
    	
    	if (getTranslateX() + getFitWidth() < GamePanel.SCREEN_WIDTH) {
            setTranslateX(getTranslateX() + step());
        }
    	if (getTranslateY() + getFitHeight() < GamePanel.SCREEN_HEIGHT + 60) {
            setTranslateY(getTranslateY() + step());
        }
    	
    }
    
   

    public void moveLeft() {
    	face(270); // Set rotation to face left
    
    	if (getTranslateX() > 0) {
            setTranslateX(getTranslateX() - step());
            
        }
    	
    	     
    }

    public void moveRight() {
       
        face(90); // Set rotation to face right
        if (getTranslateX() + getFitWidth() < GamePanel.SCREEN_WIDTH) {
            setTranslateX(getTranslateX() + step());
        }
    }

    public void moveUp() {
      
        face(0); // Set rotation to face up
        if (getTranslateY() > 0) {
            setTranslateY(getTranslateY() - step());
        }
    }

    public void moveDown() {
       
        face(180); // Set rotation to face down
        if (getTranslateY() + getFitHeight() < GamePanel.SCREEN_HEIGHT + 60) {
            setTranslateY(getTranslateY() + step());
        }
    }


    private double step() {
        return speed * GameObject.deltaScale;
    }

    private void face(double angle) {
        if (getRotate() != angle) {
            setRotate(angle);
        }
    }

    public boolean isDead() {
        return dead;
    }

    public void setDead(boolean dead) {
        this.dead = dead;
    }

	public double getSpeed() {
		return speed;
	}

	public void setSpeed(double speed) {
		this.speed = speed;
	}

	    
}
