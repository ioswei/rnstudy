//
//  ImageViewShareSubCell.swift
//  SISYPHE
//
//  Created by awl on 2023/2/24.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//


import let SiSYPHEBase.QWidthScreen
import UIKit

class ImageViewShareSubCell: UICollectionViewCell {
    lazy var scrollView = UIScrollView().then { scrollView in
        scrollView.alwaysBounceVertical = false
        scrollView.showsVerticalScrollIndicator = false
        scrollView.showsHorizontalScrollIndicator = false
        if #available(iOS 11.0, *) {
            scrollView.contentInsetAdjustmentBehavior = .never
        }
    }

    // MARK: - 构造函数

    override init(frame: CGRect) {
        super.init(frame: frame)
        setupUI()
    }

    required init?(coder aDecoder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    var viewWidth: CGFloat = 0.0

    private var imageView: UIImageView = UIImageView()

    var image: UIImage? {
        didSet {
            imageView.image = image
            let scale = viewWidth / QWidthScreen
            guard let size = image?.size else { return }
            let scaleHeight = scale * size.height
            imageView.snp.remakeConstraints { make in
                make.left.top.right.equalToSuperview()
                make.bottom.equalTo(-40)
                make.width.equalTo(viewWidth)
                make.height.equalTo(scaleHeight)
            }
            setNeedsLayout()
            layoutIfNeeded()
        }
    }

    private func setupUI() {
        // 1.添加子控件
        contentView.addSubview(scrollView)
        // 2.设置子控件frame
        scrollView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }

        scrollView.addSubview(imageView)
        imageView.snp.makeConstraints { make in
            make.left.top.right.equalToSuperview()
            make.bottom.equalTo(-40)
            make.width.equalTo(viewWidth)
            make.height.equalTo(0)
        }

        imageView.cornerRadius = 8.0
        imageView.contentMode = .scaleAspectFit
    }
}
