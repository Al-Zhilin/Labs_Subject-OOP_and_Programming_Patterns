package lab.airline.booking.boarding.format;

import lab.airline.booking.Booking;
import lab.airline.flight.Flight;

final class BoardingPassContent {
    private BoardingPassContent() {
    }

    static String flight(BoardingPassData data, String type) {
        Flight flight = data.booking().getFlight();
        return type + " | " + flight.getNumber() + " | " + flight.getRoute()
                + " | " + (flight.getDepartureDate() == null ? "дата уточняется" : flight.getDepartureDate());
    }

    static String passenger(BoardingPassData data) {
        return data.booking().getPassenger() + " | место " + data.booking().getSeatNumber();
    }

    static String internationalPassenger(BoardingPassData data) {
        String document = data.passportNumber();
        if (document.isBlank()) {
            throw new IllegalArgumentException("Для международного рейса требуется номер паспорта");
        }
        String suffix = document.length() > 4 ? document.substring(document.length() - 4) : "";
        return passenger(data) + " | паспорт ****" + suffix;
    }

    static String barcode(BoardingPassData data, String prefix) {
        Booking booking = data.booking();
        return prefix + "|" + booking.getFlight().getNumber() + "|" + booking.getSeatNumber();
    }

    static String service(BoardingPassData data) {
        return "выход " + data.gate();
    }

    static String internationalService(BoardingPassData data) {
        return service(data) + " | паспортный контроль";
    }
}
