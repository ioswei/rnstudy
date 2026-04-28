//
//  IntergralActivityResultViewCell.swift
//  SISYPHE
//
//  Created by 张传海 on 2023/3/16.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import UIKit


class IntergralActivityResultViewCell: UICollectionViewCell {
    
    /// 当前cell的位置 - 放大缩小的动画时间
    var index: Int = 0 {
        didSet{
            let dispatchAfter = DispatchTimeInterval.milliseconds(index*400)
            DispatchQueue.main.asyncAfter(deadline: .now() + dispatchAfter) {
                self.transonformAnimation()
            }
        }
    }
    
    /// 奖品名称
    lazy var titleLbl = UILabel().then { label in
        label.text = "谢谢参与"
        label.textColor = .x046626
        label.textAlignment = .center
        label.font = .xMedium(12)
        label.alpha = 0
    }
    
    /// 奖品图片背景
    lazy var contentImgView = UIImageView().then { imgView in
        imgView.contentMode = .scaleAspectFill
        imgView.image = R.image.act_bac_0()
        imgView.alpha = 0
    }
    
    /// 奖品等级背景
    lazy var levlImgView = UIImageView().then { imgView in
        imgView.contentMode = .scaleAspectFill
        imgView.image = R.image.act_level_5()
        imgView.isHidden = true
    }
    
    /// 奖品登记文案
    lazy var levlLbl = UILabel().then { label in
        label.text = "一等奖"
        label.textColor = .xC50000
        label.textAlignment = .center
        label.font = .xRegular(10)
    }
    
    /// 奖品 图
    lazy var resultImgView = UIImageView().then { imgView in
        imgView.contentMode = .scaleAspectFit
        imgView.image = R.image.thanksForJoin()
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        initViews()
        contentImgView.transform = CGAffineTransform(scaleX: 1.4, y: 1.4)
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func initViews() {
        addSubviews([titleLbl,contentImgView])
        contentImgView.snp.makeConstraints { make in
            make.left.top.right.equalToSuperview()
            make.height.equalTo(contentView.snp.width)
        }
        
        titleLbl.snp.makeConstraints { make in
            make.left.right.bottom.equalToSuperview()
            make.top.equalTo(contentImgView.snp.bottom)
        }
        
        contentImgView.addSubviews([levlImgView,resultImgView])
        resultImgView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(top: 14, left: 14, bottom: 14, right: 14))
        }
        
        levlImgView.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(11)
            make.top.equalToSuperview().offset(9)
            make.size.equalTo(CGSize(width: 47.fit, height: 20.fit))
        }
        
        levlImgView.addSubview(levlLbl)
        levlLbl.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        contentImgView.bringSubviewToFront(levlImgView)
    }
    
    // MARK: 数据配置
    func configData(_ model: LotteryDrawModel) {
        titleLbl.text = model.name
        if model.prizeType.isEmpty {
            //未中奖
            return
        }
        resultImgView.si.loadImagePath(path: model.imgUrl)
        levlImgView.isHidden = false
        levlLbl.text = model.prizeGrade["label"] as? String
        switch model.prizeGrade["value"] as? String {
        case "ONE":
            levlLbl.textColor = .xC50000
            levlImgView.image = R.image.act_level_1()
            contentImgView.image = R.image.act_bac_1()
            break
        case "TWO":
            levlLbl.textColor = UIColor(0xC37510)
            levlImgView.image = R.image.act_level_2()
            contentImgView.image = R.image.act_bac_2()
            break
        case "THREE":
            levlLbl.textColor = .x046626
            levlImgView.image = R.image.act_level_3()
            contentImgView.image = R.image.act_bac_3()
            break
        case "FOUR":
            levlLbl.textColor = UIColor(0x165F82)
            levlImgView.image = R.image.act_level_4()
            contentImgView.image = R.image.act_bac_4()
            break
        case "FIVE":
            levlLbl.textColor = .x333333
            levlImgView.image = R.image.act_level_5()
            contentImgView.image = R.image.act_bac_5()
            break
        default:
            levlImgView.isHidden = true
            contentImgView.image = R.image.act_bac_0()
            break
        }
    }
    
    func transonformAnimation() {
        UIView.animate(withDuration: 0.3) {
            self.titleLbl.alpha = 1
            self.contentImgView.alpha = 1
            self.contentImgView.transform = CGAffineTransformIdentity
        }
    }
    
}
