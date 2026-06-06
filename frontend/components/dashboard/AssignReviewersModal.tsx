"use client";

import { useEffect, useMemo, useState } from "react";
import Button from "@/components/ui/Button";
import {
  assignReviewers,
  getAssignments,
  manualAssignReviewer,
  type ConferenceAssignmentsResponse,
  type PaperAssignmentSummary,
} from "@/lib/api";
import styles from "./AssignReviewersModal.module.css";

type Props = {
  conferenceId: string;
  onClose: () => void;
};

type AssignMode = "select" | "manual" | "auto";

export default function AssignReviewersModal({ conferenceId, onClose }: Props) {
  const [assignMode, setAssignMode] = useState<AssignMode>("select");
  const [assignmentState, setAssignmentState] = useState<ConferenceAssignmentsResponse | null>(
    null
  );
  const [paperEmails, setPaperEmails] = useState<Record<string, string>>({});
  const [rowSuccess, setRowSuccess] = useState<Record<string, boolean>>({});
  const [autoAssigned, setAutoAssigned] = useState(false);
  const [loading, setLoading] = useState(true);
  const [assignLoading, setAssignLoading] = useState(false);
  const [error, setError] = useState("");

  const refreshAssignments = async () => {
    setLoading(true);
    setError("");
    try {
      const data = await getAssignments(conferenceId);
      setAssignmentState(data);
    } catch {
      setError("Unable to load assignments.");
      setAssignmentState(null);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    void refreshAssignments();
  }, [conferenceId]);

  const papers: PaperAssignmentSummary[] = assignmentState?.assignments ?? [];
  const totalInvitationsAccepted = useMemo(() => {
    const unique = new Set<string>();
    papers.forEach((paper) => {
      paper.reviewers.forEach((reviewer) => unique.add(reviewer.reviewerId));
    });
    return unique.size;
  }, [papers]);

  const hasManualData = useMemo(
    () => papers.length > 0,
    [papers.length]
  );

  const handleAssignManually = async (paperId: string) => {
    const email = (paperEmails[paperId] ?? "").trim();
    if (!email) return;
    setError("");
    try {
      await manualAssignReviewer(paperId, email);
      setPaperEmails((prev) => ({ ...prev, [paperId]: "" }));
      setRowSuccess((prev) => ({ ...prev, [paperId]: true }));
      setTimeout(() => setRowSuccess((prev) => ({ ...prev, [paperId]: false })), 2000);
      await refreshAssignments();
    } catch {
      setError("Unable to assign reviewer.");
    }
  };

  const handleAutoAssign = async () => {
    setAssignLoading(true);
    setError("");
    try {
      await assignReviewers(conferenceId);
      await refreshAssignments();
      setAutoAssigned(true);
    } catch {
      setError("Unable to assign reviewers.");
      setAutoAssigned(false);
    } finally {
      setAssignLoading(false);
    }
  };

  return (
    <div
      className={styles.overlay}
      onClick={onClose}
    >
      <div
        className={styles.modal}
        onClick={(event) => event.stopPropagation()}
      >
        <div className={styles.modalHeader}>
          <h3 className={styles.modalTitle}>Assign Reviewers</h3>
          <Button variant="ghost" onClick={onClose}>
            Close
          </Button>
        </div>

        <div className={styles.invitationsText}>
          Total Invitations Accepted:{" "}
          <span className={styles.fontMedium}>{totalInvitationsAccepted}</span>
        </div>
        {error && <p className={styles.errorText}>{error}</p>}

        {assignMode === "select" && (
          <div className={styles.modeButtons}>
            <Button
              className={styles.flex1}
              variant="secondary"
              onClick={() => setAssignMode("manual")}
            >
              Assign Manually
            </Button>
            <Button className={styles.flex1} onClick={() => setAssignMode("auto")}>
              Assign Automatically
            </Button>
          </div>
        )}

        {assignMode === "manual" && (
          <div className={styles.manualSection}>
            <div className={styles.tableWrapper}>
              <table className={styles.table}>
                <thead className={styles.thead}>
                  <tr>
                    <th className={styles.th}>Paper Title</th>
                    <th className={styles.th}>Reviewer Email</th>
                    <th className={styles.th}>Action</th>
                    <th className={styles.th}>Assignments</th>
                  </tr>
                </thead>
                <tbody>
                  {loading ? (
                    <tr>
                      <td className={styles.loadingCell} colSpan={4}>
                        Loading assignments...
                      </td>
                    </tr>
                  ) : hasManualData ? (
                    papers.map((paper) => (
                      <tr key={paper.paperId} className={styles.tableRow}>
                        <td className={styles.td}>{paper.paperTitle}</td>
                        <td className={styles.td}>
                          <input
                            type="email"
                            value={paperEmails[paper.paperId] ?? ""}
                            onChange={(event) =>
                              setPaperEmails((prev) => ({
                                ...prev,
                                [paper.paperId]: event.target.value,
                              }))
                            }
                            placeholder="reviewer@example.com"
                            className={styles.emailInput}
                          />
                        </td>
                        <td className={styles.td}>
                          <div className={styles.actionCell}>
                            <Button onClick={() => handleAssignManually(paper.paperId)}>
                              Assign
                            </Button>
                            {rowSuccess[paper.paperId] && (
                              <span className={styles.successMark}>
                                ✓
                              </span>
                            )}
                          </div>
                        </td>
                        <td className={styles.td}>
                          Total Assigned:{" "}
                          <span className={styles.fontMedium}>{paper.reviewers.length}</span>
                        </td>
                      </tr>
                    ))
                  ) : (
                    <tr>
                      <td className={styles.loadingCell} colSpan={4}>
                        No papers available.
                      </td>
                    </tr>
                  )}
                </tbody>
              </table>
            </div>
          </div>
        )}

        {assignMode === "auto" && (
          <div className={styles.autoSection}>
            {!autoAssigned ? (
              <Button onClick={handleAutoAssign} disabled={assignLoading}>
                {assignLoading ? "Assigning..." : "Run CSP Assignment"}
              </Button>
            ) : (
              <div className={styles.assignedBanner}>
                <span className={styles.bigCheckmark}>✓</span>
                <span className={styles.assignedText}>
                  Assigned
                </span>
              </div>
            )}
          </div>
        )}
      </div>
    </div>
  );
}
