package ru.fastdelivery.domain.delivery.pack;

import ru.fastdelivery.domain.common.weight.Weight;

import java.math.BigDecimal;
import java.math.BigInteger;

public class Pack {
    private static final Weight maxWeight = new Weight(BigInteger.valueOf(150_000));

    private final Weight weight;
    private final BigDecimal length;
    private final BigDecimal width;
    private final BigDecimal height;

    public Pack(Weight weight, BigDecimal length, BigDecimal width, BigDecimal height) {
        if (weight.greaterThan(maxWeight)) {
            throw new IllegalArgumentException("Package can't be more than " + maxWeight.getWeightGrams());
        }
        this.weight = weight;
        this.length = length;
        this.width = width;
        this.height = height;
    }

    public Pack(Weight weight) {
        this(weight, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO);
    }

    public Weight getWeight() {
        return weight;
    }

    public BigDecimal getLength() {
        return length;
    }

    public BigDecimal getWidth() {
        return width;
    }

    public BigDecimal getHeight() {
        return height;
    }

    public BigDecimal volume() {
        return length.multiply(width).multiply(height);
    }
}