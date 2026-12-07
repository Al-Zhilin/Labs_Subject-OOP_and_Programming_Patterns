package lab.airline.booking.checkout;

public final class PassengerDocumentsCheck implements BookingCheck {
    @Override
    public BookingResult handle(BookingRequest request, BookingHandler next) {
        if (request.passenger() == null || !request.passenger().hasValidDocuments()) {
            return new BookingResult.Rejected("Имя или номер документа пассажира заполнены неверно");
        }
        return next.handle(request);
    }
}
