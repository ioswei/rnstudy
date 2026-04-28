//
//  ActivitiesToolBuyCell.swift
//  SISYPHE
//
//  Created by Link on 2023/2/23.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//


import class RxSwift.DisposeBag
import UIKit
import SnapKit

class ActivitiesToolBuyCell: UITableViewCell {

    var disposeBag = DisposeBag()

    override func prepareForReuse() {
        super.prepareForReuse()
        self.disposeBag = DisposeBag()
    }

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.viewLayout()
    }

    @available(*, unavailable)
    required init?(coder aDecoder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    // MARK: - viewLayout
    func viewLayout() {
        self.selectionStyle = .none
        self.contentView.addSubview(self.bookView)
        self.contentView.addSubview(self.line)
        self.contentView.addSubview(self.checkBox)
        self.contentView.addSubview(self.advanceSaleDescribeButton)
        self.makeConstraints()
    }

    override func layoutSubviews() {
        super.layoutSubviews()
        DispatchQueue.main.asyncAfter(deadline: .now()) {
            QTools.drawLineDashByCAShapeLayer(self.line, 4, 4, UIColor.xE5E5E5, true)
        }
    }
    
    var isOnSaleStatus: Bool = false {
        didSet {
            advanceSaleDescribeButton.font = .xRegular(12)
            advanceSaleDescribeButton.text = "暂未开售"
//            self.advanceSaleDescribeButton.setTitle("暂未开售", for: .normal)
            self.advanceSaleDescribeButton.isHidden = !self.isOnSaleStatus
        }
    }
    
    var advanceStatus: Bool = false {
        didSet {
            advanceSaleDescribeButton.font = .xRegular(12)
            advanceSaleDescribeButton.text = "预售未开始"
//            self.advanceSaleDescribeButton.setTitle("预售未开始", for: .normal)
            self.advanceSaleDescribeButton.isHidden = !self.advanceStatus
        }
    }
    
    var goodsModel: ArticleGoodsModel?
    // MARK: - makeConstraints
    func makeConstraints() {
        self.bookView.snp.makeConstraints {
            $0.trailing.equalToSuperview().offset(-16)
            $0.leading.equalTo(48)
//            $0.height.equalTo(135)
            $0.top.equalTo(10)
            $0.bottom.equalTo(-10)
        }
        self.line.snp.makeConstraints {
            $0.top.left.right.equalToSuperview()
            $0.height.equalTo(0.5)
        }
        self.checkBox.snp.makeConstraints {
            $0.leading.equalToSuperview().offset(16)
            $0.centerY.equalTo(bookView.snp.centerY)
            $0.width.height.equalTo(20)
        }
        self.advanceSaleDescribeButton.snp.makeConstraints { make in
            make.bottom.equalTo(self.bookView.countView)
            make.right.equalTo(-12)
            make.height.equalTo(20)
//            make.width.equalTo(70)
            make.height.equalTo(24)
        }
    }
    
    /// 停售文案
    func setupStopOnSale(stopOnSale: Bool, onSaleString: String) {
        advanceSaleDescribeButton.font = .xRegular(10)
        advanceSaleDescribeButton.text = onSaleString
        self.advanceSaleDescribeButton.isHidden = !stopOnSale
    }

    @objc func click() {
        if let buyView = self.superview?.superview?.superview as? ArticleBuyView {
            buyView.dismiss()
        }
        if let goodsModel = self.goodsModel {
            let vcModel = GoodsLinkModel(spuType: goodsModel.spuType, spuCode: goodsModel.spuCode)
            QLink.linkGoodsVC(from: vcModel)
        }
    }
    
    // MARK: - - lazy
    lazy var bookView: BookDetailView = {
        let view = BookDetailView()
        return view
    }()
    lazy var advanceSaleDescribeButton: PaddingLabel = {
        var button = PaddingLabel()
        button.qk.setProperty(font: UIFont.xRegular(12), title: "", fontColor: UIColor.xC1C1C1)
        button.backgroundColor = .xF0F0F0
        button.textInsets = UIEdgeInsets(top: 0, left: 8, bottom: 0, right: 8)
        button.cornerRadius = 2
        return button
    }()

    lazy var line: UIView = {
        let view = UIView.init()
        return view
    }()

    lazy var checkBox = UIImageView().then {
        $0.image = R.image.ic_selected_n()
        $0.highlightedImage = R.image.ic_selected_s()
    }
}

