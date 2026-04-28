Pod::Spec.new do |s|
  s.name = "AlipaySDK-iOS"
  s.version = "15.8.8"
  s.summary = "支付宝官方SDK"
  s.homepage = "https://open.alipay.com/platform/home.htm"
  s.license = { :type => "MIT", :file => "LICENSE" }
  s.authors = { "shanjia" => "shanjia.gxd@antfin.com" }
  s.platform = :ios, '13.0'
  s.source = { :git => 'https://github.com/your-username/AlipaySDK-iOS.git', :tag => s.version.to_s }
  s.vendored_frameworks = "AlipaySDK.framework"
  s.resources = "AlipaySDK.bundle"
  s.frameworks = [
    "UIKit",
    "Foundation",
    "CFNetwork",
    "SystemConfiguration",
    "QuartzCore",
    "CoreGraphics",
    "CoreMotion",
    "CoreTelephony",
    "CoreText",
    "WebKit"
  ]
  s.libraries = [
    "c++",
    "z"
  ]
  s.pod_target_xcconfig = { "EXCLUDED_ARCHS[sdk=iphonesimulator*]" => "arm64", "VALID_ARCHS" => "x86_64 armv7 arm64" }
  s.user_target_xcconfig = { "EXCLUDED_ARCHS[sdk=iphonesimulator*]" => "arm64" }
end
