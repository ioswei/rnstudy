//
//  OfflineAfterDetailTopCell.swift
//  SISYPHE
//
//  Created by Link on 2023/3/2.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//


import var SiSYPHEBase.NavBarHeight
import UIKit
import SnapKit

class OfflineAfterDetailTopCell: UITableViewCell {

    var model: OfflineAfterModel = OfflineAfterModel() {
        didSet {
            state(model)
        }
    }

    let titleLabel = UILabel().then { label in
        label.font = .xMedium(20)
        label.textColor = .white
        label.textAlignment = .left
    }

    let backGroundIMG = UIImageView(image: R.image.ic_orderdetail_bg_blue()).then { imageView in
        imageView.contentMode = .scaleAspectFill
        imageView.clipsToBounds = true
    }

    let detailLabel = UILabel().then { label in
        label.font = .xLight(12)
        label.textColor = .white
        label.textAlignment = .left
        label.numberOfLines = 0
    }

    func viewLayout() {
        selectionStyle = .none

        contentView.addSubview(backGroundIMG)
        contentView.addSubview(titleLabel)
        titleLabel.snp.makeConstraints { maker in
            maker.top.equalToSuperview().offset(NavBarHeight + 8)
            maker.height.equalTo(28)
            maker.leading.equalToSuperview().offset(16)
            maker.trailing.equalToSuperview().offset(-16)
        }
        
        contentView.addSubviews([detailLabel])
        detailLabel.snp.remakeConstraints { make in
            make.top.equalTo(titleLabel.snp.bottom).offset(12)
            make.left.right.equalTo(titleLabel)
        }
        
        backGroundIMG.snp.makeConstraints { make in
            make.top.left.right.equalToSuperview()
            make.bottom.equalTo(detailLabel.snp.bottom).offset(18)
        }
        
        contentView.addSubview(stateView)
        stateView.snp.makeConstraints { (make) in
            make.top.equalTo(backGroundIMG.snp.bottom)
            make.left.equalTo(16)
            make.right.equalTo(-16)
            make.height.equalTo(60)
            make.bottom.equalToSuperview().offset(-9)
        }
        
        let requsetV = QStateView()
//        requsetV.iconView.setTitle("提交申请", for: .normal)
        requsetV.iconView.setImage(R.image.ic_after_2(), for: .normal)
        requsetV.titleLabel.textColor = .x7A7A7A
        requsetV.titleLabel.text = "提交申请"
        requsetV.leftLineView.isHidden = true
        requsetV.titleLabel.snp.remakeConstraints { (make) in
            make.left.bottom.equalToSuperview()
        }
        stateView.addArrangedSubview(requsetV)
        
        let completeV = QStateView()
//        completeV.iconView.setTitle("售后成功", for: .normal)
        completeV.iconView.setImage(R.image.ic_after_1(), for: .normal)
        completeV.titleLabel.textColor = .x7A7A7A
        completeV.titleLabel.text = "售后成功"
        completeV.rightLineView.isHidden = true
        completeV.titleLabel.snp.remakeConstraints { (make) in
            make.right.bottom.equalToSuperview()
        }
        stateView.addArrangedSubview(completeV)
        
    }

    func state(_ order: OfflineAfterModel) {
        titleLabel.text = order.orderStatusSuccessMark
        detailLabel.text = order.orderStatusSuccessShowMark
    }

    
//    // MARK: - initStateItems
//    func initStateItems(count: Int) -> [QStateView] {
//        var views: [QStateView] = []
//        for index in 0..<count {
//            let view = QStateView()
//            view.iconView.setTitle("\(index+1)", for: .normal)
//            view.isHidden = true
//            if index == 0 {
//                view.leftLineView.isHidden = true
//                view.titleLabel.snp.remakeConstraints { (make) in
//                    make.left.bottom.equalToSuperview()
//                }
//            }
//            if index == (count-1) {
//                view.rightLineView.isHidden = true
//                view.titleLabel.snp.remakeConstraints { (make) in
//                    make.right.bottom.equalToSuperview()
//                }
//            }
//            views.append(view)
//        }
//        return views
//    }
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        selectionStyle = .none
        viewLayout()
    }

    override func layoutSubviews() {
        super.layoutSubviews()
        backGroundIMG.frame = contentView.frame
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    lazy var stateView: UIStackView = {
        let view = UIStackView()
        view.spacing = 0
        view.distribution = .fillEqually
        return view
    }()
}
