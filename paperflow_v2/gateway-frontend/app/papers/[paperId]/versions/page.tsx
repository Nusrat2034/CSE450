"use client";
import AppShell from "@/components/layout/AppShell";
import Card from "@/components/ui/Card";
import { useEffect, useState } from "react";
import { getPaperVersions, type PaperVersionsResponse } from "@/lib/api";
import { useParams } from "next/navigation";

export default function PaperVersionsPage() {
  const params = useParams<{ paperId: string }>();
  const paperId = params.paperId;
  const [data, setData] = useState<PaperVersionsResponse | null>(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    if (paperId) {
      getPaperVersions(paperId)
        .then(setData)
        .catch(console.error)
        .finally(() => setLoading(false));
    }
  }, [paperId]);

  return (
    <AppShell>
      <h1 style={{ marginBottom: "1.5rem", fontSize: "1.5rem", fontWeight: 700 }}>
        Paper Versions
      </h1>
      {loading ? (
        <p>Loading…</p>
      ) : !data || data.versions.length === 0 ? (
        <p>No versions found.</p>
      ) : (
        <div style={{ display: "flex", flexDirection: "column", gap: "1rem" }}>
          {data.versions.map((v) => (
            <Card key={v.contentId}>
              <div><strong>Version {v.version}</strong></div>
              <div style={{ color: "#6b7280", fontSize: "0.875rem" }}>
                Uploaded: {new Date(v.uploadedAt).toLocaleString()}
              </div>
              {v.fileUrl && (
                <a href={v.fileUrl} target="_blank" rel="noopener noreferrer"
                   style={{ color: "#2563eb", textDecoration: "underline" }}>
                  View PDF
                </a>
              )}
            </Card>
          ))}
        </div>
      )}
    </AppShell>
  );
}
