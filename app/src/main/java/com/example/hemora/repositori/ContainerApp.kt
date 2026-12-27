package com.example.hemora.repositori

import android.app.Application
import android.content.Context
import com.example.hemora.apiservice.ServiceApiAuth
import com.example.hemora.apiservice.ServiceApiJadwal
import com.example.hemora.apiservice.ServiceApiPendonor
import com.example.hemora.apiservice.ServiceApiPermintaan
import com.example.hemora.apiservice.ServiceApiProfil
import com.example.hemora.apiservice.ServiceApiRiwayat
import com.example.hemora.apiservice.ServiceApiStok
import com.example.hemora.modeldata.RefreshRequest
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.Authenticator
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import java.io.IOException

// # Daftar objek yang disediakan untuk seluruh aplikasi
interface ContainerApp {
    val repositoryAuth: RepositoryAuth
    val repositoryProfil: RepositoryProfil
    val repositoryStok: RepositoryStok
    val repositoryPendonor: RepositoryPendonor
    val repositoryPermintaan: RepositoryPermintaan
    val repositoryRiwayat: RepositoryRiwayat
    val repositoryJadwal: RepositoryJadwal
    val sessionManager: SessionManager
    val penyimpananLokal: PenyimpananLokal
    val penyimpananDokumen: PenyimpananDokumen
}

// # Implementasi container: Retrofit, OkHttp (token + logging), SessionManager, dan penyimpanan lokal
class DefaultContainerApp(context: Context) : ContainerApp {

    private val baseUrl = "http://10.0.2.2:3000/api/"

    override val sessionManager: SessionManager by lazy {
        SessionManager(context)
    }

    override val penyimpananLokal: PenyimpananLokal by lazy {
        PenyimpananLokal(context)
    }

    override val penyimpananDokumen: PenyimpananDokumen by lazy {
        PenyimpananDokumen(context, sessionManager)
    }

    // # Menyisipkan header Authorization: Bearer <access token> (REQ-11)
    private val authInterceptor = Interceptor { chain ->
        val token = sessionManager.getToken()
        val requestBuilder = chain.request().newBuilder()
        if (!token.isNullOrBlank()) {
            requestBuilder.addHeader("Authorization", "Bearer $token")
        }
        chain.proceed(requestBuilder.build())
    }

    // # TAMBAHAN (REQ-12): meminta access token baru saat server membalas 401
    private val tokenAuthenticator = object : Authenticator {
        override fun authenticate(route: Route?, response: Response): Request? {
            if (response.request.url.encodedPath.contains("/auth/") || response.priorResponse != null) {
                return null
            }
            val refreshToken = sessionManager.getRefreshToken() ?: return null

            val hasil = try {
                retrofitService.refresh(RefreshRequest(refreshToken)).execute()
            } catch (e: IOException) {
                return null
            }

            val tokenBaru = hasil.body()?.data?.accessToken
            if (!hasil.isSuccessful || tokenBaru.isNullOrBlank()) {
                if (hasil.code() == 401) sessionManager.clearSession()
                return null
            }

            sessionManager.saveAccessToken(tokenBaru)
            return response.request.newBuilder()
                .header("Authorization", "Bearer $tokenBaru")
                .build()
        }
    }

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BASIC
    }

    private val client: OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(authInterceptor)
        .addInterceptor(loggingInterceptor)
        .authenticator(tokenAuthenticator)
        .build()

    private val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(baseUrl)
        .addConverterFactory(
            Json {
                ignoreUnknownKeys = true
                prettyPrint = true
                isLenient = true
            }.asConverterFactory("application/json".toMediaType())
        )
        .client(client)
        .build()

    private val retrofitService: ServiceApiAuth by lazy {
        retrofit.create(ServiceApiAuth::class.java)
    }

    private val serviceApiProfil: ServiceApiProfil by lazy {
        retrofit.create(ServiceApiProfil::class.java)
    }

    private val serviceApiStok: ServiceApiStok by lazy {
        retrofit.create(ServiceApiStok::class.java)
    }

    private val serviceApiPendonor: ServiceApiPendonor by lazy {
        retrofit.create(ServiceApiPendonor::class.java)
    }

    private val serviceApiPermintaan: ServiceApiPermintaan by lazy {
        retrofit.create(ServiceApiPermintaan::class.java)
    }

    private val serviceApiRiwayat: ServiceApiRiwayat by lazy {
        retrofit.create(ServiceApiRiwayat::class.java)
    }

    private val serviceApiJadwal: ServiceApiJadwal by lazy {
        retrofit.create(ServiceApiJadwal::class.java)
    }

    override val repositoryAuth: RepositoryAuth by lazy {
        JaringanRepositoryAuth(retrofitService)
    }

    override val repositoryProfil: RepositoryProfil by lazy {
        JaringanRepositoryProfil(serviceApiProfil)
    }

    override val repositoryStok: RepositoryStok by lazy {
        JaringanRepositoryStok(serviceApiStok)
    }

    override val repositoryPendonor: RepositoryPendonor by lazy {
        JaringanRepositoryPendonor(serviceApiPendonor)
    }

    override val repositoryPermintaan: RepositoryPermintaan by lazy {
        JaringanRepositoryPermintaan(serviceApiPermintaan)
    }

    override val repositoryRiwayat: RepositoryRiwayat by lazy {
        JaringanRepositoryRiwayat(serviceApiRiwayat)
    }

    override val repositoryJadwal: RepositoryJadwal by lazy {
        JaringanRepositoryJadwal(serviceApiJadwal)
    }
}

// # Kelas Application yang membuat container saat aplikasi dibuka
class AplikasiHemora : Application() {
    lateinit var container: ContainerApp

    override fun onCreate() {
        super.onCreate()
        this.container = DefaultContainerApp(this)
    }
}
