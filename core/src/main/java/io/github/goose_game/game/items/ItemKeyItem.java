package io.github.goose_game.game.items;

import io.github.goose_game.game.Player;

/**
 * An item that can be used with the Key Stand event to generate a new item, obtained by fleeing
 * geese.
 */
public class ItemKeyItem extends Item {
  public ItemKeyItem(
      String nameOfItem, String filePath, boolean in_Inventory, boolean pickup_Item) {
    super(nameOfItem, filePath, in_Inventory, pickup_Item);
  }

  @Override
  public void use(Player player) {
    if (player.getKeyStand()) {
      player.generateItem();
    }
  }

  @Override
  public void collect(Player player) {
    inInventory = true;
    hasBeenCollected = true;
    player.setKeysCounter(1);
  }
}
