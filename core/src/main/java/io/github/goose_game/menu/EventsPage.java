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

/** Screen with instructions for each event while 
 * the game is in {@link GameState#EVENTS}. */

public class EventsPage extends ScreenAdapter {

  private final GameStateManager stateManager;
  private final Stage stage = new Stage(new ExtendViewport(640, 360));
  private final Skin skin;

  /**
   * Builds the Events page's layout.
   *
   * @param game the game that owns this screen, used to return to the main menu.
   * @param stateManager the manager that controls which buttons lead to which screens.
   */
  public EventsPage(Main game, GameStateManager stateManager) {
    this.stateManager = stateManager;
    this.skin = DefaultSkin.getSkin();

    // Page title
    Label title = new Label("Events", new Label.LabelStyle(skin.getFont("title"), Color.WHITE));
    title.setFontScale(2.0f);

    // Instructions for the events
    Label[] eventsText = {
      new Label(
          "Popcorn Stand: When within distance of the popcorn stand "
              + "You must disperse a swarm of angry geese to protect "
              + "the stand.",
          skin),
      new Label(
          "Key Stand: Once obtaining a key item, you can exchange this key "
              + "for an item at the key stand.",
          skin),
      new Label(
          "Large Goose: After surviving half the time of the game, "
              + "a large goose will spawn in to try and help its fellow geese.",
          skin),
      new Label(
          "Golden Goose: At a random point in the map a golden goose "
              + "will spawn in and help flee some geese",
          skin),
      new Label(
          "Once obtaining a keycard you may enter a building, "
              + "but use this at your own risk as there may be an "
              + "ongoing lecture you can't skip.",
          skin)
    };

    // Back button
    TextButton back = new TextButton("Back", skin);
    back.addListener(
        new ChangeListener() {
          @Override
          public void changed(ChangeEvent event, Actor actor) {
            // rewrites the leaderboard.txt to account for any player name changes.
            EventsPage.this.stateManager.howToPlay(EventsPage.this);
          }
        });

    // Page layout
    Table table = new Table();

    table.setFillParent(true);
    table.add(title).padBottom(5).row();

    for (Label label : eventsText) {
      label.setWrap(true);
      label.setAlignment(Align.left);
      table.add(label).width(600).padBottom(10).left().row();
    }

    table.add(back).width(240).height(60).padTop(20).padBottom(16).row();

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
