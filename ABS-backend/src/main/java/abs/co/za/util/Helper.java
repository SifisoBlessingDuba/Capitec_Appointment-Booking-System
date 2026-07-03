package abs.co.za.util;

import org.apache.commons.validator.routines.EmailValidator;
import java.time.LocalDateTime;
import java.util.List;

public class Helper {

    private static final String PHONE_REGEX    = "^0[0-9]{9}$";
    private static final String SA_ID_REGEX    = "^(\\d{2}(0[1-9]|1[0-2])(0[1-9]|[12]\\d|3[01]))\\d{4}[01]\\d{2}$";
    private static final String PASSWORD_REGEX = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{6,}$";

    private Helper() {}

    public static boolean isNullOrEmpty(String input) {
        return input == null || input.trim().isEmpty();
    }

    public static boolean isValidEmail(String email) {
        return EmailValidator.getInstance().isValid(email);
    }

    public static boolean isFutureOrPresent(LocalDateTime date) {
        return date != null && !date.isBefore(LocalDateTime.now());
    }

    public static boolean isValidPhone(String phone) {
        return phone != null && phone.matches(PHONE_REGEX);
    }

    public static boolean isValidIdNumber(String id) {
        return id != null && id.matches(SA_ID_REGEX);
    }

    public static boolean isValidStringList(List<String> list) {
        if (list == null || list.isEmpty()) return false;
        for (String str : list) {
            if (isNullOrEmpty(str)) return false;
        }
        return true;
    }

    public static boolean isValidPassword(String password) {
        return password != null && password.matches(PASSWORD_REGEX);
    }

    public static boolean isValidBoolean(Boolean value) {
        return value != null;
    }

    public static boolean isAnyValidDate(LocalDateTime date) {
        return date != null;
    }

}
