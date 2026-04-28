//
//  ActivityDetailIntroducePopVIew.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/7/13.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import enum SiSYPHEBase.VerticalAlignment
import class SiSYPHEBase.SISLabel
import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QWidthScreen
import UIKit


class ActivityDetailIntroducePopVIew: QModalView {
    var model: ProductActivityModel? {
        didSet {
            self.activityDesLabel.text = "\(self.model?.visibleDescription ?? "")"
            self.activitytitleLabelContent.text =  self.model?.visibleName ?? ""
            self.activityTimeLabel.text = "\(self.model?.startDate ?? "")~\(self.model?.endDate ?? "")"
            self.activityDesLabel.si.lineHeight(22, .justified, lineBreakMode: .byTruncatingTail)
            var allHeight =  170 + 75.0 + QHeightBottom
            let titleRect = self.activitytitleLabelContent.text!.boundingRect(with: CGSize.init(width: QWidthScreen-32, height: 400),
                                                                  options: .usesLineFragmentOrigin,
                                                                  context: nil)
            allHeight += titleRect.height
            let desRect = self.activityDesLabel.text!.boundingRect(with: CGSize.init(width: QWidthScreen-32, height: 400),
                                                                options: .usesLineFragmentOrigin,
                                                                context: nil)
            allHeight += desRect.height
            //self.backViewHeight = allHeight //不自适应高度
            self.contentView.contentSize = CGSize.init(width: 0, height: allHeight-60)
        }
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
    }

    // MARK: - viewLayout
    override func viewLayout() {
        super.viewLayout()
        self.backViewHeight = QHeightScreen * (649 / 812.0)
        self.titleLabel.text = "活动说明"
        self.backView.addSubview(self.contentView)
        self.contentView.snp.makeConstraints { maker in
            maker.top.equalTo(62)
            maker.width.equalTo(QWidthScreen)
            maker.centerX.bottom.equalToSuperview()
        }

        self.contentView.addSubview(self.activitytitleLabel)
        self.activitytitleLabel.snp.makeConstraints { (make) in
            make.top.equalTo(0)
            make.width.equalTo(70)
            make.left.equalTo(16)
        }

        self.contentView.addSubview(self.activitytitleLabelContent)
        self.activitytitleLabelContent.snp.makeConstraints { (make) in
            make.top.equalTo(activitytitleLabel.snp.bottom).offset(4)
            make.left.equalTo(16)
            make.width.equalTo(QWidthScreen-32)
            make.right.equalTo(-16)
        }

        self.contentView.addSubview(self.activityTimeTitleLabel)
        self.activityTimeTitleLabel.snp.makeConstraints { (make) in
            make.top.equalTo(activitytitleLabelContent.snp.bottom).offset(24)
            make.width.equalTo(QWidthScreen-32)
            make.centerX.equalToSuperview()
        }
        
        self.contentView.addSubview(self.activityTimeLabel)
        self.activityTimeLabel.snp.makeConstraints { (make) in
            make.top.equalTo(activityTimeTitleLabel.snp.bottom).offset(4)
            make.width.equalTo(QWidthScreen-32)
            make.centerX.equalToSuperview()
        }

        self.contentView.addSubview(self.activityDesTitleLabel)
        self.activityDesTitleLabel.snp.makeConstraints { (make) in
            make.top.equalTo(activityTimeLabel.snp.bottom).offset(24)
            make.width.equalTo(QWidthScreen-32)
            make.centerX.equalToSuperview()
        }
        
        self.contentView.addSubview(self.activityDesLabel)
        self.activityDesLabel.snp.makeConstraints { (make) in
            make.top.equalTo(activityDesTitleLabel.snp.bottom).offset(4)
            make.width.equalTo(QWidthScreen-32)
            make.centerX.equalToSuperview()
            make.bottom.equalTo(-32-QHeightBottom)
        }
    }

    // MARK: - lazy properties
    lazy var activitytitleLabel: UILabel = {
        let view = UILabel()
        view.font = .xRegular(14)
        view.textColor = .black
        view.text = "活动名称"
        view.textAlignment = .left
        view.numberOfLines = 0

        return view
    }()

    lazy var activitytitleLabelContent: UILabel = {
        let view = UILabel()
        view.font = .xRegular(14)
        view.textColor = .x7A7A7A
        view.textAlignment = .left
        view.numberOfLines = 0
        view.text = "满3件送礼品"
        return view
    }()

    lazy var activityTimeTitleLabel: UILabel = {
        let view = UILabel()
        view.font = .xRegular(14)
        view.textColor = .black
        view.textAlignment = .left
        view.text = "活动时间"
        return view
    }()
    
    lazy var activityTimeLabel: UILabel = {
        let view = UILabel()
        view.font = .xRegular(14)
        view.textColor = .x7A7A7A
        view.textAlignment = .left
        view.text = "2020.10.11~2021.10.11"
        return view
    }()
    
    lazy var activityDesTitleLabel: SISLabel = {
        let view = SISLabel()
        view.font = .xRegular(14)
        view.textColor = .black
        view.textAlignment = .left
        view.numberOfLines = 0
        view.verticalAlignment = .VerticalAlignmentTop
        view.text = "活动说明"
        return view
    }()
    
    lazy var activityDesLabel: SISLabel = {
        let view = SISLabel()
        view.font = .xRegular(14)
        view.textColor = .x7A7A7A
        view.textAlignment = .left
        view.numberOfLines = 0
        view.verticalAlignment = .VerticalAlignmentTop
        view.text = "这里就是一系列的活动说明文字了,这里就是一系列的活动说明文字了,这里就是一系列的活动说明文字了,这里就是一系列的活动说明文字了"
        return view
    }()

    lazy var contentView: UIScrollView = {
        let view = UIScrollView()
        view.showsHorizontalScrollIndicator = false
        return view
    }()

}
