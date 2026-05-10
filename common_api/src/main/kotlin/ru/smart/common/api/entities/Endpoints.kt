package ru.smart.common.api.entities

object Endpoints {

    internal const val BASE_URL = "/smart-city/api"
    internal const val V1 = "v1"
    internal const val V2 = "v2"

    object DashboardLog {
        const val NAME = "dashboard-logs"
        const val CONTROLLER_V1 = "DashboardLogsV1Controller"
        const val DASHBOARD_LOG_V1 = "$BASE_URL/$V1/${NAME}"
        const val TAG = "Dashboard Logs Controller"
        const val DESCRIPTION_V1 = "Dashboard Logs Controller"

        object Get {
            object Reports {
                const val PATH = "/reports"
                const val DESCRIPTION = "Get dashboard logs report"
            }
        }
    }

    object Dashboards {
        const val NAME = "dashboards"

        const val CONTROLLER_V2 = "DashboardsV2Controller"

        const val DASHBOARDS_V2 = "$BASE_URL/$V2/$NAME"

        const val TAG = "Dashboards Controller"

        const val DESCRIPTION_V2 = "Dashboards Controller VERSION 2"

        object List {
            const val DESCRIPTION = "Get dashboards"
        }

        object Get {
            const val PATH = "/{dashboardUUID}"
            const val DESCRIPTION = "Get dashboard by ID"

            object PublishedSolutions {
                const val PATH = "${Get.PATH}/${PublishedSolution.NAME}"
                const val DESCRIPTION = "Get published solution of dashboard by ID"
            }
        }

        object Create {
            const val DESCRIPTION = "Create dashboard"
        }

        object Update {
            const val PATH = Get.PATH
            const val DESCRIPTION = "Update dashboard by ID"
        }
    }

    object Solutions {
        private const val NAME = "solutions"

        const val CONTROLLER_V2 = "SolutionsV2Controller"

        const val SOLUTIONS_V2 = "$BASE_URL/$V2/${NAME}"

        const val DESCRIPTION_V2 = "Solutions Controller VERSION 2"

        const val TAG = "Solutions Controller"

        object Create {
            const val DESCRIPTION = "Create new solution"
        }

        object List {
            const val DESCRIPTION = "Get solutions"
        }

        object Get {
            const val PATH = "/{solutionUUID}"
            const val DESCRIPTION = "Get solution by ID"
        }

        object Update {
            const val PATH = Get.PATH
            const val DESCRIPTION = "Update solution by ID"
        }

        object Publish {
            const val PATH = "${Solutions.Get.PATH}/${PublishedSolution.NAME}"
            const val DESCRIPTION = "Publish solution on dashboards"
        }

        object Delete {
            const val PATH = Get.PATH
            const val DESCRIPTION = "Delete solution by id"

            object List {
                const val DESCRIPTION = "Delete solutions by ids"
            }
        }

        object Screens {
            private const val NAME = "screens"
            object Create {
                const val PATH = "${Solutions.Get.PATH}/$NAME"
                const val DESCRIPTION = "Create screens of solution"
            }
            object List {
                const val PATH = "${Solutions.Get.PATH}/$NAME"
                const val DESCRIPTION = "Get solution screens"
            }
            object Get {
                const val PATH = "${Solutions.Get.PATH}/$NAME/{screenUUID}"
                const val DESCRIPTION = "Get solution screen by ID"
            }
        }
    }

    object PublishedSolution {
        const val NAME = "published-solutions"
    }
}