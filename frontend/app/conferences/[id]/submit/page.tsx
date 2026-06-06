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
  const [file, setFile] = useState<File | null>(null);
  const [loading, setLoading] = useState(false);
  const [submitted, setSubmitted] = useState(false);
  const [error, setError] = useState<string | null>(null);

  async function handleSubmit(e: React.FormEvent) {
    e.preventDefault();
    setLoading(true);
    setError(null);
    try {
      if (!file) {
        throw new Error("Please select a PDF file to upload.");
      }
      const userId = localStorage.getItem("userId") ?? "";

      const formData = new FormData();
      formData.append("conferenceId", params.id);
      formData.append("userId", userId);
      formData.append("title", form.title);
      formData.append("abstractText", form.abstract);
      formData.append("researchArea", form.researchArea);
      formData.append("file", file);

      await submitPaper(formData);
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
            <label className={styles.labelWrapper}>
              <span className={styles.labelText}>Upload PDF</span>
              <input
                type="file"
                accept="application/pdf"
                onChange={(e) => {
                  if (e.target.files && e.target.files[0]) {
                    setFile(e.target.files[0]);
                  }
                }}
                required
              />
            </label>
            <Button type="submit" disabled={loading}>
              {loading ? "Submitting…" : "Submit"}
            </Button>
          </form>
        </Card>
      )}
    </AppShell>
  );
}
