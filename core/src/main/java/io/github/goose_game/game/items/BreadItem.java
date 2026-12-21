package io.github.goose_game.game.items;

import io.github.goose_game.game.Player;
import io.github.goose_game.game.Weapon;

/** An item that allows the player to flee geese, starts in the players inventory. */

public class BreadItem extends Item {
  public BreadItem(String nameOfItem, String filePath, boolean in_Inventory, boolean pickup_Item) {
    super(nameOfItem, filePath, in_Inventory, pickup_Item);
  }

  @Override
  public void use(Player player) {
    Weapon bread = (Weapon) player.get_child("weapon_test");
    bread.attack();
  }
}
