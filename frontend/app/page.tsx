"use client";

import AppShell from "@/components/layout/AppShell";
import Card from "@/components/ui/Card";
import Button from "@/components/ui/Button";
import AdminConferencesSection from "@/components/dashboard/AdminConferencesSection";
import ReviewerDashboard from "@/components/dashboard/ReviewerDashboard";
import Link from "next/link";
import { useEffect, useState } from "react";
import {
  listConferences,
  listIndividualPapers,
  type ConferenceSummary,
  type PaperSummary,
} from "@/lib/api";
import styles from "./page.module.css";

function PublicLanding() {
  const [confs, setConfs] = useState<ConferenceSummary[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    listConferences({ page: 1, limit: 20 })
      .then((res) => setConfs(res.data))
      .catch(() => setConfs([]))
      .finally(() => setLoading(false));
  }, []);

  return (
    <div className={styles.landing}>
      <header className={styles.landingHeader}>
        <div className={styles.landingBrand}>Paperflow CMS</div>
        <div className={styles.headerActions}>
          <Link href="/auth/login">
            <Button variant="secondary">Log in</Button>
          </Link>
          <Link href="/auth/signup">
            <Button>Sign up</Button>
          </Link>
        </div>
      </header>

      <main className={styles.landingMain}>
        <h1 className={styles.landingTitle}>
          Upcoming Conferences
        </h1>
        <p className={styles.landingSubtitle}>
          Browse open conferences. Log in to submit papers, review assignments,
          or manage your conference.
        </p>

        {loading ? (
          <p className={styles.statusText}>Loading...</p>
        ) : confs.length === 0 ? (
          <p className={styles.statusText}>
            No conferences available right now.
          </p>
        ) : (
          <div className={styles.confGrid}>
            {confs.map((conf) => (
              <Card key={conf.id}>
                <div className={styles.confId}>{conf.id}</div>
                <div className={styles.confTitle}>{conf.title}</div>
                <p className={styles.confHint}>
                  Log in to submit a paper or manage this conference.
                </p>
              </Card>
            ))}
          </div>
        )}
      </main>
    </div>
  );
}

function ProfileDashboard({email}: {email: string;roles: string[];}) {  // parameters wont come
  /*
  and why that is ? some one can both be an admin of a conference and author in another conference
  we will show two divs , one where his created conferences will be shown(the lower div) , the upper div will show his participated conferences
  */
  const [confs, setConfs] = useState<ConferenceSummary[]>([]);
  const [individualPaper,setIndividualPaper]=useState<PaperSummary[]>([]);
  const [userId, setUserId] = useState("");
  const [loading, setLoading] = useState(true);

  // const isChair = roles.includes("CHAIR");
  // const isReviewer = roles.includes("REVIEWER");
  const username:string = email.split("@")[0];
  useEffect(() => {
    const currentUserId = localStorage.getItem("userId") ?? "";
    setUserId(currentUserId);
    const promises: Promise<void>[] = [];

    promises.push(
      listConferences({ page: 1, limit: 50 })
        .then((res) => setConfs(res.data))
        .catch(() => setConfs([]))
    );

    promises.push(
      listIndividualPapers(currentUserId).then((res)=> setIndividualPaper(res.data))//user id goes here
      .catch(()=> setIndividualPaper([]))
    );

    Promise.all(promises).finally(() => setLoading(false));
  }, []);

  return (
    <AppShell>
      <div className={styles.dashboardBody}>
        {/* Profile header */}
        <div>
          <h1 className={styles.welcomeTitle}>
            Welcome back,{" "}
            <span className={styles.usernameHighlight}>{username || "User"}</span>
          </h1>
        </div>

{/*=================================================================================================================================*/}
 {/*===================== Conferences as Admin – Admin only ==================================================================*/}
 {/*=================================================================================================================================*/}
          <AdminConferencesSection confs={confs} loading={loading} />

{/*=================================================================================================================================*/}
 {/*===================== Conferences as Reviewer – REVIEWER only ==================================================================*/}
 {/*=================================================================================================================================*/}
          <ReviewerDashboard userId={userId} />


{/*=================================================================================================================================*/}
 {/*===================== Conferences as Author  ==================================================================*/}
 {/*=================================================================================================================================*/}

        <section>
          <div className={styles.sectionHeader}>
            <h2 className={styles.sectionTitle}>
              Conferences Where You Published
            </h2>
            <Link href="/conferences">
              <Button variant="secondary">Browse Conferences</Button>
            </Link>
          </div>
          {loading ? (
            <p className={styles.emptyText}>Loading…</p>
          ) : individualPaper.length === 0 ? (
            <p className={styles.emptyText}>
              No submissions yet.{" "}
              <Link href="/conferences" className={styles.browseLink}>
                Browse conferences
              </Link>{" "}
              to submit a paper.
            </p>
          ) : (
            <div className={styles.paperGrid}>
              {individualPaper.map((p) => (
                <Card key={p.id}>
                  <div className={styles.confLabel}>
                    Conference: {p.conference_name}
                  </div>
                  <div className={styles.paperTitle}>{p.title}</div>
                  <div className={styles.paperStatus}>
                    Status: {p.status}
                  </div>
                </Card>
              ))}
            </div>
          )}
        </section>
      </div>
    </AppShell>
  );
}

export default function HomePage() {
  const [isLoggedIn, setIsLoggedIn] = useState<boolean | null>(null);
  const [email, setEmail] = useState("");
  const [roles, setRoles] = useState<string[]>([]);

  useEffect(() => {
    const token = localStorage.getItem("accessToken");
    const storedEmail = localStorage.getItem("email") ?? "";
    let storedRoles: string[] = [];
    try {
      storedRoles = JSON.parse(localStorage.getItem("roles") ?? "[]");
    } catch {
      storedRoles = [];
    }
    setEmail(storedEmail);
    setRoles(storedRoles);
    setIsLoggedIn(!!token);
  }, []);

  // Wait for localStorage hydration before rendering
  if (isLoggedIn === null) return null;

  if (!isLoggedIn) return <PublicLanding />;

  return <ProfileDashboard email={email} roles={roles} />;
}
