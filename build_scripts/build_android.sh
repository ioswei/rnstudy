source ~/.zshrc
export LANG=en_US.UTF-8
export LANGUAGE=en_US.UTF-8
export LC_ALL=en_US.UTF-8
set -e

echo ${ANDROID_CHANNEL}

if [ -d "${WORKSPACE}/android" ]; then
    export ANDROID_WORKSPACE="${WORKSPACE}/android"
    export WORKSPACE_DIR=$(dirname "$WORKSPACE")
else
    export ANDROID_WORKSPACE="$WORKSPACE"
    export WORKSPACE_DIR=$(dirname "$WORKSPACE")
fi

APK_PATH="${ANDROID_WORKSPACE}/app/build/outputs/apk"
# Read the contents of gradle-wrapper.properties file
gradle_wrapper_properties=$(cat ${ANDROID_WORKSPACE}/gradle/wrapper/gradle-wrapper.properties)

gradle_version=$(echo "$gradle_wrapper_properties" | awk -F '/' '/distributionUrl/{print $NF}' | cut -d '-' -f2)

# Configure environment
# sdk default gradle $gradle_version
if [[ $gradle_version == 8.* ]]; then
    export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home"
else
    export JAVA_HOME=$(/usr/libexec/java_home -v 11.0.23)
fi

# Add log
echo "gradle_wrapper_properties: $gradle_wrapper_properties"
echo "gradle_version: $gradle_version"
echo "JAVA_HOME: $JAVA_HOME"

yarn

cd $ANDROID_WORKSPACE

# gradle.properties文件，找到kapt.use.k2=true，将其注释掉
sed -i '' 's/^kapt.use.k2=true/#kapt.use.k2=true/' gradle.properties

if [ ${ANDROID_CHANNEL} = "debug32" ]; then
    ./gradlew assembleArm32Debug
#    gradle assembleArm32Debug
    output_file=$(jq -r '.elements[0].outputFile' ${APK_PATH}/arm32/debug/output-metadata.json)
    export arm32_debug_url="http://172.16.8.2:8080/job/RN_Build_Pipeline/${BUILD_NUMBER}/artifact/app/build/outputs/apk/arm32/debug/${output_file}"
    export arm32_file_url="${APK_PATH}/arm32/debug/${output_file}"
    # 把文件拷贝到workspace的上级目录的archives/android目录下
    cp ${APK_PATH}/arm32/debug/${output_file} ${WORKSPACE_DIR}/archives/android/${output_file}
elif [ ${ANDROID_CHANNEL} = "debug" ]; then
#    gradle assembleArm64Debug
    ./gradlew assembleArm64Debug
    output_file=$(jq -r '.elements[0].outputFile' ${APK_PATH}/arm64/debug/output-metadata.json)
    export arm64_debug_url="http://172.16.8.2:8080/job/RN_Build_Pipeline/${BUILD_NUMBER}/artifact/app/build/outputs/apk/arm64/debug/${output_file}"
    export arm64_file_url="${APK_PATH}/arm64/debug/${output_file}"
    # 把文件拷贝到workspace的上级目录的archives/android目录下
    cp ${APK_PATH}/arm64/debug/${output_file} ${WORKSPACE_DIR}/archives/android/${output_file}
elif [ ${ANDROID_CHANNEL} = "release32" ]; then
    gradle assembleArm32Release
    output_file=$(jq -r '.elements[0].outputFile' ${APK_PATH}/arm32/release/output-metadata.json)
    export arm32_release_url="http://172.16.8.2:8080/job/RN_Build_Pipeline/${BUILD_NUMBER}/artifact/app/build/outputs/apk/arm32/release/${output_file}"
    export arm32_file_url="${APK_PATH}/arm32/release/${output_file}"
    # 把文件拷贝到workspace的上级目录的archives/android目录下
    cp ${APK_PATH}/arm32/release/${output_file} ${WORKSPACE_DIR}/archives/android/${output_file}
elif [ ${ANDROID_CHANNEL} = "release" ]; then
    gradle assembleArm64Release
    output_file=$(jq -r '.elements[0].outputFile' ${APK_PATH}/arm64/release/output-metadata.json)
    export arm64_release_url="http://172.16.8.2:8080/job/RN_Build_Pipeline/${BUILD_NUMBER}/artifact/app/build/outputs/apk/arm64/release/${output_file}"
    export arm64_file_url="${APK_PATH}/arm64/release/${output_file}"
    # 把文件拷贝到workspace的上级目录的archives/android目录下
    cp ${APK_PATH}/arm64/release/${output_file} ${WORKSPACE_DIR}/archives/android/${output_file}

    # output_file的文件命名格式是"sisyphe_${versionName}_${versionCode}_${timeStamp}_${name}.apk", 提取versionName和versionCode
    # 提取versionName和versionCode
    versionName=$(echo $output_file | cut -d'_' -f2)
    versionCode=$(echo $output_file | cut -d'_' -f3)
    # 输出结果
    echo "versionCode: $versionCode"
    echo "versionName: $versionName"
    # 上传mapping.txt到Bugly
    echo "start upload mapping.txt to Bugly"
    java -jar $WORKSPACE/build_scripts/buglyqq-upload-symbol.jar -appid 34c2b0e236 -appkey 3325bc01-d5ea-4c27-a16f-a7f73a950ce8 -version "${versionName}" -buildNo "${versionCode}" -platform Android -inputMapping "${ANDROID_WORKSPACE}/app/build/outputs/mapping/arm64Release/mapping.txt"

else
    echo "没有合适的发布渠道"
    exit 1
fi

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

download_links=""
pgy_download_links=""

if [ -n "$arm32_debug_url" ]; then
    download_links+="\n[arm32 debug]($arm32_debug_url)"
    $WORKSPACE_DIR/pgyer_upload.sh -k 2f8e6b33a3518c6125396a0358815fe9 -t 2 -p Sisyphe1993 -c sisyphe-debug32 $arm32_file_url
    pgy_download_links+="\n[pgy arm32 debug](https://www.pgyer.com/sisyphe-debug32)"
fi

if [ -n "$arm64_debug_url" ]; then
    download_links+="\n[arm64 debug]($arm64_debug_url)"
    $WORKSPACE_DIR/pgyer_upload.sh -k 2f8e6b33a3518c6125396a0358815fe9 -t 2 -p Sisyphe1993 -c sisyphe-debug64 $arm64_file_url
    pgy_download_links+="\n[pgy arm64 debug](https://www.pgyer.com/sisyphe-debug64)"
fi

if [ -n "$arm32_release_url" ]; then
    download_links+="\n[arm32 release]($arm32_release_url)"
    $WORKSPACE_DIR/pgyer_upload.sh -k 548b08970982e3598af8dbeec636dfe6 -c sisyphe-release32 $arm32_file_url
    pgy_download_links+="\n[pgy arm32 release](https://www.pgyer.com/sisyphe-release32)"
fi

if [ -n "$arm64_release_url" ]; then
    download_links+="\n[arm64 release]($arm64_release_url)"
    $WORKSPACE_DIR/pgyer_upload.sh -k 548b08970982e3598af8dbeec636dfe6 -c sisyphe-release64 $arm64_file_url
    pgy_download_links+="\n[pgy arm64 release](https://www.pgyer.com/sisyphe-release64)"
fi

export DOWNLOAD_LINKS="$download_links"
export PGY_DOWNLOAD_LINKS="$pgy_download_links"

escaped_commit_messages=$(echo "$COMMIT_MESSAGES" | sed 's/\[/\\[/g; s/\]/\\]/g')

#curl "https://qyapi.weixin.qq.com/cgi-bin/webhook/send?key=42345a07-837c-4def-8282-f9eb3afc81d9" \
#    -H 'Content-Type: application/json' \
#    -d '
#    {
#        "msgtype": "markdown",
#        "markdown": {
#            "content": "**【sisyphe-android】【'${ANDROID_CHANNEL}'】【'${BUILD_NUMBER}'】打包完成**\n\n**提交信息:**\n\n'"${escaped_commit_messages}"'\n\n\n\n**内网下载:**\n\n'"${DOWNLOAD_LINKS}"'\n\n\n\n**蒲公英:**\n\n'"${PGY_DOWNLOAD_LINKS}"'"
#        }
#    }
#' || true
