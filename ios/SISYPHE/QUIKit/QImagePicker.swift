//
//  QZHImagePicker.swift
//  ShengAo
//
//  Created by 西西弗文化传播有限公司 on 2019/8/14.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//

import AVKit
import Photos
import PhotosUI
import class SiSYPHEBase.DebugLogTool
import typealias SiSYPHEBase.Function
import UIKit

typealias QImageSeletedResut = ([UIImage]) -> Void

class QImagePicker: NSObject, PHPickerViewControllerDelegate {
    static let share = QImagePicker()
    /// 图片结果返回
    private var resultBlock: QImageSeletedResut!
    /// 取消
    private var cancleBlock: (() -> Void)?
    public var photoSheetBlock: Function?

    /// 打开相机
    /// - Parameters:
    ///   - isFront: 是否前置
    ///   - isCrop: 是否裁剪
    ///   - result: 返回
    ///   - cancle: 取消
    public func openCamera(isFront: Bool = false, _ isCrop: Bool = true, result: @escaping QImageSeletedResut, _ cancle: (() -> Void)? = nil, _ denied: (() -> Void)? = nil) {
        resultBlock = result
        cancleBlock = cancle
        let status = AVCaptureDevice.authorizationStatus(for: .video)
        if status == .authorized {
            presentCamera(isFront, isCrop)
        } else if status == .denied {
            if denied != nil {
                denied?()
            }
            UIAlertController.show("您的相机权限未开启", "请在系统设置-隐私-相机中开启应用权限", "取消", "开启") { result in
                if !result {
                    UIApplication.shared.open(URL(string: UIApplication.openSettingsURLString)!)
                }
            }
        } else if status == .notDetermined {
            AVCaptureDevice.requestAccess(for: .video) { [weak self] state in
                guard let self = self else { return }
                if state {
                    DispatchQueue.main.async {
                        self.presentCamera(isFront, isCrop)
                    }
                }
            }
        }
    }

    public func photoSheetOpenCamera() {
        let status = AVCaptureDevice.authorizationStatus(for: .video)
        if status == .authorized {
            photoSheetBlock?()
        } else if status == .denied {
            UIAlertController.show("您的相机权限未开启", "请在系统设置-隐私-相机中开启应用权限", "取消", "开启") { result in
                if !result {
                    UIApplication.shared.open(URL(string: UIApplication.openSettingsURLString)!)
                }
            }
        } else if status == .notDetermined {
            AVCaptureDevice.requestAccess(for: .video) { [weak self] state in
                guard let self = self else { return }
                if state {
                    DispatchQueue.main.async {
                        self.photoSheetBlock?()
                    }
                }
            }
        }
    }

    /// 打开相机
    /// - Parameters:
    ///   - isFront: 前置
    ///   - isCrop: 裁剪
    private func presentCamera(_ isFront: Bool = false, _ isCrop: Bool = true) {
        let picker = UIImagePickerController()
        picker.modalPresentationStyle = .fullScreen
        picker.delegate = self
        if UIImagePickerController.isCameraDeviceAvailable(.rear) {
            picker.sourceType = .camera
            picker.allowsEditing = isCrop
            picker.cameraDevice = isFront ? .front : .rear
            delayToMainThread(0) {
                self.si.getCurrentVC()?.present(picker, animated: true, completion: nil)
            }
        } else {
            DebugLogTool.sprint("暂无相机权限")
        }
    }

    /// 打开相册
    /// - Parameters:
    ///   - maxCount: 选择数量
    ///   - isCrop: 是否裁剪
    ///   - result: 返回
    ///   - cancle: 取消
    public func openAlbum(_ maxCount: Int = 1, _ isCrop: Bool = true, result: @escaping QImageSeletedResut, _ cancle: (() -> Void)? = nil, _ denied: (() -> Void)? = nil) {
        resultBlock = result
        cancleBlock = cancle
        let status = PHPhotoLibrary.authorizationStatus()
        if status == .authorized {
            if maxCount == 1 {
                presentAlbm(isCrop)
            } else {
                multipleImages(maxCount)
            }
        } else if status == .denied {
            if denied != nil {
                denied?()
            }
            UIAlertController.show("您的相册权限未开启", "请在系统设置-隐私-照片中开启应用权限", "取消", "开启") { result in
                if !result {
                    UIApplication.shared.open(URL(string: UIApplication.openSettingsURLString)!)
                }
            }
        } else if status == .notDetermined {
            PHPhotoLibrary.requestAuthorization { [weak self] state in
                guard let self = self else { return }
                if state == .authorized {
                    DispatchQueue.main.async {
                        if maxCount == 1 {
                            self.presentAlbm(isCrop)
                        } else {
                            self.multipleImages(maxCount)
                        }
                    }
                }
            }
        }
    }

    public func photoSheetOpenAlbum() {
        let status = PHPhotoLibrary.authorizationStatus()
        if status == .authorized {
            photoSheetBlock?()
        } else if status == .denied {
            UIAlertController.show("您的相册权限未开启", "请在系统设置-隐私-照片中开启应用权限", "取消", "开启") { result in
                if !result {
                    UIApplication.shared.open(URL(string: UIApplication.openSettingsURLString)!)
                }
            }
        } else if status == .notDetermined {
            PHPhotoLibrary.requestAuthorization { [weak self] state in
                guard let self = self else { return }
                if state == .authorized {
                    DispatchQueue.main.async {
                        self.photoSheetBlock?()
                    }
                }
            }
        }
    }

    /// 打开系统相册，当只需要一张图片时打开的为系统相册
    /// - Parameter isCrop: 是否裁剪
    private func presentAlbm(_ isCrop: Bool = true) {
        DispatchQueue.main.async {
            let picker = UIImagePickerController()
            picker.delegate = self
            picker.allowsEditing = isCrop
            picker.modalPresentationStyle = .fullScreen
            if UIImagePickerController.isSourceTypeAvailable(.photoLibrary) {
                picker.sourceType = .photoLibrary
                delayToMainThread(0) {
                    self.si.getCurrentVC()?.present(picker, animated: true, completion: nil)
                }
            } else {
                DebugLogTool.sprint("暂无相册权限")
            }
        }
    }

    /// 打开第三方相册，当只多张图片时打开的为第三方相册
    /// - Parameter maxCount: 选择图片张数
    private func multipleImages(_ maxCount: Int) {
        var configuration = PHPickerConfiguration()
        configuration.selectionLimit = maxCount // 限制最多选择5张照片
        configuration.filter = .images // 只允许选择照片

        let picker = PHPickerViewController(configuration: configuration)
        picker.delegate = self
        self.si.getCurrentVC()?.present(picker, animated: true, completion: nil)
    }

    func picker(_ picker: PHPickerViewController, didFinishPicking results: [PHPickerResult]) {
        picker.dismiss(animated: true)
        
        guard results.count > 0 else {
            cancleBlock?()
            return
        }
        
        var images = [UIImage]()
        for result in results {
            result.itemProvider.loadObject(ofClass: UIImage.self) { [weak self] object, _ in
                guard let self = self, let image = object as? UIImage else {
                    return
                }

                images.append(image)
                if images.count == results.count {
                    self.resultBlock?(images)
                }
            }
        }
    }

    // 裁剪图片
    private func imageWithImageSimple(image: UIImage, scaledToSize newSize: CGSize) -> UIImage {
        var width: CGFloat!
        var height: CGFloat!
        if image.size.width / newSize.width >= image.size.height / newSize.height {
            width = newSize.width
            height = image.size.height / (image.size.width / newSize.width)
        } else {
            height = newSize.height
            width = image.size.width / (image.size.height / newSize.height)
        }
        let sizeImageSmall = CGSize(width: width, height: height)
        // DebugLogTool.sprint(sizeImageSmall)
        UIGraphicsBeginImageContext(sizeImageSmall)
        image.draw(in: CGRect(x: 0, y: 0, width: sizeImageSmall.width, height: sizeImageSmall.height))
        let newImage: UIImage = UIGraphicsGetImageFromCurrentImageContext()!
        UIGraphicsEndImageContext()
        return newImage
    }
}

extension QImagePicker: UIImagePickerControllerDelegate, UINavigationControllerDelegate {
    func imagePickerController(_ picker: UIImagePickerController, didFinishPickingMediaWithInfo info: [UIImagePickerController.InfoKey: Any]) {
        DispatchQueue.main.async {
            self.si.getCurrentVC()?.dismiss(animated: false, completion: nil)
            var image = info[.editedImage] as? UIImage
            if image == nil {
                image = info[.originalImage] as? UIImage
            }
            if let image = image {
                self.resultBlock?([image])
            } else {
                self.resultBlock?([])
            }
        }
    }

    func imagePickerControllerDidCancel(_ picker: UIImagePickerController) {
        if cancleBlock != nil {
            cancleBlock?()
        }
        delayToMainThread(0) {
            picker.dismiss(animated: false, completion: nil)
        }
    }
}
