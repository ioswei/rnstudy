//
//  BookServiceForPreview.swift
//  SISYPHE
//
//  Created by LuoHuanyu on 2024/11/19.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

//import UIKit
//import SwiftUI
//
//var bookService: BookSerivceProvider {
//    MockServiceProvider()
//
//}
//
//var userService: UserSerivceProvider {
//    MockServiceProvider()
//}
//
//var commonService: CommonSerivceProvider {
//    MockServiceProvider()
//}
//
//struct MockServiceProvider: BookSerivceProvider, UserSerivceProvider, CommonSerivceProvider {
//
//    func navigateToCouponList() {
//        
//    }
//    
//    func navigateToOrder(orderType: Int) {
//        
//    }
//    
//    func displayReportSheet(_ content: String) {
//        
//    }
//    
//    func serachMemberCode() async throws -> MemberCodeModel {
//        throw NSError(domain: "com.sisyphe.mock", code: 0, userInfo: nil)
//    }
//    
//    func fetchUserInfo() async throws -> AIChatUserInfoModel {
//        throw NSError(domain: "com.sisyphe.mock", code: 0, userInfo: nil)
//    }
//    
//    func navigateToMemberCode() {
//        
//    }
//    
//    func navigateToLogOn() {
//        
//    }
//    
//    func navigateToIntergralDetail() {
//        
//    }
//    
//    func navigateToIntergralMall() {
//        
//    }
//    
//    func navigateToCardPackage(_ showAddCard: Bool) {
//        
//    }
//    
//    func createClearQRCodeImage(text: String, color: UIColor, scale: CGFloat) -> UIImage {
//        UIImage()
//    }
//    
//    func generateBarCode(messgae: String, width: CGFloat, height: CGFloat) -> UIImage? {
//        nil
//    }
//    
//    func searchSingleBook(_ keyword: String) async throws -> Book {
//        throw NSError(domain: "com.sisyphe.mock", code: 0, userInfo: nil)
//    }
//    
//    func searchManyBooks(_ books: [String]) async throws -> [Book] {
//        throw NSError(domain: "com.sisyphe.mock", code: 0, userInfo: nil)
//    }
//    
////    func searchNearStations(searchKeys: [[String: String]]?, stationCode: String?, location: LocationManager, intentCity: String? = nil, intentProvince: String? = nil, subject: String?) async throws -> NearInvertoryModel {
////        throw NSError(domain: "com.sisyphe.mock", code: 0, userInfo: nil)
////    }
//    
//    func navigateToBookDetail(_ book: Book, _ subject: UserIntent.Subject?, _ index: Int) {
//
//    }
//    
//    func selectStationSheet(_ station: Station, _ stations: [Station]) async throws -> Station {
//        
//    }
//    
//    func fetchNearByStation(glongitude: Double, glatitude: Double) async throws -> [Station] {
//        
//    }
//    
//    func getUserGuide() async throws -> UserGuideModel {
//        throw NSError(domain: "com.sisyphe.mock", code: 0, userInfo: nil)
//    }
//    
//    func navigateToLocationInStore(stationCode: String, spuCode: String) {
//        
//    }
//    
//    func navgationToStaion(showName: String, latitude: Double, longitude: Double, blatitude: Double, blongitude: Double, wlatitude: Double, wlongitude: Double) {
//        
//    }
//    
//}
//
