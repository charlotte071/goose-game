package io.github.goose_game;

import org.junit.jupiter.api.BeforeAll;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.backends.headless.HeadlessApplication;
import com.badlogic.gdx.backends.headless.HeadlessApplicationConfiguration;

public abstract class HeadlessGdxTest {
  private static HeadlessApplication application;

  @BeforeAll
  protected static synchronized void startHeadlessGdx() {
    if (application == null) {
      application =
          new HeadlessApplication(
              new ApplicationAdapter() {},
              new HeadlessApplicationConfiguration());
    }
  }
}