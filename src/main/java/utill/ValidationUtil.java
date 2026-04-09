package utill;

// simple validation helper
public class ValidationUtil {

    // password must be 8+ characters with at least one letter, one number, one symbol
    public static boolean isValidPassword(String password) {
        if (password == null || password.length() < 8) return false;
        boolean hasLetter = false;
        boolean hasNumber = false;
        boolean hasSymbol = false;
        for (char c : password.toCharArray()) {
            if (Character.isLetter(c)) hasLetter = true;
            else if (Character.isDigit(c)) hasNumber = true;
            else hasSymbol = true;
        }
        return hasLetter && hasNumber && hasSymbol;
    }

    // basic email check
    public static boolean isValidEmail(String email) {
        return email != null && email.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$");
    }
}
