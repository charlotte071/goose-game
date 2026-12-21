package io.github.goose_game.game.items;

import io.github.goose_game.game.Player;

/** An item that allows the player to cross water, obtained by fleeing geese. */

public class BoatItem extends Item {
  public BoatItem(String nameOfItem, String filePath, boolean in_Inventory, boolean pickup_Item) {
    super(nameOfItem, filePath, in_Inventory, pickup_Item);
  }

  @Override
  public void use(Player player) {
    player.activateBoat();
  }

  @Override
  public void collect(Player player) {
    inInventory = true;
    hasBeenCollected = true;
    player.setBoatCounter(1);
  }
}
