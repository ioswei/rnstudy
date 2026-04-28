//
//  SingleBookElementView.swift
//  AIChat
//
//  Created by LuoHuanyu on 2024/11/2.
//

import Kingfisher
import SiSYPHEUIKit
import SwiftUI

public struct SingleBookElementView: View {
    
    /// 打开来源
    @State var sourceType: ChatSourceType = .AI
    
    var book: Book
    
    /// 站点数据
    @State var productStationInfo: ChatAppSreamPayloadInfoStatioModel?
    
    /// 意图
    @State var subject: ChatAppCardType?
    
    @State var taskId: String?

    @State var conversationId: String?
    
    /// 序号
    @State var index: Int = 0
    
    /// 显示其他站点
    var showOtherStore: (() -> Void)?
    
    public var body: some View {
        HStack(alignment: .top, spacing: .spacing_s) {
            KFImage(URL(string: book.imgUrl))
                .placeholder {
                    Image(uiImage: SIImageType.book.placeholderImage)
                        .resizable()
                        .frame(width: 60.sfit, height: book.spuType == 1 || book.spuType == 4 ? 90.sfit : 60.sfit)
                }
                .resizable()
                .aspectRatio(contentMode: .fit)
                .frame(width: 60.sfit, height: book.spuType == 1 || book.spuType == 4 ? 90.sfit : 60.sfit)
                .clipped()
//                .background(Color.gray.opacity(0.1))
                .cornerRadius(book.spuType == 1 || book.spuType == 4 ? 0 : .radius_s)
                .overlay(
                    RoundedRectangle(cornerRadius: book.spuType == 1 || book.spuType == 4 ? 0 : .radius_s)
                        .inset(by: 0.5)
                        .stroke(Color(.color_line_gray_2), lineWidth: 1)
                )
            HStack(spacing: 0){
                VStack(alignment: .leading, spacing: SpacingMacro.spacing_xs) {
                    VStack(alignment: .leading, spacing: SpacingMacro.spacing_xxs) {
                        Text(book.title)
                            .lineLimit(2)
                            .truncationMode(.tail) // 超出部分显示省略号
                            .font(Font(UIFont.font_title_04_500()))
                            .foregroundColor(Color(.color_text_icon_black_1))
                            .frame(minWidth: UIScreen.main.bounds.width - SpacingMacro.spacing_m * 3 - SpacingMacro.spacing_s -  60.sfit - 100.sfit, alignment: .leading) // 限制最大宽度
                        if (book.spuType == 1 || book.spuType == 4) && !book.author.isEmpty {
                            VStack(alignment: .leading, spacing: SpacingMacro.spacing_xxs) {
                                Text(book.author)
                                    .font(Font(UIFont.font_label_05_400()))
                                    .foregroundColor(Color(.color_text_icon_black_4))
                            }
                            .padding(0)
                        }
                    }
                    .padding(0)
                    if !book.rankInfo.isEmpty {
                        HStack {
                            HStack(alignment: .center, spacing: SpacingMacro.spacing_xxs) {
                                Image("icon_bank_mark")
                                    .resizable()
                                    .frame(width: SpacingMacro.spacing_s, height: SpacingMacro.spacing_s)
                                Text(book.rankInfo)
                                    .font(Font(UIFont.font_label_05_400()))
                                    .multilineTextAlignment(.center)
                                    .foregroundColor(Color(.color_text_icon_brand_secondary))
                            }
                            .padding(.horizontal, SpacingMacro.spacing_xxs)
                            .padding(.vertical, SpacingMacro.spacing_xxxs)
                            .background(Color(.color_background_brand_secondary_1))
                            .cornerRadius(SpacingMacro.radius_s)
                            .overlay(
                                RoundedRectangle(cornerRadius: SpacingMacro.radius_s)
                                    .inset(by: 0.25)
                                    .stroke(Color(.color_background_brand_secondary_6), lineWidth: 0.5)
                            )
                        }
                    }
                    Spacer()
                }
                .padding(0)
                .frame(alignment: .topLeading)
                Spacer()
                VStack(alignment: .center) {
                    HStack() {
                        Spacer()
                        if subject != .currentStation && subject != .otherStation {
                            
                            if subject == .online || subject == .recommendOnline || subject == .recommendSaleOut || subject == .saleOut {
                                SingleBookElementPositonView(stockType: subject ?? ChatAppCardType.bookRecommendation)
                            } else {
                                Button(action: {
                                    if subject == .recommendOther {
                                        showOtherStore?()
                                    } else if subject == .recommendCurrent {
                                        commonService.navigateToLocationInStore(stationCode: productStationInfo?.stationInfo?.stationCode ?? "", spuCode: book.spuCode)
                                    }
                                }) {
                                    SingleBookElementPositonView(stockType: subject ?? ChatAppCardType.bookRecommendation)
                                }
                            }
                            
                        }
                        
                    }
                }
                .frame(height:  book.spuType == 1 || book.spuType == 4 ? 90.sfit : 60.sfit, alignment: .center)
            }
        }
        .frame(height: book.spuType == 1 || book.spuType == 4 ? 90.sfit : 60.sfit)
        .contentShape(Rectangle())
        .onTapGesture {
            bookService.navigateToBookDetail(sourceType,
                                             book,
                                             subject,
                                             index,
                                             taskId,
                                             conversationId)
        }
    }
}

public struct SingleBookElementPositonView: View {
    var stockType: ChatAppCardType
    
    public var body: some View {
        switch stockType {
        case .online, .recommendOnline:
            /// 线上购买
            VStack(alignment: .center, spacing: 4.sfit) {
                Text("线上有货")
                    .font(Font(UIFont.font_label_05_400()))
                    .foregroundColor(Color(.color_text_icon_black_3))
                
                HStack(alignment: .center, spacing: .spacing_xxs) {
                    Text("线上购买")
                        .font(Font(UIFont.font_label_03_400()))
                        .multilineTextAlignment(.center)
                        .foregroundColor(Color(.color_text_icon_brand_primary))
                }
                .padding(.horizontal, .spacing_xs)
                .padding(.vertical, 0)
                .frame(height: .spacing_xl, alignment: .center)
                .cornerRadius(.radius_xs)
                .overlay(
                    RoundedRectangle(cornerRadius: .radius_xs)
                        .inset(by: 0.5)
                        .stroke(Color(.color_line_brand_primary), lineWidth: 1)
                )
            }
        case .recommendOther:
            /// 附近门店
            VStack(alignment: .center, spacing: 4.sfit) {
                Text("本店无货")
                    .font(Font(UIFont.font_label_05_400()))
                    .foregroundColor(Color(.color_text_icon_black_3))
                
                HStack(alignment: .center, spacing: .spacing_xxs) {
                    Text("附近门店")
                        .font(Font(UIFont.font_label_03_400()))
                        .multilineTextAlignment(.center)
                        .foregroundColor(Color(.color_text_icon_brand_primary))
                }
                .padding(.horizontal, .spacing_xs)
                .padding(.vertical, 0)
                .frame(height: .spacing_xl, alignment: .center)
                .cornerRadius(.radius_xs)
                .overlay(
                    RoundedRectangle(cornerRadius: .radius_xs)
                        .inset(by: 0.5)
                        .stroke(Color(.color_line_brand_primary), lineWidth: 1)
                )
            }
        case .recommendCurrent:
            /// 本店有货
            VStack(alignment: .center, spacing: 4.sfit) {
                Text("本店有货")
                    .font(Font(UIFont.font_label_05_400()))
                    .foregroundColor(Color(.color_text_icon_black_3))
                
                HStack(alignment: .center, spacing: .spacing_xxs) {
                    Text("店内位置")
                        .font(Font(UIFont.font_label_03_400()))
                        .multilineTextAlignment(.center)
                        .foregroundColor(Color(.color_text_icon_brand_primary))
                }
                .padding(.horizontal, .spacing_xs)
                .padding(.vertical, 0)
                .frame(height: .spacing_xl, alignment: .center)
                .cornerRadius(.radius_xs)
                .overlay(
                    RoundedRectangle(cornerRadius: .radius_xs)
                        .inset(by: 0.5)
                        .stroke(Color(.color_line_brand_primary), lineWidth: 1)
                )
            }
        case .recommendSaleOut, .saleOut:
            /// 暂无现货
            VStack(alignment: .center) {
                Text("暂无现货")
                    .font(Font(UIFont.font_label_05_400()))
                    .foregroundColor(Color(.color_text_icon_black_3))
                    .padding(.horizontal, 12.sfit)
            }
        default:
            ZStack {
                
            }
            
        }
    }
}
