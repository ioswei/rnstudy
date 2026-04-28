//
//  ArticleDetailSkeletonWebCell.swift
//  SISYPHE
//
//  Created by Link on 2021/10/28.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QWidthScreen
import UIKit

class ArticleDetailSkeletonWebCell: UITableViewCell {
    override func awakeFromNib() {
        super.awakeFromNib()
        // Initialization code
    }

    override func setSelected(_ selected: Bool, animated: Bool) {
        super.setSelected(selected, animated: animated)

        // Configure the view for the selected state
    }

    func layoutSkeletonView() {
        isSkeletonable = true

        let topLabel = UILabel(frame: CGRect(x: 16, y: 16, width: QWidthScreen - 32, height: 108))
        topLabel.font = .xRegular(18)
        topLabel.numberOfLines = 4
        topLabel.useFontLineHeight = true
        topLabel.skeletonLineSpacing = 12
        topLabel.isSkeletonable = true
        contentView.addSubview(topLabel)

        _ = UIView().then { minddleView in
            minddleView.backgroundColor = .adapterColor("#FAFAFA")
            minddleView.cornerRadius = 4
            contentView.addSubview(minddleView)
            minddleView.snp.makeConstraints { make in
                make.left.equalTo(16)
                make.top.equalTo(148)
                make.height.equalTo(144)
                make.width.equalTo(QWidthScreen - 32)
                make.bottom.equalTo(contentView).offset(-258)
            }

            minddleView.isSkeletonable = true
            let imageViewSkeleton = UIView(frame: CGRect(x: 12, y: 12, width: 80, height: 120))
            imageViewSkeleton.isSkeletonable = true
            imageViewSkeleton.cornerRadius = 4
            minddleView.addSubview(imageViewSkeleton)

            let oneLabel = UILabel(frame: CGRect(x: 108, y: 17, width: QWidthScreen - 32 - 108 - 16, height: 16))
            oneLabel.isSkeletonable = true
            oneLabel.lastLineFillPercent = 100
            minddleView.addSubview(oneLabel)

            let twoLabel = UILabel(frame: CGRect(x: 108, y: 41, width: 107, height: 14))
            twoLabel.isSkeletonable = true
            twoLabel.lastLineFillPercent = 100
            minddleView.addSubview(twoLabel)

            let threeLabel = UILabel(frame: CGRect(x: 108, y: 63, width: 75.6, height: 14))
            threeLabel.isSkeletonable = true
            threeLabel.lastLineFillPercent = 100
            minddleView.addSubview(threeLabel)

            let fourLabel = UILabel(frame: CGRect(x: 108, y: 115, width: 147, height: 14))
            fourLabel.isSkeletonable = true
            fourLabel.lastLineFillPercent = 100
            minddleView.addSubview(fourLabel)

            let fiveLabel = UILabel(frame: CGRect(x: QWidthScreen - 32 - 16 - 30, y: 115, width: 30, height: 14))
            fiveLabel.isSkeletonable = true
            fiveLabel.lastLineFillPercent = 100
            minddleView.addSubview(fiveLabel)
        }

        let descripeLabelSkeleton = UILabel(frame: CGRect(x: 16, y: 316, width: QWidthScreen - 32, height: 44))
        descripeLabelSkeleton.font = .xRegular(18)
        descripeLabelSkeleton.numberOfLines = 4
        descripeLabelSkeleton.useFontLineHeight = true
        descripeLabelSkeleton.skeletonLineSpacing = 12
        descripeLabelSkeleton.isSkeletonable = true
        contentView.addSubview(descripeLabelSkeleton)

        let bottomViewSkeleton = UIView(frame: CGRect(x: 16, y: 380, width: QWidthScreen - 32, height: 170))
        bottomViewSkeleton.isSkeletonable = true
        contentView.addSubview(bottomViewSkeleton)
    }

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        layoutSkeletonView()
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}
