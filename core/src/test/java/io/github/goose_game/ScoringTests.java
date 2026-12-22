package io.github.goose_game;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.Test;

import io.github.goose_game.game.GameScreen;
import io.github.goose_game.game.Player;
import io.github.goose_game.game.Weapon;

public class ScoringTests {
    
    @Test
    //testing that each frame the score will increase by the passed in delta value
    public void ScoreIncrease(){

        GameScreen testScreen = new GameScreen(null, null, null);

        float delta = 0.01f;

        assertEquals(testScreen.testScore(delta), 0.01);

        delta = 0.1f;

        assertEquals(testScreen.testScore(delta), 0.11);
    }

    @Test
    //testing that the score will increase by 50 + delta when a building is entered.
    public void BuildingScoreIncrease(){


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
    //testing that the score is affected correctly for each achievement
    public void AchievementsTest(){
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
        
         testScreen.getRoot()
         .get_child("player")
         .addChild(
            "weapon_test", weapon);

         assertEquals(testScreen.testAchievements(0, 0, 70, false), -20);
         weapon.setSwingCount(0);

         testScreen.getEnemyManager().setGeeseDispersed(60);
         assertEquals(testScreen.testAchievements(0, 0, 70, false), 70);
    }
}
