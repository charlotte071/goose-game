package io.github.goose_game.game;

public class InventoryPickup extends Pickup {

    private final Inventory inventory;
    private final InventoryItem item;

    public InventoryPickup(
        float x,
        float y,
        float width,
        float height,
        Player player,
        Inventory inventory,
        InventoryItem item
    ) {
        super(x, y, width, height, player, item.getIcon());

        this.inventory = inventory;
        this.item = item;

        this.texture.setSize(width, height);
    }

    @Override
    protected boolean collect() {
        return inventory.addInventoryItem(item);
    }
}