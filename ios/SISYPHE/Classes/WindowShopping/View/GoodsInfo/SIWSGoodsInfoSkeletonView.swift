//
//  SIWSGoodsInfoSkeletonView.swift
//  SISYPHE
//
//  Created by yh on 2025/4/29.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//

import SiSYPHEUIKit
import let SiSYPHEBase.QHeightStatus
import UIKit

class SIWSGoodsInfoSkeletonView: UIView {

    /// 背景底纹背景图片
    private lazy var bgImageView: UIImageView = {
        let view = UIImageView()
        view.clipsToBounds = true
        view.contentMode = .scaleAspectFill
        view.image = UIImage(named: "ws_goodsInfo_top_bg")
        return view
    }()
    
    /// 骨架屏
    private lazy var skeletonView: UIImageView = {
        let view = UIImageView()
        view.image = UIImage(named: "ws_goodsInfo_skeleton")
        return view
    }()
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        backgroundColor = .white
        viewLayout()
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    private func viewLayout() {
        let height: CGFloat = QHeightStatus + SINavigationBar.height
        
        addSubview(bgImageView)
        bgImageView.snp.makeConstraints { make in
            make.top.left.right.equalToSuperview()
        }
        
        addSubview(skeletonView)
        skeletonView.snp.makeConstraints { make in
            make.top.equalTo(height)
            make.left.right.bottom.equalToSuperview()
        }
    }
}
