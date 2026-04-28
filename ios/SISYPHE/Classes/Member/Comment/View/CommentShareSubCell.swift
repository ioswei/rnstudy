//
//  CommentShareSubCell.swift
//  SISYPHE
//
//  Created by Link on 2022/1/5.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//
import let SiSYPHEBase.kMargin
import UIKit

class CommentShareSubCell: UITableViewCell {

    // MARK: - system
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        viewLayout()
        self.isUserInteractionEnabled = false
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    var commentListModel: (CommentListModel, IndexPath?) = (CommentListModel(), nil) {
        didSet {
            moduleView.timeLbl.text = QDate.timeTransYearFormat(timeStamp: commentListModel.0.createTimeLong)
            if commentListModel.0.refType == .winWill {
                commentListModel.0.refType = .shareWinWill
            }
            moduleView.model = commentListModel.0
            if commentListModel.0.refType == .shareWinWill {
                sysBackView.backgroundColor = UIColor.init(patternImage: R.image.share_winwill_bg()!)
            }
        }
    }

    // MARK: - viewLayout
    func viewLayout() {
        backgroundColor = .clear
        contentView.backgroundColor = .clear
        contentView.addSubview(sysBackView)
//        sysBackView.backgroundColor = .xWhite(0.95)
        sysBackView.addSubview(moduleView)

        sysBackView.snp.remakeConstraints { (make) in
            make.left.equalTo(kMargin)
            make.right.equalTo(-kMargin)
            make.top.bottom.equalToSuperview()
        }

        moduleView.snp.makeConstraints { (make) in
            make.left.equalTo(64)
            make.right.equalTo(-kMargin)
            make.top.equalToSuperview()
            make.bottom.equalToSuperview()
        }
//        moduleView.backgroundColor = .clear
    }
    // MARK: - Properties

    lazy var sysBackView: UIView = {
        let view = UIView()
        view.backgroundColor = UIColor.adapterColor("#FAFAFA")
        return view
    }()

    lazy var moduleView = CommentShareSubModuleView()
}
