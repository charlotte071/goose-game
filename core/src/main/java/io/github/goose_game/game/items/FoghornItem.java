package io.github.goose_game.game.items;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Sound;
import io.github.goose_game.game.EnemyManager;
import io.github.goose_game.game.Player;

/** An item that pushes away surrounding geese, starts in the players inventory. */

public class FoghornItem extends Item {
  int activationLeft = 5;

  private final Sound airHornSound = Gdx.audio.newSound(Gdx.files.internal("Sounds/airhorn.mp3"));

  public FoghornItem(
      String nameOfItem, String filePath, boolean in_Inventory, boolean pickup_Item) {
    super(nameOfItem, filePath, in_Inventory, pickup_Item);
  }

  @Override
  public void use(Player player) {
    if (activationLeft > 0) {
      EnemyManager manager = (EnemyManager) player.getParent().get_child("enemyManager");
      
      //checks there are geese in range to flee

      if (manager.foghornFlee()) { 
        airHornSound.play(0.9f);
        activationLeft--;
      }
    }
    if (activationLeft == 0) {
      inInventory = false;
    }
  }

  public void dispose() {
    airHornSound.dispose();
  }

  public int getActivationLeft() {
    return activationLeft;
  }
}
