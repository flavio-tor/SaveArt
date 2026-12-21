package utility;

import model.Admin;
import model.Artist;

import java.util.HashMap;
import java.util.Map;

public class SessionManager {

    private final Map<Integer, Session> sessions = new HashMap<>();
    private int lastId = 0;

    private SessionManager() {}

    //Lazy Singleton: l'istanza nasce al primo accesso alla classe interna (thread-safe, senza synchronized su getInstance)
    private static class LazyContainer {
        private static final SessionManager INSTANCE = new SessionManager();
    }

    public static SessionManager getInstance() {
        return LazyContainer.INSTANCE;
    }

    //i metodi restano synchronized perché la mappa è stato condiviso modificabile
    public synchronized Session getNewSession(Artist artist) {
        this.lastId++;
        Session session = new Session(this.lastId, artist);
        this.sessions.put(this.lastId, session);
        return session;
    }

    public synchronized Session getNewSession(Admin admin) {
        this.lastId++;
        Session session = new Session(this.lastId, admin);
        this.sessions.put(this.lastId, session);
        return session;
    }

    public synchronized Session getSession(int id) {
        return this.sessions.get(id);
    }

    public synchronized void deleteSession(int id) {
        this.sessions.remove(id);
    }
}