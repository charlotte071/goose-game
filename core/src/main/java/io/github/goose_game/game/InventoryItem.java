package io.github.goose_game.game;

import java.util.Objects;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

//Create a child class of InventoryItem for each item
public abstract class InventoryItem {
  private final String name;
  private final TextureRegion icon;
  public boolean singleUse;

  protected InventoryItem(String name, String filePath, boolean singleUse) {
    this.name = Objects.requireNonNull(name);
    this.icon = new TextureRegion(new Texture(Gdx.files.internal(filePath)));
    this.singleUse = singleUse;
  }

  public String getName() {
    return name;
  }

  public TextureRegion getIcon() {
    return icon;
  }

  public abstract boolean use(Player player);
  //In each child class this will have the action for each different item in
}





