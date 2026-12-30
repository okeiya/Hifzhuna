package com.hifzhuna.app.data.remote.drive

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import java.io.File
import java.io.FilterInputStream
import java.io.IOException
import java.io.InputStream
import javax.inject.Inject
import javax.inject.Singleton

data class DriveRemoteFile(
    val fileId: String,
    val name: String,
    val sizeBytes: Long
)

data class DriveRemoteRecording(
    val fileId: String,
    val relativePath: String,
    val fileName: String,
    val sizeBytes: Long
)

@Singleton
class HifzhunaDriveRestClient @Inject constructor(
    private val okHttpClient: OkHttpClient
) {
    private companion object {
        const val DRIVE_FILES_ENDPOINT = "https://www.googleapis.com/drive/v3/files"
        const val DRIVE_UPLOAD_ENDPOINT = "https://www.googleapis.com/upload/drive/v3/files"
        const val SPACE_APP_DATA = "appDataFolder"
        const val PROP_KIND = "kind"
        const val PROP_KIND_RECORDING = "recording"
        const val PROP_RELATIVE_PATH = "relativePath"

        val MEDIA_TYPE_JSON = "application/json; charset=utf-8".toMediaType()
        val MEDIA_TYPE_MP4_AUDIO = "audio/mp4".toMediaType()
        val MEDIA_TYPE_MULTIPART_RELATED = "multipart/related".toMediaType()
    }

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = false
        explicitNulls = false
    }

    suspend fun findLatestBackupSnapshot(
        accessToken: String,
        fileName: String
    ): DriveRemoteFile? = withContext(Dispatchers.IO) {
        val escapedName = fileName.replace("'", "\\'")
        val url = DRIVE_FILES_ENDPOINT.toHttpUrl().newBuilder()
            .addQueryParameter("spaces", SPACE_APP_DATA)
            .addQueryParameter("q", "name = '$escapedName' and trashed = false")
            .addQueryParameter("orderBy", "modifiedTime desc")
            .addQueryParameter("pageSize", "1")
            .addQueryParameter("fields", "files(id,name,size)")
            .build()

        val request = Request.Builder()
            .url(url)
            .header("Authorization", "Bearer $accessToken")
            .get()
            .build()

        val bodyText = executeForString(request)
        val parsed = json.decodeFromString<DriveFileListDto>(bodyText)
        val first = parsed.files.firstOrNull() ?: return@withContext null

        DriveRemoteFile(
            fileId = first.id,
            name = first.name,
            sizeBytes = first.size?.toLongOrNull() ?: 0L
        )
    }

    suspend fun upsertBackupSnapshotJson(
        accessToken: String,
        fileName: String,
        jsonContent: String
    ) = withContext(Dispatchers.IO) {
        val existing = findLatestBackupSnapshot(accessToken, fileName)
        val mediaBody = jsonContent.toRequestBody(MEDIA_TYPE_JSON)

        if (existing == null) {
            val metadataJson = json.encodeToString(
                DriveCreateMetadataDto(
                    name = fileName,
                    parents = listOf(SPACE_APP_DATA)
                )
            )
            uploadMultipart(
                accessToken = accessToken,
                targetUrl = "$DRIVE_UPLOAD_ENDPOINT?uploadType=multipart",
                method = "POST",
                metadataJson = metadataJson,
                mediaBody = mediaBody
            )
        } else {
            val metadataJson = json.encodeToString(
                DriveUpdateMetadataDto(name = fileName)
            )
            uploadMultipart(
                accessToken = accessToken,
                targetUrl = "$DRIVE_UPLOAD_ENDPOINT/${existing.fileId}?uploadType=multipart",
                method = "PATCH",
                metadataJson = metadataJson,
                mediaBody = mediaBody
            )
        }
    }

    suspend fun downloadTextFile(
        accessToken: String,
        fileId: String
    ): String = withContext(Dispatchers.IO) {
        val url = "$DRIVE_FILES_ENDPOINT/$fileId".toHttpUrl().newBuilder()
            .addQueryParameter("alt", "media")
            .build()

        val request = Request.Builder()
            .url(url)
            .header("Authorization", "Bearer $accessToken")
            .get()
            .build()

        executeForString(request)
    }

    suspend fun listRecordingFiles(
        accessToken: String
    ): List<DriveRemoteRecording> = withContext(Dispatchers.IO) {
        val results = mutableListOf<DriveRemoteRecording>()
        var pageToken: String? = null

        do {
            val urlBuilder = DRIVE_FILES_ENDPOINT.toHttpUrl().newBuilder()
                .addQueryParameter("spaces", SPACE_APP_DATA)
                .addQueryParameter(
                    "q",
                    "appProperties has { key='$PROP_KIND' and value='$PROP_KIND_RECORDING' } and trashed = false"
                )
                .addQueryParameter("pageSize", "1000")
                .addQueryParameter("fields", "nextPageToken,files(id,name,size,appProperties)")

            if (!pageToken.isNullOrBlank()) {
                urlBuilder.addQueryParameter("pageToken", pageToken)
            }

            val request = Request.Builder()
                .url(urlBuilder.build())
                .header("Authorization", "Bearer $accessToken")
                .get()
                .build()

            val parsed = json.decodeFromString<DriveFileListDto>(executeForString(request))
            parsed.files.forEach { dto ->
                val relPath = dto.appProperties?.get(PROP_RELATIVE_PATH)
                if (!relPath.isNullOrBlank()) {
                    results += DriveRemoteRecording(
                        fileId = dto.id,
                        relativePath = relPath,
                        fileName = dto.name,
                        sizeBytes = dto.size?.toLongOrNull() ?: 0L
                    )
                }
            }
            pageToken = parsed.nextPageToken
        } while (!pageToken.isNullOrBlank())

        results
    }

    suspend fun uploadOrUpdateRecording(
        accessToken: String,
        relativePath: String,
        file: File,
        existingFileId: String?
    ) = withContext(Dispatchers.IO) {
        val properties = mapOf(
            PROP_KIND to PROP_KIND_RECORDING,
            PROP_RELATIVE_PATH to relativePath
        )
        val mediaBody = file.asRequestBody(MEDIA_TYPE_MP4_AUDIO)

        if (!existingFileId.isNullOrBlank()) {
            val metadataJson = json.encodeToString(
                DriveUpdateMetadataDto(
                    name = file.name,
                    appProperties = properties
                )
            )
            try {
                uploadMultipart(
                    accessToken = accessToken,
                    targetUrl = "$DRIVE_UPLOAD_ENDPOINT/$existingFileId?uploadType=multipart",
                    method = "PATCH",
                    metadataJson = metadataJson,
                    mediaBody = mediaBody
                )
                return@withContext
            } catch (ex: IOException) {
                if (!ex.message.orEmpty().contains("HTTP 404")) {
                    throw ex
                }
            }
        }

        val createMetadata = json.encodeToString(
            DriveCreateMetadataDto(
                name = file.name,
                parents = listOf(SPACE_APP_DATA),
                appProperties = properties
            )
        )
        uploadMultipart(
            accessToken = accessToken,
            targetUrl = "$DRIVE_UPLOAD_ENDPOINT?uploadType=multipart",
            method = "POST",
            metadataJson = createMetadata,
            mediaBody = mediaBody
        )
    }

    fun openDownloadStream(
        accessToken: String,
        fileId: String
    ): InputStream {
        val url = "$DRIVE_FILES_ENDPOINT/$fileId".toHttpUrl().newBuilder()
            .addQueryParameter("alt", "media")
            .build()

        val request = Request.Builder()
            .url(url)
            .header("Authorization", "Bearer $accessToken")
            .get()
            .build()

        val response = okHttpClient.newCall(request).execute()
        if (!response.isSuccessful) {
            val errBody = runCatching { response.body?.string() }.getOrNull().orEmpty()
            response.close()
            throw buildHttpException(response.code, errBody)
        }

        val bodyStream = response.body?.byteStream()
        if (bodyStream == null) {
            response.close()
            throw IOException("Body respons Drive kosong untuk file $fileId.")
        }

        return ResponseClosingInputStream(bodyStream, response)
    }

    private fun uploadMultipart(
        accessToken: String,
        targetUrl: String,
        method: String,
        metadataJson: String,
        mediaBody: okhttp3.RequestBody
    ) {
        val multipartBody = MultipartBody.Builder()
            .setType(MEDIA_TYPE_MULTIPART_RELATED)
            .addPart(metadataJson.toRequestBody(MEDIA_TYPE_JSON))
            .addPart(mediaBody)
            .build()

        val request = Request.Builder()
            .url(targetUrl)
            .header("Authorization", "Bearer $accessToken")
            .method(method, multipartBody)
            .build()

        executeForString(request)
    }

    private fun executeForString(request: Request): String {
        okHttpClient.newCall(request).execute().use { response ->
            val rawBody = response.body?.string().orEmpty()
            if (!response.isSuccessful) {
                throw buildHttpException(response.code, rawBody)
            }
            return rawBody
        }
    }

    private fun buildHttpException(code: Int, details: String): IOException {
        val prefix = if (code == 401) "HTTP 401 Unauthorized" else "HTTP $code"
        return IOException("$prefix dari Google Drive: ${details.take(200)}")
    }

    private class ResponseClosingInputStream(
        delegate: InputStream,
        private val response: Response
    ) : FilterInputStream(delegate) {
        override fun close() {
            try {
                super.close()
            } finally {
                response.close()
            }
        }
    }

    @Serializable
    private data class DriveFileListDto(
        val nextPageToken: String? = null,
        val files: List<DriveFileDto> = emptyList()
    )

    @Serializable
    private data class DriveFileDto(
        val id: String,
        val name: String = "",
        val size: String? = null,
        val appProperties: Map<String, String>? = null
    )

    @Serializable
    private data class DriveCreateMetadataDto(
        val name: String,
        val parents: List<String>,
        val appProperties: Map<String, String>? = null
    )

    @Serializable
    private data class DriveUpdateMetadataDto(
        val name: String,
        val appProperties: Map<String, String>? = null
    )
}