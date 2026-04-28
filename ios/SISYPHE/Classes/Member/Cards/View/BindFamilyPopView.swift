//
//  BindFamilyPopView.swift
//  SISYPHE
//
//  Created by 王科茗 on 2023/12/1.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//


import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QHeightScreen
import typealias SiSYPHEBase.Function
import UIKit
enum FamilyProgressType: Int {
    case chose
    case sendInfo
    case password
    case success
}

let notificationCenterUpdateChoseList = "notificationCenterUpdateChoseList"

class BindFamilyPopView: CardPopBaseView {
    /// 无卡，添加卡事件
    var addCardAction: Function?
    var introduceAction: Function?
    /// 来着详情页
    var fromDetailPage = false
    
    /// 内容View
    lazy var contenView = UIView()
    
    /// 用于点击点击back按钮
    var currentProgress:FamilyProgressType = .chose
    
    /// 无卡弹窗
    lazy var nocardView = NoCardPopModuleView().then { view in
        
    }
    
    /// 选卡弹窗
    lazy var choseCardListView = ChoseCardListModuleView().then { view in
        
    }
    
    /// 填信息弹窗
    lazy var sendCardView = SendCardInfoModuleView().then { view in
        
    }
    /// 填密码弹窗
    lazy var passwordView = PasswordVertifyModuleVIew().then { view in
        
    }
    /// 填信息弹窗
    lazy var shareCardView = ShareCardModuleView().then { view in
        
    }
    
    lazy var familyIntroduceButton = UIButton().then { button in
        button.qk.setProperty(font: .xRegular(12), title: "亲情卡使用说明", fontColor: .x046626)
        button.addTarget(self, action: #selector(introduceClick), for: .touchUpInside)
    }
    
    var cards: [CardListModel] = [CardListModel]() {
        didSet {
            choseCardListView.cards = cards
        }
    }
    var currentChoseModel:CardListModel = CardListModel()
    
    var viewModel: CardViewModel = CardViewModel()
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        backgroundColor = .xBlack(0.5)
        backViewHeight = QHeightScreen-67.fit
        closeButton.isHidden = false
        titleLabel.isHidden = false
        
        backView.addSubview(familyIntroduceButton)
        familyIntroduceButton.snp.makeConstraints { make in
            make.height.equalTo(37)
            make.centerX.equalToSuperview()    
            make.bottom.equalTo(10-QHeightBottom)
        }
        
        backView.addSubview(contenView)
        contenView.snp.makeConstraints { make in
            make.top.equalTo(48)
            make.left.right.equalToSuperview()
            make.bottom.equalTo(familyIntroduceButton.snp.top).offset(2)
        }
        
        NotificationCenter.default.addObserver(self, selector: #selector(updateChoseList), name: Notification.Name(notificationCenterUpdateChoseList), object: nil)
    }

    deinit {
        NotificationCenter.default.removeObserver(self, name: Notification.Name(notificationCenterUpdateChoseList), object: nil)
    }
    
    @objc func introduceClick(sender: UIButton) {
        self.introduceAction?()
//        self.clickAction?(sender.tag)
//        self.dismiss()
    }
    
    @objc func updateChoseList() {
        // 成功后，可绑定卡数量变化
        viewModel.fetchOpenFamilyCardsList {[weak self] list in
            self?.cards = list
        }
    }
    
    /// 详情页直接添加亲情卡
    func showJustAddCard(model: CardDetailModel) {
        self.currentChoseModel = model.convertToListView()
        self.fromDetailPage = true
        self.showSendCardPop()
        self.show()
    }
    
    override func backClick() {
        switch self.currentProgress {
        case .chose:
            break
        case .sendInfo:
            self.showChoseCardPop(isPop: false)
        case .password:
            self.showSendCardPop()
        case .success:
            self.backView.backgroundColor = .white
            self.showChoseCardPop(isPop: false)
        }
    }
    
    /// 显示分享
    func showSuccessView(model: CardGiftModel) {
        self.updateChoseList()
        self.backView.backgroundColor = .adapterColor("#EAF6E6")
        self.currentProgress = .success
        familyIntroduceButton.isHidden = true
        backButton.isHidden = false
        contenView.removeSubviews()
        contenView.addSubview(shareCardView)
//        shareCardView.cardListModel = self.currentChoseModel
        shareCardView.cardSuccessModel = model
        shareCardView.snp.makeConstraints { make in
            make.top.left.right.equalToSuperview()
            make.bottom.equalTo(backView)
        }
    }
    
    /// 显示输入密码验证
    func showPasswordVertify() {
        self.currentProgress = .password
        backButton.isHidden = false
//        familyIntroduceButton.isHidden = true
        contenView.removeSubviews()
        contenView.addSubview(passwordView)
        passwordView.cardListModel = self.currentChoseModel
        passwordView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        passwordView.comfirmPasswordBlock = {[weak self] item in
            guard let self = self else { return }
            self.showSuccessView(model: item)
        }
    }
    
    /// 显示赠送View
    func showSendCardPop() {
        self.currentProgress = .sendInfo
        familyIntroduceButton.isHidden = false
        backButton.isHidden = self.fromDetailPage
        contenView.removeSubviews()
        contenView.addSubview(sendCardView)
        sendCardView.cardListModel = self.currentChoseModel
        sendCardView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        sendCardView.preGiftVertificationSuccess = {[weak self] in
            guard let self = self else { return }
            self.passwordView = PasswordVertifyModuleVIew()
            self.passwordView.cardViewModel = self.sendCardView.viewModel
            self.showPasswordVertify()
        }
        
        sendCardView.reGiftFamilyAction = {[weak self] (model, item) in
            guard let self = self else { return }
            self.sendCardView = SendCardInfoModuleView()
            self.currentChoseModel = model
            self.sendCardView.cardGiftRecordModel = item
            self.showSendCardPop()
        }
    }
    
    /// 弹窗开卡选择卡弹窗
    func showChoseCardPop(isPop: Bool = true) {
        familyIntroduceButton.isHidden = false
        backButton.isHidden = true
        self.currentProgress = .chose
        contenView.removeSubviews()
        contenView.addSubview(choseCardListView)
        choseCardListView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        choseCardListView.sendFamilyAction = {[weak self] model in
            guard let self = self else { return }
            self.sendCardView = SendCardInfoModuleView()
            self.currentChoseModel = model
            self.showSendCardPop()
        }
        choseCardListView.reGiftFamilyAction = {[weak self] (model, item) in
            guard let self = self else { return }
            self.sendCardView = SendCardInfoModuleView()
            self.currentChoseModel = model
            self.sendCardView.cardGiftRecordModel = item
            self.showSendCardPop()
        }
        
        if isPop {
            self.show()
        }
    }
    
    /// 弹窗没有卡的逻辑弹窗
    func showNocardPop() {
        contenView.removeSubviews()
        contenView.addSubview(nocardView)
        nocardView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        nocardView.addCardAction = {[weak self] in
            guard let self = self else { return }
            self.addCardAction?()
            self.dismiss()
        }
        self.show()
    }
}


