package lab.airline.booking.boarding.format;

import java.util.Objects;

public class StrategyBoardingPassFormatter {
    private BoardingPassTextStyle style;
    private BoardingPassBarcode barcode;

    public StrategyBoardingPassFormatter(BoardingPassTextStyle style, BoardingPassBarcode barcode) {
        this.style = Objects.requireNonNull(style);
        this.barcode = Objects.requireNonNull(barcode);
    }

    public synchronized void setTextStyle(BoardingPassTextStyle style) {
        this.style = Objects.requireNonNull(style);
    }

    public synchronized void setBarcode(BoardingPassBarcode barcode) {
        this.barcode = Objects.requireNonNull(barcode);
    }

    public synchronized BoardingPassDocument format(BoardingPassData data) {
        return new BoardingPassDocument(
                style.flight(data), style.passenger(data), barcode.encode(data), style.serviceInfo(data));
    }
}
