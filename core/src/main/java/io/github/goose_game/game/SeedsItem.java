package io.github.goose_game.game;

public class SeedsItem extends InventoryItem {

    public SeedsItem() {
        super("Seeds", "seeds_bag.png", false);
    }

    @Override
    public boolean use(Player player) {
        SeedWeapon seeds =
            (SeedWeapon) player.get_child("seed_weapon");

        seeds.attack();

        return true;
    }
}
