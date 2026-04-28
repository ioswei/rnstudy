//
//  QAfterOrderDetailInfoCell.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2022/2/21.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QWidthScreen
import let SiSYPHEBase.kMargin
import UIKit


enum QAfterOrderDetailInfoType: Int {
    case afterNo = 0,
         afterDate = 1,
         afterType = 2,
         afterReason = 3,
         afterMessage = 4,
         afterImage = 5,
         orderNo = 6,
         orderDate = 7,
         adress = 8
}

class QAfterOrderDetailInfoCell: UITableViewCell {

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.viewLayout()
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    var viewModel = QSaleAfterVModel()
    var infoType: QAfterOrderDetailInfoType = .afterImage {
        didSet {
            self.copyIconView.isHidden = true
            self.desLabel.textAlignment = .right
            self.lineView.isHidden = true
            switch self.infoType {
            case .afterNo:
                self.titleLabel.text = "售后单号"
                self.desLabel.text = self.viewModel.afterModel.value?.afterSaleOrderCode ?? ""
                self.copyIconView.isHidden = false

            case .afterDate:
                self.titleLabel.text = "申请时间"
                self.desLabel.text = self.viewModel.afterModel.value?.createTime ?? ""

            case .afterType:
                self.lineView.isHidden = false
                self.titleLabel.text = "售后类型"
                self.desLabel.text = self.viewModel.afterModel.value?.afterSaleType.name

            case .afterReason:
                self.lineView.isHidden = false
                self.titleLabel.text = "申请原因"
                self.desLabel.text = self.viewModel.afterModel.value?.reason ?? "无"

            case .afterMessage:
                self.lineView.isHidden = false
                self.titleLabel.text = "申请留言"
                if (self.viewModel.afterModel.value?.description ?? "").count > 0 {
                    self.desLabel.text = self.viewModel.afterModel.value?.description ?? "无"
                } else {
                    self.desLabel.text = "无"
                }

            case .orderNo:
                self.titleLabel.text = "原订单号"
                self.desLabel.text = self.viewModel.afterModel.value?.sourceOrderCode ?? ""
                self.copyIconView.isHidden = false

            case .orderDate:
                self.lineView.isHidden = false
                self.titleLabel.text = "下单时间"
                self.desLabel.text = self.viewModel.afterModel.value?.orderCreateTime ?? ""

            case .adress:
                self.titleLabel.text = "收货地址"
                self.desLabel.text = "\(self.viewModel.afterModel.value?.orderConsigneeInfo?.consignee ?? "") \(self.viewModel.afterModel.value?.orderConsigneeInfo?.consigneePhone ?? "")  \(self.viewModel.afterModel.value?.orderConsigneeInfo?.provinceName ?? "")\(self.viewModel.afterModel.value?.orderConsigneeInfo?.cityName ?? "")\(self.viewModel.afterModel.value?.orderConsigneeInfo?.districtName ?? "") \(self.viewModel.afterModel.value?.orderConsigneeInfo?.addressDetail ?? "") "

            default:
                self.titleLabel.text = ""
                self.desLabel.text = ""
                break
            }
            self.updateLayout()
        }
    }

    func updateLayout() {
        if self.infoType == .afterReason ||
            self.infoType == .afterMessage ||
            self.infoType == .adress {
            let textStr = self.desLabel.text ?? ""
            let width = textStr.si.widthForComment(font: .xLight(14), height: 14)
            if width > QWidthScreen - 56 - 32 - 16 {
                self.desLabel.si.lineHeight(22, .justified, lineBreakMode: .byTruncatingTail)
                self.titleLabel.snp.remakeConstraints { make in
                    make.top.equalTo(12)
                    make.left.equalTo(16)
                    make.width.equalTo(56)
                }
                self.desLabel.snp.remakeConstraints { make in
                    make.right.equalTo(-16)
                    make.left.equalTo(16)
                    make.top.equalTo(self.titleLabel.snp.bottom).offset(8)
                    make.bottom.equalTo(-12)
                }
            } else {
                self.titleLabel.snp.remakeConstraints { make in
                    make.top.equalTo(12)
                    make.left.equalTo(16)
                    make.width.equalTo(56)
                    make.bottom.equalTo(-12)
                }
                self.desLabel.snp.remakeConstraints { make in
                    make.right.equalTo(-16)
                    make.left.equalTo(56+32)
                    make.centerY.equalTo(self.titleLabel)
                }
            }
        } else if self.infoType == .orderNo ||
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


class QAfterOrderDetailInfoImagesCell: UITableViewCell {
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.viewLayout()
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    var viewModel = QSaleAfterVModel()
    var infoType: QAfterOrderDetailInfoType = .afterImage {
        didSet {
            switch self.infoType {
            case .afterImage:
                self.auditImgs = self.viewModel.afterModel.value?.evidenceImageUrls
            default:
                break
            }
        }
    }

    var auditImgs: [String]? {
        didSet {
            if auditImgs?.count == 0 || auditImgs == nil  {
                self.lineView.isHidden = true
                self.afterPieceImageView.snp.remakeConstraints { (make) in
                    make.top.equalTo(0)
                    make.left.equalTo(16)
                    make.width.height.equalTo(0.5)
                    make.bottom.equalTo(0)
                }
                self.after4PieceImageView.snp.removeConstraints()
            } else {
                self.lineView.isHidden = false
                if (auditImgs?.count ?? 0) > 3 {
                    self.afterPieceImageView.snp.remakeConstraints { (make) in
                        make.top.equalTo(12)
                        make.left.equalTo(16)
                        make.width.height.equalTo((QWidthScreen-16*4)/3)
                    }
                    self.after4PieceImageView.snp.remakeConstraints { (make) in
                        make.top.equalTo(afterPieceImageView.snp.bottom).offset(16)
                        make.left.equalTo(16)
                        make.width.height.equalTo((QWidthScreen-16*4)/3)
                        make.bottom.equalTo(-12)
                    }
                } else {
                    self.afterPieceImageView.snp.remakeConstraints { (make) in
                        make.top.equalTo(12)
                        make.left.equalTo(16)
                        make.width.height.equalTo((QWidthScreen-16*4)/3)
                        make.bottom.equalTo(-12)
                    }
                    self.after4PieceImageView.snp.removeConstraints()
                }
                
                var count = 0
                for str in auditImgs! {
                    if count == 0 {
                        self.afterPieceImageView.isHidden = false
                        self.afterPieceImageView.si.loadImagePath(path: str, isAddPercentEncoding: false)
                    } else if count == 1 {
                        self.after2PieceImageView.isHidden = false
                        self.after2PieceImageView.si.loadImagePath(path: str, isAddPercentEncoding: false)
                    } else if count == 2 {
                        self.after3PieceImageView.isHidden = false
                        self.after3PieceImageView.si.loadImagePath(path: str, isAddPercentEncoding: false)
                    } else if count == 3 {
                        self.after4PieceImageView.isHidden = false
                        self.after4PieceImageView.si.loadImagePath(path: str, isAddPercentEncoding: false)
                    } else if count == 4 {
                        self.after5PieceImageView.isHidden = false
                        self.after5PieceImageView.si.loadImagePath(path: str, isAddPercentEncoding: false)
                    } else if count == 5 {
                        self.after6PieceImageView.isHidden = false
                        self.after6PieceImageView.si.loadImagePath(path: str, isAddPercentEncoding: false)
                    }
                    count += 1
                }
            }
        }
    }

    // MARK: - viewLayout
    func viewLayout() {
        self.selectionStyle = .none
        self.clipsToBounds = true
        self.contentView.addSubview(self.afterPieceImageView)
        self.contentView.addSubview(self.after2PieceImageView)
        self.contentView.addSubview(self.after3PieceImageView)
        self.contentView.addSubview(self.after4PieceImageView)
        self.contentView.addSubview(self.after5PieceImageView)
        self.contentView.addSubview(self.after6PieceImageView)
        self.afterPieceImageView.snp.makeConstraints { (make) in
            make.top.equalTo(12)
            make.left.equalTo(16)
            make.width.height.equalTo((QWidthScreen-16*4)/3)
        }

        self.after2PieceImageView.snp.makeConstraints { (make) in
            make.left.equalTo(afterPieceImageView.snp.right).offset(16)
            make.top.width.height.equalTo(afterPieceImageView)
        }

        self.after3PieceImageView.snp.makeConstraints { (make) in
            make.left.equalTo(after2PieceImageView.snp.right).offset(16)
            make.top.width.height.equalTo(afterPieceImageView)
        }
        
        self.after4PieceImageView.snp.makeConstraints { (make) in
            make.top.equalTo(afterPieceImageView.snp.bottom).offset(16)
            make.left.equalTo(16)
            make.width.height.equalTo((QWidthScreen-16*4)/3)
            make.bottom.equalTo(-12)
        }
        
        self.after5PieceImageView.snp.makeConstraints { (make) in
            make.left.equalTo(after4PieceImageView.snp.right).offset(16)
            make.top.width.height.equalTo(after4PieceImageView)
        }

        self.after6PieceImageView.snp.makeConstraints { (make) in
            make.left.equalTo(after5PieceImageView.snp.right).offset(16)
            make.top.width.height.equalTo(after4PieceImageView)
        }

        self.contentView.addSubview(self.lineView)
        self.lineView.snp.makeConstraints { (make) in
            make.bottom.equalToSuperview()
            make.right.equalTo(-kMargin)
            make.left.equalTo(kMargin)
            make.height.equalTo(0.5)
        }
    }

    lazy var afterPieceImageView: UIImageView = {
        let view = UIImageView()
        view.tag = 100
        view.isUserInteractionEnabled = true
        view.si.viewRadius(4)
        view.contentMode = .scaleAspectFill
        let tap = UITapGestureRecognizer.init(target: self, action: #selector(nextPic(gestureRecognizer:)))
        view.addGestureRecognizer(tap)
        return view
    }()

    lazy var after2PieceImageView: UIImageView = {
        let view = UIImageView()
        view.isUserInteractionEnabled = true
        view.si.viewRadius(4)
        view.tag = 101
        view.contentMode = .scaleAspectFill
        let tap = UITapGestureRecognizer.init(target: self, action: #selector(nextPic(gestureRecognizer:)))
        view.addGestureRecognizer(tap)
        return view
    }()

    lazy var after3PieceImageView: UIImageView = {
        let view = UIImageView()
        view.isUserInteractionEnabled = true
        view.si.viewRadius(4)
        view.tag = 102
        view.contentMode = .scaleAspectFill
        let tap = UITapGestureRecognizer.init(target: self, action: #selector(nextPic(gestureRecognizer:)))
        view.addGestureRecognizer(tap)
        return view
    }()
    
    lazy var after4PieceImageView: UIImageView = {
        let view = UIImageView()
        view.isUserInteractionEnabled = true
        view.si.viewRadius(4)
        view.tag = 103
        view.contentMode = .scaleAspectFill
        let tap = UITapGestureRecognizer.init(target: self, action: #selector(nextPic(gestureRecognizer:)))
        view.addGestureRecognizer(tap)
        return view
    }()
    
    lazy var after5PieceImageView: UIImageView = {
        let view = UIImageView()
        view.isUserInteractionEnabled = true
        view.si.viewRadius(4)
        view.tag = 104
        view.contentMode = .scaleAspectFill
        let tap = UITapGestureRecognizer.init(target: self, action: #selector(nextPic(gestureRecognizer:)))
        view.addGestureRecognizer(tap)
        return view
    }()
    
    lazy var after6PieceImageView: UIImageView = {
        let view = UIImageView()
        view.isUserInteractionEnabled = true
        view.si.viewRadius(4)
        view.tag = 105
        view.contentMode = .scaleAspectFill
        let tap = UITapGestureRecognizer.init(target: self, action: #selector(nextPic(gestureRecognizer:)))
        view.addGestureRecognizer(tap)
        return view
    }()

    lazy var lineView: UIImageView = {
        let view = UIImageView()
        view.contentMode = .scaleAspectFill
        view.clipsToBounds = true
        view.backgroundColor = .xE5E5E5

        return view
    }()

    // MARK: - Event
    @objc func nextPic(gestureRecognizer: UITapGestureRecognizer) {
        if let images = self.auditImgs, let tapView = gestureRecognizer.view {
            QImageBrowseView.show(images: images,
                                  leftAttr: (nil, EFIconFontSisypheTool.imageBackColor()),
                                  index: tapView.tag - 100,
                                  rightBtnHidden: true)
        }
    }
}
