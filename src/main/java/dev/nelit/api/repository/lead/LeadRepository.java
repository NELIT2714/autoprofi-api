package dev.nelit.api.repository.lead;

import dev.nelit.api.entity.lead.Lead;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LeadRepository extends JpaRepository<Lead, Long> {
}
