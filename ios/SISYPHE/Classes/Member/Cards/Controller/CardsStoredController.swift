//
//  CardsStoredController.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2022/4/7.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//


import MJRefresh
import GKPageScrollView
import RxCocoa
import SnapKit
import UIKit


class CardsStoredController: SBaseViewController {
    lazy var tableView = UITableView().then { tableView in
        tableView.si.tableViewDefault()
        tableView.separatorStyle = .none
        tableView.contentInset = UIEdgeInsets(top: 0, left: 0,
                                              bottom: 12, right: 0)
        //        tableView.emptyMessage = "暂无卡片，去绑定一张吧"
        tableView.accessibilityValue = kCardsListValue
        tableView.register(cellWithClass: CardsNewListTotalAmountCell.self)
        tableView.register(cellWithClass: FamilyReceiveCardListCell.self)
        tableView.register(cellWithClass: CardsListCell.self)
        tableView.dataSource = self
        tableView.delegate = self
        tableView.bounces = false
    }
    
    var cardType: CardType = .PREPAID_CARD
    var viewModel = CardViewModel() {
        didSet {
            //            tableView.emptyState = (.empty, {})
            tableView.si.reloadDataWithStyle(.empty, "暂无卡片，去绑定一张吧")
        }
    }
    
    private var scrollClosure: ((UIScrollView) -> Void)?
    override func viewDidLoad() {
        super.viewDidLoad()
        view.addSubview(tableView)
        tableView.snp.makeConstraints { maker in
            maker.edges.equalToSuperview()
        }
        view.layoutIfNeeded()
        tableView.layoutIfNeeded()
    }
    
    func scrollToGiftCard() {
        self.tableView.setContentOffset(CGPoint(x: 0, y: self.tableView.contentSize.height-self.tableView.height), animated: true)
    }
    
    /// 跳转详情页面
    func jumpToCardDetail(cardListModel: CardListModel) {
        if cardListModel.signOldCard == true { // 老卡
            viewModel.getOldValueCardFirstEntry(certificateCode: cardListModel.certificateCode) {[weak self] isFirst in
                guard let self = self else { return }
                if isFirst {
                    self.alertOldCardSetInfo(cardListModel: cardListModel)
                }else{
                    let cardsDetailVC = CardDetailController()
                    cardsDetailVC.viewModel.certificateCode = cardListModel.certificateCode
                    cardsDetailVC.viewModel.accountType = cardListModel.accountType
                    QLink.link(cardsDetailVC)
                }
            }
        } else {
            // 点击卡片详情
            let cardsDetailVC = CardDetailController()
            cardsDetailVC.viewModel.certificateCode = cardListModel.certificateCode
            cardsDetailVC.viewModel.accountType = cardListModel.accountType
            QLink.link(cardsDetailVC)
        }
    }
    
    /// 老卡第一次进入信息初始化设置
    func alertOldCardSetInfo(cardListModel: CardListModel) {
        let alertView = OldCardOperationAlert()
        alertView.show(signHadPwd: cardListModel.signHadPwd, cardNumber: cardListModel.certificateCode) {[weak self] in
            guard let self = self else { return }
            //上报第一次进入详情
            self.viewModel.oldValueCardFirstReport(certificateCode: cardListModel.certificateCode)
            // 老卡操作完成
            let cardsDetailVC = CardDetailController()
            cardsDetailVC.viewModel.certificateCode = cardListModel.certificateCode
            cardsDetailVC.viewModel.accountType = cardListModel.accountType
            QLink.link(cardsDetailVC)
        }
    }
}

extension CardsStoredController: UITableViewDataSource, UITableViewDelegate {
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        if cardType == .PREPAID_CARD {
            if viewModel.prepaidListModel.count > 0 || viewModel.familyListModel.count > 0 {
                return viewModel.prepaidListModel.count + 1 + viewModel.familyListModel.count
            }
        } else {
            if viewModel.giftListModel.count > 0 {
                return viewModel.giftListModel.count + 1
            }
        }
        return 0
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        if indexPath.row == 0 {
            let cell = tableView.dequeueReusableCell(withClass: CardsNewListTotalAmountCell.self)
            cell.cardType = cardType
            cell.model = viewModel.balanceModel
            return cell
        } else {
            if cardType == .PREPAID_CARD && viewModel.familyListModel.count > 0 {
                if indexPath.row-1 < viewModel.familyListModel.count {
                    let cell = tableView.dequeueReusableCell(withClass: FamilyReceiveCardListCell.self)
                    cell.cardListModel = viewModel.familyListModel[indexPath.row-1]
                    return cell
                } else {
                    let cell = tableView.dequeueReusableCell(withClass: CardsListCell.self)
                    cell.cardListModel = viewModel.prepaidListModel[indexPath.row-1-viewModel.familyListModel.count]
                    return cell
                }
            } else {
                let cell = tableView.dequeueReusableCell(withClass: CardsListCell.self)
                if let cardListModel = currentCardListModel(indexPath: indexPath) {
                    cell.cardListModel = cardListModel
                }
                return cell
            }
        }
    }
    
    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        if cardType == .PREPAID_CARD && viewModel.familyListModel.count > 0 {
            if indexPath.row-1 < viewModel.familyListModel.count {
                let model = viewModel.familyListModel[indexPath.row-1]
                let date = NSDate().timeIntervalSince1970
                let tempTime: Int64 = Int64(model.expirationTime - date)
                if tempTime <= 0 {
                    QToast(message: "领取失败，赠送已过期")
                    return
                }
                let receviePopView = ReceiveCardAlert()
                receviePopView.model = model
                receviePopView.show()
            } else {
                self.jumpToCardDetail(cardListModel: viewModel.prepaidListModel[indexPath.row-1-viewModel.familyListModel.count])
            }
        } else {
            if let cardListModel = currentCardListModel(indexPath: indexPath) {
                self.jumpToCardDetail(cardListModel: cardListModel)
            }
        }
    }
    
    func currentCardListModel(indexPath: IndexPath) -> CardListModel? {
        let tempIndexRow = indexPath.row - 1
        guard tempIndexRow >= 0 else { return nil }
        if cardType == .PREPAID_CARD {
            if tempIndexRow <= viewModel.prepaidListModel.count - 1 {
                return viewModel.prepaidListModel[tempIndexRow]
            }
        } else {
            if tempIndexRow <= viewModel.giftListModel.count - 1 {
                return viewModel.giftListModel[tempIndexRow]
            }
        }
        return nil
    }
    
    func scrollViewDidScroll(_ scrollView: UIScrollView) {
        scrollClosure?(scrollView)
    }
}

extension CardsStoredController: GKPageListViewDelegate {
    func listView() -> UIView {
        return view
    }
    
    func listScrollView() -> UIScrollView {
        return tableView
    }
    
    func listViewDidScroll(callBack: @escaping (UIScrollView) -> Void) {
        scrollClosure = callBack
    }
}
