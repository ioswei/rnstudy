//
//  CherishDrawTopicCell.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/12/28.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.DisposeBag
import protocol RxSwift.ReactiveCompatible
import enum SiSYPHEBase.VerticalAlignment
import protocol SiSYPHEBase.BaseCellDelegate
import class SiSYPHEBase.SISLabel
import class SiSYPHEBase.BaseCell
import let SiSYPHEBase.QWidthScreen
import RxSwift
import UIKit
import SnapKit
import SiSYPHEBase

// MARK: - class CherishDrawTopicCell
class CherishDrawTopicCell: UICollectionViewCell, BaseCellDelegate {
    var delegate: BaseCellDelegate?
    var disposeBag = DisposeBag()
    
    /// 最近看过 覆盖文本
    var coverTipLbl = UILabel().then {
        $0.text = "刚刚看过"
        $0.textColor = .white
        $0.font = .xMedium(14)
        $0.textAlignment = .center
        $0.backgroundColor = .xBlack(0.6)
        $0.si.viewRadius(4)
        $0.isHidden = true
    }
    
    override func prepareForReuse() {
        super.prepareForReuse()
        self.disposeBag = DisposeBag()
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
        self.itemView.delegate = self
    }

    override func layoutSubviews() {
        super.layoutSubviews()
        if self.frame.size.width > 0 && self.frame.size.width > QWidthScreen/2.0 {
            self.updateLayout(smallStyle: false)
        } else {
            self.updateLayout()
        }
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    func viewLayout() {
        self.contentView.addSubview(self.itemView)
        self.itemView.snp.makeConstraints { (maker) in
            maker.edges.equalToSuperview()
        }
        contentView.addSubview(coverTipLbl)
        coverTipLbl.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
    }

    var model: FocusConfigModel? {
        didSet {
            self.itemView.model = self.model
        }
    }

    func updateLayout(smallStyle: Bool = true) {
        if smallStyle {
//            self.itemView.titleLabel.font = .xSemibold(12)
            self.itemView.titleLabel.snp.remakeConstraints { (maker) in
                maker.trailing.equalToSuperview().offset(-12)
                maker.left.equalTo(6)
                maker.top.equalTo(4)
            }
        } else {
            self.itemView.titleLabel.font = .xSemibold(16)
            self.itemView.titleLabel.snp.remakeConstraints { (maker) in
                maker.trailing.equalToSuperview().offset(-12)
                maker.left.top.equalTo(12)
            }
        }
    }
    
    var isPreView: Bool = false {
        didSet {
            self.itemView.isPreView = self.isPreView
        }
    }

    // MARK: - Properties
    lazy var itemView = CherishDrawTopicVerticalItemView()
    class func cellSize(model: CherishDrawTopicModel, indexPath: IndexPath) -> CGSize {
        let itemCounts = model.focusConfigModels?.count ?? 0
        let minWidth = (QWidthScreen-32-13*2)/3.0
        let minHeight = minWidth*157.0/106.0
        if indexPath.section == 0 {
            if itemCounts > 3 {
                return CGSize.init(width: minWidth-0.5, height: minHeight)
            } else {
                if itemCounts == 3 {
                    if indexPath.item == 0 {
                        return CGSize.init(width: QWidthScreen - 32.0 - minWidth - 16 - 0.5, height: minHeight*2+16)
                    } else {
                        return CherishDrawTopicVerticalTwoCell.cellSize(model: model)
                    }
                } else {
                    return CGSize.init(width: (QWidthScreen - 32.0 - 16) / 2.0 - 0.5, height: (QWidthScreen - 32.0 - 16) / 2.0*245.0/164.0)
                }
            }
        } else {
            return CGSize.init(width: minWidth-0.5, height: minHeight)
        }
    }

    func action(model: Any?) {
        self.delegate?.action?(model: model)
    }
}

// MARK: - class CherishDrawTopicVerticalTwoCell
class CherishDrawTopicVerticalTwoCell: UICollectionViewCell, BaseCellDelegate {
    var delegate: BaseCellDelegate?
    var disposeBag = DisposeBag()
    
    override func prepareForReuse() {
        super.prepareForReuse()
        self.disposeBag = DisposeBag()
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    var models: [FocusConfigModel]? {
        didSet {
            if let models = models, models.count == 2 {
                self.topItemView.model = models[0]
                self.bottomItemView.model = models[1]
            }
        }
    }
    
    func viewLayout() {
        self.topItemView.delegate = self
        self.bottomItemView.delegate = self
        self.contentView.addSubview(self.topItemView)
        self.topItemView.snp.makeConstraints { (maker) in
            maker.left.right.equalToSuperview()
            maker.height.equalTo((CherishDrawTopicVerticalTwoCell.cellSize(model: CherishDrawTopicModel()).height-16)/2.0)
        }

        self.contentView.addSubview(self.bottomItemView)
        self.bottomItemView.snp.makeConstraints { (maker) in
            maker.left.right.height.equalTo(self.topItemView)
            maker.bottom.equalToSuperview()
        }
        
    }
    // MARK: - Properties
    lazy var topItemView = CherishDrawTopicVerticalItemView()
    lazy var bottomItemView = CherishDrawTopicVerticalItemView()
    class func cellSize(model: CherishDrawTopicModel) -> CGSize {
        let minWidth = (QWidthScreen-32-13*2)/3.0
        let minHeight = minWidth*157.0/106.0
        return CGSize.init(width: minWidth, height: minHeight*2+16)
    }

    func action(model: Any?) {
        self.delegate?.action?(model: model)
    }
}

// MARK: - class CherishDrawTopicVerticalItemView
class CherishDrawTopicVerticalItemView: UIView {
    var delegate: BaseCellDelegate?
    var smallStyle: Bool = false {
        didSet {
            if self.smallStyle {
                self.thumbButton.snp.remakeConstraints { make in
                    make.width.equalTo(120)
                    make.right.bottom.equalTo(-7)
                    make.height.equalTo(16)
                }
                self.thumbStrImageView.snp.remakeConstraints { make in
                    make.centerY.equalToSuperview()
                    make.right.equalTo(thumbStrLabel.snp.left).offset(-2)
                    make.width.height.equalTo(16)
                }
                self.thumbStrLabel.font = UIFont.xSemibold(12)
            } else {
                self.thumbStrLabel.font = UIFont.xRegular(14)
                self.thumbStrImageView.snp.remakeConstraints { make in
                    make.centerY.equalToSuperview()
                    make.right.equalTo(thumbStrLabel.snp.left).offset(-4)
                    make.width.height.equalTo(18)
                }
                self.thumbButton.snp.remakeConstraints { make in
                    make.width.equalTo(120)
                    make.bottom.equalTo(-10)
                    make.right.equalTo(-12)
                    make.height.equalTo(18)
                }
            }
        }
    }
    
    /// 最近看过 覆盖文本
    var coverTipLbl = UILabel().then {
        $0.text = "刚刚看过"
        $0.textColor = .white
        $0.font = .xMedium(14)
        $0.textAlignment = .center
        $0.backgroundColor = .xBlack(0.6)
        $0.si.viewRadius(4)
        $0.isHidden = true
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
        
        addSubview(coverTipLbl)
        coverTipLbl.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        
        self.rx.tapGesture().when(.recognized).subscribe(onNext: {[weak self] _ in
            if let model = self?.model {
                self?.delegate?.action?(model: model)
            }
        }).disposed(by: rx.disposeBag)
    }
    override func layoutSubviews() {
        super.layoutSubviews()
        let minWidth = (QWidthScreen-32-13*2)/3.0
        if self.frame.size.width >= QWidthScreen - 32.0 - minWidth - 16 - 0.5 {
            self.smallStyle = false
        } else {
            self.smallStyle = true
        }
    }
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    var isPreView: Bool = false {
        didSet {
            self.titleLabel.isHidden = self.isPreView
            self.downLoadButton.isHidden = self.isPreView
            self.coverMaskImageView.isHidden = self.isPreView
            self.thumbButton.isHidden = self.isPreView
            self.isUserInteractionEnabled = !isPreView
            if  self.isPreView {
                self.coverImageView.si.viewRadius(0)
            }
        }
    }

    func viewLayout() {
        self.addSubview(self.coverImageView)
        self.coverImageView.snp.makeConstraints { (maker) in
            maker.edges.equalToSuperview()
        }

        self.addSubview(self.titleLabel)
        self.titleLabel.snp.makeConstraints { (maker) in
            maker.trailing.equalToSuperview().offset(-12)
            maker.left.equalTo(6)
            maker.top.equalTo(4)
        }

        self.addSubview(self.downLoadButton)
        self.downLoadButton.snp.makeConstraints { (maker) in
            maker.width.height.equalTo(28)
            maker.trailing.bottom.equalToSuperview().offset(-8)
        }
        
        self.addSubview(self.thumbButton)
        self.thumbButton.snp.makeConstraints { make in
            make.width.equalTo(120)
            make.right.bottom.equalTo(-7)
            make.height.equalTo(14)
        }
        self.thumbButton.si.setEnlargeEdge(top: 20, bottom: 20, left: 0, right: 0)
    }

    var model: FocusConfigModel? {
        didSet {
            if let model, model.inner_isTomorrow {
                self.coverImageView.image = UIImage.init(named: "draw_topic_backgroud_tomorrow")
            } else {
                if isPreView {
                    self.coverImageView.si.loadImagePath(path: model?.focusImage, placeholder: R.image.draw_topic_backgourd())
                } else {
                    self.coverImageView.si.loadImagePath(path: model?.focusImage)
                }
            }
            self.titleLabel.attributedText = model?.dateAttribute
            self.thumbStrLabel.text = model?.thumbsUpCountStr
            self.thumbStrLabel.isHidden = model?.thumbsUpNum ?? 0 < 1
            if model?.isThumbsUp ?? false == true {
                self.thumbStrImageView.image = R.image.day_thumb_high_select()
            } else {
                self.thumbStrImageView.image = R.image.day_thumb_high()
            }
        }
    }
    // MARK: - Properties
    lazy var coverImageView = UIImageView().then { (imageView) in
        imageView.isUserInteractionEnabled = true
        imageView.contentMode = .scaleAspectFill
        imageView.si.viewRadius(4)
        imageView.addSubview(self.coverMaskImageView)
        self.coverMaskImageView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
    }

    private lazy var coverMaskImageView: UIImageView = {
        let view = UIImageView()
        view.contentMode = .scaleAspectFill
        view.clipsToBounds = true
        view.image = R.image.pic_chart_mask()
        return view
    }()

    lazy var titleLabel = UILabel().then { (label) in
        label.text = "11月31日"
        label.textColor = .white
        label.font = .xMedium(14)
    }

    lazy var thumbStrLabel = SISLabel().then { (label) in
        label.text = "999+"
        label.textColor = .white
        label.verticalAlignment = .VerticalAlignmentMiddle
        label.font = .xSemibold(12)
    }
    
    lazy var thumbStrImageView = UIImageView().then { (imageView) in
        imageView.contentMode = .scaleAspectFit
        imageView.image = R.image.day_thumb_high()
    }
    
    lazy var thumbButton: UIButton = {
        let button = UIButton.init()
        button.addTarget(self, action: #selector(thumbAction), for: .touchUpInside)
        
        button.addSubview(self.thumbStrLabel)
        button.addSubview(self.thumbStrImageView)
        thumbStrLabel.snp.makeConstraints { make in
            make.right.height.equalToSuperview()
            make.centerY.equalTo(thumbStrImageView.snp.centerY)
        }
        
        thumbStrImageView.snp.makeConstraints { make in
            make.centerY.equalToSuperview()
            make.right.equalTo(thumbStrLabel.snp.left).offset(-2)
            make.width.height.equalTo(16)
        }
        
        return button
    }()
    
    lazy var downLoadButton: UIButton = {
        let button = UIButton.init()
        button.isHidden = true
        button.setImage(R.image.topic_download_icon(), for: .normal)
        button.backgroundColor = UIColor.black.withAlphaComponent(0.3)
        button.si.viewRadius(14)
        button.addTarget(self, action: #selector(clickAction), for: .touchUpInside)
        return button
    }()
    
    @objc func thumbAction() {
        if QLink.hasJumpLogin() {
            if let model = model {
                model.thumbOperation()
                self.model = model
                let currentModel = FocusViewModel.shared.focusConfigModelVariable.value
                if currentModel.showDate == model.showDate {
                    FocusViewModel.shared.focusConfigModelVariable.accept(model)
                }
            }
        }
    }
    
    @objc func clickAction() {
        if let model = model {
            QTools.shared.saveImage(image: nil, imageUrl: model.focusImage, isWatermark: true, isPreview: false)
        }
    }
}



