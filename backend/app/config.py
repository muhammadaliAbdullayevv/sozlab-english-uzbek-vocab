from pydantic_settings import BaseSettings, SettingsConfigDict


class Settings(BaseSettings):
    model_config = SettingsConfigDict(env_file=".env", env_file_encoding="utf-8", extra="ignore")

    database_url: str = "postgresql://sozlab:sozlab_change_me@127.0.0.1:5432/sozlab"
    api_host: str = "127.0.0.1"
    api_port: int = 8125
    dataset_version: int = 2


settings = Settings()
