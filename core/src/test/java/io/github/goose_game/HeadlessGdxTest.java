package io.github.goose_game;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.backends.headless.HeadlessApplication;
import com.badlogic.gdx.backends.headless.HeadlessApplicationConfiguration;
import org.junit.jupiter.api.BeforeAll;

public abstract class HeadlessGdxTest {
  private static HeadlessApplication application;

  @BeforeAll
  protected static synchronized void startHeadlessGdx() {
    if (application == null) {
      application =
          new HeadlessApplication(
              new ApplicationAdapter() {}, new HeadlessApplicationConfiguration());
    }
  }
}
