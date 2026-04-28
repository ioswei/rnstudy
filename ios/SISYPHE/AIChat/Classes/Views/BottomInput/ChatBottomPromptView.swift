import SwiftUI
import Kingfisher
import SiSYPHEUIKit
import let SiSYPHEBase.QWidthScreen

/// 底部提示词View
struct ChatBottomPromptView: View {
    
    private var onClickPrompt: ((String) -> Void)?
    private var source: ChatSourceType
    private var model: [[DynamicProblemModel]]
    @State private var currentGroupIndex = 0 // 当前显示的组索引
    @State private var animationStates: [Bool] = [] // 控制每个文字动画的状态
    @State private var scaleEffects: [CGFloat] = [] // 初始的缩放值为0.6
    @State private var isAnimating = false // 防止动画冲突
    
    private let animationDuration: Double = 1.0 // 每组动画总时间
    private let groupDisplayTime: Double = 6.5 // 每组显示时长
    private let groupSwitchDuration: Double = 0.5 // 组隐藏时长
    private let animationDelay: Double = 0.2 // 文字之间的动画间隔
    
    init(source: ChatSourceType, model: [[DynamicProblemModel]], onClickPrompt: ((String) -> Void)?) {
        self.source = source
        self.model = model
        self.onClickPrompt = onClickPrompt
    }
    
    var body: some View {
        VStack(alignment: .leading) {
            if currentGroupIndex < model.count {
                let currentTexts = model[currentGroupIndex]
                VStack(alignment: .leading, spacing: .spacing_s) {
                    ForEach(Array(currentTexts.enumerated()).reversed(), id: \.offset) { index, text in
                        let startDelay = Double(index) * animationDelay
                        // 文字的scaleEffect状态独立处理
                        Button(action: {
                            onClickPrompt?(text.problem)
                            if source == .STORE_VISIT {
                                Tracker.track(properties: ["EventType": "Click",
                                                           "Page": "逛店模式主页",
                                                           "Component": "逛店模式主页—AI输入框—引导问题"])
                            } else if source == .STORE_VISIT_GOODSINFO {
                                Tracker.track(properties: ["EventType": "Click",
                                                           "Page": "逛店商品详情页",
                                                           "Component": "逛店商品详情页—向小西问更多—引导问题"])
                            } else {
                                Tracker.track(properties: ["EventType": "Click",
                                                           "Page": "AI助手",
                                                           "Component": "AI助手_顶部引导词",
                                                           "SortNo": "\(index + 1)",
                                                           "EntityName": text.problem])
                            }
                        }) {
                            Text(text.problem)
                                .font(Font(UIFont.font_body_02_400()))
                                .foregroundColor(Color(.color_text_icon_black_1))
                                .multilineTextAlignment(.leading)
                                .font(Font(UIFont.font_body_02_400()))
                                .foregroundColor(Color(.color_text_icon_black_1))
                                .padding(.vertical, .spacing_xs)
                                .padding(.horizontal, .spacing_m)
                                .background(Color(.color_background_white))
                                .cornerRadius(8.sfit)
                                .overlay(
                                    RoundedRectangle(cornerRadius: 8.sfit)
                                        .inset(by: 0.5)
                                        .stroke(Color(.color_line_gray_2), lineWidth: 1)
                                )
                                .frame(maxWidth: .infinity, alignment: .leading) // 让文字靠左
                        }
                        .opacity(animationStates.indices.contains(index) && animationStates[index] ? 1 : 0) // 透明度
                        .scaleEffect(scaleEffects.indices.contains(index) ? scaleEffects[index] : 0.6 , anchor: .bottomLeading) // 左下角缩放
                        //                        .offset(x: animationStates.indices.contains(index) && animationStates[index] ? 0 : -20) // 从左进入
                        .animation(
                            .interpolatingSpring(stiffness: 120, damping: 14), // 右侧微弹
                            value: animationStates.indices.contains(index) ? animationStates[index] : false
                        )
                        .frame(maxWidth: .infinity, alignment: .leading)
                        .onAppear {
                            DispatchQueue.main.asyncAfter(deadline: .now() + startDelay) {
                                if isAnimating {
                                    withAnimation(.easeOut(duration: animationDuration - startDelay)) {
                                        scaleEffects[index] = 1
                                        animationStates[index] = true
                                    }
                                }
                            }
                        }
                        .frame(maxWidth: .infinity, alignment: .leading) // 让文字靠左
                    }
                }
            }
        }
        .padding(.horizontal, 0)
        .frame(maxWidth: .infinity,
               alignment: .topLeading)
        .onFirstAppear({
            startGroupLoop()
        })
    }
    
    // 🔄 轮播逻辑
    private func startGroupLoop() {
        isAnimating = true
        resetAnimationStates()
        
        Timer.scheduledTimer(withTimeInterval: groupDisplayTime, repeats: true) { _ in
            isAnimating = false
            
            // **1️⃣ 让当前组隐藏**
            withAnimation(.easeOut(duration: groupSwitchDuration)) {
                animationStates = Array(repeating: false, count: model[currentGroupIndex].count)
            }
            
            // **2️⃣ 0.5 秒后切换到下一组，并立即触发动画**
            DispatchQueue.main.asyncAfter(deadline: .now() + groupSwitchDuration) {
                currentGroupIndex = (currentGroupIndex + 1) % model.count
                resetAnimationStates()
                isAnimating = true
                
                // **立即重新触发动画**
                DispatchQueue.main.asyncAfter(deadline: .now() + 0.1) {
                    for i in animationStates.indices {
                        DispatchQueue.main.asyncAfter(deadline: .now() + (Double(i) * animationDelay)) {
                            withAnimation(.easeOut(duration: animationDuration - (Double(i) * animationDelay))) {
                                animationStates[i] = true
                                scaleEffects[i] = 1
                            }
                        }
                    }
                }
            }
        }
    }
    
    private func resetAnimationStates() {
        scaleEffects = Array(repeating: 0.6, count: model[currentGroupIndex].count)
        animationStates = Array(repeating: false, count: model[currentGroupIndex].count)
    }
}

#Preview {
    let array: [[DynamicProblemModel]] = [[DynamicProblemModel.init(group: "", problem: "测试1-111", problemType: ""),
                                           DynamicProblemModel.init(group: "", problem: "测试1-222", problemType: ""),
                                           DynamicProblemModel.init(group: "", problem: "测试1-333", problemType: "")],
                                          [DynamicProblemModel.init(group: "", problem: "测试2-111", problemType: ""),
                                           DynamicProblemModel.init(group: "", problem: "测试2-222", problemType: ""),
                                           DynamicProblemModel.init(group: "", problem: "测试2-333", problemType: "")]
    ]
    ChatBottomPromptView.init(source: .AI,
                              model: array,
                              onClickPrompt: { string in
    })
}
