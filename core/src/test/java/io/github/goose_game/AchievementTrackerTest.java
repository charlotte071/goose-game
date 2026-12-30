package io.github.goose_game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import io.github.goose_game.game.items.AchievementTracker;
import org.junit.jupiter.api.Test;

class AchievementTrackerTest {
  @Test
  // Five events award 100 points exactly once
  void fiveEventsAwardOneHundredOnce() {
    AchievementTracker tracker = new AchievementTracker();
    assertEquals(0, tracker.update(4, 0, 0, 0));
    assertEquals(100, tracker.update(5, 0, 0, 0));
    assertEquals(0, tracker.update(5, 0, 0, 0));
    assertEquals("All hidden events +100", tracker.nextMessage());
    assertNull(tracker.nextMessage());
  }

  @Test
  // Collecting all five extra items awards 10 points
  void fiveExtraItemsAwardTenOnce() {
    AchievementTracker tracker = new AchievementTracker();
    assertEquals(0, tracker.update(0, 4, 0, 0));
    assertEquals(10, tracker.update(0, 5, 0, 0));
    assertEquals(0, tracker.update(0, 5, 0, 0));
  }

  @Test
  // Dispersing 51 geese awards 70 points
  void gooseBonusStartsAtFiftyOne() {
    AchievementTracker tracker = new AchievementTracker();
    assertEquals(0, tracker.update(0, 0, 0, 50));
    assertEquals(70, tracker.update(0, 0, 0, 51));
    assertEquals(0, tracker.update(0, 0, 0, 52));
  }

  @Test
  // Swinging the baguette 36 times deducts 20 points
  void swingPenaltyStartsAtThirtySix() {
    AchievementTracker tracker = new AchievementTracker();
    assertEquals(0, tracker.update(0, 0, 35, 0));
    assertEquals(-20, tracker.update(0, 0, 36, 0));
    assertEquals(0, tracker.update(0, 0, 37, 0));
  }

  @Test
  // Escaping before 120 seconds awards 200 points
  void fastWinMustBeBeforeTwoMinutes() {
    assertEquals(200, new AchievementTracker().finish(true, 119.99f));
    assertEquals(0, new AchievementTracker().finish(true, 120f));
    assertEquals(0, new AchievementTracker().finish(true, 120.01f));
  }

  @Test
  // Escaping after 240 seconds deducts 100 points
  void slowPenaltyOnlyAfterFourMinutes() {
    assertEquals(0, new AchievementTracker().finish(true, 239.99f));
    assertEquals(0, new AchievementTracker().finish(true, 240f));
    assertEquals(-100, new AchievementTracker().finish(true, 240.01f));
  }

  @Test
  // Losing does not apply time-based achievements
  void losingDoesNotApplyTimeAdjustments() {
    assertEquals(0, new AchievementTracker().finish(false, 10f));
    assertEquals(0, new AchievementTracker().finish(false, 300f));
  }

  @Test
  // If multiple achievements are earned at once, they are queued in the order they were earned
  void simultaneousAwardsQueueBothMessages() {
    AchievementTracker tracker = new AchievementTracker();
    assertEquals(80, tracker.update(0, 5, 0, 51));
    assertEquals("All extra items +10", tracker.nextMessage());
    assertEquals("Over 50 geese dispersed +70", tracker.nextMessage());
    assertNull(tracker.nextMessage());
    assertEquals(2, tracker.messages().length);
  }

  @Test
  // Calculating the final score twice cannot duplicate bonuses
  void finalisingTwiceCannotRepeatABonus() {
    AchievementTracker tracker = new AchievementTracker();
    assertEquals(200, tracker.finish(true, 110f));
    assertEquals(0, tracker.finish(true, 110f));
    assertEquals(0, tracker.update(5, 5, 36, 51));
    assertEquals(1, tracker.messages().length);
  }

  @Test
  // Starting a new achievement tracker resets previous achievements
  void newRoundHasNoPreviousAwards() {
    AchievementTracker first = new AchievementTracker();
    assertEquals(10, first.update(0, 5, 0, 0));
    AchievementTracker next = new AchievementTracker();
    assertEquals(0, next.messages().length);
    assertEquals(10, next.update(0, 5, 0, 0));
  }
}
