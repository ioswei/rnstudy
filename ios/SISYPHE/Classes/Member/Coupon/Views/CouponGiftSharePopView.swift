//
//  CouponGiftSharePopView.swift
//  SISYPHE
//
//  Created by 王科茗 on 2024/3/15.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class CouponGiftSharePopView: CardPopBaseView {
    lazy var shareCardView = CouponGiftShareModuleView().then { view in
        view.dismissBlock = { [weak self] in
            self?.dismiss()
        }
    }
    
    var giftSuccessModel: CouponGiftShareModel = CouponGiftShareModel() {
        didSet {
            shareCardView.giftSuccessModel = giftSuccessModel
        }
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        backgroundColor = .xBlack(0.5)
        backViewHeight = 348+210.fit
        closeButton.isHidden = false
        titleLabel.isHidden = true
        backView.addSubview(shareCardView)
//        self.updateChoseList()
        self.backView.backgroundColor = .white
//        self.currentProgress = .success
//        familyIntroduceButton.isHidden = true
        backButton.isHidden = true
      
        shareCardView.snp.makeConstraints { make in
            make.top.equalTo(48)
            make.left.right.equalToSuperview()
            make.bottom.equalToSuperview()
        }
    }
}
