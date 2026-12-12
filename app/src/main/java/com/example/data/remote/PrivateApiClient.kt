package com.example.data.remote

import com.example.BuildConfig
import com.example.domain.model.CoinServerConfig
import com.example.domain.model.PhoneNormalizer
import com.example.domain.model.StoreSettings
import com.example.domain.model.UserAccount
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.concurrent.TimeUnit

data class AuthApiResult(
    val token: String = "",
    val user: UserAccount,
    val storeSettings: StoreSettings? = null,
    val coinPhone: String = "",
    val message: String = ""
)

class PrivateApiException(
    val statusCode: Int,
    override val message: String,
    val body: String = ""
) : IOException(message)

object PrivateApiClient {

    const val DEFAULT_API_BASE_URL = "https://mahika.mitraweb.it/kasirku"
    const val STORAGE_BUCKET_IMAGES = "kasir-images"

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()
    private val jpegMediaType = "image/jpeg".toMediaType()

    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .writeTimeout(25, TimeUnit.SECONDS)
        .build()

    fun resolveDefaultBaseUrl(): String {
        val fromEnv = BuildConfig.VITE_API_BASE_URL.ifBlank { BuildConfig.API_BASE_URL }.trim().trimEnd('/')
        return if (fromEnv.startsWith("https://")) fromEnv else DEFAULT_API_BASE_URL
    }

    fun normalizeBaseUrl(rawUrl: String): String {
        val trimmed = rawUrl.trim().trimEnd('/')
        if (trimmed.isBlank()) return resolveDefaultBaseUrl()
        val withScheme = if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
            trimmed
        } else {
            "https://$trimmed"
        }
        return withScheme.trimEnd('/')
    }

    fun buildDatabaseTag(baseUrl: String): String {
        val clean = normalizeBaseUrl(baseUrl)
            .removePrefix("https://")
            .removePrefix("http://")
            .substringBefore("/")
            .ifBlank { "mahika.mitraweb.it" }
        return "HOSTING:$clean"
    }

    fun isMissingOptionalResourceError(err: Throwable?): Boolean {
        val e = err as? PrivateApiException ?: return false
        if (e.statusCode == 404 || e.statusCode == 501) return true
        val lower = (e.message + " " + e.body).lowercase()
        return "unknown table" in lower || "doesn't exist" in lower || "route not found" in lower
    }

    fun extractReadableError(err: Throwable?): String {
        if (err == null) return "Kesalahan tidak diketahui"
        if (err is PrivateApiException) {
            val parsedMsg = parseErrorMessageFromBody(err.body)
            if (parsedMsg.isNotBlank()) return parsedMsg
            return when (err.statusCode) {
                401 -> "Sesi tidak valid atau kredensial salah. Silakan login ulang."
                403 -> "Akses ditolak oleh server hosting."
                404 -> "Endpoint server tidak ditemukan (404)."
                409 -> "Data sudah terdaftar di server (konflik duplikat)."
                422 -> "Data yang dikirim tidak valid. Periksa kembali isian Anda."
                in 500..599 -> "Server hosting mahika.mitraweb.it sedang mengalami gangguan (${err.statusCode})."
                else -> err.message
            }
        }
        if (err is UnknownHostException) {
            return "Domain server mahika.mitraweb.it tidak dapat dijangkau. Periksa koneksi internet Anda."
        }
        if (err is SocketTimeoutException) {
            return "Koneksi ke server hosting timeout. Silakan coba lagi."
        }
        if (err is IOException) {
            return err.message?.takeIf { it.isNotBlank() } ?: "Gangguan jaringan ke server hosting."
        }
        return err.message?.takeIf { it.isNotBlank() } ?: err.javaClass.simpleName
    }

    private fun parseErrorMessageFromBody(body: String): String {
        val clean = body.trim()
        if (!clean.startsWith("{")) return ""
        val fromJson = runCatching {
            val obj = JSONObject(clean)
            obj.optString("message").orEmpty().ifBlank {
                obj.optString("error").orEmpty().ifBlank { obj.optString("detail").orEmpty() }
            }
        }.getOrDefault("")
        if (fromJson.isNotBlank()) return fromJson
        val regex = Regex(""""(?:message|error|detail)"\s*:\s*"([^"]+)"""")
        return regex.find(clean)?.groupValues?.getOrNull(1).orEmpty()
    }

    private fun buildRequestBuilder(
        url: String,
        authToken: String = "",
        clientKey: String = ""
    ): Request.Builder {
        val envKey = BuildConfig.API_CLIENT_KEY.trim().takeIf { it != "CONFIGURE_IN_SECRETS_PANEL" }.orEmpty()
        val effectiveKey = clientKey.trim().ifBlank { envKey }
        val builder = Request.Builder()
            .url(url)
            .header("Accept", "application/json")
            .header("X-Server-Code", CoinServerConfig().serverCode)
            .header("X-App-Signature", CoinServerConfig().clientAccessKey)
        if (effectiveKey.isNotBlank()) {
            builder.header("X-Client-Key", effectiveKey)
        }
        if (authToken.isNotBlank()) {
            builder.header("Authorization", "Bearer ${authToken.trim()}")
        }
        return builder
    }

    private suspend fun execute(request: Request): String = withContext(Dispatchers.IO) {
        httpClient.newCall(request).execute().use { resp ->
            val raw = resp.body?.string().orEmpty()
            if (!resp.isSuccessful) {
                val parsed = parseErrorMessageFromBody(raw)
                throw PrivateApiException(
                    statusCode = resp.code,
                    message = parsed.ifBlank { "HTTP ${resp.code}: ${resp.message}" },
                    body = raw
                )
            }
            raw
        }
    }

    suspend fun pingServer(
        baseUrl: String = resolveDefaultBaseUrl(),
        clientKey: String = BuildConfig.API_CLIENT_KEY
    ): Long = withContext(Dispatchers.IO) {
        val cleanUrl = normalizeBaseUrl(baseUrl)
        val start = System.currentTimeMillis()
        val req = buildRequestBuilder("$cleanUrl/api/health", clientKey = clientKey)
            .get()
            .build()
        execute(req)
        (System.currentTimeMillis() - start).coerceAtLeast(1L)
    }

    suspend fun testConnection(
        baseUrl: String = resolveDefaultBaseUrl(),
        authToken: String = "",
        clientKey: String = BuildConfig.API_CLIENT_KEY
    ): Boolean {
        val cleanUrl = normalizeBaseUrl(baseUrl)
        val req = buildRequestBuilder("$cleanUrl/api/health", authToken = authToken, clientKey = clientKey)
            .get()
            .build()
        execute(req)
        return true
    }

    suspend fun sendRegistrationOtp(
        baseUrl: String,
        email: String,
        phone: String,
        clientKey: String = BuildConfig.API_CLIENT_KEY
    ): String {
        val cleanUrl = normalizeBaseUrl(baseUrl)
        val payload = JSONObject().apply {
            put("email", email.trim())
            put("phone", PhoneNormalizer.normalize628(phone).ifBlank { phone.trim() })
            put("no_telepon", PhoneNormalizer.normalize08OrNull(phone) ?: phone.trim())
        }
        val req = buildRequestBuilder("$cleanUrl/api/auth/send-otp", clientKey = clientKey)
            .post(payload.toString().toRequestBody(jsonMediaType))
            .build()
        val raw = execute(req)
        return runCatching {
            JSONObject(raw).optString("message")
        }.getOrDefault("").ifBlank { "Kode verifikasi OTP berhasil dikirim." }
    }

    suspend fun registerAccount(
        baseUrl: String,
        name: String,
        storeName: String,
        email: String,
        phone: String,
        password: String,
        otpCode: String,
        clientKey: String = BuildConfig.API_CLIENT_KEY
    ): AuthApiResult {
        val cleanUrl = normalizeBaseUrl(baseUrl)
        val norm628 = PhoneNormalizer.normalize628(phone)
        val norm08 = PhoneNormalizer.normalize08OrNull(phone).orEmpty()
        val payload = JSONObject().apply {
            put("name", name.trim())
            put("nama", name.trim())
            put("store_name", storeName.trim())
            put("nama_warung", storeName.trim())
            put("email", email.trim())
            put("phone", norm628.ifBlank { phone.trim() })
            put("no_telepon", norm628.ifBlank { phone.trim() })
            put("phone_local", norm08)
            put("password", password)
            put("otp_code", otpCode.trim())
        }
        val req = buildRequestBuilder("$cleanUrl/api/auth/register", clientKey = clientKey)
            .post(payload.toString().toRequestBody(jsonMediaType))
            .build()
        val raw = execute(req)
        return parseAuthApiResult(raw, fallbackEmail = email.trim(), fallbackPhone = norm628.ifBlank { phone.trim() })
    }

    suspend fun login(
        baseUrl: String,
        identifier: String,
        password: String,
        clientKey: String = BuildConfig.API_CLIENT_KEY
    ): AuthApiResult {
        val cleanUrl = normalizeBaseUrl(baseUrl)
        val payload = JSONObject().apply {
            put("identifier", identifier.trim())
            put("username", identifier.trim())
            put("password", password)
        }
        val req = buildRequestBuilder("$cleanUrl/api/auth/login", clientKey = clientKey)
            .post(payload.toString().toRequestBody(jsonMediaType))
            .build()
        val raw = execute(req)
        return parseAuthApiResult(raw, fallbackEmail = identifier.trim(), fallbackPhone = "")
    }

    suspend fun loginCashierToken(
        baseUrl: String,
        tokenKasir: String,
        clientKey: String = BuildConfig.API_CLIENT_KEY
    ): AuthApiResult {
        val cleanUrl = normalizeBaseUrl(baseUrl)
        val payload = JSONObject().apply {
            put("token_kasir", tokenKasir.trim())
        }
        val req = buildRequestBuilder("$cleanUrl/api/auth/kasir-login", clientKey = clientKey)
            .post(payload.toString().toRequestBody(jsonMediaType))
            .build()
        val raw = execute(req)
        return parseAuthApiResult(raw, fallbackEmail = "", fallbackPhone = "")
    }

    private fun parseAuthApiResult(
        raw: String,
        fallbackEmail: String,
        fallbackPhone: String
    ): AuthApiResult {
        val root = JSONObject(raw)
        val dataObj = root.optJSONObject("data") ?: root
        val token = dataObj.optString("token")
            .ifBlank { root.optString("token") }
            .ifBlank { dataObj.optString("access_token") }
        val userObj = dataObj.optJSONObject("user")
            ?: root.optJSONObject("user")
            ?: dataObj
        val user = UserAccount(
            id = userObj.optString("id").ifBlank { "USR-ADMIN" },
            nama = userObj.optString("nama").ifBlank { userObj.optString("name", "Admin") },
            username = userObj.optString("username").ifBlank { fallbackEmail },
            password = userObj.optString("password", ""),
            role = userObj.optString("role", "Admin"),
            email = userObj.optString("email").ifBlank { fallbackEmail },
            fotoUrl = userObj.optString("foto_url").ifBlank { userObj.optString("avatar_url") },
            noTelepon = userObj.optString("no_telepon").ifBlank {
                userObj.optString("phone").ifBlank { fallbackPhone }
            },
            tokenKasir = userObj.optString("token_kasir")
        )
        val storeObj = dataObj.optJSONObject("store_settings") ?: root.optJSONObject("store_settings")
        val store = storeObj?.let { s ->
            StoreSettings(
                namaWarung = s.optString("nama_warung").ifBlank { s.optString("store_name", "Kasir KU") },
                alamat = s.optString("alamat"),
                noTelepon = s.optString("no_telepon").ifBlank { s.optString("phone") },
                catatanStruk = s.optString("catatan_struk", "Terima kasih telah berbelanja!"),
                logoUrl = s.optString("logo_url"),
                printerModul = s.optString("printer_modul", "v1"),
                printerTipe = s.optString("printer_tipe", "Bluetooth"),
                kertasUkuran = s.optString("kertas_ukuran", "58mm"),
                tampilAlamat = s.optBoolean("tampil_alamat", true),
                tampilTelp = s.optBoolean("tampil_telp", true),
                serviceFeeEnabled = s.optBoolean("service_fee_enabled", false),
                serviceFeeName = s.optString("service_fee_name", "Biaya Layanan"),
                serviceFeeType = s.optString("service_fee_type", "NOMINAL"),
                serviceFeeValue = s.optLong("service_fee_value", 0L),
                taxEnabled = s.optBoolean("tax_enabled", false),
                taxName = s.optString("tax_name", "Pajak"),
                taxPercent = s.optDouble("tax_percent", 0.0)
            )
        }
        val coinPhone = dataObj.optString("coin_phone")
            .ifBlank { root.optString("coin_phone") }
            .ifBlank { PhoneNormalizer.normalize08OrNull(user.noTelepon).orEmpty() }
        val message = root.optString("message").ifBlank { dataObj.optString("message") }
        return AuthApiResult(
            token = token,
            user = user,
            storeSettings = store,
            coinPhone = coinPhone,
            message = message
        )
    }

    suspend fun fetchTable(
        baseUrl: String,
        authToken: String,
        clientKey: String,
        table: String,
        updatedAfterMs: Long? = null
    ): List<JSONObject> {
        val cleanUrl = normalizeBaseUrl(baseUrl)
        val query = if (updatedAfterMs != null && updatedAfterMs > 0L) {
            "?updated_after_ms=$updatedAfterMs"
        } else {
            ""
        }
        val req = buildRequestBuilder(
            url = "$cleanUrl/api/sync/$table$query",
            authToken = authToken,
            clientKey = clientKey
        ).get().build()
        val raw = execute(req).trim()
        if (raw.isEmpty()) return emptyList()
        val array = when {
            raw.startsWith("[") -> JSONArray(raw)
            raw.startsWith("{") -> {
                val obj = JSONObject(raw)
                obj.optJSONArray("rows")
                    ?: obj.optJSONArray("data")
                    ?: obj.optJSONArray("items")
                    ?: JSONArray()
            }
            else -> JSONArray()
        }
        return List(array.length()) { idx -> array.optJSONObject(idx) }.filterNotNull()
    }

    suspend fun upsertRows(
        baseUrl: String,
        authToken: String,
        clientKey: String,
        table: String,
        rows: List<JSONObject>
    ): Int {
        if (rows.isEmpty()) return 0
        val cleanUrl = normalizeBaseUrl(baseUrl)
        var total = 0
        rows.chunked(150).forEach { chunk ->
            val payload = JSONObject().apply {
                put("rows", JSONArray(chunk))
            }
            val req = buildRequestBuilder(
                url = "$cleanUrl/api/sync/$table/upsert",
                authToken = authToken,
                clientKey = clientKey
            ).post(payload.toString().toRequestBody(jsonMediaType)).build()
            execute(req)
            total += chunk.size
        }
        return total
    }

    suspend fun deleteByIds(
        baseUrl: String,
        authToken: String,
        clientKey: String,
        table: String,
        idColumn: String,
        ids: Collection<String>
    ) {
        val cleanIds = ids.map { it.trim() }.filter { it.isNotBlank() }.distinct()
        if (cleanIds.isEmpty()) return
        val cleanUrl = normalizeBaseUrl(baseUrl)
        cleanIds.chunked(150).forEach { chunk ->
            val payload = JSONObject().apply {
                put("id_column", idColumn)
                put("ids", JSONArray(chunk))
            }
            val req = buildRequestBuilder(
                url = "$cleanUrl/api/sync/$table/delete",
                authToken = authToken,
                clientKey = clientKey
            ).post(payload.toString().toRequestBody(jsonMediaType)).build()
            execute(req)
        }
    }

    suspend fun deleteAllRows(
        baseUrl: String,
        authToken: String,
        clientKey: String,
        table: String
    ) {
        val cleanUrl = normalizeBaseUrl(baseUrl)
        val req = buildRequestBuilder(
            url = "$cleanUrl/api/sync/$table",
            authToken = authToken,
            clientKey = clientKey
        ).delete().build()
        execute(req)
    }

    suspend fun adjustProductStock(
        baseUrl: String,
        authToken: String,
        clientKey: String,
        productId: String,
        delta: Int
    ) {
        if (delta == 0 || productId.isBlank()) return
        val cleanUrl = normalizeBaseUrl(baseUrl)
        val payload = JSONObject().apply {
            put("product_id", productId)
            put("delta", delta)
        }
        val req = buildRequestBuilder(
            url = "$cleanUrl/api/sync/products/adjust-stock",
            authToken = authToken,
            clientKey = clientKey
        ).post(payload.toString().toRequestBody(jsonMediaType)).build()
        execute(req)
    }

    suspend fun uploadImage(
        baseUrl: String,
        authToken: String,
        clientKey: String,
        fileName: String,
        jpegBytes: ByteArray
    ): String {
        val cleanUrl = normalizeBaseUrl(baseUrl)
        val multipartBody = MultipartBody.Builder()
            .setType(MultipartBody.FORM)
            .addFormDataPart("folder", STORAGE_BUCKET_IMAGES)
            .addFormDataPart(
                "file",
                fileName,
                jpegBytes.toRequestBody(jpegMediaType)
            )
            .build()
        val req = buildRequestBuilder(
            url = "$cleanUrl/api/storage/upload",
            authToken = authToken,
            clientKey = clientKey
        ).post(multipartBody).build()
        val raw = execute(req)
        val obj = JSONObject(raw)
        val url = obj.optString("url")
            .ifBlank { obj.optJSONObject("data")?.optString("url").orEmpty() }
        if (url.isBlank()) {
            throw IOException("Server tidak mengembalikan URL gambar.")
        }
        return if (url.startsWith("http")) url else "$cleanUrl/${url.trimStart('/')}"
    }
}
