package agh.ics.oop.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class Genome {
    private final List<Integer> genes;
    private static final Random random = new Random();

    public Genome(List<Integer> genes) {
        this.genes = new ArrayList<>(genes);
    }

    public static Genome random(int length) {
        List<Integer> genes = new ArrayList<>();
        for (int i = 0; i < length; i++) {
            genes.add(random.nextInt(8));
        }
        return new Genome(genes);
    }

    public static Genome crossover(Genome g1, Genome g2, int energy1, int energy2, int minMutations, int maxMutations) {
        Random rand = new Random();
        boolean p1Stronger = energy1 >= energy2;
        Genome strong = p1Stronger ? g1 : g2;
        Genome weak = p1Stronger ? g2 : g1;

        double ratio = (double) energy1 / (energy1 + energy2);
        if (!p1Stronger)
            ratio = 1 - ratio;

        int splitPoint = (int) (g1.getLength() * ratio);
        boolean leftSideStrong = rand.nextBoolean();

        List<Integer> childGenes = new ArrayList<>();
        if (leftSideStrong) {
            childGenes.addAll(strong.genes.subList(0, splitPoint));
            childGenes.addAll(weak.genes.subList(splitPoint, weak.getLength()));
        } else {
            childGenes.addAll(weak.genes.subList(0, splitPoint));
            childGenes.addAll(strong.genes.subList(splitPoint, strong.getLength()));
        }

        if (maxMutations > 0) {
            int mutationsCount = minMutations + rand.nextInt(maxMutations - minMutations + 1);
            mutationsCount = Math.min(mutationsCount, childGenes.size());

            List<Integer> indices = new ArrayList<>();
            for (int i = 0; i < childGenes.size(); i++) indices.add(i);
            Collections.shuffle(indices, rand);

            for (int i = 0; i < mutationsCount; i++) {
                int idx = indices.get(i);
                childGenes.set(idx, rand.nextInt(8));
            }
        }

        return new Genome(childGenes);
    }

    public int getGene(int index) {
        return genes.get(index);
    }

    public int getLength() {
        return genes.size();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Genome))
            return false;
        Genome genome = (Genome) o;
        return genes.equals(genome.genes);
    }

    @Override
    public int hashCode() {
        return genes.hashCode();
    }

    @Override
    public String toString() {
        return genes.toString();
    }
}
