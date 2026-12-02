package io.github.goose_game.game;

public class ItemKeyPickup extends Pickup {

    private final Runnable onCollected;

    public ItemKeyPickup(float x, float y, float width, float height, Player player, Runnable onCollected) {
        super(x, y, width, height, player, "key.png");
        this.onCollected = onCollected;

  }

  @Override
  protected boolean collect() {
        onCollected.run();
        return true;
  }
}