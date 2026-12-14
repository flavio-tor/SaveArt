package dao.admin;

import dao.DAOWithCache;
import model.Admin;
import java.util.List;

public abstract class AdminDAO extends DAOWithCache<Admin> {

    @Override
    public String getKey(Admin obj) {
        return obj.getEmail();
    }

    public Admin getAdminByEmail(String email) {
        int attempts;
        if (isCached(email)) {
            return getFromCache(email);
        }
        Admin admin = retrieveAdminByEmail(email);
        addToCache(admin);
        return admin;
    }

    protected abstract Admin retrieveAdminByEmail(String email);
}