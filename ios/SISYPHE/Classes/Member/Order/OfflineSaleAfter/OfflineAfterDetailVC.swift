//
//  OfflineAfterDetailVC.swift
//  SISYPHE
//
//  Created by Link on 2023/2/28.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//


import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QHeightStatus
import let SiSYPHEBase.QHeightZero
import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QNotification
import let SiSYPHEBase.QWidthScreen
import UIKit

enum OfflineAfterSection: Int {
    case top = 0 // 头部
    case refund // 退款
    case goods // 商品
    case addtion // 商品
    case gifts // 商品
    case orderTitle // 订单标题
    case afterInfo // 退款订单信息
    case refundType // 退款方式
    case orderNo // 原订单号
    case station // 站点
    case none // 未知
}
/// 线下售后详情
class OfflineAfterDetailVC: SBaseViewController {
    /// 售后订单编号
    var afterSaleOrderCode = ""
    let viewModel = OfflineAfterVModel()
    override func viewDidLoad() {
        super.viewDidLoad()
        viewLayout()
        bindViewModel()
        QNotification.addObserver(self, selector: #selector(refresh), name: QNotificationKey.orderFresh.name, object: nil)
    }
    
    override func baseLoginSucessDataRefresh() {
        self.refresh()
    }

    @objc func refresh() {
        self.viewModel.afterDetail()
    }

    deinit {
        QNotification.removeObserver(self)
    }

    // MARK: - bindViewModel
    func bindViewModel() {
        customTableView.register(cellWithClass: OfflineAfterDetailTopCell.self)
        customTableView.register(cellWithClass: OfflineOrderDetailGoodsCell.self)
        customTableView.register(cellWithClass: QStyleCell.self)
        customTableView.register(cellWithClass: QAfterDetailTitleCell.self)
//        customTableView.register(cellWithClass: QAfterDetailSegmentTitleCell.self)
        customTableView.register(cellWithClass: OfflineOrderCardCell.self)
        customTableView.register(cellWithClass: OfflineAfterOrderDetailInfoCell.self)
        customTableView.register(cellWithClass: OfflineOrderPayInfoCell.self)
        customTableView.register(cellWithClass: IndexEmptyCell.self)

        viewModel.afterId = afterSaleOrderCode
        viewModel.afterModel.skip(1).subscribe(onNext: {[weak self] (model) in
            guard let self = self else { return }
            if model == nil {
                self.navBarView.noNetwork = true
                return
            }
            self.navBarView.noNetwork = false
            self.customTableView.reloadData()

        }, onError: nil, onCompleted: nil, onDisposed: nil).disposed(by: rx.disposeBag)
        viewModel.resultObject.subscribe(onNext: { (action) in
//            guard let self = self else { return }
            switch action {
            case .toast(let message):
                QToast(message: message)
            case .next:
                QNotification.post(name: QNotificationKey.orderFresh.name, object: nil)//订单详情
            case .refresh:
                QNotification.post(name: QNotificationKey.orderFresh.name, object: nil)//订单详情

            default:
                break
            }
        }, onError: nil, onCompleted: nil, onDisposed: nil).disposed(by: rx.disposeBag)
    }

    // MARK: - viewLayout
    func viewLayout() {
        self.isHiddenCustomNavBarView = true
        self.view.addSubview(self.customTableView)
        self.customTableView.snp.makeConstraints { (make) in
            make.edges.equalToSuperview()
        }
        self.view.addSubview(navBarView)
        self.navBarView.scrollView = self.customTableView
        self.navBarView.scrollLopHeight = (196-44 + QHeightStatus)
        self.navBarView.snp.makeConstraints { (make) in
            make.left.right.top.equalToSuperview()
            make.height.equalTo(NavBarHeight)
        }
    }
    override func rightAction() {
        SobotKit.openChat(from: self, sender: self.viewModel.afterModel.value)
    }
    override var preferredStatusBarStyle: UIStatusBarStyle {
        if self.navBarView.viewBarStyle {
            return .default
        }
        return .lightContent
    }
    // MARK: - lazy properties
    lazy var navBarView: QOrderNavBarView = QOrderNavBarView().then { (navbarView) in
        navbarView.titleLabel.text = "售后详情"
        navbarView.leftButton.rx.tap.subscribe {[weak self] (_) in
            guard let self = self else { return }
            QLink.dismiss()
        }.disposed(by: rx.disposeBag)
        navbarView.rightButton.rx.tap.subscribe {[weak self] (_) in
            guard let self = self else { return }
            self.rightAction()
        }.disposed(by: rx.disposeBag)
    }

    lazy var customTableView: UITableView = {
        let view = UITableView(frame: .zero, style: .grouped)
        view.si.tableViewDefault()
        view.separatorStyle = .none
        view.si.bottomView()
        view.si.headerView()
        view.delegate = self
        view.dataSource = self
        view.backgroundColor = .xFAFAFA
        view.contentInset = UIEdgeInsets(top: 0, left: 0, bottom: 0, right: 0)
        view.bounces = false
        return view
    }()

    // MARK: - system
    override func viewWillAppear(_ animated: Bool) {
        super.viewWillAppear(animated)
        viewModel.afterDetail()
    }

    override func viewWillDisappear(_ animated: Bool) {
        super.viewWillDisappear(animated)
    }
    
    lazy var payTypeHeaderSection = UIView().then { view in
        view.frame = CGRect(x: 0, y: 0, width: QWidthScreen, height: 32.5)
        view.backgroundColor = .white
        let lineView = UIView.init(frame: CGRect(x: 16, y: 0, width: QWidthScreen-32, height: 1))
        lineView.backgroundColor = .xF0F0F0
        let titleLabel = UILabel.init(frame: CGRect(x: 16, y: 9.5, width: 200, height: 22))
        titleLabel.qk.setProperty(font: .xRegular(14), title: "退款方式", fontColor: .black)
        view.addSubviews([lineView,titleLabel])
    }
    
    lazy var additionHeaderSection = OrderDetailHeaderTitleSection().then { view in
        view.titleLabel.text = "附加商品"
        view.backgroundColor = .white
        view.frame = CGRect(x: 0, y: 0, width: QWidthScreen, height: 34)
    }
    
    lazy var giftHeaderSection = OrderDetailHeaderTitleSection().then { view in
        view.titleLabel.text = "赠品"
        view.backgroundColor = .white
        view.frame = CGRect(x: 0, y: 0, width: QWidthScreen, height: 34)
    }
}

extension OfflineAfterDetailVC: UITableViewDataSource, UITableViewDelegate {
    func numberOfSections(in tableView: UITableView) -> Int {
        if self.viewModel.afterModel.value != nil {
            return 10
        }
        return 0
    }

    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        let sectionType = OfflineAfterSection.init(rawValue: section) ?? OfflineAfterSection.none
        let model = self.viewModel.afterModel.value!
        switch sectionType {
        case .goods:
            if model.isCard {
                return model.askCardList.count
            }
            return model.goodsList.count
        case .addtion:
            return model.additionalList.count
        case .gifts:
            return model.giftList.count
        case .afterInfo:
            return 3
        case .refundType:
            return model.returnPayInfoList.count
        case .orderNo:
            return 2
        default:
            break
        }
        return 1
    }

    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let sectionType = OfflineAfterSection.init(rawValue: indexPath.section) ?? OfflineAfterSection.none
        let model = self.viewModel.afterModel.value!
        switch sectionType {
        case .top:
            let cell = tableView.dequeueReusableCell(withClass: OfflineAfterDetailTopCell.self)
            cell.selectionStyle = .none
            cell.model = model
            return cell
        case .refund:
            let cell = tableView.dequeueReusableCell(withClass: QStyleCell.self)
            cell.titleLabel.font = .xRegular(14)
            cell.titleLabel.textColor = .black
            cell.topSpace = 16
            cell.bottomSpace = 16
            cell.detailLabel.font = .sBold14
            cell.detailLabel.textColor = .xC50000
            cell.selectionStyle = .none
            cell.style = .normal
            cell.titleLabel.text = "实际退款金额"
            cell.lineView.isHidden = true
            let priceText = "¥ " + model.actualProductRefundAmount.priceString
            let attr = NSMutableAttributedString(string: priceText )
            attr.addAttribute(.font, value: UIFont.sBold12, range: NSRange(location: 0, length: 1))
            cell.detailLabel.attributedText = attr
            return cell
        case .goods:
            if model.isCard {
//                let cell = tableView.dequeueReusableCell(withClass: OfflineOrderCardCell.self)
//                let model = model.askCardList[indexPath.row]
//                cell.model = model
//                return cell
                let model = model.askCardList[indexPath.row]
                let cell = tableView.dequeueReusableCell(withClass: OfflineOrderDetailGoodsCell.self)
                cell.model = model.coverToGoodsItem()
                cell.cellType = .package
                return cell
            }else{
                let goods = model.goodsList[indexPath.row]
                let cell = tableView.dequeueReusableCell(withClass: OfflineOrderDetailGoodsCell.self)
                cell.model = goods
                cell.cellType = .package
                return cell
            }
        case .addtion:
            let cell = tableView.dequeueReusableCell(withClass: OfflineOrderDetailGoodsCell.self)
            let model = model.additionalList[indexPath.row]
            cell.model = model
            cell.cellType = .addition
            return cell
        case .gifts:
            let cell = tableView.dequeueReusableCell(withClass: OfflineOrderDetailGoodsCell.self)
            let model = model.giftList[indexPath.row]
            cell.model = model
            cell.cellType = .gift
            return cell
        case .orderTitle:// 订单标题
            let cell = tableView.dequeueReusableCell(withClass: QAfterDetailTitleCell.self)
            return cell
        case .afterInfo:// 退款订单信息
            let type = OfflineAfterOrderDetailInfoType.init(rawValue: indexPath.row) ?? .none
            let cell = tableView.dequeueReusableCell(withClass: OfflineAfterOrderDetailInfoCell.self)
            cell.model = model
            cell.infoType = type
            return cell
        case .refundType:
            let cell = tableView.dequeueReusableCell(withClass: OfflineOrderPayInfoCell.self)
            cell.model = model.returnPayInfoList[indexPath.row]
            cell.isLast = model.returnPayInfoList.count-1 == indexPath.row
            return cell
        case .orderNo:
            let type = OfflineAfterOrderDetailInfoType.init(rawValue: indexPath.row+100) ?? .none
            let cell = tableView.dequeueReusableCell(withClass: OfflineAfterOrderDetailInfoCell.self)
            cell.model = model
            cell.infoType = type
            return cell
        case .station:
            let cell = tableView.dequeueReusableCell(withClass: OfflineAfterOrderDetailInfoCell.self)
            cell.model = model
            cell.infoType = .station
            return cell
        default:
            break
        }
        let cell = tableView.dequeueReusableCell(withClass: IndexEmptyCell.self)
        return cell
    }
    
    func tableView(_ tableView: UITableView, heightForRowAt indexPath: IndexPath) -> CGFloat {
        
        return UITableView.automaticDimension
    }

    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        let model = self.viewModel.afterModel.value!
        let sectionType = OfflineAfterSection.init(rawValue: indexPath.section) ?? OfflineAfterSection.none
        if sectionType == .afterInfo {
            if indexPath.row == 0 { // 售后订单号
                let pastboard = UIPasteboard.general
                pastboard.string = model.afterSaleOrderCode
                QToast(message: "拷贝成功")
            }
        } else if sectionType == .orderNo { // 原订单号
            if indexPath.row == 0 { // 订单号
                let pastboard = UIPasteboard.general
                pastboard.string = model.sourceOrderCode
                QToast(message: "拷贝成功")
            }
        } else if sectionType == .goods || sectionType == .addtion || sectionType == .gifts {
            var goodItem: OfflineGoodsModel
            if sectionType == .goods {
                if model.isCard {
                    goodItem = model.askCardList[indexPath.row].coverToGoodsItem()
                }else{
                    goodItem = model.goodsList[indexPath.row]
                }
            } else if sectionType == .addtion {
                goodItem = model.additionalList[indexPath.row]
            } else if sectionType == .gifts {
                goodItem = model.giftList[indexPath.row]
            } else{
                return
            }
            
            if goodItem.firstCategory != .BK && goodItem.firstCategory != .BA {
                return
            }
            if goodItem.firstCategory == .BK && goodItem.territoryCode == "01"{
                // 跳转少儿图书
                goodItem.skuType = 4
            }
            let vcModel = GoodsLinkModel(spuType: goodItem.skuType, spuCode: goodItem.spuCode, sourcePage: "售后订单详情页")
            QLink.linkGoodsVC(from: vcModel)
        }
    }
    
    func tableView(_ tableView: UITableView, viewForHeaderInSection section: Int) -> UIView? {
        let sectionType = OfflineAfterSection.init(rawValue: section) ?? OfflineAfterSection.none
        if sectionType == .goods {
            let model = self.viewModel.afterModel.value!
            let headerView = UIView()
            let bottomView = UIView()
            bottomView.backgroundColor = UIColor.white
            headerView.addSubview(bottomView)
            bottomView.snp.makeConstraints { make in
                make.left.bottom.right.equalToSuperview()
                if model.isCard {
                    make.height.equalTo(8)
                }else{
                    make.height.equalTo(16)
                }
            }
            return headerView
        } else if sectionType == .refundType {
            let model = self.viewModel.afterModel.value!
            if model.returnPayInfoList.count != 0 {
                return payTypeHeaderSection
            }
        } else if sectionType == .addtion {
            return self.additionHeaderSection
        } else if sectionType == .gifts {
            return self.giftHeaderSection
        }
        return nil
    }

    func tableView(_ tableView: UITableView, heightForHeaderInSection section: Int) -> CGFloat {
        let sectionType = OfflineAfterSection.init(rawValue: section) ?? OfflineAfterSection.none
        if sectionType == .refund || sectionType == .orderTitle { // 退款金额
            return 8
        } else if sectionType == .goods { // 商品列表
            let model = self.viewModel.afterModel.value!
            if model.isCard {
                return 8 + 8
            }
            return 16 + 8
        } else if sectionType == .refundType {
            let model = self.viewModel.afterModel.value!
            if model.returnPayInfoList.count != 0 {
                return payTypeHeaderSection.height
            }
        } else if sectionType == .addtion {
            let model = self.viewModel.afterModel.value!
            if model.additionalList.count > 0 {
                return self.giftHeaderSection.height
            }
        } else if sectionType == .gifts {
            let model = self.viewModel.afterModel.value!
            if model.giftList.count > 0 {
                return self.payTypeHeaderSection.height
            }
        }

        return QHeightZero
    }
}
