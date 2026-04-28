//
//  CommentBaseModuleView.swift
//  SISYPHE
//
//  Created by Link on 2022/3/18.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import Lottie

let kMaxCommentLine = 5
let kCommentOpenString = NSMutableAttributedString.init(string: "...展开").then { string in
    string.addAttribute(.foregroundColor, value: UIColor.adapterColor("#000000"), range: NSRange(location: 0, length: 3))
    string.addAttribute(.foregroundColor, value: UIColor.clear, range: NSRange(location: 3, length: 2))
    string.addAttribute(.font, value: UIFont.xLight(14), range: NSRange(location: 0, length: 5))
}
let kCommentCloseString = NSMutableAttributedString.init(string: "收起").then { string in
    string.addAttribute(.foregroundColor, value: UIColor.clear, range: NSRange(location: 0, length: 2))
    string.addAttribute(.font, value: UIFont.xLight(14), range: NSRange(location: 0, length: 2))
}

/// 活动状态
enum CommentLevelType: Int {
    case one = 0 // 一级评论
    case two = 1 // 二级评论
    case shareTwo = 2 // 分享二级评论
}
class CommentBaseModuleView: UIView, WriteOffLblProtocol {
    var openActionBlock: (() -> Void)?
    
    lazy var replayButton = UIButton().then { btn in
        btn.adjustsImageWhenHighlighted = false
        btn.layer.cornerRadius = 2.0
    }

    lazy var replayCountLbl = UILabel().then { lable in
        lable.textColor = .adapterColor("#046626")
        lable.font = .xSemibold(12)
        lable.text = ""
    }

    lazy var repayCountImg = UIImageView(image: R.image.ic_detail_arrow_green()).then { imageView in
        imageView.clipsToBounds = true
    }

    lazy var showMoreButton = UIButton().then { button in
        button.adjustsImageWhenHighlighted = false
        button.isHidden = true
    }

    lazy var showMoreLbl = UILabel().then { lable in
        lable.textColor = .xC9A063
        lable.font = .xRegular(12)
        lable.text = "展开更多回复"
    }

    lazy var showMoreImg = UIImageView(image: R.image.comment_detail_arrow_more())

    lazy var moreButton = UIButton().then { btn in
        btn.setImage(R.image.ic_comment_more(), for: .normal)
    }

    lazy var likeButton = UIButton().then { _ in
    }

    lazy var likeAnimationImageView: LottieAnimationView = {
        let imageView = LottieAnimationView()
        imageView.loopMode = .playOnce
        return imageView
    }()

    var selectedLike: Bool = false {
        didSet {
            if selectedLike != oldValue {
                if selectedLike == true {
                    if upSelectedDelay == false {
                        likeAnimationImageView.currentProgress = 1
                    } else {
                        upSelectedDelay = false
                    }
                } else {
                    likeAnimationImageView.currentProgress = 0
                }
            }
        }
    }

    /// 动画开始，不使用刷新UI
    var upSelectedDelay = false

    lazy var likeLbl = UILabel().then { label in
        label.text = ""
        label.textColor = .x7A7A7A
        label.font = .xRegular(12)
    }

    lazy var timeLbl = UILabel().then { label in
        label.textColor = .x999999
        label.font = .xRegular(12)
        label.text = ""
    }
    
    lazy var ipAddressLabel: UILabel = {
        let view = UILabel()
        view.font = .xRegular(12)
        view.textColor = .x999999
        view.text = ""
        return view
    }()
    
    lazy var writeOffLbl = self.getWriteOffLbl()
}
