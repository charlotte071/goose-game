package io.github.goose_game.game;

import io.github.goose_game.game.items.BoatItem;
import io.github.goose_game.game.items.BreadItem;
import io.github.goose_game.game.items.CoffeeItem;
import io.github.goose_game.game.items.FoghornItem;
import io.github.goose_game.game.items.ForceFieldItem;
import io.github.goose_game.game.items.FreezeItem;
import io.github.goose_game.game.items.Item;
import io.github.goose_game.game.items.ItemKeyItem;
import io.github.goose_game.game.items.KeycardItem;
import io.github.goose_game.game.items.SeedsItem;
import io.github.goose_game.game.items.TeleportItem;

/**
 * Class responsible for storing the 10 items, and whether or not they are currently
 * in the inventory.
 */

public class Inventory {
  private static final int INVENTORY_SLOT_COUNT = 10;
  private Item[] playerInventory = new Item[INVENTORY_SLOT_COUNT];
  private int selectedSlot = 0;

  public Inventory() {
    // Initialise the 5 starting items, and add them to Player Inventory.
    playerInventory[0] = new BreadItem("bread", "item_images/Baguette.png", true, false);
    playerInventory[1] = new SeedsItem("seeds", "item_images/Seeds.png", true, false);
    playerInventory[2] = new FoghornItem("foghorn", "item_images/Foghorn.png", true, false);
    playerInventory[3] = new TeleportItem("teleport", "item_images/Teleport.png", true, false);
    playerInventory[4] =
        new ForceFieldItem("forceField", "item_images/Forcefield.png", true, false);
    
    // Initialise the 5 extra items, and leave them out of the inventory.
    playerInventory[5] = new FreezeItem("freeze", "item_images/FreezeRay.png", false, false);
    playerInventory[6] = new BoatItem("boat", "item_images/Boat.png", false, false);
    playerInventory[7] = new KeycardItem("keycard", "item_images/KeyCard.png", false, false);
    playerInventory[8] = new CoffeeItem("coffee", "Citem_images/offee.png", false, false);

    playerInventory[9] = new ItemKeyItem("key", "item_images/Key.png", false, false);
  }

  
  public void selectSlot(int slot) {
    if (slot >= 0 && slot < playerInventory.length) {
      selectedSlot = slot;
    }
  }

  public int getSelectedSlot() {
    return selectedSlot;
  }

  public Item getSelectedItem() {
    return playerInventory[selectedSlot];
  }

  public Item[] getPlayerInventory() {
    return playerInventory;
  }
}
