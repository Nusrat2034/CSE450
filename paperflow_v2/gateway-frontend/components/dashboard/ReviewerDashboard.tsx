"use client";

import { useEffect, useState } from "react";
import Button from "@/components/ui/Button";
import Link from "next/link";
import {
  getReviewerDashboard,
  type ReviewerDashboardPaper,
} from "@/lib/api";
import styles from "./ReviewerDashboard.module.css";

type Props = {
  userId: string;
};

export default function ReviewerDashboard({ userId }: Props) {
  const [papers, setPapers] = useState<ReviewerDashboardPaper[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    if (!userId) {
      setPapers([]);
      setLoading(false);
      return;
    }

    setLoading(true);
    setError("");
    getReviewerDashboard(userId)
      .then((res) => setPapers(res.papers))
      .catch(() => setError("Unable to load reviewer dashboard."))
      .finally(() => setLoading(false));
  }, [userId]);

  return (
    <section>
      <div className={styles.sectionHeader}>
        <h2 className={styles.sectionTitle}>Conferences You Review</h2>
        <Link href="/reviewer">
          <Button variant="secondary">All Assignments</Button>
        </Link>
      </div>

      {loading ? (
        <p className={styles.statusText}>Loading…</p>
      ) : error ? (
        <p className={styles.statusText}>{error}</p>
      ) : papers.length === 0 ? (
        <p className={styles.statusText}>No review assignments yet.</p>
      ) : (
        <div className={styles.tableWrapper}>
          <table className={styles.table}>
            <thead className={styles.thead}>
              <tr>
                <th className={styles.th}>Conference</th>
                <th className={styles.th}>Paper Title</th>
              </tr>
            </thead>
            <tbody>
              {papers.map((paper) => (
                <tr key={`${paper.conferenceId}-${paper.paperId}`} className={styles.tableRow}>
                  <td className={styles.td}>{paper.conferenceTitle}</td>
                  <td className={styles.td}>{paper.paperTitle}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </section>
  );
}
