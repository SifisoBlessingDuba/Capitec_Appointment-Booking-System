package abs.co.za.util;

import org.apache.commons.validator.routines.EmailValidator;
import java.time.LocalDateTime;
import java.util.List;

public class Helper {

    public static boolean isNullOrEmpty(String input) {
        return input == null || input.trim().isEmpty();
    }

    public static boolean isValidEmail(String email){
        EmailValidator emailValidator = EmailValidator.getInstance();
        return emailValidator.isValid(email);
    }

    public static boolean isValidBoolean(Boolean value) {
        return value != null;
    }

    public static boolean isAnyValidDate(LocalDateTime date){
        return date != null;
    }

    public static boolean isFutureOrPresent(LocalDateTime date){
        if (date == null) return false;
        return !date.isBefore(LocalDateTime.now());
    }

    public static boolean isValidPhone(String phone) {
        return phone != null && phone.matches("^0[0-9]{9}$");
    }

    public static boolean isValidIdNumber(String id) {
        if (id == null) return false;
        // SA ID regex
        String regex = "^(\\d{2}(0[1-9]|1[0-2])(0[1-9]|[12]\\d|3[01]))\\d{4}[01]\\d{2}$";
        return id.matches(regex);
    }

    public static boolean isValidStringList(List<String> list) {
        if(list == null || list.isEmpty()) {
            return false;
        }
        for(String str : list) {
            if(isNullOrEmpty(str)) {
                return false;
    }
        }
        return true;
    }

    public static boolean isValidPassword(String password) {
        if (password == null) return false;
        // At least 6 chars, 1 uppercase, 1 lowercase, 1 digit, 1 special char
        String regex = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{6,}$";
        return password.matches(regex);
    }

}
