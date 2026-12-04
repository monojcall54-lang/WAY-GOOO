package com.example.data.location

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.location.GeoPointData
import com.example.domain.location.LocationPlace
import com.example.domain.location.SavedAddressLabel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.wayGoooLocationDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "way_gooo_locations_prefs",
)

data class SavedLocationsSnapshot(
    val recentSearches: List<LocationPlace> = emptyList(),
    val savedAddresses: List<LocationPlace> = emptyList(),
    val favouriteLocations: List<LocationPlace> = emptyList(),
)

interface SavedLocationsStore {
    val snapshotFlow: Flow<SavedLocationsSnapshot>
    suspend fun addRecentSearch(place: LocationPlace)
    suspend fun saveLabeledAddress(place: LocationPlace, label: SavedAddressLabel)
    suspend fun removeSavedAddress(label: SavedAddressLabel)
    suspend fun toggleFavourite(place: LocationPlace)
}

class DataStoreSavedLocationsStore(private val context: Context) : SavedLocationsStore {

    private object Keys {
        val RECENTS_JSON = stringPreferencesKey("recent_searches_json")
        val SAVED_JSON = stringPreferencesKey("saved_addresses_json")
        val FAVOURITES_JSON = stringPreferencesKey("favourite_locations_json")
    }

    override val snapshotFlow: Flow<SavedLocationsSnapshot> =
        context.wayGoooLocationDataStore.data.map { prefs ->
            SavedLocationsSnapshot(
                recentSearches = deserializePlaces(prefs[Keys.RECENTS_JSON]),
                savedAddresses = deserializePlaces(prefs[Keys.SAVED_JSON]),
                favouriteLocations = deserializePlaces(prefs[Keys.FAVOURITES_JSON]),
            )
        }

    override suspend fun addRecentSearch(place: LocationPlace) {
        context.wayGoooLocationDataStore.edit { prefs ->
            val current = deserializePlaces(prefs[Keys.RECENTS_JSON]).toMutableList()
            current.removeAll { it.id == place.id || it.name.equals(place.name, ignoreCase = true) }
            current.add(0, place.copy(savedLabel = null))
            prefs[Keys.RECENTS_JSON] = serializePlaces(current.take(10))
        }
    }

    override suspend fun saveLabeledAddress(place: LocationPlace, label: SavedAddressLabel) {
        context.wayGoooLocationDataStore.edit { prefs ->
            val current = deserializePlaces(prefs[Keys.SAVED_JSON]).toMutableList()
            if (label == SavedAddressLabel.HOME || label == SavedAddressLabel.WORK) {
                current.removeAll { it.savedLabel == label }
            }
            current.add(0, place.copy(savedLabel = label))
            prefs[Keys.SAVED_JSON] = serializePlaces(current.take(8))
        }
    }

    override suspend fun removeSavedAddress(label: SavedAddressLabel) {
        context.wayGoooLocationDataStore.edit { prefs ->
            val current = deserializePlaces(prefs[Keys.SAVED_JSON]).filterNot { it.savedLabel == label }
            prefs[Keys.SAVED_JSON] = serializePlaces(current)
        }
    }

    override suspend fun toggleFavourite(place: LocationPlace) {
        context.wayGoooLocationDataStore.edit { prefs ->
            val current = deserializePlaces(prefs[Keys.FAVOURITES_JSON]).toMutableList()
            val existingIdx = current.indexOfFirst { it.id == place.id }
            if (existingIdx >= 0) {
                current.removeAt(existingIdx)
            } else {
                current.add(0, place.copy(isFavourite = true))
            }
            prefs[Keys.FAVOURITES_JSON] = serializePlaces(current.take(15))
        }
    }

    private fun serializePlaces(places: List<LocationPlace>): String {
        val array = JSONArray()
        places.forEach { place ->
            array.put(
                JSONObject().apply {
                    put("id", place.id)
                    put("name", place.name)
                    put("addressLine", place.addressLine)
                    put("city", place.city)
                    put("state", place.state)
                    put("pinCode", place.pinCode)
                    put("lat", place.point.latitude)
                    put("lon", place.point.longitude)
                    put("savedLabel", place.savedLabel?.name ?: "")
                    put("isFavourite", place.isFavourite)
                },
            )
        }
        return array.toString()
    }

    private fun deserializePlaces(raw: String?): List<LocationPlace> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    val labelStr = obj.optString("savedLabel")
                    val label = labelStr.takeIf { it.isNotBlank() }
                        ?.let { runCatching { SavedAddressLabel.valueOf(it) }.getOrNull() }
                    add(
                        LocationPlace(
                            id = obj.optString("id"),
                            name = obj.optString("name"),
                            addressLine = obj.optString("addressLine"),
                            city = obj.optString("city"),
                            state = obj.optString("state"),
                            pinCode = obj.optString("pinCode"),
                            point = GeoPointData(
                                latitude = obj.optDouble("lat"),
                                longitude = obj.optDouble("lon"),
                            ),
                            savedLabel = label,
                            isFavourite = obj.optBoolean("isFavourite", false),
                        ),
                    )
                }
            }
        }.getOrDefault(emptyList())
    }
}
