//
//  SIBLRankListShareView.swift
//  SISYPHE
//
//  Created by 张传海 on 2024/7/18.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import SiSYPHEUIKit

class SIBLRankListShareView: UIView {
    var viewHight: CGFloat = 0.0
    var lastView: SIBLRankListItemView?
    // MARK: - Setter
    var shareModel: ShareModel = ShareModel() {
        didSet {
            rankModel = shareModel.blueLockListModel
            qrCodeView.shareDateStr = shareModel.shareUrl
        }
    }
    
    var rankModel: SIBLRankListShareModel? {
        didSet{
            bind()
        }
    }
    
    lazy var bgImgView = UIImageView().then { imgView in
//        imgView.image = R.image.bl_rl_bg()
        imgView.contentMode = .scaleAspectFill
    }
    
    lazy var bgTitleView = UIImageView().then { imgView in
//        imgView.image = R.image.bl_pr_top_text()
        imgView.contentMode = .scaleAspectFill
    }
    
    lazy var contentView = UIView().then { view in
        view.backgroundColor = .xBlack(0.2)
        view.cornerRadius = SpacingMacro.radius_s
    }
    
    lazy var qrCodeView = ShareKitQrCodeView().then { codeView in
        codeView.type = .blueLockRank
    }
    
    //MARK: - init funcs
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        viewLayout()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func viewLayout() {
        addSubview(bgImgView)
        bgImgView.snp.makeConstraints { make in
            make.left.top.right.equalToSuperview()
        }
        
        bgImgView.addSubview(bgTitleView)
        bgTitleView.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 356.sfit, height: 209.sfit))
            make.centerX.equalToSuperview()
            make.top.equalToSuperview().offset(SpacingMacro.spacing_xl)
        }
        
        addSubview(qrCodeView)
        qrCodeView.snp.makeConstraints { make in
            make.left.right.bottom.equalToSuperview()
            make.height.equalTo(ShareKitQrCodeView.height)
        }
        
        addSubview(contentView)
        contentView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(top: 256.sfit, left: 12.sfit, bottom: ShareKitQrCodeView.height + 24.sfit, right: 12.sfit))
        }
        
    }
    
    func bind() {
        
        if let list = rankModel?.rankList {
            for (index, item) in list.enumerated() {
                let itemView = SIBLRankListItemView()
                itemView.setupModel(item)
                itemView.setupIndex(index + 1)
                contentView.addSubview(itemView)
                itemView.snp.makeConstraints { make in
                    make.left.equalToSuperview().offset(18.sfit)
                    make.right.equalToSuperview().inset(18.sfit)
                    make.height.equalTo(60.sfit)
                    if let last = lastView {
                        make.top.equalTo(last.snp.bottom).offset(-2)
                    } else {
                        make.top.equalToSuperview().offset(12.sfit)
                    }
                }
                lastView = itemView
            }
        }
        
    }
    
    func refreshLayout() {
        self.setNeedsLayout()
        self.layoutIfNeeded()
//        if !self.model.noBottomCode {
//            self.viewHight = self.imageView.frame.maxY + ShareKitQrCodeView.height
//        }
//        self.viewHight = lastView?.frame.maxY ?? 0
        let reduce = (2 * ((rankModel?.rankList?.count ?? 0) - 1)).sfit
        let all = (60 * (rankModel?.rankList?.count ?? 0)).sfit
        self.viewHight = all + 48.sfit + ShareKitQrCodeView.height + 256.sfit - reduce
    }
    
}

class SIBLRankListItemView: UIView {
    
    lazy var sortNumLabel = UILabel().then { label in
        label.textColor = UIColor.adapterColor("#004099")
        label.text = "1"
        label.font = .xSemibold(32.sfit)
        label.textAlignment = .center
    }
    
    lazy var headImgView = UIImageView().then { imgView in
        imgView.contentMode = .scaleAspectFill
    }
    
    lazy var headOtherImgView = UIImageView().then { imgView in
        imgView.contentMode = .scaleAspectFill
    }
    
    lazy var titleLabel = UILabel().then { label in
        label.text = "凪诚士郎 & 御影玲王"
        label.textColor = .white
        label.font = .xMedium(14.sfit)
    }
    
    lazy var progressView = UIView().then { view in
        view.backgroundColor = UIColor.adapterColor("#EAFF00")
        view.cornerRadius = 7.sfit
    }
    
    lazy var progressLabel = UILabel().then { label in
        label.text = "1,489,844"
        label.font = .xSemibold(10.sfit)
        label.textColor = UIColor.adapterColor("#004099")
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        viewLayout()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func viewLayout() {
        addSubviews([sortNumLabel, headImgView, headOtherImgView, titleLabel, progressView])
        progressView.addSubview(progressLabel)
        sortNumLabel.snp.makeConstraints { make in
            make.left.equalToSuperview()
            make.bottom.equalToSuperview().offset(-8.sfit)
            make.width.equalTo(40.sfit)
            make.height.equalTo(25.sfit)
        }
        
        headImgView.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 29.sfit, height: 44.sfit))
            make.bottom.equalToSuperview().inset(8.sfit)
            make.left.equalTo(sortNumLabel.snp.right).offset(SpacingMacro.spacing_xxs)
        }
        
        headOtherImgView.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 29.sfit, height: 44.sfit))
            make.bottom.equalToSuperview().inset(8.sfit)
            make.left.equalTo(headImgView.snp.right)
        }
        
        progressView.snp.makeConstraints { make in
            make.height.equalTo(14.sfit)
            make.width.equalTo(162.sfit)
            make.left.equalTo(headOtherImgView.snp.right).offset(SpacingMacro.spacing_xs)
            make.bottom.equalTo(headImgView.snp.bottom)
        }
        
        titleLabel.snp.makeConstraints { make in
            make.left.equalTo(progressView.snp.left)
            make.bottom.equalTo(progressView.snp.top).offset(-SpacingMacro.spacing_xxs)
            make.height.equalTo(20.sfit)
            make.right.equalToSuperview()
        }
        
        progressLabel.snp.makeConstraints { make in
            make.centerY.equalToSuperview()
            make.left.equalToSuperview().offset(SpacingMacro.spacing_xs)
        }
        
    }
    
    func setupModel(_ model: SIBLRankListItemShareModel) {

        progressLabel.text = QTools.formatWithCommas(numberString: "\(model.num)")
        headImgView.si.loadImagePath(path: model.roleInfo?.first?.img ?? "")
        headOtherImgView.si.loadImagePath(path: model.roleInfo?.last?.img ?? "")
        titleLabel.text = "\(model.roleInfo?.first?.name ?? "") & \(model.roleInfo?.last?.name ?? "")"
        let progressWidth = 220.sfit * model.percentage.cgFloat / 100.0
        progressView.snp.updateConstraints { make in
            make.width.equalTo(progressWidth)
        }
    }
    
    func setupIndex(_ index: Int) {
        let attributedString = NSMutableAttributedString(string: "\(index)")
        
        // 创建文字描边属性
        let strokeTextAttributes: [NSAttributedString.Key: Any] = [
            .strokeColor: UIColor.white,      // 描边颜色
            .strokeWidth: 3            // 描边宽度，负值表示内描边
        ]
        
        // 为整个字符串添加描边属性
        attributedString.addAttributes(strokeTextAttributes, range: NSRange(location: 0, length: "\(index)".count))
        
        // 设置正常颜色
        let normalTextAttributes: [NSAttributedString.Key: Any] = [
            .foregroundColor: UIColor.adapterColor("#004099")
        ]
        
        // 为整个字符串添加正常颜色属性
        attributedString.addAttributes(normalTextAttributes, range: NSRange(location: 0, length: "\(index)".count))
        
        // 应用属性字符串到UILabel
        sortNumLabel.attributedText = attributedString
    }
    
}
