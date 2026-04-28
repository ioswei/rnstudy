//
//  SIWSListSkeletonView.swift
//  SISYPHE
//
//  Created by yh on 2025/5/15.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//

import SiSYPHEUIKit
import UIKit

/// 列表 骨架屏
class SIWSListSkeletonView: UIView {

    private var skeletonImage: UIImage?
    
    init(frame: CGRect, image: UIImage?) {
        super.init(frame: frame)
        skeletonImage = image
        setUpUI()
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    private func setUpUI() {
        backgroundColor = .clear
        var lastView: UIView?
        for index in 0..<5 {
            let view = UIImageView()
            view.image = skeletonImage
            addSubview(view)
            view.snp.makeConstraints { make in
                make.left.right.equalToSuperview()
                if index == 4 {
                    make.bottom.equalToSuperview()
                }
                if let lastView = lastView {
                    make.top.equalTo(lastView.snp.bottom).offset(SpacingMacro.spacing_s)
                } else {
                    make.top.equalToSuperview()
                }
            }
            lastView = view
        }
    }
}
