//
//  RecordingBarWaveView.swift
//  AIChat
//
//  Created by LuoHuanyu on 2024/11/11.
//

import SwiftUI


import SwiftUI

struct RecordingBarWaveView: View {
    
    @Binding var volumeLevels: [CGFloat] // 接受外部音量数据
    
    var maxHeight: CGFloat = 20 // 音量柱状图最大高度
    
    var color: Color = Color.white // 音量柱状图颜色

    var body: some View {
        GeometryReader { geometry in
            HStack(alignment: .center, spacing: 6) {
                Spacer()
                let count = min(volumeLevels.count, Int(geometry.size.width / 9))
                ForEach(0..<count, id: \.self) { index in
                    Rectangle()
                        .fill(color)
                        .frame(width: 3,
                               height: volumeLevels[index] * maxHeight / 100)
                        .cornerRadius(1.5)
                }
                Spacer()
            }
            .frame(height: maxHeight)
            .frame(maxWidth: UIScreen.main.bounds.width - 28 * 2)
            .padding(0)
        }
    }
}

struct RecordingBarWaveViewPreviewView: View {
    @State private var volumeLevels: [CGFloat] = Array(repeating: 0, count: 50) // 初始化音量数组
    
    @Binding var volumeLevel: CGFloat // 0~1
    
    var color: Color = Color.white // 音量柱状图颜色

    var body: some View {
        RecordingBarWaveView(volumeLevels: $volumeLevels, color: color)
            .padding()
            .onAppear {
                startUpdatingVolumeLevels()
            }
    }

    // 模拟音量数据变化
    func startUpdatingVolumeLevels() {
        Timer.scheduledTimer(withTimeInterval: 0.1, repeats: true) { _ in
            withAnimation(.easeInOut(duration: 0.1)) {
                volumeLevels = volumeLevels.map { _ in CGFloat.random(in: 10...100) * volumeLevel * 2 }
            }
        }
    }
}


#Preview {
    ZStack {
        RecordingBarWaveViewPreviewView(volumeLevel: .constant(0.5), color: .red)
            .frame(height: 60)
            .background(Color.black)
    }

}
