package agh.ics.oop.model;

import agh.ics.oop.model.util.Vector2d;

public enum MapDirection {
    NORTH("Północ", new Vector2d(0, 1)),
    NORTHEAST("Północny Wschód", new Vector2d(1, 1)),
    EAST("Wschód", new Vector2d(1, 0)),
    SOUTHEAST("Południowy Wschód", new Vector2d(1, -1)),
    SOUTH("Południe", new Vector2d(0, -1)),
    SOUTHWEST("Południowy Zachód", new Vector2d(-1, -1)),
    WEST("Zachód", new Vector2d(-1, 0)),
    NORTHWEST("Północny Zachód", new Vector2d(-1, 1));

    private final String direction;
    private final Vector2d unitVector;
    private static final MapDirection[] VALUES = MapDirection.values();
    private static final int COUNT = VALUES.length;

    MapDirection(String direction, Vector2d unitVector) {
        this.direction = direction;
        this.unitVector = unitVector;
    }

    @Override
    public String toString() {
        return direction;
    }

    public MapDirection next() {
        int nextIndex = (this.ordinal() + 1) % COUNT;
        return VALUES[nextIndex];
    }

    public MapDirection previous() {
        int nextIndex = (this.ordinal() - 1 + COUNT) % COUNT;
        return VALUES[nextIndex];
    }

    public Vector2d toUnitVector() {
        return this.unitVector;
    }

    public static MapDirection random() {
        return VALUES[(int) (Math.random() * COUNT)];
    }

    public MapDirection rotate(int steps) {
        int nextIndex = (this.ordinal() + steps) % COUNT;
        if (nextIndex < 0) {
            nextIndex += COUNT;
        }
        return VALUES[nextIndex];
    }

    public MapDirection reverse() {
        return rotate(4);
    }
}
