package com.example.aishoppingassistant.data.repository

import com.example.aishoppingassistant.domain.model.ChatMessage
import com.example.aishoppingassistant.domain.model.ChatResponse
import com.example.aishoppingassistant.domain.repository.ChatBotRepository
import javax.inject.Inject

class ChatBotRepositoryImpl @Inject constructor() : ChatBotRepository {

    override suspend fun sendMessage(
        message: String,
        context: List<ChatMessage>
    ): Result<ChatResponse> {
        val reply = when {
            message.contains("giá", ignoreCase = true) || message.contains("price", ignoreCase = true) ->
                "Bạn có thể xem giá chi tiết trên trang sản phẩm. Mọi sản phẩm đều có giá niêm yết rõ ràng."
            message.contains("giảm giá", ignoreCase = true) || message.contains("khuyến mãi", ignoreCase = true) || message.contains("discount", ignoreCase = true) ->
                "Hiện shop đang có chương trình giảm giá cho đơn hàng đầu tiên. Bạn hãy nhập mã WELCOME20 để được giảm 20% nhé!"
            message.contains("ship", ignoreCase = true) || message.contains("giao hàng", ignoreCase = true) || message.contains("vận chuyển", ignoreCase = true) ->
                "Shop hỗ trợ giao hàng toàn quốc. Thời gian giao dự kiến 3-5 ngày làm việc. Miễn phí giao hàng cho đơn từ 500.000đ."
            message.contains("đổi trả", ignoreCase = true) || message.contains("hoàn tiền", ignoreCase = true) || message.contains("refund", ignoreCase = true) ->
                "Bạn có thể đổi trả trong vòng 7 ngày kể từ ngày nhận hàng. Sản phẩm cần còn nguyên tem mác và chưa qua sử dụng."
            message.contains("size", ignoreCase = true) || message.contains("kích cỡ", ignoreCase = true) ->
                "Bạn vui lòng tham khảo bảng size trong phần mô tả sản phẩm. Nếu cần tư vấn thêm, hãy nhắn cho shop nhé!"
            else ->
                "Cảm ơn bạn đã liên hệ! Shop sẽ phản hồi trong thời gian sớm nhất. Bạn có thể duyệt thêm sản phẩm tại trang chủ."
        }
        return Result.success(ChatResponse(reply, listOf("Xem sản phẩm mới", "Khuyến mãi hiện tại", "Chính sách đổi trả")))
    }

    override suspend fun getRecommendations(userPreferences: String): Result<ChatResponse> {
        return Result.success(
            ChatResponse(
                reply = "Dựa trên sở thích của bạn, shop gợi ý các sản phẩm: Áo thun cotton, Giày sneaker Nike, Túi xách da. Ghé trang chủ để xem chi tiết nhé!",
                suggestions = listOf("Áo thun cotton", "Giày sneaker", "Túi xách da")
            )
        )
    }
}
