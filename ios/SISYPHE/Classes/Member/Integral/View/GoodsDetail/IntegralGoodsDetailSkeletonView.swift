//
//  IntegralGoodsDetailSkeletonView.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/11/16.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//


import let SiSYPHEBase.QWidthScreen
import UIKit
import SnapKit
import SwifterSwift
import Then

internal extension UIView {
    @discardableResult
    func addSkeletonItem(_ closure: (_ make: ConstraintMaker) -> Void) -> UIView {
        let skeleton = UIView()
        skeleton.backgroundColor = UIColor(hex: 0xF2F2F2)
        self.addSubview(skeleton)
        skeleton.snp.makeConstraints(closure)
        return skeleton
    }
}

class IntegralGoodsDetailSkeletonView: UIView {
    
    private lazy var tableView = UITableView().then { tableView in
        tableView.isUserInteractionEnabled = false
        tableView.separatorStyle = .none
        tableView.rowHeight = 224
        if #available(iOS 11.0, *) {
            tableView.contentInsetAdjustmentBehavior = .never
        }
        tableView.tableHeaderView = SkeletonHeaderView(
            frame: CGRect(
                x: 0, y: 0, width: QWidthScreen,
                height: QWidthScreen + 116
            )
        )
        tableView.register(cellWithClass: SkeletonCell.self)
        tableView.dataSource = self
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        self.backgroundColor = .white
        self.addSubview(self.tableView)
        self.tableView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
}

internal class SkeletonHeaderView: UIView {
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.backgroundColor = UIColor(hex: 0xF2F2F2)
        let titleView = UIView().then { view in
            view.backgroundColor = .white
            view.addSkeletonItem { make in
                make.leading.equalToSuperview().offset(16)
                make.centerY.equalToSuperview()
                make.height.equalTo(16)
                make.width.equalToSuperview().multipliedBy(110.0 / 375.0)
            }
        }
        self.addSubview(titleView)
        titleView.snp.makeConstraints { make in
            make.leading.trailing.equalToSuperview()
            make.top.equalToSuperview().offset(QWidthScreen)
            make.height.equalTo(50)
        }
        let bottomView = UIView().then { view in
            view.backgroundColor = .white
            view.addSkeletonItem { make in
                make.leading.equalToSuperview().offset(16)
                make.centerY.equalToSuperview()
                make.height.equalTo(16)
                make.width.equalToSuperview().multipliedBy(80.0 / 375.0)
            }
        }
        self.addSubview(bottomView)
        bottomView.snp.makeConstraints { make in
            make.leading.trailing.equalToSuperview()
            make.top.equalTo(titleView.snp.bottom).offset(12)
            make.bottom.equalToSuperview()
        }
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
}

extension IntegralGoodsDetailSkeletonView: UITableViewDataSource {
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return 2
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        return tableView.dequeueReusableCell(withClass: SkeletonCell.self)
    }
}

internal class SkeletonCell: UITableViewCell {
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        let skeletonImageView = UIImageView(image: R.image.integralCouponSkeleton())
        self.contentView.addSubview(skeletonImageView)
        skeletonImageView.snp.makeConstraints { make in
            make.top.equalToSuperview().offset(3)
            make.leading.equalToSuperview().offset(16)
            make.trailing.equalToSuperview().offset(-16)
            make.height.equalTo(86)
        }
        let skeletonTitle = self.addSkeletonItem { make in
            make.leading.equalToSuperview().offset(16)
            make.top.equalTo(skeletonImageView.snp.bottom).offset(12)
            make.height.equalTo(16)
            make.width.equalToSuperview().multipliedBy(60.0 / 375.0)
        }
        let firstLine = self.addSkeletonItem { make in
            make.left.height.equalTo(skeletonTitle)
            make.top.equalTo(skeletonTitle.snp.bottom).offset(12)
            make.width.equalToSuperview().multipliedBy(300.0 / 375.0)
        }
        let secondLine = self.addSkeletonItem { make in
            make.left.height.equalTo(firstLine)
            make.top.equalTo(firstLine.snp.bottom).offset(4)
            make.width.equalToSuperview().multipliedBy(230.0 / 375.0)
        }
        let thirdLine = self.addSkeletonItem { make in
            make.left.height.equalTo(secondLine)
            make.top.equalTo(secondLine.snp.bottom).offset(4)
            make.width.equalToSuperview().multipliedBy(280.0 / 375.0)
        }
        self.addSkeletonItem { make in
            make.left.height.equalTo(thirdLine)
            make.top.equalTo(thirdLine.snp.bottom).offset(4)
            make.width.equalToSuperview().multipliedBy(160.0 / 375.0)
        }
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
}
