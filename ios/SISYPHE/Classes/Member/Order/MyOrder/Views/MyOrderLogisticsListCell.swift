//
//  MyOrderLogisticsListCell.swift
//  SISYPHE
//
//  Created by AWL on 2021/12/2.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//
import let SiSYPHEBase.kMargin
import let SiSYPHEBase.QWidthScreen
import UIKit
import SnapKit
import Then


class MyOrderLogisticsListCell: UITableViewCell {

    static let height = LogisticsGoodsCell.height + 60

    var model: AppOrderDeliveryDetailsDTO = AppOrderDeliveryDetailsDTO() {
        didSet {

            self.goodsList = model.goodsInfoDTOList

            if let firstModel = model.handleTrackingDetails.first?.trackArray.first {
                self.deliveryModel = firstModel
            }

            if model.isLogisticsInfo == true {
                self.stateLabel.text = "已发货"
                self.expressNameLabel.isHidden = false
                if let localModel = model.localLogisticsModel {
                    self.expressNameLabel.text = "\(localModel.logisticsCompanyName): \(model.packageInfoNo)"
                }
            } else {
                self.stateLabel.text = "待发货"
                self.expressNameLabel.isHidden = true
            }
            
            if model.isChange == "YES" {
                self.changeLabel.isHidden = false
                self.currentLabel.snp.updateConstraints { make in
                    // 76 + 16 + 2
                    make.right.equalTo(-94)
                }
                
            } else {
                self.changeLabel.isHidden = true
                self.currentLabel.snp.updateConstraints { make in
                    make.right.equalTo(-kMargin)
                }
            }

        }
    }

    var deliveryModel: DeliveryDetailsRunningWaterDTO = DeliveryDetailsRunningWaterDTO() {
        didSet {
            self.currentLabel.text = deliveryModel.content
//            if deliveryModel.isLogisticsInfo == true {//有物流
//                self.currentIMG.image = R.image.ic_order_logistics()
//            } else {
//                if deliveryModel.deliveryType == .TASK_CREATE_SUCCESS {
//                    self.currentIMG.image = R.image.ic_order_logistics_delivery()
//                } else if deliveryModel.deliveryType == .STORED {
//                    self.currentIMG.image = R.image.ic_order_logistics_delivery()
//                } else if deliveryModel.deliveryType == .INVALID_ING {
//                    self.currentIMG.image = R.image.ic_order_logistics_create()
//                } else if deliveryModel.deliveryType == .INVALID_SUCCESS_USER || deliveryModel.deliveryType == .INVALID_SUCCESS_SYSTEM {
//                    self.currentIMG.image = R.image.ic_order_logistics_sucess()
//                } else if deliveryModel.deliveryType == .INVALID_FAIL {
//                    self.currentIMG.image = R.image.ic_order_logistics_fail()
//                } else if deliveryModel.deliveryType == .CREATE_ORDER {
//                    self.currentIMG.image = R.image.ic_order_logistics_create()
//                }
//            }
        }
    }

    let stateView = UIView()

    let stateLabel = UILabel().then { label in
        label.font = .xSemibold(14)
        label.textColor = .black
        label.text = "待收货"
        label.textAlignment = .left
    }

    let expressNameLabel = UILabel().then { label in
        label.font = .xRegular(14)
        label.textColor = UIColor.xC1C1C1
        label.text = "顺丰：sf45484458454"
        label.textAlignment = .right
    }

    let currentLabel = UILabel().then { label in
        label.font = .xRegular(12)
        label.textColor = .x7A7A7A
        label.text = "商品派送中，请注意接听电话"
        label.textAlignment = .left
    }
    
    let changeLabel = UILabel().then { label in
        label.font = .xRegular(12)
        label.textColor = .x7A7A7A
        label.text = "包裹已改签"
        label.textAlignment = .center
        label.backgroundColor = .xF0F0F0
        label.cornerRadius = 2.0
    }

    lazy var collectionView: UICollectionView = {
        let layout = UICollectionViewFlowLayout()
        layout.scrollDirection = .horizontal
        layout.minimumLineSpacing = 8
        layout.itemSize = LogisticsGoodsCell.size
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.backgroundColor = .white
        collectionView.isUserInteractionEnabled = false
        collectionView.register(cellWithClass: LogisticsGoodsCell.self)
        collectionView.dataSource = self
        return collectionView
    }()

    let amountLabel = UILabel().then { label in
        label.font = .xRegular(12)
        label.textColor = .x7A7A7A
        label.textAlignment = .right
        label.text = "共3件"
    }

    var goodsList: [MyOrderGoodsModel]? {
        didSet {
            var count = 0
            model.orderLogisticsDetailDTOS.forEach { model in
                count += model.deliverAmount
            }
            self.amountLabel.text = "共\(count)件"
            self.collectionView.reloadData()
        }
    }

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.selectionStyle = .none
        self.contentView.addSubviews([self.stateView, self.currentLabel, self.changeLabel, self.collectionView, self.amountLabel])
        self.stateView.addSubviews([stateLabel, expressNameLabel])

        self.stateView.snp.makeConstraints { make in
            make.top.left.right.equalToSuperview()
            make.height.equalTo(34)
        }

        self.stateLabel.snp.makeConstraints { maker in
            maker.left.equalToSuperview().offset(kMargin)
            maker.top.equalToSuperview().offset(12)
        }

        self.expressNameLabel.snp.makeConstraints { make in
            make.right.equalTo(-kMargin)
            make.top.equalTo(stateLabel)
        }

        self.currentLabel.snp.makeConstraints { make in
            make.left.equalTo(kMargin)
            make.top.equalTo(stateView.snp.bottom).offset(4)
            make.right.equalTo(-kMargin)
        }
        
        self.changeLabel.snp.makeConstraints { make in
            make.right.equalTo(-kMargin)
            make.width.equalTo(76)
            make.height.equalTo(24)
            make.centerY.equalTo(currentLabel)
        }

        self.collectionView.snp.makeConstraints { maker in
            maker.left.equalToSuperview().offset(16)
            maker.right.equalToSuperview().offset(-103)
            maker.top.equalTo(currentLabel.snp.bottom).offset(8)
            maker.height.equalTo(LogisticsGoodsCell.height)
            maker.bottom.equalTo(-11)
        }

        let arrow = UIImageView(image: R.image.ic_more_gray())
        self.contentView.addSubview(arrow)
        arrow.snp.makeConstraints { maker in
            maker.trailing.equalToSuperview().offset(-16)
            maker.centerY.equalTo(self.collectionView)
        }

        self.amountLabel.snp.makeConstraints { make in
            make.centerY.equalTo(arrow)
            make.right.equalTo(arrow.snp.left).offset(-1)
        }
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

}

extension MyOrderLogisticsListCell: UICollectionViewDataSource {

    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        let count = self.goodsList?.count ?? 0
        return count > 3 ? 3 : count
    }

    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        let cell = collectionView.dequeueReusableCell(withClass: LogisticsGoodsCell.self, for: indexPath)
        if let goods = self.goodsList?[indexPath.item] {
            cell.config(goods)
        }
        return cell
    }
}

internal class LogisticsGoodsCell: UICollectionViewCell {

    static let width = (QWidthScreen - 103 - 32) / 3
    static let height = width * (121.0 / 80.0)
    static let size = CGSize(width: width, height: height)
    
    lazy var coverImageView = ImageShadowBaseView().then { shadowBaseView in
        shadowBaseView.style = ImageShadowBaseViewStyle.high.shadowLayerType
        shadowBaseView.addSubview(self.preSaleFlag)

        shadowBaseView.backgroundView.addShadow(ofColor: UIColor.white,
                       radius: 4,
                       offset: CGSize.init(width: 0, height: 4),
                       opacity: 1)
    }

    let preSaleFlag = UILabel.advanceBuyLabel()

    override init(frame: CGRect) {
        super.init(frame: frame)
        self.contentView.addSubview(self.coverImageView)
        self.coverImageView.snp.makeConstraints { maker in
            maker.edges.equalToSuperview()
        }
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    func config(_ goods: MyOrderGoodsModel) {
        self.coverImageView.exp_loadImagePath(path: goods.skuImageUrl, placeholder: R.image.store_goods_pld())
        if goods.skuActivityType == .NORMAL_GOODS {
            self.preSaleFlag.isHidden = goods.isPresell != 1// 预售相关
        } else {
            self.preSaleFlag.isHidden = true
        }
    }
}
