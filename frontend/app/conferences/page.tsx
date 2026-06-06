"use client";

import AppShell from "@/components/layout/AppShell";
import Card from "@/components/ui/Card";
import Button from "@/components/ui/Button";
import { useEffect, useState } from "react";
import { listConferences, type ConferenceSummary } from "@/lib/api";
import { useRouter } from "next/navigation";
import styles from "./page.module.css";

export default function ConferencesPage() {
  const router = useRouter();
  const [confs, setConfs] = useState<ConferenceSummary[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    listConferences({ status: "OPEN", page: 1, limit: 20 })
      .then((res) => setConfs(res.data))
      .finally(() => setLoading(false));
  }, []);

  return (
    <AppShell>
      <div className={styles.pageHeader}>
        <h1 className={styles.pageTitle}>Conferences</h1>
        {/* <Link href="/conferences/new">
          <Button>New conference</Button>
        </Link> */}
      </div>
      {loading ? (
        <p className={styles.statusText}>Loading...</p>
      ) : confs.length === 0 ? (
        <p className={styles.statusText}>Sorry, no new conference at this moment.</p>
      ) : (
        <div className={styles.confGrid}>
          {confs.map((conf) => (
            <Card key={conf.id}>
              <div className={styles.confTitle}>{conf.title}</div>
              <div className={styles.researchArea}>{conf.researchArea}</div>
              <div className={styles.cardFooter}>
                <Button
                  variant="secondary"
                  onClick={() => router.push(`/conferences/${conf.id}/submit`)}
                >
                  Submit Paper
                </Button>
              </div>
            </Card>
          ))}
        </div>
      )}
    </AppShell>
  );
}
