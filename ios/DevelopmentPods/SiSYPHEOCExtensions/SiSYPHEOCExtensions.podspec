Pod::Spec.new do |s|
    s.name         = 'SiSYPHEOCExtensions'
    s.version      = '1.0.0'
    s.summary      = 'A brief description of SiSYPHEOCExtensions.'
    s.description  = <<-DESC
                                     More detailed description of SiSYPHEOCExtensions.
                                     You can use multiple lines here.
                                     DESC
    s.homepage     = 'https://github.com/your-username/SiSYPHEOCExtensions'
    s.author       = { 'Your Name' => 'your-email@example.com' }
    s.source       = { :git => 'https://github.com/your-username/SiSYPHEOCExtensions.git', :tag => s.version.to_s }
    s.platform     = :ios, '13.0'
    s.source_files = 'Classes/**/*.{h,m,swift}'
    s.frameworks   = 'UIKit', 'Foundation'
    s.pod_target_xcconfig = { 'DEFINES_MODULE' => 'YES'}
end