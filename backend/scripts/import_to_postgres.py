import argparse
import json
import os
from pathlib import Path
import psycopg

from app.db import SCHEMA_SQL


def main() -> None:
    parser = argparse.ArgumentParser(description="Import So'zLab vocabulary JSON into PostgreSQL.")
    parser.add_argument("--input", required=True, help="Path to vocab JSON payload")
    parser.add_argument(
        "--database-url",
        default=os.environ.get("DATABASE_URL", "postgresql://sozlab:sozlab_change_me@127.0.0.1:5432/sozlab"),
    )
    args = parser.parse_args()

    payload = json.loads(Path(args.input).read_text(encoding="utf-8"))
    decks = payload["decks"]
    words = payload["words"]

    with psycopg.connect(args.database_url) as conn:
        with conn.cursor() as cur:
            cur.execute(SCHEMA_SQL)

            for d in decks:
                cur.execute(
                    """
                    INSERT INTO decks (id, title_en, title_uz, description_en, description_uz, category, cefr_level, icon_key, sort_order)
                    VALUES (%s, %s, %s, %s, %s, %s, %s, %s, %s)
                    ON CONFLICT (id) DO UPDATE SET
                        title_en = EXCLUDED.title_en,
                        title_uz = EXCLUDED.title_uz,
                        description_en = EXCLUDED.description_en,
                        description_uz = EXCLUDED.description_uz,
                        category = EXCLUDED.category,
                        cefr_level = EXCLUDED.cefr_level,
                        icon_key = EXCLUDED.icon_key,
                        sort_order = EXCLUDED.sort_order
                    """,
                    (
                        d["id"],
                        d["titleEn"],
                        d["titleUz"],
                        d.get("descriptionEn", ""),
                        d.get("descriptionUz", ""),
                        d.get("category", "GENERAL"),
                        d.get("cefrLevel"),
                        d.get("iconKey", "book"),
                        d.get("sortOrder", 0),
                    ),
                )

            batch_words = [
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
                    w.get("source", "kaikki"),
                )
                for w in words
            ]

            cur.executemany(
                """
                INSERT INTO words (
                    id, english, uzbek_latin, uzbek_cyrillic, ipa_us, ipa_uk,
                    part_of_speech, cefr_level, frequency_rank,
                    definition_en, definition_uz, example_en, example_uz, source
                )
                VALUES (%s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s)
                ON CONFLICT (id) DO UPDATE SET
                    english = EXCLUDED.english,
                    uzbek_latin = EXCLUDED.uzbek_latin,
                    uzbek_cyrillic = EXCLUDED.uzbek_cyrillic,
                    ipa_us = EXCLUDED.ipa_us,
                    ipa_uk = EXCLUDED.ipa_uk,
                    part_of_speech = EXCLUDED.part_of_speech,
                    cefr_level = EXCLUDED.cefr_level,
                    frequency_rank = EXCLUDED.frequency_rank,
                    definition_en = EXCLUDED.definition_en,
                    definition_uz = EXCLUDED.definition_uz,
                    example_en = EXCLUDED.example_en,
                    example_uz = EXCLUDED.example_uz,
                    source = EXCLUDED.source,
                    updated_at = NOW()
                """,
                batch_words,
            )

            cross_refs = [
                (deck_id, w["id"])
                for w in words
                for deck_id in w.get("deckIds", [])
            ]
            cur.executemany(
                "INSERT INTO deck_words (deck_id, word_id) VALUES (%s, %s) ON CONFLICT DO NOTHING",
                cross_refs,
            )
        conn.commit()
    print(f"Imported {len(decks)} decks and {len(words)} words into PostgreSQL.")


if __name__ == "__main__":
    main()
