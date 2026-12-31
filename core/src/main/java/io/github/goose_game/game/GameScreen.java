package io.github.goose_game.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import io.github.goose_game.Main;
import io.github.goose_game.game.items.AchievementTracker;
import io.github.goose_game.game.items.FoghornItem;
import io.github.goose_game.game.items.ForceFieldItem;
import io.github.goose_game.game.items.TeleportItem;
import io.github.goose_game.mapgen.MapGenerator;
import io.github.goose_game.mapgen.TileMap;
import io.github.goose_game.mapgen.TileMapRenderer;
import io.github.goose_game.mapgen.TileType;
import io.github.goose_game.state.GameState;
import io.github.goose_game.state.GameStateManager;
import io.github.goose_game.utils.DefaultSkin;
import io.github.goose_game.utils.Node;
import java.util.ArrayList;
import java.util.Iterator;

/**
 * Main gameplay screen, which owns the scene graph (player, enemies, weapons), the world camera,
 * and the HUD (timer, score, attack warning, health bar), and drives the 5 minute survival round.
 *
 * <p>The round is won by surviving until the timer reaches zero, or lost if the player's health
 * reaches zero. Halfway through the round a large enemy spawns. Win, lose and pause transitions are
 * delegated to the {@link GameStateManager}.
 */
public class GameScreen extends ScreenAdapter {

  // Gameplay values
  private static final int INVENTORY_SLOT_COUNT = 10;
  private static final float WORLD_WIDTH = 320f;
  private static final float WORLD_HEIGHT = 320f;
  private static final float GAME_DURATION_SECONDS = 5 * 60;
  private static final float ESCAPE_SCORE = 500; // PLACEHOLDER SCORE VALUE, CHANGE LATER!!
  private static final float ATTACK_MESSAGE_DURATION_SECONDS = 3f;

  // Framework
  private final GameStateManager stateManager;

  private final Batch batch;
  private final TextureAtlas atlas;
  private final Viewport viewport = new ExtendViewport(WORLD_WIDTH, WORLD_HEIGHT);
  private final OrthographicCamera camera = new OrthographicCamera();

  // HUD
  private final Stage hudStage = new Stage(new ScreenViewport());

  private final Label timerLabel;
  private final Label scoreBoostLabel;
  private final Label scoreLabel;
  private final Label seedsLabel;
  private final Label swingLabel;
  private final Label eventsLabel;
  private final Label freezeLabel;
  private final Label attackTitle;
  private final Label attackLabel;
  private final Label lectureLabel;
  private final Image[] inventorySlotImages = new Image[INVENTORY_SLOT_COUNT];
  private final Texture[] inventoryTextures = new Texture[INVENTORY_SLOT_COUNT];
  private final Table[] inventorySlots = new Table[INVENTORY_SLOT_COUNT];
  private final Label[] inventoryQuantityLabels = new Label[INVENTORY_SLOT_COUNT];
  private final Label[] inventoryPositionLabels = new Label[INVENTORY_SLOT_COUNT];
  private float scoreBoostLabelCounter = 0f;
  private boolean isScoreBoostLabel = false;
  private boolean firstBuilding = true;

  private final ArrayList<ScorePopup> scorePopups = new ArrayList<>();

  // Scene & Rendering
  private final Skin skin;
  private final Node root = new Node(0, 0, 0, 0);

  private final TileMap map;
  private final TileMapRenderer renderer;

  private final Texture seedTexture;
  private final SeedWeapon seedWeapon;
  private final Animation<Sprite> stickAttackTexture;
  Player player;

  // Game state
  private EnemyManager enemyManager;
  private boolean largeEnemySpawned;
  private boolean towerDefenceEventSpawned = false;
  private boolean towerDefenceXpAwarded = false;
  private boolean showAttackLabel = true;
  private float remainingTime = GAME_DURATION_SECONDS;
  private float attackMessageTime = ATTACK_MESSAGE_DURATION_SECONDS;
  private float scoreRemainder;
  private int score = 0;
  private int displayedSwingCount;
  private int eventsEncountered;
  private int displayedEventsEncountered;
  private int displayedSeconds = -1;
  private Inventory playerInventory = new Inventory();
  private boolean keyStandVisited = false;
  private final AchievementTracker achievements = new AchievementTracker();
  private final Label achievementLabel;
  private float achievementTime = 0f;

  // Debug
  private boolean showEntityBounds;
  private final ShapeRenderer debugShapeRenderer = new ShapeRenderer();

  /**
   * Creates the game screen, builds the HUD, and sets up the player, enemy manager and weapon.
   *
   * @param game application instance providing the shared sprite batch
   * @param stateManager the current {@link GameStateManager} instance
   * @param map the generated map of the game
   */
  public GameScreen(Main game, GameStateManager stateManager, TileMap map) {
    this.stateManager = stateManager;
    this.batch = game.getBatch();
    this.atlas = new TextureAtlas(Gdx.files.internal("spritesheet.atlas"));
    this.seedTexture = new Texture(Gdx.files.internal("seeds.png"));
    this.seedTexture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
    this.skin = DefaultSkin.getSkin();

    // Initialise HUD elements
    timerLabel = new Label("", new Label.LabelStyle(skin.getFont("title"), Color.WHITE));
    scoreBoostLabel = new Label("", new Label.LabelStyle(skin.getFont("default"), Color.WHITE));
    scoreLabel =
        new Label(
            "Score: 0/" + ESCAPE_SCORE, new Label.LabelStyle(skin.getFont("default"), Color.WHITE));
    seedsLabel = new Label("Seeds: 0", new Label.LabelStyle(skin.getFont("default"), Color.WHITE));
    seedsLabel.setVisible(false);
    swingLabel =
        new Label("Baguette Swipes: 0", new Label.LabelStyle(skin.getFont("default"), Color.WHITE));
    eventsLabel =
        new Label(
            "Events Encountered: 0/5", new Label.LabelStyle(skin.getFont("default"), Color.WHITE));
    freezeLabel =
        new Label(
            "Freeze Rays: 0   (Left to activate, F to use)",
            new Label.LabelStyle(skin.getFont("default"), Color.WHITE));
    freezeLabel.setVisible(false);
    attackTitle =
        new Label(
            "Escape the university campus!",
            new Label.LabelStyle(skin.getFont("title"), Color.WHITE));
    attackTitle.setAlignment(Align.center);
    attackLabel =
        new Label(
            "Press 1 to equip your baguette or 2 to equip seeds. "
                + "press left click to use your equipped item!"
                + "Earn enough points and reach the bus stop to escape!",
            new Label.LabelStyle(skin.getFont("default"), Color.WHITE));
    attackLabel.setWrap(true);
    attackLabel.setAlignment(Align.center);

    Table timerTable = new Table();
    timerTable.setFillParent(true);
    timerTable.top();
    timerTable.add(timerLabel).padTop(12);
    hudStage.addActor(timerTable);

    Table scoreBoostTable = new Table();
    scoreBoostTable.setFillParent(true);
    scoreBoostTable.top();
    scoreBoostTable.add(scoreBoostLabel).padTop(100);
    hudStage.addActor(scoreBoostTable);

    // Achievement notification
    achievementLabel = new Label("", new Label.LabelStyle(skin.getFont("default"), Color.GOLD));

    Table achievementTable = new Table();
    achievementTable.setFillParent(true);
    achievementTable.top();

    achievementTable.add(achievementLabel).padTop(145);

    hudStage.addActor(achievementTable);

    Table scoreTable = new Table();
    scoreTable.setFillParent(true);
    scoreTable.top().left();
    scoreTable.add(scoreLabel).padTop(12).padLeft(12);
    hudStage.addActor(scoreTable);

    Table seedsTable = new Table();
    seedsTable.setFillParent(true);
    seedsTable.bottom().left();
    seedsTable.add(seedsLabel).padBottom(64).padLeft(12);
    hudStage.addActor(seedsTable);

    Table swingTable = new Table();
    swingTable.setFillParent(true);
    swingTable.top().left();
    swingTable.add(swingLabel).padTop(50).padLeft(12).row();
    hudStage.addActor(swingTable);

    Table eventsTable = new Table();
    eventsTable.setFillParent(true);
    eventsTable.top().left();
    eventsTable.add(eventsLabel).padTop(88).padLeft(12).row();
    hudStage.addActor(eventsTable);

    Table freezeTable = new Table();
    freezeTable.setFillParent(true);
    freezeTable.top().left();
    freezeTable.add(freezeLabel).padTop(126).padLeft(12).row();
    hudStage.addActor(freezeTable);

    Table attackTable = new Table();
    attackTable.setFillParent(true);
    attackTable.center();
    attackTable.add(attackTitle).width(500).padLeft(12).padRight(12).padBottom(16).row();
    attackTable.add(attackLabel).width(500).padLeft(12).padRight(12).row();
    hudStage.addActor(attackTable);
    lectureLabel = new Label("", new Label.LabelStyle(skin.getFont("default"), Color.WHITE));

    lectureLabel.setAlignment(Align.center);
    lectureLabel.setWrap(true);
    lectureLabel.setVisible(false);

    Table lectureTable = new Table();
    lectureTable.setFillParent(true);
    lectureTable.center();

    lectureTable.add(lectureLabel).width(500).padBottom(100);

    hudStage.addActor(lectureTable);

    // Inventory Bar
    Table inventoryLayout = new Table();
    inventoryLayout.setFillParent(true);
    inventoryLayout.bottom();

    Table inventoryBar = new Table();
    inventoryBar.setBackground(skin.newDrawable("white", new Color(0f, 0f, 0f, 0.8f)));
    inventoryBar.pad(6);

    // Set up the template of the inventory bar.

    for (int i = 0; i < INVENTORY_SLOT_COUNT; i++) {
      Table slot = new Table();
      slot.setBackground(skin.newDrawable("white", Color.GRAY));
      inventorySlots[i] = slot;

      Table emptySlot = new Table();
      emptySlot.setBackground(skin.newDrawable("white", Color.DARK_GRAY));
      Image itemImage = new Image();
      itemImage.setVisible(false);
      inventorySlotImages[i] = itemImage;

      Label quantityLabel = new Label("", new Label.LabelStyle(skin.getFont("small"), Color.WHITE));
      quantityLabel.setAlignment(Align.center);
      quantityLabel.setVisible(false);

      inventoryQuantityLabels[i] = quantityLabel;

      Label slotLabel;

      // Add corresponding number to the inventory slot.

      if (i == 9) {
        slotLabel = new Label("0", new Label.LabelStyle(skin.getFont("small"), Color.WHITE));
      } else {
        slotLabel =
            new Label(
                String.valueOf(i + 1), new Label.LabelStyle(skin.getFont("small"), Color.WHITE));
        slotLabel.setAlignment(Align.center);
        slotLabel.setVisible(true);
      }

      inventoryPositionLabels[i] = slotLabel;

      emptySlot.add(itemImage).size(34, 34).pad(2);
      emptySlot.row();
      emptySlot.add(quantityLabel).height(14).center().padBottom(2);
      // Main slot
      slot.add(emptySlot).size(38, 54).pad(2);

      // Container for slot + position label
      Table slotContainer = new Table();
      slotContainer.add(slot).size(42, 58).row();
      slotContainer.add(slotLabel).height(16).center();

      // Add container to inventory bar
      inventoryBar.add(slotContainer).size(42, 74).pad(2);
    }

    inventoryLayout.add(inventoryBar).padBottom(10);
    hudStage.addActor(inventoryLayout);

    // Render map
    this.map = map;
    this.renderer = new TileMapRenderer(this.map, stateManager);

    // styling 2d image textures to look sharp and not blurry.

    for (Texture texture : atlas.getTextures()) {
      texture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
    }

    // creates the animation texture for the baguette swipe.

    this.stickAttackTexture =
        new Animation<>(1, atlas.createSprites("sheet_6_katana_slash"), Animation.PlayMode.NORMAL);

    float spawnX = map.getSpawnPosition().x;
    float spawnY = map.getSpawnPosition().y;

    // creates the player object and spawns it.

    this.root.addChild(
        "player", new Player(spawnX, spawnY, 16, 20, atlas, map, 64, 200, camera, playerInventory));

    // adds the baguette swipe animation to the player.

    this.root
        .get_child("player")
        .addChild(
            "weapon_test", new Weapon(0, 0, 32, 32, stickAttackTexture, atlas, 1, 20, 5, 120));

    this.seedWeapon = new SeedWeapon(new Sprite(seedTexture), map);
    this.root.get_child("player").addChild("seed_weapon", seedWeapon);

    // Spawn enemies
    enemyManager =
        new EnemyManager(
            atlas, (Player) this.root.get_child("player"), map, this::onEnemyDispersed);
    this.root.addChild("enemyManager", enemyManager);

    // Initialise camera
    viewport.setCamera(camera);
    camera.position.set(spawnX, spawnY, 0);
  }

  @Override
  public void resize(int width, int height) {
    viewport.update(width, height, false);
    hudStage.getViewport().update(width, height, true);
  }

  @Override
  public void render(float delta) {
    ScreenUtils.clear(0, 0, 0.1f, 1);
    update(delta);

    // Keep the camera within the map and bush border
    float border = MapGenerator.TILE_SIZE * 2;

    float halfWidth = camera.viewportWidth / 2;
    float halfHeight = camera.viewportHeight / 2;

    float mapSize = MapGenerator.MAP_SIZE;

    camera.position.x =
        MathUtils.clamp(camera.position.x, halfWidth - border, mapSize - halfWidth + border);

    camera.position.y =
        MathUtils.clamp(camera.position.y, halfHeight - border, mapSize - halfHeight + border);

    viewport.apply();
    batch.setProjectionMatrix(viewport.getCamera().combined);
    batch.begin();
    renderer.render(batch, camera);
    root.draw(batch);

    drawScorePopups();

    batch.end();

    if (showEntityBounds) {
      debugShapeRenderer.setProjectionMatrix(camera.combined);
      debugShapeRenderer.begin(ShapeRenderer.ShapeType.Line);
      debugShapeRenderer.setColor(Color.GREEN);
      root.drawDebugBounds(debugShapeRenderer);
      debugShapeRenderer.end();
    }

    drawPlayerHealthBar();

    // Draw the items that can be picked up on the screen from playerInventory

    hudStage.act(delta);
    seedsLabel.setText("Seeds: " + seedWeapon.getAmmo());
    hudStage.draw();
  }

  /**
   * Retrieves the counter/quantity left for a given item.
   *
   * @param slot the item to retrieve the quantity of.
   * @return a string representation of the quantity to display in the item's slot.
   */
  private String getInventoryQuantity(int slot) {
    Player player = (Player) root.get_child("player");

    return switch (slot) {
      case 0 -> "-";
      case 1 -> String.valueOf(seedWeapon.getAmmo());
      case 2 ->
          String.valueOf(
              ((FoghornItem) playerInventory.getPlayerInventory()[2]).getActivationLeft());
      case 3 ->
          String.valueOf(
              ((TeleportItem) playerInventory.getPlayerInventory()[3]).getActivationLeft());
      case 4 ->
          String.valueOf(
              ((ForceFieldItem) playerInventory.getPlayerInventory()[4]).getActivationLeft());
      case 5 -> String.valueOf(enemyManager.getFreezeRayCounter());
      case 6 -> String.valueOf(player.getBoatCounter());
      case 7 -> String.valueOf(player.getKeyCardCounter());
      case 8 -> "1";
      case 9 -> String.valueOf(player.getKeysCounter());
      default -> "";
    };
  }

  /**
   * Updates the inventory bar to show which items are currently in the inventory, and the quantity
   * of each item in the inventory.
   */
  void updateInventoryBar() {
    var items = playerInventory.getPlayerInventory();

    for (int i = 0; i < INVENTORY_SLOT_COUNT; i++) {
      var item = items[i];
      Image image = inventorySlotImages[i];
      Label quantityLabel = inventoryQuantityLabels[i];

      // display the item icon if there is an item in that slot, otherwise hide the
      // image
      if (item.getInventoryState()) {
        if (inventoryTextures[i] == null) {
          inventoryTextures[i] = new Texture(Gdx.files.internal(item.getFilePath()));

          image.setDrawable(new TextureRegionDrawable(new TextureRegion(inventoryTextures[i])));
        }
        image.setVisible(true);
        quantityLabel.setText(getInventoryQuantity(i));

        quantityLabel.setVisible(true);
      } else {
        image.setVisible(false);
        quantityLabel.setVisible(false);
      }

      // highlight the selected slot
      if (i == playerInventory.getSelectedSlot()) {
        inventorySlots[i].setBackground(skin.newDrawable("white", Color.GOLD));
      } else {
        inventorySlots[i].setBackground(skin.newDrawable("white", Color.GRAY));
      }
    }
  }

  /** Draws a health bar beneath the player in world space. */
  private void drawPlayerHealthBar() {
    Player player = (Player) root.get_child("player");
    float width = 24f;
    float height = 3f;
    float x = player.position.x - width / 2;
    float y = player.position.y - 14f;

    debugShapeRenderer.setProjectionMatrix(camera.combined);
    debugShapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
    debugShapeRenderer.setColor(Color.DARK_GRAY);
    debugShapeRenderer.rect(x, y, width, height);
    debugShapeRenderer.setColor(Color.GREEN);
    debugShapeRenderer.rect(x, y, width * player.getHealth() / player.getMaxHealth(), height);
    debugShapeRenderer.end();
  }

  /** Draws score popups, flashing them on and off while they are active. */
  private void drawScorePopups() {
    for (ScorePopup popup : scorePopups) {
      float elapsed = 0.5f - popup.timeRemaining;
      if (((int) (elapsed / 0.1f)) % 2 == 0) {
        skin.getFont("small").draw(batch, popup.text, popup.x, popup.y + 18);
      }
    }
  }

  /**
   * Awards the enemies dispersal score and spawns a score popup at its position.
   *
   * @param enemy the enemy that was dispersed
   */
  private void onEnemyDispersed(Enemy enemy) {
    int points = enemy.getDispersalScore();
    enemyManager.incrementGeeseDispersed();
    score += points;
    if (points == 50) {
      updateScoreBoostLabel(points, 2);
    }
    updateScoreLabel();
    scorePopups.add(new ScorePopup("+" + points, enemy.position.x, enemy.position.y));
  }

  /**
   * Awards one point per second survived.
   *
   * @param delta time elapsed since the last frame, in seconds
   */
  private void updateScore(float delta) {
    scoreRemainder += delta;
    int earnedPoints = (int) scoreRemainder;
    Player player = (Player) root.get_child("player");
    if (earnedPoints > 0) {
      score += earnedPoints;

      // If there is a pending score from the building event add this to the main score.
      score += player.getBuildingEventScore();
      if (player.getBuildingEventScore() != 0) {

        // Ensure eventsEncountered only increases once for the building event.
        if (firstBuilding) {
          eventsEncountered++;
          firstBuilding = false;
        }

        // Inform the user that their score has been changed due to the event.
        updateScoreBoostLabel(player.getBuildingEventScore(), 3);
      }

      // Ensure the minus score doesn't take the players score below 0.
      score = Math.max(score, 0);
      player.setBuildingEventScore(0);
      updateScoreLabel();
      scoreRemainder -= earnedPoints;
      updateScoreLabel();
    }
  }

  /** Refreshes the score label text. */
  private void updateScoreLabel() {
    scoreLabel.setText(
        "Score: "
            + score
            + " / "
            + ESCAPE_SCORE); // player knows how many points they need to escape
  }

  /**
   * Inform the user of a change in their score based on the given event.
   *
   * @param score the change in score caused by the event.
   * @param event a number to identify which event has been triggered.
   */
  private void updateScoreBoostLabel(int score, int event) {
    if (event == 1) {
      scoreBoostLabel.setText("Snack Stand Defended: +" + score);
    }

    if (event == 2) {
      scoreBoostLabel.setText("Large Goose Dispersed: +" + score);
    }

    if (event == 3) {
      if (score == 50) {
        scoreBoostLabel.setText("Building entered safely: +" + score);
      } else {
        scoreBoostLabel.setText("You are stuck:" + score);
      }
    }

    if (event == 4) {
      scoreBoostLabel.setText("Key Used: +" + score);
      System.out.println("key event");
    }

    if (event == 5) {
      scoreBoostLabel.setText("Golden Goose Triggered: +" + score);
    }

    // trigger the score boost label to be shown for 2 seconds.
    scoreBoostLabelCounter = 2f;
    isScoreBoostLabel = true;
  }

  /**
   * Ticks down popup lifetimes and removes expired ones.
   *
   * @param delta time elapsed since the last frame, in seconds
   */
  private void updateScorePopups(float delta) {
    Iterator<ScorePopup> iterator = scorePopups.iterator();
    while (iterator.hasNext()) {
      ScorePopup popup = iterator.next();
      popup.timeRemaining -= delta;
      if (popup.timeRemaining <= 0) {
        iterator.remove();
      }
    }
  }

  /**
   * Advances the game by one frame
   *
   * <p>Handles the debug toggle and pause key, updates the timer, score, the large enemy event,
   * scene nodes, win/lose checks and the camera.
   *
   * @param delta time elapsed since the last frame, in seconds
   */
  private void update(float delta) {

    // if there is a score boost being displayed, tick down the counter each frame.
    if (isScoreBoostLabel) {
      if (scoreBoostLabelCounter > 0) {
        scoreBoostLabelCounter -= delta;
      } else {
        isScoreBoostLabel = false;
        scoreBoostLabel.setText("");
      }
    }

    Player player = (Player) root.get_child("player");

    if (Gdx.input.isKeyJustPressed(Input.Keys.F1)) {
      showEntityBounds = !showEntityBounds;
    }

    // For each number key 1 - 0, when it's pressed activate the relevant item

    // Updates which should only take place while game is in action should be placed
    // within this if statement:
    if (stateManager.getGameState() == GameState.GAME
        || stateManager.getGameState() == GameState.TOWER_DEFENCE) {
      freezeLabel.setText("Freeze Rays: " + enemyManager.getFreezeRayCounter());
      if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
        stateManager.pause(this);
      }

      updateSelectedSlot();

      updateScore(Math.min(delta, remainingTime));
      updateScorePopups(delta);
      remainingTime = Math.max(0, remainingTime - delta);
      updateTimerLabel();
      updateAttackMessage(delta);

      // Halfway through the game; trigger large goose attack event
      if (remainingTime <= GAME_DURATION_SECONDS / 2 && !largeEnemySpawned) {
        largeEnemySpawned = true;
        enemyManager.spawnLargeEnemy();
        eventsEncountered++;
        attackMessageTime = ATTACK_MESSAGE_DURATION_SECONDS;
        attackTitle.setText("Large Goose Attack!");
        attackTitle.setVisible(true);
        showAttackLabel = false;
      }

      // If the tower defence event has been triggered, initiate it
      if (stateManager.getGameState() == GameState.TOWER_DEFENCE && !towerDefenceEventSpawned) {
        enemyManager.spawnTowerAttackGeese();
        eventsEncountered++;
        attackMessageTime = ATTACK_MESSAGE_DURATION_SECONDS;
        attackTitle.setText("Defend the base!");
        attackLabel.setText("Defend the snack stand against the swarm of angry geese");
        attackTitle.setVisible(true);
        attackLabel.setVisible(true);
        showAttackLabel = true;
        towerDefenceEventSpawned = true;
      }

      // If the tower defence attack has been dealt with, award a bonus +200xp
      if (towerDefenceEventSpawned
          && !towerDefenceXpAwarded
          && enemyManager.numAngryGeesePresent == 0) {
        updateScoreBoostLabel(50, 1);

        score += 50;
        towerDefenceXpAwarded = true;
      }

      // check if the golden goose event should be triggered, and action it if it should.
      boolean atGoldenGoose =
          map.getTileAtPixel((int) player.position.x, (int) player.position.y) == TileType.EVENT3;
      if (atGoldenGoose) {
        eventsEncountered++;

        // change golden goose event tile back to grass.
        map.setTileAtPixel((int) player.position.x, (int) player.position.y, TileType.GRASS);
        enemyManager.spawnGoldenGoose();
        updateScoreBoostLabel(25, 5);
        score += 25;
        updateScoreLabel();
      }

      // check if a key has been used in the last frame, and update score if it has.
      if (player.getKeyUsed()) {
        updateScoreBoostLabel(25, 4);
        score += 25;
        updateScoreLabel();
        player.setKeyUsed(false);
      }

      /**
       * Check if the player is currently at the keystand and update the keystand variable in player
       * accordingly. If it is the first time visiting, then update the events encountered counter.
       */
      boolean atKeyStand =
          map.getTileAtPixel((int) player.position.x, (int) player.position.y)
              == TileType.KEY_CHECKPOINT_EVENT;
      if (atKeyStand) {
        if (!keyStandVisited) {
          eventsEncountered++;
          keyStandVisited = true;
        }
        player.setKeyStand(true);
      } else {
        player.setKeyStand(false);
      }

      // For each item in the player's inventory but in it's texture region
      // Win condition: If the player has reached the escape score, and are at the bus
      // stop, they have escaped and won the game
      /* Only update nodes while game is active */
      FoghornItem foghorn = (FoghornItem) playerInventory.getPlayerInventory()[2];
      int usesBefore = foghorn.getActivationLeft();

      root.update(delta);

      // Award 25 points each time the foghorn is successfully used
      if (foghorn.getActivationLeft() < usesBefore) {
        score += 25;
        scorePopups.add(new ScorePopup("+25", player.position.x, player.position.y + 16f));
        updateScoreLabel();
      }
      if (player.getKickedOutTimer() > 0) {

        lectureLabel.setText("You've been kicked out of the building!");

        lectureLabel.setVisible(true);

      } else if (player.getStuckTimer() > 0) {

        lectureLabel.setText(
            "You got stopped by a lecture!\n"
                + (int) Math.ceil(player.getStuckTimer())
                + " seconds remaining");

        lectureLabel.setVisible(true);

      } else {
        lectureLabel.setVisible(false);
      }
      // Updates the inventory bar displayed with current items
      updateInventoryBar();
      updateSwingLabel();
      updateEventsLabel();

      Vector2 escapePosition = map.getPositionOfPoi(TileType.ESCAPE);

      float halfSize = MapGenerator.TILE_SIZE * 1.5f;

      // check if the player has won or lost the game.

      boolean atEscapeTile =
          player.position.x >= escapePosition.x - halfSize
              && player.position.x < escapePosition.x + halfSize
              && player.position.y >= escapePosition.y - halfSize
              && player.position.y < escapePosition.y + halfSize;

      // Check for achievements before checking win/loss conditions
      updateAchievements(delta);

      checkLossCondition(player.getHealth(), stateManager, this, remainingTime);

      if (player.getHealth() > 0 && remainingTime > 0) {
        checkWinConditions(atEscapeTile, stateManager, this, score);
      }

      // If neither win or lose, the camera is updated
      camera.position.lerp(new Vector3(player.position.x, player.position.y, 0), 0.02f);
    }
  }

  /** Moves the current slot to the new selected slot. */
  private void updateSelectedSlot() {
    int[] numberKeys = {
      Input.Keys.NUM_1,
      Input.Keys.NUM_2,
      Input.Keys.NUM_3,
      Input.Keys.NUM_4,
      Input.Keys.NUM_5,
      Input.Keys.NUM_6,
      Input.Keys.NUM_7,
      Input.Keys.NUM_8,
      Input.Keys.NUM_9,
      Input.Keys.NUM_0
    };
    for (int i = 0; i < numberKeys.length; i++) {
      if (Gdx.input.isKeyJustPressed(numberKeys[i])) {
        playerInventory.selectSlot(i);
      }
    }
  }

  /**
   * Counts down the attack warning and hides it when expired.
   *
   * @param delta time elapsed since the last frame, in seconds
   */
  private void updateAttackMessage(float delta) {
    if (attackMessageTime > 0) {
      attackMessageTime = Math.max(0, attackMessageTime - delta);
      attackLabel.setVisible(attackMessageTime > 0 && showAttackLabel);
      attackTitle.setVisible(attackMessageTime > 0);
    }
  }

  /** Updates the timer label. */
  private void updateTimerLabel() {
    int seconds = (int) Math.ceil(remainingTime);
    if (seconds != displayedSeconds) {
      displayedSeconds = seconds;
      timerLabel.setText(String.format("%02d:%02d", seconds / 60, seconds % 60));
    }
  }

  /** Refreshes the weapon swing label when the swing count changes. */
  private void updateSwingLabel() {
    int swingCount = ((Weapon) root.get_child("player").get_child("weapon_test")).getSwingCount();
    if (swingCount != displayedSwingCount) {
      displayedSwingCount = swingCount;
      swingLabel.setText("Baguette Swipes: " + swingCount);
    }
  }

  /** Refreshes the event label when an event is encountered. */
  private void updateEventsLabel() {
    if (eventsEncountered != displayedEventsEncountered) {
      displayedEventsEncountered = eventsEncountered;
      eventsLabel.setText("Events Encountered: " + eventsEncountered + "/5");
    }
  }

  @Override
  public void dispose() {
    debugShapeRenderer.dispose();
    seedTexture.dispose();
    for (Texture texture : inventoryTextures) {
      if (texture != null) {
        texture.dispose();
      }
    }
    hudStage.dispose();
    renderer.dispose();
    enemyManager.disposeFlyingTexture();

    ((Player) root.get_child("player")).disposeForceFieldTexture();
    ((FoghornItem) playerInventory.getPlayerInventory()[2]).dispose();
    ((Weapon) root.get_child("player").get_child("weapon_test")).dispose();
  }

  /** Text showing points earned at a world position. */
  private static class ScorePopup {
    private final String text;
    private final float x;
    private final float y;
    private float timeRemaining = 0.5f;

    private ScorePopup(String text, float x, float y) {
      this.text = text;
      this.x = x;
      this.y = y;
    }
  }

  /**
   * @return the player's score
   */
  public int getPlayerScore() {
    return score;
  }

  public static void checkLossCondition(
      float health, GameStateManager manager, GameScreen screen, float remainingTime) {
    if (health <= 0 || remainingTime <= 0) {
      manager.lose(screen);
    }
  }

  public static void checkWinConditions(
      boolean atEscapeTile, GameStateManager manager, GameScreen screen, int score) {
    if (atEscapeTile && score >= ESCAPE_SCORE) {
      manager.victory(screen);
    }
  }

  // Checks for newly completed achievements during gameplay
  private void updateAchievements(float delta) {

    int collected = 0;

    var items = playerInventory.getPlayerInventory();

    for (int slot = 5; slot < items.length; slot++) {
      if (items[slot].wasCollected()) {
        collected++;
      }
    }
    Weapon weapon = (Weapon) root.get_child("player").get_child("weapon_test");

    int change =
        achievements.update(
            eventsEncountered, collected, weapon.getSwingCount(), enemyManager.getGeeseDispered());

    if (change != 0) {
      score = Math.max(0, score + change);
      updateScoreLabel();
    }

    achievementTime -= delta;

    if (achievementTime <= 0) {

      String message = achievements.nextMessage();

      if (message != null) {
        achievementLabel.setText("Achievement: " + message);
        achievementTime = 2.5f;
      } else {
        achievementLabel.setText("");
      }
    }
  }

  // Applies time-based achievements and returns all earned achievements
  public String[] checkForAchievements(boolean hasGameWon) {

    int adjustment = achievements.finish(hasGameWon, GAME_DURATION_SECONDS - remainingTime);

    score = Math.max(0, score + adjustment);

    updateScoreLabel();

    achievementLabel.setText("");

    return achievements.messages();
  }

  public float testScore(float delta) {
    updateScore(delta);
    return score;
  }

  public Node getRoot() {
    return root;
  }

  public EnemyManager getEnemyManager() {
    return enemyManager;
  }

  public float testAchievements(int events, int items, float remainingTime, boolean hasGameWon) {

    AchievementTracker tracker = new AchievementTracker();

    Weapon weapon = (Weapon) root.get_child("player").get_child("weapon_test");

    int points =
        tracker.update(events, items, weapon.getSwingCount(), enemyManager.getGeeseDispered());

    points += tracker.finish(hasGameWon, GAME_DURATION_SECONDS - remainingTime);

    return points;
  }
}
