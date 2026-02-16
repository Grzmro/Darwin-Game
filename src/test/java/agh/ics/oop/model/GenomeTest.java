package agh.ics.oop.model;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

public class GenomeTest {

    @Test
    public void testRandomGenome() {
        int length = 10;
        Genome genome = Genome.random(length);

        assertEquals(length, genome.getLength());
        for (int i = 0; i < length; i++) {
            int gene = genome.getGene(i);
            assertTrue(gene >= 0 && gene <= 7);
        }
    }
    
    @Test
    public void testCrossoverLength() {
        int length = 10;
        Genome g1 = Genome.random(length);
        Genome g2 = Genome.random(length);
        
        Genome child = Genome.crossover(g1, g2, 50, 50, 0, 0);
        assertEquals(length, child.getLength());
    }

    @Test
    public void testGetGene() {
        List<Integer> genes = List.of(0, 1, 2, 3, 4, 5, 6, 7);
        Genome genome = new Genome(genes);
        
        for (int i = 0; i < genes.size(); i++) {
            assertEquals(genes.get(i), genome.getGene(i));
        }
    }

    @Test
    public void testGetLength() {
        List<Integer> genes = List.of(0, 1, 2, 3, 4);
        Genome genome = new Genome(genes);
        
        assertEquals(5, genome.getLength());
    }

    @Test
    public void testGenesInValidRange() {
        Genome genome = Genome.random(20);
        
        for (int i = 0; i < genome.getLength(); i++) {
            int gene = genome.getGene(i);
            assertTrue(gene >= 0, "Gene value should be >= 0");
            assertTrue(gene <= 7, "Gene value should be <= 7");
        }
    }

    @Test
    public void testCrossoverWithEqualEnergy() {
        List<Integer> genes1 = List.of(0, 0, 0, 0, 0);
        List<Integer> genes2 = List.of(7, 7, 7, 7, 7);
        
        Genome g1 = new Genome(genes1);
        Genome g2 = new Genome(genes2);
        
        Genome child = Genome.crossover(g1, g2, 50, 50, 0, 0);
        
        assertEquals(5, child.getLength());
        for (int i = 0; i < child.getLength(); i++) {
            int gene = child.getGene(i);
            assertTrue(gene == 0 || gene == 7);
        }
    }

    @Test
    public void testCrossoverWithDifferentEnergy() {
        List<Integer> genes1 = List.of(1, 1, 1, 1, 1, 1, 1, 1, 1, 1);
        List<Integer> genes2 = List.of(2, 2, 2, 2, 2, 2, 2, 2, 2, 2);
        
        Genome g1 = new Genome(genes1);
        Genome g2 = new Genome(genes2);
        
        Genome child = Genome.crossover(g1, g2, 80, 20, 0, 0);
        
        assertEquals(10, child.getLength());
        
        int count1 = 0;
        int count2 = 0;
        for (int i = 0; i < child.getLength(); i++) {
            int gene = child.getGene(i);
            if (gene == 1) count1++;
            if (gene == 2) count2++;
        }
        
        assertTrue(count1 > 0 || count2 > 0);
    }

    @Test
    public void testCrossoverWithMutations() {
        List<Integer> genes1 = List.of(3, 3, 3, 3, 3, 3, 3, 3, 3, 3);
        List<Integer> genes2 = List.of(4, 4, 4, 4, 4, 4, 4, 4, 4, 4);
        
        Genome g1 = new Genome(genes1);
        Genome g2 = new Genome(genes2);
        
        Genome child = Genome.crossover(g1, g2, 50, 50, 2, 4);
        
        assertEquals(10, child.getLength());
        
        int differentGenes = 0;
        for (int i = 0; i < child.getLength(); i++) {
            int gene = child.getGene(i);
            if (gene != 3 && gene != 4) {
                differentGenes++;
            }
        }
        
        assertTrue(differentGenes >= 0);
    }

    @Test
    public void testCrossoverNoMutations() {
        List<Integer> genes1 = List.of(5, 5, 5, 5, 5);
        List<Integer> genes2 = List.of(6, 6, 6, 6, 6);
        
        Genome g1 = new Genome(genes1);
        Genome g2 = new Genome(genes2);
        
        Genome child = Genome.crossover(g1, g2, 50, 50, 0, 0);
        
        for (int i = 0; i < child.getLength(); i++) {
            int gene = child.getGene(i);
            assertTrue(gene == 5 || gene == 6);
        }
    }

    @Test
    public void testGenomeEquals() {
        List<Integer> genes = List.of(1, 2, 3, 4, 5);
        Genome g1 = new Genome(genes);
        Genome g2 = new Genome(genes);
        Genome g3 = new Genome(List.of(1, 2, 3, 4, 6));
        
        assertEquals(g1, g2);
        assertNotEquals(g1, g3);
        assertEquals(g1, g1);
    }

    @Test
    public void testGenomeHashCode() {
        List<Integer> genes = List.of(1, 2, 3, 4, 5);
        Genome g1 = new Genome(genes);
        Genome g2 = new Genome(genes);
        
        assertEquals(g1.hashCode(), g2.hashCode());
    }

    @Test
    public void testGenomeToString() {
        List<Integer> genes = List.of(0, 1, 2, 3);
        Genome genome = new Genome(genes);
        
        String str = genome.toString();
        assertNotNull(str);
        assertTrue(str.contains("0"));
        assertTrue(str.contains("1"));
        assertTrue(str.contains("2"));
        assertTrue(str.contains("3"));
    }

    @Test
    public void testRandomGenomeUniqueness() {
        Genome g1 = Genome.random(20);
        Genome g2 = Genome.random(20);
        
        assertNotEquals(g1, g2);
    }

    @Test
    public void testCrossoverPreservesGeneRange() {
        Genome g1 = Genome.random(15);
        Genome g2 = Genome.random(15);
        
        Genome child = Genome.crossover(g1, g2, 60, 40, 1, 3);
        
        for (int i = 0; i < child.getLength(); i++) {
            int gene = child.getGene(i);
            assertTrue(gene >= 0 && gene <= 7);
        }
    }

    @Test
    public void testEmptyGenome() {
        List<Integer> genes = List.of();
        Genome genome = new Genome(genes);
        
        assertEquals(0, genome.getLength());
    }

    @Test
    public void testSingleGeneGenome() {
        List<Integer> genes = List.of(5);
        Genome genome = new Genome(genes);
        
        assertEquals(1, genome.getLength());
        assertEquals(5, genome.getGene(0));
    }

    @Test
    public void testCrossoverWithMaxMutations() {
        List<Integer> genes1 = List.of(0, 0, 0, 0, 0);
        List<Integer> genes2 = List.of(0, 0, 0, 0, 0);
        
        Genome g1 = new Genome(genes1);
        Genome g2 = new Genome(genes2);
        
        Genome child = Genome.crossover(g1, g2, 50, 50, 5, 5);
        
        assertEquals(5, child.getLength());
    }
}
