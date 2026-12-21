package io.github.goose_game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import io.github.goose_game.game.GameScreen;
import io.github.goose_game.game.Player;
import io.github.goose_game.mapgen.MapGenerator;
import io.github.goose_game.mapgen.TileMap;
import io.github.goose_game.mapgen.TileType;
import io.github.goose_game.state.GameStateManager;
import org.junit.jupiter.api.Test;

public class PlayerTests extends HeadlessGdxTest {

  // To check if the player is allowed / not allowed in the relevant tile types
  // Test 5.2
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

  // Checks if with certain values of health and remaining time if it enters the loss condition
  // correctly
  // Further checks that the damage method is correct
  // Test 5.3, 5.4, 5.6
  @Test
  public void gameLossChecks() {
    Player testPlayer = new Player(0, 0, 0, 0, null, null, 0, 200, null, null);

    testPlayer.damage(20);
    assertEquals(180, testPlayer.getHealth());

    testPlayer.damage(testPlayer.getHealth());
    assertEquals(0, testPlayer.getHealth());

    GameStateManager testManager = mock(GameStateManager.class);
    GameScreen mockScreen = mock(GameScreen.class);

    // Check if health = 0 and time = 0 the game ends
    GameScreen.checkLossCondition(testPlayer.getHealth(), testManager, mockScreen, 0);
    verify(testManager).lose(mockScreen);

    // Check if health = 0 and time > 0 the game ends
    testManager = mock(GameStateManager.class);
    mockScreen = mock(GameScreen.class);

    GameScreen.checkLossCondition(testPlayer.getHealth(), testManager, mockScreen, 300);
    verify(testManager).lose(mockScreen);

    // Check if health > 0 and time = 0 the game ends
    testManager = mock(GameStateManager.class);
    mockScreen = mock(GameScreen.class);

    GameScreen.checkLossCondition(100, testManager, mockScreen, 0);
    verify(testManager).lose(mockScreen);

    // Check if health > 0 and time > 0 the game doesn't end
    testManager = mock(GameStateManager.class);
    mockScreen = mock(GameScreen.class);

    GameScreen.checkLossCondition(100, testManager, mockScreen, 300);
    verify(testManager, never()).lose(mockScreen);
  }

  // Checks for true and false for at escape tile and different scores it it transitions to victory
  // correctly
  // Test 5.5
  @Test
  public void victoryTest() {
    // Test for at escape tile and high enough score
    GameStateManager testManager = mock(GameStateManager.class);
    GameScreen mockScreen = mock(GameScreen.class);
    GameScreen.checkWinConditions(true, testManager, mockScreen, 600);
    verify(testManager).victory(mockScreen);

    // Test for at escape tile but low score
    GameStateManager testManager1 = mock(GameStateManager.class);
    GameScreen mockScreen1 = mock(GameScreen.class);
    GameScreen.checkWinConditions(true, testManager1, mockScreen1, 499);
    verify(testManager1, never()).victory(mockScreen1);

    // Test for not at escape tile and high enough score
    GameStateManager testManager2 = mock(GameStateManager.class);
    GameScreen mockScreen2 = mock(GameScreen.class);
    GameScreen.checkWinConditions(false, testManager2, mockScreen2, 700);
    verify(testManager2, never()).victory(mockScreen2);

    // Test for not at escape tile and low score
    GameStateManager testManager3 = mock(GameStateManager.class);
    GameScreen mockScreen3 = mock(GameScreen.class);
    GameScreen.checkWinConditions(false, testManager3, mockScreen3, 300);
    verify(testManager3, never()).victory(mockScreen3);
  }
}
