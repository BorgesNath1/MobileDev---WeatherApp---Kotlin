package com.example.weatherapp.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.weatherapp.MainViewModel
import com.example.weatherapp.R
import com.example.weatherapp.model.Forecast
import java.text.DecimalFormat

@Composable
fun HomePage(modifier : Modifier = Modifier,
             viewModel: MainViewModel) {
// Depreciado na prática 12 - Implementação de Corrotinas
    //    //puxa o nome da cidade carregada no viewModel.city, procura o objeto com este nome e carrega ele na variável para validação do 'monitored' no icon
//    val city = viewModel.cities.find{ it.name == viewModel.city}
//    //verifica se a city é monitored e altera o icon do notifications
//    val icon = if (city?.monitored == true) {
//        Icons.Filled.Notifications
//    } else {
//        Icons.Outlined.Notifications
//    }
    Column(
        modifier = modifier.fillMaxSize()
            .background(Color.LightGray)
//            .wrapContentSize(Alignment.Center),
    ) {
        if(viewModel.city == null){
            Column(
                modifier = modifier.fillMaxSize()
                    .background(Color.LightGray)
                    .wrapContentSize(Alignment.Center)
            ){
                Text(
                    text = "Selecione uma cidade!",
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    textAlign = TextAlign.Center,
                    fontSize = 28.sp
                )
            }
        }
        else {
            val cities = viewModel.cities.collectAsStateWithLifecycle(emptyMap()).value
            val city = cities[viewModel.city!!]
            val weather = viewModel.weather.collectAsStateWithLifecycle(emptyMap())
                .value[viewModel.city!!]
            val icon = if (city?.monitored == true) Icons.Filled.Notifications else
                Icons.Outlined.Notifications
            val forecasts = viewModel.forecast.collectAsStateWithLifecycle(emptyMap())
                .value[viewModel.city!!]
            LaunchedEffect(viewModel.city!!) {
                viewModel.loadWeather(viewModel.city!!) // carrega o clima atual quando aberto pela notificação
                viewModel.loadForecast(viewModel.city!!)
            }
            Row{
                AsyncImage(
                    model = weather?.imgUrl,
                    modifier = modifier.size(140.dp),
                    error = painterResource(id = R.drawable.loading),
                    contentDescription = "Imagem"
                )
                Column{
                    Row{
                        Spacer(modifier = modifier.size(12.dp))
                        Text(
                            text = viewModel.city ?: "Selecione uma cidade...",
                            fontSize = 28.sp
                        )
                        Icon( imageVector = icon, contentDescription = "Monitorada?",
                            modifier = Modifier.size(32.dp).clickable {
                                viewModel.update(city = city!!.copy(monitored = !city.monitored))
                            }
                        )
                    }
                    viewModel.city?.let { name ->
                        val weather = weather
                        Spacer(modifier = modifier.size(12.dp))
                        Text(
                            text = weather?.desc ?: "...",
                            fontSize = 22.sp
                        )
                        Spacer(modifier = modifier.size(12.dp))
                        Text( text = "Temp: " + weather?.temp + "°C",
                            fontSize = 22.sp
                        )
                    }
                }
            }
            forecasts?.let { forecasts ->
                LazyColumn {
                    items(items = forecasts) { forecast ->
                        ForecastItem(forecast, onClick = { })
                    }
                }
            }
        }
    }
}

@Composable
fun ForecastItem(forecast: Forecast,
                 modifier: Modifier = Modifier,
                 onClick: (Forecast) -> Unit)
{
    val format = DecimalFormat("#.0")
    val tempMin = format.format(forecast.tempMin)
    val tempMax = format.format(forecast.tempMax)

    Row(
        modifier = modifier.fillMaxWidth().padding(12.dp)
            .clickable( onClick = { onClick(forecast)}),
        verticalAlignment = Alignment.CenterVertically
    ){
        AsyncImage(
            model = forecast.imgUrl,
            modifier = modifier.size(70.dp),
            error = painterResource(id = R.drawable.loading),
            contentDescription = "Imagem"
        )
        Column(
            modifier = modifier.fillMaxWidth().padding(12.dp)
                .clickable( onClick = { onClick(forecast)}),
            verticalArrangement = Arrangement.Center
        )
        {
            Text(modifier = modifier, text = forecast.weather, fontSize = 20.sp)
            Text(modifier = modifier, text = forecast.date, fontSize = 20.sp)
            Spacer(modifier = modifier.size(12.dp))
            Row {
                Text(modifier = modifier, text = "Min:$tempMin°C", fontSize = 16.sp)
                Spacer(modifier = modifier.size(5.dp))
                Text(modifier = modifier, text = "Max:$tempMax°C", fontSize = 16.sp)
            }

        }
    }
}