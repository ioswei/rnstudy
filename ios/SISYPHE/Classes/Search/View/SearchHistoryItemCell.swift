//
//  SearchHistoryItemCell.swift
//  SISYPHE
//
//  Created by trimaximus on 2020/7/6.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//


import class RxSwift.DisposeBag
import enum SiSYPHEBase.VerticalAlignment
import let SiSYPHEBase.QWidthScreen
import SiSYPHEUIKit
import UIKit

class SearchHistoryItemCell: UICollectionViewCell {

    var disposeBag = DisposeBag()

    override func prepareForReuse() {
        super.prepareForReuse()
        self.disposeBag = DisposeBag()
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
    }

    required init?(coder: NSCoder) {
        super.init(coder: coder)
        self.viewLayout()
    }
    
    lazy var contentBackView = UIView().then {
        $0.backgroundColor = .xF5F5F5
        $0.cornerRadius = 16
    }

    func viewLayout() {
        self.backgroundView = contentBackView

        self.addSubview(titleButton)
        self.titleButton.snp.makeConstraints { (maker) in
            maker.top.bottom.equalToSuperview()
            maker.leading.equalToSuperview().offset(12)
            maker.trailing.equalToSuperview().offset(-12)
        }
    }

    class func calculateCellSize(itemTitle: String, _ noNeedShowAll: Bool = true, _ showAll: Bool = true, _ index: Bool = false) -> CGSize {
        let height: CGFloat = 32
        let width = NSString(string: itemTitle).boundingRect(with: CGSize(width: CGFloat.greatestFiniteMagnitude, height: 22),
                                                             options: [.usesFontLeading, .usesLineFragmentOrigin],
                                                             attributes: [.font: UIFont.sRegular14],
                                                             context: nil).width

        if noNeedShowAll == true  || showAll == true {
            return CGSize(width: min(QWidthScreen - 32, max(32, width + 25 + 10)), height: height)
        } else {
            if index == true {
                return CGSize(width: min(QWidthScreen - 80, max(32, width + 25 + 10)), height: height)
            } else {
                return CGSize(width: min(QWidthScreen - 32, max(32, width + 25 + 10)), height: height)
            }
        }
    }

    var isTopButtonStyle: Bool = false {
        didSet {
            if isTopButtonStyle == false {
                self.titleButton.snp.remakeConstraints { (maker) in
                    maker.top.bottom.equalToSuperview()
                    maker.leading.equalToSuperview().offset(12)
                    maker.trailing.equalToSuperview().offset(-12)
                }
            } else {
                self.titleButton.snp.remakeConstraints { (maker) in
                    maker.edges.equalToSuperview()
                }
            }
        }
    }
    
    // MARK: Properties
    lazy var titleButton = UIButton().then { (button) in
        button.backgroundColor = .clear
        button.setTitleColor(.x7A7A7A, for: .normal)
        button.titleLabel?.font = .xRegular(14.fit)
        button.titleLabel?.lineBreakMode = .byTruncatingTail
        button.isUserInteractionEnabled = false
        button.contentVerticalAlignment = .center
        button.contentHorizontalAlignment = .center
    }

}
