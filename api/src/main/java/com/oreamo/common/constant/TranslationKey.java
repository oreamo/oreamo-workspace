package com.oreamo.common.constant;

public class TranslationKey {

    public static class Common {

        public static class Label {
            public static final String SORT_ORDER = "common.label.SORT_ORDER";
            public static final String IS_ENABLED = "common.label.IS_ENABLED";
        }

        public static class Message {

            public static final String CREATE_FAILURE = "common.message.CREATE_FAILURE";
            public static final String UPDATE_FAILURE = "common.message.UPDATE_FAILURE";
            public static final String DELETE_FAILURE = "common.message.DELETE_FAILURE";
            public static final String DUPLICATE_FAILURE = "common.message.DUPLICATE_FAILURE";
            public static final String REQUEST_VALIDATION_FAILURE = "common.message.REQUEST_VALIDATION_FAILURE";
            public static final String REQUIRED_VALIDATION_FAILURE = "common.message.REQUIRED_VALIDATION_FAILURE";
            public static final String MIN_SIZE_VALIDATION_FAILURE = "common.message.MIN_SIZE_VALIDATION_FAILURE";
            public static final String MAX_SIZE_VALIDATION_FAILURE = "common.message.MAX_SIZE_VALIDATION_FAILURE";
            public static final String RANGE_SIZE_VALIDATION_FAILURE = "common.message.RANGE_SIZE_VALIDATION_FAILURE";
            public static final String INTERNAL_SERVER_ERROR_FAILURE = "common.message.INTERNAL_SERVER_ERROR_FAILURE";
            public static final String NOT_FOUND_FAILURE = "common.message.NOT_FOUND_FAILURE";
        }
    }

    public static class Code {

        public static class Label {
            public static final String GROUP_CODE = "code.label.GROUP_CODE";
            public static final String GROUP_CODE_NAME = "code.label.GROUP_CODE_NAME";
            public static final String COMMON_CODE = "code.label.COMMON_CODE";
            public static final String COMMON_CODE_NAME = "code.label.COMMON_CODE_NAME";
        }

        public static class Message {
            public static final String COMMON_CODE_USE_FAILURE_BY_DELETED_GROUP_CODE =
                    "code.message.COMMON_CODE_USE_FAILURE_BY_DELETED_GROUP_CODE";
        }
    }

    public static class User {

        public static class Label {

            public static final String USER = "user.label.USER";
            public static final String USERNAME = "user.label.USERNAME";
            public static final String NAME = "user.label.NAME";
            public static final String EMAIL = "user.label.EMAIL";
            public static final String PASSWORD = "user.label.PASSWORD";
            public static final String CURRENT_PASSWORD = "user.label.CURRENT_PASSWORD";
            public static final String NEW_PASSWORD = "user.label.NEW_PASSWORD";
            public static final String PROFILE_IMAGE = "user.label.PROFILE_IMAGE";
        }

        public static class Message {

            public static final String AUTHENTICATION_FAILURE = "user.message.AUTHENTICATION_FAILURE";
            public static final String AUTHORIZATION_FAILURE = "user.message.AUTHORIZATION_FAILURE";
            public static final String PROFILE_IMAGE_TYPE_VALIDATION_FAILURE =
                    "user.message.PROFILE_IMAGE_TYPE_VALIDATION_FAILURE";
            public static final String PASSWORD_MISMATCH_FAILURE = "user.message.PASSWORD_MISMATCH_FAILURE";
            public static final String PASSWORD_REUSE_FAILURE = "user.message.PASSWORD_REUSE_FAILURE";
            public static final String PASSWORD_RULE_VALIDATION_FAILURE =
                    "user.message.PASSWORD_RULE_VALIDATION_FAILURE";
            public static final String USER_ROLE_FAILURE_BY_DELETED_ROLE =
                    "user.message.USER_ROLE_FAILURE_BY_DELETED_ROLE";
        }
    }

    public static class Authority {

        public static class Label {

            public static final String AUTHORITY = "authority.label.AUTHORITY";
            public static final String ROLE = "authority.label.ROLE";
            public static final String ROLE_CODE = "authority.label.ROLE_CODE";
            public static final String ROLE_NAME = "authority.label.ROLE_NAME";
            public static final String ACTION = "authority.label.ACTION";
            public static final String ACTION_CODE = "authority.label.ACTION_CODE";
            public static final String ACTION_NAME = "authority.label.ACTION_NAME";
            public static final String ACTION_TYPE = "authority.label.ACTION_TYPE";
        }

        public static class Message {
            public static final String ROLE_DELETE_FAILURE_BY_USERS = "authority.message.ROLE_DELETE_FAILURE_BY_USERS";
            public static final String ACTION_DELETE_FAILURE_BY_MENUS =
                    "authority.message.ACTION_DELETE_FAILURE_BY_MENUS";
        }
    }

    public static class LLM {

        public static class Label {

            public static final String LLM_KEY = "llm.label.LLM_KEY";
            public static final String LLM_TYPE = "llm.label.LLM_TYPE";
            public static final String LLM_PROVIDER = "llm.label.LLM_PROVIDER";
            public static final String LLM_MODEL = "llm.label.LLM_MODEL";
            public static final String LLM_API_KEY = "llm.label.LLM_API_KEY";
        }

        public static class Message {

            public static final String LLM_DEFAULT_DELETE_FAILURE = "llm.message.LLM_DEFAULT_DELETE_FAILURE";
            public static final String LLM_DEFAULT_ARCHIVE_FAILURE = "llm.message.LLM_DEFAULT_ARCHIVE_FAILURE";
            public static final String LLM_ARCHIVED_FAILURE = "llm.message.LLM_ARCHIVED_FAILURE";
            public static final String LLM_DISABLED_DEFAULT_FAILURE = "llm.message.LLM_DISABLED_DEFAULT_FAILURE";
            public static final String LLM_KEY_FAILURE_BY_DELETED_LLM = "llm.message.LLM_KEY_FAILURE_BY_DELETED_LLM";
        }
    }

    public static class Menu {

        public static class Label {

            public static final String MENU = "menu.label.MENU";
            public static final String MENU_ID = "menu.label.MENU_ID";
            public static final String MENU_NAME = "menu.label.MENU_NAME";
            public static final String MENU_TYPE = "menu.label.MENU_TYPE";
            public static final String ICON_NAME = "menu.label.ICON_NAME";
            public static final String PARENT_MENU_ID = "menu.label.PARENT_MENU_ID";
            public static final String URL = "menu.label.URL";
        }

        public static class Message {
            public static final String MENU_USE_FAILURE_BY_DELETED_PARENT_MENU =
                    "menu.message.MENU_USE_FAILURE_BY_DELETED_PARENT_MENU";
            public static final String MENU_ACTION_FAILURE_BY_NON_ACCESS_ACTION =
                    "menu.message.MENU_ACTION_FAILURE_BY_NON_ACCESS_ACTION";
            public static final String MENU_ACTION_FAILURE_BY_DELETED_ACTION =
                    "menu.message.MENU_ACTION_FAILURE_BY_DELETED_ACTION";
        }
    }

    public static class Translation {

        public static class Label {

            public static final String TRANSLATION_GROUP = "translation.label.TRANSLATION_GROUP";
            public static final String TRANSLATION_TYPE = "translation.label.TRANSLATION_TYPE";
            public static final String TRANSLATION_CODE = "translation.label.TRANSLATION_CODE";
            public static final String TRANSLATION_LOCALE = "translation.label.TRANSLATION_LOCALE";
            public static final String TRANSLATION_CONTENT = "translation.label.TRANSLATION_CONTENT";
        }
    }

    public static class File {

        public static class Label {

            public static final String FILES = "file.label.FILES";
        }
    }
}
