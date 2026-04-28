//
//  QAfterDetailSegmentTitleCell.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/7/28.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//
import let SiSYPHEBase.kMargin
import UIKit

class QAfterDetailSegmentTitleCell: UITableViewCell {

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.viewLayout()
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    // MARK: - viewLayout
    func viewLayout() {
        self.selectionStyle = .none
        self.contentView.addSubview(tipsLabel)
        self.contentView.addSubview(lineView)
        self.tipsLabel.snp.makeConstraints { (make) in
            make.top.equalToSuperview().offset(13)
            make.left.equalTo(16)
            make.bottom.equalToSuperview()
        }
        lineView.snp.makeConstraints { (make) in
            make.left.equalTo(50)
            make.right.equalTo(-kMargin)
            make.centerY.equalTo(tipsLabel)
            make.height.equalTo(1)
        }
    }

    @MainActor
    func updateGiftsSnp() {
        if self.gifts == 0 {
            self.tipsLabel.text = "商品"
            self.tipsLabel.font = .xRegular(14)
            self.lineView.isHidden = true
            self.tipsLabel.snp.remakeConstraints { (make) in
                make.top.equalToSuperview().offset(13)
                make.left.equalTo(16)
                make.bottom.equalToSuperview()
            }
        } else {
            self.tipsLabel.text = "赠品"
            self.tipsLabel.font = .xRegular(14)
            self.lineView.isHidden = false
            self.tipsLabel.snp.remakeConstraints { (make) in
                make.top.equalToSuperview()
                make.left.equalTo(16)
                make.bottom.equalToSuperview()
            }
        }
    }
    
    // MARK: - lazy properties
    lazy var tipsLabel: UILabel = {
        let view = UILabel()
        view.font = .xRegular(14)
        view.textColor = .black
        view.text = "商品"

        return view
    }()
    
    lazy var lineView: UIView = {
        let view = UIView()
        view.backgroundColor = UIColor.xF0F0F0.withAlphaComponent(0.4)
        view.isHidden = true
        return view
    }()

    var gifts: Int = 0 {
        didSet {
            updateGiftsSnp()
        }
    }
}

