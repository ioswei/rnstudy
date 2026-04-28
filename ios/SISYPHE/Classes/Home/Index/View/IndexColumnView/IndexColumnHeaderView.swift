//
//  IndexColumnHeaderView.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/5/27.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import UIKit


enum ColumnPageType: Int {
    case indexList = 0  //聚焦首页
    case subList = 1    //文章列表子页面
}
class IndexColumnHeaderView: UIView {
    // MARK: - system
    override func awakeFromNib() {
        super.awakeFromNib()
        // Initialization code
        self.viewLayout()
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
    }

    required init?(coder aDecoder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    // MARK: - viewLayout
    func viewLayout() {
        //addSubViews
        self.addSubview(self.lineView)
        self.addSubview(self.titleLabel)
        self.makeConstraints()
    }
    // MARK: - makeConstraints
    func makeConstraints() {

        self.titleLabel.snp.makeConstraints { (maker) in
            maker.leading.equalToSuperview().offset(22)
            maker.centerY.right.equalToSuperview()
        }

        self.lineView.snp.makeConstraints { (maker) in
            maker.width.equalTo(2)
            maker.height.equalTo(10)
            maker.centerY.equalTo(titleLabel).offset(1)
            maker.right.equalTo(titleLabel.snp.left).offset(-4)
        }
    }
    var pageType: ColumnPageType = .indexList {
        didSet {
            if self.pageType == .indexList {
                self.titleLabel.font = .sRegular13
                self.lineView.isHidden = false
                self.titleLabel.snp.remakeConstraints { (maker) in
                    maker.leading.equalToSuperview().offset(22)
                    maker.centerY.right.equalToSuperview()
                }

            } else if self.pageType == .subList {
                self.titleLabel.font = .xRegular(14)
                self.titleLabel.textColor = UIColor.adapterColor("#A7A7A7")
                self.lineView.isHidden = true
                self.titleLabel.snp.remakeConstraints { (maker) in
                    maker.leading.equalToSuperview().offset(16)
                    maker.centerY.right.equalToSuperview()
                }
            }
        }
    }
    // MARK: - - lazy
    lazy var titleLabel: UILabel = {
        let label = UILabel()
        label.textAlignment = .left
        label.font = .sRegular13
        label.textColor = QFont.styleColor()
        label.isSkeletonable = true
        return label
    }()

    lazy var lineView: UIView = {
        let lineView = UIView()
        lineView.backgroundColor = QFont.styleColor()
        lineView.isSkeletonable = true
        return lineView
    }()
}
