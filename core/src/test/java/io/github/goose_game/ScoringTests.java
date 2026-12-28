package io.github.goose_game;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.badlogic.gdx.Gdx;
import io.github.goose_game.game.GameScreen;
import io.github.goose_game.game.Player;
import io.github.goose_game.game.Weapon;
import io.github.goose_game.menu.LeaderboardPage;
import io.github.goose_game.menu.VictoryPage;
import java.util.Arrays;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

@Disabled // These tests have been disabed due to them not being able to run without trying to load
// graphics
public class ScoringTests {

  @Test
  // testing that each frame the score will increase by the passed in delta value
  public void ScoreIncrease() {

    GameScreen testScreen = new GameScreen(null, null, null);

    float delta = 0.01f;

    assertEquals(testScreen.testScore(delta), 0.01);

    delta = 0.1f;

    assertEquals(testScreen.testScore(delta), 0.11);
  }

  @Test
  // testing that the score will increase by 50 + delta when a building is entered.
  public void BuildingScoreIncrease() {

    GameScreen testScreen = new GameScreen(null, null, null);
    Player player = new Player(0, 0, 0, 0, null, null, 0, 0, null, null);
    testScreen.getRoot().addChild("player", player);

    player.setBuildingEventScore(50);

    float delta = 0.01f;

    assertEquals(testScreen.testScore(delta), 50.01);

    player.setBuildingEventScore(-20);

    assertEquals(testScreen.testScore(delta), 30.01);

    player.setBuildingEventScore(-100);

    assertEquals(testScreen.testScore(delta), 0);
  }

  @Test
  // testing that the score is affected correctly for each achievement
  public void AchievementsTest() {
    GameScreen testScreen = new GameScreen(null, null, null);

    assertEquals(testScreen.testAchievements(5, 0, 70, false), 30);
    assertEquals(testScreen.testAchievements(0, 5, 70, false), 10);
    assertEquals(testScreen.testAchievements(0, 0, 121, true), 50);
    assertEquals(testScreen.testAchievements(0, 0, 121, false), 0);

    Player player = new Player(0, 0, 0, 0, null, null, 0, 0, null, null);
    testScreen.getRoot().addChild("player", player);
    player.setHealth(10);

    assertEquals(testScreen.testAchievements(0, 0, 30, false), -50);
    player.setHealth(0);

    Weapon weapon = new Weapon(0, 0, 0, 0, null, null, 0, 0, 0, 0);
    weapon.setSwingCount(36);

    testScreen.getRoot().get_child("player").addChild("weapon_test", weapon);

    assertEquals(testScreen.testAchievements(0, 0, 70, false), -20);
    weapon.setSwingCount(0);

    testScreen.getEnemyManager().setGeeseDispersed(60);
    assertEquals(testScreen.testAchievements(0, 0, 70, false), 70);
  }

  @Test
  // test to check if the read from leaderboard works correctly.
  public void LeaderboardRead() {
    LeaderboardPage testLeaderboard = new LeaderboardPage(null, null);
    String[] realLeaderboard = new String[11];

    realLeaderboard = testLeaderboard.testRead(Gdx.files.local("ReadFileTest.txt"));
    assertArrayEquals(
        new String[] {"1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "11"}, realLeaderboard);

    String actualLeaderBoardText = testLeaderboard.getLeaderboardText()[0].getText().toString();
    assertEquals(actualLeaderBoardText, "2 3\n4 5\n6 7\n8 9\n10 11");
  }

  @Test
  // test to check if the write to leaderboard works correctly.
  public void LeaderboardWrite() {
    VictoryPage testVictoryPage = new VictoryPage(null, null, null);

    int testingScore;
    String[] leaderboard;
    // test a score below leaderboard
    leaderboard = testVictoryPage.getLeaderboard().clone();
    testingScore = Integer.parseInt(testVictoryPage.getLeaderboardValue(10)) - 1;
    testVictoryPage.addScoreTest("test", testingScore, 1);

    assertArrayEquals(testVictoryPage.getLeaderboard(), leaderboard);

    // test a bottom score

    testingScore += 2;
    testVictoryPage.addScoreTest("test", testingScore, 1);

    assertArrayEquals(
        Arrays.copyOfRange(leaderboard, 0, 9),
        Arrays.copyOfRange(testVictoryPage.getLeaderboard(), 0, 9));
    assertEquals(testVictoryPage.getLeaderboardValue(9), "test");
    assertEquals(testVictoryPage.getLeaderboardValue(10), String.valueOf(testingScore));

    // test a middle score

    leaderboard = testVictoryPage.getLeaderboard().clone();
    testingScore = Integer.parseInt(testVictoryPage.getLeaderboardValue(6));
    testVictoryPage.addScoreTest("test2", testingScore, 1);

    assertArrayEquals(
        Arrays.copyOfRange(leaderboard, 0, 5),
        Arrays.copyOfRange(testVictoryPage.getLeaderboard(), 0, 5));
    assertArrayEquals(
        Arrays.copyOfRange(leaderboard, 7, 11),
        Arrays.copyOfRange(testVictoryPage.getLeaderboard(), 7, 11));
    assertEquals(testVictoryPage.getLeaderboardValue(5), "test2");
    assertEquals(testVictoryPage.getLeaderboardValue(6), String.valueOf(testingScore));
  }
}
