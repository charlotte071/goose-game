package io.github.goose_game;

import io.github.goose_game.state.GameState;
import io.github.goose_game.state.GameStateGraph;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

// Test class for the Calculator
public class ScreenTransitionTests {

  // Test method to check transitions in main menu
  // Test 1.1
  @Test
  public void test1() {
    GameState gameState = GameState.MAIN_MENU;

    Assertions.assertEquals(true, (GameStateGraph.canTransition(gameState, GameState.CREDITS)));
    Assertions.assertEquals(false, (GameStateGraph.canTransition(gameState, GameState.GAME)));
    Assertions.assertEquals(true, (GameStateGraph.canTransition(gameState, GameState.GENERATION)));
    Assertions.assertEquals(true, (GameStateGraph.canTransition(gameState, GameState.HOWTOPLAY)));
    Assertions.assertEquals(true, (GameStateGraph.canTransition(gameState, GameState.LEADERBOARD)));
    Assertions.assertEquals(false, (GameStateGraph.canTransition(gameState, GameState.LOST)));
    Assertions.assertEquals(false, (GameStateGraph.canTransition(gameState, GameState.PAUSED)));
    Assertions.assertEquals(
        false, (GameStateGraph.canTransition(gameState, GameState.TOWER_DEFENCE)));
    Assertions.assertEquals(false, (GameStateGraph.canTransition(gameState, GameState.VICTORY)));
    Assertions.assertEquals(false, (GameStateGraph.canTransition(gameState, GameState.MAIN_MENU)));
  }

  // Test method to check transitions in game generation state
  // Test 1.2
  @Test
  public void test2() {
    GameState gameState = GameState.GENERATION;

    Assertions.assertEquals(false, (GameStateGraph.canTransition(gameState, GameState.CREDITS)));
    Assertions.assertEquals(true, (GameStateGraph.canTransition(gameState, GameState.GAME)));
    Assertions.assertEquals(false, (GameStateGraph.canTransition(gameState, GameState.GENERATION)));
    Assertions.assertEquals(false, (GameStateGraph.canTransition(gameState, GameState.HOWTOPLAY)));
    Assertions.assertEquals(
        false, (GameStateGraph.canTransition(gameState, GameState.LEADERBOARD)));
    Assertions.assertEquals(false, (GameStateGraph.canTransition(gameState, GameState.LOST)));
    Assertions.assertEquals(false, (GameStateGraph.canTransition(gameState, GameState.PAUSED)));
    Assertions.assertEquals(
        false, (GameStateGraph.canTransition(gameState, GameState.TOWER_DEFENCE)));
    Assertions.assertEquals(false, (GameStateGraph.canTransition(gameState, GameState.VICTORY)));
    Assertions.assertEquals(false, (GameStateGraph.canTransition(gameState, GameState.MAIN_MENU)));
  }

  // Test method to check transitions in game lost state
  // Test 1.3
  @Test
  public void test3() {
    GameState gameState = GameState.LOST;

    Assertions.assertEquals(false, (GameStateGraph.canTransition(gameState, GameState.CREDITS)));
    Assertions.assertEquals(false, (GameStateGraph.canTransition(gameState, GameState.GAME)));
    Assertions.assertEquals(false, (GameStateGraph.canTransition(gameState, GameState.GENERATION)));
    Assertions.assertEquals(false, (GameStateGraph.canTransition(gameState, GameState.HOWTOPLAY)));
    Assertions.assertEquals(
        false, (GameStateGraph.canTransition(gameState, GameState.LEADERBOARD)));
    Assertions.assertEquals(false, (GameStateGraph.canTransition(gameState, GameState.LOST)));
    Assertions.assertEquals(false, (GameStateGraph.canTransition(gameState, GameState.PAUSED)));
    Assertions.assertEquals(
        false, (GameStateGraph.canTransition(gameState, GameState.TOWER_DEFENCE)));
    Assertions.assertEquals(false, (GameStateGraph.canTransition(gameState, GameState.VICTORY)));
    Assertions.assertEquals(true, (GameStateGraph.canTransition(gameState, GameState.MAIN_MENU)));
  }

  // Test method to check transitions in game victory state
  // Test 1.4
  @Test
  public void test4() {
    GameState gameState = GameState.VICTORY;

    Assertions.assertEquals(false, (GameStateGraph.canTransition(gameState, GameState.CREDITS)));
    Assertions.assertEquals(false, (GameStateGraph.canTransition(gameState, GameState.GAME)));
    Assertions.assertEquals(false, (GameStateGraph.canTransition(gameState, GameState.GENERATION)));
    Assertions.assertEquals(false, (GameStateGraph.canTransition(gameState, GameState.HOWTOPLAY)));
    Assertions.assertEquals(
        false, (GameStateGraph.canTransition(gameState, GameState.LEADERBOARD)));
    Assertions.assertEquals(false, (GameStateGraph.canTransition(gameState, GameState.LOST)));
    Assertions.assertEquals(false, (GameStateGraph.canTransition(gameState, GameState.PAUSED)));
    Assertions.assertEquals(
        false, (GameStateGraph.canTransition(gameState, GameState.TOWER_DEFENCE)));
    Assertions.assertEquals(false, (GameStateGraph.canTransition(gameState, GameState.VICTORY)));
    Assertions.assertEquals(true, (GameStateGraph.canTransition(gameState, GameState.MAIN_MENU)));
  }

  // Test method to check transitions in the how to play page
  // Test 1.5
  @Test
  public void test5() {
    GameState gameState = GameState.HOWTOPLAY;

    Assertions.assertEquals(false, (GameStateGraph.canTransition(gameState, GameState.CREDITS)));
    Assertions.assertEquals(false, (GameStateGraph.canTransition(gameState, GameState.GAME)));
    Assertions.assertEquals(false, (GameStateGraph.canTransition(gameState, GameState.GENERATION)));
    Assertions.assertEquals(false, (GameStateGraph.canTransition(gameState, GameState.HOWTOPLAY)));
    Assertions.assertEquals(
        false, (GameStateGraph.canTransition(gameState, GameState.LEADERBOARD)));
    Assertions.assertEquals(false, (GameStateGraph.canTransition(gameState, GameState.LOST)));
    Assertions.assertEquals(false, (GameStateGraph.canTransition(gameState, GameState.PAUSED)));
    Assertions.assertEquals(
        false, (GameStateGraph.canTransition(gameState, GameState.TOWER_DEFENCE)));
    Assertions.assertEquals(false, (GameStateGraph.canTransition(gameState, GameState.VICTORY)));
    Assertions.assertEquals(true, (GameStateGraph.canTransition(gameState, GameState.MAIN_MENU)));
  }

  // Test method to check transitions in leaderboard state
  // Test 1.6
  @Test
  public void test6() {
    GameState gameState = GameState.LEADERBOARD;

    Assertions.assertEquals(false, (GameStateGraph.canTransition(gameState, GameState.CREDITS)));
    Assertions.assertEquals(false, (GameStateGraph.canTransition(gameState, GameState.GAME)));
    Assertions.assertEquals(false, (GameStateGraph.canTransition(gameState, GameState.GENERATION)));
    Assertions.assertEquals(false, (GameStateGraph.canTransition(gameState, GameState.HOWTOPLAY)));
    Assertions.assertEquals(
        false, (GameStateGraph.canTransition(gameState, GameState.LEADERBOARD)));
    Assertions.assertEquals(false, (GameStateGraph.canTransition(gameState, GameState.LOST)));
    Assertions.assertEquals(false, (GameStateGraph.canTransition(gameState, GameState.PAUSED)));
    Assertions.assertEquals(
        false, (GameStateGraph.canTransition(gameState, GameState.TOWER_DEFENCE)));
    Assertions.assertEquals(false, (GameStateGraph.canTransition(gameState, GameState.VICTORY)));
    Assertions.assertEquals(true, (GameStateGraph.canTransition(gameState, GameState.MAIN_MENU)));
  }

  // Test method to check transitions in pause menu state
  // Test 1.7
  @Test
  public void test7() {
    GameState gameState = GameState.PAUSED;

    Assertions.assertEquals(false, (GameStateGraph.canTransition(gameState, GameState.CREDITS)));
    Assertions.assertEquals(true, (GameStateGraph.canTransition(gameState, GameState.GAME)));
    Assertions.assertEquals(false, (GameStateGraph.canTransition(gameState, GameState.GENERATION)));
    Assertions.assertEquals(false, (GameStateGraph.canTransition(gameState, GameState.HOWTOPLAY)));
    Assertions.assertEquals(
        false, (GameStateGraph.canTransition(gameState, GameState.LEADERBOARD)));
    Assertions.assertEquals(false, (GameStateGraph.canTransition(gameState, GameState.LOST)));
    Assertions.assertEquals(false, (GameStateGraph.canTransition(gameState, GameState.PAUSED)));
    Assertions.assertEquals(
        false, (GameStateGraph.canTransition(gameState, GameState.TOWER_DEFENCE)));
    Assertions.assertEquals(false, (GameStateGraph.canTransition(gameState, GameState.VICTORY)));
    Assertions.assertEquals(true, (GameStateGraph.canTransition(gameState, GameState.MAIN_MENU)));
  }

  // Test method to check transitions in pause menu state
  // Test 1.8
  @Test
  public void test8() {
    GameState gameState = GameState.GAME;

    Assertions.assertEquals(false, (GameStateGraph.canTransition(gameState, GameState.CREDITS)));
    Assertions.assertEquals(false, (GameStateGraph.canTransition(gameState, GameState.GAME)));
    Assertions.assertEquals(false, (GameStateGraph.canTransition(gameState, GameState.GENERATION)));
    Assertions.assertEquals(false, (GameStateGraph.canTransition(gameState, GameState.HOWTOPLAY)));
    Assertions.assertEquals(
        false, (GameStateGraph.canTransition(gameState, GameState.LEADERBOARD)));
    Assertions.assertEquals(true, (GameStateGraph.canTransition(gameState, GameState.LOST)));
    Assertions.assertEquals(true, (GameStateGraph.canTransition(gameState, GameState.PAUSED)));
    Assertions.assertEquals(
        true, (GameStateGraph.canTransition(gameState, GameState.TOWER_DEFENCE)));
    Assertions.assertEquals(true, (GameStateGraph.canTransition(gameState, GameState.VICTORY)));
    Assertions.assertEquals(false, (GameStateGraph.canTransition(gameState, GameState.MAIN_MENU)));
  }
}
