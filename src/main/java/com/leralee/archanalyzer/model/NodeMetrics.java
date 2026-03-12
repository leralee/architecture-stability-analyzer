package com.leralee.archanalyzer.model;

/**
 * Набор метрик для вершины графа (класс или пакет).
 */
public class NodeMetrics {
    private final int fanIn;
    private final int fanOut;
    private final int ca;
    private final int ce;
    private final double instability;
    private final double degreeCentrality;
    private final double betweennessCentrality;
    private double asi;

    public NodeMetrics(
            int fanIn,
            int fanOut,
            int ca,
            int ce,
            double instability,
            double degreeCentrality,
            double betweennessCentrality
    ) {
        this.fanIn = fanIn;
        this.fanOut = fanOut;
        this.ca = ca;
        this.ce = ce;
        this.instability = instability;
        this.degreeCentrality = degreeCentrality;
        this.betweennessCentrality = betweennessCentrality;
    }

    public int getFanIn() {
        return fanIn;
    }

    public int getFanOut() {
        return fanOut;
    }

    public int getCa() {
        return ca;
    }

    public int getCe() {
        return ce;
    }

    public double getInstability() {
        return instability;
    }

    public double getDegreeCentrality() {
        return degreeCentrality;
    }

    public double getBetweennessCentrality() {
        return betweennessCentrality;
    }

    public double getAsi() {
        return asi;
    }

    public void setAsi(double asi) {
        this.asi = asi;
    }
}
