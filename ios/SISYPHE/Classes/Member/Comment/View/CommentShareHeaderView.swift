//
//  CommentShareHeaderView.swift
//  SISYPHE
//
//  Created by 我心永恒 on 2020/9/18.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class CommentShareHeaderView: UIView {
    override init(frame: CGRect) {
        super.init(frame: frame)
        viewLayout()
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    // MARK: - GET SET
    override var frame: CGRect {
        get {
            return super.frame
        }
        set {
            var frame = newValue
            frame.origin.x += 16
            frame.size.width -= 2*16
            super.frame = frame
        }
    }

    var mainInfoModel: CommentSubjectModel = CommentSubjectModel() {
        didSet {
//            mainInfoModel.refType = .shareWinWill//测试数据
            if mainInfoModel.refType == .winWill {
                mainInfoModel.refType = .shareWinWill
            }
            subjectView.model = mainInfoModel
        }
    }
    // MARK: - viewlayout
    func viewLayout() {
        si.roundCorners([.topLeft, .topRight], radius: 8)
        backgroundColor = UIColor.white
        addSubview(winWillTopIMG)
        addSubview(topLogoImageView)
//        addSubview(rightLineView)
        addSubview(centerView)
//        centerView.addSubview(centerLeftLabel)
//        centerView.addSubview(centerCircleView)
//        centerView.addSubview(centerRightLabel)
        addSubview(subjectView)

        winWillTopIMG.snp.makeConstraints { (make) in
            make.width.equalTo(168)
            make.height.equalTo(123)
            make.right.top.equalToSuperview()
        }

        centerView.snp.makeConstraints {
            $0.centerX.equalToSuperview()
            $0.top.equalTo(20.fit)
            $0.height.equalTo(22.fit)
        }
        topLogoImageView.snp.makeConstraints { (make) in
            make.top.equalToSuperview().offset(16)
            make.width.equalTo(304)
            make.height.equalTo(22)
            make.centerX.equalToSuperview()
        }
//        centerCircleView.snp.makeConstraints {
//            $0.left.equalTo(centerLeftLabel.snp.right).offset(6.fit)
//            $0.right.equalTo(centerRightLabel.snp.left).offset(-6.fit)
//            $0.height.width.equalTo(3)
//            $0.centerY.equalToSuperview()
//        }
//        centerRightLabel.snp.makeConstraints {
//            $0.trailing.top.bottom.equalToSuperview()
//        }
//        leftLineView.snp.makeConstraints {
//            $0.height.equalTo(1)
//            $0.width.equalTo(32.fit)
//            $0.centerY.equalTo(centerView)
//            $0.right.equalTo(centerView.snp.left).offset(-6.fit)
//        }
//        rightLineView.snp.makeConstraints {
//            $0.height.width.equalTo(leftLineView)
//            $0.centerY.equalTo(centerView)
//            $0.left.equalTo(centerView.snp.right).offset(6.fit)
//        }
        subjectView.snp.makeConstraints {
            $0.top.equalTo(topLogoImageView.snp.bottom).offset(10)
            $0.left.equalToSuperview().offset(16)
            $0.right.equalToSuperview().offset(-16)
            $0.height.equalTo(90)
        }
    }
    
    lazy var topLogoImageView = UIImageView().then { imageView in
        imageView.image = R.image.comment_share_top_logo()
    }
    // MARK: - lazy properties
//    lazy var leftLineView = UIView().then {
//        $0.backgroundColor = .xBlack(0.3)
//    }
//    lazy var rightLineView = UIView().then {
//        $0.backgroundColor = .xBlack(0.3)
//    }
    lazy var centerView = UIView().then {
        $0.backgroundColor = .clear
    }
//    lazy var centerLeftLabel = UILabel().then {
//        $0.font = .sBold14
//        $0.textColor = .x999999
//        $0.isHidden = false
//        $0.text = "西西弗"
//        $0.backgroundColor = .clear
//    }
//    lazy var centerCircleView = UIView().then {
//        $0.cornerRadius = 1.5
//        $0.clipsToBounds = true
//        $0.backgroundColor = .x999999
//    }
//    lazy var centerRightLabel = UILabel().then {
//        $0.font = .sBold14
//        $0.textColor = .x999999
//        $0.isHidden = false
//        $0.text = "阅读温暖生活"
//        $0.backgroundColor = .clear
//    }
    lazy var subjectView = CommentTopSubjectView().then {
        $0.isUseShare = true
    }
    lazy var winWillTopIMG = UIImageView(image: R.image.share_winwill_top()).then {
        $0.isHidden = true
    }
}
