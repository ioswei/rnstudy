//
//  CardsListController.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2022/4/7.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import enum SiSYPHEBase.VerticalAlignment
import let SiSYPHEBase.QHeightBottom
import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QNotification
import let SiSYPHEBase.QWidthScreen

import RxCocoa
import GKPageScrollView
import JXSegmentedView
import UIKit

import Then

class CardsListController: SBaseViewController {
    
    /// 进入页面是否展示绑定新卡弹窗
    var showAddCardPopView : Bool = false {
        didSet{
            if showAddCardPopView {
                self.bindPopView.show()
            }
        }
    }
    
    var isSingleAddCard: Bool = true {
        didSet {
            self.addCardButtonDisplay(single: self.isSingleAddCard)
        }
    }
    //    var isGiftCardRefresh = false
    let footerHeight: CGFloat = QHeightBottom + 44 + 26
    lazy var pageScrollView = GKPageScrollView(delegate: self).then { scrollView in
        scrollView.backgroundColor = .xFAFAFA
        scrollView.mainTableView.backgroundColor = .xFAFAFA
        scrollView.isLazyLoadList = true
        scrollView.ceilPointHeight = NavBarHeight + 42
        scrollView.isAllowListRefresh = false
        scrollView.mainTableView.bounces = false
        
        scrollView.addSubview(self.cardsSkeletonView)
        self.cardsSkeletonView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
    }
    lazy var headerView = CardListHeaderView().then { headerView in
        headerView.addSubview(self.segmentedView)
        headerView.total = 0
        headerView.directionsBlock = { [weak self] in
            guard let self = self else { return }
            let webVC = QWebVC()
            webVC.naviTitle = R.string.localizable.userRuleCardsUseIntroduceTitle()
            webVC.urlString = QWebUrl.cardsUseIntroduce
            self.navigationController?.pushViewController(webVC, animated: true)
        }
        self.segmentedView.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.height.equalTo(42)
            make.bottom.equalToSuperview().offset(-2.5)
        }
    }
    /// 绑卡弹窗
    lazy var bindPopView: CardBindChosePopView = CardBindChosePopView().then { cardPop in
        cardPop.clickAction = {[weak self] index in
            guard let self = self else { return }
            if index == 0 {
                //添加新卡(卡号)
                AddNewCardAlert().show()
            } else {
                //添加电子卡(兑换码)
                ExchangeCodeAlert().show()
            }
        }
    }
    
    /// 亲情卡介绍弹窗
    lazy var introducePopView = CardIntroducePopView().then { view in
        view.clickOpenAction = {  [weak self] in
            guard let self = self else { return }
            self.openFamilyAction()
        }
        
        view.introduceAction = {  [weak self] in
            guard let self = self else { return }
            self.introduceFamilyWeb()
        }
    }
    
    lazy var footerView = UIView().then { view in
        view.frame = CGRect.init(x: 0, y: 0, width: QWidthScreen, height: self.footerHeight)
        view.backgroundColor = .white
        view.si.addTopShadow(color: UIColor.adapterColor("#6B6B6B", 0.15), shadowPathRect: CGRect(x: 0, y: -2, width: QWidthScreen, height: 8), shadowRadius: 8, shadowOpacity: 1)
        
        view.addSubview(self.addCardButton)
        self.addCardButton.snp.makeConstraints { make in
            make.left.equalTo(16)
            make.height.equalTo(44)
            make.top.equalTo(13)
        }
        self.addCardButton.si.imagePosition(at: .left, space: 4)
        
        view.addSubview(self.codeCardButton)
        self.codeCardButton.snp.makeConstraints { make in
            make.left.equalTo(self.addCardButton.snp.right).offset(24)
            make.right.equalTo(-16)
            make.top.width.height.equalTo(self.addCardButton)
        }
        self.codeCardButton.si.imagePosition(at: .left, space: 4)
    }
    
    lazy var addCardButton = UIButton().then { button in
        button.setTitle("赠送亲情卡", for: .normal)
        button.setTitleColor(.x046626, for: .normal)
        button.titleLabel?.font = UIFont.xRegular(14)
        button.layer.cornerRadius = 4
        button.backgroundColor = .white
        button.layer.borderColor = UIColor.x046626.cgColor
        button.layer.borderWidth = 1
        button.setImage(R.image.family_card_button_img(), for: .normal)
        button.contentVerticalAlignment = .center
        button.contentHorizontalAlignment = .center
        button.tag = 1
        button.addTarget(self, action: #selector(addCardButtonAction(button:)), for: .touchUpInside)
        button.addSubview(cardRedLabel)
        cardRedLabel.snp.makeConstraints { make in
            make.top.right.equalToSuperview()
            make.height.equalTo(16)
            make.width.equalTo(20)
        }
    }
    
    lazy var codeCardButton = UIButton().then { button in
        button.setTitle("绑定新卡", for: .normal)
        button.setTitleColor(.x046626, for: .normal)
        button.titleLabel?.font = UIFont.xRegular(14)
        button.layer.cornerRadius = 4
        button.backgroundColor = .white
        button.layer.borderColor = UIColor.x046626.cgColor
        button.layer.borderWidth = 1
        button.setImage(R.image.store_card_button_img(), for: .normal)
        button.contentVerticalAlignment = .center
        button.contentHorizontalAlignment = .center
        button.tag = 2
        button.addTarget(self, action: #selector(addCardButtonAction(button:)), for: .touchUpInside)
    }
    
    lazy var errorEmptyScrollView: UIScrollView = {
        let backgoundScrollView = UIScrollView()
        backgoundScrollView.showsVerticalScrollIndicator = false
        backgoundScrollView.bounces = false
        backgoundScrollView.backgroundColor = .xFAFAFA
        backgoundScrollView.addEmptyDataSet(backgoundScrollView)
        backgoundScrollView.contentInsetAdjustmentBehavior = .never
        backgoundScrollView.isHidden = true
        return backgoundScrollView
    }()
    
    // 飘红
    lazy var cardRedLabel = UILabel().then { label in
        label.backgroundColor = .xE91331
        label.font = .xMedium(9)
        label.textColor = .white
        label.textAlignment = .center
        label.isHidden = true
    }
    
    private let listTypes: [CardType] = [.PREPAID_CARD, .GIFT_CARD]
    private let dataSource = JXSegmentedTitleDataSource()
    lazy var cardsSkeletonView = CardsListSkeletonView().then { skeletonView in
        skeletonView.isHidden = true
    }
    lazy var segmentedView = JXSegmentedView().then { segmentedView in
        segmentedView.contentEdgeInsetLeft = 16
        segmentedView.contentEdgeInsetRight = 16
        segmentedView.backgroundColor = .white
        dataSource.titles = self.listTypes.map({ $0.description })
        dataSource.titleNormalColor = .x7A7A7A
        dataSource.titleSelectedColor = .black
        dataSource.titleSelectedFont = .xMedium(16)
        dataSource.titleNormalFont = .xRegular(16)
        dataSource.itemWidth = (QWidthScreen-32)/2.0
        dataSource.itemSpacing = 0
        segmentedView.dataSource = dataSource
        segmentedView.delegate = self
        
        let indicator = JXSegmentedIndicatorLineView()
        indicator.verticalOffset = 0.5
        indicator.indicatorWidth = (QWidthScreen-32)/2.0
        indicator.indicatorHeight = 2
        indicator.cornerRadius = 1
        indicator.indicatorColor = .white
        segmentedView.indicators = [indicator]
    }
    
    private let reallyDataSource = JXSegmentedTitleDataSource()
    lazy var reallySegmentedView = JXSegmentedView().then { reallySegmentedView in
        reallySegmentedView.contentEdgeInsetLeft = 16
        reallySegmentedView.contentEdgeInsetRight = 16
        reallySegmentedView.frame = CGRect.init(x: 0, y: 0, width: QWidthScreen, height: 2.5)
        reallyDataSource.titles = ["", ""]
        reallyDataSource.itemWidth = (QWidthScreen-32)/2.0
        reallySegmentedView.dataSource = self.reallyDataSource
        reallySegmentedView.delegate = self
        
        let indicator = JXSegmentedIndicatorLineView()
        indicator.verticalOffset = 0.5
        indicator.indicatorWidth = (QWidthScreen-32)/2.0
        indicator.indicatorHeight = 2
        indicator.cornerRadius = 1
        indicator.indicatorColor = .x048726
        reallySegmentedView.indicators = [indicator]
        reallySegmentedView.contentScrollView = self.pageScrollView.listContainerView.scrollView
    }
    
    lazy var childList = [CardType: CardsStoredController]()
    let viewModel = CardViewModel()
    
    override func viewDidLoad() {
        super.viewDidLoad()
        self.pageViewName = "我的卡包"
        self.customTitle = "我的卡包"
        self.customRightTitle = "已购电子卡"
        self.view.backgroundColor = .xFAFAFA
        self.view.insertSubview(self.pageScrollView, belowSubview: self.customNavBarView)
        self.view.insertSubview(self.errorEmptyScrollView, aboveSubview: self.pageScrollView)
        self.view.insertSubview(self.footerView, belowSubview: self.errorEmptyScrollView)
        self.customNavBarView.backgroundColor = .clear
        self.pageScrollView.snp.makeConstraints { maker in
            maker.top.left.right.equalToSuperview()
            maker.bottom.equalTo(-self.footerHeight)
        }
        self.footerView.snp.makeConstraints { make in
            make.left.right.bottom.equalToSuperview()
            make.height.equalTo(self.footerHeight)
        }
        self.errorEmptyScrollView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        self.pageScrollView.reloadData()
        
        self.errorEmptyScrollView.emptyTapBlock =  { [weak self] () in
            guard let self = self else { return }
            self.refresh()
        }
        
        QNotification.addObserver(self, selector: #selector(refresh), name: QNotificationKey.addCardsSuccessRefresh.name, object: nil)
        QNotification.addObserver(self, selector: #selector(refreshGift), name: QNotificationKey.giftCardsSuccessRefresh.name, object: nil)
        
        self.refresh()
    
        /// 更新飘红
        SCViewModel.instance.cardRedList.asDriver().skip(1).drive(onNext: { [weak self](modelList) in
            guard let `self` = self else { return }
            var fristAdd: SCardDataModel?
            for item in modelList {
                if item.type == .firstAdd {
                    fristAdd = item
                    break;
                }
            }
            self.setUpdateCardRed(fristAdd?.text ?? "")
        }).disposed(by: rx.disposeBag)
        /// 获取飘红
        SCViewModel.instance.getCardRedTipRequest()
    }
    
    /// 开通亲情卡事情
    func openFamilyAction() {
        self.viewModel.fetchOpenFamilyCardsList {[weak self] cardList in
            guard let self = self else { return }
            self.introducePopView.dismiss()
            self.bindFamilyPopAction(cardList: cardList)
        }
    }
    
    /// 亲情卡绑定弹窗
    func bindFamilyPopAction(cardList: [CardListModel]) {
        let bindFamilyView = BindFamilyPopView()
        bindFamilyView.addCardAction = {[weak self] in
            guard let self = self else { return }
            self.addCardAction()
        }
        bindFamilyView.introduceAction = { [weak self] in
            guard let self = self else { return }
            self.introduceFamilyWeb()
        }
        
        if cardList.count == 0 {
            bindFamilyView.showNocardPop()
        } else {
            bindFamilyView.cards = cardList
            bindFamilyView.showChoseCardPop()
        }
    }
    
    func introduceFamilyWeb() {
        let webVC = QWebVC()
        webVC.urlString = QWebUrl.useFamilyProtocol
        webVC.naviTitle = "亲情卡使用说明"
        QLink.link(webVC)
    }
    
    func addCardButtonDisplay(single: Bool = true) {
        self.customNavBarView.rightButtonHidden = single
    }
    
    override func baseLoginSucessDataRefresh() {
        self.refresh()
    }
    
    override func rightAction() {
        //        self.view.layoutIfNeeded()
        //        let y = self.pageScrollView.mainTableView.contentSize.height-self.pageScrollView.mainTableView.height
        //        self.pageScrollView.mainTableView.setContentOffset(CGPoint(x: 0, y: y+1), animated: false)
        //        self.pageScrollView.isMainScrollDisabled = true
        //        refreshGift()
        let buyCardVC = BuyElectronicCardController()
        self.navigationController?.pushViewController(buyCardVC)
    }
    
    @objc func refresh() {
        self.cardsSkeletonView.isHidden = false
        self.viewModel.fetchCardsList(refreshBlock: { [weak self] in
            guard let self = self else { return }
            
            self.cardsSkeletonView.isHidden = true
            self.errorEmptyScrollView.isHidden = self.viewModel.networkingRquestCode == .success
            self.errorEmptyScrollView.emptyState = self.viewModel.networkingRquestCode == .netLost ? .lost : .faild
            //            self.errorEmptyScrollView.emptyState = ((self.viewModel.networkingRquestCode == .netLost ? .lost : .faild), { [weak self] () in
            //                guard let self = self else { return }
            //                self.refresh()
            //            })
            guard self.viewModel.networkingRquestCode == .success else { return }
            
            //处理数据
            var prepaidSegmentTitle = CardType.PREPAID_CARD.description
            if self.viewModel.prepaidListModel.count > 0 {
                prepaidSegmentTitle = prepaidSegmentTitle + " (\(self.viewModel.prepaidListModel.count))"
            }
            var giftSegmentTitle = CardType.GIFT_CARD.description
            if self.viewModel.giftListModel.count > 0 {
                giftSegmentTitle = giftSegmentTitle + " (\(self.viewModel.giftListModel.count))"
            }
            self.dataSource.titles = [prepaidSegmentTitle, giftSegmentTitle]
            self.segmentedView.reloadData()
            self.pageScrollView.reloadData()
            self.headerView.isOpenFamily = self.viewModel.familySwitch
            
            if !self.viewModel.familySwitch {
                self.addCardButton.isHidden = true
                self.codeCardButton.snp.remakeConstraints { make in
                    make.left.equalTo(16)
                    make.right.equalTo(-16)
                    make.top.height.equalTo(self.addCardButton)
                }
                self.codeCardButton.si.imagePosition(at: .left, space: 4)
            } else {
                self.addCardButton.isHidden = false
                self.codeCardButton.snp.remakeConstraints { make in
                    make.left.equalTo(self.addCardButton.snp.right).offset(24)
                    make.right.equalTo(-16)
                    make.top.width.height.equalTo(self.addCardButton)
                }
                self.codeCardButton.si.imagePosition(at: .left, space: 4)
            }
        })
        
        self.viewModel.queryUserTotalBalance { model in
            self.headerView.total = model.totalBalance.double() ?? 0
        }
    }
    
    @objc func refreshGift() {
        //        DispatchQueue.main.asyncAfter(deadline: DispatchTime.now() + Double(Int64(0.25 * Double(NSEC_PER_SEC))) / Double(NSEC_PER_SEC)) {[weak self] in
        //            guard let self = self else { return }
        //            let type = self.listTypes[0]
        //            if let listVC = self.childList[type] {
        //                listVC.scrollToGiftCard()
        //            }
        //        }
        //        
        //        DispatchQueue.main.asyncAfter(deadline: DispatchTime.now() + Double(Int64(1.0 * Double(NSEC_PER_SEC))) / Double(NSEC_PER_SEC)) {[weak self] in
        //            guard let self = self else { return }
        //            self.pageScrollView.isMainScrollDisabled = false
        //        }
        
    }
    
    @objc func addCardButtonAction(button: UIButton) {
        if button.tag == 1 {
            if self.cardRedLabel.isHidden {
                self.openFamilyAction()
            } else { // 第一次添加
                self.cardRedLabel.isHidden = true
                SCViewModel.instance.upReportClickCard(type: .firstAdd)
                self.introducePopView.show()
            }
        } else {
            addCardAction()
        }
    }
    
    /// 绑定新卡
    func addCardAction() {
        if isSingleAddCard {
            //添加新卡(卡号)
            AddNewCardAlert().show()
        } else {
            self.bindPopView.show()
        }
    }
    
    ///更新我的卡包飘红
    func setUpdateCardRed(_ content: String) {
        if content.count > 0 {
            cardRedLabel.isHidden = false
            cardRedLabel.text = content
            let labelWidth = content.si.widthForComment(font: .xMedium(8))
            cardRedLabel.snp.updateConstraints { maker in
                maker.width.equalTo(max(16, labelWidth + 8))
            }
            cardRedLabel.layoutIfNeeded()
            cardRedLabel.si.roundCorners([.topRight,.bottomLeft], radius: 4)
        } else {
            cardRedLabel.isHidden = true
        }
    }
}

extension CardsListController: JXSegmentedViewDelegate {
    func segmentedView(_ segmentedView: JXSegmentedView, didSelectedItemAt index: Int) {
        if segmentedView == self.reallySegmentedView {
            if self.segmentedView.selectedIndex != index {
                self.segmentedView.selectItemAt(index: index)
            }
            pageScrollView.listContainerView.didClickSelectedItem(at: index)
        } else {
            if self.reallySegmentedView.selectedIndex != index {
                self.reallySegmentedView.selectItemAt(index: index)
            }
        }
    }
}

extension CardsListController: GKPageScrollViewDelegate {
    func headerView(in pageScrollView: GKPageScrollView) -> UIView {
        return self.headerView
    }
    
    func segmentedView(in pageScrollView: GKPageScrollView) -> UIView {
        return  self.reallySegmentedView
    }
    
    func numberOfLists(in pageScrollView: GKPageScrollView) -> Int {
        return self.listTypes.count
    }
    
    func pageScrollView(_ pageScrollView: GKPageScrollView,
                        initListAtIndex index: Int) -> GKPageListViewDelegate {
        let type = self.listTypes[index]
        if let listVC = self.childList[type] {
            listVC.viewModel = self.viewModel
            return listVC
        }
        let listVC = CardsStoredController()
        listVC.cardType = self.listTypes[index]
        listVC.viewModel = self.viewModel
        self.childList[type] = listVC
        return listVC
    }
    
    func mainTableViewDidScroll(_ scrollView: UIScrollView, isMainCanScroll: Bool) {
        let offsetY = scrollView.contentOffset.y
        let alpha = offsetY/pageScrollView.ceilPointHeight
        self.customNavBarView.backgroundColor = UIColor.white.withAlphaComponent(alpha <= 0 ? 0 : alpha)
    }
}
