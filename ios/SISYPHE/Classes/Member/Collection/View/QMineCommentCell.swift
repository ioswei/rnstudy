//
//  QMineCommentCell.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2020/4/27.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import func SiSYPHEBase.RGB
import func SiSPHEBase.RGB
import UIKit

class QMineCommentCell: UITableViewCell {
    @IBOutlet weak var headerImg: UIImageView!
    @IBOutlet weak var nameLab: UILabel!
    @IBOutlet weak var dateLab: UILabel!
    @IBOutlet weak var contentLab: UILabel!
    @IBOutlet weak var grayView: UIView!
    @IBOutlet weak var grayLab: UILabel!
    @IBOutlet weak var grayLabTop: NSLayoutConstraint!
    @IBOutlet weak var grayLabBottom: NSLayoutConstraint!
    @IBOutlet weak var grayViewBottom: NSLayoutConstraint!
    
    var commentModel:QMineCommentListModel?{
        didSet {
            //填充数据
            if commentModel?.state == 1 {
                //我评论了文章，没有灰色部分
                headerImg.loadImagePath(path: commentModel?.avatar, placeholder: R.image.pld_avatar_male())
                nameLab.text = commentModel?.name
                dateLab.text = commentModel?.createTime
                if commentModel?.available == 0 || commentModel?.isDeleted == 1 {
                    //已经删除或者下架了
                    contentLab.text = "该评论已被删除"
                    contentLab.textColor = RGB(153, 153, 153)
                } else {
                    contentLab.text = commentModel?.content
                    contentLab.textColor = RGB(51, 51, 51)
                }
                
                //没有底部文字的需要隐藏灰色部分
                grayLabTop.constant = 0
                grayLabBottom.constant = 0
                grayViewBottom.constant = 1
                self.grayView.isHidden = true
            } else if commentModel?.state == 2 {
                //我评论的了别人的评论
                headerImg.loadImagePath(path: commentModel?.avatar, placeholder: R.image.pld_avatar_male())
                nameLab.text = commentModel?.name
                dateLab.text = commentModel?.createTime
                contentLab.text = commentModel?.content
                
                if commentModel?.available == 0 || commentModel?.isDeleted == 1 {
                    //已经删除或者下架了
                    contentLab.text = "该评论已被删除"
                    contentLab.textColor = RGB(153, 153, 153)
                } else {
                    contentLab.text = commentModel?.content
                    contentLab.textColor = RGB(51, 51, 51)
                }
                
                let astr = NSMutableAttributedString(string: "")
                let astr1 = NSAttributedString(string: commentModel?.otherName ?? "", attributes: [NSAttributedString.Key.foregroundColor: RGB(153, 153, 153), NSAttributedString.Key.font: UIFont.xRegular12])
                let astr2 = NSAttributedString(string: " 的评论：", attributes: [NSAttributedString.Key.foregroundColor: RGB(153, 153, 153), NSAttributedString.Key.font: UIFont.xRegular12])
                
                if commentModel?.otherAvailable == 0 || commentModel?.otherIsDeleted == 1 {
                    //已经删除或者下架了
                    let astr3 = NSAttributedString(string: "该评论已被删除", attributes: [NSAttributedString.Key.foregroundColor: RGB(153, 153, 153), NSAttributedString.Key.font: UIFont.xRegular12])
                    astr.append(astr1)
                    astr.append(astr2)
                    astr.append(astr3)
                    grayLab.attributedText = astr
                } else {
                    let astr3 = NSAttributedString(string: commentModel?.otherContent ?? "", attributes: [NSAttributedString.Key.foregroundColor: RGB(102, 102, 102), NSAttributedString.Key.font: UIFont.xRegular12])
                    astr.append(astr1)
                    astr.append(astr2)
                    astr.append(astr3)
                    grayLab.attributedText = astr
                }
                
                
                
                grayLabTop.constant = 12
                grayLabBottom.constant = 12
                grayViewBottom.constant = 12
                self.grayView.isHidden = false
            } else {
                //别人回复了我的评论
                headerImg.loadImagePath(path: commentModel?.avatar, placeholder: R.image.pld_avatar_male())
                nameLab.text = commentModel?.name
                dateLab.text = commentModel?.createTime
                
                if commentModel?.available == 0 || commentModel?.isDeleted == 1 {
                    //已经删除或者下架了
                    contentLab.text = "该评论已被删除"
                    contentLab.textColor = RGB(153, 153, 153)
                } else {
                    contentLab.text = commentModel?.content
                    contentLab.textColor = RGB(51, 51, 51)
                }
                
                let astr = NSMutableAttributedString(string: "")
                let astr1 = NSAttributedString(string: commentModel?.otherName ?? "", attributes: [NSAttributedString.Key.foregroundColor: RGB(153, 153, 153), NSAttributedString.Key.font: UIFont.xRegular12])
                let astr2 = NSAttributedString(string: " 的评论：", attributes: [NSAttributedString.Key.foregroundColor: RGB(153, 153, 153), NSAttributedString.Key.font: UIFont.xRegular12])
                
                if commentModel?.otherAvailable == 0 || commentModel?.otherIsDeleted == 1 {
                    //已经删除或者下架了
                    let astr3 = NSAttributedString(string: "该评论已被删除", attributes: [NSAttributedString.Key.foregroundColor: RGB(153, 153, 153), NSAttributedString.Key.font: UIFont.xRegular12])
                    astr.append(astr1)
                    astr.append(astr2)
                    astr.append(astr3)
                    grayLab.attributedText = astr
                } else {
                    let astr3 = NSAttributedString(string: commentModel?.otherContent ?? "", attributes: [NSAttributedString.Key.foregroundColor: RGB(102, 102, 102), NSAttributedString.Key.font: UIFont.xRegular12])
                    astr.append(astr1)
                    astr.append(astr2)
                    astr.append(astr3)
                    grayLab.attributedText = astr
                }
                
                grayLabTop.constant = 12
                grayLabBottom.constant = 12
                grayViewBottom.constant = 12
                self.grayView.isHidden = false
            }
        }
    }
    
    var likeModel:QMineLikeListModel?{
        didSet {
            //填充数据
            if likeModel?.state == 1 {
                //我给别人的评论点赞了
                headerImg.loadImagePath(path: likeModel?.thumbsUpUserAvatar, placeholder: R.image.pld_avatar_male())
                nameLab.text = likeModel?.thumbsUpUserName
                dateLab.text = likeModel?.createTime
                contentLab.text =  "我赞了下面的评论"
                
                let astr = NSMutableAttributedString(string: "")
                let astr1 = NSAttributedString(string: likeModel?.commentUserName ?? "", attributes: [NSAttributedString.Key.foregroundColor: RGB(153, 153, 153), NSAttributedString.Key.font: UIFont.xRegular12])
                let astr2 = NSAttributedString(string: " 的评论：", attributes: [NSAttributedString.Key.foregroundColor: RGB(153, 153, 153), NSAttributedString.Key.font: UIFont.xRegular12])
                
                if likeModel?.available == 0 || likeModel?.isDeleted == 1 {
                    //已经删除或者下架了
                    let astr3 = NSAttributedString(string: "该评论已被删除", attributes: [NSAttributedString.Key.foregroundColor: RGB(153, 153, 153), NSAttributedString.Key.font: UIFont.xRegular12])
                    astr.append(astr1)
                    astr.append(astr2)
                    astr.append(astr3)
                    grayLab.attributedText = astr
                } else {
                    let astr3 = NSAttributedString(string: likeModel?.content ?? "", attributes: [NSAttributedString.Key.foregroundColor: RGB(102, 102, 102), NSAttributedString.Key.font: UIFont.xRegular12])
                    astr.append(astr1)
                    astr.append(astr2)
                    astr.append(astr3)
                    grayLab.attributedText = astr
                }
                
            } else {
                //别人给我的评论点赞了
                headerImg.loadImagePath(path: likeModel?.thumbsUpUserAvatar, placeholder: R.image.pld_avatar_male())
                nameLab.text = likeModel?.thumbsUpUserName
                dateLab.text = likeModel?.createTime
                contentLab.text =  "赞了我的评论"
                
                let astr = NSMutableAttributedString(string: "")
                let astr1 = NSAttributedString(string: likeModel?.commentUserName ?? "", attributes: [NSAttributedString.Key.foregroundColor: RGB(153, 153, 153), NSAttributedString.Key.font: UIFont.xRegular12])
                let astr2 = NSAttributedString(string: " 的评论：", attributes: [NSAttributedString.Key.foregroundColor: RGB(153, 153, 153), NSAttributedString.Key.font: UIFont.xRegular12])
                
                if likeModel?.available == 0 || likeModel?.isDeleted == 1 {
                    //已经删除或者下架了
                    let astr3 = NSAttributedString(string: "该评论已被删除", attributes: [NSAttributedString.Key.foregroundColor: RGB(153, 153, 153), NSAttributedString.Key.font: UIFont.xRegular12])
                    astr.append(astr1)
                    astr.append(astr2)
                    astr.append(astr3)
                    grayLab.attributedText = astr
                } else {
                    let astr3 = NSAttributedString(string: likeModel?.content ?? "", attributes: [NSAttributedString.Key.foregroundColor: RGB(102, 102, 102), NSAttributedString.Key.font: UIFont.xRegular12])
                    astr.append(astr1)
                    astr.append(astr2)
                    astr.append(astr3)
                    grayLab.attributedText = astr
                }
                
            }
        }
    }
    
    override func awakeFromNib() {
        super.awakeFromNib()
        
    }

}
