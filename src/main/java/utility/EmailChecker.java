package utility;

public final class EmailChecker { //le classi di utilità come questa sono final poiché non verranno estese
    private static final String EMAIL_REGEX = "^[a-zA-Z0-9_+&*-]++(?:\\.[a-zA-Z0-9_+&*-]++)*+@(?:[a-zA-Z0-9-]++\\.)++[a-zA-Z]{2,7}$";

    private EmailChecker() {}

    public static boolean isValidEmail(String email) {
        if (email == null) return false;
        return email.matches(EMAIL_REGEX);
    }
}
