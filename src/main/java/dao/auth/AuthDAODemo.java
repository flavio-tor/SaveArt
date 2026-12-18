package dao.auth;

import exception.DAOException;
import model.Credential;
import utility.ConfigManager;

import java.util.HashMap;
import java.util.Map;

public class AuthDAODemo extends AuthDAO {

    private final Map<String, Credential> artists = new HashMap<>();
    private final Map<String, Credential> admins = new HashMap<>();

    public AuthDAODemo() {
        // TODO: demo.password e' gia' cifrata (stringa invertita come in RockLink): allinearla all'algoritmo di PasswordEncrypter quando verra' scritto
        String password = ConfigManager.getProperty("demo.password");

        String artistEmail = ConfigManager.getProperty("demo.artist");
        String adminEmail = ConfigManager.getProperty("demo.admin");

        this.artists.put(artistEmail, new Credential(artistEmail, password));
        this.admins.put(adminEmail, new Credential(adminEmail, password));
    }

    @Override
    public Credential getArtistCredential(String email) {
        return getCredential(this.artists, email);
    }

    @Override
    public Credential getAdminCredential(String email) {
        return getCredential(this.admins, email);
    }

    @Override
    public boolean isArtistAlreadyRegistered(String email) {
        return this.artists.containsKey(email);
    }

    @Override
    public boolean isAdminAlreadyRegistered(String email) {
        return this.admins.containsKey(email);
    }

    @Override
    protected void saveArtistCredential(Credential credential) {
        this.artists.put(credential.getEmail(), credential);
    }

    @Override
    protected void saveAdminCredential(Credential credential) {
        this.admins.put(credential.getEmail(), credential);
    }

    private Credential getCredential(Map<String, Credential> credentials, String email) {
        Credential credential = credentials.get(email);

        if (credential == null) {
            throw new DAOException("No credentials found for this email: " + email);
        }

        return credential;
    }
}