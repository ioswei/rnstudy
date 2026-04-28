//
//  IndexRankCell.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/5/24.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import class SiSYPHEBase.BaseCell
import typealias SiSYPHEBase.Function
import typealias SiSYPHEBase.FunctionParam
import let SiSYPHEBase.QWidthScreen
import enum SiSYPHEBase.VerticalAlignment
import let SiSYPHEBase.kMargin
import SnapKit
import SwifterSwift
import Then
import UIKit

class IndexRankCell: BaseCell {
    var didSelect: FunctionParam?

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.selectionStyle = .none
        self.backgroundColor = .clear
        self.contentView.addSubviews([shadowView, self.frameView, self.labelView])
        self.frameView.addSubviews([topBackgoundView, self.collectionView, topDashLine, bottomDashLine, self.titleLabel, countModule])
        self.makeConstraints()
        self.countModule.isHidden = true
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    // 是否是榜单列表页面
    var isOpen = false {
        didSet {
            if isOpen {
                self.collectionView.snp.remakeConstraints { make in
                    make.top.equalTo(self.titleLabel.snp.bottom).offset(21)
                    make.height.equalTo(IndexRankGoodsCell.size.height * 3 + 20)
                    make.leading.trailing.equalToSuperview()
                    make.bottom.equalTo(-44)
                }

                self.titleLabel.snp.remakeConstraints { make in
                    make.leading.equalTo(kMargin)
                    make.top.equalToSuperview().offset(21)
                    make.trailing.equalTo(-kMargin)
                }
                self.countModule.isHidden = false
                self.titleLabel.font = .sBold18
                bottomDashLine.isHidden = false
            } else {
                self.collectionView.snp.remakeConstraints { make in
                    make.top.equalTo(self.titleLabel.snp.bottom).offset(21)
                    make.height.equalTo(IndexRankGoodsCell.size.height * 3 + 20)
                    make.leading.trailing.equalToSuperview()
                    make.bottom.equalToSuperview()
                }
                bottomDashLine.isHidden = true
                self.countModule.isHidden = true
                self.titleLabel.snp.remakeConstraints { make in
                    make.leading.equalToSuperview().offset(16)
                    make.top.equalToSuperview().offset(21)
                    make.trailing.equalToSuperview().offset(-42)
                }
            }
        }
    }

    // MARK: - makeConstraints

    func makeConstraints() {
        bottomDashLine.isHidden = true
        shadowView.snp.makeConstraints { make in
            make.edges.equalTo(frameView)
        }
        self.frameView.snp.makeConstraints { make in
            make.top.equalToSuperview()
            make.leading.equalToSuperview().offset(16)
            make.trailing.equalToSuperview().offset(-16)
            make.bottom.equalToSuperview().offset(-16)
        }

        topBackgoundView.snp.makeConstraints { make in
            make.left.top.right.equalToSuperview()
            make.height.equalTo(102.fit)
        }

        self.labelView.snp.makeConstraints { make in
            make.right.equalToSuperview().offset(-10)
            make.top.equalToSuperview().offset(12)
            make.size.equalTo(CGSize(width: 48, height: 27))
        }

        self.titleLabel.snp.makeConstraints { make in
            make.leading.equalToSuperview().offset(16)
            make.top.equalToSuperview().offset(21)
            make.trailing.equalToSuperview().offset(-42)
        }
        self.collectionView.snp.makeConstraints { make in
            make.top.equalTo(self.titleLabel.snp.bottom).offset(21)
            make.height.equalTo(IndexRankGoodsCell.size.height * 3 + 20)
            make.leading.trailing.equalToSuperview()
            make.bottom.equalToSuperview().offset(-6)
        }

        topDashLine.snp.makeConstraints { make in
            make.left.right.top.equalTo(collectionView)
            make.height.equalTo(1)
        }
        bottomDashLine.snp.makeConstraints { make in
            make.left.right.equalTo(collectionView)
            make.top.equalTo(collectionView.snp.bottom)
            make.height.equalTo(1)
        }

        countModule.snp.makeConstraints { make in
            make.right.equalToSuperview().offset(-12)
            make.bottom.equalToSuperview().offset(-15)
            make.height.equalTo(18)
        }
//        self.thumbButton.snp.makeConstraints { make in
//            make.trailing.equalToSuperview().offset(-18)
//            make.top.equalTo(bottomDashLine).offset(12)
//            make.height.equalTo(20)
//        }
//        self.viewButton.snp.makeConstraints { make in
//            make.right.equalTo(self.thumbButton.snp.left).offset(-14)
//            make.centerY.height.equalTo(self.thumbButton)
//        }
    }

    override var model: Any? {
        didSet {
            if let model = self.model as? ArticleListModel {
                self.titleLabel.text = model.title
                self.titleLabel.si.lineHeight(UIFont.font_title_serif_02_600().slineHeight, titleLabel.textAlignment, lineBreakMode: .byTruncatingTail)
//                countModule.zanLabel.text = model.thumbsUpNumStr
//                countModule.commentLabel.text = model.commentNumStr
                countModule.setupZanLabel(count: model.thumbsUpNumStr)
                countModule.setupCommentLabel(count: model.commentNumStr)

                self.collectionView.model = model.goodsDTOS
            }
        }
    }

    class func getCellHeight(_ cell: IndexRankCell, _ model: Any?) -> CGFloat {
        cell.model = model
        return cell.si.calculateCellHeight()
    }

    lazy var collectionView: RankListContentView = RankListContentView()

    let titleLabel = UILabel().then { label in
        label.font = .font_title_serif_02_600()
        label.numberOfLines = 1
        label.textAlignment = .left
        label.lineBreakMode = .byTruncatingTail
        label.textColor = .x046626
        label.text = "　　　　　　　　"
        label.si.lineHeight(UIFont.font_title_serif_02_600().slineHeight)
    }

    lazy var topBackgoundView = UIImageView().then { view in
        view.cornerRadius = 4
        view.image = R.image.mouth_rank_back()
    }

    let countModule = ZanViewViewModule()

    let frameView = UIView().then { view in
        view.backgroundColor = .white
        view.cornerRadius = 4
    }

    let shadowView = UIView().then { view in
        view.backgroundColor = .white
        view.si.addShadowRoundCorner(corner: 4)
    }

    let labelView = UIButton().then { button in
        button.isUserInteractionEnabled = false

        button.setBackgroundImage(R.image.ic_card_3(), for: .normal)
    }

    /// 虚线
    private let topDashLine: UIImageView = UIImageView.initDashLine(lineWith: QWidthScreen - 32)
    private let bottomDashLine: UIImageView = UIImageView.initDashLine(lineWith: QWidthScreen - 32)
}
