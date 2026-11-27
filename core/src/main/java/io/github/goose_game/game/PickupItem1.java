package io.github.goose_game.game;


public class PickupItem1 extends InventoryItem {
    public PickupItem1() {
        super("PickupItem1", "Bread.png", false);
    }

    @Override 
    public boolean use(Player player) {
        Weapon bread = (Weapon) player.get_child("weapon_test");
        bread.attack();
        return true;
    }
    
}
