package com.example.looprex.data.remote

import com.example.looprex.data.remote.api.*
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Módulo singleton que configura Retrofit para comunicarse con los microservicios del backend.
 *
 * Proporciona instancias de Retrofit configuradas para cada microservicio:
 * - MS1: Users (puerto 8081)
 * - MS2: Geography (puerto 8082)
 * - MS3: Products (puerto 8083)
 * - MS4: Shopping (puerto 8084)
 */
object RemoteModule {

    // ========== URLs DE LOS MICROSERVICIOS ==========

    private const val BASE_URL_USERS = "https://t5nzwkjd-8081.brs.devtunnels.ms/"
    private const val BASE_URL_GEOGRAPHY = "https://t5nzwkjd-8082.brs.devtunnels.ms/api/"
    private const val BASE_URL_PRODUCTS = "https://t5nzwkjd-8083.brs.devtunnels.ms/api/"
    private const val BASE_URL_SHOPPING = "https://t5nzwkjd-8084.brs.devtunnels.ms/api/"

    // ========== LOGGING INTERCEPTOR ==========
    // Muestra los requests y responses en Logcat para debugging
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY // Muestra todo (headers + body)
    }

    // ========== CLIENTE HTTP ==========
    // Configuración común para todos los microservicios
    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .connectTimeout(30, TimeUnit.SECONDS)    // Timeout de conexión
        .readTimeout(30, TimeUnit.SECONDS)       // Timeout de lectura
        .writeTimeout(30, TimeUnit.SECONDS)      // Timeout de escritura
        .build()

    // ========== RETROFIT PARA USERS (MS1) ==========
    private val retrofitUsers: Retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL_USERS)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    // ========== RETROFIT PARA GEOGRAPHY (MS2) ==========
    private val retrofitGeography: Retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL_GEOGRAPHY)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    // ========== RETROFIT PARA PRODUCTS (MS3) ==========
    private val retrofitProducts: Retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL_PRODUCTS)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    // ========== RETROFIT PARA SHOPPING (MS4) ==========
    private val retrofitShopping: Retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL_SHOPPING)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    // ========== FUNCIONES PARA CREAR SERVICIOS ==========

    /**
     * Crea una instancia del servicio API para Users
     */
    fun <T> createUsersService(service: Class<T>): T {
        return retrofitUsers.create(service)
    }

    /**
     * Crea una instancia del servicio API para Geography
     */
    fun <T> createGeographyService(service: Class<T>): T {
        return retrofitGeography.create(service)
    }

    /**
     * Crea una instancia del servicio API para Products
     */
    fun <T> createProductsService(service: Class<T>): T {
        return retrofitProducts.create(service)
    }

    /**
     * Crea una instancia del servicio API para Shopping
     */
    fun <T> createShoppingService(service: Class<T>): T {
        return retrofitShopping.create(service)
    }

    val usersApi: UsersApi by lazy {
        createUsersService(UsersApi::class.java)
    }

    val geographyApi: GeographyApi by lazy {
        createGeographyService(GeographyApi::class.java)
    }
    val productsApi: ProductsApi by lazy {
        createProductsService(ProductsApi::class.java)
    }

    val shoppingApi: ShoppingApi by lazy {
        retrofitShopping.create(ShoppingApi::class.java)
    }
}