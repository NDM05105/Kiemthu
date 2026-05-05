package com.backend.travelgo.security.service;

import com.backend.travelgo.config.APIResponse;
import com.backend.travelgo.dto.request.RegisterRequest;
import com.backend.travelgo.entity.Account;
import com.backend.travelgo.entity.Cart;
import com.backend.travelgo.entity.Promotion;
import com.backend.travelgo.entity.User;
import com.backend.travelgo.entity.enums.AccountRole;
import com.backend.travelgo.entity.enums.AccountStatus;
import com.backend.travelgo.entity.enums.Rank;
import com.backend.travelgo.repository.AccountRepository;
import com.backend.travelgo.repository.CartRepository;
import com.backend.travelgo.repository.PromotionRepository;
import com.backend.travelgo.repository.UserRepository;
import jakarta.mail.internet.MimeMessage;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class RegisterService {
    private final AccountRepository accountRepository;
    private final UserRepository userRepository;
    private final PromotionRepository promotionRepository;
    private final CartRepository cartRepository;
    private final JavaMailSender javaMailSender;

    @Transactional
    public APIResponse<?> register(RegisterRequest request) {
        try {
            // 1️. Kiểm tra nếu đã tồn tại tài khoản USER với email này (chưa xóa)
            if (accountRepository.existsByEmailAndRoleAndDeletedAtIsNull(request.getEmail(), AccountRole.USER)) {
                return APIResponse.error("Email đã tồn tại cho người dùng khác");
            }

            // 2️. Kiểm tra username
            if (userRepository.existsByUsername(request.getUsername())) {
                return APIResponse.error("Username đã tồn tại");
            }

            // 3️. Kiểm tra mật khẩu hợp lệ
            if (request.getPassword().length() < 6 ||
                    !request.getPassword()
                            .matches("^(?=.*[A-Z])(?=.*[a-z])(?=.*[!@#$%^&*()_+\\-={}\\[\\]:;\"'<>?,./]).+$")) {
                return APIResponse.error("Mật khẩu phải từ 6 ký tự và chứa ký tự in hoa, in thường, đặc biệt");
            }

            // 4. Tạo Account mới
            Account account = new Account();
            account.setEmail(request.getEmail());
            account.setPassword(request.getPassword());
            account.setRole(AccountRole.USER);
            account.setStatus(AccountStatus.ACTIVE);
            account.setCreatedAt(LocalDateTime.now());
            account.setImageURL("https://res.cloudinary.com/ddtccmifs/image/upload/v1762243259/avt_default_qexqif.jpg");
            Account savedAccount = accountRepository.save(account);

            // 5. Tạo User mới
            User user = new User();
            user.setFullname(request.getFullName());
            user.setUsername(request.getUsername());
            user.setPhoneNumber(request.getPhoneNumber());
            user.setAccount(savedAccount);
            user.setRank(Rank.BRONZE);
            user.setPromotions(new java.util.HashSet<>());
            User savedUser = userRepository.save(user);

            // 6. Tạo giỏ hàng tương ứng
            Cart cart = new Cart();
            cart.setAccount(savedAccount);
            cart.setCreatedAt(LocalDate.now());
            cartRepository.save(cart);

            // Tặng voucher
            Optional<Promotion> promotionOpt = promotionRepository.findByCodeAndDeletedAtIsNull("NEWUSER");

            if (promotionOpt.isPresent()) {
                Promotion promotion = promotionOpt.get();
                savedUser.getPromotions().add(promotion);
                userRepository.save(savedUser);
            }

            // 7. Gửi email thông báo
            sendWelcomeEmail(request.getEmail(), request.getFullName());

            // 8. Trả về response thành công
            return APIResponse.success("Đăng ký tài khoản thành công cho email: " + request.getEmail());

        } catch (Exception e) {
            return APIResponse.error("Lỗi hệ thống: " + e.getMessage());
        }
    }

    @Async
    public void sendWelcomeEmail(String to, String fullName) {
        try {
            MimeMessage message = javaMailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo(to);
            helper.setSubject("🎉 Chào mừng bạn đến với TravelGo – Tài khoản đã được tạo thành công!");

            String html = """
                    <div style="font-family: Arial, sans-serif; padding: 20px;">
                        <h2 style="color: #2b7cff;">🎉 Chào mừng bạn đến với TravelGo!</h2>

                        <p>Xin chào <b>%s</b>,</p>

                        <p>Cảm ơn bạn đã đăng ký và trở thành thành viên của <b>TravelGo</b>.
                        Tài khoản của bạn đã được tạo thành công, và bạn đã sẵn sàng để khám phá những chuyến đi tuyệt vời cùng chúng tôi!</p>

                        <h3>🌍 Thông tin đăng nhập</h3>
                        <p><b>Email đăng nhập:</b> %s</p>
                        <p><b>Mật khẩu:</b> Mật khẩu bạn đã thiết lập khi đăng ký</p>

                        <p style="color:#d9534f;"><i>🔐 Vui lòng không chia sẻ mật khẩu của bạn với bất kỳ ai.</i></p>

                        <h3>✈️ Bạn có thể làm gì tiếp theo?</h3>
                        <ul>
                            <li>Khám phá các tour hot nhất</li>
                            <li>Xem ưu đãi dành riêng cho thành viên</li>
                            <li>Lưu lại tour yêu thích</li>
                            <li>Đặt tour nhanh chóng chỉ với vài thao tác</li>
                        </ul>

                        <h3>🛎 Hỗ trợ khách hàng</h3>
                        <p>📩 helpdesktravelapp@gmail.com</p>

                        <p>🌐 <a href="https://travelgo.com/faq">Xem FAQ</a></p>

                        <br>
                        <p>Email này được gửi tự động từ hệ thống.</p>
                        <p>Cảm ơn bạn đã chọn <b>TravelGo</b>. Chúc bạn có những trải nghiệm tuyệt vời trên mỗi hành trình!</p>
                    </div>
                    """
                    .formatted(fullName, to);

            helper.setText(html, true);

            javaMailSender.send(message);

        } catch (Exception e) {
            System.out.println("Lỗi gửi email: " + e.getMessage());
        }
    }
}