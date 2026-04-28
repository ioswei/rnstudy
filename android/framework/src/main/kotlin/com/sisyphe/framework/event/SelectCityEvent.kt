package com.sisyphe.framework.event

data class SelectCityEvent(val cityName: String, val provinceName: String, val latitude: Double, val longitude: Double, val comeFromInfo: String? = "")