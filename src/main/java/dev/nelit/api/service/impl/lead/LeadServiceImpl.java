package dev.nelit.api.service.impl.lead;

import dev.nelit.api.dto.lead.LeadNotification;
import dev.nelit.api.dto.lead.LeadRequest;
import dev.nelit.api.entity.lead.Lead;
import dev.nelit.api.repository.lead.LeadRepository;
import dev.nelit.api.service.PhotoService;
import dev.nelit.api.service.LeadService;
import dev.nelit.api.service.impl.photo.PhotoStagingImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LeadServiceImpl implements LeadService {

    private final LeadRepository leadRepository;
    private final PhotoService photoService;
    private final TransactionTemplate transaction;
    private final LeadNotifierImpl notifier;
    private final PhotoStagingImpl photoStaging;

    @Override
    public void create(LeadRequest request) {
        List<String> keys = photoStaging.commit(request.tmpKeys());

        Long id;
        try {
            id = transaction.<Long>execute(status -> save(request, keys));
        } catch (RuntimeException e) {
            photoService.delete(keys);
            throw e;
        }

        notifier.send(new LeadNotification(
            id,
            request.name().trim(),
            request.phone().trim(),
            request.car().trim(),
            request.message().trim(),
            keys
        ));
    }

    private Long save(LeadRequest request, List<String> keys) {
        Lead lead = new Lead();
        lead.setName(request.name().trim());
        lead.setPhone(request.phone().trim());
        lead.setCar(request.car().trim());
        lead.setMessage(request.message().trim());
        keys.forEach(lead::addPhoto);
        return leadRepository.save(lead).getId();
    }
}
