package com.sisyphe.framework.widget;

import android.content.Context;
import android.util.AttributeSet;
import android.view.View;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.sisyphe.framework.R;
import com.sisyphe.framework.widget.adapter.SelectAreaAdapter;
import com.sisyphe.framework.widget.adapter.SelectCityAdapter;
import com.sisyphe.framework.widget.adapter.SelectProvinceAdapter;
import com.sisyphe.gaea.entity.AreaEntity;
import com.sisyphe.toolkit.ToastUtil;

import java.util.ArrayList;
import java.util.List;

/**
 * 选择省市区 弹框
 */
public class AddressPickerView extends RelativeLayout implements View.OnClickListener {

    private AreaEntity currentProvinceModel = null;
    private AreaEntity currentCityModel = null;
    private AreaEntity currentAreaModel = null;
    private ConstraintLayout rlProvince;
    private TextView tvProvince;
    private View viewProvince;
    private ConstraintLayout rlCity;
    private TextView tvCity;
    private View viewCity;
    private ConstraintLayout rlArea;
    private TextView tvArea;
    private View viewArea;
    private RecyclerView recyclerView;
    private SelectProvinceAdapter selectProvinceAdapter;
    private SelectCityAdapter selectCityAdapter;
    private SelectAreaAdapter selectAreaAdapter;
    private String provinceCode = "";
    private String cityCode = "";
    private String areaCode = "";
    private boolean mIsShowArea = true;
    private OnSelectAddressCallBack onSelectAddressCallBack;

    private int provincePostion = -1;
    private int cityPostion = -1;

    private List<AreaEntity> areaList = new ArrayList<>();

    public AddressPickerView(Context context) {
        super(context);
        init(context);
    }

    public AddressPickerView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }


    public AddressPickerView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    public void setCode(String provinceCode, String cityCode, String areaCode) {
        this.provinceCode = provinceCode;
        this.cityCode = cityCode;
        this.areaCode = areaCode;

        initSelected(provinceCode, cityCode, areaCode);
    }

    /**
     * 初始化
     */
    private void init(Context context) {
        View rootView = inflate(context, R.layout.lib_framework_address_picker_view, this);
        rlProvince = rootView.findViewById(R.id.rl_province);
        tvProvince = rootView.findViewById(R.id.tv_province);
        viewProvince = rootView.findViewById(R.id.view_province);
        rlCity = rootView.findViewById(R.id.rl_city);
        tvCity = rootView.findViewById(R.id.tv_city);
        viewCity = rootView.findViewById(R.id.view_city);
        rlArea = rootView.findViewById(R.id.rl_area);
        tvArea = rootView.findViewById(R.id.tv_area);
        viewArea = rootView.findViewById(R.id.view_area);

        recyclerView = rootView.findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(context));

        rlProvince.setOnClickListener(this);
        rlCity.setOnClickListener(this);
        rlArea.setOnClickListener(this);

//        cityModelLists = new ArrayList<>();
        // 初始化默认的本地数据  也提供了方法接收外面数据
//        recyclerView.post(this::initData);
    }

    public void insertData(List<AreaEntity> arrayList, boolean isShowArea) {
        areaList.clear();
        areaList.addAll(arrayList);
        mIsShowArea = isShowArea;
        if (!arrayList.isEmpty()) {
            initProvinceRecycleView(arrayList);
            recyclerView.setAdapter(selectProvinceAdapter);
        }
    }

    /**
     * 根据外部code 显示选中
     */
    public void initSelected(String provinceCode, String cityCode, String areaCode) {
        for (AreaEntity provinceEntity : areaList) {
            if (provinceEntity.getId().equals(provinceCode)) {
                provinceEntity.setSelect(true);
                currentProvinceModel = provinceEntity;
                rlProvince.setVisibility(VISIBLE);
                tvProvince.setText(currentProvinceModel.getName());
                viewProvince.setVisibility(GONE);
            } else {
                provinceEntity.setSelect(false);
            }
        }

        initProvinceRecycleView(areaList);

        if (currentProvinceModel != null) {
            for (AreaEntity cityEntity : currentProvinceModel.getChild()) {
                if (cityEntity.getId().equals(cityCode)) {
                    cityEntity.setSelect(true);
                    currentCityModel = cityEntity;
                    rlCity.setVisibility(VISIBLE);
                    tvCity.setText(currentCityModel.getName());
                    viewCity.setVisibility(GONE);
                } else {
                    cityEntity.setSelect(false);
                }
            }
            initCityRecycle(currentProvinceModel.getChild());
        }


        if (currentCityModel != null) {
            for (AreaEntity countyEntity : currentCityModel.getChild()) {
                if (countyEntity.getId().equals(areaCode)) {
                    countyEntity.setSelect(true);
                    currentAreaModel = countyEntity;
                    rlArea.setVisibility(VISIBLE);
                    tvArea.setText(currentAreaModel.getName());
                    viewArea.setVisibility(VISIBLE);
                } else {
                    countyEntity.setSelect(false);
                }
            }

            initAreaRecycle(currentCityModel.getChild());
            recyclerView.setAdapter(selectAreaAdapter);
        }

    }


    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.rl_province) {
            currentCityModel = null;
            currentAreaModel = null;
            rlArea.setVisibility(GONE);
            cityPostion = -1;
            if (currentProvinceModel != null) {
                tvProvince.setText("请选择省");
                rlCity.setVisibility(GONE);
                selectProvinceAdapter.updateData(provincePostion);
                recyclerView.setAdapter(selectProvinceAdapter);
                selectProvinceAdapter.notifyDataSetChanged();

                if (provincePostion != -1) {
                    recyclerView.scrollToPosition(provincePostion);
                }
            }
        } else if (id == R.id.rl_city) {
            currentAreaModel = null;
            if (currentCityModel != null) {
                tvCity.setText("请选择城市");
                rlArea.setVisibility(GONE);
                selectCityAdapter.updateData(cityPostion);
                recyclerView.setAdapter(selectCityAdapter);
                selectCityAdapter.notifyDataSetChanged();
            }
        } else if (id == R.id.rl_area) {
            if (currentAreaModel != null) {
                for (AreaEntity subBean : currentCityModel.getChild()) {
                    subBean.setSelect(subBean.getId().equals(currentAreaModel.getId()));
                }
                recyclerView.setAdapter(selectAreaAdapter);
                selectAreaAdapter.notifyDataSetChanged();
            }
        }
    }

    /**
     * 初始化省列表
     *
     * @param cityModelLists
     */
    public void initProvinceRecycleView(List<AreaEntity> cityModelLists) {
        selectProvinceAdapter = new SelectProvinceAdapter(cityModelLists);
        selectProvinceAdapter.setOnItemClickListener((adapter, view, position) -> {
            currentProvinceModel = cityModelLists.get(position);
            provincePostion = position;
            //处理直辖市
            if (!mIsShowArea &&
                    (
                            currentProvinceModel.getName().contains("北京") ||
                                    currentProvinceModel.getName().contains("天津") ||
                                    currentProvinceModel.getName().contains("上海") ||
                                    currentProvinceModel.getName().contains("重庆") ||
                                    currentProvinceModel.getName().contains("香港") ||
                                    currentProvinceModel.getName().contains("澳门") ||
                                    currentProvinceModel.getName().contains("台湾")
                    ) &&
                    onSelectAddressCallBack != null
            ) {
                String result_ = currentProvinceModel.getName() + "&" + currentProvinceModel.getId();
                onSelectAddressCallBack.onSelectAddressCallBack(result_);
            } else if (
                    currentProvinceModel.getName().contains("澳门") ||
                            currentProvinceModel.getName().contains("台湾") ||
                            currentProvinceModel.getName().contains("香港")
            ) {
                ToastUtil.toast(getContext(), "该地址暂不支持配送！");
            } else {
                tvProvince.setText(currentProvinceModel.getName());
                viewProvince.setVisibility(GONE);
                rlCity.setVisibility(VISIBLE);
                tvCity.setText("请选择城市");
                viewCity.setVisibility(VISIBLE);
                initCityRecycle(currentProvinceModel.getChild());
                recyclerView.setAdapter(selectCityAdapter);
            }
        });
    }

    /**
     * 初始化城市列表
     *
     * @param subBeanXLists
     */
    public void initCityRecycle(List<AreaEntity> subBeanXLists) {
        selectCityAdapter = new SelectCityAdapter(subBeanXLists);
        selectCityAdapter.setOnItemClickListener((adapter, view, position) -> {
            currentCityModel = subBeanXLists.get(position);
            cityPostion = position;
            tvCity.setText(currentCityModel.getName());
            if (mIsShowArea) {
                viewCity.setVisibility(GONE);
                rlArea.setVisibility(VISIBLE);
                tvArea.setText("选择地区");
                viewArea.setVisibility(VISIBLE);
                initAreaRecycle(currentCityModel.getChild());
                recyclerView.setAdapter(selectAreaAdapter);
            } else if (onSelectAddressCallBack != null) {
                String result_ = currentProvinceModel.getName() + "&" + currentProvinceModel.getId() + "&" + currentCityModel.getName() + "&" + currentCityModel.getId();
                onSelectAddressCallBack.onSelectAddressCallBack(result_);
            }
        });
    }

    /**
     * 初始化区列表
     *
     * @param subBeanXLists
     */
    public void initAreaRecycle(List<AreaEntity> subBeanXLists) {
        selectAreaAdapter = new SelectAreaAdapter(subBeanXLists);
        selectAreaAdapter.setOnItemClickListener((adapter, view, position) -> {
            currentAreaModel = subBeanXLists.get(position);
            tvArea.setText(currentAreaModel.getName());
            if (onSelectAddressCallBack != null) {
                String result_ = currentProvinceModel.getName() + "&" + currentProvinceModel.getId() + "&" + currentCityModel.getName() + "&" + currentCityModel.getId() + "&" + currentAreaModel.getName() + "&" + currentAreaModel.getId();
                onSelectAddressCallBack.onSelectAddressCallBack(result_);
            }
        });
    }

    public void setOnSelectAddressCallBack(OnSelectAddressCallBack onSelectAddressCallBack) {
        this.onSelectAddressCallBack = onSelectAddressCallBack;
    }

    public interface OnSelectAddressCallBack {
        void onSelectAddressCallBack(String address);
    }
}
