package io.github.goose_game;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.goose_game.game.Inventory;
import io.github.goose_game.game.items.Item;
import org.junit.jupiter.api.Test;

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
}
