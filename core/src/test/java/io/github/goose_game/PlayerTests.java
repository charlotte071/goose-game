package io.github.goose_game;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import io.github.goose_game.game.Player;
import io.github.goose_game.mapgen.MapGenerator;
import io.github.goose_game.mapgen.TileMap;
import io.github.goose_game.mapgen.TileType;
import io.github.goose_game.state.GameStateManager;
import org.junit.jupiter.api.Test;

public class PlayerTests extends HeadlessGdxTest {

  // To check if the player is allowed / not allowed in the relevant tile types
  @Test
  public void test1() {
    MapGenerator generator = new MapGenerator();
    TileMap mapA = generator.generate(0L);

    mapA.setTileAtPixel(1, 1, TileType.GRASS);
    mapA.setTileAtPixel(33, 1, TileType.WATER);
    mapA.setTileAtPixel(66, 1, TileType.BUSH);
    mapA.setTileAtPixel(99, 1, TileType.BUILDING);

    assertFalse(mapA.isPixelSolidForPlayer(1, 1));
    assertTrue(mapA.isPixelSolidForPlayer(33, 1));
    assertTrue(mapA.isPixelSolidForPlayer(66, 1));
    assertTrue(mapA.isPixelSolidForPlayer(99, 1));
  }

  @Test
  public void endGameTest() {
    GameStateManager testStateManager = mock(GameStateManager.class);

    Player testPlayer = mock(Player.class);
    testPlayer.damage(testPlayer.getHealth());

    verify(testStateManager).lose(org.mockito.ArgumentMatchers.any());
  }
}
