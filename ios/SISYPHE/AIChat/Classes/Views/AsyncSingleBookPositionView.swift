//
//  AsyncSingleBookPositionView.swift
//  AIChat
//
//  Created by blank on 2024/11/15.
//

import SwiftUI
import SiSYPHEUIKit

struct SingleBookPositionInfoView: View {
    
    var message: Message
    @Binding var currentStation: Station?
    var locationManager: LocationManager
    
    @State private var nearModel: NearInvertoryModel?
    
//    @State var searchError: SearchError?
    
    @Environment(\.scrollToBottom) private var scrollToBottom
        
    @Environment(\.hideKeyboard) private var hideKeyboard
    
    var infoModel: NearInvertoryStationInfo? {
        return nearModel?.searchResult?.count ?? 0 > 0 ? nearModel?.searchResult?.first : nearModel?.recommendResult?.first
    }
    
//    @State var isLoading = true
    
    //    @State var searchDescription: String?
    
    /// 意图
    @State var subject: ChatAppCardType?
    
    var body: some View {
        VStack(spacing: 0) {
            if let nearModel = message.line?.payload {
                //                if let desc = searchDescription {
                //                    Text(desc)
                //                        .frame(maxWidth: .infinity, alignment: .leading)
                //                        .multilineTextAlignment(.leading)
                //                        .font(Font(UIFont.font_body_02_400()))
                //                        .foregroundColor(Color(.color_text_icon_black_2))
                //                }
                /// 线条显示处理
                if !message.contents.isEmpty && !message.content.isEmpty {
                    CustomDivider()
                        .padding(EdgeInsets(top: .spacing_xs, leading: -.spacing_m, bottom: .spacing_s, trailing: -.spacing_m))
                }
                
                if let info = nearModel.info {
                    VStack(spacing: 0) {
                        if let book = info.goodsInfo {
                            SingleBookElementView(book: book,
                                                  productStationInfo: nil,
                                                  subject: nearModel.cardID,
                                                  taskId: message.line?.taskId,
                                                  conversationId: message.line?.conversationId) {
                                showOtherStoreSheet(book: book)
                            }
                        }
                        if let stationInfo = info.currentStation {
                            SingleBookPositionItemView(message: message, currentStation: $currentStation, locationManager: locationManager, stationInfo: stationInfo, book: info.goodsInfo)
                                .padding(.top, SpacingMacro.spacing_s)
                        }
                    }
                    .padding(.bottom, SpacingMacro.spacing_xs)
                } else {
                    //                    if let recommendResult = nearModel.info?.otherStation {
                    //                        VStack(alignment: .leading, spacing: SpacingMacro.spacing_xs) {
                    
                    //                            ForEach(0..<recommendResult.count, id: \.self) { index in
                    //                                if let book = recommendResult[index].productInfo {
                    //                                    let info = recommendResult[index].productStationStockInfo?.stationInfoList?.first
                    //                                    let show = info == nil ? true : info?.stockType == .ONLINE_STATION
                    //                                    SingleBookElementView(book: book, showPostion: show, productStationInfo: info, subject: subject, index: index,showOtherStore: {
                    //                                        showOtherStoreSheet(book: book)
                    //                                    })
                    //                                        .padding(.bottom, SpacingMacro.spacing_xs)
                    //
                    //                                }
                    //                            }
                    //                        }
                    //
                    //                    } else {
                    Text("该城市门店暂无库存，请更换城市再试")
                        .font(Font(UIFont.font_body_02_400()))
                        .foregroundColor(Color(.color_text_icon_black_2))
                        .frame(maxWidth: .infinity, alignment: .topLeading)
                    //                    }
                }
            } else {
//                if !isLoading {
//                    Text("该城市门店暂无库存，请更换城市再试")
//                        .font(Font(UIFont.font_body_02_400()))
//                        .foregroundColor(Color(.color_text_icon_black_2))
//                        .frame(maxWidth: .infinity, alignment: .topLeading)
//                }
            }
        }
        .onFirstAppear({
            //            getNearInvertoryModel()
        })
    }
    
    private func showOtherStoreSheet(book: Book) {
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
        commonService.showOtherStore(spuCode: book.spuCode, spuType: book.spuType, province: currentProvince, city: currentCity, glatitude: locationManager.latitude, glongitude: locationManager.longitude, statios: message.line?.payload?.info?.otherStation ?? [], dismissBlock: {
        })
    }
    
    //    private func getNearInvertoryModel() {
    //        Task {
    //            do {
    //                var names: [[String: String]]?
    //                if let bookNames = message.intent?.books?.map({ ["bookName": $0] }) {
    //                    names = bookNames
    //                } else {
    //                    let name = extractText(from: message.intent?.thought ?? "")
    //                    if !name.isEmpty {
    //                        names = [["bookName": name]]
    //                    }
    //                }
    //                if let names = names, !names.isEmpty {
    //                    let nearModel = try await commonService.searchNearStations(searchKeys: names, stationCode: currentStation?.stationCode, location: locationManager, intentCity: message.intent?.city, intentProvince: message.intent?.province, subject: message.intent?.fetchSubject)
    //                    withAnimation {
    //                        self.searchDescription = assembleSearchDescription(model: nearModel)
    //                        self.nearModel = nearModel
    //                    }
    //                } else {
    //                    withAnimation {
    //                        searchError = SearchError.noBestMatch
    //                    }
    //                }
    //            } catch {
    //                if let error = error as? SearchError {
    //                    searchError = error
    //                }
    //            }
    //            withAnimation {
    //                isLoading = false
    //                ChatViewModel.shared.shouldScrollToBottomOnContentSizeChanged = true
    //            }
    //        }
    //    }
    
    //    // 提取《》中的文本
    //    private func extractText(from text: String) -> String {
    //            // 正则表达式匹配《》中的文本
    //            let regex = try! NSRegularExpression(pattern: "《(.*?)》", options: [])
    //            let range = NSRange(text.startIndex..., in: text)
    //
    //            // 查找匹配的结果
    //            if let match = regex.firstMatch(in: text, options: [], range: range) {
    //                // 提取匹配的文本内容
    //                if let range = Range(match.range(at: 1), in: text) {
    //                    return String(text[range])  // 返回《》中的文字
    //                }
    //            }
    //
    //            return "未找到匹配的内容"
    //        }
    
    //    private func assembleSearchDescription(model: NearInvertoryModel) -> String? {
    //        if let intent = message.intent, intent.subject == .searchStore {
    //            if let searchModels = model.searchResult, let stationInfo = searchModels.first {
    //                let book = stationInfo.productInfo
    //                let productType = (book?.spuType == 1 || book?.spuType == 4) ? "这本书" : "该商品"
    //                if let staionInfoItem = stationInfo.productStationStockInfo?.stationInfoList?.first {
    //                    let station = staionInfoItem.stationInfo
    //                    switch staionInfoItem.stockType {
    //                    case .CURRENT_STATION:
    //                        if let zone = staionInfoItem.productStationLocation?.displayProps?.first {
    //                            return "在距你\(station.distanceKM)的\(station.showName)有\(productType)，具体位置在\(zone)，可点击查看门店大图或到店咨询店员，还有问题可以继续问我"
    //                        } else {
    //                            return "在距你\(station.distanceKM)的\(station.showName)有\(productType)，可到店咨询店员，还有问题可以继续问我"
    //                        }
    //
    //                    case .NON_CURRENT_STATION:
    //                        return "在距你\(station.distanceKM)的\(station.showName)有\(productType)，可点击查看门店详情或到店咨询店员，还有问题可以继续问我"
    //                    case .ONLINE_STATION:
    //                        return "西西弗线上商城当前有售，点击查看\(book?.spuType == 1 ? "图书" : "商品")详情，还有问题可以继续问我"
    //                    }
    //                } else {
    //                    return "当前该商品暂时无货呢，你可以看看与他相似的商品"
    //                }
    //            } else {
    //                if let _ = model.recommendResult {
    //                    return "当前该商品暂时无货呢，你可以看看与他相似的商品"
    //                }
    //            }
    //        }
    //        return nil
    //    }
    
}

struct SingleBookPositionItemView: View {
    
    var message: Message
    @Binding var currentStation: Station?
    var locationManager: LocationManager
    var stationInfo: ChatAppSreamPayloadInfoStatioModel?
    var book: Book?
    
    @Environment(\.hideKeyboard) private var hideKeyboard
    
    private var markText: String {
        //        stationInfo?.stockType == .CURRENT_STATION ? "店内位置" : "本店无货，附近门店有货"
        "店内位置"
    }
    
    private var zoneDesc: String {
        stationInfo?.goodsStationLocation?.displayProps?.first ?? "请咨询店员"
    }
    
    private var topView: some View {
        HStack(alignment: .center, spacing: .spacing_xs) {
            Text(markText)
                .font(Font(UIFont.font_title_05_500()))
                .foregroundColor(Color(.color_text_icon_black_1))
                .frame(maxWidth: .infinity, alignment: .topLeading)
            Button {
                if let book = book {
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
                    commonService.showOtherStore(spuCode: book.spuCode, spuType: book.spuType, province: currentProvince, city: currentCity, glatitude: locationManager.latitude, glongitude: locationManager.longitude, statios: message.line?.payload?.info?.otherStation ?? [], dismissBlock: {
                    })
                }
                
            } label: {
                HStack(alignment: .center, spacing: SpacingMacro.spacing_xxs) {
                    Text("其他门店")
                        .font(Font(UIFont.font_label_03_400()))
                        .multilineTextAlignment(.center)
                        .foregroundColor(Color(.color_text_icon_black_3))
                    Image(uiImage: SIKitIcon(.chevron_right).si.imageWithTintColor(color: .color_text_icon_black_4))
                        .resizable()
                        .frame(width: 12.sfit, height: 12.sfit)
                }
                .padding(0)
            }
            
        }
        .padding(0)
        .frame(maxWidth: .infinity, minHeight: .spacing_l, maxHeight: .spacing_l, alignment: .leading)
    }
    
    private var postionView: some View {
        // 显示位置
        Button {
            if let station = stationInfo?.stationInfo, let book = book {
                commonService.navigateToLocationInStore(stationCode: station.stationCode, spuCode: book.spuCode)
            }
            
        } label: {
            VStack(alignment: .center, spacing: .spacing_xxs) {
                HStack(alignment: .center, spacing: 10.sfit) {
                    Text("店内图书位置")
                        .font(Font(UIFont.font_label_05_400()))
                        .foregroundColor(Color(.color_text_icon_black_3))
                }
                .padding(.horizontal, .spacing_xxs)
                .padding(.vertical, 0)
                .frame(maxWidth: .infinity, alignment: .center)
                HStack(alignment: .center, spacing: 0) {
                    Text(zoneDesc)
                        .font(Font(UIFont.font_label_03_500()))
                        .foregroundColor(Color(.color_text_icon_brand_primary))
                }
                .padding(.horizontal, 10.sfit)
                .padding(.vertical, .spacing_xxxs)
                .frame(maxWidth: .infinity, alignment: .center)
                .background(Color(.color_background_white))
                .cornerRadius(.radius_s)
            }
            .padding(.horizontal, 0)
            .padding(.top, .spacing_xxs)
            .padding(.bottom, 0)
            .background(Color(.color_background_gray_2))
            .cornerRadius(.radius_s)
            .shadow(color: .black.opacity(0.06), radius: 4, x: 0, y: 1)
            .frame(minWidth: 76.sfit, maxWidth: 80.sfit)
            .overlay(
                RoundedRectangle(cornerRadius: .radius_s)
                    .inset(by: 0.5)
                    .stroke(Color(.color_line_gray_2), lineWidth: 1)
            )
        }
        
    }
    
    private var bottomView: some View {
        VStack(alignment: .leading, spacing: .spacing_xs) {
            HStack(alignment: .top, spacing: .spacing_m) {
                VStack(alignment: .leading, spacing: .spacing_xxs) {
                    if let stationInfo = stationInfo?.stationInfo {
                        Text(stationInfo.showName)
                            .lineLimit(1)
                            .font(Font(UIFont.font_label_02_400()))
                            .foregroundColor(Color(.color_text_icon_black_1))
                        Button {
                            hideKeyboard?(true)
                            commonService.navgationToStaion(showName: stationInfo.showName,
                                                            latitude: stationInfo.glatitude,
                                                            longitude: stationInfo.glongitude,
                                                            blatitude: stationInfo.blatitude,
                                                            blongitude: stationInfo.blongitude,
                                                            wlatitude: stationInfo.wlatitude,
                                                            wlongitude: stationInfo.wlongitude)
                        } label: {
                            HStack(alignment: .center, spacing: 0) {
                                Text(stationInfo.distanceDesc)
                                    .lineLimit(1)
                                    .font(Font(UIFont.font_label_03_400()))
                                    .foregroundColor(Color(.color_text_icon_black_4))
                                Image(uiImage: SIKitIcon(.chevron_right).si.imageWithTintColor(color: .color_text_icon_black_4))
                                    .resizable()
                                    .frame(width: 12.sfit, height: 12.sfit)
                            }
                            .padding(0)
                            .frame(maxWidth: .infinity, alignment: .leading)
                        }
                    }
                    
                }
                .padding(0)
                .frame(maxWidth: .infinity, alignment: .topLeading)
                postionView
            }
            .padding(0)
            .frame(maxWidth: .infinity, alignment: .topLeading)
            
        }
        .padding(.spacing_s)
        .frame(maxWidth: .infinity, alignment: .topLeading)
        .background(Color(.color_background_white))
        .cornerRadius(.radius_s)
        .overlay(
            RoundedRectangle(cornerRadius: .radius_s)
                .inset(by: 0.5)
                .stroke(Color(.color_line_gray_2), lineWidth: 1)
        )
    }
    
    var body: some View {
        VStack(alignment: .leading, spacing: .spacing_xs) {
            topView
            bottomView
        }
        .frame(maxWidth: .infinity, alignment: .topLeading)
    }
}
