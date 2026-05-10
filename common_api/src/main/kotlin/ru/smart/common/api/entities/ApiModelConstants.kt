package ru.smart.common.api.entities

object ApiModelConstants {

    const val DATE_FORMAT = "dd-MM-yyyy"
    const val DATE_TIME_FORMAT = "dd-MM-yyyy HH:mm:ss"
    const val DATE_EXAMPLE = "22-07-2011"
    const val DATE_TIME_EXAMPLE = "22-07-2011 15:30:43"
    const val DATE_ISO_FORMAT = "yyyy-MM-dd"
    const val DATE_ISO_EXAMPLE = "2011-07-22"
    const val TIMEZONE = "Asia/Almaty"
    const val DATE_TIME_ISO_DESC = "Date time at (UTC, ISO-8601)"
    const val DATE_TIME_ISO_EXAMPLE = "2025-11-06T11:30:35.109Z"
    const val TIME_FORMAT_EXAMPLE = "HH:mm"

    const val PAYLOAD = "Payload (custom JSON metadata or configuration)"

    const val UUID_EXAMPLE = "2b3029e2-bf11-4703-8d50-a39fcaafe5d9"

    const val DASHBOARD_SIZE_EXAMPLE = "384 х 1152"

    const val UUID_REGEX = "^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$"
    const val UUID_OR_NULL_REGEX = "^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[1-5][0-9a-fA-F]{3}-[89abAB][0-9a-fA-F]{3}-[0-9a-fA-F]{12}$"
    const val TIME_REGEX = "^(?:[01]\\d|2[0-3]):[0-5]\\d:[0-5]\\d$"

    const val REDIRECT_LOCATION = "Location"

    object User {
        const val FULL_NAME_MAX_LENGTH = 50
        const val EMAIL_MAX_LENGTH = 64
        const val PHONE_MAX_LENGTH = 30
        const val USER_NAME_MAX_LENGTH = 30
        const val PASSWORD_MIN_LENGTH = 8
        const val PASSWORD_MAX_LENGTH = 20
        const val EMAIL_RESET_CODE_REGEX = "^\\d{5}$"
        const val COMMENT_ON_CHANGE = 1024
    }

    object Setting {
        const val SETTING_NAME_MAX_LENGTH = 64
        const val SETTING_VALUE_MAX_LENGTH = 255
    }

    object Dashboard {
        const val DASHBOARD_PASSWORD_MIN = 8
        const val DASHBOARD_PASSWORD_MAX = 20
        const val DASHBOARD_NAME_MAX = 64
        const val DASHBOARD_CODE_MAX = 30
        const val DASHBOARD_WIDTH_MIN = 1L
        const val DASHBOARD_HEIGHT_MIN = 1L
        const val DASHBOARD_PAYLOAD_MAX = 20000
    }

    object Solution {
        const val CODE_MAX_LENGTH = 255
        const val NAME_MAX_LENGTH = 255
        const val WIDTH_MIN = 1L
        const val WIDTH_MAX = 2_000_000L
        const val HEIGHT_MIN = 1L
        const val HEIGHT_MAX = 2_000_000L

        object Description {
            const val SEARCH = "Search the solution by solution code"
            const val WIDTH = "Canvas width of the solution"
            const val HEIGHT = "Canvas height of the solution"
            const val PUBLISHED = "Whether current version of the Solution is published"
            const val DELETE_LIST = "List of the solution UUIDs to delete"
            const val PUBLISH_LIST = "List of dashboard UUIDs where the solution should be published"
            const val SOLUTION_BLOCK = "Rendered solution blocks assigned to this dashboard."
            const val BLOCK_TYPE = "Block type."
            const val BLOCK_NAME = "Block name (if provided)."
            const val BLOCK_CODE = "Block code (if provided)."
            const val BLOCK_POSITION_X = "Block position X (if provided)."
            const val BLOCK_POSITION_Y = "Block position Y (if provided)."
            const val BLOCK_WIDTH = "Block width (if provided)."
            const val BLOCK_HEIGHT = "Block height (if provided)."
            const val BLOCK_PLAYLIST = "Playlist UUID for this block (if provided)."
            const val BLOCK_PAYLOAD = "Additional block data (if provided)."
            const val BLOCK_CHILD = "Child blocks (if any)."
        }
    }

    object Screen {
        const val POSITION_X_MIN = 0L
        const val POSITION_X_MAX = 2_000_000L
        const val POSITION_Y_MIN = 0L
        const val POSITION_Y_MAX = 2_000_000L
        const val NAME_MAX_LENGTH = 255

        object Description {
            const val POSITION_X = "Horizontal position (X) of the screen on the Solution"
            const val POSITION_Y = "Vertical position (Y) of the screen on the Solution"
            const val WIDTH = "Screen width **relative to the Solution canvas width**"
            const val HEIGHT = "Screen height **relative to the Solution canvas height**"
            const val PLAYLIST = "Associated playlist UUID (if assigned)"
            const val SCREEN_WIDGETS = "List of widgets placed on this screen"
        }
    }

    object Pageable {
        const val PAGE = "Current page. Default 1"
        const val PAGE_EXAMPLE = "1"
        const val PAGE_SIZE = "Page size. Default 20"
        const val PAGE_SIZE_EXAMPLE = "20"
        const val SORT_BY = "Sort by field. Default null"
        const val SORT_ORDER = "Sort order desc or asc. Default null"
        const val SORT_ORDER_EXAMPLE = "desc"
    }

    object DashboardLog {
        const val DASHBOARD_UUID = "Dashboard UUID to create log."
        const val CONTENT_UUID = "Content UUID to create log."
        const val LOG_ACTION_START_DATE = "Start date of the log action."
        const val LOG_ACTION_END_DATE = "End date of the log action."
    }

    object Schedule {
        const val MODE_TYPE_MAX = 100L
        const val MODE_TYPE_MIN = 0L
        const val NAME_MAX_LENGTH = 255
    }
}