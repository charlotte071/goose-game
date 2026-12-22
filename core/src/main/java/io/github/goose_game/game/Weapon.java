package io.github.goose_game.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import io.github.goose_game.utils.Node;

/**
 * A node responsible for triggering the effects of a baguette swipe.
 */

public class Weapon extends Node {
  private int range;
  private int damage;
  float stateTime = 0;
  Animation<Sprite> animation;
  float attackTime;
  float attackCounter;
  float attackAngle;
  private float knockback;
  private final TextureAtlas atlas;
  private int effectCounter;
  private int swingCount;
  private final Sound whooshSound = Gdx.audio.newSound(Gdx.files.internal("Sounds/whoosh.mp3"));

  private Vector2 dv = new Vector2();

  /**
   * Constructs a new {@code Weapon} instance.
   * 
   * @param x the x position of the baguette.
   * @param y the y position of the baguette.
   * @param width the width of the baguette.
   * @param height the height of the baguette.
   * @param texture texture containing the weapon animation.
   * @param atlas atlas containing the weapon animations.
   * @param range the range of the baguette.
   * @param damage the damage inflicted on the geese by the baguette.
   * @param knockback how far away geese are pushed back.
   * @param attackTime total duration of the attack.
   */

  public Weapon(
      float x,
      float y,
      float width,
      float height,
      Animation<Sprite> texture,
      TextureAtlas atlas,
      int range,
      int damage,
      float knockback,
      int attackTime) {
    this.bounds = new Rectangle(x, y, width, height);
    this.position.set(x, y);
    this.animation = texture;
    this.atlas = atlas;
    this.attackTime = attackTime;
    this.attackCounter = attackTime;
    this.range = range;
    this.damage = damage;
    this.knockback = knockback;
  }

  @Override
  public void draw(Batch batch) {
    for (Node child : children.values()) {
      child.draw(batch);
    }

    //when the baguette is mid swing, decide the next animation to display and update it.
    if (attackCounter != attackTime) {
      int i = (int) (attackCounter / (attackTime / animation.getAnimationDuration()));
      Sprite currentFrame = animation.getKeyFrame(i);
      currentFrame.setPosition(
          position.x - currentFrame.getWidth() / 2, position.y - currentFrame.getHeight() / 2);
      currentFrame.setRotation(MathUtils.radiansToDegrees * attackAngle);
      currentFrame.draw(batch);
      bounds = currentFrame.getBoundingRectangle();
    }
  }

  public void update(float delta) {
    super.update(delta);

    //modify the attack counter based on the attack time.
    if (attackTime > attackCounter) {
      attackCounter += 240 * delta;
    } else if (attackCounter > attackTime) {
      attackCounter = attackTime;
    }

    //moves the weapon with the player.
    Vector2 playerPosition = getParent().position;
    position.set(playerPosition.x + dv.x * 30, playerPosition.y + dv.y * 30);
  }

  public void attack() {
    if (attackTime == attackCounter) {
      swingCount++;
      whooshSound.play(0.7f);
      attackCounter = 0;

      //set the animation ready to play.
      animation.setPlayMode(Animation.PlayMode.NORMAL);
      
      //gets the current mouse position and converts into in-game coordinates.
      Vector3 temp =
          ((Player) getParent())
              .getCamera()
              .unproject(new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0));
      Vector2 mousePosition = new Vector2(temp.x, temp.y);
      Vector2 playerPosition = getParent().position;

      //calculates the attack direction.
      dv = mousePosition.cpy().sub(playerPosition).nor();

      //calculates the attack rotation.
      attackAngle = MathUtils.atan2(dv.y, dv.x) - 1.5f;

      //positions the baguette in the attack direction, still next to the player.
      position.set(playerPosition.x + dv.x * 30, playerPosition.y + dv.y * 30);
      
      //checks which geese are in the swipe zone of the baguette and lowers
      //their health.
      for (Node child :
          ((EnemyManager) getParent().getParent().get_child("enemyManager"))
              .getChildren()
              .values()) {
        if (this.overlaps(child)) {
          if (child instanceof Enemy) {
            Enemy enemy = (Enemy) child;
            enemy.damage(damage);
            effectCounter += 1;
            enemy.addChild(
                "hit_effect_" + effectCounter,
                new Effect(enemy.position.x, enemy.position.y, atlas, "hit_effect", 4, 0.06f));
            enemy.velocity.y = -enemy.velocity.y * knockback;
            enemy.velocity.x = -enemy.velocity.x * knockback;
          }
        }
      }
    }
  }

  public int getSwingCount() {
    return swingCount;
  }

  public void setSwingCount(int value) {
    swingCount = value;
  }

  public void dispose() {
    whooshSound.dispose();
  }
}
