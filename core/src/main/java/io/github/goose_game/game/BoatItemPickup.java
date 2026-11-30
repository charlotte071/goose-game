package io.github.goose_game.game;

public class BoatItemPickup extends Pickup {

    private final Runnable onCollected;

    public BoatItemPickup(float x, float y, float width, float height, Player player, Runnable onCollected) {
        super(x, y, width, height, player, "Boat.png");
        this.onCollected = onCollected;

  }

  @Override
  protected boolean collect() {
        onCollected.run();
        return true;
  }
}
