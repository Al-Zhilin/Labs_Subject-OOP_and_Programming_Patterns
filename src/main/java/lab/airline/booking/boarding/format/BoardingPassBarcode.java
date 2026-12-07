package lab.airline.booking.boarding.format;

/** Задаёт содержимое штрихкода для выбранного канала выдачи талона. */
@FunctionalInterface
public interface BoardingPassBarcode {
    String encode(BoardingPassData data);

    static BoardingPassBarcode prefixed(String prefix) {
        if (prefix == null || prefix.isBlank() || prefix.contains("|")) {
            throw new IllegalArgumentException("Для штрихкода нужен непустой префикс без разделителя");
        }
        return data -> BoardingPassContent.barcode(data, prefix);
    }
}
