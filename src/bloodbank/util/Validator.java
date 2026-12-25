package bloodbank.util;

/**
 * Input validation methods used by the forms.
 */
public class Validator {

    /** Returns true if the text is empty or contains only spaces. */
    public static boolean isEmpty(String text) {
        return text == null || text.trim().isEmpty();
    }

    /** Returns true if the text is a whole number. */
    public static boolean isNumber(String text) {
        try {
            Integer.parseInt(text.trim());
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /** Returns true if the number has 11 digits and starts with "01". */
    public static boolean isValidContact(String contact) {
        contact = contact.trim();
        return contact.length() == 11
                && contact.startsWith("01")
                && contact.matches("[0-9]+");
    }

    /** Returns true if the age is between 18 and 65. */
    public static boolean isValidDonorAge(int age) {
        return age >= 18 && age <= 65;
    }
}
