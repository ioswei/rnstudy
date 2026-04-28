//
//  StationStockListView.swift
//  AIChat
//
//  Created by 张传海 on 2024/11/15.
// 门店找书 - 单书库存门店列表

import SwiftUI
import SiSYPHEUIKit

struct StationStockListView: View {
    
    /// 打开来源
    @State var sourceType: ChatSourceType = .AI
    
    var message: Message
    var locationManager: LocationManager
    
    //    @State var searchError: SearchError?
    
    /// 意图
    @State var subject: ChatAppCardType?
    
    @State private var recommendResult: [NearInvertoryStationInfo]?
    
    @State private var book: Book?
    
    @State private var stationInfoList: [NearInvertoryProductStationInfo]?
        
    @Environment(\.hideKeyboard) private var hideKeyboard
    
    var body: some View {
        VStack(spacing: 0) {
            if let info = message.line?.payload?.info, let book = info.goodsInfo {
                /// 线条显示处理
                if !message.contents.isEmpty && !message.content.isEmpty {
                    CustomDivider()
                        .padding(EdgeInsets(top: .spacing_xs, leading: -.spacing_m, bottom: .spacing_s, trailing: -.spacing_m))
                }
                VStack(spacing: 0) {
                    VStack(spacing: 0) {
                        SingleBookElementView(sourceType: sourceType,
                                              book: book,
                                              productStationInfo: nil,
                                              subject: subject,
                                              taskId: message.line?.taskId,
                                              conversationId: message.line?.conversationId)
                    }
                    .padding(.bottom, SpacingMacro.spacing_xs)
                    
                    if let infoList = info.otherStation {
                        VStack {
                            Text("共\(infoList.count)家门店有货")
                                .font(
                                    Font(UIFont.font_title_05_500())
                                )
                                .foregroundColor(Color(.color_text_icon_black_1))
                                .frame(maxWidth: .infinity, alignment: .topLeading)
                            VStack(spacing: SpacingMacro.spacing_s) {
                                ForEach(infoList.prefix(3)) { item in
                                    StationStockElementView(station: item.stationInfo, book: book)
                                }
                            }
                            .padding(.bottom, SpacingMacro.spacing_xs)
                        }
                        .padding(.top, SpacingMacro.spacing_xxs)
                        
                        if infoList.count > 3 {
                            Button(action: {
                                var currentCity = locationManager.currentCity
                                var currentProvince = locationManager.currentProvince
                                if let city = message.intent?.city, !city.isEmpty {
                                    currentCity = city
                                    currentProvince = ""
                                }
                                
                                if let province = message.intent?.province, !province.isEmpty {
                                    currentProvince = province
                                    if message.intent?.city?.count ?? 0 < 1 {
                                        currentCity = ""
                                    }
                                }
                                hideKeyboard?(true)
                                commonService.showOtherStore(spuCode: book.spuCode,
                                                             spuType: book.spuType,
                                                             province: currentProvince,
                                                             city: currentCity,
                                                             glatitude: locationManager.latitude,
                                                             glongitude: locationManager.longitude,
                                                             statios: message.line?.payload?.info?.otherStation ?? [],
                                                             dismissBlock: {
                                })
                            }) {
                                HStack(alignment: .center, spacing: SpacingMacro.spacing_xxxs) {
                                    Text("更多门店")
                                        .font(Font(UIFont.font_label_03_400()))
                                        .multilineTextAlignment(.center)
                                        .foregroundColor(Color(.color_text_icon_black_3))
                                    
                                    Image(uiImage: SIKitIcon(.chevron_down).si.imageWithTintColor(color: .color_text_icon_black_4))
                                        .resizable()
                                        .scaledToFit()
                                        .frame(width: 12.sfit, height: 12.sfit)
                                }
                                .frame(height: 18.sfit)
                            }
                            .padding(.vertical, SpacingMacro.spacing_xxs)
                        }
                    }
                    
                }
                .padding(.top, SpacingMacro.spacing_xs)
            }
        }
        .background(Color(.color_background_white))
        .onFirstAppear({
            //            getNearInvertoryModel()
        })
    }
    
    @Environment(\.scrollToBottom) var scrollToBottom
    
    //    private func getNearInvertoryModel() {
    //        Task {
    //            do {
    //                if let bookName = message.intent?.books?.first {
    //                    let nearModel = try await commonService.searchNearStations(searchKeys: [["bookName": bookName]], stationCode: nil, location: locationManager, intentCity: message.intent?.city, intentProvince: message.intent?.province, subject: message.intent?.fetchSubject)
    //                    withAnimation {
    //                        book = nearModel.searchResult?.first?.productInfo
    //                        stationInfoList = nearModel.searchResult?.first?.productStationStockInfo?.stationInfoList
    //                        recommendResult = nearModel.recommendResult
    //                        DispatchQueue.main.asyncAfter(deadline: .now() + 0.05) {
    //                            scrollToBottom?()
    //                        }
    //                    }
    //                }
    //            } catch {
    //                if let error = error as? SearchError {
    //                    withAnimation {
    //                        searchError = error
    //                        DispatchQueue.main.asyncAfter(deadline: .now() + 0.05) {
    //                            scrollToBottom?()
    //                        }
    //                    }
    //                }
    //            }
    //        }
    //    }
    
}

struct StationStockElementView: View {
    
    var station: Station?
    
    var book: Book?
    
    @Environment(\.hideKeyboard) private var hideKeyboard
    
    var body: some View {
        HStack(alignment: .center, spacing: SpacingMacro.spacing_m) {
            VStack(alignment: .leading, spacing: SpacingMacro.spacing_xs) {
                Text(station?.showName ?? "")
                    .font(Font(UIFont.font_label_02_400()))
                    .foregroundColor(Color(.color_text_icon_black_1))
                    .lineLimit(1)
                Text(station?.distanceDesc ?? "")
                    .font(Font(UIFont.font_label_03_400()))
                    .foregroundColor(Color(.color_text_icon_black_4))
                    .frame(maxWidth: .infinity, alignment: .topLeading)
                    .lineLimit(1)
            }
            
            Button {
                if let book = book, let station = station {
                    commonService.navigateToLocationInStore(stationCode: station.stationCode, spuCode: book.spuCode)
                }
            } label: {
                HButton(icon: "goods_position", title: "店内图书位置")
            }
            
            Button {
                if let station = station {
                    hideKeyboard?(true)
                    commonService.navgationToStaion(showName: station.showName,
                                                    latitude: station.glatitude,
                                                    longitude: station.glongitude,
                                                    blatitude: station.blatitude,
                                                    blongitude: station.blongitude,
                                                    wlatitude: station.wlatitude,
                                                    wlongitude: station.blongitude)
                }
            } label: {
                HButton(icon: "goods_navigation", title: "导航")
            }
            
        }
        .padding(SpacingMacro.spacing_s)
        .cornerRadius(SpacingMacro.radius_s)
        .overlay(
            RoundedRectangle(cornerRadius: SpacingMacro.radius_s)
                .inset(by: 0.5)
                .stroke(Color(.color_line_gray_2), lineWidth: 1)
        )
        
    }
}

struct HButton: View {
    
    var icon: String
    
    var title: String
    
    var body: some View {
        VStack(alignment: .center, spacing: SpacingMacro.spacing_xxxs) {
            Image(icon)
                .resizable()
                .frame(width: 24.sfit, height: 24.sfit)
            
            Text(title)
                .font(Font(UIFont.font_body_04_400()))
                .foregroundColor(Color(.color_text_icon_black_4))
        }
    }
}

//#Preview {
//    StationStockListView()
//}
