package io.github.goose_game.game.items;

import io.github.goose_game.game.Player;

/** An item that gives the player a speed boost, obtained by fleeing geese. */

public class CoffeeItem extends Item {
  public CoffeeItem(String nameOfItem, String filePath, boolean in_Inventory, boolean pickup_Item) {
    super(nameOfItem, filePath, in_Inventory, pickup_Item);
  }

  @Override
  public void use(Player player) {
    player.coffeeItem();
    inInventory = false;
  }
}
