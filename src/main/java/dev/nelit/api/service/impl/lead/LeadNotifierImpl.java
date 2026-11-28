package dev.nelit.api.service.impl.lead;

import dev.nelit.api.config.RabbitConfig;
import dev.nelit.api.dto.lead.LeadNotification;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class LeadNotifierImpl {

    private final RabbitTemplate rabbit;

    @Async
    public void send(LeadNotification notification) {
        try {
            rabbit.convertAndSend(RabbitConfig.LEADS_QUEUE, notification);
        } catch (AmqpException e) {
            log.warn("Failed to publish lead {}", notification.id(), e);
        }
    }
}
