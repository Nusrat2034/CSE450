import "../styles/globals.css";
import type { ReactNode } from "react";
import styles from "./layout.module.css";

export const metadata = {
  title: "Paperflow CMS",
  description: "Conference management prototype"
};

export default function RootLayout({ children }: { children: ReactNode }) {
  return (
    <html lang="en">
      <body className={styles.body}>
        {children}
      </body>
    </html>
  );
}

