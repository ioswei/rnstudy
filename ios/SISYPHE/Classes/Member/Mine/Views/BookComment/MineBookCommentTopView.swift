//
//  MineBookCommentTopView.swift
//  SISYPHE
//
//  Created by 何文学 on 2022/11/25.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//


import UIKit
import SnapKit
import RxCocoa
import SwifterSwift


enum  MineBookCommentViewType {
    case comment, digest
}

class MineBookCommentTopView: UIView {
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func viewLayout() {
        self.backgroundColor = .white
        self.addSubview(self.logoImageView)
        self.logoImageView.snp.makeConstraints { make in
            make.right.bottom.equalToSuperview()
        }
        
        self.addSubview(self.titleLabel)
        self.titleLabel.snp.makeConstraints { (maker) in
            maker.left.equalTo(16)
            maker.bottom.equalTo(-16)
            maker.width.equalTo(250)
        }
        
        self.addSubview(self.rightView)
        self.rightView.snp.makeConstraints { make in
            make.right.equalToSuperview().offset(-16)
            make.height.equalTo(44)
            make.width.equalTo(200)
            make.centerY.equalTo(titleLabel.snp.centerY)
        }
    }
    var isBookLayout: Bool = false {
        didSet {
            if self.isBookLayout {
                if let lable = self.rightView.viewWithTag(10) as? UILabel {
                    lable.text = "按发布时间查看"
                }
                if let imageView = self.rightView.viewWithTag(11) as? UIImageView {
                    imageView.image = R.image.mine_BookDate_icon()
                }
            } else {
                if let lable = self.rightView.viewWithTag(10) as? UILabel {
                    lable.text = "按书籍查看"
                }
                if let imageView = self.rightView.viewWithTag(11) as? UIImageView {
                    imageView.image = R.image.mine_BookLook_icon()
                }
            }
        }
    }
    var allCount: Int = 0
    var currenCount: Int = 0
    var viewType: MineBookCommentViewType = .comment {
        didSet {
            if self.viewType != .comment {
                self.rightView.isHidden = false
                self.titleLabel.text = "开始记录书摘 \(self.currenCount) 天\n摘录来自 \(self.allCount) 本书"
                self.logoImageView.snp.remakeConstraints { make in
                    make.left.bottom.equalToSuperview()
                }
            } else {
                self.rightView.isHidden = true
                self.titleLabel.text = "开始写书评已经 \(self.currenCount) 天\n共对 \(self.allCount) 本书发表看法"
                self.logoImageView.snp.remakeConstraints { make in
                    make.right.bottom.equalToSuperview()
                }
            }
            let text = self.titleLabel.text!
            let currenCountStr = self.currenCount.string
            let allCountStr = self.allCount.string
            let attributedStr = NSMutableAttributedString(string: text)
            let baseRangeCurrent = text.range(of: currenCountStr)!
            let baseRangeAllcount = text.range(of: allCountStr, options: .backwards)!
            attributedStr.addAttributes([.foregroundColor: UIColor.x046626],
                                            range: text.si.nsRange(from: baseRangeCurrent))
            attributedStr.addAttributes([.foregroundColor: UIColor.x046626],
                                        range: text.si.nsRange(from: baseRangeAllcount))
            let p = NSMutableParagraphStyle.init()
            p.lineSpacing = (22 - self.titleLabel.font!.lineHeight)
            attributedStr.addAttribute(NSAttributedString.Key.paragraphStyle, value: p, range: NSMakeRange(0, text.count))
            attributedStr.addAttribute(.font, value: self.titleLabel.font!, range: NSMakeRange(0, text.count))
            self.titleLabel.attributedText = attributedStr
        }
    }
    
    // MARK: - Getter
    lazy var logoImageView: UIImageView = {
        let view = UIImageView()
        view.image = R.image.mine_bookComment_logo()
        return view
    }()
    
    lazy var titleLabel: UILabel = {
        let view = UILabel()
        view.text = "开始写书评已经 15 天\n共对 8 本书发表看法"
        view.si.lineHeight(22)
        view.font = .xRegular(14)
        view.numberOfLines = 0
        view.textColor = .black
        view.textAlignment = .left
        return view
    }()
    
    lazy var rightView: UIView = {
        let view = UIView()
        view.isHidden = true
        
        let rightLabel = UILabel()
        rightLabel.text = "按发布时间查看"
        rightLabel.font = .xRegular(12)
        rightLabel.textColor = .xD7A462
        rightLabel.textAlignment = .right
        rightLabel.tag = 10
        
        let iconView = UIImageView()
        iconView.tag = 11
        
        view.addSubview(rightLabel)
        view.addSubview(iconView)
        rightLabel.snp.makeConstraints { make in
            make.right.equalTo(0)
            make.centerY.equalToSuperview()
        }
        
        iconView.snp.makeConstraints { make in
            make.right.equalTo(rightLabel.snp.left).offset(-4)
            make.centerY.equalTo(rightLabel.snp.centerY)
        }
        
        return view
    }()
    
}
