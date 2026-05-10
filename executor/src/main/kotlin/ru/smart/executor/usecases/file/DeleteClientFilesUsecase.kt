package ru.smart.executor.usecases.file

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import ru.smart.common.grpc.gen.UuidRequestMsg
import ru.smart.executor.dataproviders.grpc.FileGRPCClient
import ru.smart.filestorage.grpc.gen.UuidsRequestMsg
import java.util.UUID

@Service
class DeleteClientFilesUsecase(
    private val fileGRPCClient: FileGRPCClient,
) {

    private val logger = LogManager.getLogger(this::class.java)

    fun execute(filesUUIDs: List<UUID>) {
        logger.info("DownloadClientFilesUsecase execute for filesUUIDs: $filesUUIDs")
        val uuidsRequestMsg = getUuidRequestMsg(filesUUIDs)
        fileGRPCClient.deleteClientFiles(uuidsRequestMsg)
    }

    private fun getUuidRequestMsg(filesUUIDs: List<UUID>): UuidsRequestMsg {
        val uuidsRequestMsgBuilder = UuidsRequestMsg.newBuilder()

        filesUUIDs.map { uuid ->
            val uuidRequestMsg = UuidRequestMsg.newBuilder()
                .setUuid(uuid.toString())
                .build()
            uuidsRequestMsgBuilder.addFilesUuids(uuidRequestMsg)
        }

        return uuidsRequestMsgBuilder.build()
    }

}