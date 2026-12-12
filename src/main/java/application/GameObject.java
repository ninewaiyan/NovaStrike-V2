package application;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

public class GameObject extends ImageView {
	
	// Per-frame time scale (1.0 == a 60 Hz step). Set by the active game loop so
	// movement stays constant in real time regardless of actual frame pacing.
	public static double deltaScale = 1.0;
	   
	    public GameObject(int x, int y, int w, int h,Image image) {
	        this.setImage(image);
	        this.setFitWidth(w);
	        this.setFitHeight(h);
	        this.setTranslateX(x);
	        this.setTranslateY(y);
	        
	    }

		
	    
	    
	    

}
