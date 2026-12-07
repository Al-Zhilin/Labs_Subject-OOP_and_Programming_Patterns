package lab.airline.booking.boarding.format;

public class MobilePassStyle implements BoardingPassTextStyle {
    @Override
    public String flight(BoardingPassData data) {
        return BoardingPassContent.flight(data, "электронный талон");
    }

    @Override
    public String passenger(BoardingPassData data) {
        return BoardingPassContent.passenger(data);
    }

    @Override
    public String serviceInfo(BoardingPassData data) {
        return BoardingPassContent.service(data) + " | покажите талон на экране телефона";
    }
}
