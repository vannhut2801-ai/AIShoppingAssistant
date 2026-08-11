package com.example.aishoppingassistant.presentation.profile

import com.example.aishoppingassistant.R
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.aishoppingassistant.ui.theme.*
import androidx.compose.ui.res.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacyScreen(
    onBackClick: () -> Unit = {}
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.privacy_screen_title), fontWeight = FontWeight.Bold, color = Purple700) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Filled.ArrowBack, stringResource(R.string.common_back))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = White)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            Text(stringResource(R.string.privacy_screen_title),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = Purple700,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(stringResource(R.string.help_last_updated),
                style = MaterialTheme.typography.bodySmall,
                color = OnSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(24.dp))

            PrivacySection(
                title = stringResource(R.string.privacy_section1_title),
                content = stringResource(R.string.str_ai_shopping_assistant_chúng_4ac528) +
                        stringResource(R.string.str_chính_sách_bảo_mật_aeac35) +
                        stringResource(R.string.str_của_bạn_khi_bạn_86ea54)
            )

            PrivacySection(
                title = stringResource(R.string.privacy_section2_title),
                content = stringResource(R.string.str_chúng_tôi_có_thể_f47a1b) +
                        stringResource(R.string.str_thông_tin_tài_khoản_13e404) +
                        stringResource(R.string.str_thông_tin_địa_chỉ_85ec99) +
                        stringResource(R.string.str_thông_tin_thanh_toán_86cc25) +
                        stringResource(R.string.str_dữ_liệu_sử_dụng_d7374b) +
                        stringResource(R.string.str_thông_tin_thiết_bị_3d8bb3)
            )

            PrivacySection(
                title = stringResource(R.string.privacy_section3_title),
                content = stringResource(R.string.str_thông_tin_thu_thập_72b138) +
                        stringResource(R.string.str_xử_lý_và_giao_db5d81) +
                        stringResource(R.string.str_cá_nhân_hoá_trải_cd6f58) +
                        stringResource(R.string.str_cải_thiện_chất_lượng_21fad1) +
                        stringResource(R.string.str_gửi_thông_báo_về_f7355e) +
                        stringResource(R.string.str_ngăn_chặn_gian_lận_6bac18) +
                        stringResource(R.string.str_tuân_thủ_các_yêu_9776be)
            )

            PrivacySection(
                title = stringResource(R.string.privacy_section4_title),
                content = stringResource(R.string.str_chúng_tôi_không_bán_55be5c) +
                        stringResource(R.string.str_thông_tin_có_thể_e6cca7) +
                        stringResource(R.string.str_đối_tác_vận_chuyển_5d7132) +
                        stringResource(R.string.str_nhà_cung_cấp_dịch_8a873f) +
                        stringResource(R.string.str_yêu_cầu_pháp_lý_78fbdf) +
                        stringResource(R.string.str_được_sự_đồng_ý_11d8c8)
            )

            PrivacySection(
                title = stringResource(R.string.privacy_section5_title),
                content = stringResource(R.string.str_chúng_tôi_áp_dụng_94bf36) +
                        stringResource(R.string.str_mã_hoá_dữ_liệu_7acc75) +
                        stringResource(R.string.str_mã_hoá_thông_tin_8758a8) +
                        stringResource(R.string.str_xác_thực_hai_lớp_7dc9e3) +
                        stringResource(R.string.str_giới_hạn_quyền_truy_afa4f5) +
                        stringResource(R.string.str_kiểm_tra_bảo_mật_ed6882)
            )

            PrivacySection(
                title = stringResource(R.string.privacy_section6_title),
                content = stringResource(R.string.str_bạn_có_các_quyền_ecee29) +
                        stringResource(R.string.str_quyền_truy_cập_xem_f00b15) +
                        stringResource(R.string.str_quyền_chỉnh_sửa_cập_a92cc6) +
                        stringResource(R.string.str_quyền_xoá_yêu_cầu_e2565d) +
                        stringResource(R.string.str_quyền_từ_chối_từ_a36cea) +
                        stringResource(R.string.str_quyền_khiếu_nại_gửi_032ccf)
            )

            PrivacySection(
                title = stringResource(R.string.privacy_section7_title),
                content = stringResource(R.string.str_chúng_tôi_lưu_trữ_1302bd) +
                        stringResource(R.string.str_và_tuân_thủ_nghĩa_712aeb) +
                        stringResource(R.string.str_30_ngày_trừ_khi_976fc5)
            )

            PrivacySection(
                title = stringResource(R.string.privacy_section8_title),
                content = stringResource(R.string.str_nếu_bạn_có_bất_f1814e) +
                        "Email: privacy@aishopping.com\n" +
                        stringResource(R.string.str_địa_chỉ_tầng_10_ea4638) +
                        stringResource(R.string.str_điện_thoại_19001234_55ea52)
            )

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
private fun PrivacySection(title: String, content: String) {
    Text(
        title,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = Purple700
    )
    Spacer(modifier = Modifier.height(8.dp))
    Text(
        content,
        style = MaterialTheme.typography.bodyMedium,
        color = OnSurface
    )
    Spacer(modifier = Modifier.height(20.dp))
}
