Pod::Spec.new do |s|
    s.name         = 'SiSYPHEOCLegacy'
    s.version      = '1.0.0'
    s.summary      = 'A brief description of SiSYPHEOCLegacy.'
    s.description  = <<-DESC
                                     More detailed description of SiSYPHEOCLegacy.
                                     You can use multiple lines here.
                                     DESC
    s.homepage     = 'https://github.com/your-username/SiSYPHEOCLegacy'
    s.author       = { 'Your Name' => 'your-email@example.com' }
    s.source       = { :git => 'https://github.com/your-username/SiSYPHEOCLegacy.git', :tag => s.version.to_s }
    s.platform     = :ios, '13.0'
    s.source_files = 'Classes/**/*.{h,m,swift}'
    s.frameworks   = 'UIKit', 'Foundation'
    s.static_framework = true
    s.dependency 'FSCalendar'
    s.dependency 'AMap3DMap'
    s.dependency 'AMapSearch'
    s.dependency 'AMapLocation'
    s.pod_target_xcconfig = { 'DEFINES_MODULE' => 'YES'}
end