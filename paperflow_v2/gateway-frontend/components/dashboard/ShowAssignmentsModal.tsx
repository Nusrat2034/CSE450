"use client";

import { useEffect, useState } from "react";
import Button from "@/components/ui/Button";
import {
  getAssignments,
  type ConferenceAssignmentsResponse,
} from "@/lib/api";
import styles from "./ShowAssignmentsModal.module.css";

type Props = {
  conferenceId: string;
  onClose: () => void;
};

export default function ShowAssignmentsModal({ conferenceId, onClose }: Props) {
  const [assignmentState, setAssignmentState] =
    useState<ConferenceAssignmentsResponse | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    const load = async () => {
      setLoading(true);
      setError("");
      try {
        const data = await getAssignments(conferenceId);
        setAssignmentState(data);
      } catch {
        setError("Unable to load assignments.");
      } finally {
        setLoading(false);
      }
    };
    void load();
  }, [conferenceId]);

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
          <h3 className={styles.modalTitle}>Reviewer Assignments</h3>
          <Button variant="ghost" onClick={onClose}>
            Close
          </Button>
        </div>

        {loading ? (
          <p className={styles.statusText}>Loading assignments...</p>
        ) : error ? (
          <p className={styles.errorText}>{error}</p>
        ) : (
          <div className={styles.paperList}>
            {(assignmentState?.assignments ?? []).map((paper) => (
              <div
                key={paper.paperId}
                className={styles.paperCard}
              >
                <div className={styles.paperTitle}>
                  {paper.paperTitle}
                </div>

                {paper.reviewers.length > 0 ? (
                  <ol className={styles.reviewerList}>
                    {paper.reviewers.map((reviewer, index) => (
                      <li key={`${paper.paperId}-${reviewer.reviewerId}-${index}`}>
                        {reviewer.reviewerEmail}
                      </li>
                    ))}
                  </ol>
                ) : (
                  <p className={styles.noReviewers}>No reviewers assigned yet.</p>
                )}

                <div className={styles.totalCount}>
                  Total persons assigned:{" "}
                  <span className={styles.fontMedium}>{paper.reviewers.length}</span>
                </div>
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  );
}
