package com.paperflow.common.messaging;

import java.io.Serializable;
import java.util.UUID;

public class PaperDeleteRequestedEvent implements Serializable {
    private UUID paperId;
    private UUID requestedBy;

    public PaperDeleteRequestedEvent() {}

    public PaperDeleteRequestedEvent(UUID paperId, UUID requestedBy) {
        this.paperId = paperId;
        this.requestedBy = requestedBy;
    }

    public UUID getPaperId() { return paperId; }
    public void setPaperId(UUID paperId) { this.paperId = paperId; }
    public UUID getRequestedBy() { return requestedBy; }
    public void setRequestedBy(UUID requestedBy) { this.requestedBy = requestedBy; }
}
