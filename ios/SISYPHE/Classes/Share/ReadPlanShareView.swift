//
//  readPlanShareView.swift
//  SISYPHE
//
//  Created by Link on 2023/2/14.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import class SiSYPHEBase.DebugLogTool
import let SiSYPHEBase.QWidthScreen
import SnapKit
import Then
import UIKit


internal class ReadPlanShareBaseView: UIView {
    var finalHeight: CGFloat = 498.fit+30.fit
    let infoHeight = (QWidthScreen - 40.fit) * (498.0 / 335.0) + 30.fit
    static let size = CGSize(width: 375.fit, height: 578.fit)
    
    lazy var bottomView = UIView().then { view in
        view.backgroundColor = .clear
        let logo = UIImageView(image: R.image.ic_share_logo())
        view.addSubview(logo)
        logo.snp.makeConstraints { maker in
            maker.size.equalTo(CGSize(width: 76.fit, height: 43.fit))
            maker.bottom.equalToSuperview().offset(-23.fit)
            maker.left.equalToSuperview().offset(19.fit)
        }
        view.addSubview(self.qrCode)

        let label = UILabel()
        label.numberOfLines = 2
        label.font = .xMedium(9.fit)
        label.textAlignment = .center
        label.textColor = .x7A7A7A
        label.text = "西西弗APP"
        view.addSubview(label)

        label.snp.makeConstraints { maker in
            maker.centerX.equalTo(self.qrCode)
            maker.bottom.equalToSuperview().offset(-11.fit)
        }

        self.qrCode.snp.makeConstraints { maker in
            maker.width.height.equalTo(52.fit)
            maker.bottom.equalTo(label.snp.top).offset(-2.5.fit)
            maker.right.equalToSuperview().offset(-16.fit)
        }
    }

    lazy var qrCode = UIImageView().then { imageView in
        imageView.clipsToBounds = true
        imageView.contentMode = .scaleAspectFill
        imageView.image = UIImage.createClearQRCodeImage(text: "https://m.sisyphe.cn", color: .black)
    }

    let titleLabel = UILabel().then { label in
        label.text = "习惯养成初阶"
        label.font = .sBold20
        label.textColor = .black
    }

    let titleLineView = UIView().then { lineView in
        lineView.backgroundColor = .adapterColor("#FFD899")
        lineView.cornerRadius = 5.fit
    }

    let fromLabel = UILabel().then { label in
        label.text = "Nolenolenz 推荐给你"
        label.font = .xRegular(12).fit
        label.numberOfLines = 2
        label.textColor = .xBlack(0.6)
    }

    let describeLabel = UILabel().then { label in
        label.text = "孩子阅读不专心，老半途而废怎么办？最多二十五字一行"
        label.font = .xRegular(11).fit
        label.textColor = .x333333
        label.textAlignment = .right
    }

    let arrowLineImgView = UIImageView().then { imageView in
        imageView.image = R.image.children_plan_line_arrow()
    }
    
    let describeLineImgView = UIImageView().then { imageView in
        imageView.image = R.image.children_plan_line()
    }

    let chatIcon = UIImageView().then { imageView in
        imageView.image = R.image.children_plan_chathead()
    }

    let chatBoxImageView = UIImageView().then { imageView in
        imageView.image = R.image.children_plan_chat_back()
    }

    let chatLabel = UILabel().then { label in
        label.text = "《习惯养成计划习惯养成 最多共三十字》"
        label.font = .xRegular(11).fit
        label.numberOfLines = 2
        label.textColor = .x333333
    }
    
    let contentLabelContentView = UIView().then { view in
        view.backgroundColor = .white
    }
    let contentLabel = UILabel().then { label in
        label.text = "是西西弗专为0-3岁儿童提供阅读服务，根据当前儿童成长阶段分级整合全球优秀图书。包括40个字最多。"
        label.font = .xRegular(12).fit
        label.textColor = .x333333
        label.numberOfLines = 3
    }
    let planImageView = UIImageView().then { imageView in
        imageView.cornerRadius = 10.fit
    }
    let planImageShadowView = UIView().then { view in
        view.backgroundColor = .white
        view.frame = CGRect(x: 0, y: 0, width: 128.fit, height: 128.fit)
        view.si.addShadowRoundCorner(ofColor: .adapterColor("#F5EDDD"), radius: 6, corner: 10.fit, offset: CGSize(width: 0, height: 4.fit), opacity: 1.0)
    }

    lazy var bgImageView = UIImageView().then { imageView in
        imageView.image = R.image.children_plan_share_back()
    }

    lazy var textureImageView = UIImageView().then { imageView in
        imageView.image = R.image.chilren_plan_texture()
    }

    lazy var contentView = UIView().then { view in
        view.backgroundColor = .adapterColor("#FFFAEF")
        view.cornerRadius = 8.fit
    }

    lazy var headBgView = UIView().then { view in
        view.isHidden = true
        view.backgroundColor = .adapterColor("#FFFAEF")
        view.cornerRadius = 30.fit
    }
    
    lazy var headBgImageView = UIImageView().then { view in
        view.image = UIImage.init(named: "top_share_head_bg")
    }

    lazy var headIcon = UIImageView().then { view in
        view.contentMode = .scaleAspectFit
        view.cornerRadius = 24.fit
        view.backgroundColor = .adapterColor("#FFFAEF")
    }

    lazy var headBottomShadow = UIImageView().then { view in
        view.image = UIImage(named: "ugc_share_head_shadow")
    }

    var shareModel: ShareModel? {
        didSet {
            guard let shareModel = self.shareModel else { return }
            headIcon.si.loadImagePath(path: SiSYPHEAuth.userModel?.avatarUrl, placeholder: R.image.pld_avatar_female())
            let name = SiSYPHEAuth.userModel?.nickName ?? ""
            fromLabel.attributedText = "\(name) 推荐给你".masString(masString: "\(name)", color: .black, font: .xRegular(12).fit)
            describeLabel.text = shareModel.brief
            let width = shareModel.subTitle.si.widthForComment(font: describeLabel.font)-16.fit
            describeLineImgView.snp.updateConstraints { make in
                make.width.equalTo(width)
            }
            
            let tempName = shareModel.title ?? ""
            titleLabel.text = tempName
            var urlString = "https://m.sisyphe.cn"
            if let url = shareModel.shareUrl {
                urlString = url
            }
            DispatchQueue.main.async {
                self.qrCode.image = UIImage.createClearQRCodeImage(text: urlString)
            }
            planImageView.image = shareModel.thumbImage
            
            let readPlanName = "《\(tempName)》"
            chatLabel.attributedText = "看看这个\(readPlanName)，适龄引导很关键！".masString(masString: readPlanName, color: .x333333, font: .xSemibold(11).fit)
            
            let contentName = "「\(tempName)」"
            let content = shareModel.content
            
            contentLabel.attributedText = "\(contentName)\(content)".masString(masString: contentName,lineSpace: 20.fit - UIFont.xMedium(12).fit.lineHeight, color: .x333333, font: .xMedium(12).fit)
        }
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        addSubview(contentView)
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    lazy var cardView = UIView().then { view in
//        view.contentMode = .scaleAspectFill
        view.cornerRadius = 8.fit
        view.addSubviews([
            contentView,
            textureImageView,
            headBgImageView,
            headBgView,
            headBottomShadow,
            headIcon,
            titleLabel,
            fromLabel,
            bottomView,
            describeLineImgView,
            arrowLineImgView,
            describeLabel,
            chatIcon,
            chatBoxImageView,
            contentLabelContentView,
            planImageShadowView,
            planImageView
        ])
        chatBoxImageView.addSubview(chatLabel)
        contentLabelContentView.addSubview(contentLabel)
        
        bottomView.snp.makeConstraints { maker in
            maker.leading.trailing.bottom.equalToSuperview()
            maker.height.equalTo(93.fit)
        }

        contentView.snp.makeConstraints { make in
            make.left.right.bottom.equalToSuperview()
            make.top.equalTo(30.fit)
        }

        textureImageView.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.top.equalTo(8.fit)
            make.height.equalTo(254)
        }
        
        headBgImageView.snp.makeConstraints { make in
            make.left.equalTo(6.fit)
            make.bottom.equalTo(contentView.snp.top)
            make.size.equalTo(CGSize(width: 78.fit, height: 30.fit))
        }

        headBgView.snp.makeConstraints { make in
            make.left.equalTo(16.fit)
            make.top.equalToSuperview()
            make.width.height.equalTo(60.fit)
        }

        headIcon.snp.makeConstraints { make in
            make.center.equalTo(headBgView)
            make.width.height.equalTo(48.fit)
        }

        headBottomShadow.snp.makeConstraints { make in
            make.centerX.equalTo(headIcon)
            make.top.equalTo(5.fit)
            make.width.height.equalTo(65.fit)
        }

        fromLabel.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(19.fit)
            make.height.equalTo(20.fit)
            make.top.equalTo(headIcon.snp.bottom).offset(9.fit)
        }

        self.titleLabel.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(19.fit)
            make.top.equalTo(fromLabel.snp.bottom).offset(10.fit)
            make.height.equalTo(28.fit)
        }

        view.insertSubview(titleLineView, belowSubview: titleLabel)
        titleLineView.snp.makeConstraints { make in
            make.left.equalTo(titleLabel)
            make.right.equalTo(titleLabel).offset(5.fit)
            make.height.equalTo(10.fit)
            make.top.equalTo(titleLabel.snp.bottom).offset(-5.fit)
        }
        
        describeLabel.snp.makeConstraints { make in
            make.right.equalTo(-32.fit)
            make.top.equalTo(titleLabel.snp.bottom).offset(14.fit)
            make.height.equalTo(18.fit)
        }

        arrowLineImgView.snp.makeConstraints { make in
            make.right.equalTo(-17.fit)
            make.top.equalTo(titleLabel.snp.bottom).offset(19.fit)
            make.height.equalTo(18.fit)
            make.width.equalTo(30.fit)
        }
        
        describeLineImgView.snp.makeConstraints { make in
            make.right.equalTo(arrowLineImgView.snp.left)
            make.height.equalTo(arrowLineImgView)
            make.centerY.equalTo(arrowLineImgView)
            make.width.equalTo(88.fit)
        }
        
        chatIcon.snp.makeConstraints { make in
            make.left.equalTo(16.fit)
            make.top.equalTo(describeLineImgView.snp.bottom).offset(17.5.fit)
            make.size.equalTo(CGSize(width: 25, height: 34).fit)
        }
        chatBoxImageView.snp.makeConstraints { make in
            make.left.equalTo(chatIcon.snp.right).offset(1.fit)
            make.top.equalTo(chatIcon.snp.top).offset(-9.5.fit)
            make.size.equalTo(CGSize(width: 198.fit, height: 46.fit))
        }
        chatLabel.snp.makeConstraints { make in
            make.left.equalTo(17.fit)
            make.top.equalTo(6.fit)
            make.bottom.equalTo(-6.fit)
            make.right.equalTo(-10.fit)
        }
        
        contentLabelContentView.snp.makeConstraints { make in
            make.left.equalTo(16.fit)
            make.right.equalTo(-16.fit)
            make.top.equalTo(chatBoxImageView.snp.bottom).offset(127.fit)
            make.height.equalTo(97.fit)
        }
        
        contentLabel.snp.makeConstraints { make in
            make.left.equalTo(16.fit)
            make.right.equalTo(-14.fit)
            make.top.equalTo(27.fit)
        }
        
        planImageView.snp.makeConstraints { make in
            make.centerX.equalTo(contentLabelContentView)
            make.bottom.equalTo(contentLabelContentView.snp.top).offset(18.fit)
            make.width.height.equalTo(128.fit)
        }
        
        planImageShadowView.snp.makeConstraints { make in
            make.edges.equalTo(planImageView)
        }
        
        layoutIfNeeded()
        contentLabelContentView.si.addShadowRoundCorner(ofColor: .adapterColor("#F4EAD5"), radius: 10, corner: 8.fit, offset: CGSize(width: 2.fit, height: 4.fit), opacity: 1.0)
    }
}

class ReadPlanShareView: ReadPlanShareBaseView {
    
    lazy var outputView = ReadPlanOutPutShareView().then { view in
        view.frame = UIScreen.main.bounds
    }

    var outputImage: UIImage? {
        return self.outputView.si.screenshotContainsBlurEffect()
    }

    override var shareModel: ShareModel? {
        didSet {
            self.outputView.shareModel = self.shareModel
            self.cardView.snp.updateConstraints { make in
                make.height.equalTo(self.finalHeight)
            }
        }
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        backgroundColor = .clear
        addSubview(cardView)
        cardView.snp.makeConstraints { maker in
            maker.leading.trailing.bottom.equalToSuperview()
            maker.height.equalTo(self.infoHeight
            )
        }
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    override func didMoveToSuperview() {
        super.didMoveToSuperview()
        guard let keyWindow = UIWindow.key else { return }
        keyWindow.insertSubview(outputView, at: 0)
        outputView.snp.makeConstraints { maker in
            maker.size.equalTo(ReadPlanShareBaseView.size)
            maker.center.equalToSuperview()
        }
    }

    override func removeFromSuperview() {
        outputView.removeFromSuperview()
        super.removeFromSuperview()
    }
}

internal class ReadPlanOutPutShareView: ReadPlanShareBaseView {
    let background = UIImageView().then { imageView in
        imageView.contentMode = .scaleAspectFill
        imageView.si.setOSSImage("ugc_plan_share_back")
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        addSubviews([background,cardView])
        background.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        cardView.snp.makeConstraints { make in
            make.left.equalTo(20.fit)
            make.right.equalTo(-20.fit)
            make.height.equalTo(self.infoHeight)
            make.centerY.equalToSuperview()
        }
    }
    
    override func layoutSubviews() {
        super.layoutSubviews()
        DebugLogTool.sprint("---")
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}
