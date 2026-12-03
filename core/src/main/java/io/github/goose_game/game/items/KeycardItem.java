package io.github.goose_game.game.items;

import io.github.goose_game.game.Player;

public class KeycardItem extends Item{
    public KeycardItem(String nameOfItem, String filePath, boolean in_Inventory, boolean pickup_Item){
        super(nameOfItem, filePath, in_Inventory, pickup_Item);
    }

    @Override 
    public void use(Player player){
        player.activateKeyCard();
    }

    @Override
    public void collect(Player player){
        inInventory = true;
        hasBeenCollected = true;
        player.setKeyCardCounter(1);
    }
}
