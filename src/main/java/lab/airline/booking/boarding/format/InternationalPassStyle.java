package lab.airline.booking.boarding.format;

public class InternationalPassStyle implements BoardingPassTextStyle {
    @Override
    public String flight(BoardingPassData data) {
        return BoardingPassContent.flight(data, "международный");
    }

    @Override
    public String passenger(BoardingPassData data) {
        return BoardingPassContent.internationalPassenger(data);
    }

    @Override
    public String serviceInfo(BoardingPassData data) {
        return BoardingPassContent.internationalService(data);
    }
}
