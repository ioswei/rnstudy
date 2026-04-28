//
//  CardDetailController.swift
//  SISYPHE
//
//  Created by AWL on 2022/4/18.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.Observable
import protocol RxSwift.ReactiveCompatible
import enum SiSYPHEBase.PFFont
import let SiSYPHEBase.QHeightZero
import class SiSYPHEBase.DebugLogTool
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QNotification
import typealias SiSYPHEBase.Function
import let SiSYPHEBase.QWidthScreen
import let SiSYPHEBase.kMargin
import UIKit
import RswiftResources
import SnapKit
import Then


class CardDetailController: SBaseViewController {
    /// 注销副卡成功刷新
    var resignRefreshBlock: Function?
    
    lazy var viewModel = CardDetailViewModel()
    let choseViewModel = CardViewModel()
    lazy var listArray = [CardDetailListModel]()
    lazy var headerModel = CardDetailModel()
    /// 是否展开规则
    var isOpenRule = false
    /// 是否展开功能
    var isOpenFunc = true
    /// 是否开启亲情卡
    var isFamilyOpen = true
    /// 操作按钮类型 列表
    var popList = [CardDetailPopType]()
    
    var titleFilterArray:[String] = [String]()
    
    lazy var filterPop = CardFilterAlert().then { popView in
        popView.clickAction = { [weak self] selIndex in
            guard let self = self else { return }
            self.viewModel.selIndex = selIndex
            self.viewModel.loadListNet(firstPage: true)
            self.filterButton?.titleLabel.text = self.titleFilterArray[selIndex]
            self.customTableView.layoutIfNeeded()
        }
    }
    
    lazy var customTableView: UITableView = {
        let tableView = UITableView(frame: CGRect(x: 0.0, y: 0, width: QWidthScreen, height: QHeightScreen), style: .grouped)
        tableView.si.tableViewDefault()
        tableView.delegate = self
        tableView.dataSource = self
        tableView.separatorStyle = .none
        if #available(iOS 11.0, *) {
            tableView.contentInsetAdjustmentBehavior = .never
        }
        tableView.backgroundColor = .xFAFAFA
        tableView.showsVerticalScrollIndicator = false
        tableView.register(cellWithClass: CardDetailCell.self)
        tableView.register(cellWithClass: CardUseRuleCell.self)
        tableView.register(cellWithClass: CardDetailBarCell.self)
        tableView.register(cellWithClass: CardButtonsListTableViewCell.self)
        tableView.register(cellWithClass: CardDetailHeaderView.self)
        tableView.register(cellWithClass: CardCostNoDataCell.self)
        tableView.register(headerFooterViewClassWith: CardButtonsListSectionFooter.self)
        //        tableView.tableHeaderView = headerView
        tableView.tableFooterView = tableViewFooterView
        tableView.emptyDataSetView { view in
            view.isHidden = false
        }
        tableView.empty_verticalOffset = 110.0
        tableView.accessibilityValue = kContentListValue
        return tableView
    }()
    
    lazy var blurBackgroundView = UIImageView().then { view in
        view.isHidden = true
        view.backgroundColor = .white
        let backgroundTopImageView = UIImageView(ossImageName: "ecard_bg_top")
        backgroundTopImageView.contentMode = .scaleAspectFill
        view.addSubview(backgroundTopImageView)
        backgroundTopImageView.snp.makeConstraints { make in
            make.left.right.top.bottom.equalToSuperview()
        }
    }
    
    var filterButton: CardArrowButton?
    
    override func viewDidLoad() {
        super.viewDidLoad()
        if viewModel.accountType == .ACCOUNT_PREPAID_CARD{
            //            self.title = "阅读卡详情"
        } else {
            self.title = "礼品卡详情"
        }
        
        self.view.backgroundColor = .clear
        self.view.addSubview(self.blurBackgroundView)
        self.view.addSubview(self.customNavBarView)
        self.customNavBarView.backgroundColor = UIColor.white
        self.blurBackgroundView.snp.makeConstraints { maker in
            maker.left.right.top.bottom.equalToSuperview()
        }
        
        self.view.addSubview(customTableView)
        customTableView.snp.makeConstraints { maker in
            maker.left.right.bottom.equalTo(blurBackgroundView)
            maker.top.equalTo(self.customNavBarView.snp.bottom)
        }
        self.view.addSubview(skeletonView)
        skeletonView.snp.makeConstraints { make in
            make.edges.equalTo(customTableView)
        }
        
        bind()
        QNotification.addObserver(self, selector: #selector(cardDetailOperationFinish(notification:)), name: QNotificationKey.cardDetailOperationFinish.name, object: nil)
        
    }
    
    /// 亲情卡绑定弹窗
    func bindFamilyCardAction() {
        if self.headerModel.canGiftingFamilyCard {
            let popView = BindFamilyPopView()
            popView.introduceAction = {
                let webVC = QWebVC()
                webVC.urlString = QWebUrl.useFamilyProtocol
                webVC.naviTitle = "亲情卡使用说明"
                QLink.link(webVC)
            }
            if self.headerModel.cardDetailDTOList.count >= 3 {
                self.choseViewModel.fetchOpenFamilyCardsList { cardList in
                    popView.cards = cardList
                    popView.showChoseCardPop()
                }
            } else {
                popView.showJustAddCard(model: self.headerModel)
            }
        } else {
            QToast(message: "卡片状态异常，无法赠送亲情卡")
        }
    }
    
    /// 亲情卡修改限额
    func changeLimitFamilyCardAction() {
        let popView = ChangeLimitAlert()
        popView.certificateCode = self.headerModel.certificateCode
        popView.changeLimitSuccess = {[weak self] in
            guard let self = self else { return }
            QToast(message: "修改成功!")
            self.viewModel.loadHeaderNet()
        }
        popView.show()
    }
    
    override func baseLoginSucessDataRefresh() {
        self.viewModel.fetchFamilyCardSwitch() { [weak self] flag in
            guard let self = self else { return }
            self.isFamilyOpen = flag
            self.viewModel.loadHeaderNet()
            self.viewModel.loadListNet(firstPage: true)
        }
    }
    
    @objc func cardDetailOperationFinish(notification: Notification) {
        
        if let type = notification.object as? CardDetailPopType {
            if type == .checkNumber {
                self.headerModel.isDispalyCard = true
                self.customTableView.si.reloadDataWithStyle()
            } else if type == .unbound {
                self.navigationController?.popViewController(animated: true)
            } else if type == .reSign {
                self.navigationController?.popViewController(animated: true)
                self.resignRefreshBlock?()
            } else {
                self.viewModel.loadHeaderNet()
            }
        }
    }
    
    lazy var skeletonView = CardDetailSkeletonView()
    
    lazy var tableViewFooterView: UIView = {
        let view = UIView(frame: CGRect(x: 0, y: 0, width: self.view.width, height: 18+13+36))
        view.backgroundColor = .clear
        let lable = UILabel().then { (label) in
            label.text = "- 到底了 -"
            label.textColor = .x999999
            label.font = PFFont.pingFangSCRegular.of(size: 12)
            view.addSubview(label)
            label.snp.makeConstraints { (make) in
                make.top.equalTo(18)
                make.centerX.equalToSuperview()
            }
        }
        view.isHidden = true
        return view
    }()
    
    func resetSkeletonView() {
        self.skeletonView.isHidden = true
        self.customNavBarView.backgroundColor = UIColor.clear
        self.blurBackgroundView.isHidden = false
    }
    
    func bind() {
        
        self.customTableView.si.addInfiniteScrolling { [weak self] in
            guard let self = self else { return }
            self.viewModel.loadListNet(firstPage: false)
        }
        
        self.viewModel.orderDetailListRelay.asDriver().skip(1).drive(onNext: { [weak self] modelArray in
            guard let self = self else { return }
            self.listArray = modelArray
            if modelArray.count > 0 {
                self.resetSkeletonView()
            }
            self.customTableView.si.reloadDataWithStyle()
        }).disposed(by: self.rx.disposeBag)
        
        self.viewModel.orderDetailHeaderRelay.asDriver().skip(1).drive(onNext: { [weak self] model in
            guard let self = self else { return }
            self.headerModel = model
            self.setupPopList()
            if model.certificateCode.count > 0 {
                self.resetSkeletonView()
            }
            self.customNavBarView.rightButton.isEnabled = model.certificateCode.count > 0
            self.customTableView.si.reloadDataWithStyle()
            
            if model.accountLevel == .familyCard {
                self.title = "亲情卡详情"
            } else {
                self.title = "阅读卡详情"
            }
        }).disposed(by: self.rx.disposeBag)
        
        
        self.viewModel.refreshStatus.asObservable().skip(1).subscribe(onNext: { [weak self] (status) in
            guard let self = self else { return }
            self.tableViewFooterView.isHidden = true
            self.resetSkeletonView()
            switch status {
            case .endFooterRefresh:
                self.customTableView.si.closeLoading()
            case .noMoreData:
                if self.listArray.count == 0 {
                    self.tableViewFooterView.isHidden = true
                } else {
                    self.tableViewFooterView.isHidden = false
                }
                self.customTableView.si.closeLoading(true)
            default:
                break
            }
        }).disposed(by: self.rx.disposeBag)
        
        self.baseLoginSucessDataRefresh()
    }
    
    @objc func openRuleClick(button: UIButton) {
        button.isSelected = !button.isSelected
        
        customTableView.beginUpdates()
        isOpenRule = button.isSelected
        customTableView.endUpdates()
        //        UIView.performWithoutAnimation {
        //            customTableView.si.reloadDataWithStyle()
        //        }
        
    }
    
    /// 组装 按钮列表
    func setupPopList() {
        popList.removeAll()
        
        /// 主卡查副卡 副卡
        if self.headerModel.accountLevel == .familyCard && self.headerModel.detailQueryMode == .PRIMARY_QUERY_SUB{
            popList.append(.changeLimit)
            popList.append(.reSign)
            //操作记录查询
            popList.append(.record)
        } else {
            //修改密码
            if headerModel.certificateStatus == .NORMAL && !headerModel.controlDetails.contains(.BLOCK) {
                popList.append(.changePwd)
            }
            
            if self.headerModel.cardType == .PREPAID_CARD && self.headerModel.accountLevel == .mainCard && self.isFamilyOpen {
                //开通亲情卡
                popList.append(.openFamily)
            }
            
            // 忘记密码
            if headerModel.certificateStatus == .NORMAL && !headerModel.controlDetails.contains(.BLOCK) {
                popList.append(.forgetPwd)
            }
            
            //操作记录查询
            popList.append(.record)
            
            if self.headerModel.certificateType != .ELECTRONIC_CARD {
                //挂失
                if headerModel.certificateStatus == .NORMAL && headerModel.controlDetails.count == 0 {
                    popList.append(.loss)
                }
                
                if self.headerModel.accountLevel != .familyCard {
                    //解除绑定
                    if headerModel.certificateStatus == .NORMAL {
                        popList.append(.unbound)
                    }
                }
            }
            
            //解除挂失
            if headerModel.certificateStatus == .NORMAL && headerModel.controlDetails.contains(.LOSS) && !headerModel.controlDetails.contains(.BLOCK){
                popList.append(.unloss)
            }
            
            //解除锁定
            if headerModel.certificateStatus == .NORMAL && headerModel.controlDetails.contains(.LOCK) && !headerModel.controlDetails.contains(.BLOCK){
                popList.append(.unlock)
            }
        }
    }
    
    /// 点击赛选
    @objc func filterClick () {
        var titleArr:[String] = [String]()
        titleArr.append("全部")
        titleArr.append("当前阅读卡")
        for item in self.headerModel.subValueCardDetailDTOList {
            if item.subAccountRealName.isEmpty {
                let cardString = FamilySubCardCell.maskSensitiveNumber(item.certificateCode)
                titleArr.append("亲情卡(\(cardString))")
            } else {
                titleArr.append("\(item.subAccountRealName)的亲情卡")
            }
        }
        self.titleFilterArray = titleArr
        self.filterPop.titleArr = titleArr
        self.filterPop.show()
    }
}

extension CardDetailController: UITableViewDelegate, UITableViewDataSource {
    
    func numberOfSections(in tableView: UITableView) -> Int {
        return 5
    }
    
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        if section < 4 {
            return 1
        } else {
            if listArray.count == 0 {
                return 1
            } else {
                return listArray.count
            }
        }
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        if indexPath.section == 0 {
            let cell = tableView.dequeueReusableCell(withClass: CardDetailHeaderView.self)
            self.headerModel.isFamilyOpen = self.isFamilyOpen
            cell.headerModel = self.headerModel
            cell.sendGiftCardBlock = {[weak self] in
                guard let self = self else { return }
                self.bindFamilyCardAction()
            }
            cell.jumpSubCardBlcok = {[weak self] certificateCode in
                guard let self = self else { return }
                let cardsDetailVC = CardDetailController()
                cardsDetailVC.viewModel.certificateCode =  certificateCode
                cardsDetailVC.viewModel.accountType = self.headerModel.accountType
                cardsDetailVC.resignRefreshBlock = { [weak self] in
                    guard let self = self else { return }
                    self.viewModel.selIndex = 0
                    self.filterButton = nil
                    self.baseLoginSucessDataRefresh()
                }
                QLink.link(cardsDetailVC)
            }
            return cell
        } else if indexPath.section == 1 {
            let cell = tableView.dequeueReusableCell(withClass: CardDetailBarCell.self)
            cell.codeNumber = self.headerModel.certificateCode
            return cell
        } else if indexPath.section == 2 {
            let cell = tableView.dequeueReusableCell(withClass: CardUseRuleCell.self)
            cell.ruleLabel.text = self.headerModel.content
            cell.ruleLabel.si.lineHeight(20)
            return cell
        } else if indexPath.section == 3 {
            //按钮列表
            let cell = tableView.dequeueReusableCell(withClass: CardButtonsListTableViewCell.self)
            cell.popList = popList
            cell.btClickBlock = { [weak self] popType in
                //点击事件
                guard let self = self else { return }
                //            DebugLogTool.sprint(popType.rawValue)
                if popType == .record { // 操作记录查询
                    if self.headerModel.detailQueryMode == .PRIMARY_QUERY_SUB {
                        let recordsVC = FamilyCardOperationController()
                        recordsVC.viewModel.certificateCode = self.viewModel.certificateCode
                        self.navigationController?.pushViewController(recordsVC, animated: true)
                    } else {
                        let recordsVC = CardOperationRecordsController()
                        recordsVC.viewModel.certificateCode = self.viewModel.certificateCode
                        self.navigationController?.pushViewController(recordsVC, animated: true)
                    }
                } else if popType == .openFamily {
                    self.bindFamilyCardAction()
                } else if popType == .changeLimit {
                    self.changeLimitFamilyCardAction()
                } else {
                    if self.headerModel.certificateType == .ELECTRONIC_CARD {
                        if popType == .loss {
                            QToast(message: "该卡为电子卡，不支持挂失")
                            return
                        } else if popType == .unbound {
                            QToast(message: "该卡为电子卡，不支持解绑")
                            return
                        }
                    }
                    if popType == .reSign {
                        self.viewModel.fetchFamilyCancleCheck(primaryCertificateCode: self.headerModel.primaryCertificateCode) {
                            let smsAlert = SMSCodeActionAlert()
                            smsAlert.accountType = self.viewModel.accountType
                            smsAlert.cardDetailPopType = popType
                            smsAlert.cardNumber = self.viewModel.certificateCode
                            smsAlert.show()
                        }
                    } else {
                        let smsAlert = SMSCodeActionAlert()
                        smsAlert.accountType = self.viewModel.accountType
                        smsAlert.cardDetailPopType = popType
                        smsAlert.cardNumber = self.viewModel.certificateCode
                        smsAlert.show()
                    }
                }
            }
            return cell
        }
        if listArray.count == 0 {
            let cell = tableView.dequeueReusableCell(withClass: CardCostNoDataCell.self)
            return cell
        } else {
            let cell = tableView.dequeueReusableCell(withClass: CardDetailCell.self)
            if listArray.count > indexPath.row {
                cell.model = listArray[indexPath.row]
            }
            return cell
        }
    }
    
    func tableView(_ tableView: UITableView, heightForHeaderInSection section: Int) -> CGFloat {
        if section == 0 {
            return QHeightZero
        }
        if section == 1 || section == 3 {
            return QHeightZero
        } else if section == 2 {
            if self.headerModel.content.count > 0 {
                return 20
            } else {
                return 0
            }
            
        }
        return 8 + 21 + 8
    }
    
    func tableView(_ tableView: UITableView, heightForFooterInSection section: Int) -> CGFloat {
        return QHeightZero
        //        return section == 3 ? popList.count > 2 ? 20 : 0 : QHeightZero
    }
    
    func tableView(_ tableView: UITableView, heightForRowAt indexPath: IndexPath) -> CGFloat {
        
        if indexPath.section == 1 {
            if self.headerModel.certificateCode.count > 0 {
                return CardDetailBarCell.viewHeight()
            } else {
                return 0
            }
        } else if indexPath.section == 2 {
            
            if isOpenRule {
                return self.headerModel.cell_height
            }else{
                return 0
            }
        } else if indexPath.section == 3 {
            if isOpenFunc {
                return UITableView.automaticDimension
            } else {
                return 40.fit + 16
            }
        } else {
            return UITableView.automaticDimension
        }
    }
    
    func tableView(_ tableView: UITableView, viewForHeaderInSection section: Int) -> UIView? {
        if section == 1 || section == 3 || section == 0 {
            return nil
        } else if section == 2 {
            let view = UIView()
            let button = UIButton().then { button in
                button.qk.setProperty(font: .xRegular(12), title: "使用规则", fontColor: .x333333)
                button.setImage(EFIconFontSisypheTool.imageIconFont(.iconArrowDown, 14, .adapterColor("#333333", 0.3)), for: .normal)
                button.setImage(EFIconFontSisypheTool.imageIconFont(.iconArrowUp, 14, .adapterColor("#333333", 0.3)), for: .selected)
                button.addTarget(self, action: #selector(openRuleClick), for: .touchUpInside)
                button.isSelected = isOpenRule
            }
            view.addSubview(button)
            button.snp.makeConstraints { make in
                make.right.equalTo(-kMargin)
                make.top.equalToSuperview()
                make.height.equalTo(20)
            }
            button.si.imagePosition(at: .right, space: 6)
            return view
        }
        let view = UIView()
        let label = UILabel.label(.xMedium(15), textColor: .x333333, text: "")
        if self.headerModel.accountLevel == .familyCard {
            label.text = "消费明细"
        } else {
            label.text = "余额明细"
        }
        view.addSubview(label)
        label.snp.remakeConstraints { make in
            make.left.equalTo(kMargin)
            if self.headerModel.content.count > 0 {
                make.top.equalTo(8)
            } else {
                make.top.equalTo(10)
            }
        }
        
        if self.headerModel.cardType == .PREPAID_CARD && self.headerModel.accountLevel == .mainCard && self.headerModel.subValueCardDetailDTOList.count > 0 && self.isFamilyOpen {
            if let filterView = self.filterButton {
                view.addSubview(filterView)
                filterView.snp.makeConstraints { make in
                    make.right.equalTo(-16)
                    make.centerY.equalTo(label)
                    make.height.height.equalTo(30)
                }
            } else {
                let filterButton = CardArrowButton()
                filterButton.addGestureRecognizer(UITapGestureRecognizer.init(target: self, action: #selector(filterClick)))
                view.addSubview(filterButton)
                filterButton.snp.makeConstraints { make in
                    make.right.equalTo(-16)
                    make.centerY.equalTo(label)
                    make.height.height.equalTo(30)
                }
                self.filterButton = filterButton
            }
        }
        
        return view
    }
    
    func tableView(_ tableView: UITableView, viewForFooterInSection section: Int) -> UIView? {
        return nil
        //        if section == 3 {
        //            let footer = tableView.dequeueReusableHeaderFooterView(withClass: CardButtonsListSectionFooter.self)
        //            footer.showBt.isSelected = isOpenFunc
        //            //TODO: 点击回调
        //            footer.clickBlock = { [weak self] in
        //                guard let `self` = self else { return }
        ////                self.customTableView.reloadSections([2], with: .none)
        //                self.customTableView.beginUpdates()
        //                self.isOpenFunc = !self.isOpenFunc
        //                self.customTableView.endUpdates()
        //            }
        //            return popList.count > 2 ? footer : nil
        //        } else {
        //            return nil
        //        }
    }
    
    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        
        tableView.deselectRow(at: indexPath, animated: true)
        
    }
}

class CardArrowButton: UIView {
    lazy var arrowImageView = UIImageView().then { view in
        view.image = UIImage.init(named: "card_filter_arrow_down")
    }
    
    lazy var titleLabel = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(14), title: "全部", fontColor: .adapterColor("#DFA450"))
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        layoutUI()
    }
    
    func layoutUI() {
        self.isUserInteractionEnabled = true
        addSubviews([arrowImageView, titleLabel])
        arrowImageView.snp.makeConstraints { make in
            make.right.equalToSuperview()
            make.width.height.equalTo(10)
            make.centerY.equalToSuperview()
        }
        
        titleLabel.snp.makeConstraints { make in
            make.right.equalTo(arrowImageView.snp.left).offset(-4)
            make.centerY.equalTo(arrowImageView)
            make.left.equalToSuperview()
        }
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}
