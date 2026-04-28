//
//  MallActivityFloorTwoCell.swift
//  SISYPHE
//
//  Created by blank on 2023/11/9.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import class SiSYPHEUIKit.FSPagerView
import protocol RxSwift.ReactiveCompatible
import class SiSYPHEBase.BaseCell
import let SiSYPHEBase.QWidthScreen
import UIKit

/// 活动楼层模版二
class MallActivityFloorTwoCell: MallBaseCell {
    class func getCellHeight() -> CGFloat {
        return MallActivityFloorTwoCell.bannerWidth + MallActivityFloorBottomSpace
    }

    static let bannerWidth = (QWidthScreen - MallEdgeSpacing * 2 - 5) / 2
    var selectItmeBlock: ((StyleListModel) -> Void)?

    private var leftStyleList: [StyleListModel] = [StyleListModel]()

    private var rightStyleList: [StyleListModel] = [StyleListModel]()

    var dataModel: MallActivityFloorModel = MallActivityFloorModel() {
        didSet {
            leftStyleList = dataModel.styleList.filter { $0.bannerType == 1 }
            bannerView.reloadData()
            rightStyleList = dataModel.styleList.filter { $0.bannerType != 1 }
            rightStyleList.sort { $0.bannerType < $1.bannerType }
            setUI(with: rightStyleList)
        }
    }

    override func awakeFromNib() {
        super.awakeFromNib()
        // Initialization code
    }

    override func setSelected(_ selected: Bool, animated: Bool) {
        super.setSelected(selected, animated: animated)

        // Configure the view for the selected state
    }

    override func viewLayout() {
        super.viewLayout()

        contentView.addSubview(bannerView)
        bannerView.snp.makeConstraints { make in
            make.left.equalTo(MallEdgeSpacing)
            make.bottom.equalTo(-MallActivityFloorBottomSpace)
            make.top.equalTo(0)
            make.height.equalTo(MallActivityFloorTwoCell.bannerWidth)
        }

        contentView.addSubview(rightContainerView)
        rightContainerView.snp.makeConstraints { make in
            make.left.equalTo(bannerView.snp.right).offset(5)
            make.bottom.equalTo(-MallActivityFloorBottomSpace)
            make.top.equalTo(0)
            make.width.equalTo(bannerView.snp.width)
            make.right.equalTo(-MallEdgeSpacing)
        }
        bannerView.didSelect = { [weak self] params in
            guard let `self` = self else { return }
            if let index = params as? Int {
                let model = self.leftStyleList[index]
                self.selectItmeBlock?(model)
            }
        }
    }

    func setUI(with data: [StyleListModel]) {
        let number = data.count
        rightContainerView.removeSubviews()
        if number == 0 {
            return
        }
        var imageViewArray: [UIImageView] = []
        for index in 0 ..< dataModel.floorStyle.rawValue + 1 {
            let imageView = UIImageView()
            imageView.contentMode = .scaleAspectFill
            imageView.si.viewRadius(4)
            if index < data.count {
                imageView.si.loadImagePath(path: data[index].bannerUrl)
                imageView.rx.tap().subscribe(onNext: { [weak self] in
                    guard let self = self else { return }
                    self.selectItmeBlock?(data[index])
                }).disposed(by: rx.disposeBag)
            }
            imageViewArray.append(imageView)
            rightContainerView.addSubview(imageView)
        }

        switch dataModel.floorStyle {
        case .ONE:
            imageViewArray[0].snp.makeConstraints { make in
                make.top.left.right.equalToSuperview()
            }
            imageViewArray[1].snp.makeConstraints { make in
                make.top.equalTo(imageViewArray[0].snp.bottom).offset(5)
                make.bottom.left.right.equalToSuperview()
                make.height.equalTo(imageViewArray[0])
            }
        case .TOW:
            imageViewArray[0].snp.makeConstraints { make in
                make.top.left.right.equalToSuperview()
            }
            imageViewArray[1].snp.makeConstraints { make in
                make.top.equalTo(imageViewArray[0].snp.bottom).offset(5)
                make.bottom.left.equalToSuperview()
                make.height.equalTo(imageViewArray[0])
            }
            imageViewArray[2].snp.makeConstraints { make in
                make.top.equalTo(imageViewArray[1].snp.top)
                make.bottom.right.equalToSuperview()
                make.left.equalTo(imageViewArray[1].snp.right).offset(5)
                make.height.equalTo(imageViewArray[0])
                make.width.equalTo(imageViewArray[1])
            }
        case .THREE:
            //  固定大小,可变中间间距,上下左右间距默认为0,可以设置
            imageViewArray.snp.distributeSudokuViews(fixedItemWidth: (MallActivityFloorTwoCell.bannerWidth - 5) / 2, fixedItemHeight: (MallActivityFloorTwoCell.bannerWidth - 5) / 2, warpCount: 2)
        }
    }

    lazy var bannerView: QBannerView = {
        let view = QBannerView(frame: .zero)
        view.itemSize = CGSize(width: MallActivityFloorTwoCell.bannerWidth, height: MallActivityFloorTwoCell.bannerWidth)
        view.delegate = self
        return view
    }()

    lazy var rightContainerView: UIView = {
        let view = UIView(frame: .zero)
        view.backgroundColor = .white
        return view
    }()
}

extension MallActivityFloorTwoCell: QBannerViewProtocol {
    func numberOfItems(in pagerView: FSPagerView) -> Int {
        return leftStyleList.count
    }

    func pagerView(_ pagerView: FSPagerView, cell: BannerPSCell, cellForItemAt index: Int) {
        cell.imageView?.si.loadImagePath(path: leftStyleList[index].bannerUrl)
    }
}
