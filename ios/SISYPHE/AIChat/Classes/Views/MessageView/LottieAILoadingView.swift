//
//  LottieAILoadingView.swift
//  SISYPHE
//
//  Created by LuoHuanyu on 2024/11/26.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import SwiftUI
import Lottie

struct LottieAILoadingView: View {
    
    @Binding var message: Message
    
    @Binding var state: ChatViewModel.ChatState
    
    var animationDidFinish: (() -> Void)?

    var body: some View {
        HStack(spacing: .spacing_xs) {
            LottieView(animation: LottieAnimation.named("ai_stage_loading"))
                .playbackMode(.playing(.fromProgress( message.answerCompleted ? 236.0/330.0 : 0, toProgress: message.answerCompleted ? 1 : 236.0/330.0, loopMode: message.answerCompleted ? .playOnce : .loop)))
                .animationDidFinish({ completed in
                    if completed {
                        message.animationEnd = true
                        animationDidFinish?()
                    }
                })
                .aspectRatio(contentMode: .fill)
                .frame(width: 24, height: 24)
            Text(message.thoughtContent ?? "正在加载中，请稍等…")
                .font(Font(UIFont.font_body_02_400()))
                .foregroundColor(Color(.color_text_icon_black_2))
                .frame(alignment: .topLeading)
        }
        .padding(0)
    }
}

#Preview {
    LottieAILoadingView(message: .constant(Message.init(sender: .assistant, content: "", time: Date())), state: .constant(.idle))
}
