//
//  NewBookPreviewView.swift
//  SISYPHE
//
//  Created by blank on 2023/3/23.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import Kingfisher


class NewBookPreviewView: UIView {

    var bigSize:CGSize = CGSize(width: 112.fit*3, height: 168.fit*3)

    var smallSize:CGSize {
        get {
            return CGSize(width: self.bigSize.width/2, height: self.bigSize.height/2)
        }
    }
    
    var imageArray:[Any] = [] {
        didSet {
            setUpUI()
        }
    }
    
    var imageViewArray:[NewBookPreviewImageView] = [NewBookPreviewImageView]()
        
    var imgaeBlock:((UIImage?) -> Void)?
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.backgroundColor = .white
        
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    private func setUpUI() {
        if imageArray.count == 1 {
            let view = self.addImage(rows: 1, columns: 1)
            self.addSubview(view)
            view.snp.makeConstraints { make in
                make.size.equalTo(self.bigSize)
                make.top.bottom.left.right.equalTo(self)
            }
        } else if imageArray.count == 2 {
            let view = self.addImage(rows: 1, columns: 2)
            self.addSubview(view)
            view.snp.makeConstraints { make in
                make.size.equalTo(CGSize(width: self.bigSize.width*2, height: self.bigSize.height))
                make.top.bottom.left.right.equalTo(self)
            }
        } else if imageArray.count == 3 {
            let view = self.addImage(rows: 1, columns: 3)
            self.addSubview(view)
            view.snp.makeConstraints { make in
                make.size.equalTo(CGSize(width: self.bigSize.width*3, height: self.bigSize.height))
                make.top.bottom.left.right.equalTo(self)
            }
        } else if imageArray.count == 4 {
            let view = self.addImage(rows: 2, columns: 2)
            self.addSubview(view)
            view.snp.makeConstraints { make in
                make.size.equalTo(CGSize(width: self.bigSize.width*2, height: self.bigSize.height*2))
                make.top.bottom.left.right.equalTo(self)
            }
        }  else if imageArray.count == 5 {
            let leftView = self.addImage(rows: 1, columns: 1)
            self.addSubview(leftView)
            leftView.snp.makeConstraints { make in
                make.size.equalTo(self.bigSize)
                make.top.bottom.left.equalTo(self)
            }
            let rightView = self.addImage(rows: 2, columns: 2)
            self.addSubview(rightView)
            rightView.snp.makeConstraints { make in
                make.top.bottom.equalTo(self)
                make.size.equalTo(leftView.snp.size)
                make.left.equalTo(leftView.snp.right)
                make.right.equalTo(0)
            }
        }  else if imageArray.count == 6 {
            let view = self.addImage(rows: 2 , columns: 3)
            self.addSubview(view)
            view.snp.makeConstraints { make in
                make.size.equalTo(CGSize(width: self.smallSize.width*3, height: self.smallSize.height*2))
                make.top.bottom.left.right.equalTo(self)
            }
        }  else if imageArray.count == 7 {//
            let topView = self.addImage(rows: 1, columns: 1)
            self.addSubview(topView)
            topView.snp.makeConstraints { make in
                make.size.equalTo(self.bigSize)
                make.top.left.equalTo(self)
            }
            let topRightView = self.addImage(rows: 2, columns: 2)
            self.addSubview(topRightView)
            topRightView.snp.makeConstraints { make in
                make.size.equalTo(topView.snp.size)
                make.top.equalTo(topView.snp.top)
                make.left.equalTo(topView.snp.right)
                make.right.equalTo(self.snp.right)
            }
            let bottomView = self.addImage(rows: 1, columns: 2)
            self.addSubview(bottomView)
            bottomView.snp.makeConstraints { make in
                make.width.equalTo(topView).multipliedBy(2)
                make.height.equalTo(topView)
                make.top.equalTo(topView.snp.bottom)
                make.right.left.bottom.equalTo(self)
            }
        } else if imageArray.count == 8 {
            let topView = self.addImage(rows: 1, columns: 1)
            self.addSubview(topView)
            topView.snp.makeConstraints { make in
                make.size.equalTo(self.bigSize)
                make.top.left.equalTo(self)
            }
            let topRightView = self.addImage(rows: 2, columns: 2)
            self.addSubview(topRightView)
            topRightView.snp.makeConstraints { make in
                make.size.equalTo(topView.snp.size)
                make.top.equalTo(topView)
                make.left.equalTo(topView.snp.right)
                make.right.equalTo(self)
            }
            let bottomView = self.addImage(rows: 1, columns: 3)
            self.addSubview(bottomView)
            bottomView.snp.makeConstraints { make in
                make.height.equalTo(topView.snp.height).multipliedBy(CGFloat(2.0/3.0))
                make.top.equalTo(topView.snp.bottom)
                make.right.left.bottom.equalTo(self)
            }
        } else if imageArray.count == 9 {
            let view = self.addImage(rows: 3, columns: 3)
            self.addSubview(view)
            view.snp.makeConstraints { make in
                make.size.equalTo(CGSize(width: self.smallSize.width*3, height: self.smallSize.height*3))
                make.edges.equalTo(UIEdgeInsets.zero)
            }
        } else if imageArray.count == 10 {
            let topView = self.addImage(rows: 1, columns: 1)
            self.addSubview(topView)
            topView.snp.makeConstraints { make in
                make.size.equalTo(self.bigSize)
                make.top.left.equalTo(self)
            }
            let topRightView = self.addImage(rows: 2, columns: 2)
            self.addSubview(topRightView)
            topRightView.snp.makeConstraints { make in
                make.size.equalTo(topView.snp.size)
                make.top.equalTo(topView)
                make.left.equalTo(topView.snp.right)
                make.right.equalTo(0)
            }
            let bottomLeftView = self.addImage(rows: 2, columns: 2)
            self.addSubview(bottomLeftView)
            bottomLeftView.snp.makeConstraints { make in
                make.size.equalTo(topView)
                make.top.equalTo(topView.snp.bottom)
                make.left.equalTo(self.snp.left)
                make.bottom.equalTo(self.snp.bottom)
            }
            let bottomRightView = self.addImage(rows: 1, columns: 1)
            self.addSubview(bottomRightView)
            bottomRightView.snp.makeConstraints { make in
                make.size.equalTo(topView)
                make.top.equalTo(bottomLeftView.snp.top)
                make.right.equalTo(self.snp.right)
                make.bottom.equalTo(self.snp.bottom)
                make.left.equalTo(bottomLeftView.snp.right)
            }
        }
        self.layoutSubviews()
        
        let uploadGroup = DispatchGroup()
        var isSucc = true

        for (index, itme) in imageArray.enumerated() {
            if index > self.imageViewArray.count-1 {
                return
            }
            if let itme = itme as? GoodsResultModel {
                uploadGroup.enter()
                self.imageViewArray[index].bookImageView.kf.setImage(
                    with: URL(string: itme.appImgUrl),
                    placeholder: R.image.store_goods_pld(),
                    completionHandler: { result in
                        switch result {
//                        case .success(let imageResult):
//                            let image = imageResult.image
                        default:
                            if let appImgUrl = itme.appImgUrl {
                                if !appImgUrl.isEmpty {
                                    isSucc = false
                                }
                            }
                            break
                        }
                        uploadGroup.leave()
                    }
                )
                self.imageViewArray[index].bookImageView.contentMode = .scaleAspectFill
            } else if let itme = itme as? NewBookListModel {
                self.imageViewArray[index].bookImageView.image = itme.image
                self.imageViewArray[index].bookImageView.contentMode = .scaleAspectFill
            }
        }
        
        uploadGroup.notify(queue: .main) {
            if isSucc {
                self.imgaeBlock?(self.handelImage())
            } else {
                self.imgaeBlock?(nil)
            }
        }
    }
    
    private func addImage(rows: Int, columns:Int) ->UIView {
        
        let bgView = UIView()
        bgView.backgroundColor = .white
        
        let count = rows*columns
        if count == 0 {
            return bgView
        }
        
        var lastView:UIView?
        var topView:UIView?
        
        for index in 0 ..< count {
            let view = NewBookPreviewImageView(frame: .zero)
            view.backgroundColor = .white
            bgView.addSubview(view)
            view.snp.makeConstraints { make in
                if let lastView = lastView {
                    make.left.equalTo(lastView.snp.right)
                } else {
                    make.left.equalTo(0)
                }
                if let topView = topView {
                    make.top.equalTo(topView.snp.bottom)
                } else {
                    make.top.equalTo(0)
                }
                make.height.equalTo(bgView.snp.height).multipliedBy(1.0/CGFloat(rows))
                make.width.equalTo(bgView.snp.width).multipliedBy(1.0/CGFloat(columns))
            }
            
            if (index+1)%columns == 0 && index+1 >= columns{
                topView = view
                lastView = nil
            } else {
                lastView = view
            }
            imageViewArray.append(view)
        }
        return bgView
    }
    
    private func handelImage() ->UIImage? {
        //由于自动布局 使用一个view来获取bounds 使用强行布局获取view
        let view = UIView()
        view.backgroundColor = .white
        view.addSubview(self)
        view.isHidden = true
        self.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets.zero)
        }
        
        self.si.getCurrentVC()?.view.addSubview(view)
        view.snp.makeConstraints { make in
            make.center.equalToSuperview()
        }
        
        view.layoutSubviews()

        UIGraphicsBeginImageContextWithOptions(bounds.size, false, 0)
        guard let context = UIGraphicsGetCurrentContext() else { return nil }
        context.saveGState()
        layer.render(in: context)
        context.restoreGState()
        guard let image = UIGraphicsGetImageFromCurrentImageContext() else { return nil }
        UIGraphicsEndImageContext()
        return image
    }
    
}

class NewBookPreviewImageView: UIView {
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.addSubview(bookImageView)
        bookImageView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets.zero)
        }
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    lazy var bookImageView = UIImageView().then { imageView in
        imageView.backgroundColor = .white
        imageView.layer.masksToBounds = true
        imageView.isUserInteractionEnabled = false
    }
    
}
