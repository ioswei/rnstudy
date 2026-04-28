//
//  LocationManager.swift
//  SISYPHE
//
//  Created by trimaximus on 2020/11/17.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//


import Combine
import CoreLocation
import MapKit

class LocationManager: NSObject {
    
    let a : Double = 6378245.0;
    let ee : Double = 0.00669342162296594323;
    
    /// 位置管理器状态
    enum Status {
        /// 未决定
        case notDetermined
        /// 未授权
        case unauthorized
        /// 定位中
        case locating
        /// 已定位
        case located
        /// 定位失败
        case failed
    }

    static let instance = LocationManager()

    lazy var locationManager: CLLocationManager = {
        let manager = CLLocationManager()
        manager.delegate = self
        return manager
    }()


    /// 当前位置管理器状态
    @Published var status = Status.locating
    @Published var currentCity = ""
    @Published var latitude: Double = 0
    @Published var longitude: Double = 0
    @Published var currentProvince = ""
    
    var isLocationValid: Bool {
        return latitude != 0 && longitude != 0
    }

    var isServicesEnable: Bool {
        get {
            return CLLocationManager.locationServicesEnabled()
        }
    }

    private var lastLocation: CLLocation?

    func start() {
        lastLocation = nil
        let managerStatus = locationManager.authorizationStatus
        switch managerStatus {
        case .authorizedAlways, .authorizedWhenInUse:
            status = .locating
            self.locationManager.startUpdatingLocation()
        case .notDetermined:
            status = .notDetermined
            self.locationManager.requestWhenInUseAuthorization()
        case .denied, .restricted:
            status = .unauthorized
        default:
            status = .failed
        }
    }

    func stop() {
        self.locationManager.stopUpdatingLocation()
    }
    
    /**
    * 84 to 火星坐标系 (GCJ-02) World Geodetic System ==> Mars Geodetic System
    *
    * @param lat
    * @param lon
    * @return
    */
    func gps84_To_Gcj02(lat:Double, lon:Double) -> CLLocationCoordinate2D {
        var dLat :Double =  transformLat(x: lon - 105.0, y: lat - 35.0)
        var dLon : Double = transformLon(x: lon - 105.0, y: lat - 35.0)
        let radLat : Double = lat / 180.0 * .pi
        var magic : Double = sin(radLat)
        magic = 1 - ee * magic * magic
        let sqrtMagic : Double = sqrt(magic)
        dLat = (dLat * 180.0) / ((a * (1 - ee)) / (magic * sqrtMagic) * .pi)
        dLon = (dLon * 180.0) / (a / sqrtMagic * cos(radLat) * .pi)
        let mgLat : Double = lat + dLat
        let mgLon : Double = lon + dLon
            
        var gps = CLLocationCoordinate2D()
        gps.latitude = mgLat
        gps.longitude = mgLon
        
        return gps
    }
    
    func transform( lat:Double,  lon:Double) -> CLLocationCoordinate2D {
        if (outOfChina(lat: lat, lon: lon)) {
            var gps = CLLocationCoordinate2D ()
            gps.latitude = lat
            gps.longitude = lon
            return gps
        }
        
        var dLat : Double = transformLat(x: lon - 105.0, y: lat - 35.0)
        var dLon : Double = transformLon(x: lon - 105.0, y: lat - 35.0)
        let radLat : Double = lat / 180.0 * .pi
        var magic : Double = sin(radLat)
        magic = 1 - ee * magic * magic
        let sqrtMagic : Double = sqrt(magic)
        dLat = (dLat * 180.0) / ((a * (1 - ee)) / (magic * sqrtMagic) * .pi)
        dLon = (dLon * 180.0) / (a / sqrtMagic * cos(radLat) * .pi)
        let mgLat : Double = lat + dLat
        let mgLon : Double = lon + dLon
        
        var gps : CLLocationCoordinate2D? = CLLocationCoordinate2D()
        gps?.latitude = mgLat
        gps?.longitude = mgLon
        return gps!
    }

    func transformLat( x:Double, y:Double) -> Double {
        var  ret:Double = -100.0 + 2.0 * x + 3.0 * y + 0.2 * y * y + 0.1 * x * y + 0.2 * sqrt(fabs(x))
        ret += (20.0 * sin(6.0 * x * .pi) + 20.0 * sin(2.0 * x * .pi)) * 2.0 / 3.0
        ret += (20.0 * sin(y * .pi) + 40.0 * sin(y / 3.0 * .pi)) * 2.0 / 3.0
        ret += (160.0 * sin(y / 12.0 * .pi) + 320 * sin(y * .pi / 30.0)) * 2.0 / 3.0
        return ret
    }
        
    func transformLon( x:Double,  y:Double)->Double {
        var ret : Double = 300.0 + x + 2.0 * y + 0.1 * x * x + 0.1 * x * y + 0.1 * sqrt(fabs(x))
        ret += (20.0 * sin(6.0 * x * .pi) + 20.0 * sin(2.0 * x * .pi)) * 2.0 / 3.0
        ret += (20.0 * sin(x * .pi) + 40.0 * sin(x / 3.0 * .pi)) * 2.0 / 3.0
        ret += (150.0 * sin(x / 12.0 * .pi) + 300.0 * sin(x / 30.0 * .pi)) * 2.0 / 3.0
        return ret
    }

    func outOfChina( lat:Double,  lon:Double) -> Bool {
        if (lon < 72.004 || lon > 137.8347){
            return true
        }
        if (lat < 0.8293 || lat > 55.8271){
            return true
        }
        return false
    }
        
}

extension LocationManager: CLLocationManagerDelegate {

    func locationManager(_ manager: CLLocationManager, didChangeAuthorization status: CLAuthorizationStatus) {
        switch status {
        case .notDetermined:
            self.status = .notDetermined
        case .authorizedWhenInUse, .authorizedAlways:
            self.status = .locating
            manager.startUpdatingLocation()
        default:
            self.status = .unauthorized
        }
    }

    func locationManager(_ manager: CLLocationManager, didUpdateLocations locations: [CLLocation]) {
        guard let newLocation = locations.last else { return }
        
        // 如果新位置与上一个位置差异很小，则忽略
        if let lastLocation = lastLocation, newLocation.distance(from: lastLocation) < 5 {
            return
        }
        
        lastLocation = newLocation
        let coor = gps84_To_Gcj02(lat: newLocation.coordinate.latitude, lon: newLocation.coordinate.longitude)
        self.latitude = coor.latitude
        self.longitude = coor.longitude
        let geocoder = CLGeocoder()
        
        //处理英文情况
        geocoder.reverseGeocodeLocation(newLocation) {[weak self] (placemarks, error) in
            guard let self = self else { return }
            if let placemark = placemarks?.first {
                let city = placemark.locality ?? ""
                let province = placemark.administrativeArea ?? placemark.locality ?? ""
                self.currentCity = city
                self.currentProvince = province.isEmpty ? city : province
            }
            self.status = .located
        }
        manager.stopUpdatingLocation()
    }

    func locationManager(_ manager: CLLocationManager, didFailWithError error: Error) {
        self.status = .failed
    }
}

extension  MKMapView  {
     var zoomLevel: Int {
         get  {
             return Int(log2(360 * (Double(self.frame.width / 256) / self.region.span.longitudeDelta)) + 1)
         }
         set {
            self.setCenterCoordinate(coordinate: self.centerCoordinate, zoomLevel: newValue, animated:false)
         }
     }

    func setZoomLevel(_ level: Int, animated: Bool = false) {
        self.setCenterCoordinate(coordinate: self.userLocation.coordinate, zoomLevel: level, animated: animated)
    }

     private func setCenterCoordinate(coordinate: CLLocationCoordinate2D, zoomLevel: Int, animated: Bool) {
        let span = MKCoordinateSpan(latitudeDelta: 0,
                                    longitudeDelta: 360.0 / pow(2, Double(zoomLevel)) *  Double(self.frame.width) / 256.0)
        self.setRegion(MKCoordinateRegion(center: coordinate, span: span), animated: animated)
     }
}

