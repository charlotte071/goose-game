package io.github.goose_game;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.badlogic.gdx.math.Vector2;

import io.github.goose_game.game.EnemyManager;
import io.github.goose_game.game.Inventory;
import io.github.goose_game.game.Player;
import io.github.goose_game.game.items.Item;
import io.github.goose_game.mapgen.MapGenerator;
import io.github.goose_game.utils.Node;

public class InventoryTests extends HeadlessGdxTest {

  // Checks if the first 5 items in the inventory are in it, and the others currently are
  // Test 3.1
  @Test
  public void startingInventory() {
    Item[] testInventory = new Inventory().getPlayerInventory();

    for (int i = 0; i < 5; i++) {
      assertTrue(testInventory[i].getInventoryState());
    }

    for (int y = 5; y < 10; y++) {
      assertFalse(testInventory[y].getInventoryState());
    }
  }

  // Uses similar logic as in the main game code to check if the player is on an item it is
  // collected and placed in the inventory
  // Test 3.5
  @Test
  public void itemPickup() {
    Item testItem = new Inventory().getPlayerInventory()[7];
    assertFalse(testItem.getInventoryState());

    Player player = new Player(0, 0, 0, 0, null, null, 0, 200, null, null);
    Vector2 itemPosition =
        new Vector2(20 + MapGenerator.TILE_SIZE / 2f, 35 + MapGenerator.TILE_SIZE / 2f);

    for (int x = 0; x < 320; x++) {
      for (int y = 0; y < 320; y++) {
        if (x == itemPosition.x && y == itemPosition.y) {

          testItem.collect(player);
          assertTrue(testItem.getInventoryState());
        }
      }
    }
  }

  // For a single use and multi-use item it checks if once it's used the max number of times it's
  // removed from the player's inventory
  // Test 3.6
  @Test
  public void useInventoryItemTest() {
    Inventory inventory = new Inventory();

    // Test for single use item
    Item testItem1 = inventory.getPlayerInventory()[8];

    Player player = new Player(0, 0, 20, 20, null, null, 10, 200, null, inventory);

    testItem1.collect(player);
    assertTrue(testItem1.getInventoryState());

    testItem1.use(player);
    assertFalse(testItem1.getInventoryState());

    // Test for multi-use item
    Item testItem2 = inventory.getPlayerInventory()[2];

    Player player2 = new Player(0, 0, 20, 20, null, null, 10, 200, null, inventory);

    Node world = new Node();
    EnemyManager manager = mock(EnemyManager.class);
    when(manager.foghornFlee()).thenReturn(true);
    world.addChild("player", player2);
    world.addChild("enemyManager", manager);

    for (int i = 0; i < 4; i++) {
      testItem2.use(player2);
      assertTrue(testItem2.getInventoryState());
    }

    testItem2.use(player2);
    assertFalse(testItem2.getInventoryState());
  }
}
