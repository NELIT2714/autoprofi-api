package dev.nelit.api.service;

import dev.nelit.api.dto.lead.LeadRequest;

public interface LeadService {
    void create(LeadRequest request);
}
