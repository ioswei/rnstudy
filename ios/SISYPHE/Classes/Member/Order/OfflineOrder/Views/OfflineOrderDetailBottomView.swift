//
//  OfflineOrderDetailBottomView.swift
//  SISYPHE
//
//  Created by Link on 2023/2/27.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//


import typealias SiSYPHEBase.FunctionParam
import func SiSYPHEBase.QSafeHeightBottom
import let SiSYPHEBase.QiPhoneX
import typealias SiSYPHEBase.Function
import let SiSYPHEBase.QWidthScreen
import let SiSYPHEBase.kMargin
import UIKit

/// 订单详情底部按钮布局
class OfflineOrderDetailBottomView: UIView {
    lazy var contentView: UIView = UIView()

    /// 立即支付
    var tapHandler: FunctionParam?

    var model: OfflineOrderModel = OfflineOrderModel() {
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
        view.setTitle("取消预订", for: .normal)
        return view
    }()

    /// 售后记录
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

    /// 去绑卡
    lazy var bindButton: UIButton = {
        let view = UIButton()
        view.titleLabel?.font = .xRegular(14)
        view.setTitleColor(UIColor.black, for: .normal)
        view.cornerRadius = 4.fit
        view.borderWidth = kMyOrderBtnLineW
        view.borderColor = .xCCCCCC
        view.tag = MyOrderActionType.bind.rawValue
        view.addTarget(self, action: #selector(btnClick(_:)), for: .touchUpInside)
        view.setTitle("去绑卡", for: .normal)
        return view
    }()

    /// 延长收货
    lazy var receiptButton: UIButton = {
        let view = UIButton()
        view.titleLabel?.font = .xRegular(14)
        view.setTitleColor(UIColor.black, for: .normal)
        view.cornerRadius = 4.fit
        view.borderWidth = kMyOrderBtnLineW
        view.borderColor = .xCCCCCC
        view.tag = MyOrderActionType.receipt.rawValue
        view.addTarget(self, action: #selector(btnClick(_:)), for: .touchUpInside)
        view.setTitle("电子小票", for: .normal)
        return view
    }()

    /// 删除订单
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

    /// 订单编码
    lazy var orderNoButton: UIButton = {
        let view = UIButton()
        view.titleLabel?.font = .xRegular(14)
        view.setTitleColor(UIColor.black, for: .normal)
        view.cornerRadius = 4.fit
        view.borderWidth = kMyOrderBtnLineW
        view.borderColor = .xCCCCCC
        view.tag = MyOrderActionType.orderNo.rawValue
        view.addTarget(self, action: #selector(btnClick(_:)), for: .touchUpInside)
        view.setTitle("订单编码", for: .normal)
        return view
    }()
    
    /// 订单编码
    lazy var moreButton: UIButton = {
        let view = UIButton()
        view.titleLabel?.font = .xRegular(14)
        view.setTitleColor(UIColor.black, for: .normal)
        view.addTarget(self, action: #selector(moreClick(_:)), for: .touchUpInside)
        view.setTitle("更多", for: .normal)
        return view
    }()

    lazy var btnArray: [UIButton] = {
        [cancelButton,
         detailPayButton,
         orderNoButton,
         receiptButton,
         detailDeleteButton,
         recordButton,
         bindButton]
    }()

    lazy var menuView: FWMenuView = setupPopMenuView()
    @discardableResult
    func setupPopMenuView() -> FWMenuView {
        let vProperty = FWMenuViewProperty()
        vProperty.popupCustomAlignment = .bottomLeft
        vProperty.popupAnimationType = .scale
        vProperty.maskViewColor = UIColor(white: 0, alpha: 0.3)
        vProperty.touchWildToHide = "1"
        vProperty.popupViewEdgeInsets = UIEdgeInsets(
            top: 0, left: 10, bottom: QSafeHeightBottom() + 47, right: 0)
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
            itemTitles: ["售后记录","删除订单"],
            itemBlock: { [weak self] _, index, _ in
                guard let self = self else { return }
                if index == 0 { // 批量退款
                    self.btnClick(self.recordButton)
                }else{
                    self.btnClick(self.detailDeleteButton)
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
        backgroundColor = .white
        addSubview(contentView)
        contentView.snp.makeConstraints { make in
            make.left.right.top.equalToSuperview()
            if QiPhoneX {
                make.height.equalTo(60)
            } else {
                make.height.equalTo(62)
            }
        }
        contentView.addSubviews(btnArray)
        si.addTopShadow(color: UIColor.adapterColor("#808080", 0.2), shadowPathRect: CGRect(x: 0, y: -2, width: QWidthScreen, height: 8), shadowRadius: 8, shadowOpacity: 1)
        
        contentView.addSubview(moreButton)
        moreButton.snp.makeConstraints { make in
            make.left.equalToSuperview()
            make.width.equalTo(60)
            make.height.equalTo(30)
            make.top.equalTo(8)
        }
    }

    func updateCancelStyle(btn: UIButton) {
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

    func state(_ order: OfflineOrderModel) {
        self.moreButton.isHidden = true
        switch order.orderStatus {
        case .WAIT_PAY:// 待付订金
            if order.orderType == .PRE_SALE_SELF_PICKUP {
                for btn in btnArray {
                    btn.isHidden = true
                    if btn.tag == MyOrderActionType.detailPay.rawValue {
                        btn.isHidden = false
                    } else if btn.tag == MyOrderActionType.cancel.rawValue {
                        btn.isHidden = false
                    }
                }
                self.updateAllBtnCons(array: [detailPayButton, cancelButton])
            } else {
                for btn in btnArray {
                    btn.isHidden = true
                    if btn.tag == MyOrderActionType.orderNo.rawValue {
                        btn.isHidden = false
                    }
                }
                self.updateAllBtnCons(array: [orderNoButton])
            }
        case .WAIT_PAY_BALANCE:// 待付尾款
            for btn in btnArray {
                btn.isHidden = true
                if btn.tag == MyOrderActionType.orderNo.rawValue {
                    btn.isHidden = false
                } else if btn.tag == MyOrderActionType.cancel.rawValue {
                    btn.isHidden = false
                }
            }
            self.updateAllBtnCons(array: [orderNoButton, cancelButton])
        case .WAIT_DELIVER: /// 待发货
            for btn in btnArray {
                btn.isHidden = true
                if btn.tag == MyOrderActionType.orderNo.rawValue {
                    btn.isHidden = false
                } else if btn.tag == MyOrderActionType.detailDelete.rawValue {
                    btn.isHidden = false
                }
            }
            updateAllBtnCons(array: [orderNoButton])
        case .TRADE_SUCCEED: ////完成
            if model.isCard { // 储值卡
                self.moreButton.isHidden = false
                for btn in btnArray {
                    btn.isHidden = true
                    if btn.tag == MyOrderActionType.orderNo.rawValue {
                        btn.isHidden = false
                    }  else if btn.tag == MyOrderActionType.bind.rawValue {
                        btn.isHidden = false
                    } else if btn.tag == MyOrderActionType.receipt.rawValue {
                        btn.isHidden = false
                    }
                }
//                moreButton.isHidden = true
//                detailDeleteButton.isHidden = false
//                updateAllBtnCons(array: [orderNoButton, receiptButton, bindButton, detailDeleteButton])
                
                /// 产生售后
                if model.hasAfterOrder {
                    moreButton.isHidden = false
                    updateAllBtnCons(array: [orderNoButton, receiptButton, bindButton])
                }else{
                    moreButton.isHidden = true
                    detailDeleteButton.isHidden = false
                    updateAllBtnCons(array: [orderNoButton, receiptButton, bindButton, detailDeleteButton])
                }
                
                
            }else{
                for btn in btnArray {
                    btn.isHidden = true
                    if btn.tag == MyOrderActionType.orderNo.rawValue {
                        btn.isHidden = false
                    } else if btn.tag == MyOrderActionType.detailDelete.rawValue {
                        btn.isHidden = false
                    } else if btn.tag == MyOrderActionType.record.rawValue {
                        btn.isHidden = false
                    } else if btn.tag == MyOrderActionType.receipt.rawValue {
                        btn.isHidden = false
                    }
                }
//                recordButton.isHidden = true
//                updateAllBtnCons(array: [orderNoButton, receiptButton ,detailDeleteButton])
                /// 产生售后
                if model.hasAfterOrder {
                    updateAllBtnCons(array: [orderNoButton, receiptButton, recordButton ,detailDeleteButton])
                }else{
                    recordButton.isHidden = true
                    updateAllBtnCons(array: [orderNoButton, receiptButton ,detailDeleteButton])
                }
            }
        case .TRADE_CANCELED:
            for btn in btnArray {
                btn.isHidden = true
                if btn.tag == MyOrderActionType.detailDelete.rawValue {
                    btn.isHidden = false
                }
            }
            updateAllBtnCons(array: [detailDeleteButton])
        case .REFUNDING:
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
        model.orderNo = self.model.orderCode
        model.createTime = self.model.createTime
//        model.afterSalesgoods = self.model.batchAfterAalesGoods
        self.tapHandler!(model)
    }
    
    @objc func moreClick(_ button: UIButton) {
        self.menuView.show()
    }

    func updateAllBtnCons(array: [UIButton]) {
        var tempBtn: UIButton = UIButton()
        for (index, btn) in array.enumerated() {
            if index == 0 {
                btn.snp.remakeConstraints { make in
                    make.right.equalTo(-kMargin)
                    make.width.equalTo(80)
                    make.height.equalTo(30)
                    make.top.equalTo(8)
                }
            } else {
                btn.snp.remakeConstraints { make in
                    make.width.height.centerY.equalTo(tempBtn)
                    make.right.equalTo(tempBtn.snp.left).offset(-8)
                }
            }
            tempBtn = btn
        }
    }
}
