package io.github.goose_game.game.items;

import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import io.github.goose_game.game.Player;

public abstract class Item {
  String name;
  String filePath;
  TextureRegionDrawable icon;
  Sprite mapIcon;
  boolean inInventory;
  boolean pickupItem;
  boolean hasBeenCollected;

  protected Item(String nameOfItem, String filePath, boolean in_Inventory, boolean pickup_Item) {
    this.name = nameOfItem;
    this.filePath = filePath;
    // this.icon = new TextureRegionDrawable(new TextureRegion(new
    // Texture(Gdx.files.internal(filePath))));
    // this.mapIcon = new Sprite(new Texture(Gdx.files.internal(filePath)));
    this.inInventory = in_Inventory;
    this.pickupItem = pickup_Item;
    this.hasBeenCollected = false;
  }

  public boolean getInventoryState() {
    return inInventory;
  }

  public void setInventoryState() {
    inInventory = false;
  }

  public String getFilePath() {
    return filePath;
  }

  public abstract void use(Player player);

  public void collect(Player player) {
    inInventory = true;
    hasBeenCollected = true;
  }
  ;
}
