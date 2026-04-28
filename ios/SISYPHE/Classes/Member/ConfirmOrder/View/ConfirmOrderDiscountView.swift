//
//  ConfirmOrderDiscountView.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/7/24.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//


import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QHeightScreen
import UIKit

class ConfirmOrderDiscountView: QModalView {
    
    lazy var tableView = UITableView().then { tableView in
        tableView.separatorStyle = .none
        tableView.showsVerticalScrollIndicator = false
        tableView.backgroundColor = .xF7F7F7
        tableView.si.viewRadius(4)
        tableView.register(cellWithClass: DiscountItemCell.self)
        tableView.register(cellWithClass: DiscountItemTotalPriceCell.self)
        tableView.dataSource = self
        tableView.delegate = self
        tableView.bounces = false
    }
    
    private var dataArray:[ConfirmOrderDiscountItem] = [ConfirmOrderDiscountItem]() {
        didSet {
            var height = QHeightBottom + 52 + 54
            if !dataArray.isEmpty {
                dataArray.forEach { item in
                    height += item.rowHight
                }
            }
            height += 68.0 + 20.0 // totalHeight
            let threshold = QHeightScreen * (353.0 / 812.0)
            self.backViewHeight = threshold // min(height, threshold)
            if height  > threshold {
                self.tableView.isScrollEnabled = true
                self.tableView.snp.remakeConstraints { maker in
                    maker.leading.equalToSuperview().offset(16)
                    maker.trailing.equalToSuperview().offset(-16)
                    maker.top.equalTo(54)
                    maker.bottom.equalToSuperview().offset(-(QHeightBottom+52))
                }
            } else {
                self.tableView.isScrollEnabled = false
                self.tableView.snp.remakeConstraints { maker in
                    maker.leading.equalToSuperview().offset(16)
                    maker.trailing.equalToSuperview().offset(-16)
                    maker.top.equalTo(54)
                    maker.height.equalTo(height-54-QHeightBottom-52)
                }
            }
        }
    }
    
    private var discountAmount =  "0"
//    var result: ConfirmOrderCalculateResult? {
//        didSet {
//            var height = QHeightBottom + 52 + 54
//            if let result = self.result, !result.discountGoodsDetailList.isEmpty {
//                result.discountGoodsDetailList.forEach { item in
//                    height += item.rowHight
//                }
//            }
//            height += 68.0 + 20.0 // totalHeight
//            let threshold = QHeightScreen * (353.0 / 812.0)
//            self.backViewHeight = threshold // min(height, threshold)
//            if height  > threshold {
//                self.tableView.isScrollEnabled = true
//                self.tableView.snp.remakeConstraints { maker in
//                    maker.leading.equalToSuperview().offset(16)
//                    maker.trailing.equalToSuperview().offset(-16)
//                    maker.top.equalTo(54)
//                    maker.bottom.equalToSuperview().offset(-(QHeightBottom+52))
//                }
//            } else {
//                self.tableView.isScrollEnabled = false
//                self.tableView.snp.remakeConstraints { maker in
//                    maker.leading.equalToSuperview().offset(16)
//                    maker.trailing.equalToSuperview().offset(-16)
//                    maker.top.equalTo(54)
//                    maker.height.equalTo(height-54-QHeightBottom-52)
//                }
//            }
//            self.tableView.reloadData()
//        }
//    }

    func showData(dataArray: [ConfirmOrderDiscountItem], discountAmount: String, title: String) {
        self.titleLabel.text = title
        self.dataArray = dataArray
        self.discountAmount = discountAmount
        self.tableView.reloadData()
    }
    
    override func viewLayout() {
        super.viewLayout()
        self.titleLabel.font = .xRegular(16)
        self.titleLabel.text = "优惠明细"
        self.backView.addSubviews([self.tableView])
        self.tableView.snp.makeConstraints { maker in
            maker.leading.equalToSuperview().offset(16)
            maker.trailing.equalToSuperview().offset(-16)
            maker.top.equalTo(54)
            maker.bottom.equalToSuperview().offset(-(QHeightBottom+52))
        }
    }
}

extension ConfirmOrderDiscountView: UITableViewDataSource, UITableViewDelegate {

    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        if dataArray.count == 0 {
            return 0
        }
        return dataArray.count + 1
    }

    func tableView(_ tableView: UITableView, heightForRowAt indexPath: IndexPath) -> CGFloat {
        if indexPath.row == dataArray.count {
            return 68.0
        }
        return UITableView.automaticDimension
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        if indexPath.row == dataArray.count {
            let cell = tableView.dequeueReusableCell(withClass: DiscountItemTotalPriceCell.self)
            let amount = "- ¥ " + (self.discountAmount.double() ?? 0).priceString
            let attributedAmount = NSMutableAttributedString(string: amount)
            attributedAmount.addAttributes([.font: UIFont.sBold(12)], range: NSRange(location: 0, length: 4))
            cell.totalDiscountLabel.attributedText = attributedAmount
            return cell
        } else {
            let cell = tableView.dequeueReusableCell(withClass: DiscountItemCell.self)
            let item = dataArray[indexPath.row]
            cell.titleLabel.text = item.activityName
            let amount = "- ¥ " + (item.discountPrice.double() ?? 0).priceString
            let attributedAmount = NSMutableAttributedString(string: amount)
            attributedAmount.addAttributes([.font: UIFont.xSemibold(10)], range: NSRange(location: 0, length: 4))
            cell.amountLabel.attributedText = attributedAmount
            return cell
        }
    }
}

class DiscountItemTotalPriceCell: UITableViewCell {

    lazy var bottomView = UIView().then { view in
        view.backgroundColor = .clear
        let separator = UIView()
        separator.backgroundColor = UIColor(hex: 0xD9D9D9)!
        view.addSubview(separator)
        separator.snp.makeConstraints { maker in
            maker.leading.equalToSuperview().offset(12)
            maker.trailing.equalToSuperview().offset(-12)
            maker.top.equalToSuperview().offset(15.5)
            maker.height.equalTo(0.5)
        }

        let totalNameLabel = UILabel()
        totalNameLabel.font = .xMedium(16)
        totalNameLabel.text = "优惠金额合计"
        view.addSubview(totalNameLabel)
        totalNameLabel.snp.makeConstraints { maker in
            maker.leading.equalToSuperview().offset(12)
            maker.top.equalTo(separator.snp.bottom).offset(16)
        }
        
        view.addSubview(self.totalDiscountLabel)
        self.totalDiscountLabel.snp.makeConstraints { maker in
            maker.trailing.equalToSuperview().offset(-12)
            maker.centerY.equalTo(totalNameLabel.snp.centerY)
        }
    }

    lazy var totalDiscountLabel = UILabel().then { label in
        label.font = .sBold(14)
        label.textColor = .xC50000
        let attributedText = NSMutableAttributedString(string: "- ¥ 0.00")
        attributedText.addAttribute(.font, value: UIFont.sBold(12), range: NSRange(location: 0, length: 4))
        label.attributedText = attributedText
    }


    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.selectionStyle = .none
        self.backgroundColor = .clear
        self.contentView.addSubviews([self.bottomView])
        self.bottomView.snp.makeConstraints { maker in
            maker.edges.equalToSuperview()
        }
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}

