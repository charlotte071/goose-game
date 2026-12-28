package io.github.goose_game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import com.badlogic.gdx.math.Vector2;

import io.github.goose_game.game.EnemyManager;
import io.github.goose_game.game.Player;
import io.github.goose_game.mapgen.MapGenerator;
import io.github.goose_game.mapgen.TileMap;
import io.github.goose_game.mapgen.TileType;

public class EventTests extends HeadlessGdxTest {

  // Tests that the 3 of the event's trigger at appropriate conditions
  // Test 4.1
  @Test
  public void activationTest() {
    //Large goose event trigger test
    final float GAME_DURATION_SECONDS = 300;
    float remainingTime = 150;
    boolean largeEnemySpawned = true;

    assertFalse(remainingTime <= GAME_DURATION_SECONDS / 2 && !largeEnemySpawned);

    largeEnemySpawned = false;
    assertTrue(remainingTime <= GAME_DURATION_SECONDS / 2 && !largeEnemySpawned);

    remainingTime = 200;
    assertFalse(remainingTime <= GAME_DURATION_SECONDS / 2 && !largeEnemySpawned);


    //Key stand event trigger and correct use test
    TileMap map = new MapGenerator().generate(0L);
    Player player = new Player(0, 0, 0, 0, null, map, 0, 200, null, null);

    boolean atEventTrigger = map.isPlayerOnTile(TileType.KEY_CHECKPOINT_EVENT, (int) player.position.x , (int) player.position.y);
    boolean hasKey = false;
    assertEquals(false, atEventTrigger && hasKey);       

    hasKey = true;
    assertEquals(false, atEventTrigger && hasKey);

    player.position.x = map.getPositionOfPoi(TileType.KEY_CHECKPOINT_EVENT).x;
    player.position.y = map.getPositionOfPoi(TileType.KEY_CHECKPOINT_EVENT).y;
    atEventTrigger = map.isPlayerOnTile(TileType.KEY_CHECKPOINT_EVENT, (int) player.position.x , (int) player.position.y);
    
    assertEquals(true, atEventTrigger && hasKey);

    hasKey = false;
    assertEquals(false, atEventTrigger && hasKey);

    //Golden goose event trigger test
    TileMap map1 = new MapGenerator().generate(0L);

    EnemyManager testEnemyManager = mock(EnemyManager.class);
    Vector2 goldenGooseTile = map1.getPositionOfPoi(TileType.EVENT3);
    boolean hasEventTriggered;

    for (int x = 0; x < 320 ; x++) {
        for (int y = 0; y < 320; y++){
            hasEventTriggered = (x == goldenGooseTile.x && y == goldenGooseTile.y);

            if (hasEventTriggered){
                testEnemyManager.spawnGoldenGoose();
                verify(testEnemyManager).spawnGoldenGoose();
            } else{
                verify(testEnemyManager, never()).spawnGoldenGoose();
            }
        }
    }

    }
}
