package io.github.goose_game.game.items;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;

import io.github.goose_game.game.Player;

public abstract class Item {
    String name;
    TextureRegionDrawable icon;
    Sprite mapIcon;
    boolean inInventory;
    boolean pickupItem;
    boolean hasBeenCollected;

    protected Item(String nameOfItem, String filePath, boolean in_Inventory, boolean pickup_Item){
        name = nameOfItem;
        icon = new TextureRegionDrawable(new TextureRegion(new Texture(Gdx.files.internal(filePath))));
        mapIcon = new Sprite(new Texture(Gdx.files.internal(filePath)));
        inInventory = in_Inventory;
        pickupItem = pickup_Item;
        hasBeenCollected = false;
    }

    public boolean getInventoryState(){
        return inInventory;
    }

    public void setInventoryState(){
        inInventory = false;
    }

    public TextureRegionDrawable getIcon(){
        return icon;
    }

    public abstract void use(Player player);

    public void collect(Player player){
        inInventory = true;
        hasBeenCollected = true;
    };


}
