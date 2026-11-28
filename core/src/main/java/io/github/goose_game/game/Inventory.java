package io.github.goose_game.game;

public class Inventory {
    private static final int INVENTORY_SLOT_COUNT = 10;
    private InventoryItem[] playerInventory = new InventoryItem[INVENTORY_SLOT_COUNT];
    private InventoryItem[] itemsToPickup = new InventoryItem[5];
    private int selectedSlot = 0;

    public Inventory(){
        //Initialise the 5 starting items, and add them to Player Inventory
        playerInventory[0] = new BreadItem();
        playerInventory[1] = new SeedsItem();

         //Initialise the 5 items that can be picked up throughout the game and add to itemsToPickup
        //For pick - up items create a specific tile that trigger the item to be added to inventory when touched
        itemsToPickup[0] = new PickupItem1();
    }

    public void selectSlot(int slot){
        if (slot >= 0 && slot < playerInventory.length) {
            selectedSlot = slot;
        }
    }
    
    public int getSelectedSlot() {
        return selectedSlot;
    }
    public InventoryItem getSelectedItem() {
        return playerInventory[selectedSlot];
    }

    // Method to add an item to the player's inventory in the first available slot
    public boolean addInventoryItem(InventoryItem item) {
    if (item == null) {
        return false;
    }
    for (int i = 0; i < playerInventory.length; i++) {

        if (playerInventory[i] == null) {
            playerInventory[i] = item;
            return true;
        }
    }

    return false;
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

    public InventoryItem[] getPickUpItems(){
        return itemsToPickup;
    }

    public InventoryItem[] getPlayerInventory() {
        return playerInventory;
    }

}


