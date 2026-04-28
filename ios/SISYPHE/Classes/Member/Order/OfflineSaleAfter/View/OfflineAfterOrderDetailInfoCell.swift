//
//  OfflineAfterOrderDetailInfoCell.swift
//  SISYPHE
//
//  Created by Link on 2023/3/2.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

enum OfflineAfterOrderDetailInfoType: Int {
    case afterNo = 0,
         afterDate = 1,
         afterType = 2,
         orderNo = 100,
         orderDate = 101,
         station = 102,
         none = 1000
}

class OfflineAfterOrderDetailInfoCell: UITableViewCell {

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.viewLayout()
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    var model: OfflineAfterModel = OfflineAfterModel()
    
    var infoType: OfflineAfterOrderDetailInfoType = .none {
        didSet {
            self.copyIconView.isHidden = true
            self.desLabel.textAlignment = .right
            self.lineView.isHidden = true
            self.topLineView.isHidden = true
            switch self.infoType {
            case .afterNo:
                self.titleLabel.text = "售后单号"
                self.desLabel.text = model.afterSaleOrderCode
                self.copyIconView.isHidden = false

            case .afterDate:
                self.titleLabel.text = "申请时间"
                self.desLabel.text = model.createTime

            case .afterType:
                self.titleLabel.text = "售后类型"
                self.desLabel.text = model.afterSaleTypeMark

            case .orderNo:
                self.topLineView.isHidden = false
                self.titleLabel.text = "原订单号"
                self.desLabel.text = model.sourceOrderCode
                self.copyIconView.isHidden = false

            case .orderDate:
                self.lineView.isHidden = false
                self.titleLabel.text = "下单时间"
                self.desLabel.text = model.sourceCreateTime

            case .station:
                self.titleLabel.text = "消费门店"
                self.desLabel.text = model.sourceStationName

            default:
                self.titleLabel.text = ""
                self.desLabel.text = ""
                break
            }
            self.updateLayout()
        }
    }

    func updateLayout() {
        if self.infoType == .orderNo ||
        self.infoType == .afterNo {
            self.titleLabel.snp.remakeConstraints { make in
                make.top.equalTo(12)
                make.left.equalTo(16)
                make.width.equalTo(56)
                make.bottom.equalTo(0)
            }
            self.desLabel.snp.remakeConstraints { make in
                make.right.equalTo(self.copyIconView.snp.left).offset(-6)
                make.left.equalTo(56+32)
                make.centerY.equalTo(self.titleLabel)
            }
        } else {
            if self.infoType == .afterDate {
                self.titleLabel.snp.remakeConstraints { make in
                    make.top.equalTo(12)
                    make.left.equalTo(16)
                    make.width.equalTo(56)
                    make.bottom.equalTo(0)
                }
            } else {
                self.titleLabel.snp.remakeConstraints { make in
                    make.top.equalTo(12)
                    make.left.equalTo(16)
                    make.width.equalTo(56)
                    make.bottom.equalTo(-12)
                }
            }
            self.desLabel.snp.remakeConstraints { make in
                make.right.equalTo(-16)
                make.left.equalTo(56+32)
                make.centerY.equalTo(self.titleLabel)
            }
        }
    }

    // MARK: - viewLayout
    func viewLayout() {
        self.selectionStyle = .none
        self.addSubview(self.titleLabel)
        self.addSubview(self.desLabel)
        self.addSubview(self.lineView)
        self.addSubview(self.topLineView)
        self.addSubview(self.copyIconView)

        self.titleLabel.snp.makeConstraints { make in
            make.top.equalTo(12)
            make.left.equalTo(16)
            make.width.equalTo(56)
            make.bottom.equalTo(-12)
        }

        self.desLabel.snp.makeConstraints { make in
            make.right.equalTo(-16)
            make.left.equalTo(56+32)
            make.centerY.equalTo(self.titleLabel)
        }

        self.lineView.snp.makeConstraints { make in
            make.right.equalTo(-16)
            make.left.equalTo(16)
            make.height.equalTo(0.5)
            make.bottom.equalToSuperview()
        }
        
        self.topLineView.snp.makeConstraints { make in
            make.right.equalTo(-16)
            make.left.equalTo(16)
            make.height.equalTo(0.5)
            make.top.equalToSuperview()
        }

        self.copyIconView.snp.makeConstraints { make in
            make.centerY.equalTo(self.titleLabel)
            make.width.height.equalTo(16)
            make.right.equalTo(-16)
        }
    }

    lazy var lineView: UIImageView = {
        let view = UIImageView()
        view.contentMode = .scaleAspectFill
        view.clipsToBounds = true
        view.backgroundColor = .xE5E5E5

        return view
    }()
    
    lazy var topLineView: UIImageView = {
        let view = UIImageView()
        view.contentMode = .scaleAspectFill
        view.clipsToBounds = true
        view.backgroundColor = .xE5E5E5

        return view
    }()

    lazy var titleLabel: UILabel = {
        let view = UILabel()
        view.font = .xRegular(14)
        view.textColor = UIColor.black
        view.textAlignment = .left
        view.numberOfLines = 0
        view.text = ""
        return view
    }()

    lazy var desLabel: UILabel = {
        let view = UILabel()
        view.font = .xLight(14)
        view.textColor = .x7A7A7A
        view.numberOfLines = 0
        return view
    }()

    lazy var copyIconView: UIImageView = {
        let view = UIImageView()
        view.isHidden = true
        view.image = R.image.orderAfter_copyicon()
        return view
    }()
}
