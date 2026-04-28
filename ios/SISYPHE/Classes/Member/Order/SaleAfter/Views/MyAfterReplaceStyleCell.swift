//
//  MyAfterReplaceStyleCell.swift
//  SISYPHE
//
//  Created by AWL on 2021/12/29.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//
import let SiSYPHEBase.kMargin
import typealias SiSYPHEBase.Function
import UIKit


class MyAfterReplaceStyleCell: UITableViewCell {

    weak open var delegate: MyAfterGoodsListCellDelete?
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        viewLayout()
    }
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    var afterRefundTypes:  OrderAfterRefundTypes = .singleRefund {
        didSet {
            if afterRefundTypes == .batchRefund && ShareData.instance.orderStatus == .partSend { //部分发货下的批量售后
                self.replaceButton.isHidden = true
                self.returnGoodsButton.snp.makeConstraints { make in
                    make.right.height.top.equalTo(self.replaceButton)
                    make.width.equalTo(80)
                }
                self.layoutIfNeeded()
            }
        }
    }
    
    // MARK: - viewLayout
    func viewLayout() {
        self.selectionStyle = .none
        self.contentView.addSubviews([self.returnMoneyButton,
                                      self.returnGoodsButton,
                                      self.replaceButton,
                                      self.titleLabel,
                                      self.goodsStatusView])

        
        self.replaceButton.snp.makeConstraints { make in
            make.right.equalTo(-kMargin)
            make.width.equalTo(70)
            make.height.equalTo(30)
            make.top.equalTo(12)
            make.bottom.equalTo(-12)
        }

        self.returnGoodsButton.snp.makeConstraints { make in
            make.right.equalTo(replaceButton.snp.left).offset(-8)
            make.height.centerY.equalTo(replaceButton)
            make.width.equalTo(80)
        }

        self.returnMoneyButton.snp.makeConstraints { make in
            make.right.equalTo(returnGoodsButton.snp.left).offset(-8)
            make.width.height.centerY.equalTo(returnGoodsButton)
        }

        self.titleLabel.snp.makeConstraints { (make) in
            make.left.equalTo(kMargin)
            make.centerY.equalTo(returnGoodsButton.snp.centerY)
        }

        self.goodsStatusView.snp.makeConstraints { make in
            make.bottom.left.right.equalToSuperview()
            make.height.equalTo(54)
        }
        self.updateBtnUI(btn: returnMoneyButton)
    }

    @objc func returnButtonAction(btn: UIButton) {
        if self.orderType == .PAY_DIFFERENCE {// 补差价
            return
        }
        self.updateBtnUI(btn: btn)
        self.delegate?.afterReturnedorRefund?(cell: self, type: btn.tag)
    }

    private func updateBtnUI(btn: UIButton) {
        
        if btn.tag == 0 { //仅退款
            updateBtnStyle(btn: returnMoneyButton, isSelect: true)
            updateBtnStyle(btn: returnGoodsButton, isSelect: false)
            updateBtnStyle(btn: replaceButton, isSelect: false)
            self.goodsStatusView.isHidden = false
            self.replaceButton.snp.updateConstraints { make in
                make.bottom.equalTo(-66)
            }
            
        } else if btn.tag == 1 { //退货退款
            updateBtnStyle(btn: returnMoneyButton, isSelect: false)
            updateBtnStyle(btn: returnGoodsButton, isSelect: true)
            updateBtnStyle(btn: replaceButton, isSelect: false)
            self.goodsStatusView.isHidden = true
            self.replaceButton.snp.updateConstraints { make in
                make.bottom.equalTo(-12)
            }
            
        } else if btn.tag == 2 { //换货
            updateBtnStyle(btn: returnMoneyButton, isSelect: false)
            updateBtnStyle(btn: returnGoodsButton, isSelect: false)
            updateBtnStyle(btn: replaceButton, isSelect: true)
            self.goodsStatusView.isHidden = true
            self.replaceButton.snp.updateConstraints { make in
                make.bottom.equalTo(-12)
            }
        }
    }
    
    var orderType: OrderTypeEnum = .ONLINE_RETAIL {
        didSet{
            if orderType == .PAY_DIFFERENCE {
                self.returnGoodsButton.isHidden = true
                self.goodsStatusView.isHidden = true
                self.replaceButton.isHidden = true
                self.returnMoneyButton.snp.remakeConstraints { make in
                    make.right.equalTo(-kMargin)
                    make.width.equalTo(replaceButton.snp.width)
                    make.height.equalTo(replaceButton.snp.height)
                    make.top.equalTo(12)
                }
                self.replaceButton.snp.updateConstraints { make in
                    make.bottom.equalTo(-12)
                }
            }
        }
    }

    // MARK: - lazy properties
    lazy var goodsStatusView: OrderAfterReplaceGoodsStatusView =  OrderAfterReplaceGoodsStatusView().then { view in
        view.isHidden = true
        view.nextButton.addTarget(self, action: #selector(buttonGoodsStatusAction), for: .touchUpInside)
    }
    
    lazy var titleLabel: UILabel = {
        let view = UILabel()
        view.font = .xRegular(14)
        view.textColor = UIColor.black
        view.numberOfLines = 0
        let attr = NSMutableAttributedString(string: "*售后方式")
        attr.addAttribute(.foregroundColor, value: UIColor.xE91331, range: NSRange(location: 0, length: 1))
        view.attributedText = attr
        return view
    }()

    lazy var returnMoneyButton = UIButton().then { (button) in
        button.backgroundColor = .clear
        button.layer.borderColor = UIColor.adapterColor("#C1C1C1").cgColor
        button.layer.borderWidth = 0.5
        button.layer.cornerRadius = 4
        button.clipsToBounds = true
        button.titleLabel?.font = .xRegular(12)
        button.setTitle("仅退款", for: .normal)
        button.setTitleColor(UIColor.black, for: .normal)
        button.tag = 0
        button.addTarget(self, action: #selector(returnButtonAction(btn:)), for: .touchUpInside)
    }

    lazy var returnGoodsButton = UIButton().then { (button) in
        button.backgroundColor = .clear
        button.layer.borderColor = UIColor.adapterColor("#C1C1C1").cgColor
        button.layer.borderWidth = 0.5
        button.layer.cornerRadius = 4
        button.clipsToBounds = true
        button.titleLabel?.font = .xRegular(12)
        button.setTitle("退货退款", for: .normal)
        button.setTitleColor(UIColor.black, for: .normal)
        button.tag = 1
        button.addTarget(self, action: #selector(returnButtonAction(btn:)), for: .touchUpInside)
    }
    
    lazy var replaceButton = UIButton().then { (button) in
        button.backgroundColor = .clear
        button.layer.borderColor = UIColor.adapterColor("#C1C1C1").cgColor
        button.layer.borderWidth = 0.5
        button.layer.cornerRadius = 4
        button.clipsToBounds = true
        button.titleLabel?.font = .xRegular(12)
        button.setTitle("换货", for: .normal)
        button.setTitleColor(UIColor.black, for: .normal)
        button.tag = 2
        button.addTarget(self, action: #selector(returnButtonAction(btn:)), for: .touchUpInside)
    }
    
    func updateBtnStyle(btn: UIButton, isSelect: Bool) {
        if isSelect {
            btn.setTitleColor(UIColor.x046626, for: .normal)
            btn.layer.borderColor = UIColor.x046626.cgColor
            btn.backgroundColor = UIColor.clear
        } else {
            btn.setTitleColor(UIColor.black, for: .normal)
            btn.layer.borderColor = UIColor.adapterColor("#C1C1C1").cgColor
            btn.backgroundColor = UIColor.clear
        }

    }
    
    @objc func buttonGoodsStatusAction() {
        self.delegate?.afterReturnedGoodsStatus?(cell: self)
    }
}


/// 货物状态View
class OrderAfterReplaceGoodsStatusView: UIView {
    var selectGoodsStatusBlock: Function?
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    // MARK: - viewLayout
    func viewLayout() {
        self.addSubview(titleLabel)
        self.titleLabel.snp.makeConstraints { (make) in
            make.left.equalTo(kMargin)
            make.top.equalTo(12)
            make.bottom.equalTo(-12)
        }
        self.addSubview(self.nextButton)
        self.nextButton.snp.makeConstraints { (make) in
            make.right.equalTo(-kMargin)
            make.centerY.equalTo(titleLabel.snp.centerY)
        }
        self.nextButton.si.setEnlargeEdge(top: 12, bottom: 12, left: 120, right: 16)
        
        self.addSubview(desLabel)
        self.desLabel.snp.makeConstraints { (make) in
            make.right.equalTo(nextButton.snp.left).offset(-10)
            make.centerY.equalTo(titleLabel.snp.centerY)
        }
        
        self.addSubview(self.lineView)
        self.lineView.snp.makeConstraints { make in
            make.left.equalTo(kMargin)
            make.right.equalTo(-kMargin)
            make.height.equalTo(0.5)
            make.top.equalToSuperview()
        }
    }

    // MARK: - lazy properties
    lazy var lineView: UIView = {
        let view = UIView()
        view.backgroundColor = .xF0F0F0
        return view
    }()
    
    lazy var titleLabel: UILabel = {
        let view = UILabel()
        view.font = .xRegular(14)
        view.textColor = UIColor.black
        view.numberOfLines = 0
        let attr = NSMutableAttributedString(string: "*货物状态")
        attr.addAttribute(.foregroundColor, value: UIColor.xE91331, range: NSRange(location: 0, length: 1))
        view.attributedText = attr
        return view
    }()
    
    lazy var desLabel: UILabel = {
        let view = UILabel()
        view.font = .xRegular(14)
        view.textColor = .xC1C1C1
        view.textAlignment = .right
        view.text = "请选择"
        return view
    }()

    lazy var nextButton: UIButton = {
        let view = UIButton()
        view.contentHorizontalAlignment = .right
        view.setImage(R.image.ic_mine_more_gray()?.si.imageWithTintColor(color: .x999999), for: .normal)
        return view
    }()
}
