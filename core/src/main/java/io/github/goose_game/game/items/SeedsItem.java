package io.github.goose_game.game.items;

import io.github.goose_game.game.Player;
import io.github.goose_game.game.SeedWeapon;

/**
 * An item that distracts surrounding geese as they leave the player to eat seeds, starts in the
 * players inventory.
 */
public class SeedsItem extends Item {
  public SeedsItem(String nameOfItem, String filePath, boolean in_Inventory, boolean pickup_Item) {
    super(nameOfItem, filePath, in_Inventory, pickup_Item);
  }

  @Override
  public void use(Player player) {
    SeedWeapon seeds = (SeedWeapon) player.get_child("seed_weapon");

    seeds.attack();
  }
}
