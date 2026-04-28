package com.sisyphe.culture.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.mobile.databinding.LibCultureAdapterMyApplicantListBinding
import com.sisyphe.culture.event.DeleteApplicantEvent
import com.sisyphe.gaea.pojo.response.ApplicantBean
import com.sisyphe.gaea.pojo.response.CredentialsType
import dagger.hilt.android.qualifiers.ActivityContext
import org.greenrobot.eventbus.EventBus
import javax.inject.Inject

class MyApplicantListAdapter @Inject constructor(@ActivityContext private val context: Context) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val arrayList = arrayListOf<ApplicantBean>()

    fun getArrayList() = arrayList

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return Holder(LibCultureAdapterMyApplicantListBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (holder is Holder) {
            val bean = arrayList[position]
            holder.binding.libCultureAdapterMyApplicantListName.text = bean.name
            when (bean.credentialsType) {
                CredentialsType.ID_CARD -> {
                    holder.binding.libCultureAdapterMyApplicantListCardType.text = "身份证"
                }

                CredentialsType.MTP_HK_MACAO -> {
                    holder.binding.libCultureAdapterMyApplicantListCardType.text = "港澳居民来往内地通行证"
                }

                CredentialsType.MTP_TW -> {
                    holder.binding.libCultureAdapterMyApplicantListCardType.text = "台胞证"
                }

                CredentialsType.PASSPORT -> {
                    holder.binding.libCultureAdapterMyApplicantListCardType.text = "护照"
                }
            }
            holder.binding.libCultureAdapterMyApplicantListCardNumber.text = bean.credentialsNo

            holder.binding.libCultureAdapterMyApplicantListDeleteView.setOnClickListener {
                EventBus.getDefault().post(DeleteApplicantEvent(bean.applicantId))
            }
        }
    }

    override fun getItemCount(): Int {
        return arrayList.size
    }

    fun insertData(arrayList: List<ApplicantBean>) {
        this.arrayList.apply {
            this.clear()
            this.addAll(arrayList)
        }

        notifyDataSetChanged()
    }

    fun clear() {
        this.arrayList.clear()
        notifyDataSetChanged()
    }

    inner class Holder(val binding: LibCultureAdapterMyApplicantListBinding) : RecyclerView.ViewHolder(binding.root)
}