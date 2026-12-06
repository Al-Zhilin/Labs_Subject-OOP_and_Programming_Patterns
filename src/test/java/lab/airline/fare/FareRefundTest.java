package lab.airline.fare;

import lab.airline.flight.Flight;
import lab.airline.flight.Route;
import lab.airline.flight.baggage.OneBagPolicy;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Правила возврата у эконома, бизнеса и чартера (иерархия из ЛР2). */
class FareRefundTest {

    private static final double PAID = 10_000;

    // ---------- Эконом: 70% за 3 и более дней, иначе 30% ----------

    @ParameterizedTest
    @CsvSource({"3, 7000", "4, 7000", "30, 7000", "2, 3000", "1, 3000", "0, 3000"})
    void эконом_возвращает_70_процентов_за_3_и_более_дней_иначе_30(int days, double expected) {
        Fare fare = new EconomyFare(5000);

        assertEquals(expected, fare.refundAmount(PAID, days), 1e-9);
    }

    // ---------- Бизнес: 100% за 1 и более дней, иначе 50% ----------

    @ParameterizedTest
    @CsvSource({"1, 10000", "2, 10000", "30, 10000", "0, 5000"})
    void бизнес_возвращает_всё_за_1_и_более_дней_иначе_половину(int days, double expected) {
        Fare fare = new BusinessFare(5000);

        assertEquals(expected, fare.refundAmount(PAID, days), 1e-9);
    }

    // ---------- Чартер: возврата нет ----------

    @ParameterizedTest
    @ValueSource(ints = {0, 1, 3, 30, 365})
    void чартер_ничего_не_возвращает_ни_за_какой_срок(int days) {
        Fare fare = new CharterFare(5000);

        assertEquals(0.0, fare.refundAmount(PAID, days), 1e-9);
    }

    // ---------- Общие проверки аргументов ----------

    @Test
    void возврат_за_нулевую_оплату_равен_нулю() {
        Fare fare = new EconomyFare(5000);

        assertEquals(0.0, fare.refundAmount(0, 5), 1e-9);
    }

    @Test
    void отрицательная_оплаченная_сумма_отклоняется() {
        Fare fare = new EconomyFare(5000);

        assertThrows(IllegalArgumentException.class, () -> fare.refundAmount(-0.01, 5));
    }

    @Test
    void отрицательное_число_дней_до_вылета_отклоняется() {
        Fare fare = new BusinessFare(5000);

        assertThrows(IllegalArgumentException.class, () -> fare.refundAmount(PAID, -1));
    }

    // ---------- Базовая цена тарифа ----------

    @ParameterizedTest
    @ValueSource(doubles = {0, -1, -100})
    void базовая_цена_тарифа_должна_быть_больше_нуля(double price) {
        assertThrows(IllegalArgumentException.class, () -> new EconomyFare(price));
    }

    @Test
    void сколь_угодно_малая_положительная_цена_допустима() {
        Fare fare = new EconomyFare(0.01);

        assertEquals(0.01, fare.getBasePrice(), 1e-12);
    }

    // ---------- Итоговая цена ----------

    @Test
    void цена_равна_базовой_с_множителем_плюс_доплата_за_багаж() {
        Flight flight = new Flight("SU-1", new Route("Сочи", "Москва"), 100, 0, new OneBagPolicy());
        Fare fare = new BusinessFare(5000);

        double price = fare.calculatePrice(flight, 30);

        assertEquals(12_500 + 4_200, price, 1e-9);
    }

    @Test
    void расчёт_цены_без_рейса_отклоняется() {
        Fare fare = new EconomyFare(5000);

        assertThrows(IllegalArgumentException.class, () -> fare.calculatePrice(null, 0));
    }
}
