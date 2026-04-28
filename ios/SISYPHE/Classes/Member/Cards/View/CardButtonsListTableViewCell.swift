//
//  CardButtonsListTableViewCell.swift
//  SISYPHE
//
//  Created by 张传海 on 2023/2/22.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//


import class SiSYPHEBase.BaseCell
import let SiSYPHEBase.QWidthScreen
import UIKit

class CardButtonsListTableViewCell: BaseCell {
    
    /// 按钮点击回调
    var btClickBlock:((CardDetailPopType) -> Void)?
    
    ///按钮宽度
    let itemWidth = QWidthScreen/2.0 - 21
    
    ///按钮类型
    var popList: [CardDetailPopType] = [.record] {
        didSet{
            initViews()
        }
    }
    ///按钮数组
    var popButtons: [CardButton] = [CardButton]()
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.backgroundColor = UIColor.clear
        self.selectionStyle = .none
        self.clipsToBounds = true
        
    }
    
    func initViews() {
        
        _ = popButtons.map({ $0.removeFromSuperview() })
        popButtons.removeAll()
        for type in popList {
            let button = setupBts(type: type)
            let space: CGFloat = 8.0 * CGFloat((popButtons.count/2 + 1))
            let top = space + CGFloat(popButtons.count/2) * 40.fit
            popButtons.append(button)
            button.snp.makeConstraints { make in
                make.size.equalTo(CGSize(width: itemWidth, height: 40.fit))
                if popButtons.count % 2 == 1 {
                    make.left.equalToSuperview().offset(16)
                } else {
                    make.right.equalToSuperview().inset(16)
                }
                make.top.equalToSuperview().offset(top)
                if popButtons.count == popList.count {
                    //最后一个按钮
                    make.bottom.equalToSuperview().inset(8)
                }
            }
        }
        
    }
    
    func setupBts(type: CardDetailPopType) -> CardButton {
        let recordBt = CardButton().then { button in
            button.titleLabel?.font = .xRegular(12)
            button.setTitleColor(.black, for: .normal)
            button.backgroundColor = .white
            button.si.viewRadius(4)
            button.popType = type
            button.addTarget(self, action: #selector(btTouchUp(_:)), for: .touchUpInside)
        }
        switch type {
        case .changePwd: // 修改密码
            recordBt.setTitle(" 修改密码", for: .normal)
            recordBt.setImage(R.image.card_changepwd(), for: .normal)
        case .forgetPwd:// 忘记密码
            recordBt.setTitle(" 忘记密码", for: .normal)
            recordBt.setImage(R.image.card_forgot(), for: .normal)
        case .unlock:// 解除锁定
            recordBt.setTitle(" 解除锁定", for: .normal)
            recordBt.setImage(R.image.card_unbund(), for: .normal)
        case .loss: // 挂失
            recordBt.setTitle(" 挂失", for: .normal)
            recordBt.setImage(R.image.card_lock(), for: .normal)
        case .unloss: // 解除挂失
            recordBt.setTitle(" 解除挂失", for: .normal)
            recordBt.setImage(R.image.card_unbund(), for: .normal)
        case .unbound:// 解除绑定
            recordBt.setTitle(" 解除绑定", for: .normal)
            recordBt.setImage(R.image.card_unbund(), for: .normal)
        case .record: // 操作记录查询
            recordBt.setTitle(" 操作记录查询", for: .normal)
            recordBt.setImage(R.image.card_operation(), for: .normal)
        case .openFamily:
            recordBt.setTitle(" 赠送亲情卡", for: .normal)
            recordBt.setImage(R.image.open_card_oper(), for: .normal)
        case .changeLimit:
            recordBt.setTitle(" 修改每日消费限额", for: .normal)
            recordBt.setImage(R.image.open_card_oper(), for: .normal)
        case .reSign:
            recordBt.setTitle(" 注销", for: .normal)
            recordBt.setImage(R.image.card_detail_resign(), for: .normal)
        default: break
        }
        contentView.addSubview(recordBt)
        return recordBt
    }
    
    @objc func btTouchUp(_ button: CardButton) {
        btClickBlock?(button.popType ?? .record)
    }
    
}

class CardButton: NoHighlightButton {
    ///按钮类型
    var popType: CardDetailPopType?
}
