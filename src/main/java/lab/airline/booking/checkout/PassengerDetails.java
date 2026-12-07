package lab.airline.booking.checkout;

import java.util.Locale;
import java.util.regex.Pattern;

public record PassengerDetails(String name, String documentNumber) {
    private static final Pattern DOCUMENT = Pattern.compile("[A-Z]{0,2}[0-9]{6,10}");

    public PassengerDetails {
        if (documentNumber != null) {
            documentNumber = documentNumber.strip().toUpperCase(Locale.ROOT);
        }
    }

    /** Учебная проверка обязательных полей и формата номера документа. */
    public boolean hasValidDocuments() {
        return name != null && !name.isBlank()
                && documentNumber != null && DOCUMENT.matcher(documentNumber).matches();
    }
}
