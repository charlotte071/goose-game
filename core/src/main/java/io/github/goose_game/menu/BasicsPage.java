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
  private final Stage stage = new Stage(new ExtendViewport(640, 480));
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
    title.setFontScale(1.0f);

    // Instructions
    Label[] basicsText = {
      new Label(
          "Objective: Reach 500 points and escape through the bus stop "
              + "located in one of the four corners of the map. "
              + "You have five minutes to escape before time runs out.",
          skin),
      new Label("Movement: Use WASD or the arrow keys to move around campus.", skin),
      new Label(
          "Health: Avoid attacking geese. If your health reaches zero "
              + "you lose the game. Collect hearts to restore health.",
          skin),
      new Label(
          "Inventory: Press the number keys 1-9 or 0 to select an item. "
              + "Left-click to use the selected item. "
              + "Use your mouse to aim the baguette and seeds.",
          skin),
      new Label(
          "Scoring: Earn one point for every second you survive. "
              + "Disperse geese and complete events to gain additional points.",
          skin),
      new Label(
          "Achievements: Complete challenges to earn bonus points. "
              + "Some actions may also result in point deductions.",
          skin),
      new Label("Pause: Press ESC to pause or resume the game.", skin)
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
      table.add(label).width(620).padBottom(6).left().row();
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
