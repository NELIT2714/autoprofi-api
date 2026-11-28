package dev.nelit.api.storage;

public interface PhotoStorage {
    void put(String key, byte[] data, String contentType);
    void delete(String key);
}