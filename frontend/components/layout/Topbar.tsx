"use client";

import { useEffect, useState } from "react";
import { useRouter } from "next/navigation";
import styles from "./Topbar.module.css";

export default function Topbar() {
  const router = useRouter();
  const [email, setEmail] = useState<string>("");
  const [roles, setRoles] = useState<string[]>([]);

  useEffect(() => {
    setEmail(localStorage.getItem("email") ?? "");
    try {
      setRoles(JSON.parse(localStorage.getItem("roles") ?? "[]"));
    } catch {
      setRoles([]);
    }
  }, []);

  function handleLogout() {
    localStorage.removeItem("accessToken");
    localStorage.removeItem("userId");
    localStorage.removeItem("email");
    localStorage.removeItem("roles");
    router.push("/auth/login");
  }

  return (
    <header className={styles.header}>
      <div className={styles.greeting}>
        Hello, <span className={styles.bold}>{email || "Guest"}</span>
      </div>
      <div className={styles.rightSection}>
        {roles.length > 0 && (
          <span className={styles.roleText}>
            Role: {roles.join(", ")}
          </span>
        )}
        <button
          onClick={handleLogout}
          className={styles.logoutBtn}
        >
          Logout
        </button>
      </div>
    </header>
  );
}
