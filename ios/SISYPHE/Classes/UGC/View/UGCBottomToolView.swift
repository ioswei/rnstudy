//
//  UGCBottomToolView.swift
//  SISYPHE
//
//  Created by Somer.King on 2022/12/6.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QNotification
import typealias SiSYPHEBase.Function
import UIKit
import Lottie


class UGCBottomToolView: UIView {
    /// 分享
    var shareClickAction: Function?
    var clickTextAction: Function?
    var commentPointAction: Function?
    var currentModel = ReviewExcerptListModel()
    let viewModel = UGCSquareViewModel()
    
    //阅读月 活动
    var readMonth: Bool = false {
        didSet{
            collectView.isHidden = true
        }
    }
    
    /// 分享
    lazy var shareButton = NoHighlightButton().then { button in
        button.setImage(R.image.mon_bottom_share(), for: .normal)
        button.isHidden = true
        button.si.setEnlargeEdge(top: 6, bottom: 6, left: 6, right: 2)
        button.addTarget(self, action: #selector(clickShareEvents), for: .touchUpInside)
    }
    
    /// 点赞
    lazy var thubView = UGCBottomAnimationView().then { view in
        view.fromVc = true
        view.type = .thumb
    }
    
    /// 收藏
    lazy var collectView = UGCBottomAnimationView().then { view in
        view.fromVc = true
        view.type = .collection
    }
    
    // MARK: - Getter
    lazy var iconCommentTextView = UIImageView().then { (maker) in
        maker.image = R.image.comment_edit()
    }

    lazy var commentPlaceHolderLable = UILabel().then { (maker) in
        maker.text = R.string.localizable.commentPlaceholder()
        maker.textColor = .xBlack(0.3)
        maker.text = "说点什么吧..."
        maker.font = .xLight(14)
    }
    
    lazy var inputButton = UIButton().then { button in
        button.backgroundColor = .xF0F0F0
        button.cornerRadius = 17
        button.addSubviews([iconCommentTextView, commentPlaceHolderLable])
        self.commentPlaceHolderLable.snp.remakeConstraints { (maker) in
            maker.centerY.equalToSuperview()
            maker.left.equalTo(36)
            maker.height.equalToSuperview()
        }
        self.iconCommentTextView.snp.remakeConstraints { (maker) in
            maker.size.equalTo(CGSize(width: 20, height: 20))
            maker.centerY.equalTo(self.commentPlaceHolderLable.snp.centerY)
            maker.right.equalTo(self.commentPlaceHolderLable.snp.left).offset(-4)
        }
        button.addTarget(self, action: #selector(clickTextEvents), for: .touchUpInside)
    }
    
    func configData(model: ReviewExcerptListModel) {
        self.currentModel = model
       
        // 收藏/点赞/评论
        collectView.selected = model.reviewToolDTO.collectSelf
        thubView.selected = model.reviewToolDTO.thumbsSelf
        
        collectView.numLbl.text = String(model.reviewToolDTO.collectCountStr)
        thubView.numLbl.text = String(model.reviewToolDTO.thumbsUpCountStr)
        if (currentModel.reviewType == .readList || currentModel.reviewType == .readDynamic) && String(model.reviewToolDTO.collectCountStr) == "0" {
            collectView.numLbl.isHidden = true
        }
        if (currentModel.reviewType == .readList || currentModel.reviewType == .readDynamic) && String(model.reviewToolDTO.thumbsUpCountStr) == "0" {
            thubView.numLbl.isHidden = true
        }
    }
    
    /// 设置count
    func setCommentCount(count: Int) {
        if count <= 0 {
            if currentModel.reviewType == .readList || currentModel.reviewType == .readDynamic {
                commentBtn.setTitle("  ", for: .normal)
            } else {
                commentBtn.setTitle(" 0", for: .normal)
            }
        }else{
            let title = count < 1000 ? "\(count)" : "999+"
            commentBtn.setTitle(" "+title, for: .normal)
        }
    }
    
    // MARK: - 点击事件
    @objc func clickTextEvents() {
        clickTextAction?()
    }
    
    //MARK: - 分享事件
    @objc func clickShareEvents() {
        shareClickAction?()
    }
    
    // 评论
    @objc func commentEvents(_ btn: UIButton) {
        // 点击定位评论位置
        commentPointAction?()
    }
    
    // 收藏
    @objc func collectEvents(select: Bool) {
        if select {
            currentModel.reviewToolDTO.collectCount = currentModel.reviewToolDTO.collectCount + 1
            currentModel.reviewToolDTO.collectSelf = true
            let count = currentModel.reviewToolDTO.collectCount
            let countStr = count < 1000 ? "\(count)" : "999+"
            collectView.numLbl.text = countStr
            collectView.numLbl.isHidden = false
        } else {
            currentModel.reviewToolDTO.collectCount = currentModel.reviewToolDTO.collectCount - 1
            currentModel.reviewToolDTO.collectSelf = false
            let count = currentModel.reviewToolDTO.collectCount
            let countStr = count < 0 ? "0" : "\(count)"
            collectView.numLbl.text = countStr
            if (currentModel.reviewType == .readList || currentModel.reviewType == .readDynamic) && count <= 0 {
                collectView.numLbl.isHidden = true
            }
        }

        self.viewModel.bookCollection(reviewId: currentModel.currentDataInfo.reviewId){ [weak self] staute in
            guard let `self` = self else { return }
            if staute {
                NotificationCenter.default.post(name: QNotificationKey.refreshSingleSquare.name, object: self.currentModel)
            }
        }
        
    }
    
    // 点赞
    @objc func thumbUpEvents(select: Bool) {
     
        if select {
            currentModel.reviewToolDTO.thumbsCount = currentModel.reviewToolDTO.thumbsCount + 1
            currentModel.reviewToolDTO.thumbsSelf = true
            let count = currentModel.reviewToolDTO.thumbsCount
            let countStr = count < 1000 ? "\(count)" : "999+"
            thubView.numLbl.text = countStr
            thubView.numLbl.isHidden = false
        } else {
            currentModel.reviewToolDTO.thumbsCount = currentModel.reviewToolDTO.thumbsCount - 1
            currentModel.reviewToolDTO.thumbsSelf = false
            let count = currentModel.reviewToolDTO.thumbsCount
            let countStr = count < 0 ? "0" : "\(count)"
            thubView.numLbl.text = countStr
            if (currentModel.reviewType == .readList || currentModel.reviewType == .readDynamic) && count <= 0 {
                thubView.numLbl.isHidden = true
            }
        }

        if currentModel.reviewType == .readDynamic || currentModel.reviewType == .readList {
            self.viewModel.bookThumbUp(reviewId: currentModel.currentDataInfo.reviewId, true) { [weak self] staute in
                guard let `self` = self else { return }
                if !staute {
                    //错误
                    self.cancelThunb()
                    self.thubView.selected = false
                }
            }
        } else {
            self.viewModel.bookThumbUp(reviewId: currentModel.currentDataInfo.reviewId) { [weak self] staute in
                guard let `self` = self else { return }
                
                if staute {
                    NotificationCenter.default.post(name: QNotificationKey.refreshSingleSquare.name, object: self.currentModel)
                }
                
            }
        }
        
    }
    
    //取消点赞
    func cancelThunb() {
        currentModel.reviewToolDTO.thumbsCount = currentModel.reviewToolDTO.thumbsCount - 1
        currentModel.reviewToolDTO.thumbsSelf = false
        let count = currentModel.reviewToolDTO.thumbsCount
        let countStr = count < 0 ? "0" : "\(count)"
        thubView.numLbl.text = countStr
        if (currentModel.reviewType == .readList || currentModel.reviewType == .readDynamic) && count <= 0 {
            thubView.numLbl.isHidden = true
        }
    }
    
    // 三个按钮
    lazy var commentBtn: UIButton = {
        let btn = UIButton()
        btn.setTitleColor(.adapterColor("#C4C4C4"), for: .normal)
        btn.titleLabel?.font = .xRegular(14)
        btn.setImage(R.image.square_comment_gray()?.scaled(toWidth: 18), for: .normal)
        btn.setTitle(" 0", for: .normal)
        btn.addTarget(self, action: #selector(commentEvents(_:)), for: .touchUpInside)
        return btn
    }()
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        backgroundColor = .white
        setupUI()
        bind()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    private func setupUI() {
        addSubviews([inputButton, commentBtn])
        addSubview(thubView)
        addSubview(collectView)
        addSubview(shareButton)
        inputButton.snp.makeConstraints { make in
            make.left.equalTo(16)
            make.top.equalTo(12)
            make.size.equalTo(CGSize(width: 154.fit, height: 34))
        }
        
        thubView.snp.makeConstraints { make in
            make.right.equalToSuperview().offset(-16)
            make.centerY.equalTo(inputButton)
        }
        
        commentBtn.snp.makeConstraints { make in
            make.right.equalTo(thubView.snp.left).offset(-6)
            make.centerY.equalTo(inputButton)
        }
        
        collectView.snp.makeConstraints { make in
            make.right.equalTo(commentBtn.snp.left).offset(-8)
            make.centerY.equalTo(inputButton)
        }
        
        shareButton.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 18, height: 18))
            make.centerY.equalTo(inputButton).offset(1)
            make.left.equalTo(collectView)
        }
        
    }
    
    func bind() {
        //点赞
        thubView.clickBlock = { [weak self] selected in
            guard let `self` = self else { return }
            self.thumbUpEvents(select: selected)
        }
        //收藏
        collectView.clickBlock = { [weak self] selected in
            guard let `self` = self else { return }
            self.collectEvents(select: selected)
        }
    }

}


enum UGCAbunationType {
    case collection,thumb,cellThub
}

//书评等底部 半屏样式
class UGCBottomAnimationView: UIView {
    
    var collectionAnimationView: LottieAnimation? = LottieAnimation.named("collection_data_gray")
    var likeAnimationView: LottieAnimation? = LottieAnimation.named("like_data")
    var animationSize: CGSize = CGSize(width: 20, height: 20)
    
    var fromVc: Bool = false
    var selectedNumColor: UIColor = .adapterColor("#C50000") {
        didSet {
            if self.selected == true {
                self.numLbl.textColor = selectedNumColor
            }
        }
    }
    
    var normalNumColor: UIColor = .adapterColor("#C4C4C4") {
        didSet {
            if self.selected == false {
                self.numLbl.textColor = normalNumColor
            }
        }
    }

    var selected: Bool = false {
        didSet {
            if self.selected != oldValue {
                if self.selected == true {
                    self.numLbl.textColor = selectedNumColor
                    self.animationView.currentProgress = 1
                }else {
                    self.numLbl.textColor = normalNumColor
                    self.animationView.currentProgress = 0
                }
            }
        }
    }
    
    var type: UGCAbunationType = .collection {
        didSet {
            switch type {
            case .collection:
                animationView.animation = self.collectionAnimationView
                animationView.snp.remakeConstraints { make in
                    make.size.equalTo(self.animationSize)
                    make.left.centerY.equalToSuperview()
                }
            case .thumb:
                animationView.animation = LottieAnimation.named("articleThumbs_gray")
            case .cellThub:
                animationView.animation = self.likeAnimationView
                animationView.snp.makeConstraints { make in
                    make.size.equalTo(self.animationSize)
                    make.left.centerY.equalToSuperview()
                }
            }
        }
    }
    
    var clickBlock: ((Bool) -> Void)?
    
    lazy var numLbl = UILabel().then { label in
        label.text = "0"
        label.font = UIFont.font_label_03_400()
        label.textColor = normalNumColor
        label.textAlignment = .center
    }
    
    lazy var animationView: LottieAnimationView = {
        let view = LottieAnimationView()
        view.loopMode = .playOnce
        return view
    }()
    
    lazy var touchButton: UIButton = {
        let view = UIButton()
        view.isHighlighted = false
        view.backgroundColor = .clear
        view.addTarget(self, action: #selector(clickTouchUpPressed), for: .touchUpInside)
        return view
    }()
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        initViews()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func initViews() {
        addSubviews([numLbl,animationView])
        addSubview(touchButton)
        
        numLbl.snp.makeConstraints { make in
            make.right.centerY.equalToSuperview()
            make.left.equalTo(animationView.snp.right).offset(2)
        }
        
        animationView.snp.makeConstraints { make in
            make.width.equalTo(24)
            make.height.equalTo(32)
            make.left.equalToSuperview()
            make.bottom.equalTo(numLbl.snp.bottom).offset(-1)
        }
        
        touchButton.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        
    }
    
    @objc func clickTouchUpPressed() {
        
        if fromVc {
            if !SiSYPHEAuth.isSignIn {
                if !(object_getClass(self.si.getCurrentVC() ?? UIViewController()) == ExceptionSignOutController.self) {
                    QLink.linkLogin()
                }
                return
            }
        } else {
            if !SiSYPHEAuth.isSignIn {
                QLink.linkLogin()
                return
            }
        }
        
        selected = !selected
        if selected {
            animationView.play()
        } else {
            animationView.stop()
        }
        clickBlock?(selected)
    }
    
}
