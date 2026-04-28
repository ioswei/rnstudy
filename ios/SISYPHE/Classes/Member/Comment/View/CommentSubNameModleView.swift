//
//  CommentSubNameModleView.swift
//  SISYPHE
//
//  Created by Link on 2022/1/13.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

var kMaxWith: CGFloat = 190
let kMinWith: CGFloat = 58

// 处理用户注销的title
class CommentSubNameModleView: UIView, WriteOffLblProtocol {
    override init(frame: CGRect) {
        super.init(frame: frame)
        viewLayout()
        isUserInteractionEnabled = false
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    var titleFont: UIFont = .xRegular(12) {
        didSet {
            nameLabel.font = titleFont
            nameReplyLabel.font = titleFont
            replyLbl.font = titleFont
        }
    }
    
    var refType: CommentRefType = .article {
        didSet{
            if refType == .winWill {
                writeOffLbl.borderColor = UIColor.adapterColor("#7A7A7A")
                writeOffLbl.backgroundColor = UIColor.adapterColor("#FFFFFF", 0.05)
                replyWriteOffLbl.borderColor = UIColor.adapterColor("#7A7A7A")
                replyWriteOffLbl.backgroundColor = UIColor.adapterColor("#FFFFFF", 0.05)
            }else{
                writeOffLbl.borderColor = UIColor.adapterColor("#C1C1C1")
                writeOffLbl.backgroundColor = UIColor.adapterColor("#F0F0F0")
                replyWriteOffLbl.borderColor = UIColor.adapterColor("#C1C1C1")
                replyWriteOffLbl.backgroundColor = UIColor.adapterColor("#F0F0F0")
            }
        }
    }

    var levelType: CommentLevelType = .one {
        didSet {
            if levelType == .one {
                titleFont = .xRegular(14)
                kMaxWith = 190
                replyLbl.snp.updateConstraints({ make in
                    make.width.equalTo(44)
                })
            } else if levelType == .two {
                titleFont = .xRegular(12)
                kMaxWith = 160
                replyLbl.snp.updateConstraints({ make in
                    make.width.equalTo(40)
                })
            } else {
                titleFont = .xRegular(12)
                kMaxWith = 130
                replyLbl.snp.updateConstraints({ make in
                    make.width.equalTo(40)
                })
            }
        }
    }

    var model: CommentListModel = CommentListModel() {
        didSet {
            if model.status == .writeOff {
                nameLabel.isHidden = true
                nameLabel.text = ""
                writeOffLbl.isHidden = false
                nameLabel.snp.remakeConstraints { make in
                    make.left.equalToSuperview()
                    make.width.equalTo(kMinWith)
                    make.centerY.equalToSuperview()
                }
            } else {
                nameLabel.snp.remakeConstraints { make in
                    make.left.equalToSuperview()
                    make.width.lessThanOrEqualTo(kMaxWith)
                    make.width.greaterThanOrEqualTo(0)
                    make.centerY.equalToSuperview()
                }
                nameLabel.isHidden = false
                nameLabel.text = model.name
                writeOffLbl.isHidden = true
            }

            if model.parentDTO.commentLevel == "2" {
                replyLbl.isHidden = false
                if model.parentDTO.status == .writeOff {
                    replyWriteOffLbl.isHidden = false
                    nameReplyLabel.text = ""
                    nameReplyLabel.isHidden = true
                    nameReplyLabel.snp.remakeConstraints { make in
                        make.left.equalTo(replyLbl.snp.right)
                        make.centerY.equalTo(nameLabel)
                    }
                } else {
                    replyWriteOffLbl.isHidden = true
                    nameReplyLabel.text = model.parentDTO.name
                    nameReplyLabel.isHidden = false
                    nameReplyLabel.snp.makeConstraints { make in
                        make.left.equalTo(replyLbl.snp.right)
                        make.centerY.equalTo(nameLabel)
                        make.right.equalToSuperview()
                    }
                }
            } else {
                replyWriteOffLbl.isHidden = true
                nameReplyLabel.text = ""
                nameReplyLabel.isHidden = true
                replyLbl.isHidden = true
            }
        }
    }

    func viewLayout() {
        addSubviews([nameLabel, replyWriteOffLbl, writeOffLbl, replyLbl, nameReplyLabel])

        nameLabel.snp.makeConstraints { make in
            make.left.equalToSuperview()
            make.width.lessThanOrEqualTo(kMaxWith)
            make.width.greaterThanOrEqualTo(0)
            make.centerY.equalToSuperview()
        }
        writeOffLbl.snp.makeConstraints { make in
            make.left.equalToSuperview()
            make.centerY.equalTo(nameLabel)
        }
        replyLbl.snp.makeConstraints { make in
            make.left.equalTo(nameLabel.snp.right)
            make.centerY.equalTo(nameLabel)
            make.width.equalTo(40)
        }

        replyWriteOffLbl.snp.makeConstraints { make in
            make.left.equalTo(replyLbl.snp.right)
            make.centerY.equalTo(nameLabel)
        }

        nameReplyLabel.snp.makeConstraints { make in
            make.left.equalTo(replyLbl.snp.right)
            make.centerY.equalTo(nameLabel)
        }
    }
    

    lazy var nameLabel: UILabel = {
        let view = UILabel()
        view.font = .xRegular(14)
        view.textColor = .x7A7A7A
        view.text = ""
        return view
    }()

    lazy var nameReplyLabel: UILabel = {
        let view = UILabel()
        view.font = .xRegular(14)
        view.textColor = .x7A7A7A
        view.text = ""
        return view
    }()

    lazy var replyWriteOffLbl = self.getWriteOffLbl() // 二级评论用户被注销
    lazy var writeOffLbl = self.getWriteOffLbl() // 二级评论用户被注销
    lazy var replyLbl = UILabel().then { lable in
        lable.textColor = .xBlack(1.0)
        lable.font = .xRegular(12)
        lable.textAlignment = .center
        lable.text = "回复"
    }
}
