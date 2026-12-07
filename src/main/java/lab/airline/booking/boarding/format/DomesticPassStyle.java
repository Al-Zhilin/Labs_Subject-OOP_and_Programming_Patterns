package lab.airline.booking.boarding.format;

public class DomesticPassStyle implements BoardingPassTextStyle {
    @Override
    public String flight(BoardingPassData data) {
        return BoardingPassContent.flight(data, "внутренний");
    }

    @Override
    public String passenger(BoardingPassData data) {
        return BoardingPassContent.passenger(data);
    }
}
