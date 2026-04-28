//
//  VideoBrowserViewCell.swift
//  SISYPHE
//
//  Created by AWL on 2020/10/15.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//  文创视频放大图

import UIKit
import class SiSYPHEBase.BaseCollectionCell

class VideoBrowserViewCell: BaseCollectionCell {

    var videoContentView: VideoContentView = VideoContentView() {
        didSet {
            addSubview(videoContentView)
            videoContentView.snp.remakeConstraints { (make) in
                make.edges.equalToSuperview()
                make.width.height.equalToSuperview()
            }
            videoContentView.setNeedsLayout()
            videoContentView.layoutIfNeeded()

        }
    }

}
