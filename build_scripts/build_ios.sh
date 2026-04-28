source ~/.zshrc
export LANG=en_US.UTF-8
export LANGUAGE=en_US.UTF-8
export LC_ALL=en_US.UTF-8
export ITMSTRANSPORTER_FORCE_ITMS_PACKAGE_UPLOAD=false
set -e

CODE_PATH="${WORKSPACE}/ios"
echo ${CODE_PATH}
echo ${iOS_CHANNEL}
export WORKSPACE_DIR=$(dirname "$WORKSPACE")

cd "${CODE_PATH}"

if [ ${POD_UPDATE} = true ]; then
    echo "执行 pod repo update"
    pod repo update
elif [ ${POD_UPDATE_SISYPHE} = true ]; then
    echo "执行 pod repo update sisyphe-mobile-sisyphepods"
    pod repo update sisyphe-mobile-sisyphepods
fi

# Get the current branch name
branch=$(git rev-parse --abbrev-ref HEAD)

# Save the branch name to an environment variable
export BRANCH_NAME=$branch

# 获取最后5条提交的信息
commit_info=$(git log -5 --pretty=format:'%h - %s (%an)')

# 提取commit message并删除所有的反斜杠
commit_messages=$(echo "$commit_info" | cut -d' ' -f3- | sed 's/\\//g')
authors=$(echo "$commit_info" | cut -d' ' -f5)

# 将commit message和作者信息存储到环境变量中
export COMMIT_MESSAGES="$commit_messages"
export AUTHORS="$authors"

# 打印环境变量以确认它们已被正确设置
echo $COMMIT_MESSAGES
echo $AUTHORS

if [ ${iOS_CHANNEL} = "debug" ]; then
    set -o pipefail && fastlane test | tee output.txt
    export BUILD_QR_CODE_URL=$(grep 'pgyBuildQRCodeURL' output.txt | awk -F'= ' '{print $2}' | sed 's/"//g')
    export BUILD_KEY=$(grep 'pgyBuildKey' output.txt | awk -F'= ' '{print $2}' | sed 's/"//g')
    export BUILD_VERSION=$(grep 'pgyBuildVersion' output.txt | awk -F'= ' '{print $2}' | sed 's/"//g')
    # 如果文件存在，拷贝Build/ipa/sisyphe.ipa到workspace的上级目录的archives/ios目录下，重命名规则sisyphe_${BUILD_VERSION}_202408071546_${iOS_CHANNEL}.ipa
    if [ -f "../Build/ipa/sisyphe.ipa" ]; then
        cp ../Build/ipa/sisyphe.ipa ${WORKSPACE_DIR}/archives/ios/sisyphe_${BUILD_VERSION}_$(date "+%Y%m%d%H%M")_${iOS_CHANNEL}.ipa
    fi
    if [ -f "../Build/ipa/sisyphe.app.dSYM.zip" ]; then
        echo "解压dsym文件"
        # mkdir -p "${WORKSPACE_DIR}/archives/ios"
        # 解压dsym文件到${WORKSPACE_DIR}/archives/ios/sisyphe_${BUILD_VERSION}_$(date "+%Y%m%d%H%M")_${iOS_CHANNEL}.app.dSYM
        symbol_path="${WORKSPACE_DIR}/archives/ios/sisyphe_${BUILD_VERSION}_$(date "+%Y%m%d%H%M")_${iOS_CHANNEL}.app.dSYM"
        unzip -o "../Build/ipa/sisyphe.app.dSYM.zip" -d "${symbol_path}"
        # 上传符号文件
        # 只上传主App和自己的框架
        #遍历symbol_path
        # 上传符号文件使用的版本号为BUILD_NUMBER.APPSTORE_BUILD_NUMBER，例如：BUILD_NUMBER=2.6.1，APPSTORE_BUILD_NUMBER=2，那么版本号为2.6.1.2
        echo "上传符号文件"
        java -jar $WORKSPACE/build_scripts/buglyqq-upload-symbol.jar -appid 9706ef8755 -appkey 4023e33b-0cd9-4e6f-a66b-7f73c67f5d24 -version "${BUILD_VERSION}.${APPSTORE_BUILD_NUMBER}" -platform IOS -inputSymbol "${symbol_path}/西西弗.app.dSYM"
        rm output.txt
    fi
    rm output.txt
elif [ ${iOS_CHANNEL} = "release" ]; then
    set -o pipefail && fastlane product | tee output.txt
    export BUILD_QR_CODE_URL=$(grep 'pgyBuildQRCodeURL' output.txt | awk -F'= ' '{print $2}' | sed 's/"//g')
    export BUILD_KEY=$(grep 'pgyBuildKey' output.txt | awk -F'= ' '{print $2}' | sed 's/"//g')
    export BUILD_VERSION=$(grep 'pgyBuildVersion' output.txt | awk -F'= ' '{print $2}' | sed 's/"//g')
    # 如果文件存在，拷贝Build/ipa/sisyphe_release.ipa到workspace的上级目录的archives/ios目录下，重命名规则sisyphe_${BUILD_VERSION}_202408071546_${iOS_CHANNEL}.ipa
    if [ -f "../Build/ipa/sisyphe_release.ipa" ]; then
        cp ../Build/ipa/sisyphe_release.ipa ${WORKSPACE_DIR}/archives/ios/sisyphe_${BUILD_VERSION}_$(date "+%Y%m%d%H%M")_${iOS_CHANNEL}.ipa
    fi
    rm output.txt
elif [ ${iOS_CHANNEL} = "appstore" ]; then
    set -o pipefail && fastlane store | tee output.txt
    # 从output.txt中提取App Store Connect使用的Build Number
    # 日志一行为 Distributing new build to testers: 2.6.2 - 2
    # 提取出2.6.2为BUILD_VERSION，2为APPSTORE_BUILD_NUMBER
    export BUILD_VERSION=$(grep 'Distributing new build to testers' output.txt | sed -n 's/.*: \([0-9.]*\) - .*/\1/p')
    export APPSTORE_BUILD_NUMBER=$(grep 'Distributing new build to testers' output.txt | sed -n 's/.* - \([0-9]*\)$/\1/p')
    # 如果文件存在，拷贝Build/ipa/sisyphe_store.ipa到workspace的上级目录的archives/ios目录下，重命名规则sisyphe_${BUILD_VERSION}_202408071546_${iOS_CHANNEL}.ipa
    if [ -f "../Build/ipa/sisyphe_store.ipa" ]; then
        cp ../Build/ipa/sisyphe_store.ipa ${WORKSPACE_DIR}/archives/ios/sisyphe_${BUILD_VERSION}_$(date "+%Y%m%d%H%M")_${iOS_CHANNEL}.ipa
    fi
    if [ -f "../Build/ipa/sisyphe_store.app.dSYM.zip" ]; then
        echo "解压dsym文件"
        # 解压dsym文件到${WORKSPACE_DIR}/archives/ios/sisyphe_${BUILD_VERSION}_$(date "+%Y%m%d%H%M")_${iOS_CHANNEL}.app.dSYM
        symbol_path="${WORKSPACE_DIR}/archives/ios/sisyphe_${BUILD_VERSION}_$(date "+%Y%m%d%H%M")_${iOS_CHANNEL}.app.dSYM"
        unzip -o "../Build/ipa/sisyphe_store.app.dSYM.zip" -d "${symbol_path}"
        # 上传符号文件
        # 只上传主App和自己的框架
        #遍历symbol_path
        # 上传符号文件使用的版本号为BUILD_NUMBER.APPSTORE_BUILD_NUMBER，例如：BUILD_NUMBER=2.6.1，APPSTORE_BUILD_NUMBER=2，那么版本号为2.6.1.2
        echo "上传符号文件"
        java -jar $WORKSPACE/build_scripts/buglyqq-upload-symbol.jar -appid 3eea97b5cf -appkey 1cb05217-bcad-422a-8275-4c745566a4df -version "${BUILD_VERSION}.${APPSTORE_BUILD_NUMBER}" -platform IOS -inputSymbol "${symbol_path}/西西弗.app.dSYM"
        rm output.txt
    fi
    # Commented out the WeChat notification code
    # curl "https://qyapi.weixin.qq.com/cgi-bin/webhook/send?key=42345a07-837c-4def-8282-f9eb3afc81d9" \
    #     -H 'Content-Type: application/json' \
    #     -d '
    # {
    #     "msgtype": "markdown",
    #     "markdown": {
    #         "content": "**【sisyphe-ios】【'"${iOS_CHANNEL}"'】【'"${BUILD_NUMBER}"'】打包完成**\n\n**提交信息:**\n\n'"${escaped_commit_messages}"'\n\n\n\n**前往Testflight下载安装**"
    #     }
    # }
    # ' || true
else
    echo "没有合适的发布渠道"
    exit 1
fi

escaped_commit_messages=$(echo "$COMMIT_MESSAGES" | sed 's/\[/\\[/g; s/\]/\\]/g')

if [ -n "${BUILD_QR_CODE_URL}" ] && [ -n "${BUILD_KEY}" ]; then
    export ITMS_URL="itms-services://?action=download-manifest&url=https://www.pgyer.com/app/plist/${BUILD_KEY}"
    # Commented out the WeChat notification with QR Code and ITMS URL
    # curl "https://qyapi.weixin.qq.com/cgi-bin/webhook/send?key=42345a07-837c-4def-8282-f9eb3afc81d9" \
    #     -H 'Content-Type: application/json' \
    #     -d '
    # {
    #     "msgtype": "markdown",
    #     "markdown": {
    #         "content": "**【sisyphe-ios】【'"${iOS_CHANNEL}"'】【'"${BUILD_NUMBER}"'】打包完成**\n\n**提交信息:**\n\n'"${escaped_commit_messages}"'\n\n\n\n**[查看二维码]('"${BUILD_QR_CODE_URL}"')**\n\n\n\n**[点击安装]('"${ITMS_URL}"')**"
    #     }
    # }
    # fi
fi
