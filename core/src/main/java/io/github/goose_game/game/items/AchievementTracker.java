package io.github.goose_game.game.items;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.EnumSet;

/** Tracks achievements and their associated points during a game. */
public final class AchievementTracker {

  // All available achievements and their associated scores
  private enum Award {
    EVENTS("All hidden events", 100),
    ITEMS("All extra items", 10),
    SWINGS("Over 35 baguette swings", -20),
    GEESE("Over 50 geese dispersed", 70),
    FAST("Escaped in under 2 minutes", 200),
    SLOW("Escaped after 4 minutes", -100);

    final int points;
    final String message;

    Award(String name, int points) {
      this.points = points;
      this.message = name + " " + (points > 0 ? "+" : "") + points;
    }
  }

  // Stores achievements already awarded
  private final EnumSet<Award> earned = EnumSet.noneOf(Award.class);

  // Stores achievement messages waiting to appear on screen
  private final ArrayDeque<String> pending = new ArrayDeque<>();

  // Stores all achievements for the end game screen
  private final ArrayList<String> history = new ArrayList<>();

  private boolean finished;

  // Awards an achievement only once per game
  private int award(Award award) {
    if (!earned.add(award)) {
      return 0;
    }

    history.add(award.message);
    pending.addLast(award.message);

    return award.points;
  }

  // Checks achievement conditions during gameplay
  public int update(int events, int items, int swings, int geese) {
    if (finished) {
      return 0;
    }

    int change = 0;

    if (events >= 5) {
      change += award(Award.EVENTS);
    }

    if (items >= 5) {
      change += award(Award.ITEMS);
    }

    if (swings > 35) {
      change += award(Award.SWINGS);
    }

    if (geese > 50) {
      change += award(Award.GEESE);
    }

    return change;
  }

  // Checks time-based achievements when the game ends
  public int finish(boolean won, float secondsPlayed) {
    if (finished) {
      return 0;
    }

    finished = true;

    if (won && secondsPlayed < 120f) {
      return award(Award.FAST);
    }

    if (won && secondsPlayed > 240f) {
      return award(Award.SLOW);
    }

    return 0;
  }

  // Returns the next achievement popup message
  public String nextMessage() {
    return pending.pollFirst();
  }

  // Returns all achievements earned during the game
  public String[] messages() {
    return history.toArray(new String[0]);
  }
}
