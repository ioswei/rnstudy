import UIKit
import SiSYPHEUIKit
import let SiSYPHEBase.QWidthScreen

// 定义卡片动画视图的状态枚举
enum CardAnimationViewState: Int {
    case `default` = 0
    case next
    case last
}

protocol CardStackAnimationViewDataSource: AnyObject {
    
    /// 一共有几个卡片数量
    /// - Parameter cardStackView: view
    /// - Returns: 卡片数量
    func numberOfCards(in cardStackView: CardStackAnimationView) -> Int
    
    /// 获取指定索引的卡片
    /// - Parameters:
    ///   - cardStackView: view
    ///   - index: 索引
    /// - Returns: 获取指定索引的卡片
    func cardStackView(_ cardStackView: CardStackAnimationView, cardForIndex index: Int) -> UIView
}

protocol CardStackAnimationViewDelegate: AnyObject {
    
    /// 选择某个卡片
    /// - Parameters:
    ///   - cardStackView: view
    ///   - cardView: 选择的卡片
    ///   - index: 选择的索引
    func cardStackView(_ cardStackView: CardStackAnimationView, _ cardView: UIView, didSelectCardAt index: Int)
    
    /// 卡片已经跳转到下一个
    /// - Parameters:
    ///   - cardStackView: view
    ///   - index: 跳到的索引
    func cardStackView(_ cardStackView: CardStackAnimationView, didToNextCard index: Int)

    /// 卡片已经跳转到上一个
    /// - Parameters:
    ///   - cardStackView: view
    ///   - index: 跳到的索引
    func cardStackView(_ cardStackView: CardStackAnimationView, didToLastCard index: Int)
    
    /// 卡片滑动到最后一张
    func cardStackViewSlideTheLastOne(_ cardStackView: CardStackAnimationView)
    
}

class CardStackAnimationView: UIView {
    
    weak var dataSource: CardStackAnimationViewDataSource?
    
    weak var delegate: CardStackAnimationViewDelegate?
    
    /// 辅助动画视图
    private var lastAniView: UIView?
    
    /// 是否在滑动
    private var isPaning: Bool = false
    
    /// 滑动方向
    private var panState: CardAnimationViewState = .default
    
    private var newModelCount: Int = 0
    
    /// Tag初始值
    let originalValueTag: Int = 1000
    
    /// 当前显示的第几个
    private(set) var currentIndex: Int?
    
    /// 显示的最大数量
    private var showMax: Int = 4
    
    /// alpha 透明度变化系数
    private var alphaCoefficient: CGFloat = 0.1
    
    /// scale  变化系数
    private var scaleCoefficient: CGFloat = 0.05
    
    /// 最后一个Y的偏移量
    private var lastYOffset: CGFloat = 20.sfit
    
    /// 卡片大小
    public var cardsSize: CGSize = CGSize(width: 324.sfit, height: 519.sfit)
    
    /// 平移手势 可拖动范围的扩大范围
    public var cardAnimationExpandedScope: CGFloat = SpacingMacro.spacing_m * 2.0
    
    /// 平移手势 可拖动范围 尽量为卡片宽度
    public var cardAnimationTranslateX:  CGFloat = 324.sfit
    
    /// 平移手势 往下移动范围
    public var cardAnimationTranslateY: CGFloat = 20.sfit
    
    /// 平移手势 旋转控制范围（按照手势平移距离） 尽量为卡片宽度
    public var cardAnimationRotationX: CGFloat = 324.sfit
    
    /// 可旋转角度 15°
    public var cardAnimationAngel: CGFloat = CGFloat(Double.pi / 12.0)
    
    /// 初始卡片距离顶部的间距
    public var cardStackOriginY: CGFloat = 44.sfit
    
    /// 卡片顶部之间的间距
    public var cardStackTopMargin: CGFloat = 12.sfit
    
    private var progress: CGFloat = 0.0
    
    // 初始化方法
    override init(frame: CGRect) {
        super.init(frame: frame)
        addPanGesture()
    }
    
    required init?(coder: NSCoder) {
        super.init(coder: coder)
        addPanGesture()
    }
    
    // MARK: - gestureRecognizer
    
    // 添加拖拽手势
    private func addPanGesture() {
        let panGesture = UIPanGestureRecognizer(target: self, action: #selector(handlePan(_:)))
        panGesture.delegate = self
        self.addGestureRecognizer(panGesture)
    }
    
    // 在卡片添加手势：
    private func addTapGesture(to card: UIView, index: Int) {
        let tap = UITapGestureRecognizer(target: self, action: #selector(handleCardTap(_:)))
        tap.cancelsTouchesInView = false
        tap.delegate = self
        card.addGestureRecognizer(tap)
        card.tag = self.originalValueTag + index // 保持 tag 与索引一致
    }
    
    @objc private func handleCardTap(_ tap: UITapGestureRecognizer) {
        guard let card = tap.view, let index = card.cardIndex else { return }
        // 获取触摸位置
        let location = tap.location(in: card)
        for subview in card.subviews {
            if subview is UIButton, subview.point(inside: location, with: nil) {
                return // 触摸在按钮上，不处理卡片点击
            }
        }
        delegate?.cardStackView(self, card, didSelectCardAt: index)
    }
    
    // 平移手势响应事件
    @objc private func handlePan(_ pan: UIPanGestureRecognizer) {
        let point = pan.translation(in: self)
        let velocity = pan.velocity(in: pan.view)
        switch pan.state {
        case .began:
            panGestureBeginWithPoint(point)
            debugPrint("[test] Began Point.x \(point.x)")
        case .changed:
            panGestureMoveWithPoint(point, pan)
            debugPrint("[test] Changed Point.x \(point.x)")
        case .ended:
            panGestureEndWithPoint(point, velocity)
            self.subviews.forEach { view in
                view.isUserInteractionEnabled = true
            }
            debugPrint("[test] Ended Point.x \(point.x)")
        case .cancelled:
            panGestureEndWithPoint(point, velocity)
            self.subviews.forEach { view in
                view.isUserInteractionEnabled = true
            }
            debugPrint("[test] Ended Point.x \(point.x)")
        default:
            break
        }
    }
    
    // 手势开始处理
    private func panGestureBeginWithPoint(_ point: CGPoint) {
        //        isPaning = true
        //        if point.x > 0 {
        //            panState = .last
        //            // 滑出上一个卡片
        //            guard let dataSource = dataSource, let currentIndex = currentIndex, currentIndex > 0  else { return }
        //            let newView = dataSource.cardStackView(self, cardForIndex: currentIndex - 1)
        //            newView.alpha = 0
        //            newView.tag = 1000 + currentIndex - 1
        //            self.addSubview(newView)
        //            lastAniView = newView
        //            newView.frame = CGRect(x: 0, y: self.cardStackOriginY, width: self.cardsSize.width, height: self.cardsSize.height)
        //        } else {
        //            panState = .next
        //        }
    }
    
    // 滑动中手势处理
    private func panGestureMoveWithPoint(_ point: CGPoint, _ pan: UIPanGestureRecognizer) {
        guard let dataSource = dataSource, let currentIndex = currentIndex else { return }
        let translation = pan.translation(in: self)
        if isPaning == false && self.panState == .default {
            isPaning = true
            // 第一次进入 changed，根据滑动方向判断是左滑还是右滑
            if translation.x < 0 {
                panState = .next  // 左滑
            } else if translation.x > 0 {
                panState = .last  // 右滑
                if currentIndex > 0  {
                    // 滑出上一个卡片
                    let newView = dataSource.cardStackView(self, cardForIndex: currentIndex - 1)
                    // 第一张不需要改变透明度
                    // 设置锚点为顶部中心
                    newView.layer.anchorPoint = CGPoint(x: 0.5, y: 0)
                    // 由于修改了锚点，需要调整位置以保持视觉上的位置不变
                    let originalCenter = newView.center
                    newView.layer.position = originalCenter
                    addTapGesture(to: newView, index: currentIndex - 1)
                    self.addSubview(newView)
                    lastAniView = newView
                    newView.frame = CGRect(x: 0, y: self.cardStackOriginY, width: self.cardsSize.width, height: self.cardsSize.height)
                }
            }
            self.subviews.forEach { view in
                view.isUserInteractionEnabled = false
            }
        }
        
        if panState == .next {
            if currentIndex > dataSource.numberOfCards(in: self) - 1  || currentIndex == dataSource.numberOfCards(in: self) - 1 {
                self.delegate?.cardStackViewSlideTheLastOne(self)
                return
            }
            if point.x > 0 {
                return
            }
            let progress = min(abs(point.x) / self.cardAnimationTranslateX, 1)
            let progressX = min(abs(point.x) / (self.cardAnimationTranslateX + self.cardAnimationExpandedScope), 1)
            debugPrint("[test] Changed progress X \(progressX) Changed progress \(progress) Changed rotationProgress \(progress)")
            self.progress = progress
            self.updateCardsForNext(progressX: progressX,
                                    progress: progress)
        } else if panState == .last {
            if point.x < 0 || currentIndex == 0 {
                return
            }
            
            let progress = max(1 - abs(point.x) / self.cardAnimationTranslateX, 0)
            let x = self.cardAnimationTranslateX + self.cardAnimationExpandedScope
            let progressX = max(1 - abs(point.x) / x, 0)
            let rotationProgress = max(1 - abs(point.x) / x, 0)
            debugPrint("[test] Changed progress X \(progressX) Changed progress \(progress) Changed rotationProgress \(rotationProgress)")
            
            // 第一张不需要改变透明度 lastAniView处理
            var transform = CGAffineTransform.identity
            // 平移
            transform = transform.translatedBy(
                x: -x * progressX,
                y: self.cardAnimationTranslateY * progress
            )
            let maxAngle = self.cardAnimationAngel  // 最大旋转角度为 15°
            let rotationAngle = maxAngle * rotationProgress
            transform = transform.rotated(by: rotationAngle)
            // 应用变换
            lastAniView?.transform = transform
            self.progress = progress
            self.updateCardsForLast(progress: progress)
        }
    }
    
    // 滑动结束处理
    private func panGestureEndWithPoint(_ point: CGPoint, _ velocity: CGPoint) {
        // 例如：获取水平方向速度
        let velocityX = velocity.x
        if panState == .next {
            if point.x <= -self.cardAnimationTranslateX * 0.5 || abs(velocityX) > 500 {
                switchAnimation()
            } else {
                cancelPan()
            }
        } else if panState == .last {
            if point.x - self.cardAnimationExpandedScope >= self.cardAnimationTranslateX * 0.5  || abs(velocityX) > 500 {
                switchAnimation()
            } else {
                cancelPan()
            }
        }
        
        isPaning = false
        panState = .default
    }
    
    // 切换动画
    private func switchAnimation() {
        guard let dataSource = dataSource, let currentIndex = currentIndex else { return }
        if panState == .next {
            if currentIndex > dataSource.numberOfCards(in: self) - 1  || currentIndex == dataSource.numberOfCards(in: self) - 1 {
                return
            }
            UIView.animate(withDuration: 0.3) {
                self.updateCardsForNext(progressX: 1,
                                        progress: 1,
                                        end: true)
            } completion: { [weak self] _ in
                guard let self = self else { return }
                let mianViewTag = self.originalValueTag + currentIndex
                let mainAniView = viewWithTag(mianViewTag)
                mainAniView?.removeFromSuperview()
                
                self.subviews.forEach { view in
                    view.transform = CGAffineTransform.identity
                }
                
                if let maxTag = self.subviews.map({ $0.tag }).max() {
                    let lastIndex = maxTag - self.originalValueTag
                    if lastIndex + 1 < dataSource.numberOfCards(in: self) {
                        let newView = dataSource.cardStackView(self, cardForIndex: currentIndex + subviews.count + 1)
                        // 设置锚点为顶部中心
                        newView.layer.anchorPoint = CGPoint(x: 0.5, y: 0)
                        // 由于修改了锚点，需要调整位置以保持视觉上的位置不变
                        let originalCenter = newView.center
                        newView.layer.position = originalCenter
                        addTapGesture(to: newView, index: currentIndex + subviews.count + 1)
                        self.insertSubview(newView, at: 0)
                    }
                }
                
                let newCurrentIndex = currentIndex + 1
                self.subviews.forEach { view in
                    let index = (view.cardIndex ?? 0) - newCurrentIndex
                    var coefficient = CGFloat(index)
                    
                    view.alpha = 1 - (CGFloat(index) * self.alphaCoefficient)
                    if index == self.showMax - 1 {
                        coefficient = coefficient - 1
                        view.frame = CGRect(x: 0, y: self.cardStackOriginY - self.cardStackTopMargin * coefficient, width: self.cardsSize.width, height: self.cardsSize.height)
                        let scale = 1 - (coefficient * self.scaleCoefficient)
                        let scaleTransform = CGAffineTransform(scaleX: scale, y: scale)
                        let translate = CGAffineTransform(translationX: 0, y: self.lastYOffset)
                        view.transform = scaleTransform.concatenating(translate)
                    } else {
                        view.frame = CGRect(x: 0, y: self.cardStackOriginY - self.cardStackTopMargin * coefficient, width: self.cardsSize.width, height: self.cardsSize.height)
                        view.transform = CGAffineTransform(scaleX: 1 - (coefficient * self.scaleCoefficient), y: 1 - (coefficient * self.scaleCoefficient))
                    }
                    // 设置锚点为顶部中心
                    view.layer.anchorPoint = CGPoint(x: 0.5, y: 0)
                    // 由于修改了锚点，需要调整位置以保持视觉上的位置不变
                    let originalCenter = view.center
                    view.layer.position = originalCenter
                }
                self.currentIndex = newCurrentIndex
                debugPrint("目前索引\(String(describing: self.currentIndex))")
                self.delegate?.cardStackView(self, didToNextCard: newCurrentIndex)
                self.panState = .default
            }
        } else if panState == .last {
            if currentIndex == 0 {
                return
            }
            UIView.animate(withDuration: 0.3) { [self] in
                self.lastAniView?.transform = CGAffineTransform.identity
                self.lastAniView?.alpha = 1
                self.updateCardsForLast(progress: 0)
            } completion: { [weak self] _ in
                guard let self = self else { return }
                //remove
                if let lastTagView = subviews.min(by: { $0.tag > $1.tag }), currentIndex <= dataSource.numberOfCards(in: self) - showMax {
                    lastTagView.removeFromSuperview()
                }
                self.subviews.forEach { view in
                    view.transform = CGAffineTransform.identity
                }
                
                let newCurrentIndex = currentIndex - 1
                self.subviews.forEach { view in
                    if view != self.lastAniView {
                        let index = (view.cardIndex ?? 0) - newCurrentIndex
                        var coefficient = CGFloat(index)
                        if index == self.showMax - 1 {
                            // 倒数第一个往下移动
                            coefficient = coefficient - 1
                            view.frame = CGRect(x: 0, y: self.cardStackOriginY - self.cardStackTopMargin * coefficient, width: self.cardsSize.width, height: self.cardsSize.height)
                            let scale = 1 - (coefficient * self.scaleCoefficient)
                            let scaleTransform = CGAffineTransform(scaleX: scale, y: scale)
                            let translate = CGAffineTransform(translationX: 0, y: self.lastYOffset)
                            view.transform = scaleTransform.concatenating(translate)
                        } else {
                            view.frame = CGRect(x: 0, y: self.cardStackOriginY - self.cardStackTopMargin * coefficient, width: self.cardsSize.width, height: self.cardsSize.height)
                            view.transform = CGAffineTransform(scaleX: 1 - (coefficient * self.scaleCoefficient), y: 1 - (coefficient * self.scaleCoefficient))
                        }
                        // 设置锚点为顶部中心
                        view.layer.anchorPoint = CGPoint(x: 0.5, y: 0)
                        // 由于修改了锚点，需要调整位置以保持视觉上的位置不变
                        let originalCenter = view.center
                        view.layer.position = originalCenter
                        view.alpha = 1 - (CGFloat(index) * self.alphaCoefficient)
                    }
                }
                self.currentIndex = newCurrentIndex
                debugPrint("目前索引\(String(describing: self.currentIndex))")
                self.delegate?.cardStackView(self, didToLastCard: newCurrentIndex)
                self.panState = .default
            }
        }
    }
    
    // 取消滑动处理
    private func cancelPan() {
        guard let dataSource = dataSource, let currentIndex = currentIndex else { return }
        if panState == .next {
            if currentIndex > dataSource.numberOfCards(in: self) - 1  || currentIndex == dataSource.numberOfCards(in: self) - 1 {
                return
            }
            UIView.animate(withDuration: 0.3) {
                self.subviews.forEach { view in
                    let index = (view.cardIndex ?? 0) - currentIndex
                    var coefficient = CGFloat(index)
                    if index == self.showMax - 1 {
                        coefficient = coefficient - 1.0
                        let scale = 1 - (coefficient * self.scaleCoefficient)
                        let scaleTransform = CGAffineTransform(scaleX: scale, y: scale)
                        let translate = CGAffineTransform(translationX: 0, y: self.lastYOffset)
                        view.transform = scaleTransform.concatenating(translate)
                    } else {
                        view.transform = CGAffineTransform(scaleX: 1 - (coefficient * self.scaleCoefficient), y: 1 - (coefficient * self.scaleCoefficient))
                    }
                    view.alpha = 1 - (coefficient * self.alphaCoefficient)
                }
            }
        } else if panState == .last {
            if currentIndex == 0 {
                return
            }
            UIView.animate(withDuration: 0.3) {
                // 第一张不修改
                // self.lastAniView?.alpha = 0
                //                let mianViewTag = 1000 + currentIndex
                //                if let mainAniView = self.viewWithTag(mianViewTag) {
                //                    let transform = mainAniView.transform.translatedBy(x: -self.cardAnimationTranslateX, y: 0)
                //                    let rotationAngel = self.cardAnimationAngel * 1
                //                    let newTransform = transform.rotated(by: rotationAngel)
                //                    self.lastAniView?.transform = newTransform
                //                }
                var transform = CGAffineTransform.identity
                let x = self.cardAnimationTranslateX + self.cardAnimationExpandedScope
                // 平移
                transform = transform.translatedBy(
                    x: -x,
                    y: self.cardAnimationTranslateY
                )
                transform = transform.rotated(by: self.cardAnimationAngel)
                self.lastAniView?.transform = transform
                
                self.subviews.forEach { view in
                    let index = (view.cardIndex ?? 0) - currentIndex
                    if view != self.lastAniView {
                        let coefficient = CGFloat(index)
                        if index == self.showMax - 1 {
                            // 倒数第一个不处理
                        } else if index == self.showMax - 2 {
                            // 倒数第二个往上移动 宽高不需要处理
                            let scale = 1 - self.scaleCoefficient * CGFloat(index)
                            view.transform = CGAffineTransform(scaleX: scale, y: scale)
                        }  else {
                            let scale = 1 - self.scaleCoefficient * CGFloat(index)
                            view.transform = CGAffineTransform(scaleX: scale, y: scale)
                        }
                        view.alpha = 1 - (coefficient * self.alphaCoefficient)
                    }
                }
            } completion: { [weak self] _ in
                guard let self = self else { return }
                self.lastAniView?.removeFromSuperview()
                self.lastAniView = nil
                self.panState = .default
            }
        }
    }
    
    /// 往下
    /// - Parameters:
    ///   - progressX: X 平移进度
    ///   - progress: 进度
    ///   - end: 是否完成
    private func updateCardsForNext(progressX: CGFloat, progress: CGFloat, end: Bool = false) {
        guard  let currentIndex = currentIndex else { return }
        self.subviews.forEach { view in
            let index = (view.cardIndex ?? 0) - currentIndex
            if index == 0 {
                // 第一张不需要改变透明度
                var transform = CGAffineTransform.identity
                let x = self.cardAnimationTranslateX + self.cardAnimationExpandedScope
                // 平移
                transform = transform.translatedBy(
                    x: -x * progressX,
                    y: self.cardAnimationTranslateY * progress
                )
                let maxAngle = self.cardAnimationAngel  // 最大旋转角度为 15°
                let rotationAngle = maxAngle * progress
                transform = transform.rotated(by: rotationAngle)
                // 应用变换
                view.transform = transform
            } else if index == showMax - 1 {
                let scale = 1 - (CGFloat(index - 1) * scaleCoefficient)
                let scaleTransform = CGAffineTransform(scaleX: scale, y: scale)
                let translate = CGAffineTransform(translationX: 0, y: lastYOffset * ( 1 - progress))
                view.transform = scaleTransform.concatenating(translate)
                view.alpha = 1 - (CGFloat(index) * alphaCoefficient) + (alphaCoefficient * progress)
            } else {
                let coefficient = 1 - scaleCoefficient * CGFloat(index)
                let scale = coefficient + (scaleCoefficient * progress)
                let scaleTransform = CGAffineTransform(scaleX: scale, y: scale)
                let translate = CGAffineTransform(translationX: 0, y: self.cardStackTopMargin * progress)
                view.transform = scaleTransform.concatenating(translate)
                view.alpha = 1 - (CGFloat(index) * alphaCoefficient) + (alphaCoefficient * progress)
            }
        }
    }
    
    private func updateCardsForLast(progress: CGFloat) {
        guard  let currentIndex = currentIndex else { return }
        self.subviews.forEach { view in
            let index = (view.cardIndex ?? 0) - currentIndex
            if view != lastAniView {
                if index == showMax - 1 {
                    // 最后一个不需要处理
                } else if index == showMax - 2 {
                    // 倒数第二个往下移动 宽高不需要处理
                    let scale = 1 - scaleCoefficient * CGFloat(index) - (scaleCoefficient * (1 - progress))
                    let scaleTransform = CGAffineTransform(scaleX: scale, y: scale)
                    let translate = CGAffineTransform(translationX: 0, y: lastYOffset * ( 1 - progress))
                    view.transform = scaleTransform.concatenating(translate)
                }  else {
                    let scale = 1 - scaleCoefficient * CGFloat(index) - (scaleCoefficient * (1 - progress))
                    let scaleTransform = CGAffineTransform(scaleX: scale, y: scale)
                    let translate = CGAffineTransform(translationX: 0, y: -self.cardStackTopMargin * (1 - progress))
                    view.transform = scaleTransform.concatenating(translate)
                }
                view.alpha = 1 - (CGFloat(index) * alphaCoefficient) - (alphaCoefficient * (1 - progress))
            }
        }
    }
    
    // MARK: - public method
    
    /// 重置数据并且有动画
    /// - Parameter y: 起始位置 y
    /// - Parameter duration: 动画时长
    /// - Parameter completion: 动画完成回调
    public func resetDataWithAnimation(y: CGFloat, duration: CGFloat, completion: ((Bool) -> Void)? = nil)  {
        guard let dataSource = dataSource else { return }
        self.isUserInteractionEnabled = false
        self.subviews.forEach { view in
            view.removeFromSuperview()
        }
        let count = dataSource.numberOfCards(in: self)
        if count == 0 {
            currentIndex = nil
            return
        }
        let topY = 64.0.sfit
        var showY = topY - self.cardStackOriginY + y
        let allScale = (QWidthScreen - SpacingMacro.spacing_s * 2.0) / self.cardsSize.width
        let showCount = min(count, showMax)
        for index in (0 ..< showCount).reversed() {
            // 倒序
            let view = dataSource.cardStackView(self, cardForIndex: index)
            // 设置锚点为顶部中心
            view.layer.anchorPoint = CGPoint(x: 0.5, y: 0)
            var coefficient = CGFloat(index)
            if index == showMax - 1 {
                coefficient = coefficient - 1
                view.frame = CGRect(x: 0, y: self.cardStackOriginY - self.cardStackTopMargin * coefficient, width: self.cardsSize.width, height: self.cardsSize.height)
                let scale = CGAffineTransform(scaleX: allScale, y: allScale)
                let translate = CGAffineTransform(translationX: 0, y: showY - self.cardStackTopMargin)
                view.transform = scale.concatenating(translate)
            } else {
                view.frame = CGRect(x: 0, y: self.cardStackOriginY - self.cardStackTopMargin * coefficient, width: self.cardsSize.width, height: self.cardsSize.height)
                let scaleTransform = CGAffineTransform(scaleX: allScale, y: allScale)
                let translate = CGAffineTransform(translationX: 0, y: showY)
                view.transform = scaleTransform.concatenating(translate)
            }
            view.layer.shadowColor = UIColor(red: 0, green: 0, blue: 0, alpha: 0.16).cgColor
            view.layer.shadowOpacity = 1
            view.layer.shadowRadius = .radius_s
            view.layer.shadowOffset = CGSize(width: 0, height: -8)
            
            // 由于修改了锚点，需要调整位置以保持视觉上的位置不变
            let originalCenter = view.center
            view.layer.position = originalCenter
            view.isUserInteractionEnabled = false
            addTapGesture(to: view, index: index)
            if index == showCount - 1 || index == showCount - 2 {
                showY = showY + 190.sfit
            } else {
                showY = showY + 160.sfit
            }
            addSubview(view)
        }
        currentIndex = 0
        cardMoveToTop()
        /// 卡片移动到顶部
        func cardMoveToTop() {
            var toTopShowY = topY - self.cardStackOriginY
            UIView.animate(
                withDuration: 0.2,
                delay: 0,
                usingSpringWithDamping: 0.73,             // 中等弹性 阻尼系数，范围从 0.0 到 1.0。 值越小：弹性越大，振荡次数越多。 值越大：弹性越小，动画越接近线性。
                initialSpringVelocity: 0.0,             // 较高的初始速度 正值：与动画方向相同的初始速度。负值：与动画方向相反的初始速度。 值为 0.0：系统根据动画距离自动计算初始速度。
                options: [.curveEaseOut],
                animations: {
                    self.subviews.forEach { view in
                        let index = (view.cardIndex ?? 0) - (self.currentIndex ?? 0)
                        var coefficient = CGFloat(index)
                        if index == self.showMax - 1 {
                            coefficient = coefficient - 1
                            let scale = CGAffineTransform(scaleX: allScale, y: allScale)
                            let translate = CGAffineTransform(translationX: 0, y: toTopShowY - self.cardStackTopMargin)
                            view.transform = scale.concatenating(translate)
                        } else {
                            let scale = CGAffineTransform(scaleX: allScale, y: allScale)
                            let translate = CGAffineTransform(translationX: 0, y: toTopShowY - self.cardStackTopMargin)
                            view.transform = scale.concatenating(translate)
                        }
                        if index == showCount - 1 || index == showCount - 2 {
                            toTopShowY = toTopShowY + 190.sfit
                        } else {
                            toTopShowY = toTopShowY + 160.sfit
                        }
                    }
                },
                completion: { finish in
//                    guard let self = self else { return }
                    putAwayCard()
                }
            )
        }
        
        /// 收起卡片
        func putAwayCard() {
            UIView.animate(
                withDuration: duration - 0.2,
                delay: 0,
                usingSpringWithDamping: 0.8,             // 中等弹性 阻尼系数，范围从 0.0 到 1.0。 值越小：弹性越大，振荡次数越多。 值越大：弹性越小，动画越接近线性。
                initialSpringVelocity: 0.8,             // 较高的初始速度 正值：与动画方向相同的初始速度。负值：与动画方向相反的初始速度。 值为 0.0：系统根据动画距离自动计算初始速度。
                options: [.curveEaseOut],
                animations: {
                    self.subviews.forEach { view in
                        let index = (view.cardIndex ?? 0) - (self.currentIndex ?? 0)
                        var coefficient = CGFloat(index)
                        if index == self.showMax - 1 {
                            coefficient = coefficient - 1
                            let scale = 1 - (coefficient * self.scaleCoefficient)
                            let scaleTransform = CGAffineTransform(scaleX: scale, y: scale)
                            let translate = CGAffineTransform(translationX: 0, y: self.lastYOffset)
                            view.transform = scaleTransform.concatenating(translate)
                        } else {
                            view.transform = CGAffineTransform(scaleX: 1 - (coefficient * self.scaleCoefficient), y: 1 - (coefficient * self.scaleCoefficient))
                        }
                        view.alpha = 1 - (coefficient * self.alphaCoefficient)
                        view.layer.shadowColor = UIColor.clear.cgColor
                        view.layer.shadowOpacity = 0
                        view.layer.shadowRadius = 0
                        view.layer.shadowOffset = .zero
                    }
                },
                completion: { [weak self] finish in
                    guard let self = self else { return }
                    self.subviews.forEach { view in
                        view.isUserInteractionEnabled = true
                    }
                    self.isUserInteractionEnabled = true
                    completion?(finish)
                }
            )
        }
    }

    /// 重置显示数据
    public func resetData()  {
        guard let dataSource = dataSource else { return }
        self.subviews.forEach { view in
            view.removeFromSuperview()
        }
        let count = dataSource.numberOfCards(in: self)
        if count == 0 {
            currentIndex = nil
            return
        }
        for index in 0 ..< min(count, showMax) {
            let view = dataSource.cardStackView(self, cardForIndex: index)
            // 设置锚点为顶部中心
            view.layer.anchorPoint = CGPoint(x: 0.5, y: 0)
            var coefficient = CGFloat(index)
            if index == showMax - 1 {
                coefficient = coefficient - 1
                view.frame = CGRect(x: 0, y: self.cardStackOriginY - self.cardStackTopMargin * coefficient, width: self.cardsSize.width, height: self.cardsSize.height)
                let scale = 1 - (coefficient * scaleCoefficient)
                let scaleTransform = CGAffineTransform(scaleX: scale, y: scale)
                let translate = CGAffineTransform(translationX: 0, y: self.lastYOffset)
                view.transform = scaleTransform.concatenating(translate)
            } else {
                view.frame = CGRect(x: 0, y: self.cardStackOriginY - self.cardStackTopMargin * coefficient, width: self.cardsSize.width, height: self.cardsSize.height)
                view.transform = CGAffineTransform(scaleX: 1 - (coefficient * scaleCoefficient), y: 1 - (coefficient * scaleCoefficient))
            }
            // 由于修改了锚点，需要调整位置以保持视觉上的位置不变
            let originalCenter = view.center
            view.layer.position = originalCenter
            view.alpha = 1 - (coefficient * alphaCoefficient)
            addTapGesture(to: view, index: index)
            self.insertSubview(view, at: 0)
        }
        currentIndex = 0
    }
    
//    /// 刷新数据
//    /// - Parameter reset: 是否重置
//    public func relodData(_ reset: Bool = true)  {
//        guard let dataSource = dataSource else { return }
//        self.subviews.forEach { view in
//            view.removeFromSuperview()
//        }
//        let count = dataSource.numberOfCards(in: self)
//        if count == 0 {
//            currentIndex = nil
//            return
//        }
//        let currentIndex = self.currentIndex ?? 0
//        var currentShowMax = showMax
//        if currentIndex + showMax - 1 > count - 1 {
//            let difference = currentIndex + showMax - 1 - (count - 1)
//            currentShowMax = showMax - difference
//        }
//        for index in 0 ..< min(count, currentShowMax) {
//            let view = dataSource.cardStackView(self, cardForIndex: index + currentIndex)
//            // 设置锚点为顶部中心
//            view.layer.anchorPoint = CGPoint(x: 0.5, y: 0)
//            var coefficient = CGFloat(index)
//            if index == showMax - 1 {
//                coefficient = coefficient - 1
//                view.frame = CGRect(x: 0, y: self.cardStackOriginY - self.cardStackTopMargin * coefficient, width: self.cardsSize.width, height: self.cardsSize.height)
//                let scale = 1 - (coefficient * scaleCoefficient)
//                let scaleTransform = CGAffineTransform(scaleX: scale, y: scale)
//                let translate = CGAffineTransform(translationX: 0, y: self.lastYOffset)
//                view.transform = scaleTransform.concatenating(translate)
//            } else {
//                view.frame = CGRect(x: 0, y: self.cardStackOriginY - self.cardStackTopMargin * coefficient, width: self.cardsSize.width, height: self.cardsSize.height)
//                view.transform = CGAffineTransform(scaleX: 1 - (coefficient * scaleCoefficient), y: 1 - (coefficient * scaleCoefficient))
//            }
//            // 由于修改了锚点，需要调整位置以保持视觉上的位置不变
//            let originalCenter = view.center
//            view.layer.position = originalCenter
//            view.alpha = 1 - (coefficient * alphaCoefficient)
//            addTapGesture(to: view, index: index)
//            self.insertSubview(view, at: 0)
//        }
//        self.currentIndex = currentIndex
//    }
    
    /// 更新数据
    public func relodData()  {
        guard let dataSource = dataSource else { return }
        let count = dataSource.numberOfCards(in: self)
        
        // 没有数据
        if count == 0 {
            self.subviews.forEach { view in
                view.removeFromSuperview()
            }
            currentIndex = nil
            return
        }
        
        let currentIndex = self.currentIndex ?? 0
        var currentShowMax = showMax
        
        let difference = currentIndex + showMax - 1 - (count - 1)
        
        if currentIndex + showMax - 1 > count - 1 {
            currentShowMax = showMax - difference
        }
        
        // 新数据不需要展示
        if difference == 0 && currentIndex > 0 && currentShowMax == subviews.count {
            return
        }
       
        for index in 0 ..< min(count, currentShowMax) {
            if viewWithTag(self.originalValueTag + index + currentIndex) == nil {
                let view = dataSource.cardStackView(self, cardForIndex: index + currentIndex)
                // 设置锚点为顶部中心
                view.layer.anchorPoint = CGPoint(x: 0.5, y: 0)
                var coefficient = CGFloat(index)
                if index == showMax - 1 {
                    coefficient = coefficient - 1
                    view.frame = CGRect(x: 0, y: self.cardStackOriginY - self.cardStackTopMargin * coefficient, width: self.cardsSize.width, height: self.cardsSize.height)
                } else {
                    view.frame = CGRect(x: 0, y: self.cardStackOriginY - self.cardStackTopMargin * coefficient, width: self.cardsSize.width, height: self.cardsSize.height)
                }
                if panState == .default {
                    if index == showMax - 1 {
                        let scale = 1 - (coefficient * scaleCoefficient)
                        let scaleTransform = CGAffineTransform(scaleX: scale, y: scale)
                        let translate = CGAffineTransform(translationX: 0, y: self.lastYOffset)
                        view.transform = scaleTransform.concatenating(translate)
                        view.alpha = 1 - (coefficient * alphaCoefficient)
                    } else {
                        view.transform = CGAffineTransform(scaleX: 1 - (coefficient * scaleCoefficient), y: 1 - (coefficient * scaleCoefficient))
                        view.alpha = 1 - (coefficient * alphaCoefficient)
                    }
                } else if panState == .last {
                    if index == showMax - 2 {
                        // 倒数第二个往下移动 宽高不需要处理
                        let scale = 1 - scaleCoefficient * CGFloat(index) - (scaleCoefficient * (1 - progress))
                        let scaleTransform = CGAffineTransform(scaleX: scale, y: scale)
                        let translate = CGAffineTransform(translationX: 0, y: lastYOffset * ( 1 - progress))
                        view.transform = scaleTransform.concatenating(translate)
                    } else {
                        let scale = 1 - scaleCoefficient * CGFloat(index) - (scaleCoefficient * (1 - progress))
                        let scaleTransform = CGAffineTransform(scaleX: scale, y: scale)
                        let translate = CGAffineTransform(translationX: 0, y: -self.cardStackTopMargin * (1 - progress))
                        view.transform = scaleTransform.concatenating(translate)
                    }
                    view.alpha = 1 - (CGFloat(index) * alphaCoefficient) - (alphaCoefficient * (1 - progress))
                } else if panState == .next {
                    if index == showMax - 1 {
                       let scale = 1 - (CGFloat(index - 1) * scaleCoefficient)
                       let scaleTransform = CGAffineTransform(scaleX: scale, y: scale)
                       let translate = CGAffineTransform(translationX: 0, y: lastYOffset * ( 1 - progress))
                       view.transform = scaleTransform.concatenating(translate)
                       view.alpha = 1 - (CGFloat(index) * alphaCoefficient) + (alphaCoefficient * progress)
                   } else {
                       let coefficient = 1 - scaleCoefficient * CGFloat(index)
                       let scale = coefficient + (scaleCoefficient * progress)
                       let scaleTransform = CGAffineTransform(scaleX: scale, y: scale)
                       let translate = CGAffineTransform(translationX: 0, y: self.cardStackTopMargin * progress)
                       view.transform = scaleTransform.concatenating(translate)
                       view.alpha = 1 - (CGFloat(index) * alphaCoefficient) + (alphaCoefficient * progress)
                   }
                }
                // 由于修改了锚点，需要调整位置以保持视觉上的位置不变
                let originalCenter = view.center
                view.layer.position = originalCenter
                addTapGesture(to: view, index: index + currentIndex)
                self.insertSubview(view, at: 0)
            }
        }
    }
    
    // 直接跳到下一个
    public func animateToNextCard() {
        panState = .next
        switchAnimation()
        isPaning = false
        panState = .default
    }
}

// MARK: - 手势代理方法

extension CardStackAnimationView: UIGestureRecognizerDelegate {
    
    func gestureRecognizer(_ gestureRecognizer: UIGestureRecognizer, shouldReceive touch: UITouch) -> Bool {
        guard let view = touch.view else { return true }
        if gestureRecognizer.isKind(of: UITapGestureRecognizer.self), view.isKind(of: UIButton.self) {
            return false
        }
        return true
    }
    
    // 判断手势是否应该开始
    override func gestureRecognizerShouldBegin(_ gestureRecognizer: UIGestureRecognizer) -> Bool {
        if let panGesture = gestureRecognizer as? UIPanGestureRecognizer {
            let translation = panGesture.translation(in: self)
            let absX = abs(translation.x)
            let absY = abs(translation.y)
            if absX > absY {
                return true
            } else if absY > absX {
                return false
            }
        }
        return true
    }
}

// 为 UIView 添加扩展，简化 tag 处理
extension UIView {
    var cardIndex: Int? {
        return tag >= 1000 ? tag - 1000 : nil
    }
}

