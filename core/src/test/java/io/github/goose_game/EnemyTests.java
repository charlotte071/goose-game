package io.github.goose_game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import io.github.goose_game.game.Enemy;
import io.github.goose_game.game.Player;

public class EnemyTests {

    //Checks the geese do appropriate damage at approtiate timings
    //Test 6.1
    @Test
    public void attackTest(){
        Player player = mock(Player.class);

        //Checks that if a goose overlaps with a player, and the cooldown timers are 0 the goose attacks and causes the player health damage
        int attackVal = Enemy.processAttack(player, true, 20, 0, 270, 0);

        assertEquals(1, attackVal);
        verify(player).damage(20f);

        //Checks that if a goose doesn't overlap a player but the cooldown timers are 0 the player's health isn't damaged
        Player player1 = mock(Player.class);
        attackVal = Enemy.processAttack(player1, false, 20, 0, 270, 0);

        assertEquals(0, attackVal);
        verify(player1, never()).damage(20f);

        //Checks that if a goose overlaps the player and the cooldown timer is still happening the player's health isn't damaged
        Player player2 = mock(Player.class);
        attackVal = Enemy.processAttack(player2, true, 20, 1, 270, 4);

        assertEquals(0, attackVal);
        verify(player2, never()).damage(20f);
    }

    //Checks that the geese spawn at appropriate timings and locations
    //Test 6.2, 6.3
    @Test
    public void spawnTest(){
        
    }
}
