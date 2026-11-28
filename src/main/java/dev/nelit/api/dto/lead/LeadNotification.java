package dev.nelit.api.dto.lead;

import java.util.List;

public record LeadNotification(
    Long id,
    String name,
    String phone,
    String car,
    String message,
    List<String> photoKeys) {
}
