"use client";

import AppShell from "@/components/layout/AppShell";
import Card from "@/components/ui/Card";
import Input from "@/components/ui/Input";
import Button from "@/components/ui/Button";
import { useState } from "react";
import { createConference } from "@/lib/api";
import { useRouter } from "next/navigation";
import styles from "./page.module.css";

export default function NewConferencePage() {
  const router = useRouter();
  const [form, setForm] = useState({
    title: "",
    acronym: "",
    researchArea: "",
    startDate: "",
    endDate: "",
    submissionDeadline: "",
    venue: "",
    submissionType: "DOUBLE_BLIND"
  });
  const [loading, setLoading] = useState(false);
  const [message, setMessage] = useState<string | null>(null);

  async function handleSubmit(e: React.FormEvent) {
    e.preventDefault();
    setLoading(true);
    setMessage(null);

    if (!form.startDate || !form.endDate || !form.submissionDeadline) {
      setMessage("Please provide date and time for all fields.");
      setLoading(false);
      return;
    }

    const parseDate = (value: string) => {
      const date = new Date(value);
      if (Number.isNaN(date.getTime())) {
        throw new Error("Invalid date/time format. Please select both date and time.");
      }
      return date.toISOString();
    };

    try {
      const chairId = localStorage.getItem("userId") ?? "";
      const res = await createConference({
        chairId,
        title: form.title,
        acronym: form.acronym,
        researchArea: form.researchArea,
        startDate: parseDate(form.startDate),
        endDate: parseDate(form.endDate),
        submissionDeadline: parseDate(form.submissionDeadline),
        venue: form.venue,
        submissionType: form.submissionType
      });
      setMessage(`Created conference `);
      setTimeout(() => router.push("/conferences"), 1200);
    } catch (err: any) {
      setMessage(err?.message ?? "Failed to create conference");
    } finally {
      setLoading(false);
    }
  }

  return (
    <AppShell>
      <h1 className={styles.pageTitle}>Create conference</h1>
      <Card className={styles.card}>
        <form className={styles.form} onSubmit={handleSubmit}>
          <Input
            label="Title"
            value={form.title}
            onChange={(e) => setForm({ ...form, title: e.target.value })}
            required
          />
          <Input
            label="Acronym"
            value={form.acronym}
            onChange={(e) => setForm({ ...form, acronym: e.target.value })}
          />
          <Input
            label="Research area"
            value={form.researchArea}
            onChange={(e) => setForm({ ...form, researchArea: e.target.value })}
          />
          <Input
            label="Start date & time"
            type="datetime-local"
            step="60"
            value={form.startDate}
            onChange={(e) => setForm({ ...form, startDate: e.target.value })}
            onClick={(e) => (e.target as HTMLInputElement).showPicker?.()}
            required
          />
          <Input
            label="End date & time"
            type="datetime-local"
            step="60"
            value={form.endDate}
            onChange={(e) => setForm({ ...form, endDate: e.target.value })}
            onClick={(e) => (e.target as HTMLInputElement).showPicker?.()}
            required
          />
          <Input
            label="Paper submission deadline"
            type="datetime-local"
            step="60"
            value={form.submissionDeadline}
            onChange={(e) => setForm({ ...form, submissionDeadline: e.target.value })}
            onClick={(e) => (e.target as HTMLInputElement).showPicker?.()}
            required
          />
          <Input
            label="Venue"
            value={form.venue}
            onChange={(e) => setForm({ ...form, venue: e.target.value })}
          />

          <div className={styles.field}>
          <label className={styles.label}>Submission type</label>
          <select
            value={form.submissionType}
            onChange={(e) => setForm({ ...form, submissionType: e.target.value })}
            className={styles.select}
          >
            <option value="DOUBLE_BLIND">Double-blind</option>
            <option value="SINGLE_BLIND">Single-blind</option>
          </select>
        </div>


          {message && (
            <p className={styles.message}>{message}</p>
          )}
          <Button type="submit" disabled={loading}>
            {loading ? "Creating..." : "Create"}
          </Button>
        </form>
      </Card>
    </AppShell>
  );
}
