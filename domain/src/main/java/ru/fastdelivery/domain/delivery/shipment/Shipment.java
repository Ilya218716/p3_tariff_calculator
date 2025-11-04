package ru.fastdelivery.domain.delivery.shipment;

import ru.fastdelivery.domain.common.currency.Currency;
import ru.fastdelivery.domain.common.weight.Weight;
import ru.fastdelivery.domain.delivery.pack.Pack;

import java.math.BigDecimal;
import java.util.List;

public class Shipment {
    private final List<Pack> packages;
    private final Currency currency;
    private final BigDecimal distance;

    // Существующий конструктор
    public Shipment(List<Pack> packages, Currency currency) {
        this(packages, currency, BigDecimal.ZERO);
    }

    // Новый конструктор
    public Shipment(List<Pack> packages, Currency currency, BigDecimal distance) {
        this.packages = packages;
        this.currency = currency;
        this.distance = distance;
    }

    public List<Pack> getPackages() {
        return packages;
    }

    public Currency getCurrency() {
        return currency;
    }

    public Weight weightAllPackages() {
        Weight sum = Weight.zero();
        for (Pack pack : packages) {
            sum = sum.add(pack.getWeight());
        }
        return sum;
    }

    // Добавить методы
    public BigDecimal totalVolume() {
        return packages.stream()
                .map(Pack::volume)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal distanceKm() {
        return distance;
    }

    // Добавить геттер для distance
    public BigDecimal getDistance() {
        return distance;
    }
}