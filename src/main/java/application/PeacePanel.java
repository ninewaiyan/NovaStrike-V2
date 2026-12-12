package application;

import javafx.animation.AnimationTimer;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Bounds;
import javafx.geometry.Rectangle2D;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ProgressBar;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.stage.Screen;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import java.util.ResourceBundle;
import java.util.Set;

public class PeacePanel {

	AnimationTimer game_timer;
	AnimationTimer pauseTimer;
	AnimationTimer ChildSpawner;
	AnimationTimer gameLongTime;
	private boolean ispaused;

	static int END_COUNTER = 0;

	boolean complete = false;
	int bs = 6;
	int bp = 2;
	int bw;
	int bh;

	static int NUMBER_OF_BULLET = 0;
	static int NUMBER_OF_HAPPY = 0;
	static int LONG_TIME = 0;

	static final double SCREEN_WIDTH = Screen.getPrimary().getVisualBounds().getWidth();
	static final double SCREEN_HEIGHT = Screen.getPrimary().getVisualBounds().getHeight();
	private static final double DELTA_TIME = 0.016;
	private static final long FRAME_INTERVAL_NANOS = (long) (DELTA_TIME * 1_000_000_000);

	private Image playerImage;

	private Image enemyBulletImage;

	private Image happyEffect;
	private Image hungyEffect;

	private Image family;
	private Image childPlay;
	private Image dance;

	
	private Image hitEffect;
	private Image effect1;
	private Image effect2;
	private Image effect3;



	// peaceBullet
	private Image book;
	private Image bread;
	private Image hbgar;
	private Image toy;
	private Image uni;
	private Image water;
	private Image milk;
	private Image bulletImg;

	private Image food1;
	private Image food2;
	private Image food3;
	private Image food4;
	private Image food5;
	private Image food6;
	private Image food7;
	private Image food8;
	private Image food9;
	private Image food10;
	private Image food11;
	private Image food12;

	

	private Image child15;
	
	private Children child;
	private Bullet bullet;

	private Player player;
	public static int PLAYER_HEAL_POINT;

	private Text HappyCountText;

	private Text currentBullet;

	private Text shield;

	ProgressBar shieldProgressBar;

	ProgressNumber healPoint;

	private Pane root = new Pane();
	private Set<KeyCode> currentlyActiveKeys = new HashSet<>();

	// Shared effect expiry list instead of one AnimationTimer per effect.
	private final List<Effect> effects = new ArrayList<>();
	private final Random random = new Random();

	// Reused each frame so the update loop does not allocate new collections.
	private final List<Children> children = new ArrayList<>();
	private final List<Bullet> bullets = new ArrayList<>();

	// Real frame timestamps let movement scale with elapsed time between pulses.
	private static final double NOMINAL_FRAME_NANOS = 1_000_000_000.0 / 60.0;
	private long lastFrameNanos = 0;

	// Cache UI values so text/layout only updates when they actually change.
	private int lastHappyShown = -1;
	private double lastHpShown = -1;
	private String lastHpStyle = "";
	private int lastSecondsShown = -1;

	private boolean pauseKeyHeld = false;
	private boolean musicStarted = false;

	private static final class Effect {
		final Node node;
		final long expiresAt;

		Effect(Node node, long expiresAt) {
			this.node = node;
			this.expiresAt = expiresAt;
		}
	}

	// Cooldown and limit for player bullets
	private long lastPlayerShotTime = 0;
	private static final long PLAYER_SHOOT_COOLDOWN = 1500_00000L;
	private static int MAX_PLAYER_BULLETS = 50;

	// Cooldown and limit for enemy bullets
	private long lastEnemyShotTime = 0;
	private static final long ENEMY_SHOOT_COOLDOWN = 300_000000L;

	// Tesing

	boolean gameStart = true;

	void gameisRunning() {
		gameStart = false;
	}

	int bulletSpeed = 40;

	// time

	int gameTime = 0;
	Text timerText;

	private SoundEffect shootSound;
	private SoundEffect bulletHit;
	private SoundEffect explosionSound;
	private SoundEffect cannon;

	private final BackgroundMusic backgroundMusic = new BackgroundMusic("../audio/oneDay.mp3");

//	Media War = new Media(Resources.url("../audio/modernwar.mp3").toExternalForm());
//	MediaPlayer war= new MediaPlayer(War);

	public PeacePanel() {

		root.setPrefSize(SCREEN_WIDTH, SCREEN_HEIGHT);

		HappyCountText = new Text("Happy Children : " + NUMBER_OF_HAPPY);
		HappyCountText.setFont(new Font(20));
		HappyCountText.setX(10); // Position X
		HappyCountText.setY(30); // Position Y
		HappyCountText.setFill(Color.WHITE);
		HappyCountText.setStroke(Color.GREEN);
		HappyCountText.setStrokeWidth(1);
		root.getChildren().add(HappyCountText);

		currentBullet = new Text("Bullet :" + MAX_PLAYER_BULLETS);
		currentBullet.setFont(new Font(20));
		currentBullet.setX(10);
		currentBullet.setY(100);
		currentBullet.setFill(Color.WHITE);
		currentBullet.setStroke(Color.GREEN);
		currentBullet.setStrokeWidth(1);
		root.getChildren().add(currentBullet);

		shield = new Text("HP :");
		shield.setFont(new Font(20));
		shield.setX(SCREEN_WIDTH - 260);
		shield.setY(30);
		shield.setFill(Color.WHITE);
		shield.setStroke(Color.GREEN);
		shield.setStrokeWidth(1);
		root.getChildren().add(shield);

		shieldProgressBar = new ProgressBar();

		shieldProgressBar.setProgress(PLAYER_HEAL_POINT); // Set initial progress
		shieldProgressBar.setPrefWidth(200); // Set width of the progress bar
		shieldProgressBar.setLayoutX(SCREEN_WIDTH - 220); // Set X position
		shieldProgressBar.setLayoutY(20); // Set Y position
		shieldProgressBar.setPrefWidth(210);
		shieldProgressBar.setPrefHeight(15);
		shieldProgressBar.setStyle("-fx-accent: green;");

		// Bind progress bar's progress to playerHealPoint
		healPoint = new ProgressNumber();
		healPoint.setNumber((double) PLAYER_HEAL_POINT / 100);
		shieldProgressBar.progressProperty().bind(healPoint.numberProperty());

		// Add progress bar to the root pane
		root.getChildren().add(shieldProgressBar);

		timerText = new Text();
		timerText.setFont(new Font(20));
		timerText.setX(SCREEN_WIDTH / 2); // Adjust position as needed
		timerText.setY(20); // Adjust position as needed
		timerText.setFill(Color.WHITE);
		timerText.setStroke(Color.GREEN);
		timerText.setStrokeWidth(1);
		root.getChildren().add(timerText); // Assuming 'root' is your game pane

		playerImage = new Image(Resources.stream("../images/skinImg/car.png"));

		// peaceBullet

		book = new Image(Resources.stream("../images/peaceBullet/book.png"));
		bread = new Image(Resources.stream("../images/peaceBullet/bread.png"));
		hbgar = new Image(Resources.stream("../images/peaceBullet/hbgar.png"));
		toy = new Image(Resources.stream("../images/peaceBullet/toy.png"));
		water = new Image(Resources.stream("../images/peaceBullet/water.png"));
		uni = new Image(Resources.stream("../images/peaceBullet/uni.png"));
		milk = new Image(Resources.stream("../images/peaceBullet/milk.png"));

		food1 = new Image(Resources.stream("../images/peaceBullet/food1.png"));
		food2 = new Image(Resources.stream("../images/peaceBullet/food2.png"));
		food3 = new Image(Resources.stream("../images/peaceBullet/food3.png"));
		food4 = new Image(Resources.stream("../images/peaceBullet/food4.png"));
		food5 = new Image(Resources.stream("../images/peaceBullet/food5.png"));
		food6 = new Image(Resources.stream("../images/peaceBullet/food6.png"));
		food7 = new Image(Resources.stream("../images/peaceBullet/food7.png"));
		food8 = new Image(Resources.stream("../images/peaceBullet/food8.png"));
		food9 = new Image(Resources.stream("../images/peaceBullet/food9.png"));
		food10 = new Image(Resources.stream("../images/peaceBullet/food10.png"));
		food11 = new Image(Resources.stream("../images/peaceBullet/food11.png"));

		child15 = new Image(Resources.stream("../images/children/child15.png"));
		

		effect1 = new Image(Resources.stream("../images/gameObject/effect1.png"));
		effect2 = new Image(Resources.stream("../images/gameObject/effect2.png"));
		effect3 = new Image(Resources.stream("../images/gameObject/effect3.png"));

		hitEffect = new Image(Resources.stream("../images/children/happyChild.gif"));


		// Happiness Effect
		childPlay = new Image(Resources.stream("../images/children/playingChild.gif"));
		family = new Image(Resources.stream("../images/children/family-home.gif"));
		dance = new Image(Resources.stream("../images/children/danceChild.gif"));

		player = new Player(500, 400, 100, 200, 8, playerImage);
		root.getChildren().add(player);

		// Audio

		shootSound = new SoundEffect("../audio/shoot.mp3");

		bulletHit = new SoundEffect("../audio/bullethitA.mp3");

//        explosionSound = new SoundEffect("../audio/explosionA.mp3");

		// cannon = new
		// AudioClip(Resources.url("../audio/cannon.mp3").toExternalForm());

		pauseTimer = new AnimationTimer() {
			private long lastUpdate = 0;

			@Override
			public void handle(long now) {

				if (now - lastUpdate >= FRAME_INTERVAL_NANOS) {

					handlePauseInput();

					lastUpdate = now;
				}

			}
		};

		pauseTimer.start();

		game_timer = new AnimationTimer() {

			@Override
			public void handle(long now) {

				if (lastFrameNanos == 0) {
					lastFrameNanos = now;
					return;
				}

				long elapsed = now - lastFrameNanos;
				lastFrameNanos = now;

				double scale = elapsed / NOMINAL_FRAME_NANOS;
				if (scale > 4.0) {
					scale = 4.0;
				} else if (scale <= 0.0) {
					scale = 1.0;
				}
				GameObject.deltaScale = scale;

				updateTimerText();
				update(now);
			}
		};

		game_timer.start();
		startChildSpawner();
		gamelongTimer();
	}

	public Pane createContent() {
		return root;
	}

	private void handlePauseInput() {
		boolean pDown = currentlyActiveKeys.contains(KeyCode.P);
		if (pDown && !pauseKeyHeld) {
			ispaused = !ispaused;
			applyPauseState();
		}
		pauseKeyHeld = pDown;

		// Quit only while paused, and while the pause timer is still polling.
		if (ispaused && currentlyActiveKeys.contains(KeyCode.Y)) {
			System.exit(0);
		}
	}

	private void applyPauseState() {
		if (ispaused) {
			backgroundMusic.pause();

			game_timer.stop();
			ChildSpawner.stop();
			gameLongTime.stop();
		} else {
			if (gameStart) {
				backgroundMusic.play();
				musicStarted = true;
			}

			game_timer.start();
			ChildSpawner.start();
			gameLongTime.start();
			lastFrameNanos = 0;

		}
	}

	private void stopAllTimers() {
		if (game_timer != null) {
			game_timer.stop();
		}
		if (ChildSpawner != null) {
			ChildSpawner.stop();
		}
		if (gameLongTime != null) {
			gameLongTime.stop();
		}
		if (pauseTimer != null) {
			pauseTimer.stop();
		}
	}

	private void updateTimerText() {

		int totalSeconds = gameTime;
		if (totalSeconds == lastSecondsShown) {
			return;
		}
		lastSecondsShown = totalSeconds;

		LONG_TIME = totalSeconds;
		int hours = totalSeconds / 3600;
		int minutes = (totalSeconds % 3600) / 60;
		int seconds = totalSeconds % 60;

		String timeFormatted = String.format("%02d:%02d:%02d", hours, minutes, seconds);
		timerText.setText("Time: " + timeFormatted);
	}

	private void gamelongTimer() {
		gameLongTime = new AnimationTimer() {
			private long lastSpawnTime = 0;
			private static final long SHIELD_SPAWN_COOLDOWN = 100_000_0000L; // 1s

			@Override
			public void handle(long now) {
				if (now - lastSpawnTime >= SHIELD_SPAWN_COOLDOWN) {

					gameTime++;

					lastSpawnTime = now;
				}
			}
		};
		gameLongTime.start();
	}

	private void startChildSpawner() {
		ChildSpawner = new AnimationTimer() {
			private long lastSpawnTime = 0;
			private static final long CHILD_SPAWN_COOLDOWN = 10000_000_000L; //

			@Override
			public void handle(long now) {
				if (now - lastSpawnTime >= CHILD_SPAWN_COOLDOWN) {

					if (NUMBER_OF_HAPPY <= 100) {

						
						spawnChild(child15,100, 100,5) ;
						spawnChild(child15,100, 100,5) ;
						spawnChild(child15,100, 100,5) ;
						
						spawnChild(child15,100, 100,5) ;
						spawnChild(child15,100, 100,5) ;
						spawnChild(child15,100, 100,5) ;
						
						spawnChild(child15,100, 100,5) ;
						spawnChild(child15,100, 100,5) ;
						spawnChild(child15,100, 100,5) ;
						
						spawnChild(child15,100, 100,5) ;
						spawnChild(child15,100, 100,5) ;
						spawnChild(child15,100, 100,5) ;
						
						spawnChild(child15,100, 100,5) ;
						spawnChild(child15,100, 100,5) ;
						spawnChild(child15,100, 100,5) ;
						

					} else {
						complete = true;
						END_COUNTER++;
						spawnChildHappy(family, 100, 100, 100);
						spawnChildHappy(dance, 100, 100,100 );
						spawnChildHappy(childPlay, 100, 100, 100);

						spawnChildHappy(family, 100, 100, 100);
						spawnChildHappy(dance, 100, 100, 100);
						spawnChildHappy(childPlay, 100, 100, 100);

						spawnChildHappy(family, 100, 100, 100);
						spawnChildHappy(dance, 100, 100, 100);
						spawnChildHappy(childPlay, 100, 100, 100);

						spawnChildHappy(family, 100, 100, 100);
						spawnChildHappy(dance, 100, 100, 100);
						spawnChildHappy(childPlay, 100, 100, 100);
						
						spawnChildHappy(family, 100, 100, 100);
						spawnChildHappy(dance, 100, 100,100 );
						spawnChildHappy(childPlay, 100, 100, 100);

						spawnChildHappy(family, 100, 100, 100);
						spawnChildHappy(dance, 100, 100, 100);
						spawnChildHappy(childPlay, 100, 100, 100);

						spawnChildHappy(family, 100, 100, 100);
						spawnChildHappy(dance, 100, 100, 100);
						spawnChildHappy(childPlay, 100, 100, 100);

						spawnChildHappy(family, 100, 100, 100);
						spawnChildHappy(dance, 100, 100, 100);
						
						spawnChildHappy(family, 100, 100, 100);
						spawnChildHappy(dance, 100, 100,100 );
						spawnChildHappy(childPlay, 100, 100, 100);

						spawnChildHappy(family, 100, 100, 100);
						spawnChildHappy(dance, 100, 100, 100);
						spawnChildHappy(childPlay, 100, 100, 100);

						spawnChildHappy(family, 100, 100, 100);
						spawnChildHappy(dance, 100, 100, 100);
						spawnChildHappy(childPlay, 100, 100, 100);

						spawnChildHappy(family, 100, 100, 100);
						spawnChildHappy(dance, 100, 100, 100);
						
						spawnChildHappy(family, 100, 100, 100);
						spawnChildHappy(dance, 100, 100,100 );
						spawnChildHappy(childPlay, 100, 100, 100);

						spawnChildHappy(family, 100, 100, 100);
						spawnChildHappy(dance, 100, 100, 100);
						spawnChildHappy(childPlay, 100, 100, 100);

						spawnChildHappy(family, 100, 100, 100);
						spawnChildHappy(dance, 100, 100, 100);
						spawnChildHappy(childPlay, 100, 100, 100);

						spawnChildHappy(family, 100, 100, 100);
						spawnChildHappy(dance, 100, 100, 100);
						
						spawnChildHappy(dance, 100, 100, 100);
						spawnChildHappy(dance, 100, 100, 100);
						spawnChildHappy(dance, 100, 100, 100);
						spawnChildHappy(dance, 100, 100, 100);
						spawnChildHappy(dance, 100, 100, 100);
						spawnChildHappy(dance, 100, 100, 100);
						spawnChildHappy(dance, 100, 100, 100);
						spawnChildHappy(dance, 100, 100, 100);
						spawnChildHappy(dance, 100, 100, 100);

						
					}

					lastSpawnTime = now;
				}
			}
		};
		ChildSpawner.start();
	}

	private void spawnChild(Image childImg, int w, int h, int hy) {

		child = new Children((int) ((int) 200 + (Math.random() * (SCREEN_WIDTH - 60))),
				(int) ((int) 200 + (Math.random() * (SCREEN_HEIGHT - 60))), w, h, hy, childImg);
		root.getChildren().add(child);

		 createPortalEffect(child.getTranslateX(), child.getTranslateY() - 20, 60, 60);
	}

	private void spawnChildHappy(Image childImg, int w, int h, int hy) {

		child = new Children((int) ((int) 200 + (Math.random() * (SCREEN_WIDTH - 60))),
				(int) ((int) 200 + (Math.random() * (SCREEN_HEIGHT - 60))), w, h, hy, childImg);
		root.getChildren().add(child);

	}

	private void update(long now) {

		if (!gameStart) {
			return;
		}

		// Snapshot moving objects once per frame instead of re-streaming children.
		children.clear();
		bullets.clear();
		for (Node node : root.getChildren()) {
			if (node instanceof Children) {
				children.add((Children) node);
			} else if (node instanceof Bullet) {
				bullets.add((Bullet) node);
			}
		}

		pruneEffects(now);
		handleCollisions(bullets, children);
		handlePlayerMovement();
		handleBulletDirection();
		updateGameStatus();
		playMusic();
		gameEnd();
		removeDeadNodes();
	}

	private void removeDeadNodes() {
		root.getChildren().removeIf(n -> {
			if (n instanceof Player) {
				return ((Player) n).isDead();
			} else if (n instanceof Children) {
				return ((Children) n).isHappy();
			} else if (n instanceof Bullet) {
				return ((Bullet) n).isDead();
			}
			return false;
		});
	}

	private void pruneEffects(long now) {
		for (Iterator<Effect> it = effects.iterator(); it.hasNext();) {
			Effect effect = it.next();
			if (now >= effect.expiresAt) {
				root.getChildren().remove(effect.node);
				it.remove();
			}
		}
	}

	void updateGameStatus() {
		if (NUMBER_OF_HAPPY != lastHappyShown) {
			lastHappyShown = NUMBER_OF_HAPPY;
			HappyCountText.setText("Happy Children: " + NUMBER_OF_HAPPY);
		}

		double hp = (double) PLAYER_HEAL_POINT / 100;

		String style;
		if (hp >= 0.8) {
			style = "-fx-accent: green;";
		} else if (hp >= 0.6) {
			style = "-fx-accent: yellow;";
		} else if (hp >= 0.4) {
			style = "-fx-accent: orange;";
		} else {
			style = "-fx-accent: red;";
		}
		if (!style.equals(lastHpStyle)) {
			lastHpStyle = style;
			shieldProgressBar.setStyle(style);
		}

		if (hp != lastHpShown) {
			lastHpShown = hp;
			healPoint.setNumber(hp);
		}
	}

	private void handlePlayerMovement() {

		if (currentlyActiveKeys.contains(KeyCode.A) && currentlyActiveKeys.contains(KeyCode.W)) {

			player.moveUpperLeft();

		} else if (currentlyActiveKeys.contains(KeyCode.A) && currentlyActiveKeys.contains(KeyCode.S)) {
			player.moveUnderLeft();
		} else if (currentlyActiveKeys.contains(KeyCode.D) && currentlyActiveKeys.contains(KeyCode.S)) {
			player.moveUnderRight();
		} else if (currentlyActiveKeys.contains(KeyCode.D) && currentlyActiveKeys.contains(KeyCode.W)) {
			player.moveUpperRight();
		} else if (currentlyActiveKeys.contains(KeyCode.D)) {
			player.moveRight();
		} else if (currentlyActiveKeys.contains(KeyCode.W)) {
			player.moveUp();
		} else if (currentlyActiveKeys.contains(KeyCode.S)) {
			player.moveDown();
		} else if (currentlyActiveKeys.contains(KeyCode.A)) {
			player.moveLeft();
		}

	}

	private void handleBulletDirection() {

		if (currentlyActiveKeys.contains(KeyCode.J) && currentlyActiveKeys.contains(KeyCode.I)) {

			shoot(player, "UPPERLEFT");

		} else if (currentlyActiveKeys.contains(KeyCode.J) && currentlyActiveKeys.contains(KeyCode.K)) {
			shoot(player, "UNDERLEFT");
		} else if (currentlyActiveKeys.contains(KeyCode.L) && currentlyActiveKeys.contains(KeyCode.K)) {
			shoot(player, "UNDERRIGHT");
		} else if (currentlyActiveKeys.contains(KeyCode.L) && currentlyActiveKeys.contains(KeyCode.I)) {
			shoot(player, "UPPERRIGHT");
		} else if (currentlyActiveKeys.contains(KeyCode.L)) {
			shoot(player, "RIGHT");
		} else if (currentlyActiveKeys.contains(KeyCode.I)) {
			shoot(player, "UP");
		} else if (currentlyActiveKeys.contains(KeyCode.K)) {
			shoot(player, "DOWN");
		} else if (currentlyActiveKeys.contains(KeyCode.J)) {
			shoot(player, "LEFT");
		}

	}

	private void shoot(Object who, String direction) {

		long now = System.nanoTime();

		if (who instanceof Player) {

			if (now - lastPlayerShotTime >= PLAYER_SHOOT_COOLDOWN) {

				int b = random.nextInt(19);

				switch (b) {

				case 1: {

					bulletImg = book;
					bw = 50;
					bh = 50;
					break;

				}

				case 2: {

					bulletImg = bread;
					bw = 50;
					bh = 50;
					break;

				}

				case 3: {
					bulletImg = hbgar;
					bw = 50;
					bh = 50;
					break;
				}

				case 4: {

					bulletImg = milk;
					bw = 50;
					bh = 50;
					break;

				}
				case 5: {
					bulletImg = toy;
					bw = 50;
					bh = 50;
					break;

				}

				case 6: {
					bulletImg = uni;
					bw = 40;
					bh = 40;
					break;

				}
				case 7: {
					bulletImg = water;
					bw = 50;
					bh = 50;
					break;
				}
				case 8: {
					bulletImg = food1;
					bw = 50;
					bh = 50;
					break;
				}
				case 9: {
					bulletImg = food2;
					bw = 50;
					bh = 50;
					break;
				}
				case 10: {
					bulletImg = food3;
					bw = 50;
					bh = 50;
					break;
				}
				case 11: {
					bulletImg = food4;
					bw = 50;
					bh = 50;
					break;
				}
				case 12: {
					bulletImg = food5;
					bw = 50;
					bh = 50;
					break;
				}
				case 13: {
					bulletImg = food6;
					bw = 50;
					bh = 50;
					break;
				}
				case 14: {
					bulletImg = food7;
					bw = 50;
					bh = 50;
					break;
				}
				case 15: {
					bulletImg = food8;
					bw = 50;
					bh = 50;
					break;
				}
				case 16: {
					bulletImg = food9;
					bw = 20;
					bh = 20;
					break;
				}
				case 17: {
					bulletImg = food10;
					bw = 20;
					bh = 20;
					break;
				}
				case 18: {
					bulletImg = food11;
					bw = 20;
					bh = 20;
					break;
				}

				}

				bullet = new Bullet((int) ((Player) who).getTranslateX() + 50,
						(int) ((Player) who).getTranslateY() + 50, bw, bh, bs, // Player bullet speed
						bulletImg, direction, "player", bp);
				root.getChildren().add(bullet);
				lastPlayerShotTime = now;
				shootSound.play();
				NUMBER_OF_BULLET++;
			}
		} else if (who instanceof Enemy) {

			if (now - lastEnemyShotTime >= ENEMY_SHOOT_COOLDOWN) {
				bullet = new Bullet((int) ((Enemy) who).getTranslateX() + 20, (int) ((Enemy) who).getTranslateY(), 10,
						40, 15, // Enemy bullet speed
						enemyBulletImage, direction, "enemy", 1);
				root.getChildren().add(bullet);
				lastEnemyShotTime = now;
				shootSound.play();
			}
		}
	}

	private void handleCollisions(List<Bullet> bullets, List<Children> children) {
		// Cache child bounds once per frame instead of recomputing them for
		// every bullet/child pair.
		Bounds[] childBounds = new Bounds[children.size()];
		for (int i = 0; i < childBounds.length; i++) {
			childBounds[i] = children.get(i).getBoundsInParent();
		}

		for (Bullet bullet : bullets) {
			if (bullet.isDead()) {
				continue;
			}
			bullet.move();
			if (bullet.isDead()) {
				continue;
			}
			if ("player".equals(bullet.getOwner())) {
				Bounds bulletBounds = bullet.getBoundsInParent();
				for (int i = 0; i < children.size(); i++) {
					Children child = children.get(i);
					if (child.isHappy()) {
						continue;
					}
					if (bulletBounds.intersects(childBounds[i])) {
						childHappy(child);
						bulletHit(bullet);
						if (bullet.isDead()) {
							break;
						}
					}
				}
			}
		}
	}

	private void childHappy(Children child) {
		createHitEffect(child.getTranslateX(), child.getTranslateY(), 40, 40);
		child.setHyPoint(child.getHyPoint() - 1);
		if (child.getHyPoint() == 0) {
			child.setHappy(true);
			createHappiness(child.getTranslateX(), child.getTranslateY(), 100, 100);
			NUMBER_OF_HAPPY++;

			return;
		}

	}

	private void bulletHit(Bullet bullet) {

		bullet.setPenetrate(bullet.getPenetrate() - 1);
		if (bullet.getPenetrate() == 0) {
			bullet.setDead(true);
		}

	}

	public void handleKeyPressed(KeyCode keyCode) {
		currentlyActiveKeys.add(keyCode);
	}

	public void handleKeyReleased(KeyCode keyCode) {
		currentlyActiveKeys.remove(keyCode);
	}

	private void createHappiness(double x, double y, double width, double height) {
		int h = random.nextInt(3);
		switch (h) {
		case 1:
			happyEffect = childPlay;
			break;
		case 2:
			happyEffect = dance;
			break;
				}
		ImageView happiness = new ImageView(happyEffect);
		happiness.setFitWidth(width);
		happiness.setFitHeight(height);
		happiness.setX(x - width / 2);
		happiness.setY(y - height / 2);

		addEffect(happiness, 3_000_000_000L);
	}

	private void addEffect(Node node, long lifetimeNanos) {
		root.getChildren().add(node);
		effects.add(new Effect(node, System.nanoTime() + lifetimeNanos));
	}

	private void createHitEffect(double x, double y, double width, double height) {

		ImageView hittingEffect = new ImageView(hitEffect);
		hittingEffect.setFitWidth(width);
		hittingEffect.setFitHeight(height);
		hittingEffect.setX(x - width / 2);
		hittingEffect.setY(y - height / 2);

		addEffect(hittingEffect, 300_000_000L);
	}

	private void createPortalEffect(double x, double y, double width, double height) {

		int c = random.nextInt(3);
		switch (c) {
	
		case 1: {
			hungyEffect = effect2;
			break;
		}
		case 2: {
			hungyEffect = effect3;
			break;
		}
		}

		ImageView effect = new ImageView(hungyEffect);
		effect.setFitWidth(width);
		effect.setFitHeight(height);
		effect.setX(x - width / 2);
		effect.setY(y - height / 2);

		addEffect(effect, 3_000_000_000L);
	}

	private void AllChildrenHappy() {
		root.getChildren().removeIf(node -> node instanceof Children);
	}

	private void removeAllBullets() {
		root.getChildren().removeIf(node -> node instanceof Bullet);
	}

	private void playMusic() {
		if (!gameStart) {
			backgroundMusic.stop();
			musicStarted = false;
			return;
		}

		if (!musicStarted) {
			backgroundMusic.setLooping(true);
			backgroundMusic.play();
			musicStarted = true;
		}
	}

	private void gameEnd() {

		if (NUMBER_OF_HAPPY > 100 && END_COUNTER > 2) {

			gameisRunning();

			HomeUIController.GameStart = false;
			stopAllTimers();
			AllChildrenHappy();
			removeAllBullets();
			effects.clear();
			backgroundMusic.stop();
			musicStarted = false;
			// Clear the root pane of all nodes (except the player if needed)
			root.getChildren().clear();
			try {
				gameComplete(root);
			} catch (IOException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}

			NUMBER_OF_HAPPY = 0;
			ispaused = true;
		}

	}

	private void gameComplete(Node node) throws IOException {

		// Hide the current stage
		Stage stage = (Stage) node.getScene().getWindow();
		stage.hide();
		HomeUIController.GameStart = false;
		// Load the GameOverUI.fxm
		FXMLLoader loader = new FXMLLoader(Resources.url("gameEnd.fxml"));
		Parent root = loader.load();

		// Show the Game Over stage
		Stage gameCompleteStage = new Stage();
		gameCompleteStage.setScene(new Scene(root));
		gameCompleteStage.setResizable(false);
		Image icon = new Image(Resources.stream("../images/logo/ship.png"));
		gameCompleteStage.getIcons().add(icon);
		gameCompleteStage.setTitle("NovaStrike");
		gameCompleteStage.show();

	}

	static void gameRestart() {
		HomeUIController.gameStage = null;
		LONG_TIME = 0;
		NUMBER_OF_BULLET = 0;
		NUMBER_OF_HAPPY = 0;
		MAX_PLAYER_BULLETS = 50;
		PLAYER_HEAL_POINT = 100;
		END_COUNTER = 0;

	}

}
