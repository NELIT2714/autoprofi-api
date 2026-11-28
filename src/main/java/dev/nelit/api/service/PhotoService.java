package dev.nelit.api.service;

import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface PhotoService {
    List<String> upload(List<MultipartFile> files);
    void delete(List<String> keys);
}
