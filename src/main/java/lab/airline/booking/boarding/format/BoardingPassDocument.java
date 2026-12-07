package lab.airline.booking.boarding.format;

public record BoardingPassDocument(String flight, String passenger, String barcode, String serviceInfo) {
    public String asText() {
        return "Рейс: " + flight + System.lineSeparator()
                + "Пассажир: " + passenger + System.lineSeparator()
                + "Штрихкод: " + barcode + System.lineSeparator()
                + "Служебная информация: " + serviceInfo;
    }
}
