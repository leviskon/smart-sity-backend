package ru.smart.filestorage.entrypoints.grpc

import com.google.protobuf.Empty
import io.grpc.stub.StreamObserver
import org.lognet.springboot.grpc.GRpcService
import reactor.core.publisher.Mono
import ru.smart.common.rpc.GrpcErrorWrapper
import ru.smart.common.grpc.gen.UuidRequestMsg
import ru.smart.common.logger.ServiceCustomLogger
import ru.smart.filestorage.grpc.gen.*
import ru.smart.filestorage.usecases.*

/**
 * GRPC контроллер для загрузки, получения и удаления файлов публикаций
 */
@GRpcService
class FileServiceGRPCController(
    private val grpcErrorWrapper: GrpcErrorWrapper,
    private val userFileUploadUseCase: CreateUserFileUsecase,
    private val getUserFileUseCase: GetUserFileUsecase,
    private val deleteFilesUsecase: DeleteFilesUsecase,
    private val createClientFilesUsecase: CreateClientFilesUsecase,
    private val deleteClientFilesUsecase: DeleteClientFilesUsecase,
    private val getClientFileUsecase: GetClientFileUsecase,
    private val getFileByUUIDUsecase: GetFileByUUIDUsecase,
    private val createFileUsecase: CreateFileUsecase,
    private val updateFileUsecase: UpdateFileUsecase,
    private val deleteUserFileUsecase: DeleteUserFileUsecase,
    private val getFileUploadProgressUsecase: GetFileUploadProgressUsecase,
    private val uploadClientFileChunkUsecase: UploadClientFileChunkUsecase,
    private val saveFilesFromChunksUsecase: SaveFilesChunksUsecase,
    private val startUploadProgressUsecase: StartUploadProgressUsecase
) : FileServiceGrpc.FileServiceImplBase() {

    private val LOG = ServiceCustomLogger.getLogger(FileServiceGRPCController::class.java)

    override fun deleteFilesByUUIDs(request: UuidsRequestMsg, responseObserver: StreamObserver<Empty>) {
        LOG.info("FileServiceGRPCController.deleteFilesByUUIDs DeleteFilesUsecase for request $request")
        grpcErrorWrapper.entrypoint(responseObserver) {
            deleteFilesUsecase.execute(request)
            Empty.getDefaultInstance()
        }
    }

    override fun uploadUserFile(request: FileUploadRequest, responseObserver: StreamObserver<FileResponse>) {
        LOG.info("FileServiceGRPCController.uploadUserFile execute UserFileUploadUseCase for request $request")
        grpcErrorWrapper.entrypoint(responseObserver) {
            userFileUploadUseCase.execute(request)
        }
    }

    override fun getUserFileByUUID(request: UuidRequestMsg, responseObserver: StreamObserver<FileResponse>) {
        LOG.info("FileServiceGRPCController.getUserFileByUUID execute GetUserFileByUUID for request $request")
        grpcErrorWrapper.entrypoint(responseObserver) {
            getUserFileUseCase.execute(request)
        }
    }

    override fun uploadClientFiles(request: FilesUploadRequest, responseObserver: StreamObserver<FilesResponse>) {
        LOG.info("FileServiceGRPCController.uploadClientFiles execute CreateClientFilesUsecase for request: $request")
        grpcErrorWrapper.entrypoint(responseObserver) {
            createClientFilesUsecase.execute(request)
        }
    }

    override fun getClientFileByUUID(request: UuidRequestMsg, responseObserver: StreamObserver<FileResponse>) {
        LOG.info("FileServiceGRPCController.getClientFileByUUID execute GetClientFileUsecase for request: $request")
        grpcErrorWrapper.entrypoint(responseObserver) {
            getClientFileUsecase.execute(request)
        }
    }

    override fun deleteClientFilesByUUIDs(request: UuidsRequestMsg, responseObserver: StreamObserver<Empty>) {
        LOG.info("FileServiceGRPCController.deleteClientFilesByUUIDs execute DeleteClientFilesUsecase for request: $request")
        grpcErrorWrapper.entrypoint(responseObserver) {
            deleteClientFilesUsecase.execute(request)
            Empty.getDefaultInstance()
        }
    }

    override fun uploadFile(request: FileUploadRequest, responseObserver: StreamObserver<FileResponse>) {
        LOG.info("FileServiceGRPCController.uploadFile execute CreateFileUsecase for request: $request")
        grpcErrorWrapper.entrypoint(responseObserver) {
            createFileUsecase.execute(request)
        }
    }

    override fun updateFile(request: FileUploadRequest, responseObserver: StreamObserver<FileResponse>) {
        LOG.info("FileServiceGRPCController.updateFile execute UpdateFileUsecase for request: $request")
        grpcErrorWrapper.entrypoint(responseObserver) {
            updateFileUsecase.execute(request)
        }
    }

    override fun getFileByUUID(request: UuidRequestMsg, responseObserver: StreamObserver<FileResponse>) {
        LOG.info("FileServiceGRPCController.getFileByUUID execute GetFileByUUIDUsecase for request: $request")
        grpcErrorWrapper.entrypoint(responseObserver) {
            getFileByUUIDUsecase.execute(request)
        }
    }

    override fun deleteUserFileByUUID(request: UuidRequestMsg, responseObserver: StreamObserver<Empty>) {
        LOG.info("FileServiceGRPCController.deleteUserFileByUUID execute DeleteUserFileUsecase for request: $request")
        grpcErrorWrapper.entrypoint(responseObserver) {
            deleteUserFileUsecase.execute(request)
            Empty.getDefaultInstance()
        }
    }

    override fun uploadClientFileStream(
        responseObserver: StreamObserver<FileUploadProcessResponse>
    ): StreamObserver<FilesUploadStream> {
        return object : StreamObserver<FilesUploadStream> {
            var progressUUID: String = ""
            var userUUID: String = ""

            override fun onNext(request: FilesUploadStream) {
                LOG.info("UploadClientFileChunkUsecase executing " +
                        "processUUID: ${request.progressUUID}, " +
                        "fileUuid: ${request.fileChunk.fileUuid}, " +
                        "chunkNumber: ${request.fileChunk.chunkIndex}")

                progressUUID = request.progressUUID
                userUUID = request.userUuid

                Mono.defer {
                    Mono.fromCallable {
                        uploadClientFileChunkUsecase.execute(request)
                    }
                }.subscribe(
                    { },
                    { error ->
                        LOG.error(error.localizedMessage, error)
                        responseObserver.onError(error)
                    }
                )
            }

            override fun onError(t: Throwable) {
                responseObserver.onError(t)
                LOG.error(t.localizedMessage)
            }

            override fun onCompleted() {
                LOG.info("Completed upload files processUUID: $progressUUID")

                Mono.defer {
                    Mono.fromCallable {
                        saveFilesFromChunksUsecase.execute(progressUUID, userUUID)
                    }
                }.subscribe(
                    { response ->
                        responseObserver.onNext(response)
                        responseObserver.onCompleted()
                    },
                    { error ->
                        LOG.error(error.localizedMessage, error)
                        responseObserver.onError(error)
                    }
                )
            }
        }
    }

    override fun getFileUploadStatus(
        request: UuidRequestMsg,
        responseObserver: StreamObserver<FileUploadProcessResponse>
    ) {
        LOG.info("FileServiceGRPCController.getFileUploadStatus executing GetFileUploadProgressUsecase for request: $request")
        grpcErrorWrapper.entrypoint(responseObserver) {
            getFileUploadProgressUsecase.execute(request)
        }
    }

    override fun startUploadProgress(request: StartUploadProgressRequest, responseObserver: StreamObserver<Empty>) {
        LOG.info("FileServiceGRPCController.startUploadProgress executing StartUploadProgressUsecase for request: $request")
        grpcErrorWrapper.entrypoint(responseObserver) {
            startUploadProgressUsecase.execute(request)
            Empty.getDefaultInstance()
        }
    }
}
