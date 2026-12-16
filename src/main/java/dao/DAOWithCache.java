package dao;

import java.util.HashMap;
import java.util.Map;

public abstract class DAOWithCache<T> {

    //La stringa è una chiave univoca che identifica l'oggetto memorizzato nella cache (ad esempio  l'ID per una sfida).
    private final Map<String, T> cache;

    protected DAOWithCache() {
        this.cache = new HashMap<>();
    }

    public boolean isCached(String key) {
        return this.cache.containsKey(key);
    }

    public abstract String getKey(T obj); //estrazione della chiave

    public T getFromCache(String key) { //interrogo cache
        return this.cache.get(key);
    }

    public void addToCache(T obj) {
        if (obj != null) {
            this.cache.put(this.getKey(obj), obj);
        }
    }

    public void deleteFromCache(T obj) {
        if (obj != null) {
            this.cache.remove(this.getKey(obj));
        }
    }

    public void clearCache() {
        this.cache.clear();
    }

    public void save(T obj) {
        saveToPersistency(obj);
        addToCache(obj);
    }

    protected abstract void saveToPersistency(T obj);
}