package com.sisyphe.user.activity

import android.graphics.Color
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.alibaba.android.arouter.facade.annotation.Route
import com.pocket.doraemon.SystemBarIconAppearance
import com.pocket.doraemon.systemBarAppearance
import com.sisyphe.framework.Cache
import com.sisyphe.framework.viewModel.UserViewModel
import com.sisyphe.toolkit.Router
import com.sisyphe.mobile.databinding.LibUserActivityPersonalMaterialBinding
import com.sisyphe.user.util.short
import dagger.hilt.android.AndroidEntryPoint
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject

@AndroidEntryPoint
@Route(path = Router.ActivityScope.personalMaterial, name = "个人资料")
class PersonalMaterialActivity : AppCompatActivity() {

    private lateinit var binding: LibUserActivityPersonalMaterialBinding

    @Inject
    lateinit var userViewModel: UserViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = LibUserActivityPersonalMaterialBinding.inflate(layoutInflater)
        setContentView(binding.root)

        systemBarAppearance {
            systemWindowFits(false)
            statusBarIconAppearance(SystemBarIconAppearance.BLACK)
            statusBarColor(Color.WHITE)
        }

        binding.libUserActivityPersonalMaterialNavBack.setOnClickListener { onBackPressedDispatcher.onBackPressed() }

        val nickname = Cache.userInfo?.nickName
        if (null != nickname && "null" != nickname.lowercase()) {
            binding.libUserActivityPersonalMaterialNickName.text = String.format("%s", nickname)
        }

        binding.libUserActivityPersonalMaterialGender.text = String.format("%s", Cache.userInfo?.gender?.alias)

        val avatar = Cache.userInfo?.avatarUrl
        if (null != avatar && "null" != avatar.lowercase()) {
            binding.libUserActivityPersonalMaterialAvatar.text = String.format("%s", avatar)
        }
    }

    override fun onPostCreate(savedInstanceState: Bundle?) {
        super.onPostCreate(savedInstanceState)
        userViewModel.getExtUserInfo().observe(this) {
            binding.libUserActivityPersonalMaterialTheme.text = String.format("%s", it.response?.data?.backgroundImg)
            val slogan = it.response?.data?.displayMessage
            if (null != slogan && "" != slogan && "null" != slogan) {
                if ("null" != slogan.lowercase()) {
                    binding.libUserActivityPersonalMaterialSlogan.text = String.format("%s", slogan)
                } else {
                    binding.libUserActivityPersonalMaterialSlogan.text = String.format("%s", "这个人很懒，什么都没有介绍。")
                }
            } else {
                binding.libUserActivityPersonalMaterialSlogan.text = String.format("%s", "这个人很懒，什么都没有介绍。")
            }
            val age = Cache.userInfo?.birthDate
            if (null != age) {
                binding.libUserActivityPersonalMaterialAge.text =
                    String.format("%s", SimpleDateFormat("yyyy-MM-dd", Locale.CHINA).format(age).short())
//                binding.libUserActivityPersonalMaterialAgeView.visibility = View.VISIBLE
//                binding.libUserActivityPersonalMaterialAgeSpace.visibility = View.VISIBLE
            } else {
                binding.libUserActivityPersonalMaterialAge.text =
                    String.format("%s", "未知")
//                binding.libUserActivityPersonalMaterialAgeView.visibility = View.GONE
//                binding.libUserActivityPersonalMaterialAgeSpace.visibility = View.GONE
            }

            val city = Cache.userInfo?.cityName
            if (true == city?.isNotEmpty() && "null" != city.lowercase()) {
                binding.libUserActivityPersonalMaterialCity.text = String.format("%s", city)
//                binding.libUserActivityPersonalMaterialCityView.visibility = View.VISIBLE
//                binding.libUserActivityPersonalMaterialCitySpace.visibility = View.VISIBLE
            } else {
                binding.libUserActivityPersonalMaterialCity.text = String.format("%s", "未知")
//                binding.libUserActivityPersonalMaterialCityView.visibility = View.GONE
//                binding.libUserActivityPersonalMaterialCitySpace.visibility = View.GONE
            }
        }
    }

}