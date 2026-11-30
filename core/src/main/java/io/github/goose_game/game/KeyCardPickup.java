package io.github.goose_game.game;

public class KeyCardPickup extends Pickup {

    private final Runnable onCollected;

    public KeyCardPickup(float x, float y, float width, float height, Player player, Runnable onCollected) {
        super(x, y, width, height, player, "keycard.png");
        this.onCollected = onCollected;

  }

  @Override
  protected boolean collect() {
        onCollected.run();
        return true;
  }
}