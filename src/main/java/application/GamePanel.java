package application;

import javafx.animation.AnimationTimer;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Bounds;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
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

public class GamePanel implements Initializable {

	AnimationTimer game_timer;
	AnimationTimer enemySpawner;
	AnimationTimer bulletSpawner;
	AnimationTimer gameLongTime;
	AnimationTimer healpointShieldSpwner;

	AnimationTimer pauseTimer;

	boolean ispaused = false;

	int bs = MenuController.bS;
	int bp = MenuController.bP;
	int bw = MenuController.bW;
	int bh = MenuController.bH;

	static int NUMBER_OF_BULLET = 0;
	static int NUMBER_OF_KILLED = 0;
	static int LONG_TIME = 0;

	static final double SCREEN_WIDTH = Screen.getPrimary().getVisualBounds().getWidth();
	static final double SCREEN_HEIGHT = Screen.getPrimary().getVisualBounds().getHeight();
	private static final double DELTA_TIME = 0.016;
	private static final long FRAME_INTERVAL_NANOS = (long) (DELTA_TIME * 1_000_000_000);

	private Image playerImage;

	private Image enemyBulletImage;

	private Image explosionImage;
	private Image hitEffect;
	private Image bodyHit;
	private Image portalEffect;
	private Image bulletsupport;
	private Image healpointshield;

	private Image playerBulletImg;

	private Image eImg1;
	private Image eImg2;
	private Image eImg3;
	private Image eImg4;
	private Image eImg5;
	private Image eImg6;
	private Image eImg7;
	private Image eImg8;
	private Image eImg9;
	private Image eImg10;

	private Image boss1;
	private Image boss2;
	private Image boss3;
	private Image boss4;

	private Enemy enemy;
	private Bullet bullet;

	// teleport

	private Image portalCyanImage;
	private Image portalMagentaImage;
	private final List<Portal> portals = new ArrayList<>();
	private long portalAnimStart = System.nanoTime();

	private BulletSupport bulletSupport;
	private HealSupport healpointShield;

	// Teleport tuning: portals share one fixed size and teleporting has a
	// short cooldown so entities do not bounce between pads every frame.
	private static final int PORTAL_SIZE = 150;
	private static final long TELEPORT_COOLDOWN = 900_000_000L;
	private long lastPlayerTeleportTime = 0;

	private static final class Portal {
		final GameObject node;
		final Label tag;
		final double baseX;
		final double baseY;
		final int pairId;
		final double phase;

		Portal(GameObject node, Label tag, double baseX, double baseY, int pairId, double phase) {
			this.node = node;
			this.tag = tag;
			this.baseX = baseX;
			this.baseY = baseY;
			this.pairId = pairId;
			this.phase = phase;
		}
	}

	private Player player;
	public static int PLAYER_HEAL_POINT;

	private Label killCountText;

	private Label bulletCountText;

	private Label shield;

	private Label hpValue;

	private StackPane pauseOverlay;

	ProgressBar shieldProgressBar;

	ProgressNumber healPoint;

	private Pane root = new Pane();
	private Set<KeyCode> currentlyActiveKeys = new HashSet<>();

	// Effects are tracked with a shared expiry list instead of spawning one
	// AnimationTimer per explosion/hit/portal, which caused large GC spikes.
	private final List<Effect> effects = new ArrayList<>();
	private final Random random = new Random();

	// Reused each frame so the update loop does not allocate new collections.
	private final List<Enemy> enemies = new ArrayList<>();
	private final List<Bullet> bullets = new ArrayList<>();
	private final List<BulletSupport> bulletSupports = new ArrayList<>();
	private final List<HealSupport> healSupports = new ArrayList<>();

	// Real frame timestamps let movement scale with elapsed time between pulses.
	private static final double NOMINAL_FRAME_NANOS = 1_000_000_000.0 / 60.0;
	private long lastFrameNanos = 0;

	// Only touch JavaFX text/layout when a displayed value actually changed.
	private int lastKilledShown = -1;
	private int lastBulletCountShown = -1;
	private double lastHpShown = -1;
	private String lastHpStyle = "";
	private int lastSecondsShown = -1;

	// Edge detection so holding the pause key toggles only once per press.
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
	private long lastLackSoundTime = 0;
	private static final long PLAYER_SHOOT_COOLDOWN = 2000_00000L;
	private static final long LACK_SOUND_COOLDOWN = 600_000000L;
	private static int MAX_PLAYER_BULLETS = 50;

	// Enemy bullets: each enemy tracks its own cooldown (see Enemy), so these
	// control shared range/speed and a throttle for the fire sound.
	private long lastEnemyShootSoundTime = 0;
	private static final long ENEMY_SOUND_COOLDOWN = 250_000_000L;
	private static final double ENEMY_SHOOT_RANGE = 850;
	private static final double ENEMY_BULLET_SPEED = 15;

	// Tesing

	boolean gameStart = true;

	void gameisRunning() {
		gameStart = false;
	}

	int bulletSpeed = 40;

	// time

	long gameTime;
	Label timerText;

	private SoundEffect shootSound;
	private SoundEffect bulletHit;
	private SoundEffect explosionSound;
	private SoundEffect bulletFill;
	private SoundEffect hpFill;
	private SoundEffect lackBullet;

	private BackgroundMusic backgroundMusic;

	public GamePanel() {

		root.setPrefSize(SCREEN_WIDTH, SCREEN_HEIGHT);

		buildHud();

		// Teleport pads: two colour-coded pairs, each pair linked diagonally.
		portalCyanImage = new Image(Resources.stream("../images/background_img/portal_cyan.png"));
		portalMagentaImage = new Image(Resources.stream("../images/background_img/portal_magenta.png"));
		int rightX = (int) (SCREEN_WIDTH - PORTAL_SIZE - 140);
		int bottomY = (int) (SCREEN_HEIGHT - PORTAL_SIZE - 140);
		addPortal(140, 140, 0);          // A (cyan)  -> bottom-right A
		addPortal(rightX, 140, 1);       // B (magenta) -> bottom-left B
		addPortal(140, bottomY, 1);      // B (magenta)
		addPortal(rightX, bottomY, 0);   // A (cyan)

		if (MenuController.selectedSkin != null) {
			playerImage = new Image(Resources.stream(MenuController.selectedSkin));
		} else {
			playerImage = new Image(Resources.stream(HomeUIController.initialImage));
		}

		if (MenuController.selectedBullet != null) {
			playerBulletImg = new Image(Resources.stream(MenuController.selectedBullet));
		} else {
			playerBulletImg = new Image(Resources.stream(HomeUIController.initialBullet));
		}

		eImg1 = new Image(Resources.stream("../images/enemyImg/onehp.png"));
		eImg2 = new Image(Resources.stream("../images/enemyImg/twohp.png"));
		eImg3 = new Image(Resources.stream("../images/enemyImg/threehp.png"));
		eImg4 = new Image(Resources.stream("../images/enemyImg/threehp2.png"));
		eImg5 = new Image(Resources.stream("../images/enemyImg/fourhp.png"));

		eImg6 = new Image(Resources.stream("../images/enemyImg/fourhp2.png"));
		eImg7 = new Image(Resources.stream("../images/enemyImg/fivehp.png"));
		eImg8 = new Image(Resources.stream("../images/enemyImg/sevenhp.png"));
		eImg9 = new Image(Resources.stream("../images/enemyImg/eighthp.png"));
		eImg10 = new Image(Resources.stream("../images/enemyImg/boss.png"));

		boss1 = new Image(Resources.stream("../images/enemyImg/bossA.png"));
		boss2 = new Image(Resources.stream("../images/enemyImg/bossB.png"));
		boss3 = new Image(Resources.stream("../images/enemyImg/bossC.png"));

		portalEffect = new Image(Resources.stream("../images/background_img/portal1.gif"));

		enemyBulletImage = new Image(Resources.stream("../images/bulletImg/redbullet.png"));
		hitEffect = new Image(Resources.stream("explosion.png"));
		explosionImage = new Image(Resources.stream("../images/hitImage/explotion-explode.gif"));
		bodyHit = new Image(Resources.stream("../images/hitImage/hit.png"));
		bulletsupport = new Image(Resources.stream("../images/gameObject/bulletsupport.png"));
		healpointshield = new Image(Resources.stream("../images/gameObject/hpsupport.png"));
		player = new Player(500, 400, 60, 60, 8, playerImage);
		root.getChildren().add(player);

		// Audio

		shootSound = new SoundEffect("../audio/shoot.mp3");

		bulletHit = new SoundEffect("../audio/bullethitA.mp3");

		explosionSound = new SoundEffect("../audio/explosionA.mp3");

		bulletFill = new SoundEffect("../audio/bulletreload.mp3");

		hpFill = new SoundEffect("../audio/hpreload.mp3");

		lackBullet = new SoundEffect("../audio/lackgun.mp3");
		String music = SoundSettingController.SELECTED_MUSIC == null
				? "../music/default.mp3"
				: SoundSettingController.SELECTED_MUSIC;
		backgroundMusic = new BackgroundMusic(music);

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
		gamelongTimer();
		startEnemySpawner();
		startBulletSpawner();
		starthealpointShieldSpwner();

	}

	public Pane createContent() {
		return root;
	}

	private void buildHud() {
		try {
			root.getStylesheets().add(Resources.url("hud.css").toExternalForm());
		} catch (RuntimeException ignored) {
		}

		// Dedicated HUD layer kept above gameplay via viewOrder (lower = in front).
		Pane hud = new Pane();
		hud.setMouseTransparent(true);
		hud.setPickOnBounds(false);
		hud.setViewOrder(-10);

		// Kills (top-left)
		Region killsCard = new Region();
		killsCard.getStyleClass().add("hud-card");
		killsCard.setLayoutX(24);
		killsCard.setLayoutY(20);
		killsCard.setPrefSize(190, 72);

		Label killsTitle = new Label("KILLS");
		killsTitle.getStyleClass().add("hud-title");
		killsTitle.setLayoutX(42);
		killsTitle.setLayoutY(30);

		killCountText = new Label(String.valueOf(NUMBER_OF_KILLED));
		killCountText.getStyleClass().add("hud-value");
		killCountText.setLayoutX(42);
		killCountText.setLayoutY(44);

		// Time (top-center)
		double timeW = 200;
		double timeX = SCREEN_WIDTH / 2 - timeW / 2;

		Region timeCard = new Region();
		timeCard.getStyleClass().add("hud-card");
		timeCard.setLayoutX(timeX);
		timeCard.setLayoutY(20);
		timeCard.setPrefSize(timeW, 50);

		timerText = new Label("00:00:00");
		timerText.getStyleClass().add("hud-clock");
		timerText.setAlignment(Pos.CENTER);
		timerText.setLayoutX(timeX);
		timerText.setLayoutY(33);
		timerText.setPrefWidth(timeW);

		// Hull / HP (top-right)
		double hullW = 220;
		double hullX = SCREEN_WIDTH - hullW - 24;

		Region hullCard = new Region();
		hullCard.getStyleClass().add("hud-card");
		hullCard.setLayoutX(hullX);
		hullCard.setLayoutY(20);
		hullCard.setPrefSize(hullW, 72);

		shield = new Label("HULL");
		shield.getStyleClass().add("hud-title");
		shield.setLayoutX(hullX + 18);
		shield.setLayoutY(30);

		hpValue = new Label(String.valueOf(PLAYER_HEAL_POINT));
		hpValue.getStyleClass().add("hud-value-small");
		hpValue.setAlignment(Pos.CENTER_RIGHT);
		hpValue.setLayoutX(hullX + hullW - 58);
		hpValue.setLayoutY(28);
		hpValue.setPrefWidth(40);

		shieldProgressBar = new ProgressBar(0);
		shieldProgressBar.getStyleClass().add("hud-hp");
		shieldProgressBar.setPrefWidth(hullW - 36);
		shieldProgressBar.setPrefHeight(10);
		shieldProgressBar.setLayoutX(hullX + 18);
		shieldProgressBar.setLayoutY(60);
		shieldProgressBar.setStyle("-fx-accent: green;");

		healPoint = new ProgressNumber();
		healPoint.setNumber((double) PLAYER_HEAL_POINT / 100);
		shieldProgressBar.progressProperty().bind(healPoint.numberProperty());

		// Remaining ammo (bottom-left): each shot uses one, pickups add more.
		bulletCountText = new Label("BULLETS  " + (MAX_PLAYER_BULLETS - NUMBER_OF_BULLET));
		bulletCountText.getStyleClass().add("hud-badge");
		bulletCountText.setLayoutX(24);
		bulletCountText.setLayoutY(100);

		hud.getChildren().addAll(killsCard, killsTitle, killCountText, timeCard, timerText, hullCard, shield,
				hpValue, shieldProgressBar, bulletCountText);
		root.getChildren().add(hud);

		buildPauseOverlay();
	}

	private void buildPauseOverlay() {
		pauseOverlay = new StackPane();
		pauseOverlay.getStyleClass().add("pause-overlay");
		pauseOverlay.setPrefSize(SCREEN_WIDTH, SCREEN_HEIGHT);
		pauseOverlay.setMinSize(SCREEN_WIDTH, SCREEN_HEIGHT);
		pauseOverlay.setMaxSize(SCREEN_WIDTH, SCREEN_HEIGHT);
		pauseOverlay.setLayoutX(0);
		pauseOverlay.setLayoutY(0);
		pauseOverlay.setMouseTransparent(true);
		pauseOverlay.setViewOrder(-100);
		pauseOverlay.setVisible(false);

		VBox box = new VBox(12);
		box.setAlignment(Pos.CENTER);

		Label title = new Label("PAUSED");
		title.getStyleClass().add("pause-title");

		Label hint = new Label("P  RESUME      \u00b7      Y  QUIT");
		hint.getStyleClass().add("pause-hint");

		box.getChildren().addAll(title, hint);
		pauseOverlay.getChildren().add(box);
		root.getChildren().add(pauseOverlay);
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

			game_timer.stop();

			gameLongTime.stop();

			enemySpawner.stop();

			bulletSpawner.stop();

			healpointShieldSpwner.stop();

			backgroundMusic.pause();

			if (pauseOverlay != null) {
				pauseOverlay.setVisible(true);
			}
		} else {
			if (gameStart && Onoff.bgSound) {
				backgroundMusic.play();
				musicStarted = true;
			}

			if (pauseOverlay != null) {
				pauseOverlay.setVisible(false);
			}

			lastFrameNanos = 0;
			gameLongTime.start();
			game_timer.start();
			enemySpawner.start();
			bulletSpawner.start();
			healpointShieldSpwner.start();

		}
	}

	private void stopAllTimers() {
		if (game_timer != null) {
			game_timer.stop();
		}
		if (gameLongTime != null) {
			gameLongTime.stop();
		}
		if (enemySpawner != null) {
			enemySpawner.stop();
		}
		if (bulletSpawner != null) {
			bulletSpawner.stop();
		}
		if (healpointShieldSpwner != null) {
			healpointShieldSpwner.stop();
		}
		if (pauseTimer != null) {
			pauseTimer.stop();
		}
	}

	private void updateTimerText() {

		int totalSeconds = (int) gameTime;
		if (totalSeconds == lastSecondsShown) {
			return;
		}
		lastSecondsShown = totalSeconds;

		LONG_TIME = totalSeconds;
		int hours = totalSeconds / 3600;
		int minutes = (totalSeconds % 3600) / 60;
		int seconds = totalSeconds % 60;

		String timeFormatted = String.format("%02d:%02d:%02d", hours, minutes, seconds);
		timerText.setText(timeFormatted);
	}

	private void startEnemySpawner() {
		enemySpawner = new AnimationTimer() {
			private long lastSpawnTime = 0;
			private static final long ENEMY_SPAWN_COOLDOWN = 5000_000_000L; //

			@Override
			public void handle(long now) {
				if (now - lastSpawnTime >= ENEMY_SPAWN_COOLDOWN) {

					if (NUMBER_OF_KILLED <= 5) {
						spawnEnemy(eImg1, 60, 60, 2, 1);
						spawnEnemy(eImg1, 60, 60, 2, 1);

					} else if (5 < NUMBER_OF_KILLED && NUMBER_OF_KILLED <= 10) {
						spawnEnemy(eImg2, 60, 60, 2, 3);
						spawnEnemy(eImg2, 60, 60, 2, 3);

					} else if (10 < NUMBER_OF_KILLED && NUMBER_OF_KILLED <= 15) {

						spawnEnemy(eImg3, 60, 60, 2, 4);
						spawnEnemy(eImg3, 60, 60, 2, 4);

					} else if (16 <= NUMBER_OF_KILLED && NUMBER_OF_KILLED <= 20) {

						spawnEnemy(eImg5, 60, 60, 3, 5);
						spawnEnemy(eImg4, 60, 60, 3, 5);

					} else if (21 <= NUMBER_OF_KILLED && NUMBER_OF_KILLED <= 25) {

						spawnEnemy(eImg6, 60, 60, 3, 6);
						spawnEnemy(eImg7, 60, 60, 3, 6);

					} else if (26 <= NUMBER_OF_KILLED && NUMBER_OF_KILLED <= 30) {

						spawnEnemy(eImg6, 60, 60, 3, 6);
						spawnEnemy(eImg7, 60, 60, 3, 7);
					} else if (31 <= NUMBER_OF_KILLED && NUMBER_OF_KILLED <= 45) {
						spawnEnemy(eImg8, 70, 70, 3, 8);
						spawnEnemy(eImg9, 70, 70, 3, 10);

					} else if (46 <= NUMBER_OF_KILLED && NUMBER_OF_KILLED <= 50) {
						spawnEnemy(eImg9, 70, 70, 3, 10);
						spawnEnemy(eImg10, 80, 80, 3, 15);

					} else {

						int r = random.nextInt(8);
						switch (r) {
						case 1: {
							spawnEnemy(boss1, 80, 80, 3, 15);
							spawnEnemy(eImg1, 60, 60, 2, 1);
							spawnEnemy(eImg1, 60, 60, 2, 1);
							break;
						}
						case 2: {

							spawnEnemy(boss2, 80, 80, 3, 15);
							spawnEnemy(eImg2, 60, 60, 2, 3);
							spawnEnemy(eImg2, 60, 60, 2, 3);

							break;
						}
						case 3: {
							spawnEnemy(boss3, 80, 80, 3, 15);
							spawnEnemy(eImg2, 60, 60, 2, 3);
							spawnEnemy(eImg1, 60, 60, 2, 1);

							break;
						}
						case 4: {

							spawnEnemy(boss3, 80, 80, 3, 15);
							spawnEnemy(eImg8, 70, 70, 3, 8);
							spawnEnemy(eImg9, 70, 70, 3, 10);

							break;
						}
						case 5: {
							spawnEnemy(boss1, 80, 80, 3, 15);
							spawnEnemy(boss2, 80, 80, 3, 15);
							spawnEnemy(boss3, 80, 80, 3, 15);

							break;
						}

						case 6: {
							spawnEnemy(boss1, 80, 80, 3, 15);
							spawnEnemy(eImg6, 60, 60, 3, 6);
							spawnEnemy(eImg7, 60, 60, 3, 7);

							break;
						}

						case 7: {
							spawnEnemy(boss3, 80, 80, 3, 15);
							spawnEnemy(eImg8, 60, 60, 3, 8);
							spawnEnemy(eImg9, 60, 60, 3, 10);

							break;
						}

						}

					}

					lastSpawnTime = now;
				}
			}
		};
		enemySpawner.start();
	}

	private void startBulletSpawner() {
		bulletSpawner = new AnimationTimer() {
			private long lastSpawnTime = 0;
			private static final long BULLET_SPAWN_COOLDOWN = 500_000_0000L;

			@Override
			public void handle(long now) {
				if (now - lastSpawnTime >= BULLET_SPAWN_COOLDOWN) {
					bulletSupport();

					lastSpawnTime = now;
				}
			}
		};
		bulletSpawner.start();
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

	private void starthealpointShieldSpwner() {
		healpointShieldSpwner = new AnimationTimer() {
			private long lastSpawnTime = 0;
			private static final long SHIELD_SPAWN_COOLDOWN = 1000_000_0000L; // 10s

			@Override
			public void handle(long now) {
				if (now - lastSpawnTime >= SHIELD_SPAWN_COOLDOWN) {
					healpointShield();

					lastSpawnTime = now;
				}
			}
		};
		healpointShieldSpwner.start();
	}

	private void spawnEnemy(Image eImg, int w, int h, int speed, int hp) {

		enemy = new Enemy((int) ((int) 200 + (Math.random() * (SCREEN_WIDTH - 60))),
				(int) ((int) 200 + (Math.random() * (SCREEN_HEIGHT - 60))), w, h, speed, hp, eImg);
		root.getChildren().add(enemy);

		createPortalEffect(enemy.getTranslateX(), enemy.getTranslateY(), 100, 100);
	}

	private void bulletSupport() {
		bulletSupport = new BulletSupport((int) ((int) 200 + (Math.random() * (SCREEN_WIDTH - 60))),
				(int) ((int) 200 + (Math.random() * (SCREEN_HEIGHT - 60))), 50, 50, bulletsupport);
		root.getChildren().add(bulletSupport);
	}

	private void healpointShield() {
		healpointShield = new HealSupport((int) ((int) 200 + (Math.random() * (SCREEN_WIDTH - 60))),
				(int) ((int) 200 + (Math.random() * (SCREEN_HEIGHT - 60))), 50, 50, healpointshield);
		root.getChildren().add(healpointShield);
	}

	private void update(long now) {

		if (!gameStart) {
			return;
		}

		// Snapshot the moving objects once per frame instead of re-streaming all
		// children several times (the old code did 4+ full scans + allocations).
		enemies.clear();
		bullets.clear();
		bulletSupports.clear();
		healSupports.clear();
		for (Node node : root.getChildren()) {
			if (node instanceof Enemy) {
				enemies.add((Enemy) node);
			} else if (node instanceof Bullet) {
				bullets.add((Bullet) node);
			} else if (node instanceof BulletSupport) {
				bulletSupports.add((BulletSupport) node);
			} else if (node instanceof HealSupport) {
				healSupports.add((HealSupport) node);
			}
		}

		pruneEffects(now);
		handleCollisions(bullets, enemies);
		handlePlayerMovement();
		handleBulletDirection();
		updateGameStatus();
		enemyMovement(enemies);
		enemyShooting(enemies);
		support(bulletSupports, healSupports);
		animatePortals(now);
		teleTransport();
		playerDead();
		playMusic();

		removeDeadNodes();
	}

	private void removeDeadNodes() {
		root.getChildren().removeIf(n -> {
			if (n instanceof Player) {
				return ((Player) n).isDead();
			} else if (n instanceof Enemy) {
				return ((Enemy) n).isDead();
			} else if (n instanceof Bullet) {
				return ((Bullet) n).isDead();
			} else if (n instanceof BulletSupport) {
				return ((BulletSupport) n).isDead();
			} else if (n instanceof HealSupport) {
				return ((HealSupport) n).isDead();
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

	private void updateBulletCount(int count) {
		if (count != lastBulletCountShown) {
			lastBulletCountShown = count;
			bulletCountText.setText("BULLETS  " + count);
		}
	}

	void updateGameStatus() {
		updateBulletCount(MAX_PLAYER_BULLETS - NUMBER_OF_BULLET);

		if (NUMBER_OF_KILLED != lastKilledShown) {
			lastKilledShown = NUMBER_OF_KILLED;
			killCountText.setText(String.valueOf(NUMBER_OF_KILLED));
		}
		double hp = (double) PLAYER_HEAL_POINT / 100;

		String style;
		if (hp >= 1) {
			style = "-fx-accent:blue;";
		} else if (hp >= 0.8) {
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
			if (hpValue != null) {
				hpValue.setText(String.valueOf(PLAYER_HEAL_POINT));
			}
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

			// Limited ammo: each shot consumes one bullet and shooting stops at
			// zero until the player collects a bullet supply. The empty sound is
			// throttled so holding fire does not restart it every frame.
			if (now - lastPlayerShotTime >= PLAYER_SHOOT_COOLDOWN) {
				if (NUMBER_OF_BULLET >= MAX_PLAYER_BULLETS) {
					if (now - lastLackSoundTime >= LACK_SOUND_COOLDOWN) {
						if (Onoff.gsSound) {
							lackBullet.play();
						}
						lastLackSoundTime = now;
					}
					lastPlayerShotTime = now;
					return;
				}

				bullet = new Bullet((int) ((Player) who).getTranslateX() + 20, (int) ((Player) who).getTranslateY(), bw,
						bh, bs, // Player bullet speed
						playerBulletImg, direction, "player", bp);
				root.getChildren().add(bullet);
				lastPlayerShotTime = now;

				if (Onoff.gsSound) {
					shootSound.play();
				}

				NUMBER_OF_BULLET++;
			}
		}
	}

	private void handleCollisions(List<Bullet> bullets, List<Enemy> enemies) {
		Bounds playerBounds = player.getBoundsInParent();

		// Cache enemy bounds once per frame. The old code recomputed a Bounds
		// object for every bullet/enemy pair, creating heavy garbage each frame.
		Bounds[] enemyBounds = new Bounds[enemies.size()];
		for (int i = 0; i < enemyBounds.length; i++) {
			enemyBounds[i] = enemies.get(i).getBoundsInParent();
		}

		for (Bullet bullet : bullets) {
			if (bullet.isDead()) {
				continue;
			}
			bullet.move();
			if (bullet.isDead()) {
				continue;
			}

			Bounds bulletBounds = bullet.getBoundsInParent();
			if ("enemy".equals(bullet.getOwner())) {
				if (bulletBounds.intersects(playerBounds)) {
					createHitEffect(player.getTranslateX(), player.getTranslateY(), 50, 50);
					bulletHit(bullet);
					if (Onoff.gsSound) {
						bulletHit.play();
					}
					createHitEffect(player.getTranslateX(), player.getTranslateY(), 40, 40);
					damagePlayer(200);
				}
			} else if ("player".equals(bullet.getOwner())) {
				// Only test against cached enemy bounds, not every node on the scene.
				for (int i = 0; i < enemies.size(); i++) {
					Enemy enemy = enemies.get(i);
					if (enemy.isDead()) {
						continue;
					}
					if (bulletBounds.intersects(enemyBounds[i])) {
						enemyDestroy(enemy);
						bulletHit(bullet);
						if (Onoff.gsSound) {
							bulletHit.play();
						}
						if (bullet.isDead()) {
							break;
						}
					}
				}
			}
		}

		// Check collision between enemy and player.
		for (int i = 0; i < enemies.size(); i++) {
			Enemy enemy = enemies.get(i);
			if (enemy.isDead()) {
				continue;
			}
			if (enemyBounds[i].intersects(playerBounds)) {
				enemyDestroy(enemy);
				createBodyHitEffect(player.getTranslateX(), player.getTranslateY(), 40, 40);
				damagePlayer(40);
			}
		}
	}

	private void damagePlayer(double explosionSize) {
		PLAYER_HEAL_POINT--;
		if (PLAYER_HEAL_POINT < 10) {
			createExplosion(player.getTranslateX(), player.getTranslateY(), explosionSize, explosionSize);
			if (Onoff.gsSound) {
				explosionSound.play();
			}
			player.setDead(true);
		}
	}

	private void enemyShooting(List<Enemy> enemies) {
		long now = System.nanoTime();
		double pX = player.getTranslateX() + player.getFitWidth() / 2;
		double pY = player.getTranslateY() + player.getFitHeight() / 2;

		for (Enemy enemy : enemies) {
			if (enemy.isDead()) {
				continue;
			}

			double eX = enemy.getTranslateX() + enemy.getFitWidth() / 2;
			double eY = enemy.getTranslateY() + enemy.getFitHeight() / 2;
			double dx = pX - eX;
			double dy = pY - eY;
			double dist = Math.hypot(dx, dy);

			if (dist < 1 || dist > ENEMY_SHOOT_RANGE) {
				continue;
			}
			if (now - enemy.getLastShotTime() < enemy.getShootCooldown()) {
				continue;
			}

			enemy.setLastShotTime(now);

			// Aim directly at the player's current position.
			double angle = Math.atan2(dy, dx);
			int count = enemy.getHealPoint() >= 8 ? 3 : 1;
			double gap = 16;
			double perpX = -Math.sin(angle);
			double perpY = Math.cos(angle);

			// Tougher enemies fire a parallel volley: several bullets sharing the
			// same aim angle, offset sideways.
			for (int i = 0; i < count; i++) {
				double offset = (i - (count - 1) / 2.0) * gap;
				double spawnX = eX + perpX * offset - 5;
				double spawnY = eY + perpY * offset - 20;
				Bullet shot = new Bullet((int) spawnX, (int) spawnY, 10, 40, ENEMY_BULLET_SPEED,
						enemyBulletImage, angle, "enemy", 1);
				root.getChildren().add(shot);
			}

			if (Onoff.gsSound && now - lastEnemyShootSoundTime >= ENEMY_SOUND_COOLDOWN) {
				shootSound.play();
				lastEnemyShootSoundTime = now;
			}
		}
	}

	private void enemyMovement(List<Enemy> enemies) {
		double pX = player.getTranslateX() + player.getFitWidth() / 2;
		double pY = player.getTranslateY() + player.getFitHeight() / 2;
		boolean useSeparation = enemies.size() <= 40;

		for (Enemy enemy : enemies) {
			if (enemy.isDead()) {
				continue;
			}

			double eX = enemy.getTranslateX() + enemy.getFitWidth() / 2;
			double eY = enemy.getTranslateY() + enemy.getFitHeight() / 2;
			double dx = pX - eX;
			double dy = pY - eY;
			double dist = Math.hypot(dx, dy);
			if (dist < 0.001) {
				continue;
			}

			double dirX = dx / dist;
			double dirY = dy / dist;
			double step = enemy.getSpeed() * GameObject.deltaScale;

			// Keep a standoff distance: approach when far, retreat when close,
			// and orbit the player in between.
			double standoff = 240;
			double moveX;
			double moveY;
			if (dist > standoff + 80) {
				moveX = dirX;
				moveY = dirY;
			} else if (dist < standoff - 80) {
				moveX = -dirX;
				moveY = -dirY;
			} else {
				moveX = -dirY * enemy.getStrafeDir();
				moveY = dirX * enemy.getStrafeDir();
			}

			// Light separation so enemies do not stack into one blob.
			if (useSeparation) {
				double sepX = 0;
				double sepY = 0;
				for (Enemy other : enemies) {
					if (other == enemy || other.isDead()) {
						continue;
					}
					double ox = eX - (other.getTranslateX() + other.getFitWidth() / 2);
					double oy = eY - (other.getTranslateY() + other.getFitHeight() / 2);
					double od = Math.hypot(ox, oy);
					if (od > 1 && od < 90) {
						sepX += ox / od;
						sepY += oy / od;
					}
				}
				moveX += sepX * 0.35;
				moveY += sepY * 0.35;
			}

			// Enemies avoid teleport pads instead of using them.
			double avoidRadius = PORTAL_SIZE * 1.5 + 40;
			for (Portal portal : portals) {
				double pcx = portal.node.getTranslateX() + PORTAL_SIZE / 2;
				double pcy = portal.node.getTranslateY() + PORTAL_SIZE / 2;
				double ax = eX - pcx;
				double ay = eY - pcy;
				double ad = Math.hypot(ax, ay);
				if (ad > 1 && ad < avoidRadius) {
					double strength = (avoidRadius - ad) / avoidRadius;
					moveX += (ax / ad) * strength * 1.8;
					moveY += (ay / ad) * strength * 1.8;
				}
			}

			double nx = enemy.getTranslateX() + moveX * step;
			double ny = enemy.getTranslateY() + moveY * step;
			if (nx < 0) {
				nx = 0;
			} else if (nx > SCREEN_WIDTH - enemy.getFitWidth()) {
				nx = SCREEN_WIDTH - enemy.getFitWidth();
			}
			if (ny < 0) {
				ny = 0;
			} else if (ny > SCREEN_HEIGHT - enemy.getFitHeight()) {
				ny = SCREEN_HEIGHT - enemy.getFitHeight();
			}
			enemy.setTranslateX(nx);
			enemy.setTranslateY(ny);

			// Always face the player so aimed shots look correct.
			double facing = Math.toDegrees(Math.atan2(dy, dx)) + 90;
			if (enemy.getRotate() != facing) {
				enemy.setRotate(facing);
			}
		}
	}

	private void support(List<BulletSupport> bulletSupports, List<HealSupport> healSupports) {
		for (BulletSupport bulletSupport : bulletSupports) {
			if (bulletSupport.getBoundsInParent().intersects(player.getBoundsInParent())) {

				bulletSupport.setDead(true);
				if (Onoff.gsSound) {
					bulletFill.play();
				}

				MAX_PLAYER_BULLETS += 20;

			}
		}

		for (HealSupport healSupport : healSupports) {
			if (healSupport.getBoundsInParent().intersects(player.getBoundsInParent())) {

				healSupport.setDead(true);
				if (Onoff.gsSound) {
					hpFill.play();
				}

				PLAYER_HEAL_POINT += 20;

			}
		}
	}

	private void enemyDestroy(Enemy enemy) {
		createHitEffect(enemy.getTranslateX(), enemy.getTranslateY(), 40, 40);
		enemy.setHealPoint(enemy.getHealPoint() - 1);
		if (enemy.getHealPoint() == 0) {
			enemy.setDead(true);
			createExplosion(enemy.getTranslateX(), enemy.getTranslateY(), 100, 100);
			NUMBER_OF_KILLED++;
			if (Onoff.gsSound) {
				explosionSound.play();
			}

			return;
		}

	}

	private void bulletHit(Bullet bullet) {

		bullet.setPenetrate(bullet.getPenetrate() - 1);
		if (bullet.getPenetrate() == 0) {
			bullet.setDead(true);
		}

	}

	private void addPortal(int x, int y, int pairId) {
		Image image = pairId == 0 ? portalCyanImage : portalMagentaImage;
		GameObject node = new GameObject(x, y, PORTAL_SIZE, PORTAL_SIZE, image);
		node.setPreserveRatio(true);
		node.setSmooth(true);
		node.setMouseTransparent(true);

		Label tag = new Label(pairId == 0 ? "A" : "B");
		tag.getStyleClass().add(pairId == 0 ? "portal-tag-a" : "portal-tag-b");
		tag.setPrefWidth(PORTAL_SIZE);
		tag.setAlignment(Pos.CENTER);
		tag.setMouseTransparent(true);
		tag.setViewOrder(-5);
		tag.setLayoutX(x);
		tag.setLayoutY(y + PORTAL_SIZE + 4);

		root.getChildren().add(node);
		root.getChildren().add(tag);

		portals.add(new Portal(node, tag, x, y, pairId, Math.random() * Math.PI * 2));
	}

	private void animatePortals(long now) {
		double t = (now - portalAnimStart) / 1_000_000_000.0;
		for (Portal portal : portals) {
			// Wide, slow wander so each pad drifts like a galaxy in space while
			// staying in its general corner.
			double x = portal.baseX
					+ Math.sin(t * 0.50 + portal.phase) * 90
					+ Math.sin(t * 0.23 + portal.phase * 2.0) * 30;
			double y = portal.baseY
					+ Math.cos(t * 0.41 + portal.phase * 1.3) * 70
					+ Math.cos(t * 0.19 + portal.phase) * 20;

			portal.node.setTranslateX(x);
			portal.node.setTranslateY(y);
			portal.node.setRotate((t * 15 + portal.phase * 57.3) % 360);

			// Gentle breathing scale and glow pulse.
			double scale = 0.8 + 0.4 * (0.5 + 0.5 * Math.sin(t * 1.6 + portal.phase));
			portal.node.setScaleX(scale);
			portal.node.setScaleY(scale);

			double pulse = 0.75 + 0.25 * (0.5 + 0.5 * Math.sin(t * 2.2 + portal.phase));
			portal.node.setOpacity(pulse);

			// Keep the pair label centred under the (scaled) pad.
			portal.tag.setLayoutX(x);
			portal.tag.setLayoutY(y + PORTAL_SIZE * (1 + scale) / 2 + 4);
			portal.tag.setOpacity(pulse);
		}
	}

	private void teleTransport() {
		long now = System.nanoTime();

		// Only the hero uses the portals. Enemies steer around them instead
		// (see the avoidance in enemyMovement).
		if (now - lastPlayerTeleportTime >= TELEPORT_COOLDOWN) {
			Portal touched = portalTouchedBy(player);
			if (touched != null) {
				teleportThrough(player, touched);
				lastPlayerTeleportTime = now;
			}
		}
	}

	private Portal portalTouchedBy(Node entity) {
		Bounds bounds = entity.getBoundsInParent();
		for (Portal portal : portals) {
			Rectangle2D area = new Rectangle2D(portal.node.getTranslateX(), portal.node.getTranslateY(),
					PORTAL_SIZE, PORTAL_SIZE);
			if (area.intersects(bounds.getMinX(), bounds.getMinY(), bounds.getWidth(), bounds.getHeight())) {
				return portal;
			}
		}
		return null;
	}

	private Portal pairedPortal(Portal from) {
		for (Portal portal : portals) {
			if (portal != from && portal.pairId == from.pairId) {
				return portal;
			}
		}
		return null;
	}

	private void teleportThrough(Node entity, Portal from) {
		Portal destination = pairedPortal(from);
		if (destination == null) {
			return;
		}

		double fromCenterX = from.node.getTranslateX() + PORTAL_SIZE / 2;
		double fromCenterY = from.node.getTranslateY() + PORTAL_SIZE / 2;
		double destCenterX = destination.node.getTranslateX() + PORTAL_SIZE / 2;
		double destCenterY = destination.node.getTranslateY() + PORTAL_SIZE / 2;

		double width = 60;
		double height = 60;
		if (entity instanceof ImageView) {
			ImageView view = (ImageView) entity;
			width = view.getFitWidth();
			height = view.getFitHeight();
		}

		// Deposit the entity just inside the screen from the destination pad,
		// so it flies out of the portal instead of sitting on top of it.
		double dirX = SCREEN_WIDTH / 2 - destCenterX;
		double dirY = SCREEN_HEIGHT / 2 - destCenterY;
		double length = Math.hypot(dirX, dirY);
		if (length < 1) {
			dirX = 0;
			dirY = 1;
			length = 1;
		}
		dirX /= length;
		dirY /= length;

		double push = PORTAL_SIZE / 2 + Math.max(width, height) / 2 + 12;
		double nx = destCenterX + dirX * push - width / 2;
		double ny = destCenterY + dirY * push - height / 2;

		if (nx < 0) {
			nx = 0;
		} else if (nx > SCREEN_WIDTH - width) {
			nx = SCREEN_WIDTH - width;
		}
		if (ny < 0) {
			ny = 0;
		} else if (ny > SCREEN_HEIGHT - height) {
			ny = SCREEN_HEIGHT - height;
		}

		entity.setTranslateX(nx);
		entity.setTranslateY(ny);

		// Swirl effects at both ends for the "fly onto another portal" look.
		createPortalEffect(fromCenterX, fromCenterY, PORTAL_SIZE, PORTAL_SIZE);
		createPortalEffect(destCenterX, destCenterY, PORTAL_SIZE, PORTAL_SIZE);
	}

	public void handleKeyPressed(KeyCode keyCode) {
		currentlyActiveKeys.add(keyCode);
	}

	public void handleKeyReleased(KeyCode keyCode) {
		currentlyActiveKeys.remove(keyCode);
	}

	private void addEffect(Node node, long lifetimeNanos) {
		root.getChildren().add(node);
		effects.add(new Effect(node, System.nanoTime() + lifetimeNanos));
	}

	private void createExplosion(double x, double y, double width, double height) {
		ImageView explosion = new ImageView(explosionImage);
		explosion.setFitWidth(width);
		explosion.setFitHeight(height);
		explosion.setX(x - width / 2);
		explosion.setY(y - height / 2);

		addEffect(explosion, 300_000_000L);
	}

	private void createHitEffect(double x, double y, double width, double height) {
		ImageView hittingEffect = new ImageView(hitEffect);
		hittingEffect.setFitWidth(width);
		hittingEffect.setFitHeight(height);
		hittingEffect.setX(x - width / 2);
		hittingEffect.setY(y - height / 2);

		addEffect(hittingEffect, 300_000_000L);
	}

	private void createBodyHitEffect(double x, double y, double width, double height) {
		ImageView hittingEffect = new ImageView(bodyHit);
		hittingEffect.setFitWidth(width);
		hittingEffect.setFitHeight(height);
		hittingEffect.setX(x - width / 2);
		hittingEffect.setY(y - height / 2);

		addEffect(hittingEffect, 300_000_000L);
	}

	private void createPortalEffect(double x, double y, double width, double height) {
		ImageView effect = new ImageView(portalEffect);
		effect.setFitWidth(width);
		effect.setFitHeight(height);
		effect.setX(x - width / 2);
		effect.setY(y - height / 2);

		addEffect(effect, 1_000_000_000L);
	}

	private void removeAllEnemies() {
		root.getChildren().removeIf(node -> node instanceof Enemy);
	}

	private void removeAllBullets() {
		root.getChildren().removeIf(node -> node instanceof Bullet);
	}

	private void playerDead() {

		if (player.isDead()) {

			gameisRunning();
			HomeUIController.GameStart = false;
			stopAllTimers();
			removeAllEnemies();
			removeAllBullets();
			effects.clear();
			backgroundMusic.stop();
			musicStarted = false;
			// Clear the root pane of all nodes (except the player if needed)
			root.getChildren().clear();

			try {

				gameOver(root);

				// Restart the game by initializing a new instance of GamePanel

				player.setDead(false);
			} catch (IOException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}

		}

	}

	private void playMusic() {
		if (!gameStart) {
			backgroundMusic.stop();
			musicStarted = false;
			return;
		}

		if (Onoff.bgSound) {
			if (!musicStarted) {
				backgroundMusic.setLooping(true);
				backgroundMusic.play();
				musicStarted = true;
			}
		} else if (musicStarted) {
			backgroundMusic.stop();
			musicStarted = false;
		}
	}

	private void gameOver(Node node) throws IOException {

		// Hide the current stage
		Stage stage = (Stage) node.getScene().getWindow();
		stage.hide();

		// Load the GameOverUI.fxml
		FXMLLoader loader = new FXMLLoader(Resources.url("GameOverUI.fxml"));
		Parent root = loader.load();

		// Show the Game Over stage
		Stage gameOverStage = new Stage();
		gameOverStage.setScene(new Scene(root));
		gameOverStage.setResizable(false);
		Image icon = new Image(Resources.stream("../images/logo/ship.png"));
		gameOverStage.getIcons().add(icon);
		gameOverStage.setTitle("NovaStrike");
		gameOverStage.show();

	}

	static void gameRestart() {
		HomeUIController.gameStage = null;
		LONG_TIME = 0;
		NUMBER_OF_BULLET = 0;
		NUMBER_OF_KILLED = 0;
		MAX_PLAYER_BULLETS = 50;
		PLAYER_HEAL_POINT = 100;

	}

	@Override
	public void initialize(URL location, ResourceBundle resources) {

	}

}
