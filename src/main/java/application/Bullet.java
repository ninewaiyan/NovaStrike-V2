package application;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

public class Bullet extends ImageView {
    private double speed;
    private String direction;
    private boolean dead;
    private String owner;
    private int penetrate;
    private boolean angled;
    private double vx;
    private double vy;

    private static final double SCREEN_WIDTH = GamePanel.SCREEN_WIDTH;
    private static final double SCREEN_HEIGHT = GamePanel.SCREEN_HEIGHT;

    public Bullet(int x, int y, int w, int h, double speed, Image image, String direction, String owner,int penetrate) {
        this.setImage(image);
        this.setFitWidth(w);
        this.setFitHeight(h);
        this.setTranslateX(x);
        this.setTranslateY(y);
        this.speed = speed;
        this.direction = direction;
        this.dead = false;
        this.owner = owner;
        this.penetrate = penetrate;
        this.angled = false;
    }

    /**
     * Creates a bullet travelling at an arbitrary angle (radians, screen space
     * where 0 points right and positive rotates downward). Used for enemies
     * that aim directly at the player.
     */
    public Bullet(int x, int y, int w, int h, double speed, Image image, double angle, String owner, int penetrate) {
        this.setImage(image);
        this.setFitWidth(w);
        this.setFitHeight(h);
        this.setTranslateX(x);
        this.setTranslateY(y);
        this.speed = speed;
        this.direction = "ANGLE";
        this.dead = false;
        this.owner = owner;
        this.penetrate = penetrate;
        this.angled = true;
        this.vx = Math.cos(angle) * speed;
        this.vy = Math.sin(angle) * speed;
        setRotate(Math.toDegrees(angle) + 90);
    }

    public void move() {
        if (angled) {
            setTranslateX(getTranslateX() + vx * GameObject.deltaScale);
            setTranslateY(getTranslateY() + vy * GameObject.deltaScale);
        } else {
            moveByDirection();
        }

        // Check if the bullet is out of bounds
        if (getTranslateX() < 0 || getTranslateX() > SCREEN_WIDTH || getTranslateY() < 0 || getTranslateY() > SCREEN_HEIGHT + 100) {
            setDead(true);
        }
    }

    private void moveByDirection() {
        switch (direction) {
        
            case "LEFT":
            	face(270);
                setTranslateX(getTranslateX() - step());
                break;
            case "RIGHT":
            	face(90);
                setTranslateX(getTranslateX() + step());
                break;
            case "UP":
            	face(0);
                setTranslateY(getTranslateY() - step());
                break;
            case "DOWN":
            	face(180);
                setTranslateY(getTranslateY() + step());
                break;
            
            case "UPPERLEFT":
                	 face(315);
                     setTranslateX(getTranslateX() - step());
                     setTranslateY(getTranslateY() - step()); 
                      
                      break;
                      
            case "UNDERLEFT":
            	face(225);
            	setTranslateX(getTranslateX() - step());
            	setTranslateY(getTranslateY() + step());
            	break;
            	
            case "UPPERRIGHT":
            	face(45);
            	setTranslateX(getTranslateX() + step());
            	setTranslateY(getTranslateY() - step());
            	break;
            	
            case "UNDERRIGHT":
            	face(135);
            	setTranslateX(getTranslateX() + step());
            	setTranslateY(getTranslateY() + step());
            	break;
            	
            	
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

    public String getOwner() {
        return owner;
    }

	public int getPenetrate() {
		return penetrate;
	}

	public void setPenetrate(int penetrate) {
		this.penetrate = penetrate;
	}

	
    
    
}
