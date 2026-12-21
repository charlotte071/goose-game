package io.github.goose_game.game.items;

import io.github.goose_game.game.Player;

/** An item that allows the user to enter one bulding, obtained by fleeing geese. */

public class KeycardItem extends Item {
  public KeycardItem(
      String nameOfItem, String filePath, boolean in_Inventory, boolean pickup_Item) {
    super(nameOfItem, filePath, in_Inventory, pickup_Item);
  }

  @Override
  public void use(Player player) {
    player.activateKeyCard();
  }

  @Override
  public void collect(Player player) {
    inInventory = true;
    hasBeenCollected = true;
    player.setKeyCardCounter(1);
  }
}
