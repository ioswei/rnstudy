//
//  BlessSelectCell.swift
//  SISYPHE
//
//  Created by awl on 2022/7/19.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import class SiSYPHEBase.SISLabel
import UIKit
import SnapKit


class BlessSelectCell: UITableViewCell {
    
    var ktitleLabelLeft: CGFloat = 38
    var ktitleLabelRight: CGFloat = 14

    override func awakeFromNib() {
        super.awakeFromNib()
        // Initialization code
    }

    override func setSelected(_ selected: Bool, animated: Bool) {
        super.setSelected(selected, animated: animated)

        // Configure the view for the selected state
    }
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.selectionStyle = .none
        self.backgroundColor = UIColor.clear
        viewLayout()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func viewLayout() {
        self.contentView.addSubviews([checkButton, titleLabel, rightImageView])
        checkButton.snp.makeConstraints { make in
            make.width.height.equalTo(16)
            make.centerY.equalTo(titleLabel)
            make.left.equalTo(12)
        }
        titleLabel.snp.makeConstraints { make in
            make.left.equalTo(ktitleLabelLeft)
            make.top.equalTo(10)
            make.bottom.equalTo(-10)
            make.right.equalTo(-ktitleLabelRight)
        }
//        titleLabel.setContentCompressionResistancePriority(.required, for: .horizontal)
    }
    
    var cellTuple: (isBtnCheck: Bool, currentIndexPath: IndexPath, model: BlessGreetModel) = (false, IndexPath.init(row: 0, section: 0), BlessGreetModel()) {
        didSet {
            checkButton.isSelected = cellTuple.isBtnCheck
            titleLabel.text = cellTuple.model.greetings
        }
    }
    
    let checkButton = NoHighlightButton().then { button in
        button.isUserInteractionEnabled = false
        button.contentHorizontalAlignment = .right
        button.setImage(R.image.ic_giftService_btn_nomal(), for: .normal)
        button.setImage(R.image.ic_giftService_btn_select(), for: .selected)
    }
    
    lazy var titleLabel = SISLabel().then { (maker) in
        maker.textColor = UIColor.black
        maker.font = .sBold(14)
        maker.textAlignment = .left
        maker.numberOfLines = 0
    }
    
    lazy var rightImageView = UIImageView(image: R.image.ic_bless_edit()).then { imageView in
        imageView.isHidden = true
    }
}
