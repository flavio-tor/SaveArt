package utility;

public final class PasswordEncrypter {

    private PasswordEncrypter() {}

    //TODO: per ora cifratura banale, magari cambiala... (in caso basta cambiare qua, l algoritmo è solo qui)

    //cifratura semplice: stringa invertita;
    public static String encryptPassword(String password) {
        return new StringBuilder(password).reverse().toString();
    }

    public static boolean checkPassword(String currentPassword, String encryptedPassword) {
        return encryptedPassword.equals(encryptPassword(currentPassword));
    }
}