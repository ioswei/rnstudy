//
//  DiscountComponent.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/7/20.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QHeightScreen
import UIKit


class DiscountComponent: UIView {
    
    lazy var contentView = UIView().then { view in
        view.backgroundColor = .white
        view.addSubview(self.titleLabel)
        self.titleLabel.snp.makeConstraints { maker in
            maker.centerX.equalToSuperview()
            maker.top.equalToSuperview().offset(16)
            maker.height.equalTo(22)
        }
        view.addSubview(self.tableView)
        self.tableView.snp.makeConstraints { maker in
            maker.trailing.equalToSuperview().offset(-16)
            maker.leading.equalToSuperview().offset(16)
            maker.height.equalTo(54*4)
//            maker.height.equalTo(54*3)
            
            maker.top.equalTo(54)
        }
    }
    
    let titleLabel = UILabel().then { label in
        label.textColor = .black
        label.font = .xRegular(16)
        label.text = "优惠明细"
    }
    
    lazy var tableView = UITableView().then { tableView in
        tableView.separatorStyle = .none
        tableView.isScrollEnabled = false
        tableView.allowsSelection = false
        
        tableView.backgroundColor = .xF7F7F7
        tableView.register(cellWithClass: DiscountCartItemCell.self)
        tableView.register(cellWithClass: IndexEmptyCell.self)
        tableView.dataSource = self
        tableView.delegate = self
        tableView.si.viewRadius(4)
        if #available(iOS 15.0, *) {
            tableView.sectionHeaderTopPadding = 0
        }
        tableView.accessibilityValue = kContentListValue
        tableView.separatorStyle = .none
        if #available(iOS 11.0, *) {
            tableView.contentInsetAdjustmentBehavior = .never
        }
    }
    
    var displayed = false
    var calculator: CartCalculatorModel? {
        didSet {
            if let calculator = calculator {
                self.tableView.si.reloadDataWithStyle()
                
                self.tableView.snp.updateConstraints { make in
                    make.height.equalTo(54*(calculator.discountDetails.count+2))
                }
            }
        }
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.backgroundColor = .clear
        self.addSubview(self.contentView)
        self.contentView.snp.makeConstraints { maker in
            maker.leading.trailing.bottom.equalToSuperview()
            maker.height.equalTo(303+QHeightBottom+16)
        }
        self.contentView.transform.ty = 303+QHeightBottom+16
        let tapGestureRecognizer = UITapGestureRecognizer(target: self, action: #selector(dismiss))
        tapGestureRecognizer.delegate = self
        self.addGestureRecognizer(tapGestureRecognizer)
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    override func layoutSubviews() {
        super.layoutSubviews()
        DispatchQueue.main.async {
            self.contentView.si.roundCorners([.topLeft, .topRight], radius: 12)
        }
    }
    
    func show(in superview: UIView, belowSubview: UIView) {
        superview.insertSubview(self, belowSubview: belowSubview)
        self.snp.makeConstraints { maker in
            maker.leading.top.trailing.equalToSuperview()
            maker.bottom.equalTo(belowSubview.snp.top)
        }
        
        UIView.animate(withDuration: 0.15) {
            self.backgroundColor = .xBlack(0.5)
            self.contentView.transform = .identity
        } completion: { _ in
            self.displayed = true
        }
    }
    
    @objc func dismiss() {
        UIView.animate(withDuration: 0.15) {
            self.backgroundColor = .clear
            self.contentView.transform.ty = 303
        } completion: { _ in
            self.removeFromSuperview()
            self.displayed = false
        }
    }
}

extension DiscountComponent: UITableViewDataSource, UITableViewDelegate {
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return (self.calculator?.discountDetails.count ?? 0)+2
//        return 3
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: DiscountCartItemCell.self)
        //if indexPath.row != 3 {
        if indexPath.row != (self.calculator?.discountDetails.count ?? 0)+2 - 1 {
            cell.lineView.isHidden = false
            cell.titleLabel.font = .xRegular(14)
            cell.titleLabel.textColor = .x333333
            cell.amountLabel.textColor = .black
            if indexPath.row == 0 {
                cell.titleLabel.text = "商品总价"
                let amount = self.calculator?.totalPrice.double() ?? 0
                let amountString = "¥ \(amount.priceString)"
                let attributedAmount = NSMutableAttributedString(string: amountString)
                attributedAmount.addAttribute(.font, value: UIFont.xSemibold(10),
                                              range: NSRange(location: 0, length: 2))
                attributedAmount.addAttribute(.font, value: UIFont.xSemibold(12),
                                              range: NSRange(location: 2, length: amountString.count - 2))
                cell.amountLabel.attributedText = attributedAmount
            }
//            else if indexPath.row == 1 {
//                cell.titleLabel.text = "商品活动优惠"
//                let amount = self.calculator?.discountPrice.double() ?? 0
//                
//                if amount == 0 {
//                    return tableView.dequeueReusableCell(withClass: IndexEmptyCell.self)
//                }
//                
//                let amountString = "- ¥ \(amount.priceString)"
//                let attributedAmount = NSMutableAttributedString(string: amountString)
//                attributedAmount.addAttribute(.font, value: UIFont.xSemibold(10),
//                                              range: NSRange(location: 0, length: 4))
//                attributedAmount.addAttribute(.font, value: UIFont.xSemibold(12),
//                                              range: NSRange(location: 4, length: amountString.count - 4))
//                cell.amountLabel.attributedText = attributedAmount
//            } else if indexPath.row == 2 {
//                cell.titleLabel.text = "优惠券"
//                let amount = self.calculator?.couponDiscountPrice.double() ?? 0
//                
//                if amount == 0 {
//                    return tableView.dequeueReusableCell(withClass: IndexEmptyCell.self)
//                }
//                
//                let amountString = "- ¥ \(amount.priceString)"
//                let attributedAmount = NSMutableAttributedString(string: amountString)
//                attributedAmount.addAttribute(.font, value: UIFont.xSemibold(10),
//                                              range: NSRange(location: 0, length: 4))
//                attributedAmount.addAttribute(.font, value: UIFont.xSemibold(12),
//                                              range: NSRange(location: 4, length: amountString.count - 4))
//                cell.amountLabel.attributedText = attributedAmount
//            }
            else {
                let model = self.calculator?.discountDetails[indexPath.row-1] ?? GoodsDiscountItem()
                cell.titleLabel.text = model.discountItem
                let amount = model.discountAmount.double() ?? 0
                let amountString = "- ¥ \(amount.priceString)"
                let attributedAmount = NSMutableAttributedString(string: amountString)
                attributedAmount.addAttribute(.font, value: UIFont.xSemibold(10),
                                              range: NSRange(location: 0, length: 4))
                attributedAmount.addAttribute(.font, value: UIFont.xSemibold(12),
                                              range: NSRange(location: 4, length: amountString.count - 4))
                cell.amountLabel.attributedText = attributedAmount
            }
        } else {
            cell.lineView.isHidden = true
            cell.titleLabel.font = .xMedium(16)
            cell.titleLabel.textColor = .black
            cell.amountLabel.textColor = .xC50000
            cell.titleLabel.text = "合计"
            let amount = self.calculator?.afterDiscountPrice.double() ?? 0
            let amountString = "¥ \(amount.priceString)"
            let attributedAmount = NSMutableAttributedString(string: amountString)
            attributedAmount.addAttribute(.font, value: UIFont.sBold(12),
                                          range: NSRange(location: 0, length: 2))
            attributedAmount.addAttribute(.font, value: UIFont.sBold(14),
                                          range: NSRange(location: 2, length: amountString.count - 2))
            cell.amountLabel.attributedText = attributedAmount
        }
        return cell
    }
    
    func tableView(_ tableView: UITableView, heightForRowAt indexPath: IndexPath) -> CGFloat {
        return UITableView.automaticDimension
    }
}

extension DiscountComponent: UIGestureRecognizerDelegate {
    override func gestureRecognizerShouldBegin(_ gestureRecognizer: UIGestureRecognizer) -> Bool {
        if gestureRecognizer.location(in: self.contentView).y >= 0 {
            return false
        }
        return true
    }
}

//购物车优惠明细
class DiscountCartItemCell: UITableViewCell {
    
    let titleLabel = UILabel().then { label in
        label.font = .xRegular(12)
        label.textColor = .x333333
        label.numberOfLines = 0
        label.lineBreakMode = .byCharWrapping
        label.textAlignment = .justified
        label.setContentHuggingPriority(.defaultHigh, for: .horizontal)
    }
    
    let amountLabel = UILabel().then { label in
        label.font = .xSemibold(12)
        label.textColor = .x7A7A7A
        label.textAlignment = .right
    }
    
    let lineView = UIView().then { view in
        view.backgroundColor = UIColor(hex: 0xe3e3e3)!.withAlphaComponent(0.5)
        view.isHidden = true
    }
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.selectionStyle = .none
        self.backgroundColor = .clear
        self.contentView.addSubviews([self.titleLabel, self.amountLabel, self.lineView])
        self.amountLabel.snp.makeConstraints { maker in
            maker.centerY.equalToSuperview()
            maker.trailing.equalToSuperview().offset(-16)
        }
        
        self.titleLabel.snp.makeConstraints { maker in
            maker.leading.equalToSuperview().offset(16)
            maker.right.equalTo(self.amountLabel.snp.left).offset(-20)
            maker.top.bottom.equalToSuperview()
            maker.height.equalTo(54)
        }
        
        self.lineView.snp.makeConstraints { make in
            make.left.equalTo(16)
            make.right.equalTo(-16)
            make.height.equalTo(0.5)
            make.bottom.equalToSuperview().offset(-0.5)
        }
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}

//确认订单优惠明细
class DiscountItemCell: UITableViewCell {
    
    let titleLabel = UILabel().then { label in
        label.font = .xRegular(14)
        label.textColor = .x333333
        label.numberOfLines = 0
        label.lineBreakMode = .byCharWrapping
        label.textAlignment = .justified
        label.setContentHuggingPriority(.defaultHigh, for: .horizontal)
    }
    
    let amountLabel = UILabel().then { label in
        label.font = .xSemibold(12)
        label.textColor = .black
        label.textAlignment = .right
    }
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.selectionStyle = .none
        self.backgroundColor = .clear
        self.contentView.addSubviews([self.titleLabel, self.amountLabel])
        self.amountLabel.snp.makeConstraints { maker in
            maker.top.equalToSuperview().offset(16)
            maker.trailing.equalToSuperview().offset(-12)
            maker.centerY.equalTo(self.titleLabel.snp.centerY)
        }
        
        self.titleLabel.snp.makeConstraints { maker in
            maker.top.equalTo(16)
            maker.leading.equalToSuperview().offset(12)
            maker.right.equalTo(self.amountLabel.snp.left).offset(-16)
            maker.bottom.equalTo(0)
        }
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}
