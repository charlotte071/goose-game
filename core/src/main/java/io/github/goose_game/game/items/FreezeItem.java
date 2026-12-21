package io.github.goose_game.game.items;

import io.github.goose_game.game.EnemyManager;
import io.github.goose_game.game.Player;

/** An item that freezes the geese movement for 2 seconds, obtained by fleeing geese. */

public class FreezeItem extends Item {
  public FreezeItem(String nameOfItem, String filePath, boolean in_Inventory, boolean pickup_Item) {
    super(nameOfItem, filePath, in_Inventory, pickup_Item);
  }

  @Override
  public void use(Player player) {
    EnemyManager manager = (EnemyManager) player.getParent().get_child("enemyManager");

    if (manager.getFreezeRayCounter() > 0) {
      manager.freezeGeese(2f);
      manager.updateFreezeRayCounter(-1);

      if (manager.getFreezeRayCounter() == 0) {
        inInventory = false;
      }
    }
  }

  public void collectFreeze(EnemyManager enemy) {
    inInventory = true;
    hasBeenCollected = true;
    enemy.updateFreezeRayCounter(1);
  }
}
