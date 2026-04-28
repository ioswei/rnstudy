Pod::Spec.new do |s|
    s.name         = 'SobotKit'
    s.version      = '1.0.0'
    s.summary      = 'A brief description of SobotKit.'
    s.description  = <<-DESC
                                     More detailed description of SobotKit.
                                     You can use multiple lines here.
                                     DESC
    s.homepage     = 'https://github.com/your-username/SobotKit'
    s.author       = { 'Your Name' => 'your-email@example.com' }
    s.source       = { :git => 'https://github.com/your-username/SobotKit.git', :tag => s.version.to_s }
    s.platform     = :ios, '13.0'
    s.source_files = 'Classes/**/*.{h,m,swift}'
    s.frameworks   = 'UIKit', 'Foundation'
    s.dependency 'Alamofire', '~> 5.0'
    s.vendored_libraries = 'Classes/SobotLib/libSobotLib.a'
    s.resources = 'SobotKit.bundle'
    s.pod_target_xcconfig = { 'DEFINES_MODULE' => 'YES'}
end
