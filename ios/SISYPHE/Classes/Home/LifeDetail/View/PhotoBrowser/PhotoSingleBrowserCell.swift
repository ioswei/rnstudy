//
//  PhotoSingleBrowserCell.swift
//  SISYPHE
//
//  Created by AWL on 2020/10/16.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//  图书详情放大图

import class SiSYPHEBase.DebugLogTool
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QWidthScreen
import UIKit
import Kingfisher


class PhotoSingleBrowserCell: UICollectionViewCell {

    var placeholderImage: UIImage?

    var picURL: String? {
        didSet {
            guard let picURL = picURL else { return }
            setupContent(picURL: picURL)
        }
    }
    weak var delegate: PhotoBrowserViewCellDelegate?
    // MARK: - 懒加载属性
    private lazy var scrollView = UIScrollView().then {
        $0.maximumZoomScale = QHeightScreen / QWidthScreen
        $0.minimumZoomScale = 1
        $0.delegate = self
    }
    private lazy var progressView = PhotoProgressView().then {
        $0.isHidden = true
        $0.backgroundColor = UIColor.clear
    }
    lazy var imageView  = UIImageView().then {
        $0.contentMode = .scaleAspectFill
        $0.clipsToBounds = true
        $0.isUserInteractionEnabled = true
    }

    lazy var photoSheet = PhotoSaveSheet().then { (view) in
        view.resultBlock = { [weak self] (images) in
            guard let self = self, let image = (images as? [UIImage])?.first else { return }
        }
    }

    // MARK: - 构造函数
    override init(frame: CGRect) {
        super.init(frame: frame)
        setupUI()
    }

    required init?(coder aDecoder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

}

// MARK: - 私有方法
extension PhotoSingleBrowserCell {


    func setupContent(picURL: String) {

        progressView.isHidden = false
        var path = picURL
        if path.containsChineseCharacters {
            path = path.addingPercentEncoding(withAllowedCharacters: .urlQueryAllowed) ?? ""
        }
        var placeholder = R.image.pld_life_banner()!
        if let placeholderImage = self.placeholderImage {
            placeholder = placeholderImage
        }
        imageView.kf.setImage(
            with: URL(string: path), placeholder: placeholder, options: nil) { receivedSize, totalSize in
                self.progressView.progress = CGFloat(receivedSize) / CGFloat(totalSize)
            } completionHandler: { result in
                let image: UIImage = {
                    var image: UIImage?
                    switch result {
                    case .success(let imageResult):
                        image = imageResult.image
                    default:
                        image = placeholder
                    }
                    return image ?? UIImage()
                }()
                // 2.计算image实际的frame
                let width = UIScreen.main.bounds.width
                let height = width / image.size.width * image.size.height
                var originY: CGFloat = 0
                if height > UIScreen.main.bounds.height {
                    originY = 0
                } else {
                    originY = (UIScreen.main.bounds.height - height) * 0.5
                }
                self.imageView.frame = CGRect(x: 0, y: originY, width: width, height: height)
            }
        // 5.设置scrollView的contentSize
        scrollView.contentSize = CGSize(width: 0, height: height)
    }

    private func setupUI() {
        // 1.添加子控件
        contentView.addSubview(scrollView)
        contentView.addSubview(progressView)
        scrollView.addSubview(imageView)

        // 2.设置子控件frame
        scrollView.frame = contentView.bounds
        progressView.bounds = CGRect(x: 0, y: 0, width: 50, height: 50)
        progressView.center = CGPoint(x: UIScreen.main.bounds.width * 0.5, y: UIScreen.main.bounds.height * 0.5)

        // 4.监听imageView的点击

        let doubleTapGes = UITapGestureRecognizer(target: self, action: #selector(doubleTapImageViewClick(tapGes:)))
        doubleTapGes.numberOfTapsRequired = 2
        scrollView.addGestureRecognizer(doubleTapGes)

        let tapGes = UITapGestureRecognizer(target: self, action: #selector(tapImageViewClick))
        tapGes.numberOfTapsRequired = 1
        tapGes.require(toFail: doubleTapGes)
        contentView.addGestureRecognizer(tapGes)

        let longPressGes = UILongPressGestureRecognizer.init(target: self, action: #selector(longPressGestureClick(recognizer:)))
        longPressGes.minimumPressDuration = 0.5
        contentView.addGestureRecognizer(longPressGes)
        tapGes.require(toFail: longPressGes)

    }

    @objc func tapImageViewClick() {
        delegate?.imageViewClick()
    }

    @objc func longPressGestureClick(recognizer: UILongPressGestureRecognizer) {
        if recognizer.state == .began {

            self.photoSheet.show()

            self.photoSheet.resultBlock = { (indexPath) in
                if let indexPath = indexPath as? IndexPath {
                    if  indexPath.section == 0 && indexPath.row == 0 {
                        self.savePhoto()
                    }
                }
            }
        }
    }

    func savePhoto() {
        if let picURL = picURL, picURL.count > 0 {
            UIImageWriteToSavedPhotosAlbum(imageView.image ?? UIImage(), self, #selector(save(image:didFinishSavingWithError:contextInfo:)), nil)
        } else {
            QToast(message: "图片不存在,无法保存")
        }
    }

    @objc func save(image: UIImage, didFinishSavingWithError: NSError?, contextInfo: AnyObject) {
        if didFinishSavingWithError == nil {
            QToast(message: "保存到相册成功")
        } else {
            QToast(message: "保存到相册失败")
        }
    }
}

// MARK: - 事件监听
extension PhotoSingleBrowserCell: UIScrollViewDelegate {

    func viewForZooming(in scrollView: UIScrollView) -> UIView? {
        return imageView
    }
    func scrollViewDidZoom(_ scrollView: UIScrollView) {
        setPictoCenter()
    }

    /*
     1.进入界面原始状态为image居中显示
     2.当scale==1时，双击放大图片到：高度等于屏幕高度，同时等比缩放宽度，放大后，竖直方向不可滚动，水平可以
     3.当scale>1时，双击复原
     4.捏合手势缩放后，zoomScale在min与max之间，这时保持imageView竖直居中
     */
    @objc func doubleTapImageViewClick(tapGes: UITapGestureRecognizer) {

        let currScale = scrollView.zoomScale
        let minScale = scrollView.minimumZoomScale
        let maxScale = scrollView.maximumZoomScale
        var goalScale: CGFloat = 0.0

        if currScale == minScale {
            goalScale = maxScale
        } else {
            goalScale = minScale
        }

        if currScale == goalScale {
            return
        }

        let touchPoint = tapGes.location(in: self.imageView)
        let xsize = scrollView.width / goalScale
        let ysize = scrollView.height / goalScale
        let orginX = touchPoint.x - xsize/2
        let orginY = touchPoint.y - ysize/2

        scrollView.zoom(to: CGRect(x: orginX, y: orginY, width: xsize, height: ysize), animated: true)

        DebugLogTool.sprint(CGRect(x: orginX, y: orginY, width: xsize, height: ysize))

    }

    //通过方法zoomToRect来缩放时，这个方法只会调用一次，调用时间点在scrollViewWillBeginZooming之后，scrollViewDidEndZooming之前
    //使用双指捏合手势缩放中，这个方法会一直调用,缩放中,scrollView的contentSize会变化,即放大缩小
    //如果内容宽(高)小于scrollView宽(高),内容以scrollView宽(高)为准居中
    //如果内容宽(高)大于scrollView宽(高),内容从x=0(y=0)开始
    //如此便达到了,内容任一方向小于父容器时,居中该方向,
    //大于父容器时,内容占满该方向
    func setPictoCenter() {
        let widthIsSmall = imageView.width < scrollView.width
        let heightIsSmall = imageView.height < scrollView.height
        if widthIsSmall {
            imageView.centerX = scrollView.centerX
        } else {
            imageView.left = 0
        }

        if heightIsSmall {
            imageView.centerY = scrollView.centerY
        } else {
            imageView.top = 0
        }
        DebugLogTool.sprint(scrollView)
    }

}
