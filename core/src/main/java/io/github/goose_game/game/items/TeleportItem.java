package io.github.goose_game.game.items;

import io.github.goose_game.game.Player;

/** An item that teleports the player to a new random location, 
 *  starts in the players inventory. */

public class TeleportItem extends Item {

  private int activationLeft = 3;

  public TeleportItem(
      String nameOfItem, String filePath, boolean in_Inventory, boolean pickup_Item) {
    super(nameOfItem, filePath, in_Inventory, pickup_Item);
  }

  @Override
  public void use(Player player) {
    if (activationLeft > 0) {

      player.activateTeleport();
      activationLeft--;

      if (activationLeft == 0) {
        inInventory = false;
      }
    }
  }

  public int getActivationLeft() {
    return activationLeft;
  }
}
