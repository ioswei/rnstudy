//
//  ArticleFullLoadLevelOneCategoryHeaderView.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/6/2.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
enum FullLoadLevelOneCategoryType: Int {
    /// 文章分类
    case article = 1
    /// 商城分类
    case mall = 2
    /// 镜像店分类
    case mirrorStore = 3
    /// 少儿
    case children = 4
}

class ArticleFullLoadLevelOneCategoryHeaderView: UICollectionReusableView {
    override init(frame: CGRect) {
        super.init(frame: frame)
        viewLayout()
    }

    required init?(coder: NSCoder) {
        super.init(coder: coder)
        viewLayout()
    }

    func viewLayout() {
        addSubview(titleLabel)
        addSubview(lineView)
        addSubview(desLabel)
        addSubview(nextImageView)
        lineView.snp.makeConstraints { maker in
            maker.left.equalTo(16)
            maker.right.equalTo(-16)
            maker.height.equalTo(0.5)
            maker.bottom.equalToSuperview()
        }

        desLabel.snp.makeConstraints { maker in
            maker.left.equalTo(lineView)
            maker.right.equalTo(-16)
            maker.bottom.equalTo(lineView.snp.top).offset(-10)
        }

        titleLabel.snp.makeConstraints { maker in
            maker.left.right.equalTo(desLabel)
            maker.bottom.equalTo(desLabel.snp.top).offset(-5)
        }

        nextImageView.snp.makeConstraints { maker in
            maker.right.equalTo(lineView)
            maker.width.height.equalTo(16)
            maker.centerY.equalTo(titleLabel)
        }

        let tapGestureRecognizer = UITapGestureRecognizer(target: self, action: #selector(clickSelf))
        addGestureRecognizer(tapGestureRecognizer)
    }

    @objc func clickSelf() {
        if headerType == .article {
            clickBolck?(bookListCategory)
        } else if headerType == .children {
            clickBolck?(childrenCategory)
        } else {
            clickBolck?(category)
        }
    }

    var clickBolck: ((Any?) -> Void)?
    var headerType: FullLoadLevelOneCategoryType = .article
    lazy var titleLabel = UILabel().then { label in
        label.font = .sBold(20)
        label.textColor = .black
        label.textAlignment = .left
        label.lineBreakMode = .byTruncatingTail
    }

    lazy var desLabel = UILabel().then { label in
        label.font = .sMedium(12)
        label.textColor = UIColor.xD7A462
        label.textAlignment = .left
        label.lineBreakMode = .byTruncatingTail
    }

    lazy var lineView = UIView().then { lineView in
        lineView.backgroundColor = UIColor.black.withAlphaComponent(0.1)
    }

    lazy var nextImageView = UIImageView().then { nextImageView in
        nextImageView.image = EFIconFontSisypheTool.imageArrowRight(color: .x999999, size: 16)
    }

    var bookListCategory: ArticleBookListCategoryDTO? {
        didSet {
            titleLabel.text = bookListCategory?.categoryName
            desLabel.text = bookListCategory?.description
        }
    }

    var category: Category? {
        didSet {
            titleLabel.text = category?.categoryName
            desLabel.text = category?.categoryDescription
        }
    }

    var childrenCategory: ChildrenCategoryModel? {
        didSet {
            titleLabel.text = childrenCategory?.categoryName
        }
    }
}
