package agh.ics.oop.model;

import agh.ics.oop.model.util.Vector2d;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class Vector2dTest {

    @Test
    void toStrinCheck() {
        // Given
        Vector2d v1 = new Vector2d(1, 2);

        // When
        String result = v1.toString();

        // Then
        assertEquals("(1,2)", result);

    }

    @Test
    void getXcheck() {
        Vector2d v1 = new Vector2d(1, 2);

        int result = v1.getX();

        assertEquals(1, result);
    }

    @Test
    void getYcheck() {
        Vector2d v1 = new Vector2d(1, 2);

        int result = v1.getY();

        assertEquals(2, result);
    }

    @Test
    void precedesSameTrue() {
        Vector2d v1 = new Vector2d(1, 2);
        Vector2d v2 = new Vector2d(1, 2);

        boolean result = v1.precedes(v2);

        assertTrue(result);
    }

    @Test
    void precedesOtherTrue() {
        Vector2d v1 = new Vector2d(1, 2);
        Vector2d v2 = new Vector2d(2, 2);

        boolean result = v1.precedes(v2);

        assertTrue(result);
    }

    @Test
    void precedesFalse() {
        Vector2d v1 = new Vector2d(2, 2);
        Vector2d v2 = new Vector2d(1, 2);

        boolean result = v1.precedes(v2);

        assertFalse(result);
    }

    @Test
    void followsTrue() {
        Vector2d v1 = new Vector2d(2, 2);
        Vector2d v2 = new Vector2d(1, 2);

        boolean result = v1.follows(v2);

        assertTrue(result);
    }

    @Test
    void followsFalse() {
        Vector2d v1 = new Vector2d(1, 2);
        Vector2d v2 = new Vector2d(2, 2);

        boolean result = v1.follows(v2);

        assertFalse(result);
    }

    @Test
    void followsSampeTrue() {
        Vector2d v1 = new Vector2d(2, 2);
        Vector2d v2 = new Vector2d(2, 2);

        boolean result = v1.follows(v2);

        assertTrue(result);
    }

    @Test
    void addVectors() {
        Vector2d v1 = new Vector2d(1, 2);
        Vector2d v2 = new Vector2d(2, 2);

        Vector2d result = v1.add(v2);

        assertEquals(new Vector2d(3, 4), result);
    }

    @Test
    void subtractVectors() {
        Vector2d v1 = new Vector2d(1, 2);
        Vector2d v2 = new Vector2d(2, 2);

        Vector2d result = v1.subtract(v2);

        assertEquals(new Vector2d(-1, 0), result);
    }

    @Test
    void upperRight() {
        Vector2d v1 = new Vector2d(-1, 1);
        Vector2d v2 = new Vector2d(1, -1);

        Vector2d result = v1.upperRight(v2);

        assertEquals(new Vector2d(1, 1), result);
    }

    @Test
    void lowerLeft() {
        Vector2d v1 = new Vector2d(-1, 1);
        Vector2d v2 = new Vector2d(1, -1);

        Vector2d result = v1.lowerLeft(v2);

        assertEquals(new Vector2d(-1, -1), result);
    }

    @Test
    void opposite() {
        Vector2d v1 = new Vector2d(1, -2);

        Vector2d result = v1.opposite();

        assertEquals(new Vector2d(-1, 2), result);
    }

    @Test
    void equalsTrue() {
        Vector2d v1 = new Vector2d(1, 2);
        Vector2d v2 = new Vector2d(1, 2);

        boolean result = v1.equals(v2);

        assertTrue(result);
    }

    @Test
    void equalsFalse() {
        Vector2d v1 = new Vector2d(1, 2);
        Vector2d v2 = new Vector2d(2, 2);

        boolean result = v1.equals(v2);

        assertFalse(result);
    }

    @Test
    void equalsWithDifferentObject() {
        Vector2d v1 = new Vector2d(1, 2);
        String other = "tekst";

        boolean result = v1.equals(other);

        assertFalse(result);
    }

    @Test
    void equalsAndHashTrue() {
        Vector2d v1 = new Vector2d(2, 3);
        Vector2d v2 = new Vector2d(2, 3);

        assertEquals(v1, v2);

        assertEquals(v1.hashCode(), v2.hashCode());
    }

    @Test
    void equalsAndHashFalse() {
        Vector2d v1 = new Vector2d(2, 3);
        Vector2d v2 = new Vector2d(3, 2);

        assertNotEquals(v1, v2);

        assertNotEquals(v1.hashCode(), v2.hashCode());
    }
}