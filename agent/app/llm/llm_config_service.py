import logging

from openai import (
    APIConnectionError,
    APIError,
    APITimeoutError,
    AsyncOpenAI,
    AuthenticationError,
    NotFoundError,
    PermissionDeniedError,
)
from sqlalchemy import select
from sqlalchemy.ext.asyncio import AsyncSession

from app.common.enums import DataStatus
from app.common.exception import RestException
from app.common.translation_key import TranslationKey
from app.llm.llm_config_model import LLMConfigEntity
from app.llm.llm_config_schema import LLMConfig

logger = logging.getLogger(__name__)

TEST_PROMPT = "hi"

TEST_MAX_TOKENS = 16

TEST_TIMEOUT_SECONDS = 40


async def get_llm_config(*, llm_key: str, db: AsyncSession) -> LLMConfig:
    query = select(LLMConfigEntity).where(
        LLMConfigEntity.llm_key == llm_key,
        LLMConfigEntity.data_status == DataStatus.ENABLED,
    )
    llm_config_entity = (await db.execute(query)).scalar_one_or_none()
    if llm_config_entity is None:
        raise RestException(
            TranslationKey.Common.Message.NOT_FOUND_FAILURE,
            TranslationKey.LLM.Label.LLM_MODEL,
        )
    return LLMConfig.of(llm_config_entity=llm_config_entity)


async def test_llm_config(
    *, llm_key: str, llm_client: AsyncOpenAI, db: AsyncSession
) -> None:
    llm_config = await get_llm_config(llm_key=llm_key, db=db)
    client = llm_client.with_options(timeout=TEST_TIMEOUT_SECONDS, max_retries=0)

    try:
        if llm_config.is_embedding():
            await client.embeddings.create(
                model=llm_config.litellm_model,
                input=TEST_PROMPT,
                encoding_format="float",
                extra_body={**llm_config.extra_body, "input_type": "query"},
            )
        else:
            await client.chat.completions.create(
                model=llm_config.litellm_model,
                messages=[{"role": "user", "content": TEST_PROMPT}],
                max_tokens=TEST_MAX_TOKENS,
                extra_body=llm_config.extra_body,
            )
    except APIError as error:
        logger.error("[LLM] : %s", type(error).__name__)
        raise RestException(_to_test_failure(error)) from error


def _to_test_failure(error: APIError) -> str:
    if isinstance(error, AuthenticationError | PermissionDeniedError):
        return TranslationKey.LLM.Message.API_KEY_REJECTED
    if isinstance(error, NotFoundError):
        return TranslationKey.LLM.Message.LLM_MODEL_NOT_FOUND
    if isinstance(error, APIConnectionError) and not isinstance(error, APITimeoutError):
        return TranslationKey.LLM.Message.LLM_CONNECTION_FAILURE
    return TranslationKey.LLM.Message.LLM_TEST_FAILURE
