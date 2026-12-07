package io.github.goose_game.game.items;

import io.github.goose_game.game.EnemyManager;
import io.github.goose_game.game.Player;

public class FoghornItem extends Item{
    int activationLeft = 3;
    public FoghornItem(String nameOfItem, String filePath, boolean in_Inventory, boolean pickup_Item){
        super(nameOfItem, filePath, in_Inventory, pickup_Item);
    }

    @Override 
    public void use(Player player){
        if (activationLeft > 0){
            EnemyManager manager = (EnemyManager) player.getParent().get_child("enemyManager");
        
        if (manager.foghornFlee()) {
            activationLeft--;
        }
    }
    if (activationLeft == 0){
         inInventory = false;
        }
    }
}
