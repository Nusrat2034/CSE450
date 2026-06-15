import type { ReactNode } from "react";
import styles from "./Card.module.css";

export default function Card({
  children,
  className
}: {
  children: ReactNode;
  className?: string;
}) {
  return (
    <div className={[styles.base, className].filter(Boolean).join(" ")}>
      {children}
    </div>
  );
}
