package io.github.goose_game.game;

public class FreezePickup extends Pickup{

    private final Runnable onCollected;

    public FreezePickup(float x, float y, float width, float height, Player player, Runnable onCollected) {
        super(x, y, width, height, player, "FreezeRay.png");
        this.onCollected = onCollected;

  }

  @Override
  protected boolean collect() {
        onCollected.run();
        return true;
  }
}