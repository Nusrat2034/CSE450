package com.paperflow.cms.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity
@Table(name = "check_local")
public class CheckLocal {

    @Id
    @Column(name = "paper_id", nullable = false, updatable = false, columnDefinition = "uuid")
    private UUID paperId;

    @Column(name = "conference_id", nullable = false, columnDefinition = "uuid")
    private UUID conferenceId;

    @Column(name = "copy_checker_status", length = 512)
    private String copyCheckerStatus;

    @Column(name = "self_referral_status", length = 32)
    private String selfReferralStatus;

    public CheckLocal() {
    }

    public UUID getPaperId() {
        return paperId;
    }

    public void setPaperId(UUID paperId) {
        this.paperId = paperId;
    }

    public UUID getConferenceId() {
        return conferenceId;
    }

    public void setConferenceId(UUID conferenceId) {
        this.conferenceId = conferenceId;
    }

    public String getCopyCheckerStatus() {
        return copyCheckerStatus;
    }

    public void setCopyCheckerStatus(String copyCheckerStatus) {
        this.copyCheckerStatus = copyCheckerStatus;
    }

    public String getSelfReferralStatus() {
        return selfReferralStatus;
    }

    public void setSelfReferralStatus(String selfReferralStatus) {
        this.selfReferralStatus = selfReferralStatus;
    }
}
