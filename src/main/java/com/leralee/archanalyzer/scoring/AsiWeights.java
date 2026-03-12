package com.leralee.archanalyzer.scoring;

/**
 * Весовые коэффициенты компонентов риска в формуле ASI.
 */
public class AsiWeights {
    private double instability = 0.30;
    private double cycles = 0.30;
    private double centrality = 0.20;
    private double coupling = 0.20;

    public AsiWeights() {
    }

    public AsiWeights(double instability, double cycles, double centrality, double coupling) {
        this.instability = instability;
        this.cycles = cycles;
        this.centrality = centrality;
        this.coupling = coupling;
    }

    public double getInstability() {
        return instability;
    }

    public void setInstability(double instability) {
        this.instability = instability;
    }

    public double getCycles() {
        return cycles;
    }

    public void setCycles(double cycles) {
        this.cycles = cycles;
    }

    public double getCentrality() {
        return centrality;
    }

    public void setCentrality(double centrality) {
        this.centrality = centrality;
    }

    public double getCoupling() {
        return coupling;
    }

    public void setCoupling(double coupling) {
        this.coupling = coupling;
    }

    public double total() {
        return instability + cycles + centrality + coupling;
    }

    public AsiWeights normalized() {
        double total = total();
        if (total <= 0.0) {
            return new AsiWeights(0.30, 0.30, 0.20, 0.20);
        }
        return new AsiWeights(
                instability / total,
                cycles / total,
                centrality / total,
                coupling / total
        );
    }
}
