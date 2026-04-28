//
//  MyReplaceVC.swift
//  SISYPHE
//
//  Created by AWL on 2022/1/6.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//  填写售后信息 页面


import class RxSwift.Observable
import protocol RxSwift.ReactiveCompatible
import func SiSYPHEBase.QSafeHeightBottom
import let SiSYPHEBase.QHeightZero
import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QNotification
import let SiSYPHEBase.QWidthScreen

import UIKit
enum OrderAfterRefundTypes {
    case singleRefund, batchRefund
    var description: String {
        switch self {
        case .singleRefund:
            return "单个退款"
        case .batchRefund:
            return "批量售后"
        }
    }
}

class MyReplaceVC: SBaseViewController {
    private var afterRefundTypes:  OrderAfterRefundTypes = .singleRefund
    var viewModel = QSaleAfterVModel()
    var orderNo = ""
    var type = QAfterSalesType.refund
    var giftsModels: [QAfterGiftsModel] =  [QAfterGiftsModel]()
    /// 批量售后商品
    var batchGoodsModels: [MyOrderGoodsModel] =  [MyOrderGoodsModel]() {
        didSet {
            if self.batchGoodsModels.count > 1 {
                self.afterRefundTypes = .batchRefund
            } else {
                if let goodsModel = self.batchGoodsModels.first {
                    self.qAfterGoodsModel = goodsModel
                    self.viewModel.userSaleAfterAmountRelay.accept(goodsModel.userSelectAmount)
                }
            }
        }
    }
    var showAfterGoodsModels: [Any] =  [Any]()
    ///单个售后商品
    var qAfterGoodsModel: MyOrderGoodsModel = MyOrderGoodsModel() {
        didSet {
            
            let goodsTitleModel = MyOrderGoodsModel()
            goodsTitleModel.gifts = 0
            goodsTitleModel.isShowSegmentTitle = 1
            //主商品标题
            self.showAfterGoodsModels.append(goodsTitleModel)
            
            //主商品标
            self.showAfterGoodsModels.append(qAfterGoodsModel)
//            qAfterGoodsModel.isLastCell = giftsModels.count > 0
            
            if giftsModels.count > 0 && self.type == .returned {
                //退货页面才展示满赠商品
                //赠品标题
                let goodsGiftTitleModel = MyOrderGoodsModel()
                goodsGiftTitleModel.gifts = 1
                goodsGiftTitleModel.isShowSegmentTitle = 1
                self.showAfterGoodsModels.append(goodsGiftTitleModel)
                
                //赠品
                self.showAfterGoodsModels.append(contentsOf: giftsModels)

            }
        }
    }
    var images = [Any]()
    var selectAfterReasonIndex: Int = -1
    var selectAfterGoodsStatus: OrderAfterGoodsStatus = .unkown
    
    /// 申请退款Cell
    var priceCell: QAfterRepalceEditPriceCell?
    
    override func viewDidLoad() {
        super.viewDidLoad()
        self.viewLayout()
        self.bindViewModel()
    }
    override func rightAction() {
        if self.viewModel.inputObject.value.type == .refund && self.qAfterGoodsModel.orderType != .PAY_DIFFERENCE {
            if self.viewModel.inputObject.value.goodsStatus == .unkown {
                QToast(message: "请选择货物状态")
                return
            }
        }
        let refundTypeObject = self.viewModel.afterSelectRefundTypeObject.value
        if refundTypeObject.content.isEmpty {
            QToast(message: "请选择售后原因")
            return
        }
        if refundTypeObject.editStatus == 1 && self.viewModel.inputObject.value.reason.isEmpty {
            QToast(message: "请填写详细描述")
            return
        }
        
        if self.viewModel.inputObject.value.type == .replace && self.images.count == 0 {
            QToast(message: "请上传图片")
            return
        }
        
        self.viewModel.saveTap.accept(true)
    }
    // MARK: - bindViewModel
    func bindViewModel() {
        customTableView.register(cellWithClass: QAfterTextViewCell.self)
        customTableView.register(cellWithClass: QPhotoCell.self)
        customTableView.register(cellWithClass: OrderDetailInfoCell.self)
        customTableView.register(cellWithClass: QAfterRepalcePriceCell.self)
        customTableView.register(cellWithClass: QafterRepalceResonCell.self)
        customTableView.register(cellWithClass: QAfterGoodsSubCell.self)
        customTableView.register(cellWithClass: MyAfterGoodsInfoCell.self)
        customTableView.register(cellWithClass: MyAfterReplaceStyleCell.self)
        customTableView.register(cellWithClass: QAfterDetailSegmentTitleCell.self)
        customTableView.register(cellWithClass: MyReplaceTipCell.self)
        customTableView.register(cellWithClass: QAfterBatchGoodsCell.self)
        customTableView.register(cellWithClass: QAfterRepalceEditPriceCell.self)
        
        //处理数据
        self.afterReturnedorRefund(cell: UITableViewCell(), type: 0)
        self.viewModel.afterCancelReason(type: (type == QAfterSalesType.refund ? 1 : 2))
        
        self.viewModel.resultObject.subscribe(onNext: { (action) in
            switch action {
            case .toast(let message):
                QToast(message: message)
            case .next:
                QNotification.post(name: QNotificationKey.orderFresh.name, object: nil)//订单列表
                let doneVC = QAfterSubmitDoneViewController()
                QLink.link(doneVC)
            default:
                break
            }
        }, onError: nil, onCompleted: nil, onDisposed: nil).disposed(by: rx.disposeBag)
        
        
        self.viewModel.giftsModelListRelay.asDriver().skip(1).drive(onNext: { [weak self](giftModelList) in
            guard let self = self else { return }
            if Thread.isMainThread {
                self.giftsModels = giftModelList
                self.handleModelData()
            } else {
                DispatchQueue.main.async {
                    self.giftsModels = giftModelList
                    self.handleModelData()
                }
            }
        }).disposed(by: rx.disposeBag)
        self.viewModel.afterSelectRefundTypeList.asDriver().skip(1).drive(onNext: { [weak self](_) in
            guard let self = self else { return }
            if Thread.isMainThread {
                self.customTableView.reloadData()
            } else {
                DispatchQueue.main.async {
                    self.customTableView.reloadData()
                }
            }
        }).disposed(by: rx.disposeBag)
        
        self.viewModel.userSaleAfterAmountRelay.asDriver().skip(1).drive(onNext: { [weak self](count) in
            guard let self = self else { return }
   
            self.viewModel.afterSaleReversedCalculatePrice(orderDetailId: self.qAfterGoodsModel.orderDetailId ?? "",
                                                             quantity: count,
                                                           orderCode: self.orderNo,
                                                           type: self.type)


        }).disposed(by: rx.disposeBag)
        
        
    }
    func handleModelData() {
        
        //处理input数据
        let input = self.viewModel.inputObject.value
        input.orderNo = orderNo
        input.type = type
        input.afterRefundTypes = self.afterRefundTypes
        var goodsModels = [MyOrderGoodsModel]()
        if self.afterRefundTypes == .singleRefund {
            goodsModels.append(qAfterGoodsModel)
        } else {
            goodsModels.append(contentsOf: self.batchGoodsModels)
        }
        
        var giftArray = [QAfterGiftsModel]()
        var couponArray = [QAfterGiftsModel]()
        giftsModels.forEach { giftsModel in
            if giftsModel.productType == .EACH_REACH_GIFT || giftsModel.productType == .REACH_GIFT {//过滤提交接口的激励
                goodsModels.append(giftsModel.goodsModel())
                giftArray.append(giftsModel)
            } else {
                giftsModel.orderDetailV2DTO.skuActivityType = .EXCITATION_GIFT //给激励商品赋值
                couponArray.append(giftsModel)
            }
        }
        input.afterGoodsModel = goodsModels
        self.viewModel.inputObject.accept(input)
        //处理UI显示的数据
        self.showAfterGoodsModels.removeAll()

        
        
        let goodsTitleModel = MyOrderGoodsModel()
        goodsTitleModel.gifts = 0
        goodsTitleModel.isShowSegmentTitle = 1
        //主商品标题
        self.showAfterGoodsModels.append(goodsTitleModel)
        
        //主商品标
        self.showAfterGoodsModels.append(self.qAfterGoodsModel)
//        self.qAfterGoodsModel.isLastCell = self.giftsModels.count > 0
        
        
        if self.type == .returned { //退货
            // 赠品处理
            if giftArray.count > 0 {
                //退货页面才展示满赠商品
                //赠品标题
                let goodsGiftTitleModel = MyOrderGoodsModel()
                goodsGiftTitleModel.gifts = 1
                goodsGiftTitleModel.isShowSegmentTitle = 1
                self.showAfterGoodsModels.append(goodsGiftTitleModel)
                
                //赠品
                self.showAfterGoodsModels.append(contentsOf: giftArray)
            }
            //商品寄回提示
            let goodsGiftsTipModel = MyOrderGoodsModel()
            goodsGiftsTipModel.gifts = 1
            goodsGiftsTipModel.isShowSegmentTitle = 2
            if giftArray.count > 0 && couponArray.count > 0 {
                goodsGiftsTipModel.isMutiGiftExctitionDisplay = true
            } else {
                goodsGiftsTipModel.isMutiGiftExctitionDisplay = false
            }
            self.showAfterGoodsModels.append(goodsGiftsTipModel)
            
            // 激励处理
            if couponArray.count > 0 {
                if giftArray.count == 0 {
                    //赠品标题
                    let goodsGiftTitleModel = MyOrderGoodsModel()
                    goodsGiftTitleModel.gifts = 1
                    goodsGiftTitleModel.isShowSegmentTitle = 1
                    self.showAfterGoodsModels.append(goodsGiftTitleModel)
                }
                
                self.showAfterGoodsModels.append(contentsOf: couponArray)
                
                //激励寄回提示
                let goodsGiftsTipModel = MyOrderGoodsModel()
                goodsGiftsTipModel.gifts = 1
                goodsGiftsTipModel.isShowSegmentTitle = 3
                self.showAfterGoodsModels.append(goodsGiftsTipModel)
                
            }
            
        } else if self.type == .refund {
            
            // 激励处理
            if couponArray.count > 0 {

                //赠品标题
                let goodsGiftTitleModel = MyOrderGoodsModel()
                goodsGiftTitleModel.gifts = 1
                goodsGiftTitleModel.isShowSegmentTitle = 1
                self.showAfterGoodsModels.append(goodsGiftTitleModel)

                self.showAfterGoodsModels.append(contentsOf: couponArray)
                
                //激励寄回提示
                let goodsGiftsTipModel = MyOrderGoodsModel()
                goodsGiftsTipModel.gifts = 1
                goodsGiftsTipModel.isShowSegmentTitle = 3
                self.showAfterGoodsModels.append(goodsGiftsTipModel)
                
            }
        }
        
        self.customTableView.reloadData()
    }
    
    
    // MARK: - viewLayout
    func viewLayout() {
        self.view.backgroundColor = .xFAFAFA
        self.customNavBarView.barRightStyle = .textSingleEdit
        self.customNavBarView.rightButtonHidden = true
        self.customTitle = "填写售后信息"
        self.view.addSubview(customTableView)
        self.customTableView.snp.makeConstraints { (make) in
            make.leading.trailing.bottom.equalToSuperview()
            make.top.equalTo(NavBarHeight)
        }
        self.view.addSubview(self.footerView)
        self.footerView.snp.makeConstraints { make in
            make.left.right.bottom.equalToSuperview()
            make.height.equalTo(self.footerHeight)
        }
    }
    // MARK: - lazy properties
    lazy var customTableView: UITableView = {
        let view = UITableView(frame: .zero, style: .grouped)
        view.si.tableViewDefault()
        view.separatorStyle = .none
        view.si.bottomView()
        view.si.headerView()
        view.delegate = self
        view.dataSource = self
        view.backgroundColor = .xFAFAFA
        view.contentInset = UIEdgeInsets(top: 8, left: 0, bottom: self.footerHeight - 24.0, right: 0)
        return view
    }()
    lazy var footerHeight = QSafeHeightBottom() > 0 ? 108.0 : 92.0
    lazy var footerView = UIView().then { view in
        view.frame = CGRect.init(x: 0, y: 0, width: QWidthScreen, height: self.footerHeight)
        view.backgroundColor = .xFAFAFA
        view.addSubview(self.submitButton)
        self.submitButton.snp.makeConstraints { make in
            make.left.equalTo(16)
            make.right.equalTo(-16)
            make.height.equalTo(44)
            make.top.equalTo(24)
        }
    }
    
    lazy var submitButton = UIButton().then { button in
        button.setTitle("提 交", for: .normal)
        button.setTitleColor(.white, for: .normal)
        button.titleLabel?.font = UIFont.xRegular(14)
        button.layer.cornerRadius = 4
        button.backgroundColor = .x046626
        button.addTarget(self, action: #selector(rightAction), for: .touchUpInside)
    }
}

extension MyReplaceVC: UITableViewDataSource, UITableViewDelegate {
    func numberOfSections(in tableView: UITableView) -> Int {
        return 5
    }
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        if section == 3 {
            return 2
        } else  if section == 0 {
            return self.showAfterGoodsModels.count
        }
        return 1
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let section = indexPath.section
        let row = indexPath.row
        if section == 0 {
            if let  goods = self.showAfterGoodsModels[indexPath.row] as? MyOrderGoodsModel {
                if goods.isShowSegmentTitle == 0 {
                    if self.afterRefundTypes == .batchRefund {
                        let cell = tableView.dequeueReusableCell(withClass: QAfterBatchGoodsCell.self)//商品goods样式(批量处理)
                        cell.goodsList = self.batchGoodsModels
                        return cell
                    } else {
                        let cell = tableView.dequeueReusableCell(withClass: MyAfterGoodsInfoCell.self)//商品goods样式
                        cell.viewModel = viewModel
                        cell.goodsModel = goods
                        return cell
                    }
                } else if goods.isShowSegmentTitle ==  1 {
                    let cell = tableView.dequeueReusableCell(withClass: QAfterDetailSegmentTitleCell.self)//商品文案
                    cell.gifts = goods.gifts
                    return cell
                } else {
                    let cell = tableView.dequeueReusableCell(withClass: MyReplaceTipCell.self)//感叹号提示文案
                    if goods.isShowSegmentTitle == 2 {
                        cell.tipsLabel.text = "为保证售后流程正常进行，请寄回以上商品！"
                    } else if goods.isShowSegmentTitle == 3 {
                        cell.tipsLabel.text = "提交售后申请后，系统将自动回收优惠券"
                    }
                    cell.isMutiGiftExctitionDisplay = goods.isMutiGiftExctitionDisplay
                    return cell
                }
            } else {
                let cell = tableView.dequeueReusableCell(withClass: QAfterGoodsSubCell.self)//赠品商品goods样式
                if let  gifts = self.showAfterGoodsModels[indexPath.row] as? QAfterGiftsModel {
                    cell.giftModel = gifts
                }
                return cell
            }
        } else if section == 1 {
            let cell = tableView.dequeueReusableCell(withClass: MyAfterReplaceStyleCell.self)//售后方式
            if self.qAfterGoodsModel.orderType == .PAY_DIFFERENCE {
                cell.orderType = .PAY_DIFFERENCE
            }
            cell.afterRefundTypes = self.afterRefundTypes
            cell.delegate = self
            cell.goodsStatusView.desLabel.text = self.selectAfterGoodsStatus.description
            return cell
        } else if section == 2 {
            if (self.type == .refund && self.selectAfterGoodsStatus == .unReceived) || self.viewModel.editApplyRefundAmountSwitch == false {
                let cell = tableView.dequeueReusableCell(withClass: QAfterRepalcePriceCell.self)//预计退款金额
                cell.afterRefundTypes = self.afterRefundTypes
                cell.viewModel = viewModel
                return cell
            } else {
                let cell = tableView.dequeueReusableCell(withClass: QAfterRepalceEditPriceCell.self)//预计退款金额
                cell.afterRefundTypes = self.afterRefundTypes
                cell.viewModel = viewModel
                self.priceCell = cell
                cell.didChangeRefundBlock = {[weak self] refundPrice in
                    guard let self = self else { return }
                    self.viewModel.changeRefundAmount = refundPrice
                }
                return cell
            }
        } else if section == 3 {//请选择原因
            
            if row == 1 {
                let cell = tableView.dequeueReusableCell(withClass: QAfterTextViewCell.self)
                cell.textView.rx.didChange.asObservable().subscribe(onNext: { (_) in
                    guard cell.textView.markedTextRange?.isEmpty ?? true else {
                        return
                    }
                    var temp = cell.textView.text ?? ""
                    if temp.count == 0 {
                        cell.bgView.layer.borderColor = UIColor.adapterColor("#CCCCCC").cgColor
                    } else {
                        cell.bgView.layer.borderColor = UIColor.adapterColor("#666666").cgColor
                    }
                    if temp.count > 100 {
                        temp = temp[safe: 0..<100] ?? temp
                        cell.textView.text = temp
                    }
                    cell.countLabel.text = "\(temp.count)/100"
                    let input = self.viewModel.inputObject.value
                    input.reason = temp
                    self.viewModel.inputObject.accept(input)
                }, onError: nil, onCompleted: nil, onDisposed: nil).disposed(by: cell.rx.disposeBag)
                return cell
            } else {
                let cell = tableView.dequeueReusableCell(withClass: QafterRepalceResonCell.self)
                let attr = NSMutableAttributedString(string: "*请选择原因")
                attr.addAttribute(.foregroundColor, value: UIColor.xE91331, range: NSRange(location: 0, length: 1))
                //                attr.addAttribute(.font, value: UIFont.xLight(14), range: NSRange(location: 0, length: attr.length))
                cell.titleLabel.attributedText = attr
                cell.desLabel.text = self.viewModel.afterSelectRefundTypeObject.value.content
                cell.desLabel.textColor = .black
                if self.viewModel.afterSelectRefundTypeObject.value.content.isEmpty {
                    cell.desLabel.text = "请选择"
                    cell.desLabel.textColor = .xC1C1C1
                }
                
                return cell
            }
        } else {
            let cell = tableView.dequeueReusableCell(withClass: QPhotoCell.self)//上传图片
            cell.selectionStyle = .none
            cell.type = self.type
            cell.images = self.images
            cell.didSelected = { add, images, index in
                let input = self.viewModel.inputObject.value
                if add {
                    if index < self.images.count {
                        self.images[index] = images.first!
                    } else {
                        self.images.append(contentsOf: images)
                    }
                } else {
                    if index < self.images.count {
                        self.images.remove(at: index)
                    }
                }
                input.images = self.images
                self.viewModel.inputObject.accept(input)
                self.customTableView.reloadData()
            }
            return cell
        }
    }
    
    
    func tableView(_ tableView: UITableView, heightForRowAt indexPath: IndexPath) -> CGFloat {
        if indexPath.section == 2 {
            if self.type == .replace {
                return 0
            } else {
                if self.viewModel.editApplyRefundAmountSwitch {
                    return 54
                }
            }
        }
        return UITableView.automaticDimension
    }
    func tableView(_ tableView: UITableView, heightForHeaderInSection section: Int) -> CGFloat {
        return QHeightZero
    }
    func tableView(_ tableView: UITableView, heightForFooterInSection section: Int) -> CGFloat {
        
        if self.type == .replace && section == 2 {
            return QHeightZero
        }
        
        return 8
    }
    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        if indexPath.section == 0 && self.afterRefundTypes == .batchRefund && (indexPath.row == 2 || indexPath.row == 1) {
            let goodsListVC = OrderAfterBatchGoodsListVC()
            goodsListVC.goodsList = self.batchGoodsModels
            QLink.link(goodsListVC)
        }
//        else if indexPath.section == 2 {
//            if let cell = self.priceCell {
//                cell.editAction()
//            }
//        }
        else if indexPath.section == 3 {
            if indexPath.row == 0 {
                if self.type == .refund {
                    if self.selectAfterGoodsStatus == .unkown && self.qAfterGoodsModel.orderType != .PAY_DIFFERENCE{
                        QToast(message: "请选择货物状态")
                        return
                    }
                }
                let popView = QAfterCancelView()
                popView.reasons = self.viewModel.afterSelectRefundTypeList.value
                popView.show()
                popView.resultBlock = { [weak self] param in
                    guard let self = self else { return }
                    if let index = param as? Int {
                        if index != -1 {
                            let model = self.viewModel.afterSelectRefundTypeList.value[index]
                            self.viewModel.afterSelectRefundTypeObject.accept(model)
                            self.selectAfterReasonIndex = index
                            tableView.reloadData()
                        }
                    }
                }
                if self.selectAfterReasonIndex != -1 {
                    popView.textEdit.accept(self.selectAfterReasonIndex)
                }
            }
        }
    }
}

extension MyReplaceVC: MyAfterGoodsListCellDelete {
    ///退货退款
    func afterReturnedorRefund(cell: UITableViewCell, type: Int) {
        self.selectAfterReasonIndex = -1
        self.viewModel.afterSelectRefundTypeObject.accept(MyAfterRefundtypeModel())
        
        self.selectAfterGoodsStatus = .unkown
        let input = self.viewModel.inputObject.value
        input.goodsStatus = self.selectAfterGoodsStatus
        self.viewModel.inputObject.accept(input)
        
        if type == 0 {//仅退款
            self.type = .refund
        } else if type == 1 {//退货退款
            self.type = .returned
        } else {
            self.type = .replace
        }
        
        if self.type == .refund || self.type == .returned {
            self.viewModel.afterSaleReversedCalculatePrice(orderDetailId: qAfterGoodsModel.orderDetailId ?? "",
                                                           quantity: viewModel.userSaleAfterAmountRelay.value,
                                                           orderCode: self.orderNo,
                                                           afterRefundTypes: self.afterRefundTypes,
                                                           goodsList: self.batchGoodsModels,
                                                           type: self.type)
        } else {// 换货清空赠品
            giftsModels.removeAll()
        }
        
        
        handleModelData()
        var type = self.type.rawValue
        if self.type == QAfterSalesType.replace {
            type = 7
        }
        //拉取售后退款原因
        self.viewModel.afterCancelReason(type: type)
    }
    
    func afterReturnedGoodsStatus(cell: UITableViewCell) {
        let goodsStatusPopView = OrderAfterSelectGoodsStateView()
        goodsStatusPopView.show()
        goodsStatusPopView.resultBlock = { [weak self] param in
            guard let self = self else { return }
            if let goodsStatus = param as? OrderAfterGoodsStatus {
                if goodsStatus != .unkown && goodsStatus != self.selectAfterGoodsStatus {
                    self.selectAfterReasonIndex = -1
                    self.viewModel.afterSelectRefundTypeObject.accept(MyAfterRefundtypeModel())
                    
                    let input = self.viewModel.inputObject.value
                    input.goodsStatus = goodsStatus
                    self.viewModel.inputObject.accept(input)
                    
                    self.selectAfterGoodsStatus = goodsStatus
                    self.customTableView.reloadData()
                    
                    //拉取售后退款原因
                    var type = 1
                    if goodsStatus == .unReceived {
                        type = 6
                    } else if goodsStatus == .received {
                        type = 1
                    } else if goodsStatus == .lost {
                        type = 8
                    }
                    self.viewModel.afterCancelReason(type: type)
                }
            }
        }
        if self.selectAfterGoodsStatus != .unkown {
            goodsStatusPopView.textEdit.accept(self.selectAfterGoodsStatus)
        }
    }
}
