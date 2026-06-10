package com.example.coach360.ui.navigation

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.coach360.base.BaseActivity
import com.example.coach360.language.AppTextLayout
import com.example.coach360.language.appstrings
import com.example.coach360.theme.ThemeColors
import com.example.coach360.ui.components.AppFont
import com.example.coach360.ui.components.AppTopBar
import com.example.coach360.ui.components.CenteredMessage
import com.example.coach360.ui.components.PlaceItemCard
import com.example.coach360.ui.components.plusCode
import com.example.coach360.utils.navigation.NavigationManager
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.launch


private const val MAX_DISTANCE_M = 15_000f // 15 km limit

data class PlaceItem(
    val name: String,
    val vicinity: String,
    val lat: Double,
    val lng: Double,
    val distanceMeters: Float = 0f,
    val rating: Double = 0.0
)

class PlacesListActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val categoryName  = intent.getStringExtra("CATEGORY_NAME")  ?: "Places"
        val iconColorInt  = intent.getIntExtra("CATEGORY_COLOR", android.graphics.Color.GRAY)
        val iconColor     = Color(iconColorInt)

        setContent {
            AppTextLayout {
                PlacesListScreen(
                    title     = categoryName,
                    iconColor = iconColor,
                    onBack    = { finish() }
                )
            }
        }
    }
}

private sealed class UiState {
    object Loading : UiState()
    object PermissionDenied : UiState()
    data class Error(val message: String) : UiState()
    data class Success(val places: List<PlaceItem>) : UiState()
}

// ─────────────────────────────────────────────
// YOUR HARDCODED PLACES
// ─────────────────────────────────────────────
fun getHardcodedPlaces(categoryName: String): List<PlaceItem> {
    val hardcodedList = mutableListOf<PlaceItem>()

    if (categoryName == "Gyms & Fitness") {
        plusCode(
            name = "New Day Gym",
            vicinity = "GYM",
            fullPlusCode = "8F4MV5JM+757"
        )?.let { hardcodedList.add(it) }
        plusCode(
            name = "قاعة أبو الخيرات الرياضية",
            vicinity = "GYM",
            fullPlusCode = "8F4MV5PM+C32"
        )?.let { hardcodedList.add(it) }
        plusCode(
            name = "A-Team crossfit",
            vicinity = "GYM",
            fullPlusCode = "8F4MV5MC+WVR"
        )?.let { hardcodedList.add(it) }
        plusCode(
            name = "Olympic Gym",
            vicinity = "GYM",
            fullPlusCode = "8F4MV5HC+R7R"
        )?.let { hardcodedList.add(it) }
        plusCode(
            name = "صالة بلخير",
            vicinity = "GYM",
            fullPlusCode = "8F4MV5QF+R5P"
        )?.let { hardcodedList.add(it) }
        plusCode(
            name = "AB Fitness Gym",
            vicinity = "GYM",
            fullPlusCode = "8F4MV5MX+RF9"
        )?.let { hardcodedList.add(it) }
        plusCode(
            name = "المنشية Sultan’s gym",
            vicinity = "GYM",
            fullPlusCode = "8F4MV5HX+MGX"
        )?.let { hardcodedList.add(it) }
        plusCode(
            name = "City Gym",
            vicinity = "GYM",
            fullPlusCode = "8F4MV5CW+P28"
        )?.let { hardcodedList.add(it) }
        plusCode(
            name = "Ashoor Gym",
            vicinity = "GYM",
            fullPlusCode = "8F4MV6H2+FRW"
        )?.let { hardcodedList.add(it) }
        plusCode(
            name = "MaxxFit",
            vicinity = "GYM",
            fullPlusCode = "8F4MV6J4+667"
        )?.let { hardcodedList.add(it) }
        plusCode(
            name = "نادي القرقني 3",
            vicinity = "GYM",
            fullPlusCode = "8F4MV6M5+J9W"
        )?.let { hardcodedList.add(it) }
        plusCode(
            name = "Alpha Fitness Gym",
            vicinity = "GYM",
            fullPlusCode = "8F4MV5H2+CM2"
        )?.let { hardcodedList.add(it) }
        plusCode(
            name = "صالة قولد فيتنس",
            vicinity = "GYM",
            fullPlusCode = "8F4MV5C3+5XV"
        )?.let { hardcodedList.add(it) }
        plusCode(
            name = "صالة سلطان بن عاشور",
            vicinity = "GYM",
            fullPlusCode = "8F4MV6F5+QJX"
        )?.let { hardcodedList.add(it) }
        plusCode(
            name = "tripoli gym-صالة طرابلس",
            vicinity = "GYM",
            fullPlusCode = "8F4MV6R7+C2G"
        )?.let { hardcodedList.add(it) }
        plusCode(
            name = "ZIGLAM GYM",
            vicinity = "GYM",
            fullPlusCode = "8F4MV6M7+MW4"
        )?.let { hardcodedList.add(it) }
        plusCode(
            name = "GYM صالة نادي الشط",
            vicinity = "GYM",
            fullPlusCode = "8F4MV6X8+F6Q"
        )?.let { hardcodedList.add(it) }
        plusCode(
            name = "فتنس تايم Fitness Time",
            vicinity = "GYM",
            fullPlusCode = "8F4MR5XF+JQQ"
        )?.let { hardcodedList.add(it) }
        plusCode(
            name = "IRON GYM",
            vicinity = "GYM",
            fullPlusCode = "8F4MR5XR+J32"
        )?.let { hardcodedList.add(it) }
        plusCode(
            name = "صالة سلطان حي دمشق",
            vicinity = "GYM",
            fullPlusCode = "8F4MR6X2+XW3"
        )?.let { hardcodedList.add(it) }
        plusCode(
            name = "Elite Fitness",
            vicinity = "GYM",
            fullPlusCode = "8F4MV48M+P89"
        )?.let { hardcodedList.add(it) }
        plusCode(
            name = "صالة جرناز الرياضية",
            vicinity = "GYM",
            fullPlusCode = "8F4MV45Q+J96"
        )?.let { hardcodedList.add(it) }
        plusCode(
            name = "ZAEEM GYM Tripoli",
            vicinity = "GYM",
            fullPlusCode = "8F4MV44R+CG4"
        )?.let { hardcodedList.add(it) }
        plusCode(
            name = "PowerHub Gym",
            vicinity = "GYM",
            fullPlusCode = "8F4MR5V3+5V7"
        )?.let { hardcodedList.add(it) }
        plusCode(
            name = "Lady Gym",
            vicinity = "GYM",
            fullPlusCode = "8F4MR5QX+Q83"
        )?.let { hardcodedList.add(it) }
        plusCode(
            name = "صالة قرطبة للالعاب الرياضية",
            vicinity = "GYM",
            fullPlusCode = "8F4MV49G+PQ5"
        )?.let { hardcodedList.add(it) }
        plusCode(
            name = "Phoenix Gym",
            vicinity = "GYM",
            fullPlusCode = "8F4MR5Q2+8P9"
        )?.let { hardcodedList.add(it) }
        plusCode(
            name = "SBD GYM",
            vicinity = "GYM",
            fullPlusCode = "8F4MR4WP+VJM"
        )?.let { hardcodedList.add(it) }
        plusCode(
            name = "Titanum Gym",
            vicinity = "GYM",
            fullPlusCode = "8F4MV66P+6Q2"
        )?.let { hardcodedList.add(it) }
        plusCode(
            name = "صالة الأدهم لبناء الأجسام",
            vicinity = "GYM",
            fullPlusCode = "8F4MV4F8+MQ6"
        )?.let { hardcodedList.add(it) }
        plusCode(
            name = "ISO GYM",
            vicinity = "GYM",
            fullPlusCode = "8F4MV6XV+GV4"
        )?.let { hardcodedList.add(it) }
        plusCode(
            name = "صالة السلطان فرع طريق الشوك",
            vicinity = "GYM",
            fullPlusCode = "8F4MR6PH+P94"
        )?.let { hardcodedList.add(it) }
        plusCode(
            name = "Bodystation GYM",
            vicinity = "GYM",
            fullPlusCode = "8F4MV753+42V"
        )?.let { hardcodedList.add(it) }
        plusCode(
            name = "Sport Gym - ميزران",
            vicinity = "GYM",
            fullPlusCode = "8F4MV5QM+V5"
        )?.let { hardcodedList.add(it) }
        plusCode(
            name = "صالة الشروق الرياضية",
            vicinity = "GYM",
            fullPlusCode = "8F4MV32M+RXH"
        )?.let { hardcodedList.add(it) }
        plusCode(
            name = "Dynamic gym",
            vicinity = "GYM",
            fullPlusCode = "8F4MQ5VP+RHW"
        )?.let { hardcodedList.add(it) }
        plusCode(
            name = "Florida gym pro",
            vicinity = "GYM",
            fullPlusCode = "8F4MQ4VV+366"
        )?.let { hardcodedList.add(it) }
    }
    if (categoryName == "Healthy Food") {
        plusCode(
            name = "إيت فيت جزيرة القدس",
            vicinity = "Healthy Food Restaurant",
            fullPlusCode = "8F4MV5HH+89"
        )?.let { hardcodedList.add(it) }
        plusCode(
            name = "دش للأكل الصحي",
            vicinity = "Healthy Food Restaurant",
            fullPlusCode = "8F4MV4GP+GFF"
        )?.let { hardcodedList.add(it) }
        plusCode(
            name = "JaJa جاجا",
            vicinity = "Healthy Food Restaurant",
            fullPlusCode = "8F4MV5PV+8V6"
        )?.let { hardcodedList.add(it) }
        plusCode(
            name = "مستر كاربز النوفليين",
            vicinity = "Healthy Food Restaurant",
            fullPlusCode = "8F4MV6V6+5X2"
        )?.let { hardcodedList.add(it) }
        plusCode(
            name = "Eeetwell",
            vicinity = "Healthy Food Restaurant",
            fullPlusCode = "8F4MV6V8+5H8"
        )?.let { hardcodedList.add(it) }
        plusCode(
            name = "La Meza Grill الهاني",
            vicinity = "Healthy Food Restaurant",
            fullPlusCode = "8F4MV6M9+5JW"
        )?.let { hardcodedList.add(it) }
        plusCode(
            name = "Vitti alandalus",
            vicinity = "Healthy Food Restaurant",
            fullPlusCode = "8F4MV4FM+W6R"
        )?.let { hardcodedList.add(it) }
        plusCode(
            name = "مطعم إيت فيت 2",
            vicinity = "Healthy Food Restaurant",
            fullPlusCode = "8F4MV4CC+44R"
        )?.let { hardcodedList.add(it) }
        plusCode(
            name = "Eeet well ايت ويل",
            vicinity = "Healthy Food Restaurant",
            fullPlusCode = "8F4MV32M+PV6"
        )?.let { hardcodedList.add(it) }
        plusCode(
            name = "مقهي بابريكا",
            vicinity = "Healthy Food Restaurant",
            fullPlusCode = "8F4MV32Q+524"
        )?.let { hardcodedList.add(it) }
        plusCode(
            name = "Protein+",
            vicinity = "Healthy Food Restaurant",
            fullPlusCode = "8F4MV75R+94F"
        )?.let { hardcodedList.add(it) }
        plusCode(
            name = "SuperFood",
            vicinity = "Healthy Food Restaurant",
            fullPlusCode = "8F4MV37X+3H5"
        )?.let { hardcodedList.add(it) }
        plusCode(
            name = "مستر كاربز جنزور",
            vicinity = "Healthy Food Restaurant",
            fullPlusCode = "8F4MR2GV+R5"
        )?.let { hardcodedList.add(it) }
        plusCode(
            name = "وقود العضلة للوجبات الصحية",
            vicinity = "Healthy Food Restaurant",
            fullPlusCode = "8F4MR2FM+RWX"
        )?.let { hardcodedList.add(it) }
        plusCode(
            name = "La Meza Grill الهضبة طول",
            vicinity = "Healthy Food Restaurant",
            fullPlusCode = "8F4MV58X+76C"
        )?.let { hardcodedList.add(it) }
        plusCode(
            name = "ماكس قريل max grill",
            vicinity = "Healthy Food Restaurant",
            fullPlusCode = "8F4MV5RW+PXJ"
        )?.let { hardcodedList.add(it) }
        plusCode(
            name = "سندوتشات أبناء الفرجاني",
            vicinity = "Healthy Food Restaurant",
            fullPlusCode = "8F4MV5CR+259"
        )?.let { hardcodedList.add(it) }
        plusCode(
            name = "مقهي الميزان",
            vicinity = "Healthy Food Restaurant",
            fullPlusCode = "8F4MV5CR+237"
        )?.let { hardcodedList.add(it) }
    }
    if (categoryName == "Supplements") {
        plusCode(
            name = "أبوفناس للأغذية الرياضية",
            vicinity = "Supplement Store",
            fullPlusCode = "8F4MV5HH+MGV"
        )?.let { hardcodedList.add(it) }
        plusCode(
            name = "الدب الروسي للمكملات الغدائية",
            vicinity = "Supplement Store",
            fullPlusCode = "8F4MV5PR+92H"
        )?.let { hardcodedList.add(it) }
        plusCode(
            name = "العيساوي للمكملات",
            vicinity = "Supplement Store",
            fullPlusCode = "8F4MV6J2+J64"
        )?.let { hardcodedList.add(it) }
        plusCode(
            name = "المنصورة للمكملات",
            vicinity = "Supplement Store",
            fullPlusCode = "8F4MV5J8+CM2"
        )?.let { hardcodedList.add(it) }
        plusCode(
            name = "رواد قديح - للمكملات الغذائية",
            vicinity = "Supplement Store",
            fullPlusCode = "8F4MV5FH+X4J"
        )?.let { hardcodedList.add(it) }
        plusCode(
            name = "Hulk supplement",
            vicinity = "Supplement Store",
            fullPlusCode = "8F4MV5MX+GRX"
        )?.let { hardcodedList.add(it) }
        plusCode(
            name = "Nh2 supplements",
            vicinity = "Supplement Store",
            fullPlusCode = "8F4MV6J6+RQ3"
        )?.let { hardcodedList.add(it) }
        plusCode(
            name = "شركة مسار الصريم الحشان",
            vicinity = "Supplement Store",
            fullPlusCode = "8F4MV6CP+WR7"
        )?.let { hardcodedList.add(it) }
        plusCode(
            name = "شركة مسار الصريم",
            vicinity = "Supplement Store",
            fullPlusCode = "8F4MV5JF+GPC"
        )?.let { hardcodedList.add(it) }
        plusCode(
            name = "شركة مسار الصريم قرقارش",
            vicinity = "Supplement Store",
            fullPlusCode = "8F4MV4HR+2JX"
        )?.let { hardcodedList.add(it) }
        plusCode(
            name = "Sultan Supplements",
            vicinity = "Supplement Store",
            fullPlusCode = "8F4MV6R7+F7M"
        )?.let { hardcodedList.add(it) }
        plusCode(
            name = "الركن الليبي للأغذية الرياضية",
            vicinity = "Supplement Store",
            fullPlusCode = "8F4MV6R7+8JF"
        )?.let { hardcodedList.add(it) }
        plusCode(
            name = "القرقني للمكملات الغذائية",
            vicinity = "Supplement Store",
            fullPlusCode = "8F4MV5RX+JHH"
        )?.let { hardcodedList.add(it) }
        plusCode(
            name = "USA vitamins",
            vicinity = "Supplement Store",
            fullPlusCode = "8F4MV37X+2G7"
        )?.let { hardcodedList.add(it) }
        plusCode(
            name = "Zeglam Nutrition",
            vicinity = "Supplement Store",
            fullPlusCode = "8F4MV6V8+JFJ"
        )?.let { hardcodedList.add(it) }
        plusCode(
            name = "الركن الليبي للاغذية الرياضية 2",
            vicinity = "Supplement Store",
            fullPlusCode = "8F4MV34M+77H"
        )?.let { hardcodedList.add(it) }
        plusCode(
            name = "Nh2 السياحية",
            vicinity = "Supplement Store",
            fullPlusCode = "8F4MR3XH+MWR"
        )?.let { hardcodedList.add(it) }
        plusCode(
            name = "بروتين للمكملات الغدائية",
            vicinity = "Supplement Store",
            fullPlusCode = "8F4MV6M8+Q99"
        )?.let { hardcodedList.add(it) }
        plusCode(
            name = "شركة سيلف ليبيا للبروتينات",
            vicinity = "Supplement Store",
            fullPlusCode = "8F4MV644+JVG"
        )?.let { hardcodedList.add(it) }
        plusCode(
            name = "Zeglam السياحية",
            vicinity = "Supplement Store",
            fullPlusCode = "8F4MR3W8+V2W"
        )?.let { hardcodedList.add(it) }
        plusCode(
            name = "بروتين للمكملات الغذائية زناتة",
            vicinity = "Supplement Store",
            fullPlusCode = "8F4MV64P+HM7"
        )?.let { hardcodedList.add(it) }
    }
    if (categoryName == "Dietitians") {
        plusCode(
            name = "FIT CLINIC",
            vicinity = "Dietitian",
            fullPlusCode = "8F4MV6C4+QXP"
        )?.let { hardcodedList.add(it) }
        plusCode(
            name = "الدقة لبرامج الأغذية الصحية",
            vicinity = "Dietitian",
            fullPlusCode = "8F4MV6J2+XRJ"
        )?.let { hardcodedList.add(it) }
        plusCode(
            name = "Alwafaa Center",
            vicinity = "Dietitian",
            fullPlusCode = "8F4MV622+333"
        )?.let { hardcodedList.add(it) }
        plusCode(
            name = "شركة الصحّة والجمال",
            vicinity = "Dietitian",
            fullPlusCode = "8F4MV6XC+JFW"
        )?.let { hardcodedList.add(it) }
        plusCode(
            name = "ميد ارت كلينك",
            vicinity = "Dietitian",
            fullPlusCode = "8F4MV6PC+89H"
        )?.let { hardcodedList.add(it) }
        plusCode(
            name = "مركز الأستشاريون",
            vicinity = "Dietitian",
            fullPlusCode = "8F4MV49H+38H"
        )?.let { hardcodedList.add(it) }
        plusCode(
            name = "عيادة إيلاف للتخسيس",
            vicinity = "Dietitian",
            fullPlusCode = "8F4MV48H+J3F"
        )?.let { hardcodedList.add(it) }
        plusCode(
            name = "Sultan‘s Spa صالة سلطان",
            vicinity = "Dietitian",
            fullPlusCode = "8F4MV32M+P3H"
        )?.let { hardcodedList.add(it) }
    }
    return hardcodedList
}

@Composable
fun PlacesListScreen(
    title: String,
    iconColor: Color,
    onBack: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var uiState by remember { mutableStateOf<UiState>(UiState.Loading) }
    val fusedLocationClient = remember { LocationServices.getFusedLocationProviderClient(context) }

    fun fetchUserLocationAndPlaces() {
        uiState = UiState.Loading
        try {
            val cancellationTokenSource = CancellationTokenSource()
            fusedLocationClient
                .getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, cancellationTokenSource.token)
                .addOnSuccessListener { location ->
                    if (location == null) {
                        uiState = UiState.Error("Unable to get current location.\nMake sure GPS is turned on.")
                        return@addOnSuccessListener
                    }

                    coroutineScope.launch {
                        try {
                            // Instantly calculate distances for your curated places!
                            val finalPlacesList = getHardcodedPlaces(title).mapNotNull { place ->
                                val resultsArray = FloatArray(1)
                                android.location.Location.distanceBetween(
                                    location.latitude, location.longitude, place.lat, place.lng, resultsArray
                                )
                                val distance = resultsArray[0]

                                if (distance <= MAX_DISTANCE_M) {
                                    place.copy(distanceMeters = distance)
                                } else null
                            }.sortedBy { it.distanceMeters } // Closest first!

                            uiState = UiState.Success(finalPlacesList)

                        } catch (e: Exception) {
                            android.util.Log.e("PLACES_DEBUG", "Failed to process locations", e)
                            uiState = UiState.Error("An error occurred calculating distances.")
                        }
                    }
                }
                .addOnFailureListener {
                    uiState = UiState.Error("Error getting location.\nMake sure GPS is enabled.")
                }
        } catch (_: SecurityException) {
            uiState = UiState.PermissionDenied
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) fetchUserLocationAndPlaces()
        else uiState = UiState.PermissionDenied
    }

    LaunchedEffect(Unit) {
        val fineLocation = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
        if (fineLocation == PackageManager.PERMISSION_GRANTED) {
            fetchUserLocationAndPlaces()
        } else {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    val displayTitle = when (title) {
        "Gyms & Fitness" -> appstrings.navGymsTitle
        "Healthy Food" -> appstrings.navFoodTitle
        "Supplements" -> appstrings.navSuppsTitle
        "Dietitians" -> appstrings.navDietitiansTitle
        else -> title
    }

    Scaffold(
        containerColor = ThemeColors.Background,
        topBar = { AppTopBar(title = displayTitle, onBack = onBack) }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize(), contentAlignment = Alignment.Center) {
            when (val state = uiState) {
                is UiState.Loading -> {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = iconColor)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(appstrings.navProgress, fontFamily = AppFont, fontSize = 14.sp, color = ThemeColors.TextSecondary)
                    }
                }
                is UiState.PermissionDenied -> CenteredMessage("Location permission is required.", null) {}
                is UiState.Error -> CenteredMessage(state.message, "Try Again", iconColor) { fetchUserLocationAndPlaces() }
                is UiState.Success -> {
                    if (state.places.isEmpty()) {
                        CenteredMessage(appstrings.navNoPlaces, appstrings.navRetry, iconColor) { fetchUserLocationAndPlaces() }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize().align(Alignment.TopStart),
                            contentPadding = PaddingValues(20.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(state.places) { place ->
                                PlaceItemCard(
                                    placeName = place.name,
                                    vicinity = place.vicinity,
                                    distanceMeters = place.distanceMeters,
                                    onClick = {
                                        NavigationManager.openExactLocation(context, place.lat, place.lng, place.name)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}