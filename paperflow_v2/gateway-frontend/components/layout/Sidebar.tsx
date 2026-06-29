"use client";
import Link from "next/link";
import { usePathname } from "next/navigation";
import { useState } from "react";
import styles from "./Sidebar.module.css";

const links = [
  { href: "/", label: "Dashboard" },
  { href: "/conferences", label: "Conferences" },
  { href: "/conferences/new", label: "Create Conference" },
  { href: "/reviewer", label: "Reviewer Dashboard" },
  { href: "/checks", label: "Copy Check" },
  { href: "/profile", label: "My Profile" }
];

export default function Sidebar() {
  const pathname = usePathname();
  const [collapsed, setCollapsed] = useState(false);

  return (
    <aside className={`${styles.aside} ${collapsed ? styles.collapsed : ""}`}>
      <div className={styles.brandRow}>
        {!collapsed && <div className={styles.brand}>Paperflow CMS</div>}
        <button className={styles.toggleBtn} onClick={() => setCollapsed(p => !p)}>
          <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2.5">
            {collapsed
              ? <path d="M9 18l6-6-6-6"/>
              : <path d="M15 18l-6-6 6-6"/>
            }
          </svg>
        </button>
      </div>
      <nav className={styles.nav}>
        {links.map((link) => (
          <Link
            key={link.href}
            href={link.href}
            className={`${styles.link} ${
              pathname === link.href ? styles.linkActive : styles.linkDefault
            }`}
            title={collapsed ? link.label : undefined}
          >
            {!collapsed && <span>{link.label}</span>}
            {collapsed && <span className={styles.collapsedDot}>•</span>}
          </Link>
        ))}
      </nav>
    </aside>
  );
}