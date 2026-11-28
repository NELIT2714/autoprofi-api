package dev.nelit.api.controller.lead;

import dev.nelit.api.dto.lead.LeadRequest;
import dev.nelit.api.service.LeadService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/leads")
@RequiredArgsConstructor
public class LeadController {

    private final LeadService leadService;

    @PostMapping
    public void create(@Valid @ModelAttribute LeadRequest request) {
        if (request.isBot()) return;
        leadService.create(request);
    }
}
