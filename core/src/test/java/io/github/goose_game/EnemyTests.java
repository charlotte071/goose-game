package io.github.goose_game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import io.github.goose_game.game.Enemy;
import io.github.goose_game.game.EnemyManager;
import io.github.goose_game.game.Player;
import io.github.goose_game.mapgen.MapGenerator;
import io.github.goose_game.mapgen.TileMap;
import io.github.goose_game.mapgen.TileType;
import io.github.goose_game.utils.Node;
import org.junit.jupiter.api.Test;

public class EnemyTests {

  // Checks the geese do appropriate damage at approtiate timings
  // Test 6.1
  @Test
  public void attackTest() {
    Player player = mock(Player.class);

    // Checks that if a goose overlaps with a player, and the cooldown timers are 0 the goose
    // attacks and causes the player health damage
    int attackVal = Enemy.processAttack(player, true, 20, 0, 270, 0);

    assertEquals(1, attackVal);
    verify(player).damage(20f);

    // Checks that if a goose doesn't overlap a player but the cooldown timers are 0 the player's
    // health isn't damaged
    Player player1 = mock(Player.class);
    attackVal = Enemy.processAttack(player1, false, 20, 0, 270, 0);

    assertEquals(0, attackVal);
    verify(player1, never()).damage(20f);

    // Checks that if a goose overlaps the player and the cooldown timer is still happening the
    // player's health isn't damaged
    Player player2 = mock(Player.class);
    attackVal = Enemy.processAttack(player2, true, 20, 1, 270, 4);

    assertEquals(0, attackVal);
    verify(player2, never()).damage(20f);
  }

  // Check that the geese can move / not move through relevant areas of the map
  // Test 6.5
  @Test
  public void terrainTest() {
    MapGenerator generator = new MapGenerator();
    TileMap mapA = generator.generate(0L);

    mapA.setTileAtPixel(1, 1, TileType.GRASS);
    mapA.setTileAtPixel(33, 1, TileType.WATER);
    mapA.setTileAtPixel(66, 1, TileType.BUSH);
    mapA.setTileAtPixel(99, 1, TileType.BUILDING);

    assertFalse(mapA.isPixelSolidForGeese(1, 1));
    assertFalse(mapA.isPixelSolidForGeese(33, 1));
    assertTrue(mapA.isPixelSolidForGeese(66, 1));
    assertTrue(mapA.isPixelSolidForGeese(99, 1));
  }

  // To test if the goose follow a player around on the map
  // Test 6.6
  @Test
  public void followTest() {
    MapGenerator generator = new MapGenerator();
    TileMap map = generator.generate(0L);

    TextureAtlas atlas = mock(TextureAtlas.class);
    Array<Sprite> frames = new Array<>();
    frames.add(new Sprite());
    when(atlas.createSprites(anyString())).thenReturn(frames);

    Player player = new Player(800, 800, 20, 20, null, map, 0, 100, null, null);
    Enemy goose =
        new Enemy(
            500, 500, 20, 20, atlas, player, map, 20, 20, false, 270, 100, 1, false, enemy -> {});

    Node parent = new Node();
    parent.addChild("goose", goose);

    float distanceBefore = goose.position.dst(player.position);
    Vector2 direction = player.position.cpy().sub(goose.position).nor();

    goose.followTarget(direction, 0.1f, false);

    float distanceAfter = goose.position.dst(player.position);
    assertTrue(distanceAfter < distanceBefore);
  }

  // Checks to make sure the spawn timings and locations of the geese are appropriate
  // Test 6.2, 6.3

  @Test
  public void spawnTest() {
    MapGenerator generator = new MapGenerator();
    TileMap map = generator.generate(0L);

    TextureAtlas atlas = mock(TextureAtlas.class);
    Array<Sprite> frames = new Array<>();
    frames.add(new Sprite());
    when(atlas.createSprites(anyString())).thenReturn(frames);

    Player player = new Player(0, 0, 20, 20, null, map, 10, 200, null, null);
    EnemyManager manager = new EnemyManager(atlas, player, map, enemy -> {});
    Enemy testEnemy = (Enemy) manager.get_child("5");

    // Checks the location of a goose spawn
    assertFalse(map.isPixelSolidForGeese((int) testEnemy.position.x, (int) testEnemy.position.y));

    assertTrue(
        350 < testEnemy.position.dst(player.position)
            && testEnemy.position.dst(player.position) < 370);

    assertTrue(
        testEnemy.position.x > 0
            && testEnemy.position.x < MapGenerator.MAP_SIZE
            && testEnemy.position.y > 0
            && testEnemy.position.y < MapGenerator.MAP_SIZE);

    // Tests the spawn wave works appropriately
    assertEquals(10, manager.getEnemyNum());

    manager.spawnWave();
    assertEquals(20, manager.getEnemyNum());
  }
}
