package io.github.goose_game.utils;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class Node {
  protected Rectangle bounds;
  protected Sprite texture;
  public Vector2 position = new Vector2();
  public int zIndex = 0;
  private Node parent = null;
  protected Map<String, Node> children = new HashMap<>();
  public String key = "";

  public Node(float x, float y, float width, float height) {
    this.bounds = new Rectangle(x, y, width, height);
    this.position.set(x, y);
    this.texture = null;
  }

  public Node(float x, float y, float width, float height, Sprite texture) {
    this.bounds = new Rectangle(x, y, width, height);
    this.position.set(x, y);
    this.texture = texture;
  }

  public Node() {
    this.bounds = new Rectangle(0, 0, 0, 0);
    this.position.set(0, 0);
    this.texture = null;
  }

  public void draw(Batch batch) {
    for (Node child : children.values()) {
      child.draw(batch);
    }
    if (texture == null) return;

    texture.setPosition(position.x - texture.getWidth() / 2, position.y - texture.getHeight() / 2);
    texture.draw(batch);
  }

  public void drawDebugBounds(ShapeRenderer shapeRenderer) {
    if (bounds.width > 0 && bounds.height > 0) {
      shapeRenderer.rect(bounds.x, bounds.y, bounds.width, bounds.height);
    }
    for (Node child : children.values()) {
      child.drawDebugBounds(shapeRenderer);
    }
  }

  public void update(float delta) {
    bounds.setCenter(position.x, position.y);
    for (Node child : new ArrayList<>(children.values())) {
      child.update(delta);
    }
  }

  public Node getParent() {
    return parent;
  }

  public boolean overlaps(Node node) {
    if (node == null) return false;
    return this.bounds.overlaps(node.bounds);
  }

  /**
   * Adds a child and marks this node as its parent.
   *
   * @param id the id with which to refer to the child
   * @param entity the node to add to this node
   */
  public void addChild(String id, Node entity) {
    entity.parent = this;
    entity.key = id;
    children.put(id, entity);
  }

  public Node get_child(String id) {
    return children.get(id);
  }

  /** Removes this child from its parent's children. */
  public void unlink() {
    getParent().children.remove(key, this);
  }

  public Vector2 getPosition() {
    return position;
  }

  public Map<String, Node> getChildren() {
    return children;
  }
}
