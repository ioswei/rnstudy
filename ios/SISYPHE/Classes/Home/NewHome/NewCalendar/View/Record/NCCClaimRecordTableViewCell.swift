//
//  NCCClaimRecordTableViewCell.swift
//  SISYPHE
//
//  Created by sy.best on 2023/12/5.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import class SiSYPHEBase.BaseCell
import UIKit
import SiSYPHEUIKit

class NCCClaimRecordTableViewCell: BaseCell {
    
    /// 物品
    lazy var coverImgView = UIImageView().then { imgView in
        imgView.contentMode = .scaleAspectFit
    }
    
    /// 标题
    lazy var titleLabel = UILabel().then { label in
        label.text = "新春礼包App通用满400元立减99元"
        label.textColor = .x333333
        label.font = .xSemibold(14)
        label.numberOfLines = 1
    }
    
    /// 标题 描述
    lazy var descLabel = UILabel().then { label in
        label.text = "领取时间：2023-11-01 23:12:45"
        label.textColor = .x7A7A7A
        label.font = .xRegular(12)
    }
    
    lazy var line = UIView().then { view in
        view.backgroundColor = .xF0F0F0
    }
    
    lazy var mainView = UIView().then { view in
        view.backgroundColor = .white
    }
    
    override func mounted() {
        contentView.backgroundColor = .clear
    }
    
    override func viewLayout() {
        contentView.addSubview(mainView)
        mainView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(top: 0, left: Date.shouldExecuteNewLogic() ? .spacing_s : 0, bottom: 0, right: Date.shouldExecuteNewLogic() ? .spacing_s : 0))
        }
        
        mainView.addSubviews([coverImgView, titleLabel, descLabel])
        coverImgView.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 48, height: 48))
            make.centerY.equalToSuperview()
            make.left.equalToSuperview().offset(16)
        }
        
        titleLabel.snp.makeConstraints { make in
            make.centerY.equalToSuperview().offset(-10)
            make.left.equalTo(coverImgView.snp.right).offset(12)
            make.right.equalToSuperview().inset(16)
        }
        
        descLabel.snp.makeConstraints { make in
            make.left.right.equalTo(titleLabel)
            make.top.equalTo(titleLabel.snp.bottom).offset(4)
        }
        
        mainView.addSubview(line)
        line.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(75)
            make.bottom.right.equalToSuperview()
            make.height.equalTo(0.5)
        }
    }
    
    /// 更新数据
    public func updateDataModel(model: NCCClaimRecordModel) {
        //receiveType 领取奖品类型：1-积分 2-券 3-图文推荐
        if model.receiveType == "1" {
            coverImgView.image = R.image.nc_record_jf()
        } else if model.receiveType == "2" {
            coverImgView.image = R.image.nc_record_q()
        } else {
            coverImgView.si.loadImagePath(path: model.imgUrl, placeholder: R.image.nc_record_place())
        }
        titleLabel.text = model.receiveTitle
        descLabel.text = "领取时间：\(model.receiveTime)"
    }
    
    public func updateLineSnp(last: Bool) {
        line.snp.updateConstraints { make in
            make.left.equalToSuperview().offset(last ? 0 : 75)
        }
    }
    
}

class SnakeClaimRecordTableViewCell: BaseCell {
    
    public var drawCor: Bool = false
    
    /// 物品
    lazy var coverImgView = UIImageView().then { imgView in
        imgView.contentMode = .scaleAspectFit
    }
    
    /// 标题
    lazy var titleLabel = UILabel().then { label in
        label.text = "新春礼包App通用满400元立减99元"
        label.textColor = .color_text_icon_black_2
        label.font = .font_title_04_500()
        label.numberOfLines = 1
    }
    
    /// 标题 描述
    lazy var descLabel = UILabel().then { label in
        label.text = "领取时间：2023-11-01 23:12:45"
        label.textColor = .color_text_icon_black_4
        label.font = .font_label_03_400()
    }
    
    lazy var mainView = UIView().then { view in
        view.backgroundColor = .white
    }
    
    override func mounted() {
        contentView.backgroundColor = .clear
    }
    
    override func viewLayout() {
        contentView.addSubview(mainView)
        mainView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(top: 0, left: .spacing_s, bottom: 0, right: .spacing_s))
        }
        
        mainView.addSubviews([coverImgView, titleLabel, descLabel])
        coverImgView.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 48.sfit, height: 48.sfit))
            make.top.equalToSuperview()
            make.left.equalToSuperview().offset(SpacingMacro.spacing_s)
        }
        
        titleLabel.snp.makeConstraints { make in
            make.top.equalToSuperview().offset(3.sfit)
            make.left.equalTo(coverImgView.snp.right).offset(SpacingMacro.spacing_s)
            make.right.equalToSuperview().inset(16.sfit)
            make.height.equalTo(UIFont.font_title_04_500().slineHeight)
        }
        
        descLabel.snp.makeConstraints { make in
            make.left.right.equalTo(titleLabel)
            make.top.equalTo(titleLabel.snp.bottom).offset(4.sfit)
            make.height.equalTo(UIFont.font_label_03_400().slineHeight)
        }
        
       
    }
    
    override func layoutSubviews() {
        super.layoutSubviews()
//        mainView.si.roundCorners([.bottomLeft, .bottomRight], radius: drawCor ? .radius_m : 0)
    }
    
    /// 更新数据
    public func updateDataModel(model: NCCClaimRecordModel) {
        //receiveType 领取奖品类型：1-积分 2-券 3-图文推荐
        if model.receiveType == "1" {
            coverImgView.image = R.image.nc_record_jf()
        } else if model.receiveType == "2" {
            coverImgView.image = R.image.nc_record_q()
        } else {
            coverImgView.si.loadImagePath(path: model.imgUrl, placeholder: R.image.nc_record_place())
        }
        titleLabel.text = model.receiveTitle
        descLabel.text = "领取时间：\(model.receiveTime)"
    }
    
    func updateBottom(last: Bool) {
        drawCor = last
//        mainView.si.roundCorners([.bottomLeft, .bottomRight], radius: last ? .radius_m : 0)
    }
    
}
