package ru.smart.common.domain.dataproviders.postgres.entities

object Messages {
    object Solution {
        const val NOT_FOUND = "validation.solution.not.found"
    }

    object Screen {
        const val NOT_FOUND = "validation.screen.not.found"
        const val INVALID_POSITION = "validation.screen.invalid.position"
        const val INVALID_HEIGHT = "validation.screen.invalid.height"
        const val INVALID_WIDTH = "validation.screen.invalid.width"
    }

    object DateRange {
        const val INVALID_DATE_FORMAT = "validation.date.range.invalid.format"
        const val INVALID_DATE_RANGE = "validation.date.range.invalid"
    }

    object ScreenItem {
        const val NOT_FOUND = "validation.screen.item.not.found"
        const val INVALID_ORDER = "validation.screen.item.invalid.order"
        const val DUPLICATE_ORDER = "validation.screen.item.duplicate.order"
    }

    object PublishedSolution {
        const val NOT_FOUND = "validation.published.solution.not.found"
    }

    object Content {
        const val SOME_NOT_FOUND = "validation.content.some.not.found"
        const val NOT_FOUND = "validation.content.not.found"
    }

    object DashboardLog {
        const val TYPE_VIDEO_INVALID = "validation.dashboard.log.type.video.invalid"
        const val SHOW_DATE_NOT_SET = "validation.dashboard.log.content.show.date.not.set"
    }

    object Dashboard {
        const val NOT_FOUND = "validation.dashboard.not.found"
    }
}