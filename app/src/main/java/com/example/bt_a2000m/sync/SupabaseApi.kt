package com.example.bt_a2000m.sync

import com.example.bt_a2000m.data.db.ScanPair
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.isSuccess
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.InternalSerializationApi
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(InternalSerializationApi::class, ExperimentalSerializationApi::class)
@Serializable
data class ScanPairPayload(
    @SerialName("first_scan_code")
    val firstScanCode: String,
    @SerialName("second_scan_code")
    val secondScanCode: String,
    @SerialName("is_match")
    val isMatch: Boolean,
    @SerialName("created_at_device")
    val createdAtDevice: String,
    @SerialName("device_id")
    val deviceId: String = SupabaseConfig.DEVICE_ID
)

object SupabaseApi {

    private val isoFormatter = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSXXX", Locale.US)

    suspend fun sendScanPairs(pairs: List<ScanPair>) {
        if (pairs.isEmpty()) return

        val payload = pairs.map { pair ->
            ScanPairPayload(
                firstScanCode = pair.firstScanCode,
                secondScanCode = pair.secondScanCode,
                isMatch = pair.isMatch,
                createdAtDevice = isoFormatter.format(Date(pair.createdAt))
            )
        }

        val res = SupabaseHttp.client.post("${SupabaseConfig.REST_BASE_URL}/scan_pairs") {
            setBody(payload)
        }

        if (!res.status.isSuccess()) {
            val errorBody = res.bodyAsText()
            throw Exception("Failed to send scan pairs: ${res.status} - $errorBody")
        }
    }
}
