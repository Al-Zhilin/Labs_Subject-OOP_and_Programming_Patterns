package lab.airline.booking.boarding.format;

/** Форматирует текстовые секции посадочного талона. */
public interface BoardingPassTextStyle {
    String flight(BoardingPassData data);

    String passenger(BoardingPassData data);

    default String serviceInfo(BoardingPassData data) {
        return BoardingPassContent.service(data);
    }
}
