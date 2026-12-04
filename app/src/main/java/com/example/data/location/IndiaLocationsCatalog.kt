package com.example.data.location

import com.example.domain.location.GeoPointData
import com.example.domain.location.LocationPlace
import com.example.domain.location.PopularIndiaCorridor

/**
 * Curated directory covering all 28 Indian States, 8 Union Territories, key urban areas,
 * PIN codes, and major interstate corridors. Used for instant offline/zero-latency matches
 * and merged with live OpenStreetMap Nominatim results when online.
 */
object IndiaLocationsCatalog {

    val defaultBengaluruHub = LocationPlace(
        id = "in_blr_mg_road",
        name = "MG Road, Bengaluru",
        addressLine = "Mahatma Gandhi Road, Shivajinagar",
        city = "Bengaluru",
        state = "Karnataka",
        pinCode = "560001",
        point = GeoPointData(12.9756, 77.6066),
    )

    val allIndiaPlaces: List<LocationPlace> = listOf(
        // Major Metros & Hubs + Popular Areas
        defaultBengaluruHub,
        LocationPlace("in_blr_koramangala", "Koramangala 4th Block", "80 Feet Road, Koramangala", "Bengaluru", "Karnataka", "560034", GeoPointData(12.9352, 77.6245)),
        LocationPlace("in_blr_whitefield", "Whitefield ITPL", "ITPL Main Road, Whitefield", "Bengaluru", "Karnataka", "560066", GeoPointData(12.9850, 77.7365)),
        LocationPlace("in_blr_airport", "Kempegowda International Airport", "KIAL Rd, Devanahalli", "Bengaluru", "Karnataka", "560300", GeoPointData(13.1986, 77.7066)),
        LocationPlace("in_vja_benz", "Benz Circle, Vijayawada", "MG Road, Benz Circle", "Vijayawada", "Andhra Pradesh", "520010", GeoPointData(16.4971, 80.6566)),
        LocationPlace("in_vizag", "Visakhapatnam", "Dwaraka Nagar, Visakhapatnam", "Visakhapatnam", "Andhra Pradesh", "530016", GeoPointData(17.7289, 83.3075)),
        LocationPlace("in_hyd_hitech", "HITEC City, Hyderabad", "Madhapur, HITEC City", "Hyderabad", "Telangana", "500081", GeoPointData(17.4435, 78.3772)),
        LocationPlace("in_hyd_secunderabad", "Secunderabad Junction", "Regimental Bazaar, Secunderabad", "Hyderabad", "Telangana", "500025", GeoPointData(17.4344, 78.5013)),
        LocationPlace("in_chn_tnagar", "T. Nagar, Chennai", "Usman Road, Thyagaraya Nagar", "Chennai", "Tamil Nadu", "600017", GeoPointData(13.0418, 80.2341)),
        LocationPlace("in_chn_guindy", "Guindy Industrial Estate", "GST Road, Guindy", "Chennai", "Tamil Nadu", "600032", GeoPointData(13.0067, 80.2206)),
        LocationPlace("in_mum_bkc", "Bandra Kurla Complex, Mumbai", "G Block BKC, Bandra East", "Mumbai", "Maharashtra", "400051", GeoPointData(19.0653, 72.8680)),
        LocationPlace("in_mum_andheri", "Andheri West, Mumbai", "Link Road, Andheri West", "Mumbai", "Maharashtra", "400053", GeoPointData(19.1364, 72.8296)),
        LocationPlace("in_pun_hinjewadi", "Hinjewadi Phase 1, Pune", "Rajiv Gandhi Infotech Park", "Pune", "Maharashtra", "411057", GeoPointData(18.5913, 73.7389)),
        LocationPlace("in_pun_shivajinagar", "Shivajinagar, Pune", "JM Road, Shivajinagar", "Pune", "Maharashtra", "411005", GeoPointData(18.5308, 73.8475)),
        LocationPlace("in_del_cp", "Connaught Place, New Delhi", "Inner Circle, Connaught Place", "New Delhi", "Delhi", "110001", GeoPointData(28.6315, 77.2167)),
        LocationPlace("in_del_igi", "Indira Gandhi International Airport", "Terminal 3, New Delhi", "New Delhi", "Delhi", "110037", GeoPointData(28.5562, 77.1000)),
        LocationPlace("in_kol_parkst", "Park Street, Kolkata", "Mother Teresa Sarani, Park Street", "Kolkata", "West Bengal", "700016", GeoPointData(22.5529, 88.3526)),
        LocationPlace("in_kol_saltlake", "Salt Lake Sector V", "Bidhannagar, Kolkata", "Kolkata", "West Bengal", "700091", GeoPointData(22.5726, 88.4310)),

        // Remaining Indian States & Union Territories (Complete 28 States + 8 UTs coverage)
        LocationPlace("in_ar_itanagar", "Itanagar", "Bank Tinali, Itanagar", "Itanagar", "Arunachal Pradesh", "791111", GeoPointData(27.0844, 93.6053)),
        LocationPlace("in_as_guwahati", "Guwahati", "GS Road, Dispur", "Guwahati", "Assam", "781005", GeoPointData(26.1445, 91.7362)),
        LocationPlace("in_br_patna", "Patna", "Fraser Road, Patna", "Patna", "Bihar", "800001", GeoPointData(25.6093, 85.1376)),
        LocationPlace("in_cg_raipur", "Raipur", "GE Road, Pandri", "Raipur", "Chhattisgarh", "492001", GeoPointData(21.2514, 81.6296)),
        LocationPlace("in_ga_panaji", "Panaji", "18th June Road, Panaji", "Panaji", "Goa", "403001", GeoPointData(15.4909, 73.8278)),
        LocationPlace("in_gj_ahmedabad", "Ahmedabad", "SG Highway, Navrangpura", "Ahmedabad", "Gujarat", "380009", GeoPointData(23.0225, 72.5714)),
        LocationPlace("in_gj_surat", "Surat", "Ring Road, Surat", "Surat", "Gujarat", "395002", GeoPointData(21.1702, 72.8311)),
        LocationPlace("in_hr_gurugram", "Gurugram Cyber Hub", "DLF Phase 2, Gurugram", "Gurugram", "Haryana", "122002", GeoPointData(28.4950, 77.0895)),
        LocationPlace("in_hp_shimla", "Shimla", "The Mall, Shimla", "Shimla", "Himachal Pradesh", "171001", GeoPointData(31.1048, 77.1734)),
        LocationPlace("in_jh_ranchi", "Ranchi", "Main Road, Ranchi", "Ranchi", "Jharkhand", "834001", GeoPointData(23.3441, 85.3096)),
        LocationPlace("in_kl_kochi", "Kochi", "MG Road, Ernakulam", "Kochi", "Kerala", "682016", GeoPointData(9.9312, 76.2673)),
        LocationPlace("in_kl_tvm", "Thiruvananthapuram", "Technopark, Kazhakkoottam", "Thiruvananthapuram", "Kerala", "695581", GeoPointData(8.5241, 76.9366)),
        LocationPlace("in_mp_indore", "Indore", "Vijay Nagar, Indore", "Indore", "Madhya Pradesh", "452010", GeoPointData(22.7196, 75.8577)),
        LocationPlace("in_mp_bhopal", "Bhopal", "MP Nagar, Bhopal", "Bhopal", "Madhya Pradesh", "462011", GeoPointData(23.2599, 77.4126)),
        LocationPlace("in_mn_imphal", "Imphal", "Paona Bazar, Imphal", "Imphal", "Manipur", "795001", GeoPointData(24.8170, 93.9368)),
        LocationPlace("in_ml_shillong", "Shillong", "Police Bazar, Shillong", "Shillong", "Meghalaya", "793001", GeoPointData(25.5788, 91.8933)),
        LocationPlace("in_mz_aizawl", "Aizawl", "Bara Bazar, Aizawl", "Aizawl", "Mizoram", "796001", GeoPointData(23.7271, 92.7176)),
        LocationPlace("in_nl_kohima", "Kohima", "High School Junction, Kohima", "Kohima", "Nagaland", "797001", GeoPointData(25.6751, 94.1086)),
        LocationPlace("in_od_bhubaneswar", "Bhubaneswar", "Janpath, Saheed Nagar", "Bhubaneswar", "Odisha", "751007", GeoPointData(20.2961, 85.8245)),
        LocationPlace("in_pb_ludhiana", "Ludhiana", "Ferozepur Road, Ludhiana", "Ludhiana", "Punjab", "141001", GeoPointData(30.9010, 75.8573)),
        LocationPlace("in_rj_jaipur", "Jaipur", "MI Road, Malviya Nagar", "Jaipur", "Rajasthan", "302001", GeoPointData(26.9124, 75.7873)),
        LocationPlace("in_sk_gangtok", "Gangtok", "MG Marg, Gangtok", "Gangtok", "Sikkim", "737101", GeoPointData(27.3389, 88.6065)),
        LocationPlace("in_tr_agartala", "Agartala", "Battala, Agartala", "Agartala", "Tripura", "799001", GeoPointData(23.8315, 91.2868)),
        LocationPlace("in_up_lucknow", "Lucknow", "Hazratganj, Lucknow", "Lucknow", "Uttar Pradesh", "226001", GeoPointData(26.8467, 80.9462)),
        LocationPlace("in_up_noida", "Noida Sector 62", "Electronic City, Noida", "Noida", "Uttar Pradesh", "201309", GeoPointData(28.6279, 77.3649)),
        LocationPlace("in_uk_dehradun", "Dehradun", "Rajpur Road, Dehradun", "Dehradun", "Uttarakhand", "248001", GeoPointData(30.3165, 78.0322)),

        // Remaining Union Territories
        LocationPlace("in_an_portblair", "Sri Vijaya Puram (Port Blair)", "Aberdeen Bazaar", "Port Blair", "Andaman and Nicobar Islands", "744101", GeoPointData(11.6234, 92.7265)),
        LocationPlace("in_ch_chandigarh", "Sector 17, Chandigarh", "Sector 17 Plaza", "Chandigarh", "Chandigarh", "160017", GeoPointData(30.7333, 76.7794)),
        LocationPlace("in_dn_silvassa", "Silvassa", "Kilvani Road, Silvassa", "Silvassa", "Dadra and Nagar Haveli and Daman and Diu", "396230", GeoPointData(20.2738, 73.0169)),
        LocationPlace("in_jk_srinagar", "Srinagar", "Lal Chowk, Srinagar", "Srinagar", "Jammu and Kashmir", "190001", GeoPointData(34.0837, 74.7973)),
        LocationPlace("in_la_leh", "Leh", "Main Bazaar, Leh", "Leh", "Ladakh", "194101", GeoPointData(34.1526, 77.5771)),
        LocationPlace("in_ld_kavaratti", "Kavaratti", "Harbour Road, Kavaratti", "Kavaratti", "Lakshadweep", "682555", GeoPointData(10.5669, 72.6420)),
        LocationPlace("in_py_puducherry", "Puducherry", "White Town, Promenade", "Puducherry", "Puducherry", "605001", GeoPointData(11.9416, 79.8083)),
    )

    val popularCorridors: List<PopularIndiaCorridor> = listOf(
        PopularIndiaCorridor(
            id = "blr_vja",
            title = "Bengaluru → Vijayawada",
            origin = defaultBengaluruHub,
            destination = allIndiaPlaces.first { it.id == "in_vja_benz" },
        ),
        PopularIndiaCorridor(
            id = "blr_hyd",
            title = "Bengaluru → Hyderabad",
            origin = defaultBengaluruHub,
            destination = allIndiaPlaces.first { it.id == "in_hyd_hitech" },
        ),
        PopularIndiaCorridor(
            id = "blr_chn",
            title = "Bengaluru → Chennai",
            origin = defaultBengaluruHub,
            destination = allIndiaPlaces.first { it.id == "in_chn_tnagar" },
        ),
        PopularIndiaCorridor(
            id = "blr_mum",
            title = "Bengaluru → Mumbai",
            origin = defaultBengaluruHub,
            destination = allIndiaPlaces.first { it.id == "in_mum_bkc" },
        ),
        PopularIndiaCorridor(
            id = "blr_del",
            title = "Bengaluru → Delhi",
            origin = defaultBengaluruHub,
            destination = allIndiaPlaces.first { it.id == "in_del_cp" },
        ),
        PopularIndiaCorridor(
            id = "hyd_kol",
            title = "Hyderabad → Kolkata",
            origin = allIndiaPlaces.first { it.id == "in_hyd_hitech" },
            destination = allIndiaPlaces.first { it.id == "in_kol_parkst" },
        ),
        PopularIndiaCorridor(
            id = "chn_pun",
            title = "Chennai → Pune",
            origin = allIndiaPlaces.first { it.id == "in_chn_tnagar" },
            destination = allIndiaPlaces.first { it.id == "in_pun_hinjewadi" },
        ),
    )

    fun searchLocal(query: String): List<LocationPlace> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return allIndiaPlaces.take(12)
        val lower = trimmed.lowercase()
        return allIndiaPlaces
            .filter { place ->
                place.name.lowercase().contains(lower) ||
                    place.city.lowercase().contains(lower) ||
                    place.state.lowercase().contains(lower) ||
                    place.addressLine.lowercase().contains(lower) ||
                    place.pinCode.contains(lower)
            }
            .sortedByDescending { place ->
                when {
                    place.pinCode == trimmed -> 4
                    place.city.lowercase().startsWith(lower) -> 3
                    place.name.lowercase().startsWith(lower) -> 2
                    place.state.lowercase().startsWith(lower) -> 1
                    else -> 0
                }
            }
            .take(12)
    }

    fun nearestLocalHub(lat: Double, lon: Double): LocationPlace {
        return allIndiaPlaces.minByOrNull { place ->
            val dLat = place.point.latitude - lat
            val dLon = place.point.longitude - lon
            dLat * dLat + dLon * dLon
        } ?: defaultBengaluruHub
    }
}
