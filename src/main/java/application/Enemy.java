package application;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

public class Enemy extends ImageView {
    private double speed;
    private boolean dead;
    private  int hp ;

    // Smarter combat: each enemy has its own orbit direction and fire timing.
    private final int strafeDir = Math.random() < 0.5 ? -1 : 1;
    private final long shootCooldown;
    private long lastShotTime;

    public Enemy(int x, int y, int w, int h, double speed,int hp, Image image) {
        this.setImage(image);
        this.setFitWidth(w);
        this.setFitHeight(h);
        this.setTranslateX(x);
        this.setTranslateY(y);
        this.speed = speed;
        this.dead = false;
        this.hp = hp;

        long base = Math.max(400_000_000L, 1_100_000_000L - (long) hp * 40_000_000L);
        this.shootCooldown = base + (long) (Math.random() * 350_000_000L);
        this.lastShotTime = System.nanoTime() + (long) (Math.random() * 900_000_000L);
    }
    
    public void stop() {
    	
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
            setTranslateX(getTranslateX() - step()/2);
            
        }
    	if (getTranslateY() + getFitHeight() < GamePanel.SCREEN_HEIGHT + 60) {
            setTranslateY(getTranslateY() + step()/2);
        }
    	
    	
    }
    
    public void moveUpperRight() {
    	face(45);
    	 if (getTranslateX() + getFitWidth() < GamePanel.SCREEN_WIDTH) {
             setTranslateX(getTranslateX() + step()/2);
         }
    	 
    	 if (getTranslateY() > 0) {
             setTranslateY(getTranslateY() - step()/2);
         }
    	
    }
    
    public void moveUnderRight() {
    	face(135);
    	
    	if (getTranslateX() + getFitWidth() < GamePanel.SCREEN_WIDTH) {
            setTranslateX(getTranslateX() + step()/2);
        }
    	if (getTranslateY() + getFitHeight() < GamePanel.SCREEN_HEIGHT + 60) {
            setTranslateY(getTranslateY() + step()/2);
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


	public int getHealPoint() {
		return hp;
	}


	public void setHealPoint(int healPoint) {
		this.hp = healPoint;
	}

	public int getStrafeDir() {
		return strafeDir;
	}

	public long getShootCooldown() {
		return shootCooldown;
	}

	public long getLastShotTime() {
		return lastShotTime;
	}

	public void setLastShotTime(long lastShotTime) {
		this.lastShotTime = lastShotTime;
	}

    
}
