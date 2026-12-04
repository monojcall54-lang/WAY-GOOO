package com.example.core.di

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.core.config.AppConfig
import com.example.core.session.DataStoreSessionStore
import com.example.core.session.SessionStore
import com.example.data.auth.AuthProvider
import com.example.data.auth.AuthRepository
import com.example.data.auth.DevTestingOtpAuthProvider
import com.example.data.location.DataStoreSavedLocationsStore
import com.example.data.location.DeviceGpsService
import com.example.data.location.LocationNetworkService
import com.example.data.location.LocationRepository
import com.example.data.location.SavedLocationsStore
import com.example.ui.auth.AuthViewModel
import com.example.ui.home.HomeViewModel

class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    val appConfig: AppConfig = AppConfig()
    val sessionStore: SessionStore = DataStoreSessionStore(appContext)
    val authProvider: AuthProvider = DevTestingOtpAuthProvider(config = appConfig)
    val authRepository: AuthRepository = AuthRepository(
        authProvider = authProvider,
        sessionStore = sessionStore,
    )

    val locationNetworkService: LocationNetworkService = LocationNetworkService(context = appContext)
    val deviceGpsService: DeviceGpsService = DeviceGpsService(context = appContext)
    val savedLocationsStore: SavedLocationsStore = DataStoreSavedLocationsStore(context = appContext)
    val locationRepository: LocationRepository = LocationRepository(
        networkService = locationNetworkService,
        gpsService = deviceGpsService,
        savedLocationsStore = savedLocationsStore,
    )

    val authViewModelFactory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(AuthViewModel::class.java)) {
                return AuthViewModel(
                    authRepository = authRepository,
                    appConfig = appConfig,
                ) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }

    val homeViewModelFactory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(HomeViewModel::class.java)) {
                return HomeViewModel(locationRepository = locationRepository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
