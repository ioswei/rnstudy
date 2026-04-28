Pod::Spec.new do |s|
  s.name = "GTSDK"
  s.version = "2.6.4.0-noidfa"
  s.summary = "个推iOS SDK CocoaPods集成库"
  s.homepage = "https://github.com/GetuiLaboratory/getui-sdk-ios-cocoapods"
  s.license = "MIT"
  s.author = { "个推" => "support@getui.com" }
  s.platform = :ios, '13.0'
  s.source = { :git => 'https://github.com/your-username/GTSDK.git', :tag => s.version.to_s }
  s.vendored_frameworks = "GTSDK.framework"
  s.frameworks = [
    "SystemConfiguration",
    "CFNetwork",
    "CoreTelephony",
    "CoreLocation",
    "AVFoundation",
    "Security"
  ]
  s.weak_frameworks = [
    "UserNotifications",
    "AppTrackingTransparency"
  ]
  s.libraries = [
    "z",
    "sqlite3.0",
    "c++",
    "resolv"
  ]
  s.requires_arc = true
end
