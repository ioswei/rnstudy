//
//  IntegralOrderDetailBottomView.swift
//  SISYPHE
//
//  Created by blank on 2024/7/29.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import typealias SiSYPHEBase.Function
import typealias SiSYPHEBase.FunctionParam
import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QiPhoneX
import func SiSYPHEBase.QSafeHeightBottom
import let SiSYPHEBase.QWidthScreen
import SiSYPHEUIKit

import UIKit
/// 订单详情底部按钮布局
class IntegralOrderDetailBottomView: UIView {
    /// 立即支付
    var tapHandler: FunctionParam?

    var model: OrderInfoModel = OrderInfoModel() {
        didSet {
            state(model)
        }
    }

    private lazy var contentView: UIView = UIView()

    /// 立即支付
    private lazy var detailPayButton: UIButton = {
        let view = UIButton()
        view.titleLabel?.font = .font_label_02_400()
        view.cornerRadius = 4.fit
        view.borderColor = .color_text_icon_brand_primary
        view.borderWidth = kMyOrderBtnLineW
        view.setTitleColor(.color_text_icon_white_1, for: .normal)
        view.backgroundColor = .color_text_icon_brand_primary
        view.addTarget(self, action: #selector(btnClick(_:)), for: .touchUpInside)
        view.tag = MyOrderActionType.detailPay.rawValue
        view.setTitle("立即支付", for: .normal)
        return view

    }()

    /// 确认收货
    private lazy var conformButton: UIButton = {
        let view = UIButton()
        view.titleLabel?.font = .font_label_02_400()
        view.cornerRadius = 4.fit
        view.borderWidth = kMyOrderBtnLineW
        view.borderColor = .color_text_icon_brand_primary
        view.setTitleColor(UIColor.color_text_icon_white_1, for: .normal)
        view.backgroundColor = .color_text_icon_brand_primary
        view.addTarget(self, action: #selector(btnClick(_:)), for: .touchUpInside)
        view.tag = MyOrderActionType.comfirm.rawValue
        view.setTitle("确认收货", for: .normal)
        return view
    }()

    /// 取消订单
    private lazy var cancelButton: UIButton = {
        let view = UIButton()
        view.titleLabel?.font = .font_label_02_400()
        view.setTitleColor(UIColor.color_text_icon_black_1, for: .normal)
        view.cornerRadius = 4.fit
        view.borderWidth = kMyOrderBtnLineW
        view.borderColor = .color_line_gray_1
        view.addTarget(self, action: #selector(btnClick(_:)), for: .touchUpInside)
        view.tag = MyOrderActionType.cancel.rawValue
        view.setTitle("取消订单", for: .normal)
        return view
    }()

    /// 售后记录
    private lazy var recordButton: UIButton = {
        let view = UIButton()
        view.titleLabel?.font = .font_label_02_400()
        view.setTitleColor(UIColor.color_text_icon_black_1, for: .normal)
        view.cornerRadius = 4.fit
        view.borderWidth = kMyOrderBtnLineW
        view.borderColor = .color_line_gray_1
        view.tag = MyOrderActionType.record.rawValue
        view.addTarget(self, action: #selector(btnClick(_:)), for: .touchUpInside)
        view.setTitle("售后记录", for: .normal)
        return view
    }()

    /// 删除订单
    private lazy var detailDeleteButton: UIButton = {
        let view = UIButton()
        view.titleLabel?.font = .font_label_02_400()
        view.setTitleColor(UIColor.color_text_icon_black_1, for: .normal)
        view.cornerRadius = 4.fit
        view.borderWidth = kMyOrderBtnLineW
        view.borderColor = .color_line_gray_1
        view.tag = MyOrderActionType.detailDelete.rawValue
        view.addTarget(self, action: #selector(btnClick(_:)), for: .touchUpInside)
        view.setTitle("删除订单", for: .normal)
        return view
    }()

    lazy var btnArray: [UIButton] = {
        [detailDeleteButton,
         detailPayButton,
         cancelButton,
         conformButton,
         recordButton]
    }()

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
            make.left.right.top.bottom.equalToSuperview()
            make.height.equalTo(44.sfit)
            make.bottom.equalTo(-SpacingMacro.spacing_xxl)
        }
        contentView.addSubviews(btnArray)
        si.addTopShadow(color: UIColor(red: 0, green: 0, blue: 0, alpha: 0.05), shadowPathRect: CGRect(x: 0, y: -2, width: QWidthScreen, height: 8), shadowRadius: 8, shadowOpacity: 1)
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

    func state(_ order: OrderInfoModel) {
        switch order.orderStatus {
        case .unpay: // 待付款

            for btn in btnArray {
                btn.isHidden = true
                if btn.tag == MyOrderActionType.detailPay.rawValue {
                    btn.isHidden = false
                } else if btn.tag == MyOrderActionType.cancel.rawValue {
                    btn.isHidden = false
                }
            }
            updateAllBtnCons(array: [detailPayButton, cancelButton])
        case .unsend: ////待发货

            for btn in btnArray {
                btn.isHidden = true
            }
            updateAllBtnCons(array: [cancelButton])
        case .partSend: /// 已部分发货
            var arrayBtn = [UIButton]()
            for btn in btnArray {
                btn.isHidden = true

                if btn.tag == MyOrderActionType.record.rawValue && order.isAfterSales == 1 {
                    btn.isHidden = false
                    arrayBtn.append(btn)
                }
            }

            updateAllBtnCons(array: arrayBtn)

        case .unrecive: /// 待收货
            var arrayBtn = [UIButton]()
            for btn in btnArray {
                btn.isHidden = true
                if btn.tag == MyOrderActionType.comfirm.rawValue {
                    btn.isHidden = false
                    arrayBtn.append(btn)
                }

                if btn.tag == MyOrderActionType.record.rawValue && order.isAfterSales == 1 {
                    btn.isHidden = false
                    arrayBtn.append(btn)
                }
            }
            updateAllBtnCons(array: arrayBtn)

        case .success: /// 交易成功
            for btn in btnArray {
                btn.isHidden = true
                if btn.tag == MyOrderActionType.detailDelete.rawValue {
                    btn.isHidden = false
                }

                if btn.tag == MyOrderActionType.record.rawValue && order.isAfterSales == 1 {
                    btn.isHidden = false
                }
            }

            var arrayBtn = [UIButton]()

            if !recordButton.isHidden {
                arrayBtn.append(recordButton)
            }

            if !detailDeleteButton.isHidden {
                arrayBtn.append(detailDeleteButton)
            }
            updateAllBtnCons(array: arrayBtn)

        case .cancel: /// 已取消(分两种情况，一种是付款以后，一种是未付款)
            for btn in btnArray {
                btn.isHidden = true
                if btn.tag == MyOrderActionType.detailDelete.rawValue {
                    btn.isHidden = false
                }
            }
            updateAllBtnCons(array: [detailDeleteButton])

        case .refund: /// 退款中
            for btn in btnArray {
                btn.isHidden = true
            }
        default:
            break
        }
    }

    @objc func btnClick(_ button: UIButton) {
        var model = MyActionModel()
        model.orderActionType = MyOrderActionType(rawValue: button.tag)!
        model.orderNo = self.model.orderCode ?? ""
        model.createTime = self.model.createTime
        model.afterSalesgoods = self.model.batchAfterAalesGoods
        tapHandler!(model)
    }

    func updateAllBtnCons(array: [UIButton]) {
        var tempBtn: UIButton = UIButton()
        for (index, btn) in array.enumerated() {
            if index == 0 {
                btn.snp.remakeConstraints { make in
                    make.right.equalTo(-SpacingMacro.spacing_m)
                    make.width.equalTo(80.sfit)
                    make.height.equalTo(28.sfit)
                    make.top.equalTo(SpacingMacro.spacing_xs)
                }
            } else {
                btn.snp.remakeConstraints { make in
                    make.width.height.centerY.equalTo(tempBtn)
                    make.right.equalTo(tempBtn.snp.left).offset(-SpacingMacro.spacing_xs)
                }
            }
            tempBtn = btn
        }
    }
}
