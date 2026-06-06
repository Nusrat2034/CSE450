"use client";

import Link from "next/link";
import { useState, type ChangeEvent } from "react";
import Card from "@/components/ui/Card";
import Button from "@/components/ui/Button";
import { inviteReviewers, type ConferenceSummary } from "@/lib/api";
import AssignReviewersModal from "@/components/dashboard/AssignReviewersModal";
import ShowAssignmentsModal from "@/components/dashboard/ShowAssignmentsModal";
import ViewSubmissionsModal from "@/components/dashboard/ViewSubmissionsModal";
import styles from "./AdminConferencesSection.module.css";

type Props = {
  confs: ConferenceSummary[];
  loading: boolean;
};

export default function AdminConferencesSection({ confs, loading }: Props) {
  const [expandedConferenceId, setExpandedConferenceId] = useState<string | null>(
    null
  );
  const [inviteModalConferenceId, setInviteModalConferenceId] = useState<
    string | null
  >(null);
  const [inviteMode, setInviteMode] = useState<"select" | "manual" | "auto">(
    "select"
  );
  const [manualEmail, setManualEmail] = useState("");
  const [manualInviteSent, setManualInviteSent] = useState(false);
  const [autoInviteFileName, setAutoInviteFileName] = useState("");
  const [autoInviteSuccess, setAutoInviteSuccess] = useState(false);
  const [inviteLoading, setInviteLoading] = useState(false);
  const [inviteError, setInviteError] = useState("");
  const [assignModalConferenceId, setAssignModalConferenceId] = useState<
    string | null
  >(null);
  const [showAssignmentsConferenceId, setShowAssignmentsConferenceId] = useState<
    string | null
  >(null);
  const [viewSubmissionsConferenceId, setViewSubmissionsConferenceId] = useState<
    string | null
  >(null);

  const closeInviteModal = () => {
    setInviteModalConferenceId(null);
    setInviteMode("select");
    setManualEmail("");
    setManualInviteSent(false);
    setAutoInviteFileName("");
    setAutoInviteSuccess(false);
    setInviteLoading(false);
    setInviteError("");
  };

  const openInviteModal = (conferenceId: string) => {
    setInviteModalConferenceId(conferenceId);
    setInviteMode("select");
    setManualEmail("");
    setManualInviteSent(false);
    setAutoInviteFileName("");
    setAutoInviteSuccess(false);
    setInviteLoading(false);
    setInviteError("");
  };

  const handleManualInviteSend = async () => {
    const email = manualEmail.trim();
    if (!email || !inviteModalConferenceId) return;
    setInviteLoading(true);
    setInviteError("");
    try {
      await inviteReviewers(inviteModalConferenceId, { emails: [email] });
      setManualInviteSent(true);
      setManualEmail("");
      setTimeout(() => {
        setManualInviteSent(false);
      }, 2000);
    } catch {
      setInviteError("Unable to send invitation right now.");
    } finally {
      setInviteLoading(false);
    }
  };

  const handleAutoInviteUpload = async (event: ChangeEvent<HTMLInputElement>) => {
    const file = event.target.files?.[0];
    if (!file || !inviteModalConferenceId) return;
    setInviteLoading(true);
    setInviteError("");
    try {
      const text = await file.text();
      const emails = text
        .split(/\r?\n|,|;/)
        .map((item) => item.trim())
        .filter(Boolean);
      if (emails.length === 0) {
        setInviteError("No valid emails found in CSV");
        return;
      }
      await inviteReviewers(inviteModalConferenceId, { emails });
      setAutoInviteFileName(file.name);
      setAutoInviteSuccess(true);
      setTimeout(() => {
        closeInviteModal();
      }, 1200);
    } catch {
      setInviteError("Unable to upload invitations right now.");
    } finally {
      setInviteLoading(false);
    }
  };

  return (
    <>
      <section>
        <div className={styles.sectionHeader}>
          <h2 className={styles.sectionTitle}>Conferences You Administer</h2>
          <Link href="/conferences/new">
            <Button>New Conference</Button>
          </Link>
        </div>
        {loading ? (
          <p className={styles.emptyText}>Loading…</p>
        ) : confs.length === 0 ? (
          <p className={styles.emptyText}>No conferences yet.</p>
        ) : (
          <div className={styles.grid}>
            {confs.map((conf, index) => (
              <Card
                key={conf.id}
                className={`${styles.card} ${
                  expandedConferenceId === conf.id
                    ? styles.cardExpanded
                    : styles.cardDefault
                }`}
              >
                <button
                  className={styles.cardButton}
                  onClick={() =>
                    setExpandedConferenceId((prev) => (prev === conf.id ? null : conf.id))
                  }
                >
                  <div className={styles.confTitle}>{conf.title}</div>
                  <div className={styles.researchArea}>
                    {conf.researchArea}
                  </div>
                </button>
                {expandedConferenceId === conf.id && (
                  <div className={styles.expandedPanel}>
                    <div className={styles.infoText}>
                      Total Submissions:{" "}
                      <span className={styles.fontMedium}>{42 + index * 3}</span>
                    </div>
                    <div className={styles.infoText}>
                      Deadline:{" "}
                      <span className={styles.fontMedium}>
                        {new Date(
                          Date.now() + (index + 7) * 24 * 60 * 60 * 1000
                        ).toLocaleDateString()}
                      </span>
                    </div>
                    <Button
                      className={styles.fullWidthBtn}
                      onClick={(event) => {
                        event.stopPropagation();
                        openInviteModal(conf.id);
                      }}
                    >
                      Send Invitation to Reviewers
                    </Button>
                    <div className={styles.twoColGrid}>
                      <Button
                        className={styles.fullWidth}
                        variant="secondary"
                        onClick={(event) => {
                          event.stopPropagation();
                          setAssignModalConferenceId(conf.id);
                        }}
                      >
                        Assign Reviewers
                      </Button>
                      <Button
                        className={styles.fullWidth}
                        variant="secondary"
                        onClick={(event) => {
                          event.stopPropagation();
                          setShowAssignmentsConferenceId(conf.id);
                        }}
                      >
                        Show Assignments
                      </Button>
                    </div>
                  </div>
                )}
                <div className={styles.cardFooter}>
                  <Button
                    variant="secondary"
                    onClick={(event) => {
                      event.stopPropagation();
                      setViewSubmissionsConferenceId(conf.id);
                    }}
                  >
                    View Submissions
                  </Button>
                </div>
              </Card>
            ))}
          </div>
        )}
      </section>

      {inviteModalConferenceId && (
        <div
          className={styles.overlay}
          onClick={closeInviteModal}
        >
          <div
            className={styles.modal}
            onClick={(event) => event.stopPropagation()}
          >
            <div className={styles.modalHeader}>
              <h3 className={styles.modalTitle}>Send Invitation</h3>
              <Button variant="ghost" onClick={closeInviteModal}>
                Close
              </Button>
            </div>

            {inviteMode === "select" && (
              <div className={styles.modalBody}>
                <p className={styles.hint}>
                  Choose how you want to invite reviewers.
                </p>
                <div className={styles.modeButtons}>
                  <Button
                    className={styles.flex1}
                    variant="secondary"
                    disabled={inviteLoading}
                    onClick={() => setInviteMode("manual")}
                  >
                    Invite Manually
                  </Button>
                  <Button
                    className={styles.flex1}
                    disabled={inviteLoading}
                    onClick={() => setInviteMode("auto")}
                  >
                    Invite Automatically
                  </Button>
                </div>
              </div>
            )}

            {inviteMode === "manual" && (
              <div className={styles.modalBody}>
                <label className={styles.label}>Reviewer Email</label>
                <input
                  type="email"
                  value={manualEmail}
                  onChange={(event) => setManualEmail(event.target.value)}
                  placeholder="reviewer@example.com"
                  className={styles.emailInput}
                />
                <div className={styles.sendRow}>
                  <Button onClick={handleManualInviteSend} disabled={inviteLoading}>
                    {inviteLoading ? "Sending..." : "Send Invite"}
                  </Button>
                  {manualInviteSent && (
                    <span className={styles.successMark}>✓</span>
                  )}
                </div>
              </div>
            )}

            {inviteMode === "auto" && (
              <div className={styles.modalBody}>
                {!autoInviteSuccess ? (
                  <>
                    <label className={styles.label}>
                      Upload reviewer CSV
                    </label>
                    <input
                      type="file"
                      accept=".csv"
                      disabled={inviteLoading}
                      onChange={handleAutoInviteUpload}
                      className={styles.fileInput}
                    />
                  </>
                ) : (
                  <div className={styles.successBox}>
                    <div className={styles.bigCheckmark}>✓</div>
                    <div className={styles.successMsg}>
                      All invitations sent
                    </div>
                    {autoInviteFileName && (
                      <div className={styles.successHint}>
                        {autoInviteFileName} uploaded successfully
                      </div>
                    )}
                  </div>
                )}
              </div>
            )}
            {inviteError && (
              <p className={styles.errorText}>{inviteError}</p>
            )}
          </div>
        </div>
      )}

      {assignModalConferenceId && (
        <AssignReviewersModal
          conferenceId={assignModalConferenceId}
          onClose={() => setAssignModalConferenceId(null)}
        />
      )}

      {showAssignmentsConferenceId && (
        <ShowAssignmentsModal
          conferenceId={showAssignmentsConferenceId}
          onClose={() => setShowAssignmentsConferenceId(null)}
        />
      )}

      {viewSubmissionsConferenceId && (
        <ViewSubmissionsModal
          conferenceId={viewSubmissionsConferenceId}
          onClose={() => setViewSubmissionsConferenceId(null)}
        />
      )}
    </>
  );
}
