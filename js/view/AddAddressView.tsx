import React, {useState} from 'react';
import LabeledInput from './AddAddressInputHelper.tsx';
import RouteInterface from '../../native_modules/RouteModule.ts';
import FunctionInterface from '../../native_modules/FunctionModule.ts';
import {
    SafeAreaView,
    StyleSheet,
    Text,
    View,
    Image, TouchableOpacity,
} from 'react-native';


function AddAddress(): React.JSX.Element {

    const finish = () => {
        RouteInterface.back();
    };

    const addAddressSave = () => {
        FunctionInterface.addAddressSave(name, phoneNum, area, detailArea, isChoose);
    };


    //是否默认地址
    const [isChoose, setIsChoose] = useState(false);
    //收件人姓名
    const [name, setName] = useState('');
    //联系电话
    const [phoneNum, setPhoneNum] = useState('');
    //所在地区
    const [area, setArea] = useState('');
    //详细地址
    const [detailArea, setDetailArea] = useState('');

    return (
        <SafeAreaView>
            {/* 顶部栏 */}
            <View style={styles.container}>
                <View style={styles.header}>
                    <TouchableOpacity onPress={finish}>
                        <Image
                            source={require('../resource/drawable/arrow_left_default.png')}
                            style={styles.back_icon}
                        />
                    </TouchableOpacity>

                    <Text style={styles.title}>新增地址</Text>

                    <TouchableOpacity onPress={addAddressSave}>
                        <Text style={styles.title_save}>保存</Text>
                    </TouchableOpacity>

                </View>

                {/* 内容 */}
                <View style={styles.content}>
                    {/* 收件人 */}
                    <LabeledInput
                        label="收  件  人"
                        placeholder="请输入姓名"
                        isHighHeight={false}
                        isShowRightArrow={false}
                        isSwitch={false}
                        isShowNum={false}
                        onChangeName={setName}
                    />
                    <View style={styles.line}/>

                    {/* 联系电话 */}
                    <LabeledInput
                        label="联系电话"
                        isShowRightArrow={false}
                        placeholder="联系电话"
                        isShowNum={true}
                        isSwitch={false}
                        isHighHeight={false}
                        onChangePhoneNum={setPhoneNum}
                    />
                    <View style={styles.line}/>

                    {/* 所在地区 */}
                    <LabeledInput
                        label="所在地区"
                        placeholder="选择地区"
                        isShowRightArrow={true}
                        isShowNum={false}
                        isSwitch={false}
                        isHighHeight={false}
                        onChangeArea={setArea}
                    />
                    <View style={styles.line}/>

                    {/* 详细地址 */}
                    <LabeledInput
                        label="详细地址"
                        isShowRightArrow={false}
                        isShowNum={false}
                        isSwitch={false}
                        placeholder="请输入详细地址"
                        isHighHeight={true}
                        onChangeDetailArea={setDetailArea}
                    />
                    <View style={styles.line}/>

                    {/* 设置为默认地址 */}
                    <LabeledInput
                        label="设为默认地址"
                        isShowRightArrow={false}
                        isShowNum={false}
                        isSwitch={true}
                        placeholder="设为默认地址"
                        isHighHeight={false}
                        onChangeDefault={setIsChoose}
                    />

                </View>

                <View style={styles.bottomAlert}>
                    <Text style={styles.alertText}>可配送区域仅限中国大陆，港澳台地区暂不可配送</Text>
                </View>

            </View>
        </SafeAreaView>
    );
}

const styles = StyleSheet.create({
    container: {
        backgroundColor: '#F5F5F5',
        flexDirection: 'column',
        height: '100%',
        width: '100%',
    },

    back_icon: {
        width: 20,
        height: 20,
    },

    title: {
        flex: 1,
        fontSize: 20,
        fontWeight: 'bold',
        textAlign: 'center',
        color: '#000000',
    },

    title_save: {
        fontSize: 15,
        textAlign: 'center',
    },

    header: {
        flexDirection: 'row',
        alignItems: 'center',
        backgroundColor: '#FFFFFF',
        height: 50,
        paddingHorizontal: 10,
        paddingVertical: 5,
        borderRadius: 5,
    },

    line: {
        width: '100%',
        height: 1,
        backgroundColor: '#F5F5F5',
        marginStart: 10,
        marginEnd: 10,
    },

    content: {
        flexDirection: 'column',
        backgroundColor: '#FFFFFF',
        marginTop: 10,
        width: '100%',
    },

    bottomAlert: {
        alignItems: 'center',
        flexDirection: 'row',
        justifyContent: 'center',
        width: '100%',
        marginTop: 10,
    },

    alertText: {
        fontSize: 12,
        marginEnd: 5,
        color: '#e1e1e1',
    },
});

export default AddAddress;
