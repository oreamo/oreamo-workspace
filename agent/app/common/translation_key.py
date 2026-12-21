class TranslationKey:
    class Common:
        class Label:
            SORT_ORDER = "common.label.SORT_ORDER"
            DATA_STATUS = "common.label.DATA_STATUS"

        class Message:
            CREATE_FAILURE = "common.message.CREATE_FAILURE"
            UPDATE_FAILURE = "common.message.UPDATE_FAILURE"
            DELETE_FAILURE = "common.message.DELETE_FAILURE"
            DUPLICATE_FAILURE = "common.message.DUPLICATE_FAILURE"
            REQUEST_VALIDATION_FAILURE = "common.message.REQUEST_VALIDATION_FAILURE"
            REQUIRED_VALIDATION_FAILURE = "common.message.REQUIRED_VALIDATION_FAILURE"
            MIN_SIZE_VALIDATION_FAILURE = "common.message.MIN_SIZE_VALIDATION_FAILURE"
            MAX_SIZE_VALIDATION_FAILURE = "common.message.MAX_SIZE_VALIDATION_FAILURE"
            RANGE_SIZE_VALIDATION_FAILURE = (
                "common.message.RANGE_SIZE_VALIDATION_FAILURE"
            )
            INTERNAL_SERVER_ERROR_FAILURE = (
                "common.message.INTERNAL_SERVER_ERROR_FAILURE"
            )
            NOT_FOUND_FAILURE = "common.message.NOT_FOUND_FAILURE"

    class LLM:
        class Label:
            LLM_MODEL = "llm.label.LLM_MODEL"

        class Message:
            LLM_CONNECTION_FAILURE = "llm.message.LLM_CONNECTION_FAILURE"
            API_KEY_REJECTED = "llm.message.API_KEY_REJECTED"
            LLM_API_KEY_UNREADABLE = "llm.message.LLM_API_KEY_UNREADABLE"
            LLM_MODEL_NOT_FOUND = "llm.message.LLM_MODEL_NOT_FOUND"
            LLM_TEST_FAILURE = "llm.message.LLM_TEST_FAILURE"
