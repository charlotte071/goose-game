package io.github.goose_game.menu;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import com.badlogic.gdx.utils.viewport.FillViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import io.github.goose_game.Main;
import io.github.goose_game.state.GameStateManager;
import io.github.goose_game.utils.DefaultSkin;

/**
 * The main How To Play screen. This screen displays the option to select one of the three
 * instruction options: basics, events, items.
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
   * Builds the how to play page's layout.
   *
   * @param game the game that owns this screen.
   * @param stateManager the manager that controls the game.
   */
  public HowToPlayPage(Main game, GameStateManager stateManager) {
    this.stateManager = stateManager;
    this.skin = DefaultSkin.getSkin();
    this.batch = game.getBatch();

    this.backgroundMusic = Gdx.audio.newMusic(Gdx.files.internal("music/GOOSE MAIN MENU.mp3"));
    backgroundMusic.setLooping(true);
    backgroundMusic.play();

    // Page title
    Label title = getTitle();

    // Basics button
    TextButton basics = getBasics();

    // Items button
    TextButton items = getItems();

    // Events button
    TextButton events = getEvents();

    // Back button
    TextButton back = getBackButton();

    // Page layout
    Table table = new Table();

    table.setFillParent(true);
    table.add(title).padBottom(25).row();
    table.add(basics).width(240).height(60).padBottom(8).row();
    table.add(items).width(240).height(60).padBottom(12).row();
    table.add(events).width(240).height(60).padBottom(12).row();

TextButton achievements = new TextButton("Achievements", skin);
Table details = buildAchievements(table);
achievements.addListener(
    new ChangeListener() {
        @Override
        public void changed(ChangeEvent event, Actor actor) {
            table.setVisible(false);
            details.setVisible(true);
        }
    });
table.add(achievements).width(240).height(60).padBottom(12).row();
table.add(back).width(240).height(60);

stage.addActor(details);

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

private Table buildAchievements(Table menu) {

    Table details = new Table();

    details.setFillParent(true);
    details.setVisible(false);


    details.setBackground(
        skin.newDrawable("white", new Color(0, 0, 0, 0.82f))
    );


    Label heading = new Label(
        "Achievements",
        new Label.LabelStyle(skin.getFont("title"), Color.WHITE)
    );

    details.add(heading).colspan(2).padBottom(18).row();

    details.add(
        new Label("Each achievement can be earned once per game.", skin)
    ).colspan(2).padBottom(16).row();

    // Positive 
    addRule(details, "+100", "Encounter all five hidden events.");

    addRule(details, "+10", "Collect all five different extra items.");

    addRule(details, "+70", "Disperse more than 50 geese.");

    addRule(details, "+200", "Escape in under two minutes.");

    // Negative 
    addRule(details, "-20", "Swing the baguette more than 35 times.");

    addRule(details, "-100", "Take more than four minutes to escape.");

  
    Label tip = new Label(
        "Choose your strategy carefully! The large goose arrives "
            + "after two minutes and thirty seconds, so you cannot "
            + "earn both the all-events and fast-escape bonuses "
            + "in the same game.",
        skin
    );

    tip.setWrap(true);

    details.add(tip)
        .colspan(2)
        .width(490)
        .padTop(10)
        .padBottom(18)
        .row();

    TextButton back = new TextButton("Back", skin);

    back.addListener(
        new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                details.setVisible(false);
                menu.setVisible(true);
            }
        });

    details.add(back).colspan(2).width(240).height(52);

    return details;
}


private void addRule(Table table, String points, String description) {

    Label value = new Label(points, skin);

    // Positive achievements are gold, penalties are red
    if (points.startsWith("+")) {
        value.setColor(Color.GOLD);
    } else {
        value.setColor(Color.SALMON);
    }

    table.add(value)
        .width(60)
        .left()
        .padBottom(10);

    table.add(new Label(description, skin))
        .width(430)
        .left()
        .padBottom(10)
        .row();
}

  private Label getTitle() {
    return new Label("How To Play", new Label.LabelStyle(skin.getFont("title"), Color.WHITE));
  }

  private TextButton getBackButton() {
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
