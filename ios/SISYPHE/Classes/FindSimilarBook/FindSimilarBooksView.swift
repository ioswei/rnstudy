//
//  FindSimilarBookView.swift
//  SISYPHE
//
//  Created by LuoHuanyu on 2024/6/5.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import Kingfisher
import Lottie
import SiSYPHEUrlRoutes
import SwiftUI
import SwiftUIIntrospect
import UIKit
import SiSYPHEUIKit

struct FindSimilarBooksView: View {
    /// 书籍商品名称。
    var name: String = ""
    
    /// spuCode。
    var spuCode: String = ""
    
    /// 书籍封面URL，务必使用和source相同的url，方便读取KF的缓存。
    var coverURL: URL?
    
    /// 单独设置书籍封面的占位图。
    var placeholder: UIImage?
    
    /// 源书籍的初始位置信息。在全局window下。
    var sourceRect = CGRect(origin: .init(x: 100, y: 100), size: .init(width: 50, height: 75))
    
    var sourceView: UIView?
    
    var sourceViews: [UIView] = []
    
    var dismissHandler: (() -> Void)?
    
    @State private var isViewVisible = false
    
    @State private var isTransition = true
    
    @State private var isFullScreen = false
    
    @State private var smallTitle = false
    
    @State private var fontSize = 14.0
    
    @State private var fontWeight = Font.Weight.medium
    
    @Namespace var animation
    
    @State private var offset = CGFloat.zero
    
    /**
     页面状态，多个状态只为转场动画存在。
     */
    enum PageState: Equatable {
        /// 开始载入，显示loading翻书动画。
        case loading
        /// 隐藏翻书动画，提示文字变成已找到相似图书。
        case loadingTransition
        /// 加载书籍动画。
        case dataTransition
        /// 正常显示结果。
        case normal
        /// 空结果占位。
        case empty
    }
    
    @State var pageState = PageState.loading
    
    var sheetHeight: CGFloat {
        480 * UIScreen.main.bounds.width / 390
    }
    
    var sheetHeightWithOffsset: CGFloat {
        min(UIScreen.main.bounds.height - 86 - (UIWindow.key?.safeAreaInsets.top ?? 0), sheetHeight + sheetHeightTraslation)
    }
    
#if DEBUG
    @State var useMockData = false
#endif
    
    @State var sheetHeightTraslation: CGFloat = 0.0
    
    var body: some View {
        ZStack(alignment: .top) {
            ZStack(alignment: .bottom) {
                backgroundView
                    .opacity(isTransition ? 0.0 : 1.0)
                VStack(spacing: 0) {
                    containerTopPaddingView
                    VStack(spacing: 0) {
                        safeAreaPadding
                        container
                    }
                    .frame(maxWidth: .infinity)
                    .background(Color.white)
                    .cornerRadius(12.0)
                    .frame(height: isFullScreen ? .infinity : sheetHeightWithOffsset)
                    .gesture(
                        DragGesture(minimumDistance: 0, coordinateSpace: .global)
                            .onChanged { value in
                                if isInFullTransition {
                                    return
                                }
                                print(value.translation)
                                if pageState == .normal {
                                    print("velocity: \(value.velocity.height)")
                                    print("translation: \(value.translation.height)")
                                    if sheetHeightTraslation == 0, -value.velocity.height > 500 || -value.translation.height > 50 {
                                        toggleFullScreen(true)
                                    } else {
                                        sheetHeightTraslation = -value.translation.height
                                    }
                                }
                            }
                            .onEnded { value in
                                if isInFullTransition {
                                    return
                                }
                                if value.translation.height < 0 {
                                    if !isFullScreen {
                                        toggleFullScreen(true)
                                    }
                                } else {
                                    if isFullScreen {
                                        if offset <= 0 {
                                            toggleFullScreen(false)
                                        }
                                    } else {
                                        dismiss()
                                    }
                                }
                            },
                        including: isFullScreen ? .subviews : .all
                    )
                }
                
                .offset(y: isViewVisible ? 0 : UIScreen.main.bounds.height)
            }
            topBookCover
#if DEBUG
            if !isFullScreen {
                VStack {
                    Toggle(isOn: FindSimilarBooksViewModel.$useMockData) {
                        Text("使用本地测试数据")
                            .foregroundColor(.white)
                    }
                    .padding(.horizontal)
                    .padding(.top)
                    HStack {
                        Button("重置手势引导") {
                            LongPressGuideView.reset()
                        }
                        .foregroundColor(.white)
                        Spacer()
                        Text("今日已提示：\(LongPressGuideView.showCount)次")
                            .foregroundColor(.white)
                    }
                    .padding(.horizontal)
                    .padding(.top)
                }
                .padding(.top, UIWindow.key?.safeAreaInsets.top)
            }
#endif
        }
        .ignoresSafeArea()
        .onAppear {
            if isFirstAppear {
                if FindSimilarBooksView.isColdBoot {
                    FindSimilarBooksView.isColdBoot = false
                    DispatchQueue.main.async {
                        startTransition()
                    }
                } else {
                    startTransition()
                }
            }
        }
    }
    
    @State private var isFirstAppear = true
    
    private static var isColdBoot = true
    
    let viewModel = FindSimilarBooksViewModel()
    
    func fetchRecommendsList() {
        Task {
            errorHint = nil
            do {
                let books = try await viewModel.findSimilarBooks(spuCode)
                if books.isEmpty {
                    withAnimation {
                        pageState = .empty
                    }
                } else {
                    withAnimation {
                        pageState = .loadingTransition
                        loadingHint = "以下是为你找到的相似图书"
                    }
                    
                    withAnimation(.default.delay(0.3)) {
                        pageState = .dataTransition
                        self.books = books
                        let rows = books.chunked(into: 3)
                        self.rows = rows
                    }
                    
                    withAnimation(.default.delay(0.6)) {
                        pageState = .normal
                    }
                }
            } catch {
                print(error)
                
                withAnimation {
                    errorHint = "出了一点小问题，请稍后再试"
                    pageState = .empty
                }
            }
        }
    }
    
    @State var books = [SimilarBook]()
    
    @State var rows = [[SimilarBook]]()
    
    @State var coverScale = 1.0
    
    @State var showCoverOverlay = false
    
    func startTransition() {
        isFirstAppear = false
        
        sourceView?.isHidden = true
        for sourceView in sourceViews {
            sourceView.isHidden = true
        }
        
        withAnimation(.easeIn(duration: 0.15)) {
            showCoverOverlay = true
            coverScale = 0.80
        }
        
        withAnimation(.easeOut(duration: 0.15).delay(0.15)) {
            showCoverOverlay = false
            coverScale = 1.0
        }
        
        DispatchQueue.main.asyncAfter(deadline: .now() + 0.3) {
            sourceView?.isHidden = false
            for sourceView in sourceViews {
                sourceView.isHidden = false
            }
        }
        
        withAnimation(.easeInOut(duration: 0.3).delay(0.3)) {
            isViewVisible = true
            isTransition = false
        }
        
        fetchRecommendsList()
    }
    
    @State var isInFullTransition = false
    
    private func toggleFullScreen(_ fullScreen: Bool? = nil) {
        guard pageState == .normal else {
            return
        }
        isInFullTransition = true
        withAnimation {
            if let fullScreen = fullScreen {
                isFullScreen = fullScreen
            } else {
                isFullScreen.toggle()
            }
            sheetHeightTraslation = 0
            DispatchQueue.main.asyncAfter(deadline: .now() + 0.3) {
                withAnimation {
                    fontSize = isFullScreen ? 12 : 14
                    DispatchQueue.main.asyncAfter(deadline: .now() + 0.3) {
                        withAnimation {
                            fontWeight = isFullScreen ? .regular : .medium
                        }
                        DispatchQueue.main.asyncAfter(deadline: .now() + 0.3) {
                            isInFullTransition = false
                        }
                    }
                }
            }
        }
    }
    
    private func dismiss() {
        withAnimation {
            isFullScreen = false
            isViewVisible = false
            isTransition = true
            sheetHeightTraslation = 0
            DispatchQueue.main.asyncAfter(deadline: .now() + 0.3) {
                dismissHandler?()
            }
        }
    }
    
    private var safeAreaPadding: some View {
        Spacer(minLength: isFullScreen ? UIApplication.shared.windows.first?.safeAreaInsets.top : 0)
    }
    
    /// 背景遮罩，iOS15以上使用系统material效果。
    @ViewBuilder
    private var backgroundView: some View {
        if isViewVisible {
            Color.black.opacity(0.5)
                .materialBackground()
                .ignoresSafeArea()
                .onTapGesture {
                    dismiss()
                }
        } else {
            EmptyView()
        }
    }
    
    /// 顶部突出的书籍封面
    private var topBookCover: some View {
        Rectangle()
            .foregroundColor(.clear)
            .frame(width: bookCoverSize.width, height: bookCoverSize.height)
            .background(
                ZStack {
                    KFImage(coverURL)
                        .placeholder { _ in
                            if let placeholder = self.placeholder {
                                Image(uiImage: placeholder)
                                    .resizable()
                                    .aspectRatio(contentMode: .fill)
                                    .clipped()
                            } else {
                                Image("store_goods_pld")
                                    .resizable()
                                    .aspectRatio(contentMode: .fill)
                                    .clipped()
                            }
                        }
                        .loadDiskFileSynchronously()
                        .setProcessor(ResizingCoverImageProcessor(referenceSize: CGSize(width: bookSize.width, height: bookSize.height)))
                        .resizable()
                        .aspectRatio(contentMode: .fill)
                        .frame(width: bookCoverSize.width, height: bookCoverSize.height)
                        .clipped()
                        .background(Color.white)
                    Color.black.opacity(showCoverOverlay ? 0.2 : 0)
                }
            )
            .shadow(color: .black.opacity(0.35), radius: 2.5, x: 3, y: 3)
            .position(x: bookCoverOffsetX, y: bookCoverOffsetY)
            .matchedGeometryEffect(id: "sourceBook", in: animation)
            .onTapGesture {
#if DEBUG
                if !isViewVisible {
                    startTransition()
                }
#endif
                openGoodsDetail(spuCode)
            }
            .offset(y: -sheetHeightWithOffsset + sheetHeight)
    }
    
    var bookCoverSize: CGSize {
        if isTransition {
            return .init(
                width: sourceRect.size.width * coverScale, height: sourceRect.size.height * coverScale
            )
        }
        if isFullScreen {
            return .init(width: 32, height: 48)
        }
        return .init(width: bookSize.width, height: bookSize.height)
    }
    
    var bookCoverOffsetX: CGFloat {
        if isTransition {
            return sourceRect.center.x
        }
        if isFullScreen {
            return 16
        }
        return UIScreen.main.bounds.size.width * 0.5
    }
    
    var bookCoverOffsetY: CGFloat {
        if isTransition {
            return sourceRect.center.y
        }
        if isFullScreen {
            return 0 + 24
        }
        return UIScreen.main.bounds.size.height - sheetHeight - bookSize.height * 0.5 + 64
    }
    
    /// 全屏状态下的顶部导航栏
    private var topView: some View {
        HStack(alignment: .top, spacing: SpacingMacro.spacing_xs) {
            if isFullScreen {
                Rectangle()
                    .foregroundColor(.clear)
                    .frame(width: 32, height: 48)
                    .background(
                        Image("store_goods_pld")
                            .resizable()
                            .aspectRatio(contentMode: .fill)
                            .clipped()
                    )
                    .shadow(color: .black.opacity(0.35), radius: 2.5, x: 3, y: 3)
                    .hidden()
                    .matchedGeometryEffect(id: "sourceBook", in: animation)
            }
            VStack(alignment: .leading, spacing: SpacingMacro.spacing_xxxs) {
                Text(name)
                    .font(
                        Font(UIFont.sBold14)
                    )
                    .multilineTextAlignment(.center)
                    .foregroundColor(Color(.color_text_icon_black_1))
                Text("以下是为你找到的相似图书")
                    .font(.system(size: 12, weight: .regular))
                    .multilineTextAlignment(.center)
                    .foregroundColor(Color(.color_text_icon_black_3))
                    .frame(height: 20)
                    .frame(maxWidth: .infinity, alignment: .leading)
            }
            .offset(
                x: isFullScreen ? 0 : 32 + SpacingMacro.spacing_xs,
                y: isFullScreen ? 0 : -100
            )
            .padding(0)
            Spacer()
            Button {
                dismiss()
            } label: {
                Image(systemName: "xmark")
                    .foregroundColor(.black)
            }
            .frame(height: 44)
        }
        .padding(.top, isFullScreen ? SpacingMacro.spacing_xs : 0)
        .padding(.bottom, isFullScreen ? SpacingMacro.spacing_xs : 0)
        .padding(.horizontal, SpacingMacro.spacing_xl)
        .frame(height: isFullScreen ? 64 : 44)
        .frame(maxWidth: .infinity)
        .materialBackground(
            on: isFullScreen && offset > 30
        )
    }
    
    var hintTextOffsetY: CGFloat {
        if pageState == .dataTransition {
            return 136
        }
        if isFullScreen {
            return -50
        }
        return 0
    }
    
    private var hintText: some View {
        Text("以下是为你找到的相似图书")
            .font(.system(size: 14, weight: .medium))
            .multilineTextAlignment(.center)
            .foregroundColor(.black)
            .frame(height: 20)
            .frame(maxWidth: .infinity, alignment: .center)
            .padding(.top, SpacingMacro.spacing_xl + 20)
            .padding(.bottom, SpacingMacro.spacing_m)
            .offset(y: hintTextOffsetY)
            .opacity(isFullScreen ? 0 : 1.0)
    }
    
    private var containerTopPaddingView: some View {
        HStack {}
            .frame(height: isFullScreen || sheetHeightTraslation > 0 ? 0 : 86)
            .frame(maxWidth: .infinity)
            .onTapGesture {
                withAnimation {
                    dismiss()
                }
            }
    }
    
    private var bookListContent: some View {
        VStack {
            ForEach(rows.indices, id: \.self) { index in
                bookRow(rows[index], rowIndex: index)
                    .padding(.bottom, SpacingMacro.spacing_m)
            }
            if books.count < 6 {
                Color.clear
                    .frame(height: SpacingMacro.spacing_xl + SpacingMacro.spacing_m)
                Text("未找到更多相似图书，先看看别的吧～")
                    .font(Font.custom("Inter", size: 12))
                    .foregroundColor(Color(.color_text_icon_black_5))
                    .opacity(pageState == .normal ? 1.0 : 0.0)
            }
            Spacer(minLength: 57)
        }
        .padding(
            .top,
            isFullScreen ? 64 + SpacingMacro.spacing_xl : 64 + SpacingMacro.spacing_xl + 20 + SpacingMacro.spacing_m
        )
        .padding(.horizontal, SpacingMacro.spacing_xl)
        .background(
            GeometryReader {
                Color.clear.preference(
                    key: ViewOffsetKey.self,
                    value: -$0.frame(in: .named("scroll")).origin.y
                )
            }
        )
        .frame(maxWidth: .infinity)
        .onPreferenceChange(ViewOffsetKey.self) {
            offset = $0
            if isInFullTransition {
                return
            }
            if isFullScreen && offset < 0 && coordinator.context.isDragging {
                toggleFullScreen(false)
            }
        }
    }
    
    class ScrollCoordinator: NSObject, ObservableObject, UIScrollViewDelegate {
        struct ScrollContext {
            var isScrolling = false
            var offset = CGPoint.zero
            var isDragging: Bool
        }
        
        @Published var context = ScrollContext(isDragging: false)
        
        func scrollViewWillBeginDragging(_ scrollView: UIScrollView) {
            context.isDragging = true
        }
        
        func scrollViewDidEndDragging(_ scrollView: UIScrollView, willDecelerate decelerate: Bool) {
            context.isDragging = false
        }
    }
    
    @State var coordinator: ScrollCoordinator = .init()
    
    @ViewBuilder
    private var bookList: some View {
        if #available(iOS 16.0, *) {
            ScrollView(.vertical, showsIndicators: false) {
                bookListContent
            }
            .contentShape(Rectangle())
            .coordinateSpace(name: "scroll")
            .scrollDisabled(!isFullScreen)
            .introspect(.scrollView, on: .iOS(.v16, .v17, .v18)) { scrollView in
                scrollView.delegate = coordinator
            }
        } else {
            ScrollView(isFullScreen ? .vertical : [], showsIndicators: false) {
                if !isFullScreen {
                    Color.clear
                        .frame(height: 0)
                }
                bookListContent
            }
            .contentShape(Rectangle())
            .introspect(.scrollView, on: .iOS(.v14, .v15)) { scrollView in
                scrollView.delegate = coordinator
            }
            .coordinateSpace(name: "scroll")
        }
    }
    
    @ViewBuilder
    private var bookListContainer: some View {
        ZStack(alignment: .top) {
            bookList
            Color.white
                .frame(height: isFullScreen ? 0 : 64 + SpacingMacro.spacing_xl + 20 + SpacingMacro.spacing_m)
        }
    }
    
    @State private var loadingHint = "正在为你查找相似图书"
    
    private var container: some View {
        ZStack(alignment: .top) {
            switch pageState {
            case .loading, .loadingTransition:
                loadingView
            case .dataTransition, .normal:
                bookListContainer
            case .empty:
                emptyView
            }
            VStack(spacing: 0) {
                topView
                if pageState == .normal || pageState == .dataTransition {
                    hintText
                }
            }
        }
    }
    
    private var loadingView: some View {
        VStack {
            Color.clear
                .frame(height: 120)
            VStack(alignment: .center, spacing: 8) {
                LottieView(
                    animation: LottieAnimationView.getBaseLibLottieAnimation(imgNmae: "sif_loading_1")
                )
                .looping()
                .frame(width: 64, height: 64)
                .opacity(pageState == .loading ? 1.0 : 0.0)
                Text(loadingHint)
                    .font(
                        Font.system(
                            size: 14,
                            weight: pageState == .loading ? .regular : .medium
                        )
                    )
                    .multilineTextAlignment(.center)
                    .frame(height: 20)
                    .foregroundColor(pageState == .loading ? Color(.color_text_icon_black_3) : Color.black)
                    .id("loadingHint" + loadingHint)
            }
            .padding(0)
            .frame(height: 140, alignment: .center)
            Spacer()
        }
    }
    
    @State private var errorHint: String?
    
    private var emptyView: some View {
        VStack {
            Color.clear
                .frame(height: 120)
            VStack(alignment: .center, spacing: 8) {
                Image("book_placeholder")
                    .resizable()
                    .scaledToFill()
                    .frame(width: 130)
                Text(errorHint ?? "没有找到相似图书，先看看别的吧～")
                    .font(Font.custom("PingFang SC", size: 14))
                    .foregroundColor(Color(.color_text_icon_black_3))
            }
            .padding(0)
            .frame(height: 130, alignment: .center)
            Spacer()
        }
    }
    
    func bookRow(_ books: [SimilarBook], rowIndex: Int = 0) -> some View {
        HStack(spacing: 0) {
            if books.count == 1 {
                similarBook(books[0], index: rowIndex * 3 + 0)
                    .offset(y: pageState == .normal ? 0 : 30)
                Spacer()
            } else if books.count == 2 {
                similarBook(books[0], index: rowIndex * 3 + 0)
                    .offset(y: pageState == .normal ? 0 : 30)
                Spacer()
                similarBook(books[1], index: rowIndex * 3 + 1)
                    .offset(y: pageState == .normal ? 0 : 60)
                Spacer()
                similarBook(.mock)
                    .hidden()
            } else if books.count == 3 {
                similarBook(books[0], index: rowIndex * 3)
                    .offset(y: pageState == .normal ? 0 : 30)
                Spacer()
                similarBook(books[1], index: rowIndex * 3 + 1)
                    .offset(y: pageState == .normal ? 0 : 60)
                Spacer()
                similarBook(books[2], index: rowIndex * 3 + 2)
                    .offset(y: pageState == .normal ? 0 : 90)
            }
        }
        .offset(y: pageState == .dataTransition ? 106 : 0)
    }
    
    var bookSize: CGSize = {
        let width = UIScreen.main.bounds.width * 100 / 390
        let height = width * 150 / 100
        return CGSize(width: width, height: height)
    }()
    
    func similarBook(_ book: SimilarBook, index: Int = 0) -> some View {
        VStack(alignment: .leading, spacing: 0) {
            Rectangle()
                .foregroundColor(.clear)
                .frame(width: bookSize.width, height: bookSize.height)
                .background(
                    KFImage(book.coverURL)
                        .placeholder { _ in
                            Image("store_goods_pld")
                                .resizable()
                                .aspectRatio(contentMode: .fill)
                                .clipped()
                        }
                        .setProcessor(
                            ResizingCoverImageProcessor(referenceSize: bookSize)
                        )
                        .loadDiskFileSynchronously()
                        .resizable()
                        .aspectRatio(contentMode: .fill)
                        .frame(width: bookSize.width, height: bookSize.height)
                        .clipped()
                )
                .shadow(color: .black.opacity(0.35), radius: 2.5, x: 3, y: 3)
                .padding(.bottom, SpacingMacro.spacing_xs)
            Text(book.name)
                .font(
                    Font(UIFont.sBold14)
                )
                .lineLimit(1)
                .foregroundColor(Color(.color_text_icon_black_1))
                .frame(maxWidth: .infinity, alignment: .topLeading)
            Text(book.recommendedReasonDesc)
                .font(Font.system(size: 10))
                .lineLimit(1)
                .foregroundColor(Color(.color_text_icon_brand_tertiary))
                .frame(width: bookSize.width, alignment: .topLeading)
        }
        .padding(0)
        .frame(width: bookSize.width, alignment: .topLeading)
        .opacity(pageState == .normal ? 1.0 : 0)
        .onTapGesture {
            /// 埋点
            Tracker.track(event: QBuryPoint.GoodsSimilarityPopupGoodsCardClick, properties: ["GoodsSpuCode": book.spuCode, "GoodsSpuName": book.name, "DisplaySortNo": index])
            openGoodsDetail(book.spuCode)
        }
    }
    
    func openGoodsDetail(_ spuCode: String) {
        let model = GoodsLinkModel(spuType: 1, spuCode: spuCode, sourcePage: "find_similar")
        QLink.linkGoodsVC(from: model)
    }
}

struct AnimatableSystemFontModifier: ViewModifier, Animatable {
    var size: Double
    var weight: Font.Weight
    
    var animatableData: Double {
        get { size }
        set { size = newValue }
    }
    
    func body(content: Content) -> some View {
        content
            .font(.system(size: size, weight: weight))
    }
}

public struct ResizingCoverImageProcessor: ImageProcessor {
    public let identifier: String
    
    public let referenceSize: CGSize
    
    public init(referenceSize: CGSize) {
        self.referenceSize = referenceSize
        self.identifier = "com.sisyphe.app.ResizingCoverImageProcessor(\(referenceSize))"
    }
    
    public func process(item: ImageProcessItem, options: KingfisherParsedOptionsInfo)
    -> KFCrossPlatformImage?
    {
        switch item {
        case .image(let image):
            guard image.size.width >= image.size.height else {
                return image
            }
            /// draw image on white background, keeping aspect ratio
            let size = referenceSize
            let rect = CGRect(origin: .zero, size: size)
            let renderer = UIGraphicsImageRenderer(size: size)
            let resizedImage = renderer.image { context in
                UIColor.white.setFill()
                context.fill(rect)
                let targetRect = CGRect(
                    center: CGPoint(x: size.width / 2, y: size.height / 2),
                    size: .init(width: size.width, height: size.width * image.size.height / image.size.width)
                )
                image.draw(in: targetRect)
            }
            return resizedImage
        case .data:
            return (DefaultImageProcessor.default |> self).process(item: item, options: options)
        }
    }
}

extension View {
    func animatableFont(size: Double, weight: Font.Weight) -> some View {
        modifier(AnimatableSystemFontModifier(size: size, weight: weight))
    }
}

struct ViewOffsetKey: PreferenceKey {
    typealias Value = CGFloat
    static var defaultValue = CGFloat.zero
    static func reduce(value: inout Value, nextValue: () -> Value) {
        value += nextValue()
    }
}

extension Array {
    func chunked(into size: Int) -> [[Element]] {
        return stride(from: 0, to: count, by: size).map {
            Array(self[$0 ..< Swift.min($0 + size, count)])
        }
    }
}

#Preview("Normal") {
    ZStack {
        Image("winwill-introduce-4")
        FindSimilarBooksView(
            name: SimilarBook.mock.name,
            coverURL: SimilarBook.mock.coverURL
        )
    }
    .background(Color.black)
}
