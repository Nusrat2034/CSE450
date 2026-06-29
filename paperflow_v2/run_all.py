#!/usr/bin/env python3
"""Launch each paperflow_v2 Spring Boot service in its own terminal tab.

Usage:
    python3 run_all.py                # all services
    python3 run_all.py team1 team3    # only the named ones

Supported terminals (auto-detected, in priority order):
    gnome-terminal, konsole, xfce4-terminal, tilix, kitty, alacritty, xterm
"""

import os
import shutil
import subprocess
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent

SERVICES = {
    "team1": ROOT / "team1-identity",
    "team2": ROOT / "team2-conference",
    "team3": ROOT / "team3-submission",
    "team4": ROOT / "team4-review-workflow",
}


def build_common_shared() -> None:
    common = ROOT / "common-shared"
    if not common.exists():
        return
    print(f"[run_all] mvn install {common.name}")
    rc = subprocess.call(
        ["mvn", "-q", "install", "-DskipTests"],
        cwd=common,
    )
    if rc != 0:
        sys.exit(f"common-shared build failed (exit {rc})")


def shell_cmd(service_dir: Path) -> str:
    # `exec bash` keeps the tab open after the process exits so logs stay visible.
    return (
        f'cd {service_dir!s} && '
        f'echo "[run_all] starting {service_dir.name}" && '
        f'mvn spring-boot:run; '
        f'echo "[run_all] {service_dir.name} exited (code $?)"; '
        f'exec bash'
    )


def launch(terminal: str, tabs: list[tuple[str, Path]]) -> None:
    if terminal == "gnome-terminal":
        args = ["gnome-terminal"]
        for title, svc_dir in tabs:
            args += [
                "--tab",
                "--title", title,
                "--",
                "bash", "-lc", shell_cmd(svc_dir),
            ]
        subprocess.Popen(args)
    elif terminal == "ptyxis":
        # Fedora's default terminal. First call opens a window; subsequent
        # --tab calls attach to it.
        for i, (title, svc_dir) in enumerate(tabs):
            mode = "--new-window" if i == 0 else "--tab"
            subprocess.Popen([
                "ptyxis", mode,
                "--title", title,
                "--working-directory", str(svc_dir),
                "--", "bash", "-lc", shell_cmd(svc_dir),
            ])
            if i == 0:
                # let the window register before --tab tries to attach
                import time; time.sleep(0.6)
    elif terminal == "tilix":
        # tilix supports --action=session-add-right per session but no native multi-tab CLI;
        # open one window per service.
        for title, svc_dir in tabs:
            subprocess.Popen([
                "tilix", "--title", title, "-e",
                "bash", "-lc", shell_cmd(svc_dir),
            ])
    elif terminal == "konsole":
        # Build a tab-config file Konsole understands.
        cfg_lines = ["title: paperflow_v2;; workdir: " + str(ROOT)]
        for title, svc_dir in tabs:
            cfg_lines.append(
                f'title: {title};; command: bash -lc "{shell_cmd(svc_dir)}"'
            )
        cfg_path = ROOT / ".run_all.konsole.tabs"
        cfg_path.write_text("\n".join(cfg_lines) + "\n")
        subprocess.Popen(["konsole", "--tabs-from-file", str(cfg_path)])
    elif terminal == "xfce4-terminal":
        args = ["xfce4-terminal"]
        first = True
        for title, svc_dir in tabs:
            flag = "--window" if first else "--tab"
            args += [flag, "--title", title, "--command",
                     f'bash -lc "{shell_cmd(svc_dir)}"']
            first = False
        subprocess.Popen(args)
    elif terminal == "kitty":
        # `kitty @ launch` needs a running instance with remote control; fall back to
        # one window per service which works out of the box.
        for title, svc_dir in tabs:
            subprocess.Popen([
                "kitty", "--title", title,
                "bash", "-lc", shell_cmd(svc_dir),
            ])
    elif terminal == "alacritty":
        for title, svc_dir in tabs:
            subprocess.Popen([
                "alacritty", "--title", title,
                "-e", "bash", "-lc", shell_cmd(svc_dir),
            ])
    elif terminal == "xterm":
        for title, svc_dir in tabs:
            subprocess.Popen([
                "xterm", "-T", title,
                "-e", "bash", "-lc", shell_cmd(svc_dir),
            ])
    else:
        sys.exit(f"unsupported terminal: {terminal}")


def pick_terminal() -> str:
    override = os.environ.get("PAPERFLOW_TERMINAL")
    if override:
        if not shutil.which(override):
            sys.exit(f"PAPERFLOW_TERMINAL={override} not found on PATH")
        return override
    for cand in ("gnome-terminal", "ptyxis", "konsole", "tilix",
                 "xfce4-terminal", "kitty", "alacritty", "xterm"):
        if shutil.which(cand):
            return cand
    sys.exit("no supported terminal emulator found; set PAPERFLOW_TERMINAL=<binary>")


def main() -> None:
    wanted = sys.argv[1:] or list(SERVICES)
    bad = [w for w in wanted if w not in SERVICES]
    if bad:
        sys.exit(f"unknown service(s): {bad}. known: {list(SERVICES)}")

    tabs = [(name, SERVICES[name]) for name in wanted]
    for _, svc_dir in tabs:
        if not (svc_dir / "pom.xml").exists():
            sys.exit(f"missing pom.xml under {svc_dir}")

    build_common_shared()
    terminal = pick_terminal()
    print(f"[run_all] launching {len(tabs)} service(s) via {terminal}")
    launch(terminal, tabs)


if __name__ == "__main__":
    main()
