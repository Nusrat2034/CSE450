"use client";

import { useEffect, useState } from "react";
import Button from "@/components/ui/Button";
import {
  getConferenceSubmissions,
  getCopyChecksByConference,
  type ConferenceSubmissionsResponse,
  type CheckResult,
} from "@/lib/api";
import styles from "./ViewSubmissionsModal.module.css";

type Props = {
  conferenceId: string;
  onClose: () => void;
};

const STATUS_LABELS: Record<string, string> = {
  SUBMITTED: "Submitted",
  UNDER_REVIEW: "Under Review",
  ACCEPTED: "Accepted",
  REJECTED: "Rejected",
  REVISION_REQUIRED: "Revision Required",
};

const STATUS_CLASS: Record<string, string> = {
  SUBMITTED: styles.statusSlate,
  UNDER_REVIEW: styles.statusBlue,
  ACCEPTED: styles.statusEmerald,
  REJECTED: styles.statusRose,
  REVISION_REQUIRED: styles.statusAmber,
};

export default function ViewSubmissionsModal({ conferenceId, onClose }: Props) {
  const [data, setData] = useState<ConferenceSubmissionsResponse | null>(null);
  const [checkMap, setCheckMap] = useState<Record<string, CheckResult>>({});
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    setLoading(true);
    setError("");
    Promise.all([
      getConferenceSubmissions(conferenceId),
      getCopyChecksByConference(conferenceId).catch(() => ({ results: [] })),
    ])
      .then(([submissionsData, checkData]) => {
        setData(submissionsData);
        const map: Record<string, CheckResult> = {};
        (checkData.results ?? []).forEach((r) => {
          map[r.paperId] = r;
        });
        setCheckMap(map);
      })
      .catch(() => setError("Unable to load submissions."))
      .finally(() => setLoading(false));
  }, [conferenceId]);

  return (
    <div
      className={styles.overlay}
      onClick={onClose}
    >
      <div
        className={styles.modal}
        onClick={(e) => e.stopPropagation()}
      >
        <div className={styles.modalHeader}>
          <h3 className={styles.modalTitle}>
            Submissions
            {data && (
              <span className={styles.paperCount}>
                ({data.totalPapers} paper{data.totalPapers !== 1 ? "s" : ""})
              </span>
            )}
          </h3>
          <Button variant="ghost" onClick={onClose}>
            Close
          </Button>
        </div>

        {loading ? (
          <p className={styles.statusText}>Loading submissions…</p>
        ) : error ? (
          <p className={styles.errorText}>{error}</p>
        ) : !data || data.papers.length === 0 ? (
          <p className={styles.statusText}>No papers submitted yet.</p>
        ) : (
          <div className={styles.tableWrapper}>
            <table className={styles.table}>
              <thead className={styles.thead}>
                <tr>
                  <th className={styles.th}>Paper Title</th>
                  <th className={styles.th}>Status</th>
                  <th className={styles.thCenter}>Reviews</th>
                  <th className={styles.thCenter}>Avg Score</th>
                  <th className={styles.th}>Copy Check</th>
                </tr>
              </thead>
              <tbody>
                {data.papers.map((paper) => (
                  <tr key={paper.paperId} className={styles.tableRow}>
                    <td className={styles.tdTitle}>{paper.paperTitle}</td>
                    <td className={styles.td}>
                      <span
                        className={`${styles.statusBadge} ${
                          STATUS_CLASS[paper.status] ?? styles.statusSlate
                        }`}
                      >
                        {STATUS_LABELS[paper.status] ?? paper.status}
                      </span>
                    </td>
                    <td className={styles.tdCenter}>
                      {paper.reviewerCount}
                    </td>
                    <td className={styles.tdCenterBold}>
                      {paper.reviewerCount === 0 ? (
                        <span className={styles.muted}>—</span>
                      ) : (
                        paper.averageScore.toFixed(1)
                      )}
                    </td>
                    <td className={styles.td}>
                      {checkMap[paper.paperId]?.copyCheckerStatus ?? (
                        <span className={styles.muted}>—</span>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  );
}
