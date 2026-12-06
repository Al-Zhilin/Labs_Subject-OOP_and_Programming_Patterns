package lab.airline.booking.boarding;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BoardingPassPoolTest {

    // ---------- Очистка состояния ----------

    @Test
    void возвращённый_в_пул_талон_не_хранит_данные_предыдущего_пассажира() {
        BoardingPassPool pool = new BoardingPassPool(1);
        BoardingPass pass = pool.acquire();
        pass.fill("Иванов И.", "SU-1", 12);
        pass.print();
        pool.release(pass);

        BoardingPass next = pool.acquire();

        assertNull(next.getPassenger());
        assertNull(next.getFlightNumber());
        assertEquals(0, next.getSeatNumber());
    }

    @Test
    void возвращённый_в_пул_талон_не_хранит_напечатанный_текст() {
        BoardingPassPool pool = new BoardingPassPool(1);
        BoardingPass pass = pool.acquire();
        pass.fill("Иванов И.", "SU-1", 12);
        pass.print();
        pool.release(pass);

        BoardingPass next = pool.acquire();

        assertEquals("", next.printedText());
        assertTrue(next.isBufferClean());
    }

    @Test
    void очищенный_талон_нельзя_напечатать_без_нового_заполнения() {
        BoardingPassPool pool = new BoardingPassPool(1);
        BoardingPass pass = pool.acquire();
        pass.fill("Иванов И.", "SU-1", 12);
        pool.release(pass);

        BoardingPass next = pool.acquire();

        assertThrows(IllegalStateException.class, next::print);
    }

    @Test
    void повторно_выданный_талон_печатает_данные_нового_пассажира() {
        BoardingPassPool pool = new BoardingPassPool(1);
        BoardingPass first = pool.acquire();
        first.fill("Иванов И.", "SU-1", 12);
        first.print();
        pool.release(first);

        BoardingPass second = pool.acquire();
        second.fill("Петров П.", "SU-2", 3);
        second.print();

        assertTrue(second.printedText().contains("Петров П."));
        assertTrue(!second.printedText().contains("Иванов И."));
    }

    // ---------- Переиспользование ----------

    @Test
    void после_возврата_выдаётся_тот_же_объект() {
        BoardingPassPool pool = new BoardingPassPool(1);
        BoardingPass first = pool.acquire();
        pool.release(first);

        assertSame(first, pool.acquire());
    }

    @Test
    void выданные_одновременно_талоны_это_разные_объекты() {
        BoardingPassPool pool = new BoardingPassPool(2);

        BoardingPass a = pool.acquire();
        BoardingPass b = pool.acquire();

        assertTrue(a != b);
    }

    @Test
    void счётчики_свободных_и_выданных_талонов_меняются_при_выдаче_и_возврате() {
        BoardingPassPool pool = new BoardingPassPool(3);

        BoardingPass pass = pool.acquire();
        assertEquals(2, pool.getFreeCount());
        assertEquals(1, pool.getIssuedCount());

        pool.release(pass);
        assertEquals(3, pool.getFreeCount());
        assertEquals(0, pool.getIssuedCount());
    }

    @Test
    void когда_все_талоны_выданы_пул_создаёт_новый_а_не_отказывает() {
        BoardingPassPool pool = new BoardingPassPool(1);
        pool.acquire();

        BoardingPass extra = pool.acquire();

        assertEquals(2, pool.getIssuedCount());
        assertTrue(extra != null);
    }

    @Test
    void лишние_талоны_сверх_размера_пула_не_накапливаются() {
        BoardingPassPool pool = new BoardingPassPool(1);
        BoardingPass a = pool.acquire();
        BoardingPass b = pool.acquire();

        pool.release(a);
        pool.release(b);

        assertEquals(1, pool.getFreeCount());
    }

    // ---------- Защита от неправильного возврата ----------

    @Test
    void талон_нельзя_вернуть_дважды() {
        BoardingPassPool pool = new BoardingPassPool(1);
        BoardingPass pass = pool.acquire();
        pool.release(pass);

        assertThrows(IllegalArgumentException.class, () -> pool.release(pass));
    }

    @Test
    void чужой_талон_в_пул_вернуть_нельзя() {
        BoardingPassPool pool = new BoardingPassPool(1);

        assertThrows(IllegalArgumentException.class, () -> pool.release(new BoardingPass()));
    }

    @Test
    void пустую_ссылку_в_пул_вернуть_нельзя() {
        BoardingPassPool pool = new BoardingPassPool(1);

        assertThrows(IllegalArgumentException.class, () -> pool.release(null));
    }

    @Test
    void пул_нулевого_размера_не_создаётся() {
        assertThrows(IllegalArgumentException.class, () -> new BoardingPassPool(0));
    }

    // ---------- Сам талон ----------

    @Test
    void напечатанный_талон_содержит_пассажира_рейс_и_место() {
        BoardingPass pass = new BoardingPass();
        pass.fill("Иванов И.", "SU-1", 12);

        pass.print();

        assertEquals("ПОСАДОЧНЫЙ ТАЛОН | Иванов И. | рейс SU-1 | место 12", pass.printedText());
    }

    @Test
    void талон_с_пустым_пассажиром_не_заполняется() {
        BoardingPass pass = new BoardingPass();

        assertThrows(IllegalArgumentException.class, () -> pass.fill(" ", "SU-1", 12));
    }

    @Test
    void талон_с_местом_меньше_единицы_не_заполняется() {
        BoardingPass pass = new BoardingPass();

        assertThrows(IllegalArgumentException.class, () -> pass.fill("Иванов И.", "SU-1", 0));
    }
}
