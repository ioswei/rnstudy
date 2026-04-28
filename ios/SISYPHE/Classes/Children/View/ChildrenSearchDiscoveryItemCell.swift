//
//  ChildrenSearchDiscoveryItemCell.swift
//  SISYPHE
//
//  Created by 张晨曦 on 2022/11/14.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.DisposeBag
import enum SiSYPHEBase.VerticalAlignment
import let SiSYPHEBase.QWidthScreen

import UIKit


class ChildrenSearchDiscoveryItemCell: UICollectionViewCell {
    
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
    
    private let bgView: UIView =  {
        let backgroundView = UIView()
        backgroundView.backgroundColor = .xF5F5F5
        backgroundView.cornerRadius = 16
        return backgroundView
    }()
    
    func viewLayout() {
        self.backgroundView = bgView
        
        self.addSubview(titleButton)
        self.titleButton.snp.makeConstraints { (maker) in
            maker.top.bottom.equalToSuperview()
            maker.leading.equalToSuperview().offset(12)
            maker.trailing.equalToSuperview().offset(-12)
        }
    }
    
    class func calculateCellSize(itemTitle: String, itemType: Bool) -> CGSize {
        let height: CGFloat = 32
        let width = NSString(string: itemTitle).boundingRect(with: CGSize(width: CGFloat.greatestFiniteMagnitude, height: 22),
                                                             options: [.usesFontLeading, .usesLineFragmentOrigin],
                                                             attributes: [.font: UIFont.xRegular(14.fit)],
                                                             context: nil).width
        
        if itemType == true {
            return CGSize(width: min(QWidthScreen - 32, max(32, width + 33 + 17)), height: height)
        } else {
            return CGSize(width: min(QWidthScreen - 32, max(32, width + 33)), height: height)
        }
    }
    
    func configData(model: Discovery) {
        if model.hotTag == true {
            titleButton.setImage(R.image.children_search_hotTag(), for: .normal)
            titleButton.setTitleColor(.adapterColor("#9A5913"), for: .normal)
            titleButton.titleLabel?.font = .xRegular(14.fit)
            bgView.backgroundColor = .adapterColor("#FFE9C7")
            titleButton.si.imagePosition(at: .left, space: 4)
        } else {
            titleButton.setImage(nil, for: .normal)
            titleButton.setTitleColor(.x7A7A7A, for: .normal)
            titleButton.titleLabel?.font = .xRegular(14.fit)
            bgView.backgroundColor = .xF5F5F5
        }
        titleButton.setTitle(model.discoveryKey, for: .normal)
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


