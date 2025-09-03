package com.example.mediademo

import android.car.Car
import android.car.hardware.CarPropertyValue
import android.car.hardware.property.CarPropertyManager
import android.content.ContentResolver
import android.database.Cursor
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.provider.CallLog
import android.telephony.TelephonyManager
import android.util.Log
import androidx.car.app.CarContext
import androidx.car.app.Screen
import androidx.car.app.hardware.CarHardwareManager
import androidx.car.app.model.Action
import androidx.car.app.model.Pane
import androidx.car.app.model.PaneTemplate
import androidx.car.app.model.Row
import androidx.car.app.model.Template
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner

class CarInfoScreen(carContext: CarContext) : Screen(carContext) {
    private var locationLogger = LocationLogger(carContext)

    private val car: Car = Car.createCar(carContext)
    private val carPropertyManager = car.getCarManager(Car.PROPERTY_SERVICE) as CarPropertyManager
    private val carInfo = (carContext.getCarService(CarHardwareManager::class.java)).carInfo

    // Vehicle dynamic data
    private var speed: Float? = null
    private var fuelLevel: Float? = null
    private var evBatteryLevel: Float? = null
    private var evBatteryCapacity: Float? = null
    private var distanceUnit: String? = null
    private var fuelVolumeUnit: String? = null
    private var tirePressureUnit: String? = null
    private var evBatteryUnit: String? = null

    // Vehicle static data
    private var model: String? = null
    private var manufacturer: String? = null
    private var year: Int? = null

    // Property IDs
    private val speedPropId = 0x11600207
    private val fuelLevelPropId = 0x11600307
    private val evBatteryLevelPropId = 0x11600309
    private val evBatteryCapacityPropId = 0x1160030d
    private val distanceUnitPropId = 0x11400600
    private val fuelVolumeUnitPropId = 0x11400601
    private val tirePressureUnitsPropId = 0x11400602
    private val evBatteryUnitsPropId = 0x11400603

    // Callback for property changes
    private val callback = object : CarPropertyManager.CarPropertyEventCallback {
        override fun onChangeEvent(value: CarPropertyValue<*>) {
            when (value.propertyId) {
                speedPropId -> speed = value.value as? Float
                fuelLevelPropId -> fuelLevel = value.value as? Float
                evBatteryLevelPropId -> evBatteryLevel = value.value as? Float
                evBatteryCapacityPropId -> evBatteryCapacity = value.value as? Float
                distanceUnitPropId -> {
                    val distanceUnitValue = value.value as? Int
                    if (distanceUnitValue != null) {
                        distanceUnit = when (distanceUnitValue) {
                            VehicleUnits.DISTANCE_UNIT_MILES -> "Miles"
                            VehicleUnits.DISTANCE_UNIT_KILOMETERS -> "Kilometers"
                            else -> "Unknown"
                        }
                    }
                }

                fuelVolumeUnitPropId -> {
                    val fuelVolumeUnitValue = value.value as? Int
                    if (fuelVolumeUnitValue != null) {
                        fuelVolumeUnit = when (fuelVolumeUnitValue) {
                            VehicleUnits.FUEL_UNIT_LITER -> "Liter"
                            VehicleUnits.FUEL_UNIT_US_GALLON -> "US Gallon"
                            VehicleUnits.FUEL_UNIT_IMPERIAL_GALLON -> "Imperial Gallon"
                            else -> "Unknown"
                        }
                    }
                }

                tirePressureUnitsPropId -> {
                    val tirePressureUnitValue = value.value as? Int
                    if (tirePressureUnitValue != null) {
                        tirePressureUnit = when (tirePressureUnitValue) {
                            VehicleUnits.TIRE_PRESSURE_UNIT_KPA -> "kPa"
                            VehicleUnits.TIRE_PRESSURE_UNIT_PSI -> "PSI"
                            VehicleUnits.TIRE_PRESSURE_UNIT_BAR -> "Bar"
                            else -> "Unknown"
                        }
                    }
                }

                evBatteryUnitsPropId -> {
                    val evBatteryUnitValue = value.value as? Int
                    if (evBatteryUnitValue != null) {
                        evBatteryUnit = when (evBatteryUnitValue) {
                            VehicleUnits.EV_BATTERY_UNIT_WS -> "Ws (Joules)"
                            VehicleUnits.EV_BATTERY_UNIT_WH -> "Wh (Watt-hours)"
                            VehicleUnits.EV_BATTERY_UNIT_WH_PER_KM -> "Wh/km"
                            else -> "Unknown"
                        }
                    }
                }
            }
            invalidate()
        }

        override fun onErrorEvent(propId: Int, zone: Int) {
            Log.e("MediaPlaybackScreen", "Error reading property: $propId")
        }
    }

    init {
        addLifecycleObserver()
        requestAllPermissions()
    }

    override fun onGetTemplate(): Template {
        val paneBuilder = Pane.Builder()

        val hasData = listOf(
            model, manufacturer, year, speed, fuelLevel,
            evBatteryLevel, evBatteryCapacity, distanceUnit,
            fuelVolumeUnit, tirePressureUnit, evBatteryUnit
        ).any { it != null }

        if (hasData) {
            model?.let { paneBuilder.addRow(Row.Builder().setTitle("Model: ${it}").build()) }
            manufacturer?.let {
                paneBuilder.addRow(
                    Row.Builder().setTitle("Manufacturer: $it").build()
                )
            }
            year?.let { paneBuilder.addRow(Row.Builder().setTitle("Year: $it").build()) }
            speed?.let { paneBuilder.addRow(Row.Builder().setTitle("Speed: $it m/s").build()) }
            fuelLevel?.let {
                paneBuilder.addRow(
                    Row.Builder().setTitle("Fuel Level: $it L").build()
                )
            }
            evBatteryLevel?.let {
                paneBuilder.addRow(
                    Row.Builder().setTitle("EV Battery: $it %").build()
                )
            }
            evBatteryCapacity?.let {
                paneBuilder.addRow(
                    Row.Builder().setTitle("EV Capacity: $it kWh").build()
                )
            }
            distanceUnit?.let {
                paneBuilder.addRow(
                    Row.Builder().setTitle("Distance Unit: $it").build()
                )
            }
            fuelVolumeUnit?.let {
                paneBuilder.addRow(
                    Row.Builder().setTitle("Fuel Volume Unit: $it").build()
                )
            }
            tirePressureUnit?.let {
                paneBuilder.addRow(
                    Row.Builder().setTitle("Tire Pressure Unit: $it").build()
                )
            }
            evBatteryUnit?.let {
                paneBuilder.addRow(
                    Row.Builder().setTitle("EV Battery Unit: $it").build()
                )
            }
        } else {
            // no data yet → show loading spinner
            paneBuilder.setLoading(true)
        }

        return PaneTemplate.Builder(paneBuilder.build())
            .setHeaderAction(Action.APP_ICON)
            .setTitle("Vehicle Info")
            .build()
    }


    private fun requestAllPermissions() {
        carContext.requestPermissions(
            listOf(
                PERMISSION_READ_CAR_DISPLAY_UNITS,
                PERMISSION_CAR_VENDOR_EXTENSION,
                PERMISSION_CAR_INFO,
                PERMISSION_CAR_EXTERIOR_ENVIRONMENT,
                PERMISSION_CAR_POWERTRAIN,
                PERMISSION_ACCESS_NETWORK_STATE,
                PERMISSION_ACCESS_FINE_LOCATION,
                PERMISSION_ACCESS_COARSE_LOCATION,
                PERMISSION_ACCESS_WIFI_STATE,
                PERMISSION_CALL_PHONE,
                PERMISSION_READ_CALL_LOG,
                PERMISSION_READ_PHONE_STATE,
                PERMISSION_RECEIVE_BOOT_COMPLETED,
                PERMISSION_WRITE_SETTINGS,
                PERMISSION_BLUETOOTH,
                PERMISSION_READ_LOGS,
                PERMISSION_ACCESS_BACKGROUND_LOCATION,
                PERMISSION_ACCESS_LOCATION_EXTRA_COMMANDS,
                PERMISSION_READ_EXTERNAL_STORAGE,
                PERMISSION_WRITE_EXTERNAL_STORAGE,
                PERMISSION_READ_MEDIA_AUDIO,
                PERMISSION_CAR_SPEED,
                PERMISSION_READ_CAR_ENERGY,
            )
        ) { grantedPermissions, deniedPermissions ->
            if (grantedPermissions.contains(PERMISSION_READ_CAR_DISPLAY_UNITS)) {
                println("vikas $PERMISSION_READ_CAR_DISPLAY_UNITS permission granted")
            }
            if (grantedPermissions.contains(PERMISSION_CAR_VENDOR_EXTENSION)) {
                println("vikas $PERMISSION_CAR_VENDOR_EXTENSION permission granted")
            }
            if (grantedPermissions.contains(PERMISSION_CAR_INFO)) {
                println("vikas $PERMISSION_CAR_INFO permission granted")
            }
            if (grantedPermissions.contains(PERMISSION_CAR_EXTERIOR_ENVIRONMENT)) {
                println("vikas $PERMISSION_CAR_EXTERIOR_ENVIRONMENT permission granted")
            }
            if (grantedPermissions.contains(PERMISSION_CAR_POWERTRAIN)) {
                println("vikas $PERMISSION_CAR_POWERTRAIN permission granted")
            }
            if (grantedPermissions.contains(PERMISSION_ACCESS_FINE_LOCATION)) {
                println("vikas $PERMISSION_ACCESS_FINE_LOCATION permission granted")
                locationLogger.logLastKnownLocation()
            }
            if (grantedPermissions.contains(PERMISSION_ACCESS_COARSE_LOCATION)) {
                println("vikas $PERMISSION_ACCESS_COARSE_LOCATION permission granted")
                locationLogger.logLastKnownLocation()
            }
            if (grantedPermissions.contains(PERMISSION_ACCESS_WIFI_STATE)) {
                println("vikas $PERMISSION_ACCESS_WIFI_STATE permission granted")
            }
            if (grantedPermissions.contains(PERMISSION_CALL_PHONE)) {
                println("vikas $PERMISSION_CALL_PHONE permission granted")
            }
            if (grantedPermissions.contains(PERMISSION_READ_CALL_LOG)) {
                println("vikas $PERMISSION_READ_CALL_LOG permission granted")
                logCallLogs()
            }
            if (grantedPermissions.contains(PERMISSION_READ_PHONE_STATE)) {
                println("vikas $PERMISSION_READ_PHONE_STATE permission granted")
                logPhoneState()
            }
            if (grantedPermissions.contains(PERMISSION_ACCESS_NETWORK_STATE)) {
                println("vikas $PERMISSION_ACCESS_NETWORK_STATE permission granted")
                logNetworkState()
            }
            // Add similar checks for other permissions as needed

            val carSpeedReader = CarPropertyReader(carContext)
            carSpeedReader.startReadingSpeed()

            if (deniedPermissions.isNotEmpty()) {
                println("vikas permission not granted for: ${deniedPermissions.joinToString()}")
            }
        }
    }

    private fun logNetworkState() {
        val cm = carContext.getSystemService(CarContext.CONNECTIVITY_SERVICE) as ConnectivityManager
        val activeNetwork = cm.activeNetwork
        val networkCapabilities = cm.getNetworkCapabilities(activeNetwork)
        val connected =
            networkCapabilities?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) ?: false
        println("vikas Network connected: $connected")
    }


    private fun logCallLogs() {
        // Requires READ_CALL_LOG permission
        try {
            val resolver: ContentResolver = carContext.contentResolver
            val cursor: Cursor? = resolver.query(
                CallLog.Calls.CONTENT_URI,
                null, null, null, CallLog.Calls.DATE + " DESC"
            )
            cursor?.use {
                while (it.moveToNext()) {
                    val nn = it.getColumnIndex(CallLog.Calls.NUMBER).takeIf {
                        it != -1
                    }
                    val number = nn?.let { it1 -> it.getString(it1) }
                    println("vikas Number: $number")
                }
            }
        } catch (e: SecurityException) {
            println("vikas Error getting call logs: ${e.message}")
        }
    }

    private fun logPhoneState() {
        // Requires READ_PHONE_STATE permission
        try {
            val tm = carContext.getSystemService(CarContext.TELEPHONY_SERVICE) as TelephonyManager
            val phoneType = tm.phoneType
            val networkOperator = tm.networkOperatorName
            println("vikas Phone type: $phoneType")
            println("vikas Network operator: $networkOperator")
        } catch (e: SecurityException) {
            println("vikas Error getting phone state: ${e.message}")
        }
    }



    private fun addLifecycleObserver() {
        // Add a lifecycle observer
        lifecycle.addObserver(object : DefaultLifecycleObserver {
            override fun onStart(owner: LifecycleOwner) {
                println("NextScreen started")
                try {
                    // Register callbacks for properties
                    listOf(
                        speedPropId,
                        fuelLevelPropId,
                        evBatteryLevelPropId,
                        evBatteryCapacityPropId,
                        distanceUnitPropId,
                        fuelVolumeUnitPropId,
                        tirePressureUnitsPropId,
                        evBatteryUnitsPropId
                    ).forEach {
                        carPropertyManager.registerCallback(
                            callback,
                            it,
                            CarPropertyManager.SENSOR_RATE_NORMAL
                        )
                    }
                    // Fetch static info once
                    carInfo.fetchModel(carContext.mainExecutor) {
                        model = it.name.value
                        manufacturer = it.manufacturer.value
                        year = it.year.value
                        invalidate()
                    }
                } catch (e: SecurityException) {
                    Log.e("MediaPlaybackScreen", "Missing permission: ${e.message}")
                }
            }
            override fun onStop(owner: LifecycleOwner) {
                println("NextScreen stopped")
                carPropertyManager.unregisterCallback(callback)
            }
            override fun onDestroy(owner: LifecycleOwner) {
                println("NextScreen destroyed")
            }
        })
    }

    companion object {
        private const val PERMISSION_READ_CAR_DISPLAY_UNITS =
            "android.car.permission.READ_CAR_DISPLAY_UNITS"
        private const val PERMISSION_CAR_VENDOR_EXTENSION =
            "android.car.permission.CAR_VENDOR_EXTENSION"
        private const val PERMISSION_CAR_INFO = "android.car.permission.CAR_INFO"
        private const val PERMISSION_CAR_SPEED = "android.car.permission.CAR_SPEED"
        private const val PERMISSION_CAR_EXTERIOR_ENVIRONMENT =
            "android.car.permission.CAR_EXTERIOR_ENVIRONMENT"
        private const val PERMISSION_CAR_POWERTRAIN = "android.car.permission.CAR_POWERTRAIN"
        private const val PERMISSION_ACCESS_NETWORK_STATE =
            "android.permission.ACCESS_NETWORK_STATE"
        private const val PERMISSION_ACCESS_FINE_LOCATION =
            "android.permission.ACCESS_FINE_LOCATION"
        private const val PERMISSION_ACCESS_COARSE_LOCATION =
            "android.permission.ACCESS_COARSE_LOCATION"
        private const val PERMISSION_ACCESS_WIFI_STATE = "android.permission.ACCESS_WIFI_STATE"
        private const val PERMISSION_CALL_PHONE = "android.permission.CALL_PHONE"
        private const val PERMISSION_READ_CALL_LOG = "android.permission.READ_CALL_LOG"
        private const val PERMISSION_READ_PHONE_STATE = "android.permission.READ_PHONE_STATE"
        private const val PERMISSION_RECEIVE_BOOT_COMPLETED =
            "android.permission.RECEIVE_BOOT_COMPLETED"
        private const val PERMISSION_WRITE_SETTINGS = "android.permission.WRITE_SETTINGS"
        private const val PERMISSION_BLUETOOTH = "android.permission.BLUETOOTH"
        private const val PERMISSION_READ_LOGS = "android.permission.READ_LOGS"
        private const val PERMISSION_ACCESS_BACKGROUND_LOCATION =
            "android.permission.ACCESS_BACKGROUND_LOCATION"
        private const val PERMISSION_ACCESS_LOCATION_EXTRA_COMMANDS =
            "android.permission.ACCESS_LOCATION_EXTRA_COMMANDS"
        private const val PERMISSION_READ_EXTERNAL_STORAGE =
            "android.permission.READ_EXTERNAL_STORAGE"
        private const val PERMISSION_WRITE_EXTERNAL_STORAGE =
            "android.permission.WRITE_EXTERNAL_STORAGE"
        private const val PERMISSION_READ_MEDIA_AUDIO =
            "android.permission.READ_MEDIA_AUDIO"
        private const val PERMISSION_READ_CAR_ENERGY =
            "android.car.permission.CAR_ENERGY"
    }

    object VehicleUnits {
        // Distance Units
        const val DISTANCE_UNIT_MILES = 36
        const val DISTANCE_UNIT_KILOMETERS = 35

        // Fuel Volume Units
        const val FUEL_UNIT_LITER = 65
        const val FUEL_UNIT_US_GALLON = 66
        const val FUEL_UNIT_IMPERIAL_GALLON = 67

        // Tire Pressure Units
        const val TIRE_PRESSURE_UNIT_KPA = 112
        const val TIRE_PRESSURE_UNIT_PSI = 113
        const val TIRE_PRESSURE_UNIT_BAR = 114

        // EV Battery Units
        const val EV_BATTERY_UNIT_WS = 100
        const val EV_BATTERY_UNIT_WH = 101
        const val EV_BATTERY_UNIT_WH_PER_KM = 102
    }

}
