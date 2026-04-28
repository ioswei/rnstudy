//
//  ThemeBuyViewCell.swift
//  SISYPHE
//
//  Created by liyuanbo on 2019/11/26.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.DisposeBag
import SnapKit
import UIKit

class ArticleBuyViewCell: UITableViewCell {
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
        self.contentView.addSubview(self.checkBox)
        self.contentView.addSubview(self.advanceSaleDescribeButton)
        self.makeConstraints()
    }

    var isOnSaleStatus: Bool = false {
        didSet {
            self.advanceSaleDescribeButton.titleLabel?.font = .xRegular(12)
            self.advanceSaleDescribeButton.setTitle("暂未开售", for: .normal)
            self.advanceSaleDescribeButton.isHidden = !self.isOnSaleStatus
            self.advanceSaleDescribeButton.setTitleColor(.xD7A462, for: .normal)
            self.advanceSaleDescribeButton.setImage(EFIconFontSisypheTool.imageArrowRight(color: .xD7A462, size: 16), for: .normal)
            self.advanceSaleDescribeButton.si.imagePosition(at: .right, space: 2)
        }
    }

    var advanceStatus: Bool = false {
        didSet {
            self.advanceSaleDescribeButton.titleLabel?.font = .xRegular(12)
            self.advanceSaleDescribeButton.setTitle("预售未开始", for: .normal)
            self.advanceSaleDescribeButton.isHidden = !self.advanceStatus
            self.advanceSaleDescribeButton.setTitleColor(.xD7A462, for: .normal)
            self.advanceSaleDescribeButton.setImage(EFIconFontSisypheTool.imageArrowRight(color: .xD7A462, size: 16), for: .normal)
            self.advanceSaleDescribeButton.si.imagePosition(at: .right, space: 2)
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
        self.checkBox.snp.makeConstraints {
            $0.leading.equalToSuperview().offset(16)
            $0.centerY.equalTo(bookView.snp.centerY)
            $0.width.height.equalTo(20)
        }
        self.advanceSaleDescribeButton.snp.makeConstraints { make in
            make.bottom.equalTo(self.bookView.countView)
            make.right.equalTo(-12)
            make.height.equalTo(20)
//            make.width.equalTo(100)
        }
        self.advanceSaleDescribeButton.si.setEnlargeEdge(top: 12, bottom: 10, left: 16, right: 20)
        self.advanceSaleDescribeButton.si.imagePosition(at: .right, space: -1)
    }

    /// 停售文案
    func setupStopOnSale(stopOnSale: Bool, onSaleString: String) {
        self.advanceSaleDescribeButton.setTitle(onSaleString, for: .normal)
        self.advanceSaleDescribeButton.titleLabel?.font = .xRegular(10)
        self.advanceSaleDescribeButton.isHidden = !stopOnSale
        self.advanceSaleDescribeButton.setTitleColor(.x999999, for: .normal)
        self.advanceSaleDescribeButton.setImage(EFIconFontSisypheTool.imageArrowRight(color: .x999999, size: 12), for: .normal)
        self.advanceSaleDescribeButton.si.imagePosition(at: .right, space: 0)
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

    lazy var advanceSaleDescribeButton: UIButton = {
        var button = UIButton()
        button = button.advanceBuyButton()
        button.isUserInteractionEnabled = true
        button.addTarget(self, action: #selector(click), for: .touchUpInside)
        return button
    }()

    lazy var checkBox = UIImageView().then {
        $0.image = R.image.ic_selected_n()
        $0.highlightedImage = R.image.ic_selected_s()
    }
}
