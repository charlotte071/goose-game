package io.github.goose_game.menu;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Dialog;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import com.badlogic.gdx.utils.viewport.FillViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import io.github.goose_game.Main;
import io.github.goose_game.state.GameStateManager;
import io.github.goose_game.utils.DefaultSkin;

/**
 * The game's main menu screen.
 *
 * <p>Shows the title, a {@code Play}, {@code Credits} and {@code Quit} button over an animated
 * parallax {@link MenuBackground}. The background and the UI each use their own {@link Viewport},
 * so that the background fills the window, while the buttons scale uniformly.
 *
 * <p>This screen owns native resources (the stage, skin and background), so {@link #dispose()} must
 * be called when navigating away from it. The shared {@link Batch} belongs to {@link Main} and is
 * not disposed here.
 */
public class HowToPlayPage extends ScreenAdapter {

  private final GameStateManager stateManager;
  private final Music backgroundMusic;

  private final Stage stage = new Stage(new ExtendViewport(640, 480));
  private final Skin skin;

  private final MenuBackground background = new MenuBackground();
  private final Viewport bgViewport = new FillViewport(320, 180);
  private final Batch batch;

  /**
   * Builds the menu's widgets, layout and intro animations.
   *
   * <p>The game instance is used to switch screens from the buttons and to obtain the shared batch
   * used to draw the background. Must be called after libGDX has started, as it loads textures.
   *
   * @param game the game that owns this screen
   */
  public HowToPlayPage(Main game, GameStateManager stateManager) {
    this.stateManager = stateManager;
    this.skin = DefaultSkin.getSkin();
    this.batch = game.getBatch();

    this.backgroundMusic = Gdx.audio.newMusic(Gdx.files.internal("music/GOOSE MAIN MENU.mp3"));
    backgroundMusic.setLooping(true);
    backgroundMusic.play();

    // Game title
    Label title = getTitle();

    // How to Play button
    TextButton basics = getBasics();

    // Leaderboard button
    TextButton items = getItems();

    // Credits button
    TextButton events = getEvents();

    // Quit button
    TextButton back = getBackButton();

    // Menu layout
    Table table = new Table();

    table.setFillParent(true);
    table.add(title).padBottom(25).row();
    table.add(basics).width(240).height(60).padBottom(8).row();
    table.add(items).width(240).height(60).padBottom(12).row();
    table.add(events).width(240).height(60).padBottom(12).row();
    table.add(back).width(240).height(60);

    stage.addActor(table);

    // Animations
    table.getColor().a = 0f;
    table.addAction(Actions.fadeIn(0.5f)); // fade the menu in

    title.addAction(
        Actions.forever(
            Actions.sequence( // gentle bobbing title
                Actions.moveBy(0, 6, 1.5f, Interpolation.sine),
                Actions.moveBy(0, -6, 1.5f, Interpolation.sine))));
  }

  private Label getTitle() {
    return new Label("How To Play", new Label.LabelStyle(skin.getFont("title"), Color.WHITE));
  }


  private TextButton getBackButton(){
    TextButton back = new TextButton("Back", skin);
    back.addListener(
        new ChangeListener() {
          @Override
          public void changed(ChangeEvent event, Actor actor) {
            // rewrites the leaderboard.txt to account for any player name changes.
            stateManager.mainMenu(HowToPlayPage.this);
          }
        });
    return back;
  }

  private TextButton getBasics() {
    TextButton basics = new TextButton("Basics", skin);
    basics.addListener(
        new ChangeListener() {
          @Override
          public void changed(ChangeEvent event, Actor actor) {
            stateManager.basics(HowToPlayPage.this);
          }
        });
    return basics;
  }

  private TextButton getItems() {
    TextButton items = new TextButton("Items", skin);
    items.addListener(
        new ChangeListener() {
          @Override
          public void changed(ChangeEvent event, Actor actor) {
            stateManager.items(HowToPlayPage.this);
          }
        });
    return items;
  }

  private TextButton getEvents() {
    TextButton events = new TextButton("Events", skin);
    events.addListener(
        new ChangeListener() {
          @Override
          public void changed(ChangeEvent event, Actor actor) {
            stateManager.events(HowToPlayPage.this);
          }
        });
    return events;
  }

  @Override
  public void show() {
    Gdx.input.setInputProcessor(stage);
  }

  @Override
  public void hide() {
    backgroundMusic.stop();
    Gdx.input.setInputProcessor(null);
  }

  @Override
  public void render(float delta) {
    ScreenUtils.clear(0, 0, 0, 1);

    background.update(delta);
    bgViewport.apply();
    batch.setProjectionMatrix(bgViewport.getCamera().combined);
    batch.begin();
    background.draw(batch);
    batch.end();

    stage.getViewport().apply();
    stage.act(delta);
    stage.draw();
  }

  @Override
  public void resize(int width, int height) {
    bgViewport.update(width, height, true);
    stage.getViewport().update(width, height, true);
  }

  @Override
  public void dispose() {
    background.dispose();
    stage.dispose();
    skin.dispose();
    backgroundMusic.dispose();
  }
}
