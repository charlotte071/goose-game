package io.github.goose_game.game;

public class BoatItemPickup extends Pickup {

    public BoatItemPickup(float x, float y, float width, float height, Player player) {
        super(x, y, width, height, player, "Boat.png");

  }

  @Override
  protected boolean collect() {
        return true;
  }
}
