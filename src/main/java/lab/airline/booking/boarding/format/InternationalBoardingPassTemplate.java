package lab.airline.booking.boarding.format;

public class InternationalBoardingPassTemplate extends BoardingPassTemplate {
    @Override
    protected String flight(BoardingPassData data) {
        return BoardingPassContent.flight(data, "международный");
    }

    @Override
    protected String passenger(BoardingPassData data) {
        return BoardingPassContent.internationalPassenger(data);
    }

    @Override
    protected String barcode(BoardingPassData data) {
        return BoardingPassContent.barcode(data, "INT");
    }

    @Override
    protected String serviceInfo(BoardingPassData data) {
        return BoardingPassContent.internationalService(data);
    }
}
