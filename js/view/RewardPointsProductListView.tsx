import * as React from 'react';
import { FlatList, Image, SafeAreaView, StyleSheet, Text, View } from 'react-native';
import { faker } from '@faker-js/faker';
import ActionBarView from '../components/ActionBarView.tsx';

type Props = {
    list?: [ProductItemData]
}

const RewardPointsProductListView = (props?: Props) => {
    return (
        <View style={styles.parent}>
            <SafeAreaView>
                <ActionBarView title="积分商品" color="#000000" backgroundColor="#ffffff" />
            </SafeAreaView>
            <View style={styles.parent}>
                <FlatList
                    style={{
                        backgroundColor: '#F7F7F7',
                    }}
                    contentContainerStyle={{ paddingTop: 8 }}
                    data={props?.list ?? []}
                    // data={generateMockData()}
                    renderItem={({ item, index }) => <ProductItem data={item} isLast={index === (props?.list ?? []).length - 1} />}
                    keyExtractor={(item, index) => index.toString()} />
            </View>
        </View>
    );
};

// eslint-disable-next-line @typescript-eslint/no-unused-vars
const generateMockData = (): ProductItemData[] => {
    const mockData: ProductItemData[] = [];

    if (process.env.NODE_ENV === 'development') {
        for (let i = 0; i < 20; i++) {
            const mockItem: ProductItemData = {
                needValue: faker.number.int({ max: 20000 }),
                number: faker.number.int({ max: 20 }),
                productCode: faker.string.uuid(),
                productImg: faker.image.url({ width: 240, height: 240 }),
                productType: faker.commerce.product(),
                productName: faker.commerce.productDescription(),
                ruleId: faker.string.uuid(),
            };

            mockData.push(mockItem);
        }
    }
    // console.log(mockData);
    return mockData;
};


type ProductItemData = {
    needValue: number,
    number: number,
    productCode: string,
    productImg: string,
    productType: string,
    productName: string,
    ruleId: string
}

interface ProductItemProps {
    data: ProductItemData,
    isLast: boolean
}

const ProductItem: React.FC<ProductItemProps> = ({ data, isLast }) => {
    return (
        <View style={[styles.view, styles.viewFlexBox]}>
            <View style={[styles.group]}>
                <View style={styles.view1}>
                    <Image
                        style={styles.child}
                        resizeMode="cover"
                        source={{ uri: data.productImg }}
                        defaultSource={require('../assets/images/square_book_placeholder.png')}
                    />
                    <View style={styles.view2}>
                        <View style={styles.innerFlexBox}>
                            <View style={styles.container}>
                                <Text style={[styles.text, styles.textTypo]} numberOfLines={1}>{data.productName}</Text>
                                <View style={styles.wrapper}>
                                    <View style={styles.view3}>
                                        <Text style={styles.x}>x</Text>
                                        <Text style={styles.x}>{data.number}</Text>
                                    </View>
                                </View>
                            </View>
                        </View>
                        <View style={[styles.view4, styles.innerFlexBox]}>
                            <Text style={[styles.text2, styles.textTypo]}>{data.needValue}积分</Text>
                        </View>
                    </View>
                </View>
                <View style={styles.view5SpaceBlock}>
                    <View style={styles.divider1}>
                        {!isLast && (
                            <View style={styles.line} />
                        )}
                    </View>
                </View>
            </View>
        </View>
    );
};

const styles = StyleSheet.create({
    viewFlexBox: {
        justifyContent: 'center',
        overflow: 'hidden',
        alignItems: 'center',
        flexDirection: 'row',
    },
    textTypo: {
        textAlign: 'left',
        fontFamily: 'PingFang SC',
        fontSize: 14,
        flex: 1,
    },
    innerFlexBox: {
        justifyContent: 'flex-end',
        alignSelf: 'stretch',
    },
    view5SpaceBlock: {
        marginTop: 12,
        alignSelf: 'stretch',
    },
    child: {
        borderRadius: 4,
        width: 80,
        height: 80,
    },
    text: {
        color: 'rgba(0, 0, 0, 0.9)',
        lineHeight: 22,
        textAlign: 'left',
        overflow: 'hidden',
    },
    x: {
        color: 'rgba(0, 0, 0, 0.4)',
        textAlign: 'right',
        fontFamily: 'PingFang SC',
        fontSize: 14,
        lineHeight: 22,
    },
    view3: {
        flexDirection: 'row',
    },
    wrapper: {
        alignItems: 'flex-end',
        marginLeft: 8,
    },
    container: {
        flexDirection: 'row',
        alignSelf: 'stretch',
    },
    text2: {
        lineHeight: 20,
        fontWeight: '500',
        color: '#d7a462',
    },
    view4: {
        alignItems: 'center',
        flexDirection: 'row',
    },
    view2: {
        marginLeft: 12,
        justifyContent: 'space-between',
        height: 80,
        flex: 1,
    },
    view1: {
        height: 80,
        flexDirection: 'row',
        alignSelf: 'stretch',
    },
    line: {
        borderStyle: 'solid',
        borderColor: '#f0f0f0',
        borderTopWidth: 0.5,
        height: 1,
        alignSelf: 'stretch',
    },
    divider1: {
        height: 0,
        justifyContent: 'space-between',
        alignItems: 'center',
        alignSelf: 'stretch',
    },
    group: {
        alignItems: 'center',
        flex: 1,
    },
    view: {
        flex: 1,
        alignSelf: 'stretch',
        paddingHorizontal: 16,
        paddingTop: 12,
        paddingBottom: 1,
        backgroundColor: 'white',
    },
    view5: {
        justifyContent: 'center',
        overflow: 'hidden',
        alignItems: 'center',
        flexDirection: 'row',
    },
    parent: {
        backgroundColor: '#fff',
        width: '100%',
        flex: 1,
    },
});

export default RewardPointsProductListView;
