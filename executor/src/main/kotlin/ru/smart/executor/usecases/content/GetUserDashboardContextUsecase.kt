package ru.smart.executor.usecases.content

import org.springframework.stereotype.Service

/**
 * @date 16.02.2023
 * @author Savoskin
 */
//TODO: Выяснить что делать с этим классом
@Service
class GetUserDashboardContextUsecase
//    private val dashboardContentRepository: DashboardContentRepository
{

//    private val LOG = LogManager.getLogger(this::class.java)

    fun execute(
        userUUID: String,
        dashboardUUID: String?
    ) {
//        : List<DashboardContentApiResponse>
//        LOG.info("Execute GetUserProfileContextUsecase. request: $userUUID")
//        val profileContent = if (dashboardUUID != null) {
//            dashboardContentRepository
//                .findByUserUUID(UUID.fromString(userUUID))
//        } else {
//            dashboardContentRepository.findByUserUUID(UUID.fromString(userUUID))
//        }
//        if (profileContent.isNotEmpty()) {
//
//        }
//
//        return emptyList()
    }

}
