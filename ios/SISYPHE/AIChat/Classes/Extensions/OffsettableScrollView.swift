//
//  ScrollView.swift
//  SISYPHE
//
//  Created by blank on 2024/11/26.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//
import Combine
import SwiftUI
import SwiftUIIntrospect

class Coordinator: NSObject, UIScrollViewDelegate, ObservableObject {
    @Published var isDragging = false
    @Published var isScrollToBottom = false
    @Published var isScrollToBottomWithoutOffset = false
    @Published var contentOffset: CGPoint = .zero
    @Published var contentSize: CGSize = .zero

    var contentSizeObservation: NSKeyValueObservation?
    var contentOffsetObservation: NSKeyValueObservation?

    weak var scrollView: UIScrollView? {
        didSet {
            /// 监听contentSize的变化
            contentSizeObservation = scrollView?.observe(\.contentSize, options: [.new]) { [weak self] scrollView, _ in
                guard let self = self else { return }
                DispatchQueue.main.async {
                    self.isScrollToBottom = scrollView.isScrolledToBottom()
                    self.isScrollToBottomWithoutOffset = scrollView.isScrolledToBottom(offset: 0)
                    self.contentSize = scrollView.contentSize
                }
            }
            /// 监听contentOffset的变化
            contentOffsetObservation = scrollView?.observe(\.contentOffset, options: [.new]) { [weak self] scrollView, _ in
                guard let self = self else { return }
                DispatchQueue.main.async {
                    self.isScrollToBottom = scrollView.isScrolledToBottom()
                    self.isScrollToBottomWithoutOffset = scrollView.isScrolledToBottom(offset: 0)
                    self.contentOffset = scrollView.contentOffset
                }
            }
        }
    }

    func scrollViewDidScroll(_ scrollView: UIScrollView) {
        if scrollView.isTracking == isDragging {
            return
        }
        DispatchQueue.main.async {
            self.isDragging = scrollView.isTracking
        }
    }

    public func scrollViewWillBeginDragging(_ scrollView: UIScrollView) {
        DispatchQueue.main.async {
            self.isDragging = true
        }
    }

    public func scrollViewDidEndDragging(_ scrollView: UIScrollView, willDecelerate decelerate: Bool) {
        DispatchQueue.main.async {
            if !decelerate {
                self.isDragging = false
            }
        }
    }

    func scrollViewWillBeginDecelerating(_ scrollView: UIScrollView) {
        DispatchQueue.main.async {
            self.isDragging = false
        }
    }
}

struct OffsettableScrollView<T: View>: View {
    private let axes: Axis.Set
    private let showsIndicator: Bool

    @Binding var contentOffset: CGPoint
    @Binding var contentSize: CGSize
    @Binding var isUserTouching: Bool
    @Binding var isScrollToBottom: Bool
    @Binding var isScrollToBottomWithoutOffset: Bool
    @Binding var stopScrolling: Bool


    private let content: T

    @StateObject private var coordinator = Coordinator()

    init(axes: Axis.Set = .vertical,
         contentOffset: Binding<CGPoint>,
         contentSize: Binding<CGSize>,
         showsIndicator: Bool = true,
         isUserTouching: Binding<Bool>,
         isScrollToBottom: Binding<Bool>,
         isScrollToBottomWithoutOffset: Binding<Bool>,
         stopScrolling: Binding<Bool>,
         @ViewBuilder content: () -> T)
    {
        self._contentOffset = contentOffset
        self._contentSize = contentSize
        self.axes = axes
        self.showsIndicator = showsIndicator
        self.content = content()
        self._isUserTouching = isUserTouching
        self._isScrollToBottom = isScrollToBottom
        self._isScrollToBottomWithoutOffset = isScrollToBottomWithoutOffset
        self._stopScrolling = stopScrolling
    }

    var body: some View {
        ScrollView(axes, showsIndicators: showsIndicator) {
            content
                .frame(maxWidth: .infinity, maxHeight: .infinity)
        }
        .introspect(.scrollView, on: .iOS(.v14, .v15, .v16, .v17, .v18), customize: { scrollView in
            scrollView.delegate = coordinator
            coordinator.scrollView = scrollView
        })
        .onReceive(coordinator.$isDragging) { dragging in
            isUserTouching = dragging
        }
        .onChange(of: coordinator.isScrollToBottom) { isScrollToBottom in
            self.isScrollToBottom = isScrollToBottom
        }
        .onChange(of: coordinator.contentOffset) { contentOffset in
            self.contentOffset = contentOffset
        }
        .onChange(of: coordinator.contentSize) { contentSize in
            self.contentSize = contentSize
        }
        .onChange(of: coordinator.isScrollToBottomWithoutOffset) { isScrollToBottomWithoutOffset in
            self.isScrollToBottomWithoutOffset = isScrollToBottomWithoutOffset
        }
        .onChange(of: stopScrolling) { newValue in
            if newValue {
                coordinator.scrollView?.setContentOffset(coordinator.scrollView?.contentOffset ?? .zero, animated: false)
                stopScrolling = false
            }
        }
    }
}

extension UIScrollView {
    func isScrolledToBottom(offset: CGFloat = 200.0) -> Bool {
        let scrollViewHeight = bounds.height
        let contentHeight = contentSize.height
        let verticalOffset = contentOffset.y

        return verticalOffset + scrollViewHeight >= contentHeight - offset
    }
}
