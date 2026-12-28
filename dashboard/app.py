from flask import Flask, request, jsonify
from pathlib import Path
from datetime import datetime, timezone
from functools import wraps
import os
import json
import secrets

app = Flask(__name__)

DATA_DIR = Path(__file__).parent / "logs"
DATA_DIR.mkdir(exist_ok=True)
DATA_FILE = DATA_DIR / "events.json"

API_KEY = os.environ.get("ASM_API_KEY")

def read_events():
    if not DATA_FILE.exists():
        return []
    try:
        return json.loads(DATA_FILE.read_text())
    except (ValueError, OSError):
        return []

def save_event(event):
    events = read_events()
    events.append(event)
    DATA_FILE.write_text(json.dumps(events[-500:], indent=2))

def authenticated(fn):
    @wraps(fn)
    def wrapper(*args, **kwargs):
        if not API_KEY:
            return jsonify({"error": "Server API key not configured"}), 503
        supplied = request.headers.get("X-API-Key", "")
        if not secrets.compare_digest(supplied, API_KEY):
            return jsonify({"error": "Unauthorized"}), 401
        return fn(*args, **kwargs)
    return wrapper

@app.get("/")
def home():
    return jsonify({
        "app": "Android Security Monitor",
        "status": "Server running"
    })

@app.post("/api/location")
@authenticated
def location():
    data = request.get_json(silent=True) or {}
    try:
        lat = float(data["latitude"])
        lon = float(data["longitude"])
    except (KeyError, TypeError, ValueError):
        return jsonify({"error": "Valid latitude and longitude required"}), 400

    if not (-90 <= lat <= 90 and -180 <= lon <= 180):
        return jsonify({"error": "Coordinates out of range"}), 400

    event = {
        "type": "location",
        "latitude": lat,
        "longitude": lon,
        "time": datetime.now(timezone.utc).isoformat()
    }
    save_event(event)
    return jsonify({"status": "saved"})

@app.get("/api/events")
@authenticated
def events():
    return jsonify(read_events())

if __name__ == "__main__":
    app.run(host="127.0.0.1", port=5000, debug=False)
