package io.github.goose_game.game;

public abstract class Achievement {
  String achievementName;
  int points;
  boolean playerCollected;
  ;

  public Achievement(String achievementName, int points) {
    this.achievementName = achievementName;
    this.points = points;
    this.playerCollected = false;
  }

  public int getPoints() {
    return points;
  }

  abstract boolean checkForCompletion();
}
