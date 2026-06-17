"use client";
import AppShell from "@/components/layout/AppShell";
import Card from "@/components/ui/Card";
import Input from "@/components/ui/Input";
import Button from "@/components/ui/Button";
import { useState, useEffect } from "react";
import { submitReview, getPaperDetail, type PaperDetail } from "@/lib/api";
import { useParams, useRouter, useSearchParams } from "next/navigation";
import { API_BASE_URL } from "@/lib/api";
import styles from "./page.module.css";

const SUBMISSION_PATH = "/api/submission";

export default function ReviewSubmissionPage() {
  const params = useParams<{ assignmentId: string }>();
  const assignmentId = params.assignmentId;
  const router = useRouter();
  const searchParams = useSearchParams();
  const paperId = searchParams.get("paperId") ?? "";

  const [paper, setPaper] = useState<PaperDetail | null>(null);
  const [form, setForm] = useState({
    score: 8,
    confidence: "HIGH",
    recommendation: "ACCEPT" as "ACCEPT" | "REJECT" | "REVISE",
    comments: ""
  });
  const [loading, setLoading] = useState(false);
  const [submitted, setSubmitted] = useState(false);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    if (paperId) {
      getPaperDetail(paperId).then(setPaper).catch(console.error);
    }
  }, [paperId]);

  async function handleSubmit(e: React.FormEvent) {
    e.preventDefault();
    setLoading(true);
    setError(null);
    try {
      await submitReview({
        assignmentId,
        score: form.score,
        confidence: form.confidence,
        recommendation: form.recommendation,
        comments: form.comments
      });
      setSubmitted(true);
      setTimeout(() => router.push("/reviewer"), 1200);
    } catch (err: any) {
      setError(err.message ?? "Failed to submit review");
    } finally {
      setLoading(false);
    }
  }

  if (submitted) {
    return (
      <AppShell>
        <div className={styles.successWrapper}>
          <div className={styles.checkCircle}>
            <span className={styles.checkIcon}>✓</span>
          </div>
          <p className={styles.successMsg}>Review submitted</p>
          <p className={styles.redirectText}>Redirecting to dashboard…</p>
        </div>
      </AppShell>
    );
  }

  return (
    <AppShell>
      <h1 className={styles.pageTitle}>Submit review</h1>

      {paper && (
        <Card className={styles.paperCard}>
          <h2 className={styles.paperTitle}>{paper.title}</h2>
          {paper.abstractText && (
            <p className={styles.abstract}>{paper.abstractText}</p>
          )}
          <a
            href={`${API_BASE_URL}${SUBMISSION_PATH}/papers/${paper.id}/file`}
            target="_blank"
            rel="noopener noreferrer"
            className={styles.pdfLink}
          >
            📄 View PDF
          </a>
        </Card>
      )}

      <Card className={styles.card}>
        <form className={styles.form} onSubmit={handleSubmit}>
          <Input
            label="Score (1–10)"
            type="number"
            min={1}
            max={10}
            value={form.score}
            onChange={(e) => setForm({ ...form, score: Number(e.target.value) })}
          />
          <Input
            label="Confidence"
            value={form.confidence}
            onChange={(e) => setForm({ ...form, confidence: e.target.value })}
          />
          <label className={styles.labelWrapper}>
            <span className={styles.labelText}>Recommendation</span>
            <select
              className={styles.select}
              value={form.recommendation}
              onChange={(e) =>
                setForm({
                  ...form,
                  recommendation: e.target.value as "ACCEPT" | "REJECT" | "REVISE"
                })
              }
            >
              <option value="ACCEPT">Accept</option>
              <option value="REJECT">Reject</option>
              <option value="REVISE">Revise</option>
            </select>
          </label>
          <label className={styles.labelWrapper}>
            <span className={styles.labelText}>Comments</span>
            <textarea
              className={styles.textarea}
              value={form.comments}
              onChange={(e) => setForm({ ...form, comments: e.target.value })}
            />
          </label>
          {error && <p className={styles.errorText}>{error}</p>}
          <Button type="submit" disabled={loading}>
            {loading ? "Submitting…" : "Submit review"}
          </Button>
        </form>
      </Card>
    </AppShell>
  );
}
