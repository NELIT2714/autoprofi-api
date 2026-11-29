package dev.nelit.api.dto.lead;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public record LeadRequest(
    @NotBlank @Size(max = 100) String name,
    @NotBlank @Size(max = 25) String phone,
    @NotBlank @Size(max = 200) String car,
    @Size(max = 15) List<@Size(max = 64) String> photoKeys,
    @Size(max = 1000) String message,
    String website
) {
    public boolean isBot() {
        return website != null && !website.isBlank();
    }

    public List<String> tmpKeys() {
        return photoKeys == null
            ? List.of()
            : photoKeys.stream().filter(k -> k != null && !k.isBlank()).toList();
    }
}