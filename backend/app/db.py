from contextlib import asynccontextmanager
from psycopg.rows import dict_row
from psycopg_pool import AsyncConnectionPool

from app.config import settings

pool: AsyncConnectionPool | None = None

SCHEMA_SQL = """
CREATE EXTENSION IF NOT EXISTS pg_trgm;

CREATE TABLE IF NOT EXISTS decks (
    id BIGINT PRIMARY KEY,
    title_en TEXT NOT NULL,
    title_uz TEXT NOT NULL,
    description_en TEXT NOT NULL DEFAULT '',
    description_uz TEXT NOT NULL DEFAULT '',
    category TEXT NOT NULL DEFAULT 'GENERAL',
    cefr_level TEXT NULL,
    icon_key TEXT NOT NULL DEFAULT 'book',
    sort_order INT NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS words (
    id BIGINT PRIMARY KEY,
    english TEXT NOT NULL,
    uzbek_latin TEXT NOT NULL,
    uzbek_cyrillic TEXT NOT NULL DEFAULT '',
    ipa_us TEXT NOT NULL DEFAULT '',
    ipa_uk TEXT NOT NULL DEFAULT '',
    part_of_speech TEXT NOT NULL,
    cefr_level TEXT NOT NULL,
    frequency_rank INT NOT NULL DEFAULT 99999,
    definition_en TEXT NOT NULL DEFAULT '',
    definition_uz TEXT NOT NULL DEFAULT '',
    example_en TEXT NOT NULL DEFAULT '',
    example_uz TEXT NOT NULL DEFAULT '',
    source TEXT NOT NULL DEFAULT 'kaikki',
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS deck_words (
    deck_id BIGINT NOT NULL REFERENCES decks(id) ON DELETE CASCADE,
    word_id BIGINT NOT NULL REFERENCES words(id) ON DELETE CASCADE,
    PRIMARY KEY (deck_id, word_id)
);

CREATE INDEX IF NOT EXISTS idx_words_english_lower ON words (LOWER(english));
CREATE INDEX IF NOT EXISTS idx_words_uzbek_lower ON words (LOWER(uzbek_latin));
CREATE INDEX IF NOT EXISTS idx_words_cefr ON words (cefr_level);
CREATE INDEX IF NOT EXISTS idx_words_pos ON words (part_of_speech);
CREATE INDEX IF NOT EXISTS idx_words_freq ON words (frequency_rank, id);
CREATE INDEX IF NOT EXISTS idx_words_english_trgm ON words USING GIN (english gin_trgm_ops);
CREATE INDEX IF NOT EXISTS idx_words_uzbek_trgm ON words USING GIN (uzbek_latin gin_trgm_ops);
"""


async def init_pool() -> AsyncConnectionPool:
    global pool
    if pool is None:
        pool = AsyncConnectionPool(
            conninfo=settings.database_url,
            min_size=1,
            max_size=8,
            kwargs={"row_factory": dict_row},
            open=False,
        )
        await pool.open()
        async with pool.connection() as conn:
            await conn.execute(SCHEMA_SQL)
    return pool


async def close_pool() -> None:
    global pool
    if pool is not None:
        await pool.close()
        pool = None


@asynccontextmanager
async def lifespan(_app):
    await init_pool()
    try:
        yield
    finally:
        await close_pool()


def get_pool() -> AsyncConnectionPool:
    assert pool is not None, "Database pool not initialized"
    return pool
