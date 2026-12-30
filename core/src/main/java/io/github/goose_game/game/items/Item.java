package io.github.goose_game.game.items;

import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import io.github.goose_game.game.Player;

/** A blueprint for an item that the player can use to gain an advantage. */
public abstract class Item {
  String name;
  String filePath;
  TextureRegionDrawable icon;
  Sprite mapIcon;
  boolean inInventory;
  boolean pickupItem;
  boolean hasBeenCollected;

  /**
   * Constructs a new {@code Item} instance.
   *
   * @param nameOfItem the name of the item.
   * @param filePath a path to the items image.
   * @param in_Inventory whether the item is currently in the players inventory.
   * @param pickup_Item whether the item has been picked up.
   */
  protected Item(String nameOfItem, String filePath, boolean in_Inventory, boolean pickup_Item) {
    this.name = nameOfItem;
    this.filePath = filePath;
    this.inInventory = in_Inventory;
    this.pickupItem = pickup_Item;
    this.hasBeenCollected = false;
  }

  public boolean getInventoryState() {
    return inInventory;
  }
  
  public boolean wasCollected() {
    return hasBeenCollected;
}

  public void setInventoryState() {
    inInventory = false;
  }

  public String getFilePath() {
    return filePath;
  }

  /**
   * An abstract function that details what should happen for each item when the player uses it.
   *
   * @param player the player object that has used the item.
   */
  public abstract void use(Player player);

  public void collect(Player player) {
    inInventory = true;
    hasBeenCollected = true;
  }
  ;
}
