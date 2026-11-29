package dev.nelit.api.service;

import dev.nelit.api.dto.photo.PresignedPhoto;

import java.util.List;

public interface PhotoStaging {
    List<PresignedPhoto> presign(List<String> contentTypes);
    List<String> commit(List<String> tmpKeys);
    void delete(List<String> keys);
}
