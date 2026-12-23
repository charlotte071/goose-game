package io.github.goose_game.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Camera;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import io.github.goose_game.game.items.FreezeItem;
import io.github.goose_game.mapgen.MapGenerator;
import io.github.goose_game.mapgen.TileMap;
import io.github.goose_game.mapgen.TileType;
import io.github.goose_game.utils.Node;

/** This class represents the player's in-game character. */
public class Player extends Node {
  private final TileMap map;
  
  //the speed of the player.
  private float speed;

  //the maximum health the player can reach.
  private final float maxHealth;
  private final Inventory inventory;

  //stores the players current velocity.
  private Vector2 velocity;

  //the players current health.
  private float health;

  //the normal speed of the player.
  private final float minSpeed;
  private float coffeeItemTimer = 0f;

  private Array<Animation<Sprite>> running;
  private Array<Animation<Sprite>> idle;
  private float frame;

  //the direction the player is currently facing.
  int facingIndex = 0;
  Camera camera;
  private boolean boatActive = false;
  private boolean canFreeze = false;
  private int boatCounter = 0;
  private boolean boatActivate = false;
  private int keyCardCounter = 0;
  private boolean keyCardActive = false;
  private boolean keyCardActivate = false;
  private boolean forceField = false;
  private boolean atKeyStand = false;
  private int keysCounter = 0;
  private float forceFieldTimer = 0f;
  private Texture forceFieldTexture;
  private float forceFieldAnimationTime = 0f;
  private float stuckTimer = 0f;
  private float buildingTimer = 0f;
  private float kickedOutTimer = 0f;
  private final Vector2 buildingEntrance = new Vector2();
  private boolean keyUsed = false;

  private boolean activateStick = false;
  private int buildingEventScore = 0;


  /**
   * Constructs a new {@code Player} instance.
   * 
   * @param x the x position of the player.
   * @param y the y position of the player.
   * @param width the width of the player.
   * @param height the height of the player.
   * @param atlas atlas containing the player animations.
   * @param map the map used to check different tiles and their limits.
   * @param speed the players starting speed.
   * @param health the player's starting health (also the max health).
   * @param camera the camera following the player around.
   * @param inventory the player's inventory of items.
   */
  public Player(
      float x,
      float y,
      float width,
      float height,
      TextureAtlas atlas,
      TileMap map,
      float speed,
      float health,
      Camera camera,
      Inventory inventory) {
    super(x, y, width, height);
    this.speed = speed;
    this.maxHealth = health;
    this.health = health;
    this.minSpeed = speed;
    this.coffeeItemTimer = 0;
    this.velocity = new Vector2();
    this.camera = camera;
    this.map = map;
    this.inventory = inventory;

    this.running = new Array<>();
    this.idle = new Array<>();
    String[] directions = {"Left", "Right", "Back", "Front"};

    if (atlas != null) {
      for (int i = 0; i < 4; i++) {
        this.idle.add(
            new Animation<>(
                0.16f, atlas.createSprites(directions[i] + "Idle"), Animation.PlayMode.LOOP));
        this.running.add(
            new Animation<>(
                0.16f, atlas.createSprites(directions[i] + "Run"), Animation.PlayMode.LOOP));
      }
    }
  }

  // Generates a force field texture to be used when the player is invincible
  // using libgdx pixmap class.
  private Texture createForceFieldTexture() {

    int size = 128;
    int centre = size / 2;
    int radius = 58;

    Pixmap pixmap = new Pixmap(size, size, Pixmap.Format.RGBA8888);

    pixmap.setColor(0f, 0f, 0f, 0f);
    pixmap.fill();

    // Transparent blue inside
    pixmap.setColor(0.2f, 0.7f, 1f, 0.15f);
    pixmap.fillCircle(centre, centre, radius);

    // Outer blue glow
    pixmap.setColor(0.2f, 0.7f, 1f, 0.3f);

    for (int r = 54; r <= 60; r++) {
      pixmap.drawCircle(centre, centre, r);
    }

    // Bright outline
    pixmap.setColor(0.5f, 0.9f, 1f, 0.9f);

    pixmap.drawCircle(centre, centre, 57);
    pixmap.drawCircle(centre, centre, 58);

    // Highlights
    pixmap.setColor(Color.WHITE);

    for (int j = 0; j < 6; j++) {

      double angle = j * Math.PI / 3;

      int x = centre + (int) (radius * Math.cos(angle));
      int y = centre + (int) (radius * Math.sin(angle));

      pixmap.fillCircle(x, y, 3);
    }

    Texture texture = new Texture(pixmap);

    texture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);

    pixmap.dispose();

    return texture;
  }

  @Override
  public void update(float delta) {
    Vector2 direction = getInput();
    velocity.x += direction.x * speed;
    velocity.y += direction.y * speed;

    velocity.scl(0.65f);

    //checks to see if the player has left the water after entering with the boat.
    if (boatActive) {
      if (hasFullyEnteredTile(TileType.GRASS, position.x, position.y)) {
        boatActive = false;
        map.WATERPASSABLE = false;
      }
    }

    //checks to see if the player has entered water once activating the boat.
    if (boatActivate) {
      if (hasPartiallyEnteredTile(TileType.WATER, position.x, position.y)) {
        boatActive = true;
        boatActivate = false;
      }
    }

    //if the player has activated the keycard and not entered the building yet,
    //track the players current position.
    if (keyCardActivate && !hasPartiallyEnteredTile(TileType.BUILDING, position.x, position.y)) {
      buildingEntrance.set(position);
    }

    float targetX = position.x + velocity.x * delta;
    float targetY = position.y + velocity.y * delta;

    //once the player is within the building, give them maximum 15 seconds to leave,
    //or they are kicked out to their final position before entering.
    if (keyCardActive) {

      buildingTimer += delta;

      if (!hasPartiallyEnteredTile(TileType.BUILDING, position.x, position.y)) {
        keyCardActive = false;
        map.BUILDINGPASSABLE = false;
        buildingTimer = 0f;

      } else if (buildingTimer >= 15f) {

        position.set(buildingEntrance);
        velocity.setZero();

        targetX = position.x;
        targetY = position.y;

        keyCardActive = false;
        map.BUILDINGPASSABLE = false;

        buildingTimer = 0f;
        stuckTimer = 0f;
        activateStick = false;

        kickedOutTimer = 3f;
      }
    }

    //Generates whether the player gets stuck or not upon entering a building with 
    //the keycard.
    if (keyCardActivate) {
      if (hasFullyEnteredTile(TileType.BUILDING, position.x, position.y)) {

        keyCardActive = true;
        keyCardActivate = false;
        buildingTimer = 0f;
        keyCardCounter--;

        if (keyCardCounter == 0) {
          inventory.getPlayerInventory()[7].setInventoryState();
        }

        // Random building event
        if (Math.random() < 0.5) {
          buildingEventScore += 50;
        } else {
          buildingEventScore -= 50;

          moveToBuildingCentre();

          activateStick = true;
          stuckTimer = 5f;

          velocity.setZero();
        }
      }
    }

    //decreases the force field timer whilst the force field is active.
    if (forceField) {

      forceFieldTimer = Math.max(0, forceFieldTimer - delta);
      forceFieldAnimationTime += delta;

      if (forceFieldTimer == 0) {
        forceField = false;
        forceFieldAnimationTime = 0f;
      }
    }

    //sticks the player in position if triggered by building event.
    if (activateStick) {
      velocity.setZero();

      targetX = position.x;
      targetY = position.y;

      stuckTimer = Math.max(0, stuckTimer - delta);

      if (stuckTimer == 0) {
        activateStick = false;
      }
    }

    /*
     * Validate that each direction is within bounds.
     *
     * Dev note: this is done seperately so that, for example, if the player holds D
     * and S when
     * there is a wall on their right hand side, they still move downwards, rather
     * than not at all.
     *
     * When a player collides with a wall, reset velocity in that direction to
     * prevent a 'sticky
     * wall' effect, where the player cannot move as their velocity is still
     * positive in the
     * direction of the wall.
     */

    if (canMoveTo(targetX, position.y)) {
      position.x = targetX;
    } else {
      velocity.x = 0;
    }
    if (canMoveTo(position.x, targetY)) {
      position.y = targetY;
    } else {
      velocity.y = 0;
    }

    // CoffeeItem countdown.
    // Reduce the remaining coffee boost duration
    if (coffeeItemTimer > 0) {
      coffeeItemTimer = Math.max(0, coffeeItemTimer - delta);

      // Restore normal movement speed when the boost expires
      if (coffeeItemTimer == 0) {
        this.speed = minSpeed;
      }
    }

    if (kickedOutTimer > 0) {
      kickedOutTimer = Math.max(0, kickedOutTimer - delta);
    }

    super.update(delta);
  }

  // checks whether the player can move to the specified position without
  // colliding with a solid
  // obstacle or out of the map
  private boolean canMoveTo(float x, float y) {
    float halfWidth = 8f;
    float halfHeight = 10f;
    // boundaries of the player
    float left = x - halfWidth;
    float right = x + halfWidth;
    float bottom = y - halfHeight;
    float top = y + halfHeight;
    // check players bounds are within the map bounds, preventing the player from
    // moving out of the
    // map
    if (!map.isTargetPosInBounds(left)
        || !map.isTargetPosInBounds(right)
        || !map.isTargetPosInBounds(bottom)
        || !map.isTargetPosInBounds(top)) {
      return false;
    }
    // then check all four corners of the player are not colliding with solid pixels
    return !map.isPixelSolidForPlayer((int) left, (int) bottom)
        && !map.isPixelSolidForPlayer((int) right, (int) bottom)
        && !map.isPixelSolidForPlayer((int) left, (int) top)
        && !map.isPixelSolidForPlayer((int) right, (int) top);
  }

  //checks whether the player is fully on a certain tile.
  public boolean hasFullyEnteredTile(TileType tile, float x, float y) {
    float halfWidth = 8f;
    float halfHeight = 10f;
    // boundaries of the player
    float left = x - halfWidth;
    float right = x + halfWidth;
    float bottom = y - halfHeight;
    float top = y + halfHeight;

    // check players bounds are within the map bounds, preventing the player from
    // moving out of the map.
    if (!map.isTargetPosInBounds(left)
        || !map.isTargetPosInBounds(right)
        || !map.isTargetPosInBounds(bottom)
        || !map.isTargetPosInBounds(top)) {
      return false;
    }

    // then check all four corners of the player are on the tile.
    return map.isPlayerOnTile(tile, (int) left, (int) bottom)
        && map.isPlayerOnTile(tile, (int) right, (int) bottom)
        && map.isPlayerOnTile(tile, (int) left, (int) top)
        && map.isPlayerOnTile(tile, (int) right, (int) top);
  }

  //determine if part of the player is on a certain tile.
  public boolean hasPartiallyEnteredTile(TileType tile, float x, float y) {
    float halfWidth = 8f;
    float halfHeight = 10f;
    // boundaries of the player
    float left = x - halfWidth;
    float right = x + halfWidth;
    float bottom = y - halfHeight;
    float top = y + halfHeight;

    // check players bounds are within the map bounds, preventing the player from
    // moving out of the map.
    if (!map.isTargetPosInBounds(left)
        || !map.isTargetPosInBounds(right)
        || !map.isTargetPosInBounds(bottom)
        || !map.isTargetPosInBounds(top)) {
      return false;
    }

    // then check if any of the four corners of the player are on the tile.
    return map.isPlayerOnTile(tile, (int) left, (int) bottom)
        || map.isPlayerOnTile(tile, (int) right, (int) bottom)
        || map.isPlayerOnTile(tile, (int) left, (int) top)
        || map.isPlayerOnTile(tile, (int) right, (int) top);
  }

  private Vector2 getInput() {
    Vector2 dir = new Vector2();
    if (!activateStick) {
      if (Gdx.input.isKeyPressed(Input.Keys.A) || (Gdx.input.isKeyPressed(Input.Keys.LEFT))) {
        dir.x -= 1;
      }
      if (Gdx.input.isKeyPressed(Input.Keys.D) || (Gdx.input.isKeyPressed(Input.Keys.RIGHT))) {
        dir.x += 1;
      }
      if (Gdx.input.isKeyPressed(Input.Keys.S) || (Gdx.input.isKeyPressed(Input.Keys.DOWN))) {
        dir.y -= 1;
      }
      if (Gdx.input.isKeyPressed(Input.Keys.W) || (Gdx.input.isKeyPressed(Input.Keys.UP))) {
        dir.y += 1;
      }
    }
    // boolean toggle for boat (press "B")

    // Changed so that all items are just used with left click (no more right click
    // for seeds)
    if (!activateStick && Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
      var selectedItem = inventory.getSelectedItem();
      if (selectedItem != null && selectedItem.getInventoryState()) {
        selectedItem.use(this);
      }
    }
    dir = dir.nor();

    return dir;
  }


  private void drawForceField(Batch batch) {

    if (!forceField) {
      return;
    }

    if (forceFieldTexture == null) {
      forceFieldTexture = createForceFieldTexture();
    }

    float size = 40f + (float) Math.sin(forceFieldAnimationTime * 6f) * 2f;
    float rotation = forceFieldAnimationTime * 90f;

    // Flash when the shield is about to go away
    float alpha = 1f;
    if (forceFieldTimer < 1f) {
      alpha = 0.6f + 0.4f * (float) Math.sin(forceFieldAnimationTime * 20f);
    }

    Color previousColor = batch.getColor().cpy();
    batch.setColor(1f, 1f, 1f, alpha);
    batch.draw(
        forceFieldTexture,
        position.x - size / 2,
        position.y - size / 2,
        size / 2,
        size / 2,
        size,
        size,
        1f,
        1f,
        rotation,
        0,
        0,
        forceFieldTexture.getWidth(),
        forceFieldTexture.getHeight(),
        false,
        false);

    batch.setColor(previousColor);
  }

  @Override
  public void draw(Batch batch) {
    for (Node child : children.values()) {
      child.draw(batch);
    }

    frame += 2 * Gdx.graphics.getDeltaTime();
    if (velocity.x > 0.02f) {
      facingIndex = 1;
    } else if (velocity.x < -0.02f) {
      facingIndex = 0;
    } else if (velocity.y > 0.02f) {
      facingIndex = 2;
    } else if (velocity.y < -0.02f) {
      facingIndex = 3;
    }

    if (velocity.len() <= 0.02f) {
      Sprite currentFrame = idle.get(facingIndex).getKeyFrame(frame);
      currentFrame.setPosition(
          position.x - currentFrame.getWidth() / 2, position.y - currentFrame.getHeight() / 2);
      currentFrame.draw(batch);
    } else {
      Sprite currentFrame = running.get(facingIndex).getKeyFrame(frame);
      currentFrame.setPosition(
          position.x - currentFrame.getWidth() / 2, position.y - currentFrame.getHeight() / 2);
      currentFrame.draw(batch);
    }
    drawForceField(batch);
  }

  /**
   * Decreases the players health when attacked by a geese.
   * 
   * @param damage the amount of damage to inflict on the Player.
   */
  public void damage(float damage) {
    if (forceField) {
      return;
    }
    health = Math.max(0, health - damage);
  }

  public boolean getBoatActive() {
    return boatActive;
  }

  public void setBoatActive(boolean value) {
    boatActive = value;
  }

  public float getHealth() {
    return health;
  }

  public void setHealth(float value){
    health = value;
  }

  public float getMaxHealth() {
    return maxHealth;
  }

  public Camera getCamera() {
    return camera;
  }

  public boolean heal() {
    if (health < maxHealth) {
      health = Math.min(health + maxHealth / 10f, maxHealth);
      return true;
    }
    return false;
  }

  /**
   * Activates the coffee item when triggered by the user as long
   * as it's not currently active.
   *
   * @return whether the coffee item activated.
   */
  public boolean coffeeItem() {
    if (coffeeItemTimer == 0) {
      inventory.getPlayerInventory()[8].setInventoryState();
      this.speed = this.speed * 2;
      this.coffeeItemTimer = 10f;
      return true;
    } else {
      return false;
    }
  }

  public Inventory getInventory() {
    return inventory;
  }

  public boolean getFreeze() {
    return canFreeze;
  }

  public void setFreeze(boolean newState) {
    canFreeze = newState;
  }

  public void setKeyStand(boolean value) {
    atKeyStand = value;
  }

  public boolean getKeyStand() {
    return atKeyStand;
  }

  public int getBoatCounter() {
    return boatCounter;
  }

  public void activateForceField() {
    forceField = true;
    forceFieldTimer = 5f;
    forceFieldAnimationTime = 0f;
  }

  public boolean isForceFieldActive() {
    return forceField;
  }

  public float getForceFieldRadius() {
    return 20f;
  }

  public void disposeForceFieldTexture() {
    if (forceFieldTexture != null) {
      forceFieldTexture.dispose();
    }
  }

  public void setBoatCounter(int value) {
    if (value < 0) {
      boatCounter += value;
    } else if (boatCounter < 1) {
      boatCounter++;
    }
  }

  /**
   * Activates the boat item when triggered, making all bodies of water passable.
   */
  public void activateBoat() {
    if (boatCounter >= 1) {
      map.WATERPASSABLE = true;
      boatActivate = true;
      boatCounter -= 1;
      inventory.getPlayerInventory()[6].setInventoryState();
    }
  }

  public void setKeysCounter(int value) {
    keysCounter += value;
  }

  /** 
   * Generates random item at the key stand, when the user uses a key.
  */

  public void generateItem() {
    if (keysCounter <= 0 || !atKeyStand) {
      return;
    }

    int itemSlot = 5 + (int) (Math.random() * 4);

    if (itemSlot == 5) {
      EnemyManager manager = (EnemyManager) getParent().get_child("enemyManager");
      ((FreezeItem) inventory.getPlayerInventory()[5]).collectFreeze(manager);

    } else {
      inventory.getPlayerInventory()[itemSlot].collect(this);
    }
    keysCounter--;
    keyUsed = true;

    if (keysCounter == 0) {
      inventory.getPlayerInventory()[9].setInventoryState();
    }
  }

  public boolean getKeyUsed() {
    return keyUsed;
  }

  public void setKeyUsed(boolean value) {
    keyUsed = value;
  }

  public void setKeyCardCounter(int value) {
    keyCardCounter += value;
  }

  public int getBuildingEventScore() {
    return buildingEventScore;
  }

  public void setBuildingEventScore(int value) {
    buildingEventScore = value;
  }

  /**
   * Makes all buldings passable when the keycard is used.
   */
  public void activateKeyCard() {
    if (keyCardCounter > 0 && !keyCardActivate && !keyCardActive) {

      map.BUILDINGPASSABLE = true;
      keyCardActivate = true;
    }
  }

  /**
   * Moves the player to the center of the building when they get stuck by the 
   * building event.
   */
  private void moveToBuildingCentre() {
    int blockSize = MapGenerator.BLOCK_SIZE;

    int blockX = (int) (position.x / blockSize);
    int blockY = (int) (position.y / blockSize);

    float centreX = blockX * blockSize + blockSize / 2f;
    float centreY = blockY * blockSize + blockSize / 2f;

    position.set(centreX, centreY);
    velocity.setZero();
  }

  /**
   * Keeps generating a new tile to teleport to until a valid one is selected, once
   * the teleport item is used.
   */
  public void activateTeleport() {
    int mapSize = map.getMapSizeInSquares() * MapGenerator.TILE_SIZE;

    float x;
    float y;

    do {
      x = (float) (Math.random() * mapSize);
      y = (float) (Math.random() * mapSize);

    } while (!hasFullyEnteredTile(TileType.GRASS, x, y) || !canMoveTo(x, y));

    position.set(x, y);
    velocity.setZero();

    camera.position.set(x, y, 0);
    camera.update();
  }

  public float getStuckTimer() {
    return stuckTimer;
  }

  public int getKeyCardCounter() {
    return keyCardCounter;
  }

  public int getKeysCounter() {
    return keysCounter;
  }

  public float getKickedOutTimer() {
    return kickedOutTimer;
  }
}
