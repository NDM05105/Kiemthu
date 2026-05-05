package com.backend.travelgo.security.service;

import com.backend.travelgo.config.APIResponse;
import com.backend.travelgo.dto.request.LoginRequest;
import com.backend.travelgo.dto.response.LoginResponse;
import com.backend.travelgo.entity.Account;
import com.backend.travelgo.entity.Order;
import com.backend.travelgo.entity.Promotion;
import com.backend.travelgo.entity.User;
import com.backend.travelgo.entity.enums.AccountRole;
import com.backend.travelgo.entity.enums.AccountStatus;
import com.backend.travelgo.mapper.AccountMapper;
import com.backend.travelgo.repository.AccountRepository;
import com.backend.travelgo.repository.OrderRepository;
import com.backend.travelgo.repository.PromotionRepository;
import com.backend.travelgo.repository.UserRepository;
import com.backend.travelgo.security.JwtUtil;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.Authentication;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class LoginService {

    private final AccountRepository accountRepository;
    private final UserRepository userRepository;
    private final OrderRepository orderRepository;
    private final PromotionRepository promotionRepository;
    private final AccountMapper accountMapper;
    private final JwtUtil jwtUtil;

    public APIResponse<LoginResponse> login(LoginRequest request) {

        // 1. Lấy tài khoản USER
        Account account = accountRepository.findByEmailAndRoleAndDeletedAtIsNull(
                request.getEmail(),
                AccountRole.USER).orElse(null);

        if (account == null || account.getDeletedAt() != null) {
            return APIResponse.error("Tài khoản không tồn tại. Vui lòng đăng ký.");
        }

        // 2. Kiểm tra mật khẩu
        if (!account.getPassword().equals(request.getPassword())) {
            return APIResponse.error("Mật khẩu không chính xác.");
        }

        // 3. Kiểm tra trạng thái
        if (account.getStatus() != AccountStatus.ACTIVE) {
            return APIResponse.error("Tài khoản chưa được kích hoạt hoặc đã bị khóa.");
        }

        // 4. Lấy user
        User user = userRepository.findByAccount(account).orElse(null);

        boolean isFirstLogin = account.getLastActivity() == null ||
                account.getLastActivity().equals(account.getCreatedAt());

        String specialMessage = null;

        // 5. Xử lý logic nghiệp vụ
        if (isFirstLogin) {
            specialMessage = "🎉 Chào mừng! Bạn đã nhận voucher dành cho người mới.";
        } else {
            Order lastOrder = orderRepository
                    .findTopByUserIdAndDeletedAtIsNullOrderByDateDesc(user.getId());

            if (lastOrder != null) {
                LocalDate today = LocalDate.now();

                boolean threeMonthsNoOrder = lastOrder.getDate().toLocalDate().plusMonths(3).isBefore(today);

                boolean threeMonthsInactive = account.getLastActivity() != null &&
                        account.getLastActivity().toLocalDate().plusMonths(3).isBefore(today);

                if (threeMonthsNoOrder && threeMonthsInactive) {

                    Optional<Promotion> returnVoucher = promotionRepository.findByCodeAndDeletedAtIsNull("TRAVELAGAIN");

                    if (returnVoucher.isPresent()) {
                        user.getPromotions().add(returnVoucher.get());
                        userRepository.save(user);
                    }
                    specialMessage = "👏 Chào mừng quay trở lại! Bạn đã nhận được 1 voucher giảm giá.";
                }
            }
        }

        // 6. Cập nhật lastActivity
        account.setLastActivity(java.time.LocalDateTime.now());
        accountRepository.save(account);

        // 7. Tạo response
        LoginResponse response = accountMapper.toLoginResponse(account, user);

        // 8. SINH JWT
        String token = jwtUtil.generateToken(
                account.getEmail(),
                account.getRole());
        response.setToken(token);

        // 9. Trả message về FE
        if (specialMessage != null) {
            response.setMessage(specialMessage);
        } else {
            response.setMessage("Đăng nhập thành công!");
        }

        return APIResponse.success(response);
    }

    public APIResponse<Void> logout() {
        return APIResponse.success(null);
    }
}
