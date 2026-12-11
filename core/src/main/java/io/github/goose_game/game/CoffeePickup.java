package io.github.goose_game.game;

/** A speed boost item, dropped by fleeing geese. */
public class CoffeePickup extends Pickup {

  /**
   * Constructs a new {@code CoffeePickup} instance.
   *
   * @param x the item's x position
   * @param y the item's y position
   * @param width the width of the item
   * @param height the height of the item
   * @param player the player that can pick the item up
   */
  public CoffeePickup(float x, float y, float width, float height, Player player) {
    super(x, y, width, height, player, "coffee.png");
  }

  @Override
  protected boolean collect() {
    return player.coffeeItem();
  }
}
