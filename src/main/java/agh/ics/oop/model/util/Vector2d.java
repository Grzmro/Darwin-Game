package agh.ics.oop.model.util;

public class Vector2d {

    private final int x;
    private final int y;

    public Vector2d(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public String toString() {
        return "(" + x + "," + y + ")";
    }

    public boolean precedes(Vector2d other) {
        return other.x >= this.x && other.y >= this.y;
    }

    public boolean follows(Vector2d other) {
        return other.x <= this.x && other.y <= this.y;
    }

    public Vector2d add(Vector2d other) {
        return new Vector2d(this.x + other.x, this.y + other.y);
    }

    public Vector2d subtract(Vector2d other) {
        return new Vector2d(this.x - other.x, this.y - other.y);
    }

    public Vector2d upperRight(Vector2d other) {
        return new Vector2d(
                other.x > this.x ? other.x : this.x,
                other.y > this.y ? other.y : this.y);
    }

    public Vector2d lowerLeft(Vector2d other) {
        return new Vector2d(
                other.x < this.x ? other.x : this.x,
                other.y < this.y ? other.y : this.y);
    }

    public Vector2d opposite() {
        return new Vector2d(-this.x, -this.y);
    }

    public boolean equals(Object other) {
        if (other instanceof Vector2d o) {
            return this.x == o.x && this.y == o.y;
        }
        return false;
    }

    public int hashCode() {
        return java.util.Objects.hash(this.x, this.y);
    }

}
