//
//  ReadMonthTopModuleView.swift
//  SISYPHE
//
//  Created by 张传海 on 2023/3/23.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QWidthScreen
import UIKit
import Lantern
import Kingfisher


class ReadMonthTopModuleView: UIView {
    
    private var model = ReviewModel()
    
    lazy var locationView = UIView().then { view in
        view.backgroundColor = .white
        view.si.viewRadius(12)
        view.si.boderColor(UIColor(0xB6A465), boderWidth: 1)
    }
    
    lazy var tipImgView = UIImageView().then { imgView in
        imgView.image = R.image.mon_tip_map()
        imgView.contentMode = .scaleAspectFill
    }
    
    lazy var addressLbl = UILabel().then { label in
        label.text = "在 阳台右手边的躺椅上面 读书"
        label.textColor = UIColor(0x674520)
        label.font = .xMedium(12)
    }
    
    lazy var contentLbl = UILabel().then { label in
        label.text = "真相，才能航过抑郁的最大限制。抑郁症在现代社会越来越常见，了解抑郁症的真相，才能航过了解抑郁症的真相，才能航过。"
        label.textColor = .black
        label.font = .xRegular(14)
        label.numberOfLines = 0
    }
    
    lazy var contentImgView = UIImageView().then { imgView in
        imgView.contentMode = .scaleAspectFill
        imgView.si.viewRadius(2)
        imgView.rx.tap().subscribe(onNext: {[weak self] in
            guard let self = self else { return }
            self.showImage()
        }).disposed(by: self.rx.disposeBag)
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        initViews()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func initViews() {
        locationView.addSubviews([tipImgView,addressLbl])
        tipImgView.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 16, height: 16))
            make.centerY.equalToSuperview()
            make.left.equalToSuperview().offset(8)
        }
        
        addressLbl.snp.makeConstraints { make in
            make.left.equalTo(tipImgView.snp.right).offset(2)
            make.centerY.equalToSuperview()
            make.right.equalToSuperview().inset(12)
        }
        
        addSubviews([locationView,contentLbl,contentImgView])
        locationView.snp.makeConstraints { make in
            make.left.equalToSuperview()
            make.top.equalToSuperview().offset(6)
            make.height.equalTo(24)
        }
        
        contentLbl.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.top.equalTo(locationView.snp.bottom).offset(12)
        }
        
        contentImgView.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 200.fit, height: 200.fit))
            make.left.equalToSuperview()
            make.top.equalTo(contentLbl.snp.bottom).offset(12)
            make.bottom.equalToSuperview().inset(6)
        }
        
    }
    
    //填充数据
    func configData(model: ReviewModel) {
        
        addressLbl.text = "在 \(model.seat) 读书"
        contentLbl.text = model.remarks
//        contentImgView.exp_loadImagePath(path: model.trendsImage)
        if model.trendsImage == self.model.trendsImage {
            return
        }
        self.model = model
        var urlString = model.trendsImage
        if urlString.containsChineseCharacters {
            urlString = urlString.addingPercentEncoding(withAllowedCharacters: .urlQueryAllowed) ?? ""
        }
        if let url = URL(string: urlString) {
            KingfisherManager.shared.retrieveImage(with: url) { result in
                switch result {
                case .success(let imageResult):
                    
                    let image = imageResult.image
                    if image.size.width > image.size.height {
                        //横 16:9
//                        let scH = 9.0/16.0*image.size.width
                        let ratio = image.size.height/image.size.width
//                        if scH > image.size.height {
//                            //小于16:9
//                            self.contentImgView.snp.updateConstraints { make in
//                                make.size.equalTo(CGSize(width: 200.fit, height: 9.0/16.0*200.fit))
//                            }
//                        } else {
                            self.contentImgView.snp.updateConstraints { make in
                                make.size.equalTo(CGSize(width: QWidthScreen-32, height: ratio*(QWidthScreen-32)))
                            }
//                        }
                    } else {
                        //竖 9:16
//                        let scW = 9.0/16.0*image.size.height
                        let ratio = image.size.width/image.size.height
//                        if scW > image.size.width {
//                            //小于9:16
//                            self.contentImgView.snp.updateConstraints { make in
//                                make.size.equalTo(CGSize(width: 9.0/16.0*200.fit, height: 200.fit))
//                            }
//                        } else {
                            self.contentImgView.snp.updateConstraints { make in
                                make.size.equalTo(CGSize(width: ratio*200.fit, height: 200.fit))
                            }
//                        }
                    }
                    self.layoutIfNeeded()
                    self.contentImgView.image = image
                    UIView.performWithoutAnimation {
                        if let tableView = self.si.getTableView() {
                            tableView.performBatchUpdates {
                            }
                        }
                    }


                default:
                    
                    break
                }
            }
        }
        
        
    }
    
    private func showImage() {
        if self.model.trendsImage.isEmpty {
            return
        }
        let lantern = Lantern()
        lantern.numberOfItems = { 1 }
        lantern.reloadCellAtIndex = { context in
            let browserCell = context.cell as? LanternImageCell
            browserCell?.imageView.si.loadImagePath(path: self.model.trendsImage, placeholder: R.image.comment_placeholder_small())
        }

        lantern.show()
    }
    
}
