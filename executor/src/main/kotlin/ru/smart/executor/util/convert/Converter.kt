package ru.smart.executor.util.convert

import org.apache.commons.io.FilenameUtils
import org.springframework.http.MediaType
import org.springframework.web.multipart.MultipartFile
import ru.smart.common.SmartBadRequestException
import ru.smart.common.api.entities.WsAuthTokenResponseApiModel
import ru.smart.executor.dataproviders.postgres.entities.*
import ru.smart.executor.domain.content.projections.DashboardContentPageProjection
import ru.smart.executor.domain.dashboard.projections.DashboardPageProjection
import ru.smart.executor.dataproviders.postgres.projections.user.UserPageProjection
import ru.smart.executor.domain.content.entities.SmartContent
import ru.smart.executor.domain.dashboard.entities.SmartDashboard
import ru.smart.executor.domain.flightsArrivals.entities.SmartFlightsArrival
import ru.smart.executor.domain.flightsDeparture.entities.SmartFlightsDeparture
import ru.smart.executor.dataproviders.postgres.builders.solution.draft.SolutionUpdateAggregateBuilder
import ru.smart.common.api.entities.file.FileGrpcApiRequest
import ru.smart.executor.entities.request.solution.CreateSolutionApiRequest
import ru.smart.executor.entities.request.solution.UpdateSolutionApiRequest
import ru.smart.executor.entities.request.solution.UpsertScreenWidgetApiRequest
import ru.smart.executor.entities.request.solution.UpsertSolutionScreenApiRequest
import ru.smart.executor.entities.response.auth.AuthResponse
import ru.smart.executor.entities.response.client.ClientApiModel
import ru.smart.executor.entities.response.group.GroupApiModel
import ru.smart.executor.entities.response.currency.CurrencyApiModel
import ru.smart.executor.entities.response.dashboard.DashboardApiModel
import ru.smart.executor.entities.response.content.ContentWithPlaylistsApiModel
import ru.smart.executor.entities.response.content.ContentPageApiModel
import ru.smart.executor.entities.response.dashboard.DashboardPageApiModel
import ru.smart.executor.entities.response.flights.FlightsResponse
import ru.smart.executor.entities.response.playlist.PlaylistApiModel
import ru.smart.executor.entities.response.playlist.PlaylistDetailApiModel
import ru.smart.executor.entities.response.setting.SettingDetailsApiModel
import ru.smart.executor.entities.response.solution.PublishedSolutionDetailApiModel
import ru.smart.executor.entities.response.solution.ScreenApiModel
import ru.smart.executor.entities.response.solution.SolutionApiModel
import ru.smart.executor.entities.response.solution.SolutionDetailApiModel
import ru.smart.executor.entities.response.solution.WidgetApiModel
import ru.smart.executor.entities.response.user.UserApiModel
import ru.smart.executor.entities.response.user.UsersPageApiModel
import ru.smart.executor.entities.response.weather.httpClient.WeatherTemperatureApiModel
import ru.smart.executor.grpc.gen.AuthUserResponse
import ru.smart.executor.entities.response.user.MeApiModel
import ru.smart.common.api.utils.toDateResponseString
import ru.smart.executor.web.socket.grpc.gen.WsAuthTokenMsg
import ru.smart.common.UUIDUtil.toUUID
import ru.smart.common.api.utils.toLocalTime
import ru.smart.common.entities.SolutionBlockTypeEnum
import ru.smart.executor.dataproviders.postgres.projections.playlist.PlaylistPageProjection
import ru.smart.executor.dataproviders.postgres.projections.schedule.ScheduleDetailProjection
import ru.smart.executor.entities.request.schedule.CreateScheduleModeRequest
import ru.smart.executor.entities.request.schedule.CreateScheduleRequest
import ru.smart.executor.entities.response.schedule.ScheduleApiModel
import ru.smart.executor.entities.response.schedule.ScheduleDetailApiModel
import ru.smart.executor.entities.response.schedule.ScheduleModeApiModel
import ru.smart.executor.entities.response.solution.DashboardSolutionApiModel
import ru.smart.executor.entities.request.solution.SolutionBlockApiModel
import ru.smart.executor.entities.response.playlist.PlaylistPageApiModel
import ru.smart.executor.entities.response.setting.SettingApiModel
import ru.smart.executor.util.date.toLocalString
import java.util.*

@Deprecated("Not needed anymore")
fun WsAuthTokenMsg.toApi() = WsAuthTokenResponseApiModel(token)

@Deprecated("Not needed anymore")
fun getMediaType(fileName: String): MediaType {
    return try {
        val extension = FilenameUtils.getExtension(fileName)
        MediaType.parseMediaType("image/$extension")
    } catch (e: Exception) {
        MediaType.APPLICATION_OCTET_STREAM
    }
}

internal fun SmartUser.toApiModel() = UserApiModel(
        userUUID = userUUID.toString(),
        userAvatarUUID = userAvatarUUID,
        userName = userName,
        userPhone = userPhone,
        groupName = groupName,
        userEmail = userEmail,
        fullName = fullName,
        userBlocked = userBlocked,
        commentOnChange = commentOnChange,
        clientUUID = clientUUID,
    )

internal fun SmartUser.toMeApiModel() = MeApiModel(
    userUUID = userUUID,
    userAvatarUUID = userAvatarUUID,
    userName = userName,
    userPhone = userPhone,
    email = userEmail,
    fullName = fullName,
    groupName = groupName
)

internal fun UserPageProjection.toApiModel() = UsersPageApiModel(
    userUUID = userUUID.toString(),
    userAvatarUUID = userAvatarUUID,
    userName = userName,
    userPhone = userPhone,
    groupName = groupName,
    userEmail = userEmail,
    fullName = fullName,
    userBlocked = userBlocked,
    commentOnChange = commentOnChange,
    userPayload = userPayload,
    client = clientUUID?.let {
        ClientApiModel(
            clientUUID = it,
            clientName = clientName ?: "",
            clientDescription = clientDescription,
            isPartner = partner ?: false
        )
    }
)

internal fun AuthUserResponse.toApiModel() =
    AuthResponse(
        accessToken = accessToken,
        refreshToken = refreshToken,
        userUUID = userUUID,
        tokenType = tokenType,
        expiresSeconds = expiresSeconds
    )

internal fun SmartDashboard.toApiModel() = DashboardApiModel(
    dashboardUUID = dashboardUUID.toString(),
    userUUID = userUUID.toString(),
    dashboardName = dashboardName,
    dashboardCode = dashboardCode,
    dashboardType = dashboardType,
    dashboardPayload = dashboardPayload,
)

internal fun CurrencyApiModel.toEntityModel() = SmartCurrency(
    currencyUsd = usd,
    currencyKzt = kzt,
    currencyRub = rub,
    currencyEur = eur,
)

internal fun WeatherTemperatureApiModel.toEntityModel() = SmartWeather(
    weatherDateTimeUnix = dateTimeUnix,
    weatherTemp = main.temp,
    weatherTempMin = main.tempMin,
    weatherTempMax = main.tempMax,
    weatherIcon = details[0].icon,
    weatherDateTime = dateTime,
    weatherDescription = details[0].description,
)

internal fun SmartSetting.toSettingDetailsApiModel() = SettingDetailsApiModel(
    settingUUID = settingUUID.toString(),
    dashboardUUID = dashboardUUID.toString(),
    settingType = settingType,
    settingName = settingName,
    settingValue = settingValue,
)

internal fun SmartContent.toContentWithPlaylistsApiModel(
    playlists: List<PlaylistApiModel> = emptyList()
) = ContentWithPlaylistsApiModel(
    contentUUID = contentUUID,
    fileUUID = fileUUID,
    coverUUID = coverUUID,
    fileType = fileType,
    viewFullscreen = viewFullscreen,
    contentName = contentName,
    contentType = contentType,
    contentCategory = contentCategory,
    groupUUID = groupUUID,
    clientUUID = clientUUID,
    contentStartDateTime = contentStartDateTime?.toLocalDateTime(),
    contentEndDateTime = contentEndDateTime?.toLocalDateTime(),
    playlists = playlists
)

internal fun SmartPlaylist.toPlaylistApiModel() = PlaylistApiModel(
    playlistUUID = playlistUUID,
    playlistName = playlistName
)

internal fun SmartGroup.toGroupApiModel() = GroupApiModel(
    groupUUID = groupUUID,
    groupName = groupName,
    groupDescription = groupDescription,
)

internal fun SmartPlaylist.toPlaylistDetailApiModel() = PlaylistDetailApiModel(
    playListUUID = playlistUUID.toString(),
    playlistName = playlistName,
)

internal fun SmartClient.toClientApiModel() = ClientApiModel(
    clientUUID = clientUUID,
    clientName = clientName,
    isPartner = isPartner,
    clientDescription = clientDescription
)

internal fun PlaylistPageProjection.toPlaylistPageApiModel() = PlaylistPageApiModel(
    playlistUUID = playListUUID,
    playlistName = playlistName,
    coverUUID = playlistCoverUUID,
    playlistContentCount = playlistContentCount,
    playlistDuration = playlistDuration ?: 0.0000,
    playlistSize = playlistSize ?: 0,
    playlistActive = playlistActive,
    updated = playlistUpdated.toLocalString()
)

internal fun DashboardPageProjection.toDashboardPageItemApiModel() = DashboardPageApiModel(
    dashboardUUID = dashboardUUID,
    dashboardName = dashboardName,
    scheduleUUID = scheduleUUID,
    scheduleName = scheduleName,
    dashboardPayload = dashboardPayload,
    dashboardType = dashboardType.name,
    dashboardSize = dashboardType.value,
    dashboardCode = dashboardCode,
    dashboardIsOnline = dashboardIsOnline,
    created = created.toLocalString(),
    updated = updated.toLocalString()
)

internal fun DashboardContentPageProjection.toContentPageApiModel() = ContentPageApiModel (
    contentUUID = contentUUID,
    coverUUID = coverUUID,
    fileUUID = fileUUID,
    contentName = contentName,
    contentCategory = contentCategory.value,
    contentHeight = contentHeight,
    contentWidth = contentWidth,
    contentDuration = contentDuration,
    groupName = groupName,
    clientName = clientName,
    contentStartDateTime = contentStartDateTime?.toDateResponseString(),
    contentEndDateTime = contentEndDateTime?.toDateResponseString(),
    created = created.toLocalString(),
    updated = updated.toLocalString(),
)

internal fun MultipartFile.toFileGrpcRequest() = FileGrpcApiRequest(
    fileUUID = UUID.randomUUID().toString(),
    fileInputStream = inputStream,
    fileTotalBytes = size,
    originalFilename = originalFilename ?: throw SmartBadRequestException("Original filename is missing"),
    contentType = contentType ?: throw SmartBadRequestException("Content type is missing")
)

internal fun SmartFlightsDeparture.toApiModel() = FlightsResponse(
    uuid = id.toString(),
    kg = kg,
    ru = ru,
    en = en,
    created = created.toString(),
    updated = updated.toString(),
)

internal fun SmartFlightsArrival.toApiModel() = FlightsResponse(
    uuid = id.toString(),
    kg = kg,
    ru = ru,
    en = en,
    created = created.toString(),
    updated = updated.toString(),
)

internal fun CreateSolutionApiRequest.toSolution(userName: String) = SmartSolution(
    solutionCode = solutionCode.trim(),
    solutionName = solutionName.trim(),
    solutionWidth = solutionWidth,
    solutionHeight = solutionHeight,
    solutionPayload = solutionPayload,
    createdBy = userName,
    updatedBy = userName,
)

internal fun UpdateSolutionApiRequest.toSolution(userName: String) = SmartSolution(
    solutionCode = solutionCode.trim(),
    solutionName = solutionName.trim(),
    solutionWidth = solutionWidth,
    solutionHeight = solutionHeight,
    solutionPayload = solutionPayload,
    createdBy = userName,
    updatedBy = userName
)

internal fun UpsertScreenWidgetApiRequest.toScreenWidget(
    screenUUID: UUID,
    userName: String
) = SmartScreenWidget(
    screenWidgetUUID = screenWidgetUUID?.toUUID() ?: UUID.randomUUID(),
    screenUUID = screenUUID,
    widgetCode = widgetCode,
    widgetPayload = widgetPayload,
    createdBy = userName,
    updatedBy = userName,
)

internal fun UpsertSolutionScreenApiRequest.toSolutionScreen(
    solutionUUID: UUID,
    userName: String
) = SmartSolutionScreen(
    screenUUID = screenUUID?.toUUID() ?: UUID.randomUUID(),
    solutionUUID = solutionUUID,
    screenName = screenName.trim(),
    screenX = screenX,
    screenY = screenY,
    screenWidth = screenWidth,
    screenHeight = screenHeight,
    playlistUUID = playlistUUID?.toUUID(),
    screenPayload = screenPayload,
    createdBy = userName,
    updatedBy = userName
)

internal fun SmartSolution.toSolutionApiModel() = SolutionApiModel(
    solutionUUID = solutionUUID,
    solutionCode = solutionCode,
    solutionName = solutionName,
    solutionHeight = solutionHeight,
    solutionWidth = solutionWidth,
    solutionPayload = solutionPayload,
    solutionPublished = solutionPublished,
    created = created.toLocalString(),
    updated = updated.toLocalString(),
)

internal fun SmartSolution.toSolutionDetailApiModel(
    solutionScreens: Collection<SmartSolutionScreen>,
    screensWidgetsMap: Map<UUID, List<SmartScreenWidget>>
) = SolutionDetailApiModel(
    solutionUUID = solutionUUID,
    solutionName = solutionName,
    solutionCode = solutionCode,
    solutionWidth = solutionWidth,
    solutionHeight = solutionHeight,
    solutionPayload = solutionPayload,
    solutionPublished = solutionPublished,
    solutionScreens = solutionScreens.toSolitonScreenApiModels(screensWidgetsMap),
    created = created.toLocalString(),
    updated = updated.toLocalString(),
)

internal fun SmartSolutionScreen.toScreenApiModel(
    screensWidgetsMap: Map<UUID, List<SmartScreenWidget>>
) = ScreenApiModel(
    screenUUID = screenUUID,
    screenName = screenName,
    playlistUUID = playlistUUID,
    screenX = screenX,
    screenY = screenY,
    screenHeight = screenHeight,
    screenWidth = screenWidth,
    screenPayload = screenPayload,
    screenWidgets = screensWidgetsMap[screenUUID]?.toScreenWidgetApiModels() ?: emptyList(),
    created = created.toLocalString(),
    updated = updated.toLocalString(),
)

internal fun SmartScreenWidget.toWidgetApiModel() = WidgetApiModel(
    screenWidgetUUID = screenWidgetUUID,
    widgetCode = widgetCode,
    widgetPayload = widgetPayload,
)

internal fun Collection<SmartSolutionScreen>.toSolitonScreenApiModels(
    screensWidgetsMap: Map<UUID, List<SmartScreenWidget>>
) = map { screen -> screen.toScreenApiModel(screensWidgetsMap) }

internal fun List<SmartScreenWidget>.toScreenWidgetApiModels() = map { it.toWidgetApiModel() }

internal fun SmartSolution.toPublishedSolution(userName: String) = SmartPublishedSolution(
    solutionCode = solutionCode,
    solutionName = solutionName,
    solutionWidth = solutionWidth,
    solutionHeight = solutionHeight,
    solutionPayload = solutionPayload,
    createdBy = userName,
    updatedBy = userName,
)

internal fun SmartSolutionScreen.toPublishedSolutionScreen(
    publishedSolution: UUID,
    playlistUUID: UUID,
    userName: String
) = SmartPublishedSolutionScreen(
    solutionUUID = publishedSolution,
    playlistUUID = playlistUUID,
    screenName = screenName,
    screenWidth = screenWidth,
    screenHeight = screenHeight,
    screenPayload = screenPayload,
    screenY = screenY,
    screenX = screenX,
    createdBy = userName,
    updatedBy = userName,
)

internal fun SmartScreenWidget.toPublishedScreenWidget(
    publishedScreenUUID: UUID,
    userName: String
) = SmartPublishedScreenWidget(
    screenUUID = publishedScreenUUID,
    widgetCode = widgetCode,
    widgetPayload = widgetPayload,
    createdBy = userName,
    updatedBy = userName,
)

internal fun SmartPublishedSolution.toPublishedSolutionDetailApiModel(
    publishedSolutionScreens: List<SmartPublishedSolutionScreen>,
    publishedScreensWidgetsMap: Map<UUID, List<SmartPublishedScreenWidget>>
) = PublishedSolutionDetailApiModel(
    solutionUUID = solutionUUID,
    solutionName = solutionName,
    solutionCode = solutionCode,
    solutionWidth = solutionWidth,
    solutionHeight = solutionHeight,
    solutionPayload = solutionPayload,
    solutionScreens = publishedSolutionScreens.toPublishedScreenApiModels(publishedScreensWidgetsMap),
    created = created.toLocalString(),
    updated = updated.toLocalString(),
)

internal fun SmartPublishedSolutionScreen.toPublishedScreenApiModel(
    screensWidgetsMap: Map<UUID, List<SmartPublishedScreenWidget>>
) = ScreenApiModel(
    screenUUID = screenUUID,
    screenName = screenName,
    playlistUUID = playlistUUID,
    screenX = screenX,
    screenY = screenY,
    screenHeight = screenHeight,
    screenWidth = screenWidth,
    screenPayload = screenPayload,
    screenWidgets = screensWidgetsMap[screenUUID]?.toPublishedScreenWidgetApiModels() ?: emptyList(),
    created = created.toLocalString(),
    updated = updated.toLocalString(),
)

internal fun SmartPublishedScreenWidget.toPublishedWidgetApiModel() = WidgetApiModel(
    screenWidgetUUID = screenWidgetUUID,
    widgetCode = widgetCode,
    widgetPayload = widgetPayload,
)

internal fun List<SmartPublishedSolutionScreen>.toPublishedScreenApiModels(
    screensWidgetsMap: Map<UUID, List<SmartPublishedScreenWidget>>
) = map { screen -> screen.toPublishedScreenApiModel(screensWidgetsMap) }

internal fun List<SmartPublishedScreenWidget>.toPublishedScreenWidgetApiModels() =
    map { it.toPublishedWidgetApiModel() }

internal fun SolutionUpdateAggregateBuilder.toSolutionDetailApiModel() : SolutionDetailApiModel {
    return solution.toSolutionDetailApiModel(solutionScreens.values, screensWidgetsMap)
}

internal fun SmartDashboard.toDashboardSolutionApiModel(
    solution: PublishedSolutionDetailApiModel?,
    settings: List<SettingApiModel>?
) = DashboardSolutionApiModel(
    dashboardUUID = dashboardUUID,
    dashboardName = dashboardName,
    dashboardType = dashboardType,
    settings = settings,
    solution = solution?.toSolutionBlockApiModel(),
)

internal fun PublishedSolutionDetailApiModel.toSolutionBlockApiModel() = SolutionBlockApiModel(
    uuid = solutionUUID,
    type = SolutionBlockTypeEnum.SOLUTION,
    name = solutionName,
    code = solutionCode,
    width = solutionWidth,
    height = solutionHeight,
    payload = solutionPayload,
    blocks = solutionScreens.toScreenBlockApiModels()
)

internal fun List<ScreenApiModel>.toScreenBlockApiModels() = map { it.toScreenBlockApiModel() }

internal fun ScreenApiModel.toScreenBlockApiModel() = SolutionBlockApiModel(
    uuid = screenUUID,
    type = SolutionBlockTypeEnum.SCREEN,
    name = screenName,
    width = screenWidth,
    height = screenHeight,
    positionX = screenX,
    positionY = screenY,
    playlistUUID = playlistUUID,
    payload = screenPayload,
    blocks = screenWidgets.toWidgetBlockApiModels()
)

internal fun List<WidgetApiModel>.toWidgetBlockApiModels() = map { it.toWidgetBlockApiModel() }

internal fun WidgetApiModel.toWidgetBlockApiModel() = SolutionBlockApiModel(
    uuid = screenWidgetUUID,
    type = SolutionBlockTypeEnum.WIDGET,
    code = widgetCode.toString(),
    payload = widgetPayload,
    blocks = emptyList()
)

internal fun SmartScheduleMode.toScheduleModeApiModel() = ScheduleModeApiModel(
    modeUUID = modeUUID,
    modeValue = modeValue,
    startTime = startTime.toString(),
    endTime = endTime.toString(),
    created = created.toLocalString(),
    updated = updated.toLocalString(),
)

internal fun CreateScheduleModeRequest.toScheduleMode(scheduleUUID: UUID, userName: String) = SmartScheduleMode(
    scheduleUUID = scheduleUUID,
    modeValue = modeValue,
    startTime = startTime.toLocalTime(),
    endTime = endTime.toLocalTime(),
    createdBy = userName,
    updatedBy = userName,
)

internal fun CreateScheduleRequest.toSchedule(userName: String): SmartSchedule {
    return SmartSchedule(
        scheduleName = scheduleName.trim(),
        createdBy = userName,
        updatedBy = userName
    )
}

internal fun SmartSchedule.toScheduleApiModel(): ScheduleApiModel {
    return ScheduleApiModel(
        scheduleUUID = scheduleUUID,
        scheduleName = scheduleName,
        created = created.toLocalString(),
        updated = updated.toLocalString(),
    )
}

internal fun ScheduleDetailProjection.toScheduleMode() = ScheduleModeApiModel(
    modeUUID = modeUUID!!,
    modeValue = modeValue!!,
    startTime = startTime!!.toString(),
    endTime = endTime!!.toString(),
    created = modeCreated.toLocalString(),
    updated = modeUpdated.toLocalString(),
)

internal fun ScheduleDetailProjection.toScheduleDetail(
    modes: List<ScheduleModeApiModel>,
    dashboardUUIDs: List<UUID>
) = ScheduleDetailApiModel(
    scheduleUUID = scheduleUUID,
    scheduleName = scheduleName,
    scheduleModes = modes,
    dashboardUUIDs = dashboardUUIDs,
    created = scheduleCreated.toLocalString(),
    updated = scheduleUpdated.toLocalString()
)

internal fun List<ScheduleDetailProjection>.toScheduleDetailApiModel(
    dashboardUUIDs: List<UUID>
): ScheduleDetailApiModel {
    val first = this.first()

    val modes = this
        .filter { it.modeUUID != null }
        .map { it.toScheduleMode() }

    return first.toScheduleDetail(modes, dashboardUUIDs)
}