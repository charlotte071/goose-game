package io.github.goose_game.menu;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import io.github.goose_game.Main;
import io.github.goose_game.state.GameStateManager;
import io.github.goose_game.utils.DefaultSkin;

/** Screen listing the leaderboard. */
public class LeaderboardPage extends ScreenAdapter {

  private final GameStateManager stateManager;
  private final Stage stage = new Stage(new ExtendViewport(640, 360));
  private final Skin skin;
  private TextField playerName;
  private String[] leaderboard = new String[11];

  /**
   * Builds the Leaderboard page's widgets, layout and intro animation.
   *
   * @param game the game that owns this screen, used to return to the main menu
   */
  public LeaderboardPage(Main game, GameStateManager stateManager) {
    this.stateManager = stateManager;
    this.skin = DefaultSkin.getSkin();

    readFile(Gdx.files.local("leaderboard.txt"));

    // Page title
    Label title =
        new Label("Leaderboard", new Label.LabelStyle(skin.getFont("title"), Color.WHITE));

    // Player Name
    playerName = new TextField(leaderboard[0], skin);
    // playerName.setMessageText(playerName.getMessageText());
    playerName.setAlignment(Align.center);

    // Change style of the text box depending on whether or not the mouse is hovering over the top
    TextField.TextFieldStyle normalStyle = skin.get("default", TextField.TextFieldStyle.class);
    TextField.TextFieldStyle hoverStyle = skin.get("hover", TextField.TextFieldStyle.class);

    playerName.addListener(
        new InputListener() {
          @Override
          public void enter(InputEvent event, float x, float y, int pointer, Actor fromActor) {
            if (pointer == -1) {
              playerName.setStyle(hoverStyle);
            }
          }

          @Override
          public void exit(InputEvent event, float x, float y, int pointer, Actor toActor) {
            if (pointer == -1) {
              playerName.setStyle(normalStyle);
            }
          }
        });

    // leaderboard
    Label[] leaderboardText = {
      new Label(
          leaderboard[1]
              + " "
              + leaderboard[2]
              + "\n"
              + leaderboard[3]
              + " "
              + leaderboard[4]
              + "\n"
              + leaderboard[5]
              + " "
              + leaderboard[6]
              + "\n"
              + leaderboard[7]
              + " "
              + leaderboard[8]
              + "\n"
              + leaderboard[9]
              + " "
              + leaderboard[10],
          skin)
    };

    // Back button
    TextButton back = new TextButton("Back", skin);
    back.addListener(
        new ChangeListener() {
          @Override
          public void changed(ChangeEvent event, Actor actor) {
            // rewrites the leaderboard.txt to account for any player name changes.
            writeFile(Gdx.files.local("leaderboard.txt"));
            LeaderboardPage.this.stateManager.mainMenu(LeaderboardPage.this);
          }
        });

    // Menu layout
    Table table = new Table();

    table.setFillParent(true);
    table.add(title).padBottom(16).row();
    table.add(playerName).width(240).height(30).padBottom(64).row();

    for (Label label : leaderboardText) {
      label.setWrap(true);
      label.setAlignment(Align.center);
      table.add(label).width(500).height(30).padBottom(64).row();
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
    fileHandle.writeString(playerName.getText() + "\n", false);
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
}
