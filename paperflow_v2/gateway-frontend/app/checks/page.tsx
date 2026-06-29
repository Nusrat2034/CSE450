"use client";
import AppShell from "@/components/layout/AppShell";
import Card from "@/components/ui/Card";
import Button from "@/components/ui/Button";
import Input from "@/components/ui/Input";
import { useState } from "react";
import { getCopyCheckResult, runCopyCheck, type CheckResult } from "@/lib/api";

export default function CopyCheckPage() {
  const [paperId, setPaperId] = useState("");
  const [result, setResult] = useState<CheckResult | null>(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  async function handleLookup() {
    if (!paperId.trim()) return;
    setLoading(true);
    setError("");
    setResult(null);
    try {
      const data = await getCopyCheckResult(paperId.trim());
      setResult(data);
    } catch {
      setError("No check found for this paper ID.");
    } finally {
      setLoading(false);
    }
  }

  async function handleRun() {
    if (!paperId.trim()) return;
    setLoading(true);
    setError("");
    try {
      const data = await runCopyCheck(paperId.trim());
      setResult(data);
    } catch {
      setError("Failed to run copy check.");
    } finally {
      setLoading(false);
    }
  }

  return (
    <AppShell>
      <h1 style={{ marginBottom: "1.5rem", fontSize: "1.5rem", fontWeight: 700 }}>
        Copy Check
      </h1>
      <Card>
        <div style={{ display: "flex", flexDirection: "column", gap: "1rem" }}>
          <Input
            label="Paper ID"
            value={paperId}
            onChange={(e) => setPaperId(e.target.value)}
            placeholder="Enter paper UUID"
          />
          <div style={{ display: "flex", gap: "0.75rem" }}>
            <Button onClick={handleLookup} disabled={loading}>
              {loading ? "Loading…" : "Look Up"}
            </Button>
            <Button variant="secondary" onClick={handleRun} disabled={loading}>
              Run Check
            </Button>
          </div>
          {error && <p style={{ color: "#ef4444" }}>{error}</p>}
        </div>
      </Card>

      {result && (
        <div style={{ marginTop: "1.5rem" }}>
          <Card>
            <div style={{ display: "flex", flexDirection: "column", gap: "0.5rem" }}>
              <div><strong>Paper ID:</strong> {result.paperId}</div>
              <div><strong>Copy Check:</strong> {result.copyCheckerStatus ?? "—"}</div>
              <div><strong>Self-Referral:</strong> {result.selfReferralStatus ?? "—"}</div>
              {result.linkToCopyCheckerReport && (
                <a href={result.linkToCopyCheckerReport} target="_blank" rel="noopener noreferrer"
                   style={{ color: "#2563eb", textDecoration: "underline" }}>
                  View Report
                </a>
              )}
            </div>
          </Card>
        </div>
      )}
    </AppShell>
  );
}
