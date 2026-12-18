package dao.auth;

import exception.DAOException;
import model.Credential;

public abstract class AuthDAO {

    //regola comune a tutte le persistenze: una email = un solo account (artista oppure admin)
    public void registerArtist(Credential credential) {
        checkEmailIsFree(credential.getEmail());
        saveArtistCredential(credential);
    }

    public void registerAdmin(Credential credential) {
        checkEmailIsFree(credential.getEmail());
        saveAdminCredential(credential);
    }

    private void checkEmailIsFree(String email) { //artista non può essere admin e viceversa (email univoche)
        if (isArtistAlreadyRegistered(email) || isAdminAlreadyRegistered(email)) {
            throw new DAOException("Already registered email: " + email);
        }
    }

    public abstract Credential getArtistCredential(String email);

    public abstract Credential getAdminCredential(String email);

    public abstract boolean isArtistAlreadyRegistered(String email);

    public abstract boolean isAdminAlreadyRegistered(String email);

    protected abstract void saveArtistCredential(Credential credential);

    protected abstract void saveAdminCredential(Credential credential);
}