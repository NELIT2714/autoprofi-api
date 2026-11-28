package dev.nelit.api.service.impl;

import dev.nelit.api.converter.ConvertedImage;
import dev.nelit.api.converter.ImageConverter;
import dev.nelit.api.exception.photo.PhotoInvalidException;
import dev.nelit.api.service.PhotoService;
import dev.nelit.api.storage.PhotoStorage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class PhotoServiceImpl implements PhotoService {

    private static final String FOLDER = "leads/";

    private final ImageConverter converter;
    private final PhotoStorage storage;

    @Override
    public List<String> upload(List<MultipartFile> files) {
        List<ConvertedImage> images = files.stream().map(this::convert).toList();

        List<String> keys = new ArrayList<>();
        try {
            for (ConvertedImage image : images) {
                String key = FOLDER + UUID.randomUUID() + "." + image.extension();
                storage.put(key, image.data(), image.mime());
                keys.add(key);
            }
            return keys;
        } catch (RuntimeException e) {
            delete(keys);
            throw e;
        }
    }

    @Override
    public void delete(List<String> keys) {
        keys.forEach(key -> {
            try {
                storage.delete(key);
            } catch (RuntimeException e) {
                log.warn("Failed to delete photo {}", key, e);
            }
        });
    }

    private ConvertedImage convert(MultipartFile file) {
        try {
            return converter.convert(file.getBytes());
        } catch (IOException e) {
            throw new PhotoInvalidException();
        }
    }
}
