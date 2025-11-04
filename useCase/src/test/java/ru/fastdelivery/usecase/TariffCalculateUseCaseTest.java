package ru.fastdelivery.usecase;

import org.junit.jupiter.api.Test;
import ru.fastdelivery.domain.common.currency.Currency;
import ru.fastdelivery.domain.common.currency.CurrencyFactory;
import ru.fastdelivery.domain.common.price.Price;
import ru.fastdelivery.domain.common.weight.Weight;
import ru.fastdelivery.domain.delivery.pack.Pack;
import ru.fastdelivery.domain.delivery.shipment.Shipment;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class TariffCalculateUseCaseTest {

    WeightPriceProvider weightPriceProvider = mock(WeightPriceProvider.class);
    VolumePriceProvider volumePriceProvider = mock(VolumePriceProvider.class);
    DistancePriceProvider distancePriceProvider = mock(DistancePriceProvider.class);

    Currency currency = new CurrencyFactory(code -> true).create("RUB");
    TariffCalculateUseCase useCase = new TariffCalculateUseCase(weightPriceProvider, volumePriceProvider, distancePriceProvider);

    @Test
    void calcReturnsMaxPriceAmongAllCriteria() {
        Price weightPrice = new Price(BigDecimal.valueOf(100), currency);
        Price volumePrice = new Price(BigDecimal.valueOf(300), currency);
        Price distancePrice = new Price(BigDecimal.valueOf(200), currency);
        Price minimalPrice = new Price(BigDecimal.valueOf(50), currency);

        when(weightPriceProvider.costPerKg()).thenReturn(weightPrice);
        when(weightPriceProvider.minimalPrice()).thenReturn(minimalPrice);
        when(volumePriceProvider.costPerCubicMeter()).thenReturn(volumePrice);
        when(volumePriceProvider.minimalPrice()).thenReturn(minimalPrice);
        when(distancePriceProvider.costPerKm()).thenReturn(distancePrice);

        Pack pack = new Pack(new Weight(BigInteger.TEN),
                BigDecimal.valueOf(2),
                BigDecimal.valueOf(3),
                BigDecimal.valueOf(4));

        Shipment shipment = new Shipment(List.of(pack), currency, BigDecimal.TEN);

        Price result = useCase.calc(shipment);

        assertThat(result.amount()).isEqualTo(volumePrice.amount());
    }
}
