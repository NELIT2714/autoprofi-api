package dev.nelit.api.controller;

import dev.nelit.api.dto.photo.PresignedPhoto;
import dev.nelit.api.service.PhotoStaging;
import dev.nelit.api.service.impl.photo.PhotoStagingImpl;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/v1/photos")
@RequiredArgsConstructor
public class PhotoController {

    private final PhotoStaging staging;

    @PostMapping("/presign")
    public List<PresignedPhoto> presign(@Valid @RequestBody PresignRequest request) {
        return staging.presign(request.contentTypes());
    }

    public record PresignRequest(
        @NotEmpty @Size(max = 15)
        List<@Pattern(regexp = "image/(jpeg|png|webp|heic|heif)") String> contentTypes
    ) {}
}
