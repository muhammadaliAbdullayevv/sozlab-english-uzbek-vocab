from fastapi import FastAPI, HTTPException, Query
from fastapi.middleware.cors import CORSMiddleware
from pydantic import BaseModel

from app.config import settings
from app.db import get_pool, lifespan

app = FastAPI(
    title="So'zLab Vocabulary API",
    version="1.0.0",
    lifespan=lifespan,
)

app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_methods=["GET"],
    allow_headers=["*"],
)


class DeckDto(BaseModel):
    id: int
    titleEn: str
    titleUz: str
    descriptionEn: str
    descriptionUz: str
    category: str
    cefrLevel: str | None
    iconKey: str
    sortOrder: int
    wordCount: int = 0


class WordDto(BaseModel):
    id: int
    english: str
    uzbekLatin: str
    uzbekCyrillic: str
    ipaUs: str
    ipaUk: str
    partOfSpeech: str
    cefrLevel: str
    frequencyRank: int
    definitionEn: str
    definitionUz: str
    exampleEn: str
    exampleUz: str
    deckIds: list[int] = []


class WordsPageDto(BaseModel):
    datasetVersion: int
    total: int
    offset: int
    limit: int
    items: list[WordDto]


@app.get("/api/v1/health")
async def health():
    pool = get_pool()
    async with pool.connection() as conn:
        row = await (await conn.execute(
            "SELECT (SELECT COUNT(*) FROM words) AS words_count, (SELECT COUNT(*) FROM decks) AS decks_count"
        )).fetchone()
    return {
        "status": "ok",
        "database": "postgresql",
        "datasetVersion": settings.dataset_version,
        "wordsCount": row["words_count"],
        "decksCount": row["decks_count"],
    }


@app.get("/api/v1/decks", response_model=list[DeckDto])
async def list_decks():
    pool = get_pool()
    async with pool.connection() as conn:
        rows = await (await conn.execute(
            """
            SELECT d.id, d.title_en, d.title_uz, d.description_en, d.description_uz,
                   d.category, d.cefr_level, d.icon_key, d.sort_order,
                   COUNT(dw.word_id)::int AS word_count
            FROM decks d
            LEFT JOIN deck_words dw ON d.id = dw.deck_id
            GROUP BY d.id
            ORDER BY d.sort_order ASC, d.id ASC
            """
        )).fetchall()
    return [
        DeckDto(
            id=r["id"],
            titleEn=r["title_en"],
            titleUz=r["title_uz"],
            descriptionEn=r["description_en"],
            descriptionUz=r["description_uz"],
            category=r["category"],
            cefrLevel=r["cefr_level"],
            iconKey=r["icon_key"],
            sortOrder=r["sort_order"],
            wordCount=r["word_count"],
        )
        for r in rows
    ]


@app.get("/api/v1/words/search", response_model=WordsPageDto)
async def search_words(
    q: str = Query(default="", max_length=100),
    cefr: str | None = Query(default=None),
    pos: str | None = Query(default=None),
    limit: int = Query(default=50, ge=1, le=200),
    offset: int = Query(default=0, ge=0),
):
    query_str = q.strip()
    cefr_filter = cefr.upper() if cefr else None
    pos_filter = pos.upper() if pos else None
    pool = get_pool()

    async with pool.connection() as conn:
        total_row = await (await conn.execute(
            """
            SELECT COUNT(*)::int AS total
            FROM words w
            WHERE (%s::text IS NULL OR w.cefr_level = %s::text)
              AND (%s::text IS NULL OR w.part_of_speech = %s::text)
              AND (
                %s = '' OR
                w.english ILIKE '%%' || %s || '%%' OR
                w.uzbek_latin ILIKE '%%' || %s || '%%' OR
                w.definition_en ILIKE '%%' || %s || '%%'
              )
            """,
            (cefr_filter, cefr_filter, pos_filter, pos_filter, query_str, query_str, query_str, query_str),
        )).fetchone()

        rows = await (await conn.execute(
            """
            SELECT w.*,
                   COALESCE(ARRAY_AGG(dw.deck_id) FILTER (WHERE dw.deck_id IS NOT NULL), '{}') AS deck_ids
            FROM words w
            LEFT JOIN deck_words dw ON w.id = dw.word_id
            WHERE (%s::text IS NULL OR w.cefr_level = %s::text)
              AND (%s::text IS NULL OR w.part_of_speech = %s::text)
              AND (
                %s = '' OR
                w.english ILIKE '%%' || %s || '%%' OR
                w.uzbek_latin ILIKE '%%' || %s || '%%' OR
                w.definition_en ILIKE '%%' || %s || '%%'
              )
            GROUP BY w.id
            ORDER BY
              CASE WHEN %s != '' AND LOWER(w.english) = LOWER(%s) THEN 0
                   WHEN %s != '' AND LOWER(w.uzbek_latin) = LOWER(%s) THEN 1
                   WHEN %s != '' AND LOWER(w.english) LIKE LOWER(%s) || '%%' THEN 2
                   WHEN %s != '' AND LOWER(w.uzbek_latin) LIKE LOWER(%s) || '%%' THEN 3
                   ELSE 4 END,
              w.frequency_rank ASC,
              w.id ASC
            LIMIT %s OFFSET %s
            """,
            (
                cefr_filter, cefr_filter, pos_filter, pos_filter,
                query_str, query_str, query_str, query_str,
                query_str, query_str, query_str, query_str,
                query_str, query_str, query_str, query_str,
                limit, offset,
            ),
        )).fetchall()

    return WordsPageDto(
        datasetVersion=settings.dataset_version,
        total=total_row["total"],
        offset=offset,
        limit=limit,
        items=[_row_to_word_dto(r) for r in rows],
    )


@app.get("/api/v1/words/export", response_model=WordsPageDto)
async def export_words(
    limit: int = Query(default=2000, ge=1, le=5000),
    offset: int = Query(default=0, ge=0),
):
    pool = get_pool()
    async with pool.connection() as conn:
        total_row = await (await conn.execute("SELECT COUNT(*)::int AS total FROM words")).fetchone()
        rows = await (await conn.execute(
            """
            SELECT w.*,
                   COALESCE(ARRAY_AGG(dw.deck_id) FILTER (WHERE dw.deck_id IS NOT NULL), '{}') AS deck_ids
            FROM words w
            LEFT JOIN deck_words dw ON w.id = dw.word_id
            GROUP BY w.id
            ORDER BY w.frequency_rank ASC, w.id ASC
            LIMIT %s OFFSET %s
            """,
            (limit, offset),
        )).fetchall()

    return WordsPageDto(
        datasetVersion=settings.dataset_version,
        total=total_row["total"],
        offset=offset,
        limit=limit,
        items=[_row_to_word_dto(r) for r in rows],
    )


@app.get("/api/v1/words/{word_id}", response_model=WordDto)
async def get_word(word_id: int):
    pool = get_pool()
    async with pool.connection() as conn:
        row = await (await conn.execute(
            """
            SELECT w.*,
                   COALESCE(ARRAY_AGG(dw.deck_id) FILTER (WHERE dw.deck_id IS NOT NULL), '{}') AS deck_ids
            FROM words w
            LEFT JOIN deck_words dw ON w.id = dw.word_id
            WHERE w.id = %s
            GROUP BY w.id
            """,
            (word_id,),
        )).fetchone()
    if row is None:
        raise HTTPException(status_code=404, detail="Word not found")
    return _row_to_word_dto(row)


def _row_to_word_dto(r: dict) -> WordDto:
    return WordDto(
        id=r["id"],
        english=r["english"],
        uzbekLatin=r["uzbek_latin"],
        uzbekCyrillic=r["uzbek_cyrillic"],
        ipaUs=r["ipa_us"],
        ipaUk=r["ipa_uk"],
        partOfSpeech=r["part_of_speech"],
        cefrLevel=r["cefr_level"],
        frequencyRank=r["frequency_rank"],
        definitionEn=r["definition_en"],
        definitionUz=r["definition_uz"],
        exampleEn=r["example_en"],
        exampleUz=r["example_uz"],
        deckIds=list(r["deck_ids"] or []),
    )
