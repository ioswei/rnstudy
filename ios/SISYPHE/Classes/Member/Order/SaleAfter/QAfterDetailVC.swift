//
//  QAfterDetailVC.swift
//  SISYPHE
//
//  Created by 西西弗文化传播有限公司 on 2019/11/22.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//


import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QHeightStatus
import let SiSYPHEBase.QHeightZero
import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QNotification
import UIKit

class QAfterDetailVC: SBaseViewController {
    let viewModel = QSaleAfterVModel()
    var afterId: String?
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
        customTableView.register(cellWithClass: QAfterDetailTopCell.self)
        customTableView.register(cellWithClass: QAfterGoodsSubCell.self)
        customTableView.register(cellWithClass: QStyleCell.self)
        customTableView.register(cellWithClass: QAfterDetailTitleCell.self)
        customTableView.register(cellWithClass: QAfterDetailSegmentTitleCell.self)
        customTableView.register(cellWithClass: QAfterDetailTipCell.self)
        customTableView.register(cellWithClass: QAfterOrderDetailInfoCell.self)
        customTableView.register(cellWithClass: QAfterOrderDetailInfoImagesCell.self)
        customTableView.register(cellWithClass: IndexEmptyCell.self)

        viewModel.afterId = afterId
        viewModel.afterModel.skip(1).subscribe(onNext: {[weak self] (model) in
            guard let self = self else { return }
            if model == nil {
                self.navBarView.noNetwork = true
                return
            }
            self.navBarView.noNetwork = false
            self.customTableView.si.reloadData()

        }, onError: nil, onCompleted: nil, onDisposed: nil).disposed(by: rx.disposeBag)
        viewModel.resultObject.subscribe(onNext: {[weak self] (action) in
            guard let self = self else { return }
            switch action {
            case .toast(let message):
                QToast(message: message)
            case .next:
                QNotification.post(name: QNotificationKey.orderFresh.name, object: nil)//订单详情
            case .refresh:
                QNotification.post(name: QNotificationKey.orderFresh.name, object: nil)//订单详情
            case .failed:
                self.customTableView.si.reloadData(.faild)
                self.navBarView.noNetwork = true
            case .lost:
                self.customTableView.si.reloadData(.lost)
                self.navBarView.noNetwork = true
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
        self.customTableView.emptyTapBlock = {[weak self] in
            self?.refresh()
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
}

extension QAfterDetailVC: UITableViewDataSource, UITableViewDelegate {
    func numberOfSections(in tableView: UITableView) -> Int {
        if self.viewModel.afterModel.value != nil {
            return 5
        }
        return 0
    }

    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        let model = self.viewModel.afterModel.value!
        if section == 2 {
            return  model.showDetailList.count
        } else if section == 4 {
            return 9
        }
        return 1
    }

    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let model = self.viewModel.afterModel.value!
        if indexPath.section == 0 {
            let cell = tableView.dequeueReusableCell(withClass: QAfterDetailTopCell.self)
            cell.selectionStyle = .none
            cell.model = model
            cell.tapHandler = {[weak self] conditions in
                guard let self = self else { return }
                
                if conditions == .aftercancel {
                    self.viewModel.action(type: .aftercancel)
                } else if conditions == .returnedLogistics {
                    let postInfoVC =  QPostInfoVC()
                    postInfoVC.afterId = model.afterSaleOrderCode
                    postInfoVC.afterDetailModel = model
                    QLink.link(postInfoVC)
                } else if conditions == .logistics { //处理物流信息
                    let orderModel = self.viewModel.shipmentModelRelay.value
                    if orderModel.detailsDTOList.count > 1 { //多个配送信息
                        let controller = MyOrderLogisticsListVC()
                        controller.appOrderDeliveryDetailsDTOS = orderModel.detailsDTOList
                        QLink.link(controller)
                    } else if orderModel.detailsDTOList.count == 1{ //1个配送信息

                        if let deliveryModel = orderModel.detailsDTOList.first {

                            if deliveryModel.isLogisticsInfo == true {
                                let controller = MyExpressVC()
                                controller.deliveryModel = deliveryModel
                                QLink.link(controller)
                            } else {
                                let controller = MyExpressUnsendVC()
                                controller.deliveryModel = deliveryModel
                                QLink.link(controller)
                            }
                        }

                    }
                    
                } else if conditions == .recive { //确认收货
                    self.viewModel.afterConfirm()
                }
                
            }
            return cell

        } else if indexPath.section == 1 {
            let cell = tableView.dequeueReusableCell(withClass: QStyleCell.self)
            cell.titleLabel.font = .xRegular(14)
            cell.titleLabel.textColor = .black
            cell.topSpace = 16
            cell.bottomSpace = 16
            cell.detailLabel.font = .sBold14
            cell.detailLabel.textColor = .xC50000
            cell.selectionStyle = .none
            cell.style = .normal
            cell.titleLabel.text = "预计退款金额"
            cell.lineView.isHidden = true

            var actualTotalRefundAmount = ""
            if model.orderStatus == .sucess {
                cell.titleLabel.text = "实际退款金额"
                let price = String(format: "%.2f", (model.actualTotalRefundAmount?.double() ?? 0.00))
                actualTotalRefundAmount = (price)
            } else if  model.orderStatus == .courierReturn ||
                        model.orderStatus == .confirmReturn || model.orderStatus == .unreciveWarehouse ||
                        model.orderStatus == .refunding {
                let price = String(format: "%.2f", (model.actualProductRefundAmount?.double() ?? 0.00)+(model.actualFreightRefundAmount?.double() ?? 0.00))
                actualTotalRefundAmount = "\(price)"
            } else {
                let price = String(format: "%.2f", (model.applyProductRefundAmount?.double() ?? 0.00)+((model.applyFreightRefundAmount?.double() ?? 0.00)))
                actualTotalRefundAmount = "\(price)"
            }
            let priceText = "¥ " + actualTotalRefundAmount

            let attr = NSMutableAttributedString(string: priceText )
            attr.addAttribute(.font, value: UIFont.sBold12, range: NSRange(location: 0, length: 1))
            cell.detailLabel.attributedText = attr

            return cell
        } else if indexPath.section == 2 {
            let goods = model.showDetailList[indexPath.row]
            if goods.isShowSegmentTitle == 0 {
                let cell = tableView.dequeueReusableCell(withClass: QAfterGoodsSubCell.self)
                cell.detail = true
                cell.goodsModel = goods
                return cell
            } else if goods.isShowSegmentTitle ==  1 {
                let cell = tableView.dequeueReusableCell(withClass: QAfterDetailSegmentTitleCell.self)
                cell.gifts = goods.gifts
                return cell
            } else {
                let cell = tableView.dequeueReusableCell(withClass: QAfterDetailTipCell.self)
                cell.isSendBack = false
                return cell
            }
        } else if indexPath.section == 3 {
            let cell = tableView.dequeueReusableCell(withClass: QAfterDetailTitleCell.self)
            return cell
        } else {
            if indexPath.row == 5 {
                let cell = tableView.dequeueReusableCell(withClass: QAfterOrderDetailInfoImagesCell.self)
                cell.viewModel = self.viewModel
                cell.infoType = .afterImage
                return cell
            } else {
                let type = QAfterOrderDetailInfoType.init(rawValue: indexPath.row) ?? .afterImage
                if type == .adress && self.viewModel.afterModel.value?.orderType == .PAY_DIFFERENCE {
                    let cell = tableView.dequeueReusableCell(withClass: IndexEmptyCell.self)
                    return cell
                }else{
                    let cell = tableView.dequeueReusableCell(withClass: QAfterOrderDetailInfoCell.self)
                    cell.viewModel = self.viewModel
                    cell.infoType = type
                    return cell
                }
            }
        }
    }

    func tableView(_ tableView: UITableView, willDisplay cell: UITableViewCell, forRowAt indexPath: IndexPath) {
        if indexPath.section == 0 {
            guard let topCell = cell as? QAfterDetailTopCell else { return }
            topCell.setNeedsLayout()
            topCell.layoutIfNeeded()

            topCell.topBackgoundView.setNeedsLayout()
            topCell.topBackgoundView.layoutIfNeeded()
            topCell.layoutSubviews()
            self.navBarView.styleColor = UIColor.clear
            self.navBarView.scrollLopHeight = topCell.topBackgoundView.height
        }
    }
    
    func tableView(_ tableView: UITableView, heightForRowAt indexPath: IndexPath) -> CGFloat {
        let model = self.viewModel.afterModel.value!
        if indexPath.section == 1 && model.afterSaleType == .replace {
            return 0
        } else {
            return UITableView.automaticDimension
        }
    }

    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        let model = self.viewModel.afterModel.value!
        if indexPath.section == 2 {
            if model.orderType == .PAY_DIFFERENCE {
                return
            }
            let goods = model.showDetailList[indexPath.row]
            
            if goods.isShowSegmentTitle == 0 {
                let vcModel = GoodsLinkModel(spuType: goods.skuType, spuCode: goods.spuCode ?? "")
                QLink.linkGoodsVC(from: vcModel)
            }
        } else if indexPath.section == 4 {
            if indexPath.row == 0 {
                let pastboard = UIPasteboard.general
                pastboard.string = self.viewModel.afterModel.value?.afterSaleOrderCode ?? ""
                QToast(message: "拷贝成功")
            } else if indexPath.row == 6 {
                let pastboard = UIPasteboard.general
                pastboard.string = self.viewModel.afterModel.value?.sourceOrderCode ?? ""
                QToast(message: "拷贝成功")
            }
        }
    }

    func tableView(_ tableView: UITableView, heightForHeaderInSection section: Int) -> CGFloat {
        return QHeightZero
    }

    func tableView(_ tableView: UITableView, heightForFooterInSection section: Int) -> CGFloat {
        let model = self.viewModel.afterModel.value!
        if section == 3 || section == 4 || (section == 1 && model.afterSaleType == .replace) {
            return 0
        }
        return 8
    }
}
