package io.github.goose_game.menu;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import io.github.goose_game.Main;
import io.github.goose_game.state.GameState;
import io.github.goose_game.state.GameStateManager;
import io.github.goose_game.utils.DefaultSkin;

/**
 * Screen listing the different items and how they work while the game is in {@link
 * GameState#ITEMS}.
 */
public class ItemsPage extends ScreenAdapter {

  private final GameStateManager stateManager;
  private final Stage stage = new Stage(new ExtendViewport(680, 480));
  private final Skin skin;

  /**
   * Builds the Items page's layout.
   *
   * @param game the game that owns this screen, used to return to the main menu.
   * @param stateManager the manager that controls which buttons lead to which screens.
   */
  public ItemsPage(Main game, GameStateManager stateManager) {
    this.stateManager = stateManager;
    this.skin = DefaultSkin.getSkin();

    // Page title
    Label title = new Label("Items", new Label.LabelStyle(skin.getFont("title"), Color.WHITE));
    title.setFontScale(1.0f);

 // Items instructions
Label[] itemsText = {
    new Label(
        "Baguette: This item can be used to disperse geese. "
            + "When a goose is dispersed with a baguette, there is a chance "
            + "of obtaining a new item. Swinging the baguette more than "
            + "35 times will result in a 20-point penalty.",
        skin),

    new Label(
        "Seeds: When seeds are thrown, surrounding geese "
            + "will leave the player to eat them.",
        skin),

    new Label(
        "Foghorn: This item scares surrounding geese away from the player.",
        skin),

    new Label(
        "Teleport: This item teleports the player to a random "
            + "location on the map.",
        skin),

    new Label(
        "Force Field: This item protects the player from "
            + "damage for five seconds.",
        skin),

    new Label(
        "Freeze Ray: This item freezes the movement of geese for two seconds.",
        skin),

    new Label(
        "Boat: This item allows the player to cross one body of water.",
        skin),

    new Label(
        "Keycard: This item allows the player to enter one building.",
        skin),

    new Label(
        "Coffee: This item doubles the player's movement speed "
            + "for ten seconds.",
        skin),

    new Label(
        "Key: This item can only be used when the player "
            + "is standing on the red key stand. "
            + "Using the key rewards the player with a random item.",
        skin),

    new Label(
        "Walk over dropped hearts to restore health and seeds to replenish your supply.",
        skin)
};


    // Back button
    TextButton back = new TextButton("Back", skin);
    back.addListener(
        new ChangeListener() {
          @Override
          public void changed(ChangeEvent event, Actor actor) {
            // rewrites the leaderboard.txt to account for any player name changes.
            ItemsPage.this.stateManager.howToPlay(ItemsPage.this);
          }
        });

    // Page layout
    Table table = new Table();

    table.setFillParent(true);
    table.add(title).padBottom(5).row();

for (Label label : itemsText) {
    label.setWrap(true);
    label.setAlignment(Align.left);
    table.add(label).width(620).padBottom(6).left().row();
}

    table.add(back).width(240).height(52).padTop(10).row();

    stage.addActor(table);

    // Animations
    table.getColor().a = 0f;
    table.addAction(Actions.fadeIn(0.5f)); // fade the menu in
  }

  @Override
  public void show() {
    Gdx.input.setInputProcessor(stage);
  }

  @Override
  public void hide() {
    Gdx.input.setInputProcessor(null);
  }

  @Override
  public void render(float delta) {
    ScreenUtils.clear(0, 0, 0, 1);

    stage.getViewport().apply();
    stage.act(delta);
    stage.draw();
  }

  @Override
  public void resize(int width, int height) {
    stage.getViewport().update(width, height, true);
  }

  @Override
  public void dispose() {
    stage.dispose();
    skin.dispose();
  }
}
