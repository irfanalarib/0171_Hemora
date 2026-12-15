package com.example.hemora.repositori

import android.app.Application
import android.content.Context
import com.example.hemora.apiservice.ServiceApiAuth
import com.example.hemora.apiservice.ServiceApiProfil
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
    val sessionManager: SessionManager
}

// # Implementasi container: Retrofit, OkHttp (token + logging), dan SessionManager
class DefaultContainerApp(context: Context) : ContainerApp {

    // # Alamat API Node.js lokal; 10.0.2.2 = localhost laptop dari emulator
    private val baseUrl = "http://10.0.2.2:3000/api/"

    override val sessionManager: SessionManager by lazy {
        SessionManager(context)
    }

    // # Menyisipkan header Authorization: Bearer <access token> di setiap request (REQ-11)
    private val authInterceptor = Interceptor { chain ->
        val token = sessionManager.getToken()
        val requestBuilder = chain.request().newBuilder()
        if (!token.isNullOrBlank()) {
            requestBuilder.addHeader("Authorization", "Bearer $token")
        }
        chain.proceed(requestBuilder.build())
    }

    // # TAMBAHAN (REQ-12): dijalankan otomatis saat server membalas 401.
    // # Meminta access token baru dengan refresh token, lalu mengulang request yang gagal.
    private val tokenAuthenticator = object : Authenticator {
        override fun authenticate(route: Route?, response: Response): Request? {
            // # Request login/register/refresh tidak di-refresh, dan request yang sudah diulang tidak diulang lagi
            if (response.request.url.encodedPath.contains("/auth/") || response.priorResponse != null) {
                return null
            }
            val refreshToken = sessionManager.getRefreshToken() ?: return null

            // # Memanggil POST /auth/refresh; jika jaringan putus, sesi tidak dihapus
            val hasil = try {
                retrofitService.refresh(RefreshRequest(refreshToken)).execute()
            } catch (e: IOException) {
                return null
            }

            val tokenBaru = hasil.body()?.data?.accessToken
            if (!hasil.isSuccessful || tokenBaru.isNullOrBlank()) {
                // # Refresh token kedaluwarsa/tidak valid → hapus sesi, pengguna harus login ulang
                if (hasil.code() == 401) sessionManager.clearSession()
                return null
            }

            // # Simpan access token baru lalu ulangi request dengan token tersebut
            sessionManager.saveAccessToken(tokenBaru)
            return response.request.newBuilder()
                .header("Authorization", "Bearer $tokenBaru")
                .build()
        }
    }

    // # Menampilkan isi request dan respons di Logcat
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    // # Client penghubung: header token, logging, dan refresh otomatis
    private val client: OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(authInterceptor)
        .addInterceptor(loggingInterceptor)
        .authenticator(tokenAuthenticator)
        .build()

    // # Retrofit: pengubah JSON <-> data class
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

    // # Service API autentikasi
    private val retrofitService: ServiceApiAuth by lazy {
        retrofit.create(ServiceApiAuth::class.java)
    }

    // Service API profil
    private val serviceApiProfil: ServiceApiProfil by lazy {
        retrofit.create(ServiceApiProfil::class.java)
    }

    // # Service API stok darah
    private val serviceApiStok: ServiceApiStok by lazy {
        retrofit.create(ServiceApiStok::class.java)
    }

    // # Repository autentikasi yang dipakai LoginViewModel dan RegisterViewModel
    override val repositoryAuth: RepositoryAuth by lazy {
        JaringanRepositoryAuth(retrofitService)
    }

    // Repository profil yang dipakai BerandaViewModel dan ProfilViewModel
    override val repositoryProfil: RepositoryProfil by lazy {
        JaringanRepositoryProfil(serviceApiProfil)
    }

    // # Repository stok darah
    override val repositoryStok: RepositoryStok by lazy {
        JaringanRepositoryStok(serviceApiStok)
    }
}

// # Kelas Application, didaftarkan di AndroidManifest (android:name=".repositori.AplikasiHemora")
class AplikasiHemora : Application() {
    lateinit var container: ContainerApp

    override fun onCreate() {
        super.onCreate()
        this.container = DefaultContainerApp(this) // # this = Context untuk SessionManager
    }
}