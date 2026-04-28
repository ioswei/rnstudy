//
//  CommentShareFooterView.swift
//  SISYPHE
//
//  Created by 我心永恒 on 2020/9/18.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class CommentShareFooterView: UIView {

    override init(frame: CGRect) {
        super.init(frame: frame)
        viewLayout()
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    override var frame: CGRect {
        get {
            return super.frame
        }
        set {
            var frame = newValue
            frame.origin.x += 16
            frame.size.width -= 16*2
            super.frame = frame
        }
    }
    override func layoutSubviews() {
        super.layoutSubviews()
        si.roundCorners([.bottomLeft, .bottomRight], radius: 8)
        bgMaskLayer.frame = bounds
    }

    // MARK: - viewLayout
    func viewLayout() {
        backgroundColor = .xWhite(0.95)
        self.layer.addSublayer(bgMaskLayer)
        addSubview(contentView)
        contentView.addSubview(qrCodeView)
        contentView.snp.makeConstraints {
            $0.bottom.leading.trailing.equalToSuperview()
            $0.height.equalTo(ShareKitQrCodeView.height)
        }
        qrCodeView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }


    }
    // MARK: - Properties
    var model: CommentSubjectModel = CommentSubjectModel() {
        didSet {

            
            qrCodeView.shareDateStr = model.shareUrl

            if model.refType == .shareWinWill {
                backgroundColor = UIColor.init(patternImage: R.image.share_winwill_bg()!)
//                contentView.isHidden = true
                bgMaskLayer.isHidden = false
            }

        }
    }

    lazy var bgMaskLayer = CAGradientLayer().then {
        $0.colors = [UIColor.adapterColor("#F0E0CB", 0.6).cgColor,
                     UIColor.adapterColor("#F4F0E6", 0.0).cgColor]
        $0.startPoint = CGPoint(x: 0.5, y: 1)
        $0.endPoint = CGPoint(x: 0.5, y: 0)
        $0.isHidden = true
    }

    lazy var qrCodeView = ShareKitQrCodeView().then { codeView in
        codeView.type = .comment
    }
    
    lazy var contentView = UIView().then {
        $0.backgroundColor = .adapterColor("#F0F0F0")
    }

}
