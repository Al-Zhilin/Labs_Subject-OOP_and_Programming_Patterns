package lab.airline.booking.boarding.format;

/** Формирование талона в фиксированном порядке. Наследники задают содержание шагов. */
public abstract class BoardingPassTemplate {
    public final BoardingPassDocument format(BoardingPassData data) {
        return new BoardingPassDocument(
                flight(data), passenger(data), barcode(data), serviceInfo(data));
    }

    protected abstract String flight(BoardingPassData data);

    protected abstract String passenger(BoardingPassData data);

    protected abstract String barcode(BoardingPassData data);

    protected String serviceInfo(BoardingPassData data) {
        return BoardingPassContent.service(data);
    }
}
