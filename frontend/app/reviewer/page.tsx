"use client";

import AppShell from "@/components/layout/AppShell";
import Card from "@/components/ui/Card";
import Link from "next/link";
import Button from "@/components/ui/Button";
import { useEffect, useState } from "react";
import { getPendingReviews, type PendingReviewsResponse } from "@/lib/api";
import styles from "./page.module.css";

export default function ReviewerDashboardPage() {
  const [data, setData] = useState<PendingReviewsResponse | null>(null);

  useEffect(() => {
    const reviewerId = typeof window !== "undefined"
      ? localStorage.getItem("userId") ?? ""
      : "";
    if (!reviewerId) return;
    getPendingReviews(reviewerId).then(setData).catch(console.error);
  }, []);

  return (
    <AppShell>
      <h1 className={styles.pageTitle}>Reviewer dashboard</h1>
      <div className={styles.assignmentList}>
        {!data || data.assignments.length === 0 ? (
          <p className={styles.emptyText}>No assignments.</p>
        ) : (
          data.assignments.map((a) => (
            <Card key={a.assignmentId} className={styles.cardInner}>
              <div>
                <div className={styles.paperTitle}>{a.paperTitle}</div>
                <div className={styles.paperMeta}>
                  Deadline: {a.deadline} · Status: {a.status}
                </div>
              </div>
              {/* <Link href={`/reviewer/assignments/${a.assignmentId}`}>
                <Button variant="secondary">Review</Button>
              </Link> */}
              <Link href={`/reviewer/assignments/${a.assignmentId}?paperId=${a.paperId}`}>
                <Button variant="secondary">Review</Button>
              </Link>
            </Card>
          ))
        )}
      </div>
    </AppShell>
  );
}
