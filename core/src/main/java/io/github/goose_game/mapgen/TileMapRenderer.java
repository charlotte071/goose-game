package io.github.goose_game.mapgen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Disposable;
import io.github.goose_game.state.GameStateManager;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.Map;
import java.util.Random;

/**
 * Draws a {@link TileMap} as flat coloured squares, one per tile, as a placeholder until real tile
 * artwork exists.
 *
 * <p>Only the tiles inside the camera's view are drawn each frame, so the cost depends on the size
 * of the window and not on the size of the map.
 *
 * <p>This renderer owns a native {@link Texture}, so {@link #dispose()} must be called when it is
 * no longer needed. The {@link Batch} it draws with belongs to the caller and is not disposed here.
 */
public class TileMapRenderer implements Disposable {

  /** The colour each type of tile is drawn in. */
  private static final Map<TileType, Color> COLOURS =
      new EnumMap<>(
          Map.of(
              TileType.GRASS, Color.valueOf("7CBF4A"),
              TileType.WATER, Color.BLUE,
              TileType.BUILDING, Color.GRAY,
              TileType.BUSH, Color.FOREST,
              TileType.SPAWN, Color.GOLD,
              TileType.ESCAPE, Color.RED,
              TileType.DEFENCE_EVENT_TILE, Color.ORANGE));

  /** The map to draw. */
  private final TileMap map;

  /** The game's state manager instance, used to trigger the tower defence event. */
  private final GameStateManager stateManager;

  private final TextureAtlas atlas = new TextureAtlas("floorspritesheet/floorspritesheet.atlas");
  private final Sprite borderBush = atlas.createSprite("floor", 19);
  private final Sprite borderGrass = atlas.createSprite("floor", 9);
  private final Sprite snackstand = new Sprite(new Texture(Gdx.files.internal("snackstand.png")));
  private final Sprite keyStand = new Sprite(new Texture(Gdx.files.internal("keystand.png")));
  private final Sprite pickupItem1Sprite =
      new Sprite(new Texture(Gdx.files.internal("FreezeRay.png")));
  private final Sprite pickupItem2Sprite = new Sprite(new Texture(Gdx.files.internal("Boat.png")));
  private final Sprite pickupItem3Sprite =
      new Sprite(new Texture(Gdx.files.internal("keycard.png")));
  private final Sprite pickupItem4Sprite =
      new Sprite(new Texture(Gdx.files.internal("coffee.png")));
  private final Sprite pickupItem5Sprite = new Sprite(new Texture(Gdx.files.internal("keys.png")));

  // Draws the bus stop sprite for the escape tile
  private final Texture busStopTexture = new Texture(Gdx.files.internal("Busstop.png"));
  private final Sprite busStop = new Sprite(busStopTexture);

  // Animated water
  private final Texture waterTexture = new Texture(Gdx.files.internal("water-sheet.png"));
  private final Animation<TextureRegion> waterAnimation;
  private float waterTime = 0f;
  private final Sprite waterBase = atlas.createSprite("floor", 3);

  // buildingChoices is a 2D array that stores the index of the building texture to use for each
  // building block
  private static final int BUILDING_COUNT = 8;
  private final Texture[] buildingTextures = new Texture[BUILDING_COUNT];
  private final Sprite[] buildingSprites = new Sprite[BUILDING_COUNT];
  private int[][] buildingChoices;

  /** A 1x1 white texture, which is tinted and stretched to draw each tile as a solid square. */
  private final Texture pixel;

  /**
   * Creates a renderer for the given map.
   *
   * <p>Must be called after libGDX has started, as it creates a texture.
   *
   * @param map the map to draw
   * @param stateManager the current {@link GameStateManager} instance
   */
  public TileMapRenderer(TileMap map, GameStateManager stateManager) {
    this.map = map;
    this.stateManager = stateManager;

    pickupItem1Sprite.setSize(MapGenerator.TILE_SIZE, MapGenerator.TILE_SIZE);
    pickupItem2Sprite.setSize(MapGenerator.TILE_SIZE, MapGenerator.TILE_SIZE);
    pickupItem3Sprite.setSize(MapGenerator.TILE_SIZE, MapGenerator.TILE_SIZE);
    pickupItem4Sprite.setSize(MapGenerator.TILE_SIZE, MapGenerator.TILE_SIZE);
    pickupItem5Sprite.setSize(MapGenerator.TILE_SIZE, MapGenerator.TILE_SIZE);

    // loops through the 8 building textures and creates a sprite for each one
    for (int i = 0; i < BUILDING_COUNT; i++) {
      buildingTextures[i] = new Texture(Gdx.files.internal("building" + (i + 1) + ".png"));
      buildingSprites[i] = new Sprite(buildingTextures[i]);
    }
    assignBuildingChoices();

    waterTexture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);

    // Split the sprite sheet into 32x32 frames
    TextureRegion[][] waterSheet = TextureRegion.split(waterTexture, 32, 32);

    // Store all 32 frames
    TextureRegion[] waterFrames = new TextureRegion[32];

    int frameIndex = 0;

    for (int row = 0; row < 4; row++) {
      for (int col = 0; col < 8; col++) {
        waterFrames[frameIndex] = waterSheet[row][col];
        frameIndex++;
      }
    }

    // loop animation for water, with a frame duration of 0.08 seconds
    waterAnimation = new Animation<>(0.08f, waterFrames);
    waterAnimation.setPlayMode(Animation.PlayMode.LOOP);

    atlas
        .getTextures()
        .forEach(
            texture ->
                texture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest));

    Pixmap pm = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
    pm.setColor(Color.WHITE);
    pm.fill();
    pixel = new Texture(pm);
    pm.dispose();
  }

  /**
   * Draws every tile that is inside the camera's view.
   *
   * <p>Must be called between {@link Batch#begin()} and {@link Batch#end()}, and with the batch's
   * projection matrix already set to the camera's, so that tile positions are interpreted as world
   * coordinates. Call it before drawing entities so that they appear on top of the tiles.
   *
   * @param batch the batch to draw with
   * @param camera the camera whose view determines which tiles are drawn
   */
  public void render(Batch batch, OrthographicCamera camera) {
    // Update water animation timer
    waterTime += Gdx.graphics.getDeltaTime();
    // Calculate which tiles are in view to avoid drawing ones that are off screen
    float camX = camera.position.x;
    float camY = camera.position.y;

    float halfViewWidth = camera.viewportWidth / 2;
    float halfViewHeight = camera.viewportHeight / 2;

    // These are the pixel coordinates of the view area
    int minX = (int) Math.floor(camX - halfViewWidth);
    int maxX = (int) Math.floor(camX + halfViewWidth);
    int minY = (int) Math.floor(camY - halfViewHeight);
    int maxY = (int) Math.floor(camY + halfViewHeight);

    // Convert the pixel coordinates into tile coordinates; clamp at map edges
    int mapSize = map.getMapSizeInSquares();
    int tileSize = MapGenerator.TILE_SIZE;

    int minTileX = Math.floorDiv(minX, tileSize);
    int maxTileX = Math.floorDiv(maxX, tileSize);
    int minTileY = Math.floorDiv(minY, tileSize);
    int maxTileY = Math.floorDiv(maxY, tileSize);

    // Draw all tiles in view
    // Draw all tiles in view
    for (int x = minTileX; x <= maxTileX; x++) {
      for (int y = minTileY; y <= maxTileY; y++) {

        // Draw bushes outside the playable map
        if (x < 0 || y < 0 || x >= mapSize || y >= mapSize) {

          borderGrass.setPosition(x * tileSize, y * tileSize);
          borderGrass.draw(batch);

          borderBush.setPosition(x * tileSize, y * tileSize);
          borderBush.draw(batch);

          continue;
        }

        switch (map.getTileAtSquare(x, y)) {
          case BUILDING -> {
            drawGrass(batch, x, y, mapSize);
          }
          case BUSH -> {
            drawGrass(batch, x, y, mapSize);
            Sprite bush = atlas.createSprite("floor", 19);
            bush.setPosition(x * MapGenerator.TILE_SIZE, y * MapGenerator.TILE_SIZE);
            bush.draw(batch);
          }
          case WATER -> {
            drawWater(batch, x, y, mapSize);
          }
          case GRASS, SPAWN, TELEPORTLOCATION, EVENT3, EVENT5 -> {
            drawGrass(batch, x, y, mapSize);
          }
          case ESCAPE -> {
            drawGrass(batch, x, y, mapSize);
          }
          case DEFENCE_EVENT_TILE -> {
            drawGrass(batch, x, y, mapSize);
            snackstand.setPosition(x * MapGenerator.TILE_SIZE, y * MapGenerator.TILE_SIZE);
            snackstand.draw(batch);
            stateManager.towerDefenceEvent();
          }
          case PICKUPITEM1 -> {
            drawGrass(batch, x, y, mapSize);
            pickupItem1Sprite.setPosition(x * MapGenerator.TILE_SIZE, y * MapGenerator.TILE_SIZE);
            pickupItem1Sprite.draw(batch);
          }
          case PICKUPITEM2 -> {
            drawGrass(batch, x, y, mapSize);
            pickupItem2Sprite.setPosition(x * MapGenerator.TILE_SIZE, y * MapGenerator.TILE_SIZE);
            pickupItem2Sprite.draw(batch);
          }
          case PICKUPITEM3 -> {
            drawGrass(batch, x, y, mapSize);
            pickupItem3Sprite.setPosition(x * MapGenerator.TILE_SIZE, y * MapGenerator.TILE_SIZE);
            pickupItem3Sprite.draw(batch);
          }
          case PICKUPITEM4 -> {
            drawGrass(batch, x, y, mapSize);
            pickupItem4Sprite.setPosition(x * MapGenerator.TILE_SIZE, y * MapGenerator.TILE_SIZE);
            pickupItem4Sprite.draw(batch);
          }
          case PICKUPITEM5 -> {
            drawGrass(batch, x, y, mapSize);
            pickupItem5Sprite.setPosition(x * MapGenerator.TILE_SIZE, y * MapGenerator.TILE_SIZE);
            pickupItem5Sprite.draw(batch);
          }
          case KEY_CHECKPOINT_EVENT -> {
            drawGrass(batch, x, y, mapSize);
            keyStand.setPosition(x * MapGenerator.TILE_SIZE, y * MapGenerator.TILE_SIZE);
            keyStand.draw(batch);
          }
        }
      }
    }

    drawLargeBuildings(batch);
    // Draw a bigger bus stop across a 3x3 tile area
    TilePosition escape = map.getPoiTile(TileType.ESCAPE);

    busStop.setPosition((escape.x() - 1) * tileSize, (escape.y() - 1) * tileSize);

    busStop.setSize(tileSize * 3, tileSize * 3);
    busStop.draw(batch);
  }

  // Need to check if all tiles in a building block are of type BUILDING, if so then draw the
  // building sprite on top of it.
  // Needed as map generator sometimes replaces individual tiles with grass (spawn, snackstand)
  private boolean isBuildingBlock(int startX, int startY) {
    int tilesPerBlock = MapGenerator.BLOCK_SIZE / MapGenerator.TILE_SIZE;

    for (int dx = 0; dx < tilesPerBlock; dx++) {
      for (int dy = 0; dy < tilesPerBlock; dy++) {
        if (map.getTileAtSquare(startX + dx, startY + dy) != TileType.BUILDING) {
          return false;
        }
      }
    }
    return true;
  }

  // Randomly assigns a building texture to each building block in the map, so that not all
  // buildings look the same
  // also ensures that no two adjacent building blocks have the same texture, to avoid repetition
  private void assignBuildingChoices() {
    Random random = new Random();
    int tilesPerBlock = MapGenerator.BLOCK_SIZE / MapGenerator.TILE_SIZE;
    int blocksPerSide = map.getMapSizeInSquares() / tilesPerBlock;
    buildingChoices =
        new int[blocksPerSide]
            [blocksPerSide]; // maps building block coords to index of building tetxure

    for (int[] row : buildingChoices) {
      Arrays.fill(
          row, -1); // Every block initialized with -1 to indicate no large building assigned yet
    }
    for (int x = 0; x < blocksPerSide; x++) {
      for (int y = 0; y < blocksPerSide; y++) {
        if (isBuildingBlock(x * tilesPerBlock, y * tilesPerBlock)) {
          int choice;
          do {
            choice = random.nextInt(BUILDING_COUNT);
          } while ((x > 0 && buildingChoices[x - 1][y] == choice)
              || // checks left and below, as above and right havent been assigned yet
              (y > 0 && buildingChoices[x][y - 1] == choice));
          buildingChoices[x][y] = choice;
        }
      }
    }
  }

  // Draws the large building sprite on top
  private void drawLargeBuildings(Batch batch) {
    int tilesPerBlock = MapGenerator.BLOCK_SIZE / MapGenerator.TILE_SIZE;
    int mapSize = map.getMapSizeInSquares();
    // move a block at a time to check if all tiles are building
    for (int x = 0; x < mapSize; x += tilesPerBlock) {
      for (int y = 0; y < mapSize; y += tilesPerBlock) {
        if (isBuildingBlock(x, y)) {

          int choice = buildingChoices[x / tilesPerBlock][y / tilesPerBlock];
          Sprite largeBuilding = buildingSprites[choice];
          largeBuilding.setPosition(x * MapGenerator.TILE_SIZE, y * MapGenerator.TILE_SIZE);
          largeBuilding.setSize(MapGenerator.BLOCK_SIZE, MapGenerator.BLOCK_SIZE);
          largeBuilding.draw(batch);
        }
      }
    }
  }

  public void drawGrass(Batch batch, int x, int y, int mapSize) {
    int index = 9;
    if (isWaterAt(x, y + 1, mapSize)) {
      index = 1;
    }
    if (isWaterAt(x + 1, y, mapSize)) {
      index = 10;
    }
    if (isWaterAt(x, y - 1, mapSize)) {
      index = 17;
    }
    if (isWaterAt(x - 1, y, mapSize)) {
      index = 8;
    }
    if (isWaterAt(x + 1, y, mapSize) && isWaterAt(x, y + 1, mapSize)) {
      index = 2;
    }
    if (isWaterAt(x + 1, y, mapSize) && isWaterAt(x, y - 1, mapSize)) {
      index = 18;
    }
    if (isWaterAt(x - 1, y, mapSize) && isWaterAt(x, y + 1, mapSize)) {
      index = 0;
    }
    if (isWaterAt(x - 1, y, mapSize) && isWaterAt(x, y - 1, mapSize)) {
      index = 16;
    }
    Sprite grass = atlas.createSprite("floor", index);
    grass.setPosition(x * MapGenerator.TILE_SIZE, y * MapGenerator.TILE_SIZE);
    grass.draw(batch);
  }

  private boolean isWaterAt(int x, int y, int mapSize) {
    return x >= 0
        && y >= 0
        && x < mapSize
        && y < mapSize
        && map.getTileAtSquare(x, y) == TileType.WATER;
  }

  public void drawWater(Batch batch, int x, int y, int mapSize) {

    int tileSize = MapGenerator.TILE_SIZE;
    waterBase.setPosition(x * tileSize, y * tileSize);
    waterBase.draw(batch);

    // Get the current animation frame
    TextureRegion currentFrame = waterAnimation.getKeyFrame(waterTime);

    // Draw animated ripples
    batch.draw(currentFrame, x * tileSize, y * tileSize, tileSize, tileSize);
  }

  /** Disposes the texture used to draw tiles. The renderer must not be used afterwards. */
  @Override
  public void dispose() {
    pixel.dispose();
    busStopTexture.dispose();
    waterTexture.dispose();
    for (Texture texture : buildingTextures) {
      texture.dispose();
    }
  }
}
