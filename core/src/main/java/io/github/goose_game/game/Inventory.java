package io.github.goose_game.game;

import io.github.goose_game.game.items.BoatItem;
import io.github.goose_game.game.items.BreadItem;
import io.github.goose_game.game.items.CoffeeItem;
import io.github.goose_game.game.items.FoghornItem;
import io.github.goose_game.game.items.FreezeItem;
import io.github.goose_game.game.items.Item;
import io.github.goose_game.game.items.ItemKeyItem;
import io.github.goose_game.game.items.KeycardItem;
import io.github.goose_game.game.items.SeedsItem;
import io.github.goose_game.game.items.TeleportItem;
import io.github.goose_game.game.items.forceFieldItem;

public class Inventory {
    private static final int INVENTORY_SLOT_COUNT = 10;
    private Item[] playerInventory = new Item[INVENTORY_SLOT_COUNT];
    private int selectedSlot = 0;
    

    public Inventory(){
        //Initialise the 5 starting items, and add them to Player Inventory
        playerInventory[0] = new BreadItem("bread", "Bread.png", true, false);
        playerInventory[1] = new SeedsItem("seeds", "seeds.png", true, false);
        playerInventory[2] = new FoghornItem("foghorn", "foghorn.png", true, false);
        playerInventory[3] = new TeleportItem("teleport", "teleport.png", true, false);
        playerInventory[4] = new forceFieldItem("forceField", "forceField.png", true, false);

        playerInventory[5] = new FreezeItem("freeze", "FreezeRay.png", false, false);
        playerInventory[6] = new BoatItem("boat", "Boat.png", false, false);
        playerInventory[7] = new KeycardItem("keycard", "keycard.png", false, false);
        playerInventory[8] = new CoffeeItem("coffee", "coffee.png", false, false);

        playerInventory[9] = new ItemKeyItem("key", "keys.png", false, false);

    }

    public void selectSlot(int slot){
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


