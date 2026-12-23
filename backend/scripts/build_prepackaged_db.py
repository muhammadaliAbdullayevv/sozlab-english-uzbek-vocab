#!/usr/bin/env python3
"""Build a Room-verified pre-packaged SQLite database for the Android app from the live API."""

from __future__ import annotations

import json
import sqlite3
import urllib.request
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
SCHEMA_PATH = ROOT / "app" / "schemas" / "uz.sozlab.vocab.core.data.local.SozLabDatabase" / "1.json"
OUT_DB = ROOT / "app" / "src" / "main" / "assets" / "database" / "sozlab_prepackaged.db"
BASE_URL = "https://sozlab.mabdullayev.dev"


def fetch_json(url: str):
    req = urllib.request.Request(
        url,
        headers={
            "Accept": "application/json",
            "User-Agent": "Mozilla/5.0 SozLab-Builder/1.0",
        },
    )
    with urllib.request.urlopen(req, timeout=30) as resp:
        return json.loads(resp.read().decode("utf-8"))


def main() -> None:
    schema = json.loads(SCHEMA_PATH.read_text(encoding="utf-8"))["database"]
    OUT_DB.parent.mkdir(parents=True, exist_ok=True)
    if OUT_DB.exists():
        OUT_DB.unlink()

    decks = fetch_json(f"{BASE_URL}/api/v1/decks")
    words = []
    offset = 0
    limit = 2000
    while True:
        page = fetch_json(f"{BASE_URL}/api/v1/words/export?limit={limit}&offset={offset}")
        items = page.get("items", [])
        if not items:
            break
        words.extend(items)
        offset += len(items)
        if offset >= page.get("total", 0) or len(items) < limit:
            break

    print(f"Fetched {len(decks)} decks and {len(words)} words from {BASE_URL}")

    conn = sqlite3.connect(OUT_DB)
    try:
        conn.execute("PRAGMA journal_mode = DELETE;")
        conn.execute("PRAGMA foreign_keys = OFF;")

        for entity in schema["entities"]:
            table = entity["tableName"]
            conn.execute(entity["createSql"].replace("${TABLE_NAME}", table))
            for idx in entity.get("indices", []):
                conn.execute(idx["createSql"].replace("${TABLE_NAME}", table))
            for trig in entity.get("contentSyncTriggers", []):
                conn.execute(trig)

        for q in schema["setupQueries"]:
            conn.execute(q)

        conn.executemany(
            """
            INSERT INTO decks (id, titleEn, titleUz, descriptionEn, descriptionUz, category, cefrLevel, iconKey, isCustom, sortOrder)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """,
            [
                (
                    d["id"],
                    d["titleEn"],
                    d["titleUz"],
                    d.get("descriptionEn", ""),
                    d.get("descriptionUz", ""),
                    d.get("category", "GENERAL"),
                    d.get("cefrLevel"),
                    d.get("iconKey", "book"),
                    0,
                    d.get("sortOrder", 0),
                )
                for d in decks
            ],
        )

        conn.executemany(
            """
            INSERT INTO words (id, english, uzbekLatin, uzbekCyrillic, ipaUs, ipaUk, partOfSpeech, cefrLevel, frequencyRank, definitionEn, definitionUz, exampleEn, exampleUz, isUserCreated)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """,
            [
                (
                    w["id"],
                    w["english"],
                    w["uzbekLatin"],
                    w.get("uzbekCyrillic", ""),
                    w.get("ipaUs", ""),
                    w.get("ipaUk", ""),
                    w["partOfSpeech"],
                    w["cefrLevel"],
                    w.get("frequencyRank", 99999),
                    w.get("definitionEn", ""),
                    w.get("definitionUz", ""),
                    w.get("exampleEn", ""),
                    w.get("exampleUz", ""),
                    0,
                )
                for w in words
            ],
        )

        cross_refs = [(deck_id, w["id"]) for w in words for deck_id in w.get("deckIds", [])]
        conn.executemany(
            "INSERT OR IGNORE INTO deck_word_cross_ref (deckId, wordId) VALUES (?, ?)",
            cross_refs,
        )

        conn.execute(f"PRAGMA user_version = {int(schema['version'])};")
        conn.commit()
        conn.execute("ANALYZE;")
        conn.execute("VACUUM;")
        conn.commit()
    finally:
        conn.close()

    size_mb = OUT_DB.stat().st_size / (1024 * 1024)
    print(f"Built {OUT_DB} ({size_mb:.2f} MB) with {len(words)} words and {len(cross_refs)} deck links.")


if __name__ == "__main__":
    main()
