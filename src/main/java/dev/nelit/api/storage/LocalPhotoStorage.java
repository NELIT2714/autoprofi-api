package dev.nelit.api.storage;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;

//@Component
public class LocalPhotoStorage implements PhotoStorage {

    private final Path root;

    public LocalPhotoStorage(@Value("${app.storage.path}") String path) {
        this.root = Path.of(path).toAbsolutePath().normalize();
    }

    @Override
    public void put(String key, byte[] data, String contentType) {
        try {
            Path target = root.resolve(key).normalize();
            Files.createDirectories(target.getParent());
            Files.write(target, data);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Override
    public void delete(String key) {
        try {
            Files.deleteIfExists(root.resolve(key).normalize());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
