package ru.fastdelivery.usecase;

import lombok.RequiredArgsConstructor;
import ru.fastdelivery.domain.common.price.Price;
import ru.fastdelivery.domain.delivery.shipment.Shipment;

@RequiredArgsConstructor
public class TariffCalculateUseCase {

    private final WeightPriceProvider weightPriceProvider;

    public Price calc(Shipment shipment) {
        System.out.println("=== НАЧАЛО РАСЧЕТА ===");

        Price costPerKg = weightPriceProvider.costPerKg();
        System.out.println("Цена за кг: " + costPerKg.getAmount());

        var weightInKg = shipment.weightAllPackages().kilograms();
        System.out.println("Вес в кг: " + weightInKg);

        Price weightPrice = costPerKg.multiply(weightInKg);
        System.out.println("Цена по весу: " + weightPrice.getAmount());

        Price minimalPrice = weightPriceProvider.minimalPrice();
        System.out.println("Минимальная цена: " + minimalPrice.getAmount());

        Price result = weightPrice.max(minimalPrice);
        System.out.println("Итоговая цена: " + result.getAmount());

        System.out.println("=== КОНЕЦ РАСЧЕТА ===");
        return result;
    }
    public Price minimalPrice() {
        return weightPriceProvider.minimalPrice();
    }
}