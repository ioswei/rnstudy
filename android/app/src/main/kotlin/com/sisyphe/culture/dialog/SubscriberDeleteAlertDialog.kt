package com.sisyphe.culture.dialog

import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentManager
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gaea.viewModel.CultureViewModel
import com.lego.basic.LegoText
import com.lego.design.lego_design_body_02_400
import com.lego.design.lego_design_label_01_500
import com.lego.design.lego_design_spacing_xl
import com.lego.design.lego_design_title_02_500
import com.lego.modifier.clickableNoInteraction
import com.sisyphe.culture.event.DeleteApplicantEvent
import com.sisyphe.framework.NewUserAwardDialog
import com.sisyphe.framework.widget.BaseDialogFragment
import com.sisyphe.mobile.databinding.LibCultureDeleteSubscriberAlertBinding
import dagger.hilt.android.AndroidEntryPoint
import org.greenrobot.eventbus.EventBus

/**
 * 删除报名人提示框
 */
@AndroidEntryPoint
class SubscriberDeleteAlertDialog : BaseDialogFragment() {

    private var binding: LibCultureDeleteSubscriberAlertBinding? = null
    private var applicantId: String = ""

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = LibCultureDeleteSubscriberAlertBinding.inflate(inflater, container, false)
        binding?.libCultureDeleteSubscriberAlertCompose?.setContent {
            SubscriberDeleteContent()
        }
        return binding?.root
    }


    @Composable
    fun SubscriberDeleteContent(cultureViewModel: CultureViewModel = viewModel()) {

        Box(modifier = Modifier.padding(start = 32.dp, end = 32.dp)) {

            Column(
                modifier = Modifier
                    .background(Color.White, shape = RoundedCornerShape(8.dp))
                    .padding(lego_design_spacing_xl)
            ) {

                LegoText("确认删除该报名人？", attribute = lego_design_title_02_500)

                LegoText("删除后将无法恢复", attribute = lego_design_body_02_400)

                Row(modifier = Modifier.padding(top = lego_design_spacing_xl)) {

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .border(1.dp, color = Color(0xfff0f0f0), shape = RoundedCornerShape(4.dp))
                            .background(Color.White, shape = RoundedCornerShape(4.dp))
                            .clickableNoInteraction {
                                this@SubscriberDeleteAlertDialog.dismiss()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        LegoText("取消", attribute = lego_design_label_01_500)
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .background(Color.Red, shape = RoundedCornerShape(4.dp))
                            .clickableNoInteraction {
                                cultureViewModel
                                    .removeApplicant(applicantId)
                                    .observe(viewLifecycleOwner) {
                                        val response = it.response
                                        if (null != response) {
                                            EventBus
                                                .getDefault()
                                                .post(DeleteApplicantEvent(""))
                                            this@SubscriberDeleteAlertDialog.dismiss()
                                        } else {
                                            Toast
                                                .makeText(requireActivity(), it.errorResponse?.errorMessage, Toast.LENGTH_SHORT)
                                                .show()
                                        }
                                    }

                            },
                        contentAlignment = Alignment.Center
                    ) {
                        LegoText(
                            "删除",
                            attribute = lego_design_label_01_500,
                            color = Color.White
                        )
                    }
                }
            }

        }


    }

    @Preview
    @Composable
    fun SubscriberDeleteContentPreview() {
        SubscriberDeleteContent()
    }

    fun open(fm: FragmentManager, applicantId: String) {
        this.applicantId = applicantId
        show(fm, NewUserAwardDialog::class.simpleName)
    }


    override fun getGravity(): Int {
        return Gravity.CENTER
    }


}