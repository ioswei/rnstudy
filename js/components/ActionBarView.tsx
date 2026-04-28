import React, { useLayoutEffect, useMemo, useRef, useState } from 'react';
import { Dimensions, Image, StyleSheet, Text, TouchableOpacity, View } from 'react-native';
import RouteInterface from '../../native_modules/RouteModule.ts';

const back = () => {
    RouteInterface.back();
};

const ActionBarView: React.FC<{
    title: string,
    color: string,
    backgroundColor: string,
    children?: React.ReactNode
}> = ({ title, color, backgroundColor, children }) => {

    const screenWidth = Dimensions.get('window').width;
    const [maxWidth, setMaxWidth] = useState(0);
    ///标题的宽度
    const [elementWidth, setElementWidth] = useState(0);
    ///右侧元素的宽度
    const [rightWidth, setRightWidth] = useState(0);
    /// 创建多个 ref
    // const viewRefs: (React.RefObject<Text> | React.RefObject<View>)[] = [useRef<Text>(null), useRef<View>(null)];
    // 使用 useRef 创建多个引用
    const ref1 = useRef<Text>(null);
    const ref2 = useRef<View>(null);
    // 使用 useMemo 记忆 viewRefs 数组
    const viewRefs = useMemo(() => [ref1, ref2], []);

    useLayoutEffect(() => {
        if (viewRefs[0].current && viewRefs[1].current) {
            // 示例操作：获取两个引用的宽度
            viewRefs[0].current.measure((x: number, y: number, width: number) => {
                setElementWidth(width);
            });

            viewRefs[1].current.measure((x: number, y: number, width: number) => {
                setRightWidth(width - 44);
                setMaxWidth(screenWidth - width * 2);
            });
        }
    }, [elementWidth, rightWidth, maxWidth, screenWidth, viewRefs]);

    return (
        <View style={[styles.container, { backgroundColor: backgroundColor }]}>
            <View style={styles.titleContet}>
                <Text
                    style={[
                        styles.title,
                        {
                            color: color,
                        },
                    ]}
                    ellipsizeMode="tail"
                    numberOfLines={1}
                    ref={viewRefs[0]}
                >
                    {title}
                </Text>
            </View>
            <View
                style={{
                    width: 56,
                    height: 44,
                    alignItems: 'center',
                    justifyContent: 'center',
                }}
            >
                <TouchableOpacity onPress={back}>
                    <Image
                        source={require('../resource/drawable/arrow_left_default.png')}
                        style={styles.navImage}
                    />
                </TouchableOpacity>

            </View>
            <View ref={viewRefs[1]}>{children}</View>
        </View>
    );
};

const styles = StyleSheet.create({
    container: {
        width: '100%',
        height: 44,
        flexDirection: 'row',
        alignItems: 'center',
        justifyContent: 'space-between'
    },
    navImage: {
        width: 24,
        height: 24,
        paddingLeft: 16,
        alignItems: 'center',
    },
    titleContet: {
        position: 'absolute',
        flex: 1,
        height: 44,
        width: '100%',
        alignItems: 'center',
    },
    title: {
        height: '100%',
        lineHeight: 44,
        textAlign: 'center',
        position: 'absolute',
        fontFamily: 'PingFang SC',
        fontSize: 16,
        fontStyle: 'normal',
        fontWeight: 500,
        top: 0,
    },
    titleNormal: {
        left: '50%',
    },
    titleRight: {
        right: 0,
        left: 0,
    },
});

export default ActionBarView;
