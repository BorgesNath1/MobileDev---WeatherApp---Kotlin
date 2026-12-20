package com.example.weatherapp.api

import android.content.Context
import android.graphics.Bitmap
import androidx.core.graphics.drawable.toBitmap
import coil.ImageLoader
import coil.request.ImageRequest
import com.google.android.gms.maps.model.LatLng
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.Call
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class WeatherService (private val context: Context) {
    private var weatherAPI : WeatherServiceAPI

    private val imageLoader = ImageLoader.Builder(context)
        .allowHardware(false).build()

    init {
        val retrofitAPI = Retrofit.Builder().baseUrl(WeatherServiceAPI.BASE_URL)
            .addConverterFactory(GsonConverterFactory.create()).build()
        weatherAPI = retrofitAPI.create(WeatherServiceAPI::class.java)
    }
// PRÁTICA 12 - IMPLEMENTAÇÃO DE CORROTINAS
//    fun getName(lat: Double, lng: Double, onResponse: (String?) -> Unit){
//        search("$lat,$lng") { list ->
//            list?.forEach{ onResponse(it.name)}
//
//        }
//    }

    suspend fun getName(lat: Double, lng: Double): String? = withContext(Dispatchers.IO) {
        search("$lat,$lng")?.firstOrNull()?.name // retorno - codigo modificado de acordo com o get location onde também foi usado firstornull()
    }

    suspend fun getLocation(name: String): LatLng? = withContext(Dispatchers.IO) {
        val result = search(name)?.firstOrNull()
        val lat = result?.lat
        val lng = result?.lon
        if (lat != null && lng != null){
            LatLng(lat,lng)
        } else {
            null
        }
    }

    // depreciado na prática 12 - implementação de corrotinas
//    fun search (query: String, onResponse: (List<APILocation>?) -> Unit){
//        val call: Call<List<APILocation>?> = weatherAPI.search(query)
//        searches.add(call)
//        call.enqueue(object : Callback<List<APILocation>?> {
//            override fun onResponse(
//                call: Call<List<APILocation>?>,
//                response: Response<List<APILocation>?>
//            ) {
//                onResponse(response.body())
//                searches.remove(call)
//            }
//
//            override fun onFailure(call: Call<List<APILocation>?>, t: Throwable) {
//                Log.w("WeatherApp WARNING",""+t.message)
//                onResponse(null)
//                searches.remove(call)
//            }
//        })
//    }

    suspend fun search(query: String): List<APILocation>? = withContext(Dispatchers.IO) {
        val call: Call<List<APILocation>?> = weatherAPI.search(query)
        call.execute().body()
    }

    suspend fun getWeather(name: String): APICurrentWeather? =
        withContext(Dispatchers.IO) {
            val call: Call<APICurrentWeather?> = weatherAPI.weather(name)
            call.execute().body() // retorno
        }

    suspend fun getForecast(name: String) : APIWeatherForecast? =
        withContext(Dispatchers.IO){
        val call: Call<APIWeatherForecast?> = weatherAPI.forecast(name)
            call.execute().body()
    }

    suspend fun getBitmap(imgUrl: String) : Bitmap? = withContext(Dispatchers.IO) {
        val request = ImageRequest.Builder(context).data(imgUrl)
            .allowHardware(false).build()
        val response = imageLoader.execute(request)
        response.drawable?.toBitmap()
    }


}