//
//  AsyncManyBooksView.swift
//  SISYPHE
//
//  Created by 张传海 on 2024/11/25.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import SwiftUI
import SiSYPHEUIKit

struct CustomDivider: View {
    var body: some View {
        Rectangle()
            .fill(Color(.color_line_gray_2))   // 设置分割线的颜色
            .frame(height: 0.5)    // 设置分割线的高度
    }
}

struct AsyncManyBooksView: View {
    
    /// 打开来源
    @State var sourceType: ChatSourceType = .AI
    
    var message: Message
    
    @Binding var currentStation: Station?
    
    var locationManager: LocationManager
    
    @State private var nearModel: NearInvertoryModel?
    
    @Environment(\.scrollToBottom) private var scrollToBottom
    
    @Environment(\.hideKeyboard) private var hideKeyboard
    
    var infoModels: [NearInvertoryStationInfo]? {
        return nearModel?.searchResult?.count ?? 0 > 0 ? nearModel?.searchResult : nearModel?.recommendResult
    }
    
    /// 意图
    @State var subject: ChatAppCardType?
    
    var body: some View {
        VStack(spacing: 0) {
            if let line = message.line, let cardList = line.payload?.info?.cardList {
//                CustomDivider()
//                    .padding(.vertical, .spacing_s)
//                    .padding(.horizontal, -.spacing_m)
//
                /// 线条显示处理
                if !message.contents.isEmpty && !message.content.isEmpty {
                    CustomDivider()
                        .padding(EdgeInsets(top: .spacing_xs, leading: -.spacing_m, bottom: .spacing_s, trailing: -.spacing_m))
                }
                if let message = line.payload?.info?.message {
                    HStack(alignment: .center) {
                        Text(message)
                            .font(
                                Font(UIFont.font_title_05_500())
                            )
                            .foregroundColor(Color(.color_text_icon_black_1))
                        Spacer()
                    }
                    .padding(.bottom, SpacingMacro.spacing_xs)
                }
                
                VStack(spacing: SpacingMacro.spacing_m) {
                    ForEach(0 ..< cardList.count, id: \.self) { index in
                        let cardLine = cardList[index]
                        if let info = cardLine.info, let book = info.goodsInfo {
                            bookView(book: book, info: info, cardID: cardLine.cardID ?? .bookRecommendation, otherStation: info.otherStation, index: index)
                            
                        }
                        
                    }
                    
                }
                .padding(.bottom, SpacingMacro.spacing_xs)
            }
        }
        .onFirstAppear({
//            getNearInvertoryModel()
        })
    }
    
    func bookView(book: Book, info: ChatAppSreamPayloadInfoModel, cardID: ChatAppCardType, otherStation: [ChatAppSreamPayloadInfoStatioModel]?, index: Int) -> some View {
        
        return ZStack {
            
            SingleBookElementView(sourceType: sourceType,
                                  book: book,
                                  productStationInfo: info.currentStation,
                                  subject: cardID,
                                  taskId: message.line?.taskId,
                                  conversationId: message.line?.conversationId,
                                  index: index) {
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
                commonService.showOtherStore(spuCode: book.spuCode, spuType: book.spuType, province: currentProvince, city: currentCity, glatitude: locationManager.latitude, glongitude: locationManager.longitude, statios: otherStation ?? [], dismissBlock: {
                })
            }
            
        }
        
    }
    
//    private func getNearInvertoryModel() {
//        Task {
//            do {
//                if !message.allBookNames.isEmpty {
//                    let bookNames = message.uniqueAllBookNames.map { ["bookName": $0] }
//                    nearModel = try await commonService.searchNearStations(searchKeys: bookNames, stationCode: currentStation?.stationCode, location: locationManager, intentCity: message.intent?.city, intentProvince: message.intent?.province, subject: message.intent?.fetchSubject)
//                    scrollToBottom?()
//                }
//            } catch {
//                
//            }
//            
//        }
//    }
    
}

//#Preview {
//    AsyncManyBooksView()
//}
