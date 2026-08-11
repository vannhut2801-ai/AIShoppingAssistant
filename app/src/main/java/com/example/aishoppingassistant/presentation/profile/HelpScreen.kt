package com.example.aishoppingassistant.presentation.profile

import com.example.aishoppingassistant.R
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.aishoppingassistant.ui.theme.*
import androidx.compose.ui.res.stringResource

data class FaqItem(
    val question: String,
    val answer: String
)

@Composable
private fun faqList() = listOf(
    FaqItem(
        stringResource(R.string.str_làm_thế_nào_để_e86406),
        stringResource(R.string.str_để_đặt_hàng_bạn_2ecd5a) +
                stringResource(R.string.str_nhấn_vào_sản_phẩm_fb1b3f) +
                stringResource(R.string.str_sau_đó_vào_giỏ_12a12f)
    ),
    FaqItem(
        stringResource(R.string.str_làm_thế_nào_để_0e3a0f),
        stringResource(R.string.str_bạn_có_thể_theo_b96a30) +
                stringResource(R.string.str_phía_dưới_tại_đây_7f9643) +
                stringResource(R.string.str_theo_thời_gian_thực_1fdb9f)
    ),
    FaqItem(
        stringResource(R.string.str_tôi_có_thể_huỷ_d7ca3c),
        stringResource(R.string.str_bạn_có_thể_huỷ_b1d583) +
                stringResource(R.string.str_chuyển_sang_trạng_thái_0c98f3) +
                stringResource(R.string.str_và_nhấn_nút_huỷ_08c7f4)
    ),
    FaqItem(
        stringResource(R.string.str_phương_thức_thanh_toán_89567e),
        stringResource(R.string.str_ai_shopping_assistant_hỗ_18515f) +
                stringResource(R.string.str_thanh_toán_khi_nhận_f52eee) +
                stringResource(R.string.str_thẻ_tín_dụng_ghi_e7c34c) +
                stringResource(R.string.str_ví_momon_48668c) +
                stringResource(R.string.str_ví_zalopaynn_c55cb8) +
                stringResource(R.string.str_bạn_có_thể_quản_8df619)
    ),
    FaqItem(
        stringResource(R.string.str_làm_thế_nào_để_940e8a),
        stringResource(R.string.str_khi_xem_chi_tiết_0b3b08) +
                stringResource(R.string.str_danh_sách_yêu_thích_8018e7) +
                stringResource(R.string.str_chọn_wishlist_bc3539)
    ),
    FaqItem(
        stringResource(R.string.str_chính_sách_đổi_trả_be45ef),
        stringResource(R.string.str_chúng_tôi_chấp_nhận_2392b2) +
                stringResource(R.string.str_bị_lỗi_từ_nhà_78e05f) +
                stringResource(R.string.str_chưa_qua_sử_dụng_dd70e0)
    ),
    FaqItem(
        stringResource(R.string.str_phí_vận_chuyển_được_67b169),
        stringResource(R.string.str_phí_vận_chuyển_được_d85688) +
                stringResource(R.string.str_đơn_hàng_từ_500000đ_b631e3) +
                stringResource(R.string.str_phí_vận_chuyển_sẽ_89dbb9)
    ),
    FaqItem(
        stringResource(R.string.str_tôi_quên_mật_khẩu_9ae1b0),
        stringResource(R.string.str_tại_màn_hình_đăng_53b6fe) +
                stringResource(R.string.str_chúng_tôi_sẽ_gửi_676e62) +
                stringResource(R.string.str_vui_lòng_kiểm_tra_77c81a)
    ),
    FaqItem(
        stringResource(R.string.str_làm_thế_nào_để_5427b8),
        stringResource(R.string.str_bạn_có_thể_liên_5fdd3b) +
                "- Email: support@aishopping.com\n" +
                stringResource(R.string.str_hotline_19005678_800_2200_1e64ac) +
                stringResource(R.string.str_chat_trực_tuyến_nhấn_edfc0f) +
                "- Facebook: fb.com/AIShoppingAssistant"
    ),
    FaqItem(
        stringResource(R.string.str_ứng_dụng_có_hỗ_7cf374),
        stringResource(R.string.str_hiện_tại_ứng_dụng_2001ed) +
                stringResource(R.string.str_theo_ngôn_ngữ_hệ_6bb59c)
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HelpScreen(
    onBackClick: () -> Unit = {}
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.help_screen_title), fontWeight = FontWeight.Bold, color = Purple700) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = stringResource(R.string.common_back))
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
            Text(
                stringResource(R.string.str_câu_hỏi_thường_gặp_4c282b),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Purple700,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                stringResource(R.string.str_tìm_câu_trả_lời_18825f),
                style = MaterialTheme.typography.bodyMedium,
                color = OnSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(20.dp))

            faqList().forEach { faq ->
                FaqCard(faq)
                Spacer(modifier = Modifier.height(8.dp))
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Contact section
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Purple50)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        stringResource(R.string.str_bạn_cần_hỗ_trợ_4464e6),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Purple700
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Email: support@aishopping.com\nHotline: 1900-5678 (8:00 - 22:00)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = OnSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
private fun FaqCard(faq: FaqItem) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded },
        colors = CardDefaults.cardColors(containerColor = White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    faq.question,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = OnSurface,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = if (expanded) stringResource(R.string.str_thu_gọn_5d7176) else "Mở rộng",
                    tint = Purple700
                )
            }
            AnimatedVisibility(visible = expanded) {
                Column {
                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.1f))
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        faq.answer,
                        style = MaterialTheme.typography.bodyMedium,
                        color = OnSurfaceVariant
                    )
                }
            }
        }
    }
}
