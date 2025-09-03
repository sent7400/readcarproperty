package com.example.mediademo

import android.car.Car
import android.car.hardware.CarPropertyValue
import android.car.hardware.property.CarPropertyManager
import android.util.Log
import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch


class CarPropertyReader(context: Context) {
    private val TAG = "CarPropertyReader"
    private val car: Car = Car.createCar(context)
    private val carPropertyManager = car.getCarManager(Car.PROPERTY_SERVICE) as CarPropertyManager

    private val vehicleSpeedPropId = 0x11600207 // PERF_VEHICLE_SPEED
    private val vehicleEvBatteryLevelPropId = 0x11600309  // EV_BATTERY_LEVEL
    private val vehicleEvBatteryCapacityPropId = 0x1160030d // EV_BATTERY_CAPACITY
    private val vehicleFuelLevelPropId = 0x11600307 // FUEL_LEVEL
    private val distanceUnitPropId = 0x11400600 // Distance unit
    private val fuelVolumeUnitPropId = 0x11400601 // Fuel volume unit
    private val tirePressureUnitsPropId = 0x11400602 // Tire pressure units
    private val evBatteryUnitsPropId = 0x11400603 // EV battery units

    private val coroutineScope = CoroutineScope(Dispatchers.Main + Job())

    fun startReadingSpeed() {
        coroutineScope.launch {
            while (isActive) {
                try {
                    val speedProperty: CarPropertyValue<Float>? = carPropertyManager.getProperty(
                        vehicleSpeedPropId,
                        0 // VehicleAreaType.VEHICLE_AREA_TYPE_GLOBAL
                    )
                    val speed = speedProperty?.value
                    Log.i(TAG, "Current vehicle speed: $speed m/s")

                    val evBatteryLevelProperty: CarPropertyValue<Float>? = carPropertyManager.getProperty(
                        vehicleEvBatteryLevelPropId,
                        0 // VehicleAreaType.VEHICLE_AREA_TYPE_GLOBAL
                    )
                    val evBatteryLevel = evBatteryLevelProperty?.value
                    Log.i(TAG, "EV Battery Level: $evBatteryLevel")

                    val evBatteryCapacityProperty: CarPropertyValue<Float>? = carPropertyManager.getProperty(
                        vehicleEvBatteryCapacityPropId,
                        0 // VehicleAreaType.VEHICLE_AREA_TYPE_GLOBAL
                    )
                    val evBatteryCapacity = evBatteryCapacityProperty?.value
                    Log.i(TAG, "EV Battery Capacity: $evBatteryCapacity")

                    val fuelLevelProperty: CarPropertyValue<Float>? = carPropertyManager.getProperty(
                        vehicleFuelLevelPropId,
                        0 // VehicleAreaType.VEHICLE_AREA_TYPE_GLOBAL
                    )
                    val fuelLevel = fuelLevelProperty?.value
                    Log.i(TAG, "Fuel Level: $fuelLevel")

                    val distanceUnitProperty: CarPropertyValue<Int>? = carPropertyManager.getProperty(
                        distanceUnitPropId,
                        0 // VehicleAreaType.VEHICLE_AREA_TYPE_GLOBAL
                    )
                    val distanceUnit = distanceUnitProperty?.value
                    if (distanceUnit != null) {
                        when (distanceUnit) {
                            36 -> Log.i(TAG, "Distance Unit: Miles")
                            35 -> Log.i(TAG, "Distance Unit: Kilometers")
                        }
                    }
                    Log.i(TAG, "Distance Unit: $distanceUnit")

                    val fuelVolumeUnitProperty: CarPropertyValue<Int>? = carPropertyManager.getProperty(
                        fuelVolumeUnitPropId,
                        0 // VehicleAreaType.VEHICLE_AREA_TYPE_GLOBAL
                    )
                    val fuelVolumeUnit = fuelVolumeUnitProperty?.value
                    if (fuelVolumeUnit != null) {
                        when (fuelVolumeUnit) {
                            66 -> Log.i(TAG, "Fuel Volume Unit: US Gallon")
                        }
                    }
                    Log.i(TAG, "Fuel Volume Unit: $fuelVolumeUnit")

                    val tirePressureUnitsProperty: CarPropertyValue<Int>? = carPropertyManager.getProperty(
                        tirePressureUnitsPropId,
                        0 // VehicleAreaType.VEHICLE_AREA_TYPE_GLOBAL
                    )
                    val tirePressureUnits = tirePressureUnitsProperty?.value
                    if (tirePressureUnits != null) {
                        when (tirePressureUnits) {
                            113 -> Log.i(TAG, "Tire Pressure Units: kPa")
                        }
                    }
                    Log.i(TAG, "Tire Pressure Units: $tirePressureUnits")

                    val evBatteryUnitsProperty: CarPropertyValue<Int>? = carPropertyManager.getProperty(
                        evBatteryUnitsPropId,
                        0 // VehicleAreaType.VEHICLE_AREA_TYPE_GLOBAL
                    )
                    val evBatteryUnits = evBatteryUnitsProperty?.value
                    if (evBatteryUnits != null) {
                        when (evBatteryUnits) {
                            101 -> Log.i(TAG, "EV Battery Units: Wh")
                        }
                    }
                    Log.i(TAG, "EV Battery Units: $evBatteryUnits")

                } catch (e: SecurityException) {
                    Log.e(TAG, "Error SecurityException ${e.message}")
                    cancel() // stop the loop if no permission
                } catch (e: Exception) {
                    Log.e(TAG, "Error Exception: ${e.message}")
                }

                delay(3000L) // wait for 3 seconds before next read
            }
        }
    }

    fun stopReadingSpeed() {
        coroutineScope.cancel()
    }
}
