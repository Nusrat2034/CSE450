"use client";

import Link from "next/link";
import { usePathname } from "next/navigation";
import styles from "./Sidebar.module.css";

const links = [
  { href: "/", label: "Dashboard" },
  { href: "/conferences", label: "Conferences" },
  { href: "/conferences/new", label: "Create Conference" },
  { href: "/reviewer", label: "Reviewer Dashboard" },
  { href: "/profile", label: "My Profile" }

];

export default function Sidebar() {
  const pathname = usePathname();

  return (
    <aside className={styles.aside}>
      <div className={styles.brand}>
        Paperflow CMS
      </div>
      <nav className={styles.nav}>
        {links.map((link) => (
          <Link
            key={link.href}
            href={link.href}
            className={`${styles.link} ${
              pathname === link.href ? styles.linkActive : styles.linkDefault
            }`}
          >
            {link.label}
          </Link>
        ))}
      </nav>
    </aside>
  );
}
