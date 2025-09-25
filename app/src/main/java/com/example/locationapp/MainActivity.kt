package com.example.locationapp

import android.content.Context
import android.Manifest
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.app.ActivityCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.locationapp.ui.theme.LocationAppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val viewModel:LocationViewModel = viewModel()
            LocationAppTheme {
                // A surface container using the 'background' color from the theme
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MyApp(viewModel)
                }
            }
        }
    }
}

@Composable
fun MyApp(viewmodel: LocationViewModel){
    val context = LocalContext.current
    val locationUtils = LocationUtils(context)
    LocationDetails(locationUtils = locationUtils, context = context, viewmodel = LocationViewModel())
}

@Composable
fun LocationDetails(
    locationUtils:LocationUtils,
    viewmodel:LocationViewModel,
    context:Context
){

    val location = viewmodel.location.value

    val address = location?.let {
        locationUtils.reversedGeocodeLocation(location)
    }


    val requestPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
        onResult = { permissions ->
            if(permissions[Manifest.permission.ACCESS_FINE_LOCATION]  == true
                && permissions[Manifest.permission.ACCESS_COARSE_LOCATION]  == true ){
                // You have the permission.
                locationUtils.requestLocationUpdates(viewModel = viewmodel)
            }else{
                //request the permission.
                val rationaleRequired = ActivityCompat.shouldShowRequestPermissionRationale(
                    context as MainActivity,
                    Manifest.permission.ACCESS_FINE_LOCATION
                ) || ActivityCompat.shouldShowRequestPermissionRationale(
                    context as MainActivity,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
                if (rationaleRequired){
                    Toast.makeText(context,"Location Permission is required to use this feature.",Toast.LENGTH_LONG).show()
                }else{
                    Toast.makeText(context,"Location Permission is required to use this feature. Turn on the settings.",Toast.LENGTH_LONG).show()
                }
            }
        }
    )
    Column (
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ){
        if(location!=null){
            Text("Address : ${address}\nLatitude: ${location.latitude} , Longitude: ${location.longitude}")
        }else{
            Text("Location not available")
        }

        Button(onClick = {
            if(locationUtils.hasLocationPermission(context)){
                // Permission already granted, update the location
                locationUtils.requestLocationUpdates(viewmodel)
            }else{
                //request the location permission.
                requestPermissionLauncher.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_COARSE_LOCATION,
                        Manifest.permission.ACCESS_FINE_LOCATION
                    )
                )
            }
        }) {
            Text("Get Location")
        }
    }
}