package io.github.goose_game.menu;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import io.github.goose_game.Main;
import io.github.goose_game.game.GameScreen;
import io.github.goose_game.state.GameStateManager;
import io.github.goose_game.utils.DefaultSkin;

public class VictoryPage extends ScreenAdapter {

  private final GameStateManager stateManager;
  private final GameScreen gameWon;
  private String[] leaderboard = new String[11];

  private final Stage stage = new Stage(new ExtendViewport(500, 900));
  private final Skin skin;

  /**
   * Builds the victory page's widgets, layout and intro animations.
   *
   * @param game the game that owns this screen
   * @param stateManager the current instance of {@link GameStateManager}
   * @param gameWon the paused game screen, drawn behind this menu
   */
  public VictoryPage(Main game, GameStateManager stateManager, GameScreen gameWon) {
    this.stateManager = stateManager;
    this.gameWon = gameWon;
    this.skin = DefaultSkin.getSkin();

    String[] playerAchievements = gameWon.checkForAchievements(true);

    int playerScore = gameWon.getPlayerScore();

    // Open Leaderboard.txt file
    readFile(Gdx.files.local("leaderboard.txt"));

    // Retrieve the username entered before starting the game
    String username = stateManager.getPlayerName();

    leaderboard[0] = username;

    Label name = new Label(username, new Label.LabelStyle(skin.getFont("title"), Color.WHITE));

    // Save the player's score under their username
    addScore(username, playerScore, 1);
    writeFile(Gdx.files.local("leaderboard.txt"));

    // Menu title
    Label title = new Label("You won!", new Label.LabelStyle(skin.getFont("title"), Color.GREEN));

    // Reason label
    Label reason =
        new Label(
            "You managed to escape the geese.",
            new Label.LabelStyle(skin.getFont("default"), Color.WHITE));
    reason.setAlignment(Align.center);

    // Score label
    Label score =
        new Label(
            "Final score: " + playerScore,
            new Label.LabelStyle(skin.getFont("default"), Color.WHITE));
    score.setAlignment(Align.center);

    // Display any achievements collected
    Label achievmentLabel =
        new Label(
            "Achievements collected: ", new Label.LabelStyle(skin.getFont("default"), Color.WHITE));

    achievmentLabel.setAlignment(Align.center);

    Label[] achievLabels = new Label[playerAchievements.length];

    for (int i = 0; i < playerAchievements.length; i++) {
      if (playerAchievements[i] != null) {
        Label achievement =
            new Label(
                playerAchievements[i], new Label.LabelStyle(skin.getFont("default"), Color.GOLD));

        achievement.setAlignment(Align.center);
        achievLabels[i] = achievement;
      }
    }

    // Quit to menu button
    TextButton menuQuit = new TextButton("Quit to menu", skin);
    menuQuit.addListener(
        new ChangeListener() {
          @Override
          public void changed(ChangeEvent event, Actor actor) {
            VictoryPage.this.stateManager.mainMenu(VictoryPage.this);
          }
        });

    // Quit to desktop button
    TextButton desktopQuit = new TextButton("Quit to desktop", skin);
    desktopQuit.addListener(
        new ChangeListener() {
          @Override
          public void changed(ChangeEvent event, Actor actor) {
            Gdx.app.exit();
          }
        });

    // Semi-transparent game overlay
    Drawable gameOverlay = skin.newDrawable("white", new Color(0, 0, 0, 0.6f));
    Image gameOverlayImage = new Image(gameOverlay);
    gameOverlayImage.setFillParent(true);
    stage.addActor(gameOverlayImage);

    // Menu layout
    Table table = new Table();

    table.setFillParent(true);
    table.add(title).padBottom(16).row();
    table.add(name).padBottom(16).row();
    table.add(reason).width(240).height(55).padBottom(16).row();
    table.add(score).width(240).height(55).padBottom(40).row();
    table.add(achievmentLabel).width(240).height(20).padBottom(40).row();

    for (Label label : achievLabels) {
      if (label != null) {
        table.add(label).padBottom(8).row();
      }
    }

    table.add(menuQuit).width(240).height(60).padBottom(16).row();
    table.add(desktopQuit).width(240).height(60);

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
    gameWon.render(delta);

    stage.getViewport().apply();
    stage.act(delta);
    stage.draw();
  }

  @Override
  public void resize(int width, int height) {
    stage.getViewport().update(width, height, true);
    gameWon.resize(width, height);
  }

  @Override
  public void dispose() {
    stage.dispose();
    skin.dispose();
  }

  // Reads the leaderboard.txt file to leaderboard array
  private void readFile(FileHandle fileHandle) {
    try {
      String text = fileHandle.readString();
      leaderboard = text.split("\n");
    } catch (Exception e) {
      defaultFile(fileHandle);
      readFile(fileHandle);
    }
  }

  // Writes the leaderboard.txt (will rewrite the whole file to ensure correct formating), used to
  // update player name.
  private void writeFile(FileHandle fileHandle) {
    fileHandle.writeString(leaderboard[0] + "\n", false);
    for (int index = 0; index < leaderboard.length - 1; index++) {
      fileHandle.writeString(leaderboard[index + 1] + "\n", true);
    }
  }

  // Creates a default file
  private void defaultFile(FileHandle fileHandle) {
    fileHandle.writeString("DEFAULT NAME\n", false);
    for (int count = 0; count < 10; count++) {
      fileHandle.writeString("0\n", true);
    }
  }

  // Add score to leaderboard (if high enough)
  private void addScore(String name, int score, int position) {
    if (position > 5) {
      return;
    }

    if (score > Integer.parseInt(leaderboard[position * 2])) {

      addScore(
          leaderboard[position * 2 - 1], Integer.parseInt(leaderboard[position * 2]), position + 1);

      leaderboard[position * 2 - 1] = name;
      leaderboard[position * 2] = Integer.toString(score);

    } else {
      addScore(name, score, position + 1);
    }
  }

  public String getLeaderboardValue(int value) {
    return leaderboard[value];
  }

  public String[] getLeaderboard() {
    return leaderboard;
  }

  public void addScoreTest(String name, int score, int position) {
    addScore(name, score, position);
  }
}
