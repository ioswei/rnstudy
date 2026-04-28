//
//  LottieDebugView.swift
//  SISYPHE
//
//  Created by LuoHuanyu on 2024/10/23.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

#if DEBUG

import Lottie
import SwiftUI

public struct LottieDebugView: View {
    public var animationNames: [String] = [
        "book_flipping_white.lottie",
        "book_flipping_green.lottie",
    ]
    public var animationURLs: [URL] = [
        URL(string: "https://fts.sisyphe.cn/resources/lottie/calendar_easter_egg.json")!,
        URL(string: "https://fts.sisyphe.cn/resources/lottie/calendar_gift_green.json")!,
        URL(string: "https://fts.sisyphe.cn/resources/lottie/calendar_gift_red.json")!,
        URL(string: "https://fts.sisyphe.cn/resources/lottie/sif_loading_1.json")!,
        URL(string: "https://fts.sisyphe.cn/resources/lottie/book_flipping_white.json")!,
        URL(string: "https://fts.sisyphe.cn/resources/lottie/book_flipping_green.json")!,
    ]

    public var body: some View {
        List {
            Section(header: Text("Local Animations")) {
                ForEach(animationNames, id: \.self) { name in
                    NavigationLink {
                        if name.hasSuffix(".lottie") {
                            let fileName = name.replacingOccurrences(of: ".lottie", with: "")
                            if let url = Bundle.main.url(forResource: fileName, withExtension: "lottie") {
                                LottieView {
                                    try await DotLottieFile.loadedFrom(filepath: url.path)
                                }
                                .looping()
                                .navigationTitle(name)
                            }
                        } else {
                            LottieView(animation: LottieAnimation.named(name))
                                .looping()
                                .navigationTitle(name)
                        }
                    } label: {
                        Text(name)
                    }
                }
            }
            Section(header: Text("Remote Animations")) {
                ForEach(animationURLs, id: \.self) { url in
                    NavigationLink {
                        LottieView {
                            await LottieAnimation.loadedFrom(url: url)
                        }
                        .looping()
                        .navigationTitle("\(url.lastPathComponent)(Remote)")
                    } label: {
                        Text(url.absoluteString)
                    }
                }
            }
        }
    }
}

#endif
