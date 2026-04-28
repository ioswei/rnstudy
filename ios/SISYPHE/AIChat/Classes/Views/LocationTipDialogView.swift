//
//  LocationTipDialogView.swift
//  SISYPHE
//
//  Created by 张传海 on 2024/12/18.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
// 定位服务第一次提示

import SwiftUI
import let SiSYPHEBase.QWidthScreen
import let SiSYPHEBase.QHeightScreen
import SiSYPHEUIKit

struct LocationTipDialogView: View {
    
    @Binding var isShowLocationTips: Bool
    
    var sureStartLocation: (() -> Void)?
    
    var body: some View {
        ZStack {
            VStack {
                
            }
            .frame(width: QWidthScreen, height: QHeightScreen)
            .background(Color.black)
            .opacity( !isShowLocationTips ? 0.0 : 0.5)
            .animation(.easeInOut(duration: 0.25), value: isShowLocationTips)
            .ignoresSafeArea(edges: .all)
            .disabled(false)
            
            ZStack(alignment: .center) {
                VStack {
                    VStack(alignment: .center) {
                        HStack(alignment: .bottom) {
                            Image("ai_tip_map")
                                .frame(width: 180.sfit, height: 68.sfit)
                        }
                        .frame(minHeight: 120.sfit, maxHeight: 120.sfit, alignment: .bottom)
                    }
                    .padding(0)
                    .frame(maxWidth: .infinity, minHeight: 120.sfit, maxHeight: 120.sfit, alignment: .top)
                    .background(
                        LinearGradient(
                            stops: [
                                Gradient.Stop(color: Color(red: 0.91, green: 0.91, blue: 0.91), location: 0.00),
                                Gradient.Stop(color: Color(red: 0.91, green: 0.91, blue: 0.91).opacity(0), location: 1.00),
                            ],
                            startPoint: UnitPoint(x: 0.5, y: 0),
                            endPoint: UnitPoint(x: 0.5, y: 1)
                        )
                    )
                    .cornerRadius(SpacingMacro.radius_m)
                    
                    VStack(alignment: .leading, spacing: .spacing_xl) {
                        VStack(spacing: .spacing_xxs) {
                            Text("允许访问地理位置")
                                .font(
                                    Font(UIFont.font_title_02_500())
                                )
                                .multilineTextAlignment(.center)
                                .foregroundColor(Color(.color_text_icon_black_1))
                                .frame(maxWidth: .infinity, alignment: .top)
                            
                            Text("开启后，AI阅读助手会识别附近西西弗门店，提升您的逛店体验")
                                .font(Font(UIFont.font_body_02_400()))
                                .foregroundColor(Color(.color_text_icon_black_3))
                                .frame(maxWidth: .infinity, alignment: .topLeading)
                        }
                        .padding(.trailing, -4.sfit)
                        
                        VStack(spacing: .spacing_xxs) {
                            Button {
                                sureStartLocation?()
                            } label: {
                                HStack(alignment: .center, spacing: .spacing_xs) {
                                    Text("立即开启")
                                        .font(
                                            Font(UIFont.font_label_01_500())
                                        )
                                        .multilineTextAlignment(.center)
                                        .foregroundColor(Color(.color_text_icon_white_1))
                                }
                                .padding(.vertical, 0)
                                .frame(maxWidth: .infinity, minHeight: 40, maxHeight: 40, alignment: .center)
                                .background(Color(.color_background_brand_primary_6))
                                .cornerRadius(.radius_s)
                            }
                            
                            
                            Button {
                                isShowLocationTips = false
                            } label: {
                                HStack(alignment: .center, spacing: .spacing_xs) {
                                    Text("取消")
                                        .font(
                                            Font(UIFont.font_label_01_500())
                                        )
                                        .multilineTextAlignment(.center)
                                        .foregroundColor(Color(.color_text_icon_black_3))
                                }
                                .padding(.vertical, 0)
                                .frame(maxWidth: .infinity, minHeight: 40, maxHeight: 40, alignment: .center)
                            }
                            
                        }
                        .padding(0)
                        
                    }
                    .padding(.spacing_xl)
                    .frame(maxWidth: .infinity, alignment: .topLeading)
                }
                .background(Color.white)
                .cornerRadius(SpacingMacro.radius_m)
                .padding(.horizontal, .spacing_xxl)
                
                Image("ai_tip_loc")
                    .resizable()
                    .aspectRatio(contentMode: .fill)
                    .frame(width: 72.sfit, height: 88.sfit)
                    .position(x:195.sfit, y: 280.sfit)
            }
            .cornerRadius(SpacingMacro.radius_m)
            
        }
        .onAppear {
            QData.cache.set(value: true, forKey: QKeys.aiLocationTip.rawValue)
        }
        .onDisappear {
            isShowLocationTips = false
        }
    }
}

#Preview {
    LocationTipDialogView(isShowLocationTips: .constant(true))
}
