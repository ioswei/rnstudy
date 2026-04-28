//
//  DrawTopicPreviewCell.swift
//  SISYPHE
//
//  Created by sy.best on 2023/4/11.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import class RxSwift.DisposeBag
import protocol SiSYPHEBase.BaseCellDelegate
import class SiSYPHEBase.BaseCell
import let SiSYPHEBase.QWidthScreen
import SiSYPHEBase
import RxSwift
import Foundation
import SnapKit

// MARK: - class DrawTopicPreviewCell
class DrawTopicPreviewCell: UICollectionViewCell, BaseCellDelegate {
    var delegate: BaseCellDelegate?
    var disposeBag = DisposeBag()
    override func prepareForReuse() {
        super.prepareForReuse()
        self.disposeBag = DisposeBag()
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
        self.itemView.delegate = self
    }

    override func layoutSubviews() {
        super.layoutSubviews()
        if self.frame.size.width > 0 && self.frame.size.width > QWidthScreen/2.0 {
            self.updateLayout(smallStyle: false)
        } else {
            self.updateLayout()
        }
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    func viewLayout() {
        self.contentView.addSubview(self.itemView)
        self.itemView.snp.makeConstraints { (maker) in
            maker.edges.equalToSuperview()
        }
    }

    var model: FocusConfigModel? {
        didSet {
            self.itemView.model = self.model
        }
    }

    func updateLayout(smallStyle: Bool = true) {
        if smallStyle {
            self.itemView.titleLabel.font = .xSemibold(12)
            self.itemView.titleLabel.snp.remakeConstraints { (maker) in
                maker.trailing.equalToSuperview().offset(-12)
                maker.left.equalTo(6)
                maker.top.equalTo(8)
            }
        } else {
            self.itemView.titleLabel.font = .xSemibold(16)
            self.itemView.titleLabel.snp.remakeConstraints { (maker) in
                maker.trailing.equalToSuperview().offset(-12)
                maker.left.top.equalTo(12)
            }
        }
    }
    
    var isPreView: Bool = false {
        didSet {
            self.itemView.isPreView = self.isPreView
        }
    }

    // MARK: - Properties
    lazy var itemView = CherishDrawTopicVerticalItemView()
    class func cellSize(model: CherishDrawTopicModel, indexPath: IndexPath) -> CGSize {
        let itemCounts = model.focusConfigModels?.count ?? 0
        let minWidth = (QWidthScreen-32-13*2)/3.0
        let minHeight = minWidth*157.0/106.0
        if indexPath.section == 0 {
            if itemCounts > 3 {
                return CGSize.init(width: minWidth-0.5, height: minHeight)
            } else {
                if itemCounts == 3 {
                    if indexPath.item == 0 {
                        return CGSize.init(width: QWidthScreen - 32.0 - minWidth - 16 - 0.5, height: minHeight*2+16)
                    } else {
                        return CherishDrawTopicVerticalTwoCell.cellSize(model: model)
                    }
                } else {
                    return CGSize.init(width: (QWidthScreen - 32.0 - 16) / 2.0 - 0.5, height: (QWidthScreen - 32.0 - 16) / 2.0*245.0/164.0)
                }
            }
        } else {
            return CGSize.init(width: minWidth-0.5, height: minHeight)
        }
    }

    func action(model: Any?) {
        self.delegate?.action?(model: model)
    }
}

