
import UIKit
import Toast_Swift
import AVFoundation



// MARK: - 全局通用提示样式
func QToast(message: String) {
    if message == "ok" { return }
    if message.lowercased() != "unauthorized" { //IMSDK 在异常登录情况下，会抛出消息"Unauthorized"
        DispatchQueue.main.async {
            var messageStyle = ToastManager.shared.style
            messageStyle.messageAlignment = .center
            AppDelegate.instance.window?.makeToast(message, position: .center, style: messageStyle)
        }
    }
}

// MARK: - 延迟在主线程运行
func delayToMainThread(_ delay:Double, closure:@escaping ()->()) {
    DispatchQueue.main.asyncAfter (
        deadline: DispatchTime.now() + Double(Int64(delay * Double(NSEC_PER_SEC))) / Double(NSEC_PER_SEC), execute: closure)
}

// MARK: - UIView转UIImage
func getImageFromView(view: UIView) -> UIImage {
    UIGraphicsBeginImageContextWithOptions(view.size, false, UIScreen.main.scale)
    let context = UIGraphicsGetCurrentContext()
    view.layer.render(in: context!)
    let image = UIGraphicsGetImageFromCurrentImageContext()
    UIGraphicsEndImageContext()
    return image!
}

// MARK: - 颜色生成图片
func createImage(_ color: UIColor) -> UIImage{
    let rect = CGRect.init(x: 0.0, y: 0.0, width: 1.0, height: 1.0)
    UIGraphicsBeginImageContext(rect.size)
    let context = UIGraphicsGetCurrentContext()
    context?.setFillColor(color.cgColor)
    context?.fill(rect)
    let image = UIGraphicsGetImageFromCurrentImageContext()
    UIGraphicsEndImageContext()
    return image!
}

// MARK: - 扫描图片获取码内容
func scanImage(_ image: UIImage) -> String {
    let ciImage: CIImage = CIImage(image: image)!
    
    let context = CIContext(options: nil)
    
    let detector = CIDetector(ofType: CIDetectorTypeQRCode, context: context, options: [CIDetectorAccuracy: CIDetectorAccuracyHigh])
    
    let features = detector?.features(in: ciImage)
    
    for feature in features as! [CIQRCodeFeature] {
        return feature.messageString ?? ""
    }
    return ""
}

/// 圆角设置
///
/// - Parameters:
///   - view: 需要设置的控件
///   - corner: 哪些圆角
///   - radii: 圆角半径
/// - Returns: layer图层
func configRectCorner(view: UIView, corner: UIRectCorner, radii: CGSize) -> CALayer {
    
    let maskPath = UIBezierPath.init(roundedRect: view.bounds, byRoundingCorners: corner, cornerRadii: radii)
    
    let maskLayer = CAShapeLayer()
    maskLayer.frame = view.bounds
    maskLayer.path = maskPath.cgPath
    
    return maskLayer
}

///检测是否有相机权限
func hasCameraPermission() -> Bool {
    let authStatus = AVCaptureDevice.authorizationStatus(for: AVMediaType.video)
    return authStatus != .restricted && authStatus != .denied
}
///提示开启相机权限
func oepnCameraPermission() {
    let alertController = UIAlertController(title: "相机访问受限",
                                              message: "开启相机权限才能扫描二维码哦",
                                              preferredStyle: .alert)
       
      let cancelAction = UIAlertAction(title:"取消", style: .cancel, handler:nil)
       
      let settingsAction = UIAlertAction(title:"去开启", style: .default, handler: {
          (action) -> Void in
        let url = URL(string: UIApplication.openSettingsURLString)
          if let url = url, UIApplication.shared.canOpenURL(url) {
              if #available(iOS 10, *) {
                  UIApplication.shared.open(url, options: [:],
                                            completionHandler: {
                                              (success) in
                  })
              } else {
                 UIApplication.shared.openURL(url)
              }
          }
      })
       
      alertController.addAction(cancelAction)
      alertController.addAction(settingsAction)
       
     NSObject.getCurrentVC()?.present(alertController, animated: true, completion: nil)
}


