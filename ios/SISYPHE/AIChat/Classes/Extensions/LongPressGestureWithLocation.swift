//
//  LongPressGestureWithLocation.swift
//  SISYPHE
//
//  Created by blank on 2024/11/28.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import SwiftUI

// 在 iOS 14 中，LongPressGesture 本身并不直接提供位置坐标。要实现获取坐标的功能，你需要使用 DragGesture 或者配合 GeometryReader 来捕获手势的具体位置。
public struct LongPressGestureWithLocation: ViewModifier {
    @State private var locations: CGPoint?
    private let minimumDuration: Double
    private let coordinateSpace: CoordinateSpace
    private var perform: (CGPoint) -> Void
    
    init(minimumDuration: Double = 0.5, coordinateSpace: CoordinateSpace = .local, perform: @escaping (CGPoint) -> Void) {
        self.minimumDuration = minimumDuration
        self.coordinateSpace = coordinateSpace
        self.perform = perform
    }
    
    public func body(content: Content) -> some View {
        if #available(iOS 18.0, *) {
            content
                .simultaneousGesture(
                    DragGesture(minimumDistance: 0, coordinateSpace: coordinateSpace)
                        .onChanged { value in
                            locations = value.location
                        }
                        .simultaneously(with: LongPressGesture(minimumDuration: minimumDuration)
                            .onEnded {_ in
                                perform(locations ?? .zero)
                                locations = nil
                            }
                        )
                )
        } else {
            content
//                .gesture(
//                    DragGesture(minimumDistance: 0, coordinateSpace: coordinateSpace)
//                        .onChanged { value in
//                            locations = value.location
//                        }
//                        .simultaneously(with: LongPressGesture(minimumDuration: minimumDuration)
//                            .onEnded {_ in
//                                perform(locations ?? .zero)
//                                locations = nil
//                            }
//                        )
//                )
        }
        
    }
}

public extension View {
    func onLongPressGesture(minimumDuration: Double = 0.5, coordinateSpace: CoordinateSpace = .local, perform: @escaping (CGPoint) -> Void) -> some View {
        modifier(LongPressGestureWithLocation(minimumDuration: minimumDuration, coordinateSpace: coordinateSpace, perform: perform))
    }
}
