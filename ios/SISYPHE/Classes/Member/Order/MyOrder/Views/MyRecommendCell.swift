//
//  MyRecommendCell.swift
//  SISYPHE
//
//  Created by AWL on 2020/11/6.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.kMargin
import class RxSwift.DisposeBag
import UIKit

class MyRecommendCell: UITableViewCell {

    var groupArray: [LifeModel]? {

        didSet {

            guard let groupArray = groupArray else { return }
            leftView.isHidden = true
            centreView.isHidden = true
            rightView.isHidden = true

            for (index, model) in groupArray.enumerated() {
                if index == 0 {
                    leftView.isHidden = false
                    leftView.model = model
                } else if index == 1 {
                    centreView.isHidden = false
                    centreView.model = model
                } else if index == 2 {
                    rightView.isHidden = false
                    rightView.model = model
                }
            }
            if (self.groupArray?.first(where: {($0.goodsActivityDTOS?.count ?? 0) > 0 })) != nil {
                leftView.snp.remakeConstraints { (make) in
                    make.left.equalTo(kMargin)
                    make.width.equalTo(MyRecommendSubView.cellSize.width)
                    make.height.equalTo(MyRecommendSubView.cellSize.height+18)
                    make.top.bottom.equalToSuperview()
                }
            } else {
                leftView.snp.remakeConstraints { (make) in
                    make.left.equalTo(kMargin)
                    make.width.equalTo(MyRecommendSubView.cellSize.width)
                    make.height.equalTo(MyRecommendSubView.cellSize.height)
                    make.top.bottom.equalToSuperview()
                }
            }
        }
    }

    var disposeBag = DisposeBag()

    override func prepareForReuse() {
        super.prepareForReuse()
        disposeBag = DisposeBag()
    }

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.selectionStyle = .none
        self.backgroundColor = .xFAFAFA
        self.contentView.addSubview(leftView)
        self.contentView.addSubview(centreView)
        self.contentView.addSubview(rightView)
        leftView.snp.makeConstraints { (make) in
            make.left.equalTo(kMargin)
            make.width.equalTo(MyRecommendSubView.cellSize.width)
            make.height.equalTo(MyRecommendSubView.cellSize.height)
            make.top.bottom.equalToSuperview()
        }
        rightView.snp.makeConstraints { (make) in
            make.right.equalTo(-kMargin)
            make.top.width.height.equalTo(leftView)
        }
        centreView.snp.makeConstraints { (make) in
            make.centerX.equalToSuperview()
            make.top.width.height.equalTo(leftView)
        }

    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    override func setSelected(_ selected: Bool, animated: Bool) {
        super.setSelected(selected, animated: animated)

        // Configure the view for the selected state
    }

    lazy var leftView: MyRecommendSubView = {
        let view = MyRecommendSubView()
        return view
    }()

    lazy var centreView: MyRecommendSubView = {
        let view = MyRecommendSubView()
        return view
    }()

    lazy var rightView: MyRecommendSubView = {
        let view = MyRecommendSubView()
        return view
    }()

}
