//
//  SICartoonActivityBanerCell.swift
//  SISYPHE
//
//  Created by blank on 2024/5/30.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//
import SiSYPHEBase
import SiSYPHEUIKit
import UIKit

/// 动漫馆活动banner
class SICartoonActivityBanerCell: SICGBaseCollectionCell {
    private static let itmeWidth: CGFloat = (QWidthScreen - SpacingMacro.spacing_s * 2 - SpacingMacro.spacing_xs * 2) / 3
    // 116:58
    private static let itmeHeight: CGFloat = SICartoonActivityBanerCell.itmeWidth * (58.0 / 116.0)
    private static let itmeSize: CGSize = CGSize(width: SICartoonActivityBanerCell.itmeWidth, height: SICartoonActivityBanerCell.itmeHeight)

    override var model: Any? {
        didSet {
            if let model = model, let data = model as? SICartoonActivityFloorListModel {
                setUI(with: data.activityFloorList)
            }
        }
    }

    private func setUI(with data: [SICartoonAdvModel]) {
        let number = data.count
        contentView.removeSubviews()
        if number == 0 {
            return
        }
        var imageViewArray: [UIImageView] = []
        var lastView: UIImageView?
        for index in 0 ..< min(data.count, 3) {
            let model = data[index]
            let imageView = UIImageView()
            imageView.contentMode = .scaleAspectFill
            imageView.si.viewRadius(SpacingMacro.radius_m)
            contentView.addSubview(imageView)
            if let lastView = lastView {
                imageView.snp.makeConstraints { make in
                    make.top.bottom.equalToSuperview()
                    make.size.equalTo(SICartoonActivityBanerCell.itmeSize)
                    make.left.equalTo(lastView.snp.right).offset(SpacingMacro.spacing_xs)
                }
            } else {
                imageView.snp.makeConstraints { make in
                    make.top.bottom.equalToSuperview()
                    make.left.equalTo(SpacingMacro.spacing_s)
                    make.size.equalTo(SICartoonActivityBanerCell.itmeSize)
                }
            }
            imageView.si.loadImagePath(path: model.imgUrl, placeholder: UIImage(named: "cartoon_activity_empty_image"))
            imageView.rx.tap().subscribe(onNext: { [weak self] in
                guard let self = self else { return }
                self.delegate?.action?(model: model)
            }).disposed(by: rx.disposeBag)
            imageViewArray.append(imageView)
            lastView = imageView
        }
    }

    // MARK: - 类 funcs

    /// 高度
    override class func cellSize() -> CGSize {
        return CGSize(width: QWidthScreen, height: SICartoonActivityBanerCell.itmeHeight)
    }
}
