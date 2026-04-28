//
//  SImageCell.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/5/8.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QWidthScreen
import UIKit

class SImageCell: UICollectionViewCell {
    private static let length = (QWidthScreen - 10) / 4
    static let size = CGSize(width: length.floor, height: length.floor)

    let imageView = UIImageView().then { imageView in
        imageView.clipsToBounds = true
        imageView.contentMode = .scaleAspectFill
    }

    lazy var selectionButton = NoHighlightButton().then { button in
        button.titleLabel?.font = .xMedium(14)
        button.setBackgroundImage(R.image.imImageNormal(), for: .normal)
        button.setBackgroundImage(R.image.imImageSelected(), for: .selected)
        button.setTitleColor(.clear, for: .normal)
        button.setTitleColor(.white, for: .selected)
        button.addTarget(self, action: #selector(self.selectionButtonClicked), for: .touchUpInside)
        button.si.setEnlargeEdge(top: 4, bottom: 4, left: 4, right: 4)
    }

    var selectionClosure: ((SImageCell) -> Void)?

    override init(frame: CGRect) {
        super.init(frame: frame)
        self.contentView.addSubview(self.imageView)
        self.imageView.snp.makeConstraints { maker in
            maker.edges.equalToSuperview()
        }

        self.contentView.addSubview(self.selectionButton)
        self.selectionButton.snp.makeConstraints { maker in
            maker.width.height.equalTo(20)
            maker.top.equalToSuperview().offset(4)
            maker.trailing.equalToSuperview().offset(-4)
        }
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    @objc func selectionButtonClicked() {
        self.selectionClosure?(self)
    }
}
