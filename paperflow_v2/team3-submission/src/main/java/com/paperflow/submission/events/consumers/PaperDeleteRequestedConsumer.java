package com.paperflow.submission.events.consumers;

import com.paperflow.cms.service.PaperService;
import com.paperflow.common.messaging.PaperDeleteRequestedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class PaperDeleteRequestedConsumer {

    private static final Logger log = LoggerFactory.getLogger(PaperDeleteRequestedConsumer.class);

    private final PaperService paperService;

    public PaperDeleteRequestedConsumer(PaperService paperService) {
        this.paperService = paperService;
    }

    @RabbitListener(queues = "submission.paper.delete.requests")
    public void onPaperDeleteRequested(PaperDeleteRequestedEvent event) {
        log.info("[submission] PaperDeleteRequestedEvent paperId={} requestedBy={}",
                 event.getPaperId(), event.getRequestedBy());
        try {
            paperService.deletePaper(event.getPaperId());
        } catch (Exception e) {
            log.warn("[submission] Failed to delete paper {}: {}", event.getPaperId(), e.getMessage());
        }
    }
}
