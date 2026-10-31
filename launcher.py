import json
import os
import subprocess
import sys
import threading
import time
import webbrowser
from pathlib import Path

import requests

from config import HOST, PORT, AUTO_OPEN_BROWSER, DATA_DIR

ROOT = Path(__file__).resolve().parent
STATE = DATA_DIR / ".runtime.json"
PYTHON = sys.executable


def healthy():
    try:
        return requests.get(f"http://{HOST}:{PORT}/health", timeout=1).ok
    except Exception:
        return False


def run_desktop_window():
    """Run the local Viora engine inside a native WebView desktop window."""
    from app import app
    from werkzeug.serving import make_server

    if healthy():
        import webview
        webview.create_window("Viora", f"http://{HOST}:{PORT}/", width=1440, height=920, min_size=(900, 640), text_select=True)
        webview.start()
        return 0

    server = make_server(HOST, PORT, app, threaded=True)
    worker = threading.Thread(target=server.serve_forever, name="viora-local-server", daemon=True)
    worker.start()
    url = f"http://{HOST}:{PORT}/"
    for _ in range(80):
        if healthy():
            break
        time.sleep(0.25)
    else:
        server.shutdown()
        raise RuntimeError("Viora local service did not become ready.")

    try:
        import webview
        webview.create_window("Viora", url, width=1440, height=920, min_size=(900, 640), text_select=True)
        webview.start()
    except Exception as exc:
        # A missing/outdated WebView2 runtime should not strand the local app.
        print(f"Viora desktop window unavailable; opening the browser instead: {exc}")
        webbrowser.open(url)
        while worker.is_alive():
            time.sleep(0.5)
    finally:
        server.shutdown()
        worker.join(timeout=2)
    return 0


def main():
    if getattr(sys, "frozen", False):
        return run_desktop_window()
    if healthy():
        print(f"Viora is already running at http://{HOST}:{PORT}")
        if AUTO_OPEN_BROWSER:
            webbrowser.open(f"http://{HOST}:{PORT}/")
        return 0

    flask = subprocess.Popen(
        [PYTHON, str(ROOT / "app.py")],
        cwd=ROOT,
        creationflags=getattr(subprocess, "CREATE_NO_WINDOW", 0),
    )
    STATE.write_text(json.dumps({"flask_pid": flask.pid}), encoding="utf-8")
    for _ in range(80):
        if healthy():
            if AUTO_OPEN_BROWSER:
                webbrowser.open(f"http://{HOST}:{PORT}/")
            break
        time.sleep(0.25)
    try:
        flask.wait()
    finally:
        try:
            STATE.unlink()
        except Exception:
            pass
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
