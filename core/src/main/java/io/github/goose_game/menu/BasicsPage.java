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
 * Screen describing the basic controls/aims of the game while the game is in {@link
 * GameState#BASICS}.
 */
public class BasicsPage extends ScreenAdapter {

  private final GameStateManager stateManager;
  private final Stage stage = new Stage(new ExtendViewport(640, 360));
  private final Skin skin;

  /**
   * Builds the Basics page's layout.
   *
   * @param game the game that owns this screen, used to return to the main menu
   * @param stateManager the manager that controls which buttons lead to which screens.
   */
  public BasicsPage(Main game, GameStateManager stateManager) {
    this.stateManager = stateManager;
    this.skin = DefaultSkin.getSkin();

    // Page title
    Label title = new Label("Basics", new Label.LabelStyle(skin.getFont("title"), Color.WHITE));
    title.setFontScale(2.0f);

    // Instructions
    Label[] basicsText = {
      new Label(
          "Movement: To move the character you can " + "either use WASD or Arrow Keys.", skin),
      new Label(
          "Items: You begin with 5 items, and can obtain more "
              + "items by dispersing geese with the baguette item. "
              + "To select an item press its corresponding number. "
              + "To use the currently selected item left click on the keypad.",
          skin),
      new Label(
          "Winning: To win the game, first a score of 500 must be obtained. "
              + "Once this score is surpassed, the escape bus stop must be found. "
              + "This is located in one of the 4 corners of the map.",
          skin),
      new Label(
          "Points: Points can be obtained through dispersing "
              + "geese with the baguette, and completing/interacting "
              + "with events.",
          skin),
      new Label("Pause: To pause the game press ESC.", skin)
    };

    // Back button
    TextButton back = new TextButton("Back", skin);
    back.addListener(
        new ChangeListener() {
          @Override
          public void changed(ChangeEvent event, Actor actor) {
            // rewrites the leaderboard.txt to account for any player name changes.
            BasicsPage.this.stateManager.howToPlay(BasicsPage.this);
          }
        });

    // creating the layout of the labels and buttons.
    Table table = new Table();

    table.setFillParent(true);
    table.add(title).padBottom(5).row();

    for (Label label : basicsText) {
      label.setWrap(true);
      label.setAlignment(Align.left);
      table.add(label).width(600).padBottom(10).left().row();
    }

    table.add(back).width(240).height(60).padTop(20).padBottom(16).row();

    stage.addActor(table);

    // Animations
    table.getColor().a = 0f;
    table.addAction(Actions.fadeIn(0.5f));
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
