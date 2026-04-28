//
//  MyOrderDetailBottomView.swift
//  SISYPHE
//
//  Created by AWL on 2020/9/2.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.kMargin
import typealias SiSYPHEBase.FunctionParam
import func SiSYPHEBase.QSafeHeightBottom
import let SiSYPHEBase.QiPhoneX
import typealias SiSYPHEBase.Function
import let SiSYPHEBase.QWidthScreen
import UIKit
///订单详情底部按钮布局
class MyOrderDetailBottomView: UIView {

    lazy var contentView: UIView = UIView()

    ///立即支付
    var tapHandler: FunctionParam?

    var model: OrderInfoModel = OrderInfoModel() {
        didSet {
            self.state(model)
        }
    }
    ///立即支付
    lazy var detailPayButton: UIButton = {
        let view = UIButton()
        view.titleLabel?.font = .xRegular(14)
        view.cornerRadius = 4.fit
        view.borderColor = UIColor.x046626
        view.borderWidth = kMyOrderBtnLineW
        view.setTitleColor(.white, for: .normal)
        view.backgroundColor = UIColor.x046626
        view.addTarget(self, action: #selector(btnClick(_:)), for: .touchUpInside)
        view.tag = MyOrderActionType.detailPay.rawValue
        view.setTitle("立即支付", for: .normal)
        return view

    }()
    ///确认收货
    lazy var conformButton: UIButton = {
        let view = UIButton()
        view.titleLabel?.font = .xRegular(14)
        view.cornerRadius = 4.fit
        view.borderWidth = kMyOrderBtnLineW
        view.borderColor = .x046626
        view.setTitleColor(UIColor.white, for: .normal)
        view.backgroundColor = .x046626
        view.addTarget(self, action: #selector(btnClick(_:)), for: .touchUpInside)
        view.tag = MyOrderActionType.comfirm.rawValue
        view.setTitle("确认收货", for: .normal)
        return view
    }()
    ///取消订单
    lazy var cancelButton: UIButton = {
        let view = UIButton()
        view.titleLabel?.font = .xRegular(14)
        view.setTitleColor(UIColor.black, for: .normal)
        view.cornerRadius = 4.fit
        view.borderWidth = kMyOrderBtnLineW
        view.borderColor = .xCCCCCC
        view.addTarget(self, action: #selector(btnClick(_:)), for: .touchUpInside)
        view.tag = MyOrderActionType.cancel.rawValue
        view.setTitle("取消订单", for: .normal)
        return view
    }()
    ///申请售后
//    lazy var afterSalesButton: UIButton = {
//        let view = UIButton()
//        view.titleLabel?.font = .xRegular(14)
//        view.setTitleColor(UIColor.black, for: .normal)
//        view.cornerRadius = 4.fit
//        view.borderWidth = kMyOrderBtnLineW
//        view.borderColor = .xBFBFBF
//        view.addTarget(self, action: #selector(btnClick(_:)), for: .touchUpInside)
//        view.tag = MyOrderActionType.afterSales.rawValue
//        view.setTitle("申请售后", for: .normal)
//        return view
//    }()
    ///售后记录
    lazy var recordButton: UIButton = {
        let view = UIButton()
        view.titleLabel?.font = .xRegular(14)
        view.setTitleColor(UIColor.black, for: .normal)
        view.cornerRadius = 4.fit
        view.borderWidth = kMyOrderBtnLineW
        view.borderColor = .xCCCCCC
        view.tag = MyOrderActionType.record.rawValue
        view.addTarget(self, action: #selector(btnClick(_:)), for: .touchUpInside)
        view.setTitle("售后记录", for: .normal)
        return view
    }()
    
    ///批量退款
    lazy var batchRefundButton: UIButton = {
        let view = UIButton()
        view.titleLabel?.font = .xRegular(14)
        view.setTitleColor(UIColor.black, for: .normal)
        view.cornerRadius = 4.fit
        view.borderWidth = kMyOrderBtnLineW
        view.borderColor = .xCCCCCC
        view.tag = MyOrderActionType.batchRefund.rawValue
        view.addTarget(self, action: #selector(btnClick(_:)), for: .touchUpInside)
        view.setTitle("批量售后", for: .normal)
        return view
    }()
    
    ///延长收货
    lazy var addTimeButton: UIButton = {
        let view = UIButton()
        view.titleLabel?.font = .xRegular(14)
        view.setTitleColor(UIColor.black, for: .normal)
        view.cornerRadius = 4.fit
        view.borderWidth = kMyOrderBtnLineW
        view.borderColor = .xCCCCCC
        view.tag = MyOrderActionType.addTime.rawValue
        view.addTarget(self, action: #selector(btnClick(_:)), for: .touchUpInside)
        view.setTitle("延长收货", for: .normal)
        return view
    }()
    ///删除订单
    lazy var detailDeleteButton: UIButton = {
        let view = UIButton()
        view.titleLabel?.font = .xRegular(14)
        view.setTitleColor(UIColor.black, for: .normal)
        view.cornerRadius = 4.fit
        view.borderWidth = kMyOrderBtnLineW
        view.borderColor = .xCCCCCC
        view.tag = MyOrderActionType.detailDelete.rawValue
        view.addTarget(self, action: #selector(btnClick(_:)), for: .touchUpInside)
        view.setTitle("删除订单", for: .normal)
        return view
    }()

    lazy var btnArray: [UIButton] = {
        return [detailDeleteButton,
                detailPayButton,
                cancelButton,
                conformButton,
                addTimeButton,
                recordButton,
                batchRefundButton]
    }()
    lazy var menuView: FWMenuView = setupPopMenuView()
    @discardableResult
    func setupPopMenuView() -> FWMenuView {
        let vProperty = FWMenuViewProperty()
        vProperty.popupCustomAlignment = .bottomLeft
        vProperty.popupAnimationType = .scale
        vProperty.maskViewColor = UIColor(white: 0, alpha: 0.4)
        vProperty.touchWildToHide = "1"
        vProperty.popupViewEdgeInsets = UIEdgeInsets(
            top: 0, left: 10, bottom: QSafeHeightBottom()+47, right: 0)
        vProperty.topBottomMargin = 6
        vProperty.animationDuration = 0.3
        vProperty.popupArrowStyle = .triangle
        vProperty.popupArrowVertexScaleX = 0.15
        vProperty.popupArrowSize = CGSize(width: 16, height: 6)
        vProperty.backgroundColor = UIColor.white
        vProperty.splitColor = UIColor.white
        vProperty.titleTextAttributes = [
            NSAttributedString.Key.foregroundColor: UIColor.black,
            NSAttributedString.Key.backgroundColor: UIColor.clear,
            NSAttributedString.Key.font: UIFont.xRegular(14),
        ]
        vProperty.textAlignment = .left
        vProperty.letfRigthMargin = 10
        vProperty.commponentMargin = 4
        vProperty.separatorInset = UIEdgeInsets(top: 0, left: 10, bottom: 0, right: 10)
        vProperty.separatorColor = UIColor.clear
        
        menuView = FWMenuView.menu(
            itemTitles: ["批量售后"],
            itemBlock: { [weak self] (popupView, index, title) in
                guard let self = self else { return }
                if index == 0 {  //批量退款
                    self.btnClick(self.batchRefundButton)
                }
            }, property: vProperty)
        return menuView
    }
    
    // MARK: - 初始化方法
    override init(frame: CGRect) {
        super.init(frame: frame)
        setUpView()
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    func setUpView() {
        self.backgroundColor = .white
        addSubview(contentView)
        contentView.snp.makeConstraints { (make) in
            make.left.right.top.equalToSuperview()
            if QiPhoneX {
                make.height.equalTo(60)
            } else {
                make.height.equalTo(62)
            }
        }
        self.contentView.addSubviews(self.btnArray)
        self.si.addTopShadow(color: UIColor.adapterColor("#808080", 0.2), shadowPathRect: CGRect(x: 0, y: -2, width: QWidthScreen, height: 8), shadowRadius: 8, shadowOpacity: 1)
    }

    func updateCancelStyle(btn: UIButton){
        if model.canceling == true {
            btn.setTitleColor(UIColor.adapterColor("#000000", 0.5), for: .normal)
            btn.borderColor = UIColor.adapterColor("#C1C1C1")
            btn.isUserInteractionEnabled = false
        } else {
            btn.setTitleColor(UIColor.black, for: .normal)
            btn.borderColor = .xBFBFBF
            btn.isUserInteractionEnabled = true
        }

    }

    func state(_ order: OrderInfoModel) {

        switch order.orderStatus {
            case .unpay://待付款

                for btn in btnArray {
                    btn.isHidden = true
                    if btn.tag == MyOrderActionType.detailPay.rawValue {
                        btn.isHidden = false
                    } else if btn.tag == MyOrderActionType.cancel.rawValue {
                        btn.isHidden = false
                    }
                }
                self.updateAllBtnCons(array: [detailPayButton, cancelButton])
            case .unsend:////待发货

                for btn in btnArray {
                    btn.isHidden = true
                    if btn.tag == MyOrderActionType.cancel.rawValue {
                        btn.isHidden = false
                        self.updateCancelStyle(btn: btn)

                    }
                }
                self.updateAllBtnCons(array: [cancelButton])
            case .partSend:/// 已部分发货
                var arrayBtn = [UIButton]()
                for btn in btnArray {
                    btn.isHidden = true

                    if btn.tag == MyOrderActionType.record.rawValue && order.isAfterSales == 1 {
                        btn.isHidden = false
                        arrayBtn.append(btn)
                    }
                    
                    if btn.tag == MyOrderActionType.batchRefund.rawValue && order.isBatchAfterAales {
                        btn.isHidden = false
                        arrayBtn.append(btn)
                    }

                }

               self.updateAllBtnCons(array: arrayBtn)

            case .unrecive:///待收货
                var arrayBtn = [UIButton]()
                for btn in btnArray {
                    btn.isHidden = true
                    if btn.tag == MyOrderActionType.comfirm.rawValue {
                        btn.isHidden = false
                        arrayBtn.append(btn)
                    }

                    if btn.tag == MyOrderActionType.addTime.rawValue && order.userCanExtendReceiptTime == 1 {
                        btn.isHidden = false
                        arrayBtn.append(btn)
                    }

                    if btn.tag == MyOrderActionType.record.rawValue && order.isAfterSales == 1 {
                        btn.isHidden = false
                        arrayBtn.append(btn)
                    }
                    
                    if btn.tag == MyOrderActionType.batchRefund.rawValue && order.isBatchAfterAales {
                        btn.isHidden = false
                        arrayBtn.append(btn)
                    }

                }
                self.updateAllBtnCons(array: arrayBtn)

            case .success:///交易成功
                for btn in btnArray {
                    btn.isHidden = true
                    if btn.tag == MyOrderActionType.detailDelete.rawValue {
                        btn.isHidden = false
                    }

                    if btn.tag == MyOrderActionType.record.rawValue && order.isAfterSales == 1 {
                        btn.isHidden = false
                    }
                    
                    if btn.tag == MyOrderActionType.batchRefund.rawValue && order.isBatchAfterAales {
                        btn.isHidden = false
                    }
                }

                var arrayBtn = [UIButton]()


                if !recordButton.isHidden {
                    arrayBtn.append(recordButton)
                }
            
                if !batchRefundButton.isHidden {
                    arrayBtn.append(batchRefundButton)
                }
                
                if !detailDeleteButton.isHidden {
                    arrayBtn.append(detailDeleteButton)
                }
                self.updateAllBtnCons(array: arrayBtn)

            case .cancel:///已取消(分两种情况，一种是付款以后，一种是未付款)
                for btn in btnArray {
                    btn.isHidden = true
                    if btn.tag == MyOrderActionType.detailDelete.rawValue {
                        btn.isHidden = false
                    }
                }
                self.updateAllBtnCons(array: [detailDeleteButton])

            case .refund:///退款中
                for btn in btnArray {
                    btn.isHidden = true
                }
            default:
                break
        }

    }

    @objc func btnClick(_ button: UIButton) {
        var model = MyActionModel()
        model.orderActionType = (MyOrderActionType(rawValue: button.tag))!
        model.orderNo = self.model.orderCode ?? ""
        model.createTime = self.model.createTime
        model.afterSalesgoods = self.model.batchAfterAalesGoods
        self.tapHandler!(model)
    }

    func updateAllBtnCons(array: [UIButton]) {
        var tempBtn: UIButton = UIButton()
        for (index, btn) in array.enumerated() {
            if index == 0 {
                btn.snp.remakeConstraints { (make) in
                    make.right.equalTo(-kMargin)
                    make.width.equalTo(80)
                    make.height.equalTo(30)
                    make.top.equalTo(8)
                }
            } else {
                btn.snp.remakeConstraints { (make) in
                    make.width.height.centerY.equalTo(tempBtn)
                    make.right.equalTo(tempBtn.snp.left).offset(-8)
                }
            }
            tempBtn = btn
        }
    }

}
