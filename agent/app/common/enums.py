from enum import StrEnum


class DataStatus(StrEnum):
    ENABLED = "ENABLED"
    ARCHIVED = "ARCHIVED"
    DELETED = "DELETED"


class YesOrNo(StrEnum):
    YES = "Y"
    NO = "N"
