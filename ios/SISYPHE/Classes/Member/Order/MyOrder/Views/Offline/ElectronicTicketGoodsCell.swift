//
//  ElectronicTicketGoodsCell.swift
//  SISYPHE
//
//  Created by blank on 2023/2/24.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class ElectronicTicketGoodsCell: UITableViewCell {

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.backgroundColor = .clear
        setUpUI()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    override func awakeFromNib() {
        super.awakeFromNib()
        // Initialization code
    }

    override func setSelected(_ selected: Bool, animated: Bool) {
        super.setSelected(selected, animated: animated)

        // Configure the view for the selected state
    }

    var model: ElectronicTicketModel? {
        didSet{
            if let model = model {
                goodsNameLabel.text = model.title
                priceLabel.text = model.amount
                countLabel.text = model.num
                discountLabel.text = model.discout
                pidLabel.text = model.content
            }
        }
    }
    
    var isLastCell = false {
        didSet {
            var margin: CGFloat = -8
            if isLastCell {
                margin = -2
            }
            priceLabel.snp.updateConstraints { make in
                make.bottom.equalTo(contentView.snp.bottom).offset(margin)
            }
        }
    }
    
    private func setUpUI() {
        contentView.addSubview(goodsNameLabel)
        contentView.addSubview(priceLabel)
        contentView.addSubview(countLabel)
        contentView.addSubview(discountLabel)
        contentView.addSubview(pidLabel)
        
        goodsNameLabel.snp.makeConstraints { make in
            make.top.equalTo(contentView).offset(2)
            make.left.equalTo(contentView.snp.left).offset(24)
            make.right.equalTo(contentView.snp.right).offset(-24)
//            make.height.greaterThanOrEqualTo(20)
        }
        priceLabel.snp.makeConstraints { make in
            make.left.equalTo(contentView).offset(64.fit)
            make.top.equalTo(goodsNameLabel.snp.bottom).offset(10)
            make.bottom.equalTo(contentView.snp.bottom).offset(-2)
        }
        countLabel.snp.makeConstraints { make in
            make.left.equalTo(contentView).offset(132.fit)
            make.centerY.equalTo(priceLabel)
            make.width.equalTo(priceLabel)
        }
        discountLabel.snp.makeConstraints { make in
            make.left.equalTo(contentView).offset(206.fit)
            make.centerY.equalTo(priceLabel)
            make.width.equalTo(priceLabel)
        }
        pidLabel.snp.makeConstraints { make in
            make.left.equalTo(discountLabel.snp.right)
            make.centerY.equalTo(priceLabel)
            make.right.equalTo(contentView).offset(-24)
            make.width.equalTo(priceLabel)
        }
    }
    
    // MARK: - lazy properties

    /// 商品名称
    private lazy var goodsNameLabel: UILabel = {
        let label = UILabel()
        label.text = "长安的荔枝是讲述古代职场励志的一本书"
        label.textColor = .black
        label.numberOfLines = 0
        label.setContentCompressionResistancePriority(.defaultLow, for: .vertical)
        label.font = .sBold14
        return label
    }()
    
    /// 价格
    private lazy var priceLabel: UILabel = {
        let label = UILabel()
        label.text = "长安的荔枝"
        label.textColor = .black
        label.font = .sBold(13)
        label.textAlignment = .left
        return label
    }()
    
    /// 数量
    private lazy var countLabel: UILabel = {
        let label = UILabel()
        label.text = "1000"
        label.textColor = .black
        label.textAlignment = .left
        label.font = .sBold(13)
        return label
    }()
    
    /// 优惠金额
    private lazy var discountLabel: UILabel = {
        let label = UILabel()
        label.text = "1000"
        label.textColor = .black
        label.font = .sBold(13)
        label.textAlignment = .left
        return label
    }()
    
    /// 实付价格
    private lazy var pidLabel: UILabel = {
        let label = UILabel()
        label.text = "1000"
        label.textColor = .black
        label.font = .sBold(13)
        label.textAlignment = .right
        return label
    }()
}
