package com.backend.travelgo.security.service;

import com.backend.travelgo.config.APIResponse;
import com.backend.travelgo.dto.request.ChangePasswordRequest;
import com.backend.travelgo.dto.request.UpdateProfileRequest;
import com.backend.travelgo.dto.response.ProfileResponse;
import com.backend.travelgo.dto.response.VoucherResponse;
import com.backend.travelgo.entity.Account;
import com.backend.travelgo.entity.Promotion;
import com.backend.travelgo.entity.User;
import com.backend.travelgo.entity.enums.Rank;
import com.backend.travelgo.mapper.AccountMapper;
import com.backend.travelgo.mapper.PromotionMapper;
import com.backend.travelgo.repository.AccountRepository;
import com.backend.travelgo.repository.PromotionRepository;
import com.backend.travelgo.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import jakarta.transaction.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserService {
    private final AccountRepository accountRepository;
    private final UserRepository userRepository;
    private final AccountMapper mapper;
    private final CloudinaryService cloudinaryService;
    private final PromotionMapper promotionMapper;
    private final PromotionRepository promotionRepository;

    // set rank user theo điểm trong account
    private Rank getRankByPoint(int point) {
        if (point >= 2000)
            return Rank.DIAMOND;
        else if (point >= 1000)
            return Rank.GOLD;
        else if (point >= 500)
            return Rank.SILVER;
        else
            return Rank.BRONZE;
    }

    // lấy thông tin người dùng
    public APIResponse<?> getProfile(Integer id) {
        try {
            Optional<Account> accountOpt = accountRepository.findById(id);
            if (accountOpt.isEmpty())
                return APIResponse.notFound();
            Account account = accountOpt.get();

            Optional<User> userOpt = userRepository.findByAccountId(account.getId());
            if (userOpt.isEmpty())
                return APIResponse.notFound();
            User user = userOpt.get();

            // Tính rank theo điểm
            Rank newRank = getRankByPoint(account.getPoint());
            user.setRank(newRank);
            userRepository.save(user); // cập nhật vào DB

            // Tạo response
            ProfileResponse profileResponse = mapper.toProfileResponse(account, user);

            // Gán thêm mô tả tiếng Việt
            profileResponse.setRankDescription(newRank.getDescription());

            return APIResponse.success(profileResponse);

        } catch (Exception e) {
            return APIResponse.error("Lỗi hệ thống: " + e.getMessage());
        }
    }

    // đổi avt
    public APIResponse<?> updateAvatar(Integer accountId, MultipartFile file) {
        try {
            // Kiểm tra tài khoản tồn tại
            Optional<Account> accountOpt = accountRepository.findById(accountId);
            if (accountOpt.isEmpty()) {
                return APIResponse.notFound();
            }

            // Kiểm tra file rỗng
            if (file == null || file.isEmpty()) {
                return APIResponse.error("File ảnh trống!");
            }

            // Kiểm tra loại file ảnh
            String contentType = file.getContentType();
            if (contentType == null || !contentType.startsWith("image/")) {
                return APIResponse.error("Chỉ được phép tải lên file ảnh (jpg, png, gif,...)!");
            }

            // Giới hạn dung lượng
            if (file.getSize() > 10 * 1024 * 1024) {
                return APIResponse.error("Ảnh vượt quá kích thước tối đa 10MB!");
            }

            Account account = accountOpt.get();

            // Upload ảnh lên Cloudinary
            String imageUrl = cloudinaryService.uploadImage(file);

            // Cập nhật ảnh mới
            account.setImageURL(imageUrl);
            accountRepository.save(account);

            return APIResponse.success("Cập nhật ảnh đại diện thành công: " + imageUrl);
        } catch (Exception e) {
            return APIResponse.error("Lỗi khi cập nhật ảnh đại diện: " + e.getMessage());
        }
    }

    // update thông tin người dùng
    @Transactional
    public APIResponse<?> updateProfile(Integer accountId, UpdateProfileRequest request) {
        try {
            // Kiểm tra tài khoản tồn tại
            Optional<Account> accountOpt = accountRepository.findById(accountId);
            if (accountOpt.isEmpty()) {
                return APIResponse.notFound();
            }

            Account account = accountOpt.get();

            // Lấy thông tin User liên kết với Account
            Optional<User> userOpt = userRepository.findByAccountId(account.getId());
            if (userOpt.isEmpty()) {
                return APIResponse.notFound();
            }

            User user = userOpt.get();

            // Cập nhật fullName
            if (request.getFullName() != null && !request.getFullName().trim().isEmpty()) {
                user.setFullname(request.getFullName().trim());
            }

            // Cập nhật phoneNumber
            if (request.getPhoneNumber() != null && !request.getPhoneNumber().trim().isEmpty()) {
                user.setPhoneNumber(request.getPhoneNumber().trim());
            }

            // Cập nhật dateOfBirth
            if (request.getDateOfBirth() != null) {
                user.setDateOfBirth(request.getDateOfBirth());
            }

            // Lưu thông tin cập nhật vào database
            userRepository.save(user);

            // trả về thông tin đã cập nhật
            ProfileResponse profileResponse = mapper.toProfileResponse(account, user);
            return APIResponse.success(profileResponse);

        } catch (Exception e) {
            return APIResponse.error("Lỗi khi cập nhật thông tin cá nhân: " + e.getMessage());
        }
    }

    // đổi mật khẩu
    @Transactional
    public APIResponse<?> changePassword(Integer accountId, ChangePasswordRequest request) {
        try {
            // 1. Kiểm tra tài khoản tồn tại
            Optional<Account> accountOpt = accountRepository.findById(accountId);
            if (accountOpt.isEmpty()) {
                return APIResponse.notFound();
            }

            Account account = accountOpt.get();

            // 2. Kiểm tra mật khẩu cũ và mật khẩu cũ không được trùng mật khẩu mới
            if (!account.getPassword().equals(request.getOldPassword())) {
                return APIResponse.error("Mật khẩu cũ không chính xác!");
            }
            if (request.getNewPassword().equals(request.getOldPassword())) {
                return APIResponse.error("Mật khẩu mới không được trùng với mật khẩu cũ!");
            }

            // 3. Kiểm tra xác nhận mật khẩu mới
            if (!request.getNewPassword().equals(request.getConfirmPassword())) {
                return APIResponse.error("Mật khẩu xác nhận không khớp!");
            }

            // 4. Kiểm tra độ mạnh của mật khẩu mới
            String password = request.getNewPassword();
            if (password.length() < 6 ||
                    !password.matches("^(?=.*[A-Z])(?=.*[a-z])(?=.*[!@#$%^&*()_+\\-={}\\[\\]:;\"'<>?,./]).+$")) {
                return APIResponse
                        .error("Mật khẩu mới phải có ít nhất 6 ký tự, bao gồm chữ hoa, chữ thường và ký tự đặc biệt!");
            }

            // 5. Cập nhật mật khẩu
            account.setPassword(password);
            accountRepository.save(account);

            return APIResponse.success("Đổi mật khẩu thành công!");

        } catch (Exception e) {
            return APIResponse.error("Lỗi khi đổi mật khẩu: " + e.getMessage());
        }
    }

    // lấy user theo id
    public User getUserById(Integer id) throws Exception {
        User u = userRepository.findById(id).orElseThrow(() -> new Exception("Không tìm thấy người dùng"));
        return u;
    }

    // lấy user theo account id
    public User getUserByAccountId(Integer accountId) throws Exception {
        User u = userRepository.findByAccountId(accountId)
                .orElseThrow(() -> new Exception("Không tìm thấy người dùng"));
        return u;
    }

    // //lấy voucher theo user
    // public List<VoucherResponse> getVoucherByUser(Integer accountID){
    // Optional<User> u = userRepository.findByAccountId(accountID);
    // User user = u.get();
    // List<Promotion> vouchers =
    // promotionRepository.findValidVouchers(user.getId(), LocalDate.now());
    // return promotionMapper.toResponseList(vouchers);
    // }
}
