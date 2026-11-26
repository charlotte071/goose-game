package io.github.goose_game.game;

public class Inventory {
    private static final int INVENTORY_SLOT_COUNT = 10;
    private InventoryItem[] playerInventory = new InventoryItem[INVENTORY_SLOT_COUNT];
    private InventoryItem[] itemsToPickup = new InventoryItem[5];

    public Inventory(){
        //Initialise the 5 starting items, and add them to Player Inventory

        //Initialise the 5 items that can be picked up throughout the game and add to itemsToPickup
        //For pick - up items create a specific tile that trigger the item to be added to inventory when touched
    }

    public void removeInventoryItem(InventoryItem itemToRemove){
        if (itemToRemove == null) {
            return;
        }

        for (int i = 0; i < playerInventory.length; i++) {
            if (playerInventory[i] == itemToRemove) {
                playerInventory[i] = null;
                return;
            }
        }
    }

    public InventoryItem[] getPlayerInventory() {
        return playerInventory;
    }

}


