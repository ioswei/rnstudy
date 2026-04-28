//
//  VideoCollectionCell.swift
//  SISYPHE
//
//  Created by Link on 2022/8/29.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//


import class SiSYPHEBase.BaseCell
import UIKit

class VideoCollectionCell: BaseCell {
    lazy var videoMoudle = VideoBaseMoudle()
    
    var videoItem: MoreRecommendVideo? {
        didSet{
            if let item = videoItem {
                videoMoudle.configData(model: item)
            }
        }
    }
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        contentView.addSubview(videoMoudle)
        videoMoudle.snp.makeConstraints { make in
            make.left.right.bottom.equalToSuperview()
            make.top.equalTo(8)
        }
        contentView.backgroundColor = .white
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    override func awakeFromNib() {
        super.awakeFromNib()
    }

    override func setSelected(_ selected: Bool, animated: Bool) {
        super.setSelected(selected, animated: animated)

        // Configure the view for the selected state
    }
}
