package io.github.goose_game.game;

public abstract class Achievment {
  String achivementName;
  int points;
  boolean playerCollected;
  ;

  public Achievment(String achievementName, int points) {
    this.achivementName = achievementName;
    this.points = points;
    this.playerCollected = false;
  }

  public int getPoints() {
    return points;
  }

  abstract boolean checkForCompletion();
}
