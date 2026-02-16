package agh.ics.oop.model;

import agh.ics.oop.model.util.Vector2d;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class MapDirectionTest {

    @Test
    public void testNext() {
        assertEquals(MapDirection.NORTHEAST, MapDirection.NORTH.next());
        assertEquals(MapDirection.SOUTHEAST, MapDirection.EAST.next());
        assertEquals(MapDirection.SOUTHWEST, MapDirection.SOUTH.next());
        assertEquals(MapDirection.NORTHWEST, MapDirection.WEST.next());
    }

    @Test
    public void testPrevious() {
        assertEquals(MapDirection.NORTHWEST, MapDirection.NORTH.previous());
        assertEquals(MapDirection.NORTHEAST, MapDirection.EAST.previous());
        assertEquals(MapDirection.SOUTHEAST, MapDirection.SOUTH.previous());
        assertEquals(MapDirection.SOUTHWEST, MapDirection.WEST.previous());
    }

    @Test
    public void testNextForDiagonals() {
        assertEquals(MapDirection.EAST, MapDirection.NORTHEAST.next());
        assertEquals(MapDirection.SOUTH, MapDirection.SOUTHEAST.next());
        assertEquals(MapDirection.WEST, MapDirection.SOUTHWEST.next());
        assertEquals(MapDirection.NORTH, MapDirection.NORTHWEST.next());
    }

    @Test
    public void testPreviousForDiagonals() {
        assertEquals(MapDirection.NORTH, MapDirection.NORTHEAST.previous());
        assertEquals(MapDirection.EAST, MapDirection.SOUTHEAST.previous());
        assertEquals(MapDirection.SOUTH, MapDirection.SOUTHWEST.previous());
        assertEquals(MapDirection.WEST, MapDirection.NORTHWEST.previous());
    }

    @Test
    public void testToUnitVector() {
        assertEquals(new Vector2d(0, 1), MapDirection.NORTH.toUnitVector());
        assertEquals(new Vector2d(1, 1), MapDirection.NORTHEAST.toUnitVector());
        assertEquals(new Vector2d(1, 0), MapDirection.EAST.toUnitVector());
        assertEquals(new Vector2d(1, -1), MapDirection.SOUTHEAST.toUnitVector());
        assertEquals(new Vector2d(0, -1), MapDirection.SOUTH.toUnitVector());
        assertEquals(new Vector2d(-1, -1), MapDirection.SOUTHWEST.toUnitVector());
        assertEquals(new Vector2d(-1, 0), MapDirection.WEST.toUnitVector());
        assertEquals(new Vector2d(-1, 1), MapDirection.NORTHWEST.toUnitVector());
    }

    @Test
    public void testRotatePositive() {
        assertEquals(MapDirection.EAST, MapDirection.NORTH.rotate(2));
        assertEquals(MapDirection.SOUTH, MapDirection.NORTH.rotate(4));
        assertEquals(MapDirection.WEST, MapDirection.NORTH.rotate(6));
        assertEquals(MapDirection.NORTH, MapDirection.NORTH.rotate(8));
    }

    @Test
    public void testRotateNegative() {
        assertEquals(MapDirection.WEST, MapDirection.NORTH.rotate(-2));
        assertEquals(MapDirection.SOUTH, MapDirection.NORTH.rotate(-4));
        assertEquals(MapDirection.EAST, MapDirection.NORTH.rotate(-6));
    }

    @Test
    public void testRotateZero() {
        assertEquals(MapDirection.NORTH, MapDirection.NORTH.rotate(0));
        assertEquals(MapDirection.EAST, MapDirection.EAST.rotate(0));
        assertEquals(MapDirection.SOUTH, MapDirection.SOUTH.rotate(0));
        assertEquals(MapDirection.WEST, MapDirection.WEST.rotate(0));
    }

    @Test
    public void testReverse() {
        assertEquals(MapDirection.SOUTH, MapDirection.NORTH.reverse());
        assertEquals(MapDirection.SOUTHWEST, MapDirection.NORTHEAST.reverse());
        assertEquals(MapDirection.WEST, MapDirection.EAST.reverse());
        assertEquals(MapDirection.NORTHWEST, MapDirection.SOUTHEAST.reverse());
        assertEquals(MapDirection.NORTH, MapDirection.SOUTH.reverse());
        assertEquals(MapDirection.NORTHEAST, MapDirection.SOUTHWEST.reverse());
        assertEquals(MapDirection.EAST, MapDirection.WEST.reverse());
        assertEquals(MapDirection.SOUTHEAST, MapDirection.NORTHWEST.reverse());
    }

    @Test
    public void testToString() {
        assertEquals("Północ", MapDirection.NORTH.toString());
        assertEquals("Północny Wschód", MapDirection.NORTHEAST.toString());
        assertEquals("Wschód", MapDirection.EAST.toString());
        assertEquals("Południowy Wschód", MapDirection.SOUTHEAST.toString());
        assertEquals("Południe", MapDirection.SOUTH.toString());
        assertEquals("Południowy Zachód", MapDirection.SOUTHWEST.toString());
        assertEquals("Zachód", MapDirection.WEST.toString());
        assertEquals("Północny Zachód", MapDirection.NORTHWEST.toString());
    }

    @Test
    public void testRandom() {
        MapDirection random = MapDirection.random();
        assertNotNull(random);

        boolean foundDifferent = false;
        for (int i = 0; i < 20; i++) {
            MapDirection rand = MapDirection.random();
            if (rand != MapDirection.NORTH) {
                foundDifferent = true;
                break;
            }
        }
        assertTrue(foundDifferent);
    }

    @Test
    public void testNextCycle() {
        MapDirection current = MapDirection.NORTH;
        for (int i = 0; i < 8; i++) {
            current = current.next();
        }
        assertEquals(MapDirection.NORTH, current);
    }

    @Test
    public void testPreviousCycle() {
        MapDirection current = MapDirection.NORTH;
        for (int i = 0; i < 8; i++) {
            current = current.previous();
        }
        assertEquals(MapDirection.NORTH, current);
    }

    @Test
    public void testRotateByOne() {
        assertEquals(MapDirection.NORTHEAST, MapDirection.NORTH.rotate(1));
        assertEquals(MapDirection.EAST, MapDirection.NORTH.rotate(2));
        assertEquals(MapDirection.SOUTHEAST, MapDirection.NORTH.rotate(3));
    }

    @Test
    public void testRotateLargePositive() {
        assertEquals(MapDirection.EAST, MapDirection.NORTH.rotate(10));
        assertEquals(MapDirection.SOUTH, MapDirection.NORTH.rotate(12));
    }

    @Test
    public void testRotateLargeNegative() {
        assertEquals(MapDirection.WEST, MapDirection.NORTH.rotate(-10));
        assertEquals(MapDirection.SOUTH, MapDirection.NORTH.rotate(-12));
    }

    @Test
    public void testAllDirectionsHaveUnitVectors() {
        for (MapDirection dir : MapDirection.values()) {
            assertNotNull(dir.toUnitVector());
        }
    }

    @Test
    public void testReverseIsSymmetric() {
        for (MapDirection dir : MapDirection.values()) {
            assertEquals(dir, dir.reverse().reverse());
        }
    }

    @Test
    public void testNextPreviousSymmetry() {
        for (MapDirection dir : MapDirection.values()) {
            assertEquals(dir, dir.next().previous());
            assertEquals(dir, dir.previous().next());
        }
    }

    @Test
    public void testEightDirections() {
        MapDirection[] directions = MapDirection.values();
        assertEquals(8, directions.length);
    }
}
