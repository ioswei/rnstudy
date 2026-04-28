package com.sisyphe.user.activity.adapter

import android.content.Context
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.res.ResourcesCompat
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.Cache
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.gaea.entity.UserEntity
import com.sisyphe.framework.trackLambda
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibUserAdapterFollowBinding
import kotlinx.coroutines.*
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class PersonalFollowAdapter : RecyclerView.Adapter<RecyclerView.ViewHolder>(), CoroutineScope by MainScope() {

    var items: MutableList<UserEntity> = mutableListOf()

    private var context: Context? = null

    private var block: ((Int, Int, UserEntity) -> Unit)? = null

    var userCode: String? = null

    var sourceFrom = ""

    var searchStr = ""

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        context = parent.context
        val binding = LibUserAdapterFollowBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MyViewHolder(binding)
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (holder is MyViewHolder) {
            val item: UserEntity = items[position]
            val itemUserCode = item.userCode
            val loginUserCode = Cache.userInfo?.userCode

            holder.binding.libUserAdapterFollowName.setTextColor(Color.parseColor("#FF1D1D12"))
            holder.binding.libUserAdapterFollowDescribe.visibility = View.VISIBLE
            holder.binding.libUserAdapterFollowCancelLabel.root.visibility = View.GONE
            var mName = item.name
            if ("WRITE_OFF" == item.status) {
                /*用户注销*/
                holder.binding.libUserAdapterFollowName.setTextColor(Color.parseColor("#FF7A7A7A"))
                holder.binding.libUserAdapterFollowDescribe.visibility = View.INVISIBLE
                holder.binding.libUserAdapterFollowCancelLabel.root.visibility = View.VISIBLE
                mName = ""
                holder.binding.libUserAdapterFollowState.setBackgroundResource(R.drawable.lib_user_shape_gray_radius_30)
                holder.binding.libUserAdapterFollowStateContent.setTextColor(Color.parseColor("#C1C1C1"))
            } else {
                holder.binding.libUserAdapterFollowState.setBackgroundResource(R.drawable.lib_user_selector_personal_homepage_follow_state_line_bg)
                context?.resources?.let {
                    holder.binding.libUserAdapterFollowStateContent.setTextColor(
                        ResourcesCompat.getColorStateList(it, R.color.lib_user_selector_personal_homepage_follow_line_state, null)
                    )
                }
            }
            holder.binding.libUserAdapterFollowHead.apply {
                bindData(item)
            }
            holder.binding.libUserAdapterFollowIcon.apply {
                bindData(item)
            }
            holder.binding.libUserAdapterFollowName.apply {
                text = mName
            }

            val personalDesc = if (item.displayMessage != "" && "null" != item.displayMessage) {
                item.displayMessage
            } else {
                "这个人很懒，什么都没有介绍。"
            }

            holder.binding.libUserAdapterFollowDescribe.text = personalDesc
            var drawableLeftResources = R.drawable.lib_user_ic_personal_homepage_fallow_line_add
            var fallowStateText = "关注"
            holder.binding.libUserAdapterFollowState.isSelected = true
            holder.binding.libUserAdapterFollowStateContent.isSelected = true
            when (item.focusStatus) {
                null -> {
                    /*+关注*/
                    drawableLeftResources = if ("WRITE_OFF" == item.status) {
                        R.drawable.lib_user_ic_personal_homepage_fallow_line_add_gray
                    } else {
                        R.drawable.lib_user_ic_personal_homepage_fallow_line_add
                    }
                    fallowStateText = "关注"
                    holder.binding.libUserAdapterFollowState.isSelected = true
                    holder.binding.libUserAdapterFollowStateContent.isSelected = true
                }

                1 -> {
                    /*+关注*/
                    drawableLeftResources = if ("WRITE_OFF" == item.status) {
                        R.drawable.lib_user_ic_personal_homepage_fallow_line_add_gray
                    } else {
                        R.drawable.lib_user_ic_personal_homepage_fallow_line_add
                    }
                    fallowStateText = "关注"
                    holder.binding.libUserAdapterFollowState.isSelected = true
                    holder.binding.libUserAdapterFollowStateContent.isSelected = true
                }

                2 -> {
                    /*已关注*/
                    drawableLeftResources = //if ("WRITE_OFF" == item.status) {
//                        R.drawable.lib_user_ic_personal_homepage_fallow_line_already_gray
//                    } else {
                        R.drawable.lib_user_ic_personal_homepage_fallow_line_already
//                    }
                    fallowStateText = "已关注"
                    holder.binding.libUserAdapterFollowState.isSelected = false
                    holder.binding.libUserAdapterFollowStateContent.isSelected = false
                }

                3 -> {
                    /*互相关注*/
                    drawableLeftResources = if ("WRITE_OFF" == item.status) {
                        R.drawable.lib_user_ic_personal_homepage_fallow_line_all_gray
                    } else {
                        R.drawable.lib_user_ic_personal_homepage_fallow_line_all
                    }
                    fallowStateText = "互相关注"
                    holder.binding.libUserAdapterFollowState.isSelected = false
                    holder.binding.libUserAdapterFollowStateContent.isSelected = false
                }
            }
            // 如果用户为当前用户，则隐藏加关注等状态按钮
            if (itemUserCode == loginUserCode) {
                holder.binding.libUserAdapterFollowState.visibility = View.INVISIBLE
            } else {
                holder.binding.libUserAdapterFollowState.visibility = View.VISIBLE
            }
            // 如果是主人态，设置未读标志
            if (userCode == loginUserCode && item.isRead == 0) {
                holder.binding.libUserAdapterFollowReadPoint.visibility = View.VISIBLE
            } else {
                holder.binding.libUserAdapterFollowReadPoint.visibility = View.GONE
            }
            val drawableLeft = context?.resources?.let { ResourcesCompat.getDrawable(it, drawableLeftResources, null) }
            drawableLeft?.setBounds(0, 0, drawableLeft.minimumWidth, drawableLeft.minimumHeight)
            holder.binding.libUserAdapterFollowStateContent.apply {
                setCompoundDrawables(drawableLeft, null, null, null)
                text = fallowStateText
            }
            holder.binding.libUserAdapterFollowState.setRepeatClickListener {
                if (!(("WRITE_OFF" == item.status) && (item.focusStatus == 1))) {
                    /* 非注销状态 */
                    if (context?.let { LoginJumpUtils.isLoginJump(it, true) } == true) {
                        item.let { block?.invoke(0, position, it) }
                    }
                }
            }
            holder.binding.root.setRepeatClickListener {
                item.let { block?.invoke(1, position, it) }
            }

            if (itemUserCode == loginUserCode) {
                holder.binding.libUserAdapterFollowState.visibility = View.INVISIBLE
            } else {
                holder.binding.libUserAdapterFollowState.visibility = View.VISIBLE
            }

            trackLambda("SearchResultPageSearchResultCardView") {
                buildJsonObject {
                    put("SourcePage", sourceFrom)
                    put("SearchWord", searchStr)
                    put("CurrentTab", "用户")
                    put("IsDefaultFillWord", if (searchStr.isNotEmpty()) "否" else "是")
                    put("IsExistBestMatch", "否")
                    put("IsBestMatch", "否")
                    put("SearchResultType", "用户")
                    put("SearchResultCode", item.userCode)
                    put("SearchResultName", item.name)
                    put("DisplaySortNo", position + 1)
                }
            }
        }
    }

    override fun getItemCount(): Int {
        return items.size
    }

    fun onClick(block: ((Int, Int, UserEntity) -> Unit)?) {
        this.block = block
    }

    fun insertData(data: MutableList<UserEntity>?) {
        items.clear()
        data?.let {
            items.addAll(data)
        }
        notifyDataSetChanged()
    }

    fun addData(data: MutableList<UserEntity>?) {
        data?.let {
            items.addAll(data)
        }
        notifyDataSetChanged()
    }

    /**
     * 更新自己信息（主要隐藏关注按钮），800毫秒延迟解决登录返回登录用户信息并没有获取到的问题
     * */
    fun updateSelfFollow() {
        launch(Dispatchers.IO) {
            delay(800)
            for (index in 0..items.size) {
                if (items.size > index) {
                    val itemUserCode = items[index].userCode
                    val loginUserCode = Cache.userInfo?.userCode
                    if (itemUserCode == loginUserCode || itemUserCode == userCode) {
                        withContext(Dispatchers.Main) {
                            notifyItemChanged(index)
                        }
                        break
                    }
                }
            }
        }
    }

    fun onDestroyAdapter() {
        cancel()
    }

    inner class MyViewHolder(var binding: LibUserAdapterFollowBinding) : RecyclerView.ViewHolder(binding.root)
}