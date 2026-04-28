import React, {useState} from 'react';
import {View, Text, TextInput, StyleSheet, TextInputProps, Image, TouchableOpacity, Switch} from 'react-native';
import FunctionInterface from '../../native_modules/FunctionModule.ts';


/**
 * label 左边文案
 * isHighHeight 是否是加长输入文案
 * isShowRightArrow 是否显示右边箭头
 * isShowNum 是否显示电话号码
 * isSwitch 是否是switch按钮
 */
interface LabeledInputProps extends TextInputProps {
    label: string;
    isHighHeight: boolean;
    isShowRightArrow: boolean;
    isShowNum: Boolean;
    isSwitch: Boolean;
    onChangeName?: (name: string) => void;
    onChangePhoneNum?: (phoneNum: string) => void;
    onChangeArea?: (area: string) => void;
    onChangeDetailArea?: (detailArea: string) => void;
    onChangeDefault?: (isDefault: boolean) => void;
}


/**
 * 自定义新增地址的全部输入框
 * @param label 左边文案
 * @param isHighHeight 是否是加长输入文案
 * @param isShowNum 是否显示电话号码
 * @param isShowRightArrow 是否显示右边箭头
 * @param onChangeName 姓名回调
 * @param onChangePhoneNum 电话号码回调
 * @param onChangeArea 地区回调
 * @param onChangeDetailArea 地区详情回调
 * @param onChangeDefault 默认是否选中
 * @param textInputProps  textInputProps
 * @param isSwitch 是否显示开关
 * @constructor
 */
const LabeledInput: React.FC<LabeledInputProps> = ({
                                                       label,
                                                       isHighHeight,
                                                       isShowNum,
                                                       isShowRightArrow,
                                                       isSwitch,
                                                       onChangeName,
                                                       onChangePhoneNum,
                                                       onChangeArea,
                                                       onChangeDetailArea,
                                                       onChangeDefault,
                                                       ...textInputProps
                                                   }) => {

    const [text, setText] = useState('+86');
    const [isChoose, setIsChoose] = useState(false);
    const openAreaPhoneAlert = () => {
        FunctionInterface.openAreaPhoneDialog('', (code) => {
            //选中电话后设置返回选择得到的内容
            setText(code);
        });
    };

    const openAreaAlert = () => {
        FunctionInterface.openAreaDialog((title) => {
            console.log(title);
        });
    };

    return (
        <View style={styles.container}>

            {/* 左侧文案 */}
            <Text style={styles.label}>{label}</Text>

            {/* 右侧输入框 */}
            {isSwitch ? (
                <Switch style={{marginLeft: 'auto'}}
                        value={isChoose}
                        onValueChange={(value) => {
                            //当开关状态改变了，一定要修改value的值，不然最终无法改变状态
                            console.log('onValueChange1 =' + value);
                            setIsChoose(!isChoose);
                            if (onChangeDefault) {
                                onChangeDefault(isChoose);
                            }
                        }}
                        testID={'one'}
                />
            ) : <TextInput
                multiline={true}
                textAlignVertical="top"
                keyboardType={isShowNum ? 'numeric' : 'default'}
                style={[isHighHeight ? styles.highInput : styles.input]}
                onChangeText={(inputText) => {
                    if (isHighHeight) {
                        //输入内容为详细地址
                        if (onChangeDetailArea) {
                            onChangeDetailArea(inputText);
                        }
                    } else if (isShowNum) {
                        // 仅保留数字字符
                        const numericText = inputText.replace(/[^0-9]/g, '');
                        //输入内容为电话号码
                        if (onChangePhoneNum) {
                            onChangePhoneNum(numericText);
                        }
                    } else if (isShowRightArrow) {
                        //输入内容为所在地区
                        if (onChangeArea) {
                            onChangeArea(inputText);
                        }
                        return;
                    } else {
                        //输入内容为收件人
                        if (onChangeName) {
                            onChangeName(inputText);
                        }
                    }
                }}
                {...textInputProps} // 将其他TextInputProps传递给TextInput
            />
            }

            {/* 是否显示左侧箭头图标 */}
            {isShowRightArrow ? (
                <TouchableOpacity onPress={openAreaAlert}>
                    <Image
                        source={require('../resource/drawable/arrow_right_default.png')}
                        style={styles.arrow}
                    />
                </TouchableOpacity>
            ) : null}

            {/* 是否显示联系电话 */}
            {isShowNum ? (
                <View style={styles.phoneNum}>
                    <TouchableOpacity style={styles.phoneNum} onPress={openAreaPhoneAlert}>
                        <Text style={styles.numberText}>{text}</Text>
                        <Image
                            source={require('../resource/drawable/arrow_right_default.png')}
                            style={styles.numberImage}
                        />
                    </TouchableOpacity>
                </View>
            ) : null}
        </View>
    );
};

const styles = StyleSheet.create({
    container: {
        flexDirection: 'row',
        padding: 10,
    },
    label: {
        flexGrow: 0,
        marginRight: 10,
        marginTop: 15,
        color: '#000000',
        height: 28,
    },
    input: {
        flexGrow: 1,
        padding: 0,
        marginTop: 15,
        height: 28,
    },

    highInput: {
        flexGrow: 1,
        marginTop: 15,
        padding: 0,
        height: 100,
    },

    arrow: {
        flexGrow: 0,
        width: 10,
        marginEnd: 10,
        marginTop: 15,
        height: 10,
    },

    number: {
        marginTop: 15,
        alignItems: 'center',
        justifyContent: 'center',
    },

    numberText: {
        fontSize: 12,
        marginEnd: 5,
        color: '#046626',
    },

    numberImage: {
        marginEnd: 10,
        width: 10,
        height: 10,
    },

    phoneNum: {
        flexGrow: 0,
        alignItems: 'center',
        flexDirection: 'row',
    },
});

export default LabeledInput;
