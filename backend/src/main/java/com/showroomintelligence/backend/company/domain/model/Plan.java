package com.showroomintelligence.backend.company.domain.model;

/** Plan de licencia contratado por la empresa. */
public enum Plan {
    STARTER("Starter", 0),
    BUSINESS("Business", 490),
    ENTERPRISE("Enterprise", 0);   // precio a medida

    private final String label;
    private final int monthlyPriceEur;

    Plan(String label, int monthlyPriceEur) {
        this.label = label;
        this.monthlyPriceEur = monthlyPriceEur;
    }

    public String label() { return label; }
    public int monthlyPriceEur() { return monthlyPriceEur; }
}
