//
//  AuthorGoodsCell.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/9/3.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//


import class SiSYPHEBase.BaseCell
import UIKit

class AuthorGoodsCell: BaseCell {
   
    override func mounted() {
        isDetail = true
    }

    override func viewLayout() {
        self.backgroundColor = .white
        self.contentView.addSubview(self.booksView)
        self.booksView.snp.makeConstraints { maker in
            maker.edges.equalToSuperview()
        }
    }
    override var model: Any? {
        didSet {
            if let goodsModel = self.model as? AuthorGoodsModel {
                self.booksView.isDetail = self.isDetail
                self.booksView.config(model: goodsModel)
            }
        }
    }
    var authorCode: String = "" {
        didSet {
            self.booksView.authorCode = self.authorCode
        }
    }
    var isDetail: Bool = true {
        didSet {
//            if !self.isDetail {
//                self.booksView.snp.remakeConstraints { maker in
//                    maker.top.equalToSuperview()
//                    maker.left.equalTo(16)
//                    maker.right.equalTo(-16)
//                    maker.bottom.equalTo(-16)
//                }
//                self.booksView.si.viewRadius(4)
//            } else {
//                self.booksView.snp.remakeConstraints { maker in
//                    maker.edges.equalToSuperview()
//                }
//            }
        }
    }
    // MARK: Properties
    lazy var booksView = AuthorGoodsView().then { (view) in
        view.backgroundColor = .white
        view.addCartBlock = { [weak self] in
            self?.delegate?.action?(model: self?.model)
        }
    }
}
