package lab.airline.booking.boarding.format;

public class DomesticBoardingPassTemplate extends BoardingPassTemplate {
    @Override
    protected String flight(BoardingPassData data) {
        return BoardingPassContent.flight(data, "внутренний");
    }

    @Override
    protected String passenger(BoardingPassData data) {
        return BoardingPassContent.passenger(data);
    }

    @Override
    protected String barcode(BoardingPassData data) {
        return BoardingPassContent.barcode(data, "DOM");
    }
}
