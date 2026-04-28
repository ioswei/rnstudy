//
//  MessageCommentSegmentView.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2020/12/23.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//


import typealias SiSYPHEBase.FunctionParam
import typealias SiSYPHEBase.Function
import let SiSYPHEBase.QWidthScreen
import PPBadgeViewSwift
import UIKit

class MessageCommentSegmentView: UIView {

    override init(frame: CGRect) {
        super.init(frame: frame)
        viewLayout()
    }

    override func layoutSubviews() {
        super.layoutSubviews()
        self.sliderLineView.frame = CGRect.init(x: kSegmentedMargin, y: self.height-2, width: (QWidthScreen-kSegmentedMargin*2)/2.0, height: 2)
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    //MARK: - viewLayout
    func viewLayout() {
        self.backgroundColor = .white

        let buttonWidth = (QWidthScreen-kSegmentedMargin*2)/2.0
        self.addSubview(commentButton)
        self.commentButton.snp.makeConstraints { (maker) in
            maker.top.bottom.equalTo(0)
            maker.width.equalTo(buttonWidth)
            maker.left.equalTo(kSegmentedMargin)
        }

        self.addSubview(thumbsUpButton)
        self.thumbsUpButton.snp.makeConstraints { (maker) in
            maker.top.bottom.equalTo(0)
            maker.width.equalTo(buttonWidth)
            maker.left.equalTo(commentButton.snp.right)
        }

        self.addSubview(bottomLineView)
        self.bottomLineView.snp.makeConstraints { (maker) in
            maker.left.bottom.right.equalTo(0)
            maker.height.equalTo(0.5)
        }

        self.addSubview(sliderLineView)

        self.commentButton.titleLabel?.pp.badgeView.backgroundColor = .xE91331
        self.thumbsUpButton.titleLabel?.pp.badgeView.backgroundColor = .xE91331

        self.commentButton.titleLabel?.pp.badgeView.font = .xRegular(12)
        self.thumbsUpButton.titleLabel?.pp.badgeView.font = .xRegular(12)

        self.commentButton.titleLabel?.pp.moveBadge(x: 10, y: 5)
        self.thumbsUpButton.titleLabel?.pp.moveBadge(x: 10, y: 5)

        self.commentButton.titleLabel?.pp.badgeView.isHidden = true
        self.thumbsUpButton.titleLabel?.pp.badgeView.isHidden = true
    }

    var commentCount: Int = 0 {
        didSet {
            self.commentButton.titleLabel?.pp.addBadge(text: self.numberDisplay(number: commentCount))
            self.commentButton.titleLabel?.pp.badgeView.isHidden = (commentCount == 0)
        }
    }

    var thumbsUpCount: Int = 0 {
        didSet {
            self.thumbsUpButton.titleLabel?.pp.addBadge(text: self.numberDisplay(number: thumbsUpCount))
            self.thumbsUpButton.titleLabel?.pp.badgeView.isHidden = (thumbsUpCount == 0)
        }
    }
    /// 显示转换
    /// - Parameter number: number
    /// - Returns: “0”
    func numberDisplay(number: Int = 0) -> String {
        if number > 99 {
            return "99+"
        } else {
            return "\(number)"
        }
    }
    //MARK: - lazy
    lazy var commentButton = UIButton().then {
        $0.isHighlighted = false
        $0.setTitle("评论我的", for: .normal)
        $0.titleLabel?.font = .xMedium(16)
        $0.setTitleColor(UIColor.black, for: .selected)
        $0.setTitleColor(UIColor.x666666, for: .normal)
        $0.isSelected = true
        $0.addTarget(self, action: #selector(clickAction(sender:)), for: .touchUpInside)
        $0.tag = 0
    }

    lazy var thumbsUpButton = UIButton().then {
        $0.isHighlighted = false
        $0.setTitle("点赞我的", for: .normal)
        $0.titleLabel?.font = .xRegular(16)
        $0.setTitleColor(UIColor.black, for: .selected)
        $0.setTitleColor(UIColor.x666666, for: .normal)
        $0.addTarget(self, action: #selector(clickAction(sender:)), for: .touchUpInside)
        $0.tag = 1
    }

    lazy var sliderLineView = UIView().then {
        $0.backgroundColor = .adapterColor("#1B8649")
        $0.cornerRadius = 1

    }

    lazy var bottomLineView = UIView().then {
        $0.backgroundColor = UIColor.clear
    }

    @objc func clickAction(sender: UIButton) {
        self.selectIndex = sender.tag
        self.functionBlock?(sender.tag)
    }

    var functionBlock: FunctionParam?

    var selectIndex: Int = 0 {
        didSet {

            if selectIndex == oldValue {
                return
            }
            if self.selectIndex == 0 {
                self.commentButton.titleLabel?.font = .xMedium(16)
                self.thumbsUpButton.titleLabel?.font = .xRegular(16)

                self.commentButton.isSelected = true
                self.thumbsUpButton.isSelected = false

                self.commentButton.isUserInteractionEnabled = false
                self.thumbsUpButton.isUserInteractionEnabled = true

                UIView.animate(withDuration: 0.3) {
                    self.sliderLineView.x = kSegmentedMargin
                }

            } else if self.selectIndex == 1 {

                self.commentButton.titleLabel?.font = .xRegular(16)
                self.thumbsUpButton.titleLabel?.font = .xMedium(16)

                self.commentButton.isSelected = false
                self.thumbsUpButton.isSelected = true

                self.commentButton.isUserInteractionEnabled = true
                self.thumbsUpButton.isUserInteractionEnabled = false

                UIView.animate(withDuration: 0.3) {
                    self.sliderLineView.x = QWidthScreen/2.0
                }
            }
        }
    }
}
