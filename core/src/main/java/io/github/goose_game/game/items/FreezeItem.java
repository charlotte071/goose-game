package io.github.goose_game.game.items;

import io.github.goose_game.game.Player;

public class FreezeItem extends Item{
    public FreezeItem(String nameOfItem, String filePath, boolean in_Inventory, boolean pickup_Item){
        super(nameOfItem, filePath, in_Inventory, pickup_Item);
    }

    @Override 
    public void use(Player player){
        player.setFreeze(true);
    }
}
