package io.github.goose_game;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import io.github.goose_game.game.Inventory;
import io.github.goose_game.game.Player;
import io.github.goose_game.game.Weapon;
import io.github.goose_game.game.items.BreadItem;
import io.github.goose_game.game.items.Item;

public class InventoryTests extends HeadlessGdxTest{

    //Checks if the first 5 items in the inventory are in it, and the others currently are
  @Test
  public void startingInventory(){
    Item[] testInventory = new Inventory().getPlayerInventory();
    
    for (int i = 0; i < 5; i++) {
        assertTrue(testInventory[i].getInventoryState());
    }

    for (int y = 5; y < 10; y++) {
        assertFalse(testInventory[y].getInventoryState());
    }
  }

  @Test
  public void baguetteTest(){
    Player player = mock(Player.class);
    Weapon weapon = mock(Weapon.class);
    when(player.get_child("weapon_test")).thenReturn(weapon);

    BreadItem bread = new BreadItem("bread", "Bread.png", true, false);

    bread.use(player);

    //Checks the correct method is called
    verify(weapon).attack();    
  }

}
