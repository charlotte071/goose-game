package io.github.goose_game.game.items;

import io.github.goose_game.game.Player;

public class ForceFieldItem extends Item {

  private int activationLeft = 5;

  public ForceFieldItem(
      String nameOfItem, String filePath, boolean in_Inventory, boolean pickup_Item) {
    super(nameOfItem, filePath, in_Inventory, pickup_Item);
  }

  @Override
  public void use(Player player) {
    if (activationLeft > 0 && !player.isForceFieldActive()) {

      player.activateForceField();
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
