package com.example.hemora.repositori

import android.app.Application
import android.content.Context
import com.example.hemora.apiservice.ServiceApiAuth
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit

// # Daftar objek yang disediakan untuk seluruh aplikasi
interface ContainerApp {
    val repositoryAuth: RepositoryAuth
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

    // # Menampilkan isi request dan respons di Logcat
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    // # Client penghubung: header token dan logging
    private val client: OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(authInterceptor)
        .addInterceptor(loggingInterceptor)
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

    // # Repository autentikasi yang dipakai LoginViewModel dan RegisterViewModel
    override val repositoryAuth: RepositoryAuth by lazy {
        JaringanRepositoryAuth(retrofitService)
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