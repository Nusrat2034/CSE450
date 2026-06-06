"use client";

import AppShell from "@/components/layout/AppShell";
import Card from "@/components/ui/Card";
import Input from "@/components/ui/Input";
import Button from "@/components/ui/Button";
import ResultCard from "@/components/ui/ResultCard";
import { useState } from "react";
import { submitPaper } from "@/lib/api";
import { useParams, useRouter } from "next/navigation";
import styles from "./page.module.css";

export default function SubmitPaperPage() {
  const params = useParams<{ id: string }>();
  const router = useRouter();

  const [form, setForm] = useState({ title: "", abstract: "", researchArea: "" });
  const [loading, setLoading] = useState(false);
  const [submitted, setSubmitted] = useState(false);
  const [error, setError] = useState<string | null>(null);

  async function handleSubmit(e: React.FormEvent) {
    e.preventDefault();
    setLoading(true);
    setError(null);
    try {
      const userId = localStorage.getItem("userId") ?? "";
      console.log("got the user id "+ userId );
      await submitPaper({
        conferenceId: params.id,
        userId,
        title: form.title,
        abstract: form.abstract,
        authors: [],
        researchArea: form.researchArea
      });
      setSubmitted(true);
    } catch (err: any) {
      setError(err.message ?? "Failed to submit paper.");
    } finally {
      setLoading(false);
    }
  }

  if (submitted) {
    return (
      <AppShell>
        <h1 className={styles.pageTitle}>Submit paper</h1>
        <div className={styles.resultWrapper}>
          <ResultCard
            success
            message="Paper submitted successfully!"
            onFinish={() => router.push("/")}
          />
        </div>
      </AppShell>
    );
  }

  return (
    <AppShell>
      <h1 className={styles.pageTitle}>Submit paper</h1>

      {error ? (
        <div className={styles.resultWrapper}>
          <ResultCard
            success={false}
            message={error}
            onFinish={() => setError(null)}
          />
        </div>
      ) : (
        <Card className={styles.card}>
          <form className={styles.form} onSubmit={handleSubmit}>
            <Input
              label="Title"
              value={form.title}
              onChange={(e) => setForm({ ...form, title: e.target.value })}
              required
            />
            <label className={styles.labelWrapper}>
              <span className={styles.labelText}>Abstract</span>
              <textarea
                className={styles.textarea}
                value={form.abstract}
                onChange={(e) => setForm({ ...form, abstract: e.target.value })}
              />
            </label>
            <Input
              label="Research Area"
              value={form.researchArea}
              onChange={(e) => setForm({ ...form, researchArea: e.target.value })}
            />
            <Button type="submit" disabled={loading}>
              {loading ? "Submitting…" : "Submit"}
            </Button>
          </form>
        </Card>
      )}
    </AppShell>
  );
}
