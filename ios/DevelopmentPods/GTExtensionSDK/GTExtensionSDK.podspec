Pod::Spec.new do |s|
  s.name = "GTExtensionSDK"
  s.version = "2.5.5"
  s.summary = "个推:iOS APNs Extension SDK"
  s.homepage = "https://github.com/GetuiLaboratory/GTExtensionSDK-iOS-CocoaPods"
  s.license = "MIT"
  s.authors = { "个推" => "support@getui.com" }
  s.source = { :git => "https://github.com/GetuiLaboratory/GTExtensionSDK-iOS-CocoaPods.git", :tag => "2.5.5" }
  s.platform = :ios, "10.0"
  s.ios.vendored_frameworks = "GTExtensionSDK.framework"
  s.ios.weak_frameworks = "UserNotifications"
  s.ios.libraries = ["z", "sqlite3.0"]
  s.requires_arc = true
end
