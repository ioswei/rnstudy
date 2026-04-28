//
//  CommetNoDataCell.swift
//  SISYPHE
//
//  Created by AWL on 2020/9/27.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//
import let SiSYPHEBase.kMargin
import UIKit

class CommetNoDataCell: UITableViewCell {

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        selectionStyle = .none
        viewLayout()
        backgroundColor = UIColor.clear
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    var type: CommentListType = .all {
        didSet {
            if type == .detail {
                titleLbl.text = "全部回复"
                emptyIMG.snp.updateConstraints { (make) in
                    make.top.equalTo(topIMG.snp.bottom).offset(0)
                }
            }
        }
    }

    var refType: CommentRefType = .article {
        didSet {
            if refType == .winWill {
                topIMG.image = R.image.ic_comment_winwill_bg()
                titleLbl.textColor = UIColor.adapterColor("#DFD3C3")
                emptyLbl.textColor = UIColor.adapterColor("#DFD3C3")
                emptyIMG.image = R.image.no_contentList_winwill()
            } else if refType == .bookComment || refType == .bookDigest || refType == .bookList || refType == .readMonth {
                titleLbl.isHidden = true
                topIMG.isHidden = true
                emptyIMG.snp.updateConstraints { (make) in
                    make.centerX.equalToSuperview()
                    make.top.equalTo(topIMG.snp.bottom)
                }

                emptyLbl.snp.updateConstraints { (make) in
                    make.bottom.equalTo(-50)
                }
            }
            titleLbl.text = "全部"+QTools.getCommentTitleName(refType)
            emptyLbl.text = "还没有"+QTools.getCommentTitleName(refType)+"，写下你想说的吧"
        }

    }

    func viewLayout() {
        contentView.addSubview(topIMG)
        contentView.addSubview(titleLbl)
        contentView.addSubview(emptyIMG)
        contentView.addSubview(emptyLbl)
        topIMG.isHidden = true

        topIMG.snp.remakeConstraints { (make) in
            make.top.equalTo(kCommentModuleMargin)
            make.width.equalTo(98)
            make.height.equalTo(86)
            make.left.equalToSuperview()
        }

        titleLbl.snp.remakeConstraints { (make) in
            make.top.equalTo(20)
            make.left.equalTo(kMargin)
            make.height.equalTo(24)
        }

        emptyIMG.snp.makeConstraints { (make) in
            make.centerX.equalToSuperview()
            make.top.equalTo(topIMG.snp.bottom).offset(26)
        }

        emptyLbl.snp.makeConstraints { (make) in
            make.top.equalTo(emptyIMG.snp.bottom).offset(kMargin)
            make.centerX.equalToSuperview()
            make.bottom.equalTo(-75)
        }

    }

    lazy var titleLbl: UILabel = {
        let titleLbl = UILabel()
        titleLbl.textColor = UIColor.black
        titleLbl.text = "全部"+QTools.getCommentTitleName(refType)
        titleLbl.font = .sBold16
        return titleLbl
    }()

    lazy var topIMG: UIImageView = UIImageView(image: R.image.ic_comment_bg())

    lazy var emptyIMG: UIImageView = UIImageView(image: R.image.no_contentList())

    lazy var emptyLbl: UILabel = {
        let titleLbl = UILabel()
        titleLbl.textColor = UIColor.adapterColor("#000000", 0.25)
        titleLbl.font = .xLight(14)
        titleLbl.text = "还没有"+QTools.getCommentTitleName(refType)+"，写下你想说的吧"
        return titleLbl
    }()
}

class CardCostNoDataCell: UITableViewCell {

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        selectionStyle = .none
        viewLayout()
        backgroundColor = UIColor.clear
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    func viewLayout() {
        contentView.addSubview(emptyIMG)
        contentView.addSubview(emptyLbl)

        emptyIMG.snp.makeConstraints { (make) in
            make.centerX.equalToSuperview()
            make.top.equalTo(4)
        }

        emptyLbl.snp.makeConstraints { (make) in
            make.top.equalTo(emptyIMG.snp.bottom).offset(8)
            make.centerX.equalToSuperview()
            make.bottom.equalTo(-75)
        }

    }

    lazy var emptyIMG: UIImageView = UIImageView(image: R.image.no_contentList())

    lazy var emptyLbl: UILabel = {
        let titleLbl = UILabel()
        titleLbl.textColor = UIColor.adapterColor("#000000", 0.25)
        titleLbl.font = .xLight(14)
        titleLbl.text = "暂无明细"
        return titleLbl
    }()
}
