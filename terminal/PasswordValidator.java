public final class PasswordValidator {
    private PasswordValidator(){}
    public static void validate(String password){if(password==null||password.length()<8||!password.matches(".*[A-Z].*")||!password.matches(".*[a-z].*")||!password.matches(".*\\d.*")||!password.matches(".*[^A-Za-z0-9].*"))throw new IllegalArgumentException("Password must be at least 8 characters and include uppercase, lowercase, number, and special character.");}
}
