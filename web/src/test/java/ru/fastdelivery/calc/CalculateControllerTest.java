package ru.fastdelivery.calc;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import ru.fastdelivery.ControllerTest;
import ru.fastdelivery.domain.common.currency.CurrencyFactory;
import ru.fastdelivery.domain.common.price.Price;
import ru.fastdelivery.presentation.api.request.CalculatePackagesRequest;
import ru.fastdelivery.presentation.api.request.CargoPackage;
import ru.fastdelivery.presentation.api.request.GeoPoint;
import ru.fastdelivery.presentation.api.response.CalculatePackagesResponse;
import ru.fastdelivery.usecase.TariffCalculateUseCase;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

class CalculateControllerTest extends ControllerTest {

    private final String baseCalculateApi = "/api/v1/calculate";

    @MockBean
    TariffCalculateUseCase useCase;

    @MockBean
    CurrencyFactory currencyFactory;

    @Test
    @DisplayName("Валидные данные -> Ответ 200 и корректная цена")
    void whenValidInputData_thenReturn200() {
        var cargo = new CargoPackage(BigInteger.valueOf(1000), 300, 400, 500);
        var departure = new GeoPoint(55.446008, 65.339151);
        var destination = new GeoPoint(55.450000, 65.340000);
        var request = new CalculatePackagesRequest(
                List.of(cargo), "RUB", departure, destination);

        var rub = new CurrencyFactory(code -> true).create("RUB");
        when(useCase.calc(any())).thenReturn(new Price(BigDecimal.valueOf(100), rub));
        when(useCase.minimalPrice()).thenReturn(new Price(BigDecimal.valueOf(50), rub));
        when(currencyFactory.create("RUB")).thenReturn(rub);

        ResponseEntity<CalculatePackagesResponse> response =
                restTemplate.postForEntity(baseCalculateApi, request, CalculatePackagesResponse.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("RUB", response.getBody().currencyCode());
    }

    @Test
    @DisplayName("Вес меньше 0 -> Ответ 400")
    void whenWeightNegative_thenReturn400() {
        var cargo = new CargoPackage(BigInteger.valueOf(-1), 300, 400, 500);
        var departure = new GeoPoint(55.446008, 65.339151);
        var destination = new GeoPoint(55.450000, 65.340000);
        var request = new CalculatePackagesRequest(
                List.of(cargo), "RUB", departure, destination);

        ResponseEntity<String> response =
                restTemplate.postForEntity(baseCalculateApi, request, String.class);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    @DisplayName("Размер упаковки вне допустимого диапазона -> 400")
    void whenDimensionOutOfBounds_thenReturn400() {
        var cargo = new CargoPackage(BigInteger.valueOf(1000), 0, 400, 500); // длина = 0, недопустимо
        var departure = new GeoPoint(55.446008, 65.339151);
        var destination = new GeoPoint(55.450000, 65.340000);
        var request = new CalculatePackagesRequest(
                List.of(cargo), "RUB", departure, destination);

        ResponseEntity<String> response =
                restTemplate.postForEntity(baseCalculateApi, request, String.class);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    @DisplayName("Список упаковок null -> 400")
    void whenPackagesNull_thenReturn400() {
        var departure = new GeoPoint(55.446008, 65.339151);
        var destination = new GeoPoint(55.450000, 65.340000);
        var request = new CalculatePackagesRequest(
                null, "RUB", departure, destination);

        ResponseEntity<String> response =
                restTemplate.postForEntity(baseCalculateApi, request, String.class);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    @DisplayName("Валютный код null -> 400")
    void whenCurrencyNull_thenReturn400() {
        var cargo = new CargoPackage(BigInteger.valueOf(1000), 300, 400, 500);
        var departure = new GeoPoint(55.446008, 65.339151);
        var destination = new GeoPoint(55.450000, 65.340000);
        var request = new CalculatePackagesRequest(
                List.of(cargo), null, departure, destination);

        ResponseEntity<String> response =
                restTemplate.postForEntity(baseCalculateApi, request, String.class);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    @DisplayName("Координаты null -> 400")
    void whenCoordinatesNull_thenReturn400() {
        var cargo = new CargoPackage(BigInteger.valueOf(1000), 300, 400, 500);
        var request = new CalculatePackagesRequest(
                List.of(cargo), "RUB", null, null);

        ResponseEntity<String> response =
                restTemplate.postForEntity(baseCalculateApi, request, String.class);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }
}
