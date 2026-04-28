//
//  CommentShareTopCell.swift
//  SISYPHE
//
//  Created by 我心永恒 on 2020/9/30.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//
import let SiSYPHEBase.kMargin
import class RxRelay.BehaviorRelay
import UIKit


class CommentShareTopCell: UITableViewCell {
    override func awakeFromNib() {
        super.awakeFromNib()
    }
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        selectionStyle = .none
        viewLayout()
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    // MARK: - GET SET
    var totalVariable = BehaviorRelay<Int>(value: 0)//热门
    var model: (CommentListModel, String, CommentListType) = (CommentListModel(), "", .detail) {
        didSet {
            //            model.0.refType = .shareWinWill//测试数据
            moduleView.timeLbl.text = QDate.timeTransYearFormat(timeStamp: model.0.createTimeLong)
            if model.0.refType == .winWill {
                model.0.refType = .shareWinWill
            }
//            titleLbl.text = "共\(totalVariable.value)条精彩"+QTools.getCommentTitleName(model.0.refType)
            moduleView.model = model.0
            if model.0.refType == .shareWinWill {
                sysBackView.backgroundColor = UIColor.init(patternImage: R.image.share_winwill_bg()!)
            }
        }
    }

    func viewLayout() {
        backgroundColor = .clear
        contentView.backgroundColor = .clear
        contentView.addSubview(sysBackView)
//        sysBackView.backgroundColor = .xWhite(0.95)
//        sysBackView.addSubview(topIMG)
        sysBackView.addSubview(moduleView)
        sysBackView.addSubview(titleLbl)

        sysBackView.snp.remakeConstraints { (make) in
            make.left.equalTo(kMargin)
            make.right.equalTo(-kMargin)
            make.top.bottom.equalToSuperview()
        }

//        topIMG.snp.remakeConstraints { (make) in
//            make.top.equalTo(kCommentModuleMargin)
//            make.width.equalTo(98)
//            make.height.equalTo(86)
//            make.left.equalToSuperview()
//        }

        titleLbl.snp.remakeConstraints { (make) in
            make.top.equalTo(16)
            make.left.equalTo(kMargin)
            make.height.equalTo(24)
        }
        moduleView.snp.makeConstraints { (make) in
            make.left.equalTo(kMargin)
            make.right.equalTo(-kMargin)
            make.top.equalTo(titleLbl.snp.bottom).offset(4)
            make.bottom.equalToSuperview()
        }

    }

    lazy var sysBackView: UIView = {
        let view = UIView()
        view.backgroundColor = UIColor.adapterColor("#FAFAFA")
        return view
    }()

    lazy var moduleView: CommentShareModuleView = {
        let view = CommentShareModuleView()
        return view
    }()

    lazy var titleLbl: UILabel = {
        let titleLbl = UILabel()
        titleLbl.textColor = .x333333
        titleLbl.font = .xRegular(14)
        return titleLbl
    }()

//    lazy var topIMG: UIImageView = UIImageView(image: R.image.ic_comment_bg())

}
