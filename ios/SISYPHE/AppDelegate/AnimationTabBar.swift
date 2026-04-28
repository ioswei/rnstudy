//
//  MemberTabBar.swift
//  SISYPHE
//
//  Created by BANYAN on 2019/11/19.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//

import class RxRelay.BehaviorRelay
import func SiSYPHEBase.feedBackAweak
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QHeightTabbar

import SiSYPHEUIKit
import SiSYPHEUrlRoutes

import Lottie
import SnapKit
import UIKit

class AnimationTabBar: UIView {
    private static let kItemConstant = 1000
    
    lazy var items = [AnimationTabBarItem]()
        
    var selectedItemRelay = BehaviorRelay<(AnimationTabBarItem?, Int)>(value: (nil, 0))

    private lazy var tabBgImagView: UIImageView = {
        let imageView = UIImageView(image: UIImage.init(named: "tab_bg"))
        imageView.isHidden = true
        return imageView
    }()
    
    private lazy var contentView = UIView().then { view in
        view.backgroundColor = .clear
        view.clipsToBounds = false
    }
    
    private lazy var bottomView = UIView().then { view in
        view.backgroundColor = .white
    }
    
    private lazy var lineView = UIView().then { view in
        view.backgroundColor = .color_line_gray_2
    }
    
    /// 双击
    var doubleClickBlock: ((Int) -> Void)?
    
    var oneClickAlreadySelected: ((Int) -> Void)?
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        viewLayout()
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    private lazy var backgroundView: UIView = {
        let view = UIView()
        view.backgroundColor = .white
        return view
    }()
    
    private func setShadow(_ enable: Bool) {
        if enable {
            shadowColor = UIColor.black.withAlphaComponent(0.06)
            shadowOffset = .init(width: 0, height: 1)
            shadowRadius = 8
            shadowOpacity = 1.0
        } else {
            shadowColor = nil
        }
    }
    
    func viewLayout() {
        clipsToBounds = false
        backgroundColor = .white
        addSubview(tabBgImagView)
        addSubview(contentView)
        
        tabBgImagView.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.width.equalTo(390)
            make.height.equalTo(68)
            make.top.equalTo(contentView.snp.top).offset(-14)
        }
        addSubview(lineView)
        lineView.snp.makeConstraints { make in
            make.left.right.top.equalToSuperview()
            make.height.equalTo(0.5)
        }
        addSubview(bottomView)
        bottomView.snp.makeConstraints { make in
            make.left.right.bottom.equalToSuperview()
            make.top.equalTo(tabBgImagView.snp.bottom)
        }
        contentView.snp.makeConstraints { maker in
            maker.leading.top.trailing.equalToSuperview()
            maker.height.equalTo(50)
        }
    }
    
    private func updateUIForFlag(_ showTabBgImagView: Bool) {
        tabBgImagView.isHidden = !showTabBgImagView
        lineView.isHidden = showTabBgImagView
        setShadow(showTabBgImagView)
    }
    
    func setItems(_ items: [AnimationTabBarItem], _ showTabBgImagView: Bool = false, _ selectIndex: Int) {
        self.items.forEach { $0.removeFromSuperview() }
        self.items.removeAll()
        self.items.append(contentsOf: items)
        updateUIForFlag(showTabBgImagView)
        for (index, item) in self.items.enumerated() {
            item.isSelected = index == selectIndex
            contentView.addSubview(item)
            item.snp.makeConstraints { maker in
                maker.top.bottom.equalToSuperview()
                if index == 0 {
                    maker.leading.equalToSuperview()
                } else {
                    let preItem = self.items[index - 1]
                    maker.left.equalTo(preItem.snp.right)
                    maker.width.equalTo(preItem)
                }
                if index == self.items.count - 1 {
                    maker.trailing.equalToSuperview()
                }
            }
            item.tag = Self.kItemConstant + index
            item.addTarget(self, action: #selector(itemClicked(_:)), for: .touchDown)
            let tapGestureRecognizer = UITapGestureRecognizer(target: self, action: #selector(doubleClicked(_:)))
            tapGestureRecognizer.numberOfTapsRequired = 2
            item.addGestureRecognizer(tapGestureRecognizer)
        }
    }
    
    @objc private func itemClicked(_ item: AnimationTabBarItem) {
        let index = item.tag - Self.kItemConstant
        
        if item.isSelected && item.tabbarEnum != .ai && item.tabbarEnum != .windowShopping {
            oneClickAlreadySelected?(index)
            return
        }
        
        /// 埋点
        let oldStr = items[selectedItemRelay.value.1].titleLabel.text
        let newStr = items[index].titleLabel.text
        
        Tracker.track(event: QBuryPoint.BottomNaviBarButtonClick, properties: ["ButtonName": newStr ?? "",
                                                                               "CurrentPage": oldStr ?? ""])
        
        selectedItemRelay.accept((item, index))
    }
    
    @objc private func doubleClicked(_ gestureRecognizer: UITapGestureRecognizer) {
        guard let item = gestureRecognizer.view as? AnimationTabBarItem, item.isSelected else { return }
        let index = item.tag - Self.kItemConstant
        doubleClickBlock?(index)
    }
    
    func updateItems(selectedIndex: Int) {
        if items[safe: selectedIndex]?.tabbarEnum == .ai || items[safe: selectedIndex]?.tabbarEnum == .windowShopping {
            return
        }
        for item in items {
            item.isSelected = (item.tag == selectedIndex + Self.kItemConstant)
        }
    }
    
    /// 更新消息显示数量
    /// - Parameters:
    ///   - index: 第几个
    ///   - count: 消息数量
    func updateMesCount(_ index: Int, _ count: Int) {
        items[index].countLabel.isHidden = count > 0 ? false : true
        items[index].countLabel.text = "\(count)"
        let countString = count > 99 ? "99+" : count.string
        items[index].countLabel.text = countString
        let labelWidth = countString.si.widthForComment(font: items[index].countLabel.font)
        items[index].countLabel.snp.updateConstraints { maker in
            maker.width.equalTo(max(16.sfit, labelWidth + 8))
        }
    }
    
    /// 更新小红点
    /// - Parameters:
    ///   - index: 第几个
    ///   - isHidden: 是否隐藏
    func updateRedPoint(_ index: Int, _ isHidden: Bool) {
        items[index].redPointView.isHidden = isHidden
    }
    
    override func hitTest(_ point: CGPoint, with event: UIEvent?) -> UIView? {
        let view = super.hitTest(point, with: event)
        let itmeWidth = self.width/CGFloat(self.items.count)
        if self.items.count >= 3 , itmeWidth * 2.0 < point.x &&  point.x < itmeWidth * 3.0 {
            let contentViewPoint = self.convert(point, to: contentView)
            let itmePoint = contentView.convert(contentViewPoint, to: self.items[2])
            return self.items[2].hitTest(itmePoint, with: event)
        }
        return view
    }
    
}

class AnimationTabBarItem: UIControl {
    
    var tabbarEnum: TabbarEnum = .home
    
    private lazy var centerImageView: UIImageView = {
        let imageView = UIImageView()
        return imageView
    }()
    
    private lazy var aiIconImageView: LottieAnimationView = {
        let imageView = LottieAnimationView()
        imageView.loopMode = .loop
        
        return imageView
    }()
    
    private lazy var iconImageView = UIImageView().then { imageView in
        imageView.contentMode = .scaleToFill
    }
    
    private lazy var iconSelectImageView = UIImageView().then { imageView in
        imageView.contentMode = .scaleToFill
    }
    
    private lazy var topImageView = UIImageView(image: R.image.tab_focus_normal_top()).then { imageView in
        imageView.isUserInteractionEnabled = false
        imageView.isHidden = true
        imageView.contentMode = .scaleToFill
    }
    
    fileprivate lazy var titleLabel = UILabel().then { label in
        label.font = .font_label_05_400()
        label.textColor = .color_text_icon_black_4
        label.textAlignment = .center
    }
    
    fileprivate lazy var countLabel = UILabel().then { label in
        label.backgroundColor = .color_background_brand_tertiary_6
        label.cornerRadius = 16.sfit / 2
        label.isHidden = true
        label.textColor = .color_text_icon_white_1
        label.layer.borderColor = UIColor.color_line_white.cgColor
        label.layer.borderWidth = 1
        label.font = .font_label_04_400()
        label.textAlignment = .center
    }
    
    fileprivate lazy var redPointView = UIView().then { label in
        label.backgroundColor = .color_background_brand_tertiary_6
        label.cornerRadius = 3
        label.isHidden = true
    }
    
    private lazy var highlightView: UIView = {
        let view = UIView()
        view.alpha = 0.0
        view.backgroundColor = .black.withAlphaComponent(0.15)
        return view
    }()
    
    override var isSelected: Bool {
        didSet {
            switchStyle()
        }
    }
    
    //    func homeIsTopStyle(isAnimation: Bool = false) {
    //        titleLabel.isHidden = false
    //        iconImageView.isHidden = true
    //
    //        if isAnimation == true { // 首页走动画逻辑
    //            titleLabel.textColor = .x046626
    //
    //            animationView.isHidden = false
    //            animationView.currentProgress = 1.0
    //
    //            titleLabel.transform.ty = -QHeightTabbar
    //            animationView.transform.ty = -QHeightTabbar
    //            topImageView.transform.ty = 0
    //
    //            UIView.animate(withDuration: 0.4, animations: {
    //                self.titleLabel.transform.ty = 0
    //                self.animationView.transform.ty = 0
    //                self.topImageView.transform.ty = QHeightTabbar
    //
    //            })
    //        } else {
    //            topImageView.isHidden = true
    //            commonSelectStyle()
    //        }
    //    }
    
    func switchStyle() {
        topImageView.isHidden = true
        titleLabel.isHidden = false
        if tabbarEnum == .windowShopping || tabbarEnum == .ai {
            return
        }
        if isSelected {
            commonSelectStyle()
        } else {
            commonUnSelectStyle()
        }
    }
    
    func commonSelectStyle() {
        titleLabel.transform = .identity
        topImageView.transform = .identity
        titleLabel.textColor = .x046626
        iconSelectImageView.isHidden = false
        iconImageView.isHidden = true
        
        let scaleAnimation = CASpringAnimation(keyPath: "transform.scale")
        
        scaleAnimation.fromValue = 0.1 // 动画开始时的缩放比例
        scaleAnimation.toValue = 1.0 // 动画结束时的缩放比例
        scaleAnimation.duration = 0.45 // 动画的持续时间
        
        // 可选属性设置
        scaleAnimation.mass = 1.5 // 质量，默认为1.0
        scaleAnimation.stiffness = 4500 // 弹性，默认为1000
        scaleAnimation.damping = 40.0 // 阻尼系数，默认为100
        scaleAnimation.initialVelocity = 0 // 初速度，默认为0
        iconSelectImageView.layer.add(scaleAnimation, forKey: nil)
    }
    
    func commonUnSelectStyle() {
        titleLabel.transform = .identity
        topImageView.transform = .identity
        titleLabel.textColor = .color_text_icon_black_4
        iconImageView.isHidden = false
        iconSelectImageView.isHidden = true
        iconSelectImageView.layer.removeAllAnimations()
    }
    
    convenience init(title: String?, image: UIImage?, selectImage: UIImage?, isAi: Bool = false) {
        self.init(frame: .zero)
        centerImageView.isHidden = true
        iconSelectImageView.image = selectImage
        iconImageView.image = image
        iconSelectImageView.isHidden = true
        titleLabel.text = title
        aiIconImageView.isHidden = true
    }
    
    convenience init(title: String?, centerImage: UIImage?) {
        self.init(frame: .zero)
        centerImageView.isHidden = false
        centerImageView.image = centerImage
        iconSelectImageView.isHidden = true
        titleLabel.text = title
        aiIconImageView.isHidden = true
        addTarget(self, action: #selector(touchDown), for: .touchDown)
        addTarget(self, action: #selector(touchUpInside), for: .touchUpInside)
        addTarget(self, action: #selector(touchUpInside), for: .touchUpOutside)
        addTarget(self, action: #selector(touchUpInside), for: .touchCancel)
    }
    
    convenience init(title: String?, animation: LottieAnimation?) {
        self.init(frame: .zero)
        centerImageView.isHidden = true
        iconSelectImageView.isHidden = true
        iconImageView.isHidden = true
        iconSelectImageView.isHidden = true
        titleLabel.text = title
        aiIconImageView.animation = animation
        aiIconImageView.play()
        aiIconImageView.isHidden = false
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        viewLayout()
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func viewLayout() {
        clipsToBounds = false
        addSubview(titleLabel)
        titleLabel.snp.makeConstraints { maker in
            maker.bottom.equalToSuperview().offset(-SpacingMacro.spacing_xxs)
            maker.leading.trailing.equalToSuperview()
        }
        
        addSubview(iconImageView)
        iconImageView.snp.makeConstraints { maker in
            maker.centerX.equalToSuperview()
            maker.top.equalToSuperview().offset(SpacingMacro.spacing_xxs)
            maker.width.height.equalTo(28)
        }
        
        addSubview(iconSelectImageView)
        iconSelectImageView.snp.makeConstraints { maker in
            maker.centerX.equalToSuperview()
            maker.top.equalToSuperview().offset(SpacingMacro.spacing_xxs)
            maker.width.height.equalTo(28)
        }
        
        addSubview(topImageView)
        topImageView.snp.makeConstraints { maker in
            maker.width.height.equalTo(28)
            maker.centerX.equalToSuperview()
            maker.centerY.equalToSuperview().offset(5)
        }
        
        addSubview(redPointView)
        redPointView.snp.makeConstraints { make in
            make.top.right.equalTo(iconImageView)
            make.height.width.equalTo(6)
        }
        
        addSubview(countLabel)
        countLabel.snp.makeConstraints { make in
            make.top.equalToSuperview()
            make.centerX.equalTo(iconImageView.snp.right)
            make.height.width.equalTo(16.sfit)
        }
        
        addSubview(aiIconImageView)
        aiIconImageView.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalTo(-8)
            make.width.height.equalTo(40)
        }
        
        addSubview(centerImageView)
        centerImageView.cornerRadius = 22
        centerImageView.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalTo(-12)
            make.width.height.equalTo(44)
        }
        
        addSubview(highlightView)
        highlightView.cornerRadius = 22
        highlightView.snp.makeConstraints { make in
            make.center.equalTo(centerImageView)
            make.size.equalTo(centerImageView)
        }
    }
    
    override func hitTest(_ point: CGPoint, with event: UIEvent?) -> UIView? {
        let view = super.hitTest(point, with: event)
        if !aiIconImageView.isHidden {
            if CGRectContainsPoint(aiIconImageView.frame, point) {
                return self
            }
        }
        if !centerImageView.isHidden {
            if CGRectContainsPoint(centerImageView.frame, point) {
                return self
            }
        }
        return view
    }
    
    @objc private func touchDown() {
        self.highlightView.layer.removeAllAnimations()
        self.centerImageView.layer.removeAllAnimations()
        UIView.animate(withDuration: 0.4) {
            self.highlightView.alpha = 1.0
            self.highlightView.transform = CGAffineTransform(scaleX: 38.0/44.0, y: 38.0/44.0)
            self.centerImageView.transform = CGAffineTransform(scaleX: 38.0/44.0, y: 38.0/44.0)
        } completion: { _ in
        }
    }
    
    @objc private func touchUpInside() {
        setStateNormal()
    }
    
    func setStateNormal() {
        self.highlightView.layer.removeAllAnimations()
        self.centerImageView.layer.removeAllAnimations()
        UIView.animate(withDuration: 0.4) {
            UIView.animate(withDuration: 0.4) {
                self.highlightView.alpha = 0.0
                self.highlightView.transform = .identity
                self.centerImageView.transform = .identity
            }
        } completion: { _ in
            
        }
    }
}
