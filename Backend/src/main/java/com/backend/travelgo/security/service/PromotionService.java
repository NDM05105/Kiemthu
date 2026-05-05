package com.backend.travelgo.security.service;

import com.backend.travelgo.entity.Account;
import com.backend.travelgo.entity.Promotion;
import com.backend.travelgo.entity.User;
import com.backend.travelgo.entity.enums.AccountStatus;
import com.backend.travelgo.repository.AccountRepository;
import com.backend.travelgo.repository.PromotionRepository;
import com.backend.travelgo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class PromotionService {
    @Autowired
    PromotionRepository repo;

    @Autowired
    AccountRepository accountRepo;

    @Autowired
    UserRepository userRepo;

    public List<Promotion> getAllByAccountId(Integer accountId) throws Exception {

        // kiểm tra tài khoản có hoạt động không
        // nếu không
        Account account = accountRepo.findByIdAndStatusAndDeletedAtIsNull(accountId, AccountStatus.ACTIVE)
                .orElseThrow(() -> new Exception("Không tim thấy tài khoản"));

        // nếu có
        // kiểm tra tài khoản có phải là tài khoản USER không
        User user = userRepo.findByAccountId(accountId)
                .orElseThrow(() -> new Exception("Tài khoản người dùng không tồn tại"));

        return repo.findAllByUsersId(user.getId());
    }

    public Promotion usePromotion(String code, Integer accountId) throws Exception {
        // kiểm tra tài khoản có hoạt động không
        // nếu không
        Account account = accountRepo.findByIdAndStatusAndDeletedAtIsNull(accountId, AccountStatus.ACTIVE)
                .orElseThrow(() -> new Exception("Không tim thấy tài khoản"));

        // nếu có
        // kiểm tra tài khoản có phải là tài khoản USER không
        User user = userRepo.findByAccountId(accountId)
                .orElseThrow(() -> new Exception("Tài khoản người dùng không tồn tại"));
        Promotion promotion = repo.findByCodeAndDeletedAtIsNull(code)
                .orElseThrow(() -> new Exception("Không tìm thấy voucher"));
        if (!user.getPromotions().contains(promotion)) {
            throw new Exception("Không tìm thấy voucher");
        } else if (promotion.getEndDate() != null && promotion.getEndDate().isBefore(LocalDate.now())) {
            throw new Exception("Không tìm thấy voucher");
        }
        return promotion;
    }

    public void deleteUserInPromotion(Integer accountId, Integer promotionId) throws Exception {
        // kiểm tra tài khoản có hoạt động không
        // nếu không
        Account account = accountRepo.findByIdAndStatusAndDeletedAtIsNull(accountId, AccountStatus.ACTIVE)
                .orElseThrow(() -> new Exception("Không tim thấy tài khoản"));

        // nếu có
        // kiểm tra tài khoản có phải là tài khoản USER không
        User user = userRepo.findByAccountId(accountId)
                .orElseThrow(() -> new Exception("Tài khoản người dùng không tồn tại"));
        Promotion promotion = repo.findById(promotionId).orElseThrow(() -> new Exception("Không tìm thấy voucher"));
        user.getPromotions().remove(promotion);
        repo.save(promotion);
    }
}
