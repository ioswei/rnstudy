package com.sisyphe.framework.utils

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.text.TextUtils
import androidx.annotation.NonNull
import com.sisyphe.framework.view.MapDialog
import com.sisyphe.gaea.entity.MapBean

object MapUtils {

    private var newMaps: MutableList<MapBean> = mutableListOf()
    private val maps: MutableList<MapBean> = mutableListOf()
    private fun initMapData(context: Context) {
        maps.add(MapBean("com.baidu.BaiduMap", "百度地图"))
        maps.add(MapBean("com.autonavi.minimap", "高德地图"))
        maps.add(MapBean("com.tencent.map", "腾讯地图"))
        for (index in 0 until maps.size) {
            val isInstall = MapUtils.isAvilible(context, maps[index].packageName)
            if (isInstall) {
                newMaps.add(maps[index])
            }
        }

    }

    /**
     * @param showName 地址名称
     * @param latitude 纬度
     * @param longitude 经度
     * @param blatitude 纬度(百度)
     * @param blongitude 经度(百度)
     */
    fun showMaps2Jump(context: Context, showName: String, latitude: String, longitude: String, blatitude: String, blongitude: String) {
        if (newMaps.size == 0) {
            initMapData(context)
        }
        if (newMaps.size > 0) {
            //弹出地图
            val mapDialog = MapDialog(context)
            mapDialog.initData(newMaps)
            with(mapDialog) {
                this.mDialogCallBack = object : MapDialog.DialogCallBack {
                    override fun onCallBack(data: MapBean) {
                        when (data.name) {
                            "百度地图" -> {
                                goToBaiduMap(
                                    context,
                                    showName,
                                    "bd09ll",
                                    context.packageName,
                                    "${blatitude},${blongitude}"
                                )
                            }
                            "高德地图" -> {
                                goToNaviMap(
                                    context,
                                    context.packageName,
                                    showName,
                                    latitude,
                                    longitude,
                                    "0",
                                    "0"
                                )
                            }
                            "腾讯地图" -> {
                                goToTencentMap(
                                    context,
                                    "drive",
                                    "",
                                    "",
                                    "",
                                    showName,
                                    "${latitude},${longitude}",
                                    "",
                                    context.packageName
                                )
                            }
                        }

                        mapDialog.dismiss()
                    }

                }
            }
            mapDialog.show()
        } else {
            showCenterToast(context, "暂未找到第三方导航，请先下载导航哦 ")
        }
    }

    fun isAvilible(context: Context, packageName: String): Boolean {
        val packageManager: PackageManager = context.packageManager //获取packagemanager

        //获取所有已安装程序的包信息
        val pinfo = packageManager.getInstalledPackages(0)

        //用于存储所有已安装程序的包名
        var pName: MutableList<String> = mutableListOf()

        if (pinfo != null) {
            for (i in 0 until pinfo.size) {
                val pn = pinfo[i].packageName
                pName.add(pn)
            }
        }
        return pName.contains(packageName) //判断pName中是否有目标程序的包名，有TRUE，没有FALSE

    }

    /** 腾讯地图 Uri 标识 */
    const val BASE_URL = "qqmap://map/"


    /**
     * 启动高德App进行导航
     * <h3>Version</h3> 1.0
     * <h3>CreateTime</h3> 2016/6/27,13:58
     * <h3>UpdateTime</h3> 2016/6/27,13:58
     * <h3>CreateAuthor</h3>
     * <h3>UpdateAuthor</h3>
     * <h3>UpdateInfo</h3> (此处输入修改内容,若无修改可不写.)
     *
     * @param sourceApplication 必填 第三方调用应用名称。如 amap
     * @param dname 非必填 POI 名称
     * @param lat 必填 纬度
     * @param lon 必填 经度
     * @param dev 必填 是否偏移(0:lat 和 lon 是已经加密后的,不需要国测加密; 1:需要国测加密)
     * @param style 必填 导航方式(0 速度快; 1 费用少; 2 路程短; 3 不走高速；4 躲避拥堵；5 不走高速且避免收费；6 不走高速且躲避拥堵；7 躲避收费和拥堵；8 不走高速躲避收费和拥堵))
     */
    fun goToNaviMap(context: Context, sourceApplication: String?, dname: String?, lat: String?, lon: String?, dev: String?, style: String?) {
        val stringBuffer = StringBuffer("androidamap://route/plan/?").append(sourceApplication)
        if (!TextUtils.isEmpty(dname)) {
            stringBuffer.append("&dname=").append(dname)
        }
        stringBuffer.append("&dlat=").append(lat)
            .append("&dlon=").append(lon)
            .append("&dev=").append(dev)
            .append("&t=").append(style)
        val intent = Intent("android.intent.action.VIEW", Uri.parse(stringBuffer.toString()))
        intent.setPackage("com.autonavi.minimap")
        context.startActivity(intent)
    }

    /**
     * 调用腾讯地图app驾车导航
     * (此处输入方法执行任务.)
     * <h3>Version</h3> 1.0
     * <h3>CreateTime</h3> 2017/11/9,15:31
     * <h3>UpdateTime</h3> 2017/11/9,15:31
     * <h3>CreateAuthor</h3>
     * <h3>UpdateAuthor</h3>
     * <h3>UpdateInfo</h3> (此处输入修改内容,若无修改可不写.)
     * @param context
     * @param from  选 出发地址
     * @param fromcoord 选 出发经纬度   移动端如果起点名称和起点坐标均未传递，则使用当前定位位置作为起点 如 39.9761,116.3282
     * @param to  必 目标地址
     * @param tocoord  必 目标经纬度 39.9761,116.3282
     * @param policy  选  本参数取决于type参数的取值
     * 公交：type=bus，policy有以下取值 0：较快捷 1：少换乘 2：少步行 3：不坐地铁
     * 驾车：type=drive，policy有以下取值 0：较快捷 1：无高速 2：距离 policy的取值缺省为0
     * @param coord_type  选 坐标类型，取值如下：1 GPS  2 腾讯坐标（默认）  如果用户指定该参数为非腾讯地图坐标系，则URI API自动进行坐标处理，以便准确对应到腾讯地图底图上。
     * @param type  必 公交：bus  驾车：drive  步行：walk（仅适用移动端）
     * @param referer  必  调用来源，一般为您的应用名称，为了保障对您的服务，请务必填写！
     */
    fun goToTencentMap(
        context: Context, @NonNull type: String?, coord_type: String?, from: String?,
        fromcoord: String?, @NonNull to: String?, @NonNull tocoord: String?, policy: String?, @NonNull referer: String?,
    ) {
        val stringBuffer = StringBuffer(BASE_URL)
            .append("routeplan?")
            .append("type=")
            .append(type)
            .append("&to=")
            .append(to)
            .append("&tocoord=")
            .append(tocoord)
            .append("&referer=")
            .append(referer)
        if (!TextUtils.isEmpty(from)) {
            stringBuffer.append("&from=").append(from)
        }
        if (!TextUtils.isEmpty(fromcoord)) {
            stringBuffer.append("&fromcoord=").append(fromcoord)
        }
        if (!TextUtils.isEmpty(policy)) {
            stringBuffer.append("&policy=").append(policy)
        }
        if (!TextUtils.isEmpty(coord_type)) {
            stringBuffer.append("&coord_type=").append(coord_type)
        }
        val intent = Intent()
        intent.data = Uri.parse(stringBuffer.toString())
        context.startActivity(intent)
    }


    /**
     * 百度地图
     * (此处输入方法执行任务.)
     * <h3>Version</h3> 1.0
     * <h3>CreateTime</h3> 2017/11/9,15:31
     * <h3>UpdateTime</h3> 2017/11/9,15:31
     * <h3>CreateAuthor</h3>
     * <h3>UpdateAuthor</h3>
     * <h3>UpdateInfo</h3> (此处输入修改内容,若无修改可不写.)
     * "baidumap://map/direction?region=beijing&origin=39.98871,116.43234&destination=西直门&coord_type=bd09ll&mode=driving&src=andr.baidu.openAPIdemo"
     * @param context 上下文
     * @param coord_type coord_type 可选 坐标类型，可选参数，默认为bd09经纬度坐标
     * @param src  必选 调用来源，规则：companyName|appName。
     * @param location 经纬度 例如：39.9761,116.3282
     */
    fun goToBaiduMap(context: Context, destination: String?, coord_type: String?, @NonNull src: String?, @NonNull location: String?) {
        val stringBuffer = StringBuffer("baidumap://map/direction?")
        if (!TextUtils.isEmpty(coord_type)) {
            stringBuffer.append("coord_type=").append(coord_type)
        }
        if (!TextUtils.isEmpty(destination)) {
            stringBuffer.append("&destination=").append("name:$destination").append("|latlng:$location")
        } else {
            stringBuffer.append("&destination=$location")
        }
        stringBuffer.append("&mode=").append("driving")
        stringBuffer.append("&src=").append(src)
        val intent = Intent()
        intent.data = Uri.parse(stringBuffer.toString())
        context.startActivity(intent)
    }
}