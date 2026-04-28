//
//  GoodsGroupChangeCell.swift
//  SISYPHE
//
//  Created by Link on 2022/9/23.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import class SiSYPHEBase.BaseCell
import UIKit


class GoodsGroupChangeCell: BaseCell {
    
    var groupGoodItem = GroupGoodsListComponentModel() {
        didSet{
            bookView.groupGoodItem = groupGoodItem
        }
    }
    

    // MARK: - viewLayout

    override func viewLayout() {
        selectionStyle = .none
        contentView.addSubview(bookView)
        contentView.addSubview(checkBox)
        makeConstraints()
    }


    // MARK: - makeConstraints

    func makeConstraints() {
        bookView.snp.makeConstraints {
            $0.trailing.equalToSuperview()
            $0.leading.equalTo(62)
//            $0.height.equalTo(121)
            $0.top.equalTo(12)
        }
        
        checkBox.snp.makeConstraints {
            $0.leading.equalToSuperview().offset(30)
            $0.centerY.equalToSuperview()
            $0.width.height.equalTo(20)
        }

    }

    lazy var bookView: BookDetailView = {
        let view = BookDetailView()
        return view
    }()

    lazy var checkBox = UIImageView().then {
        $0.image = R.image.ic_selected_n()
        $0.highlightedImage = R.image.ic_selected_s()
    }
}
