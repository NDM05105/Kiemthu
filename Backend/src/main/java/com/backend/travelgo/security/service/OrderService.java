package com.backend.travelgo.security.service;

import com.backend.travelgo.entity.Account;
import com.backend.travelgo.entity.Item;
import com.backend.travelgo.entity.Order;
import com.backend.travelgo.entity.User;
import com.backend.travelgo.entity.enums.AccountStatus;
import com.backend.travelgo.entity.enums.ItemStatus;
import com.backend.travelgo.entity.enums.Rank;
import com.backend.travelgo.repository.AccountRepository;
import com.backend.travelgo.repository.ItemRepository;
import com.backend.travelgo.repository.OrderRepository;
import com.backend.travelgo.repository.UserRepository;
import jakarta.transaction.Transactional;
import jakarta.validation.constraints.Email;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PagedModel;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

@Service
public class OrderService {
    @Autowired
    OrderRepository repo;

    @Autowired
    AccountRepository accountRepo;

    @Autowired
    UserRepository userRepo;

    @Autowired
    ItemRepository itemRepo;

    @Autowired
    EmailService emailService;

    public Integer getBookedTickets(Integer itemId) {
        return repo.findBookedTickets(itemId);
    }

    // đặt tour service
    @Transactional
    public void bookTour(Integer itemId, Integer accountId, Integer amountTicket, String address) throws Exception {
        // nếu tour ko còn (không VISIBLE)
        Item item = itemRepo.findByIdAndStatusNotAndDeletedAtIsNull(itemId, ItemStatus.HIDDEN)
                .orElseThrow(() -> new Exception("Không tìm thấy tour"));

        // nếu tour còn
        // kiểm tra số lượng vé khách đặt có lớn hơn số vé còn lại không
        Integer bookedTicket = repo.findBookedTickets(item.getId());
        Integer availableTicket = item.getTotal() - bookedTicket;
        if (amountTicket > availableTicket) {
            throw new Exception("Số lượng vé đặt không hợp lệ");
        }

        // kiểm tra tài khoản có hoạt động không
        // nếu không
        Account account = accountRepo.findByIdAndStatusAndDeletedAtIsNull(accountId, AccountStatus.ACTIVE)
                .orElseThrow(() -> new Exception("Không tim thấy tài khoản"));

        // nếu có
        // kiểm tra tài khoản có phải là tài khoản USER không
        User user = userRepo.findByAccountId(accountId)
                .orElseThrow(() -> new Exception("Tài khoản người dùng không tồn tại"));

        // nếu có, đặt tour
        // tạo order mới
        repo.createOrder(itemId, user.getId(), amountTicket, address);
        // thực hiện cộng điểm
        BigDecimal price = item.getPrice(); // giá tiền của 1 vé
        Integer point; // điểm cộng vào account
        // Cộng điểm vào account.point
        if (price.compareTo(new BigDecimal(1000000)) < 0)
            point = 10;
        else if (price.compareTo(new BigDecimal(1000000)) >= 0 && price.compareTo(new BigDecimal(5000000)) <= 0)
            point = 30;
        else
            point = 50;
        account.setPoint(account.getPoint() + point);
        accountRepo.save(account);
        // cập nhật user rank:
        Integer currentPoint = account.getPoint();
        if (currentPoint >= 0 && currentPoint <= 499)
            user.setRank(Rank.BRONZE);
        else if (currentPoint >= 500 && currentPoint <= 999)
            user.setRank(Rank.SILVER);
        else if (currentPoint >= 1000 && currentPoint <= 1999)
            user.setRank(Rank.GOLD);
        else
            user.setRank(Rank.DIAMOND);
        userRepo.save(user);

        // gửi email xác nhận
        String message = """
                <h1>Xác nhận đặt tour thành công!</h1>
                <div style="font-family: Arial, sans-serif; line-height: 1.6;">
                  <h4>Thông tin chuyến đi</h4>
                  <h3><b>Tour: %s</b></h3>
                  <p>Số vé: %d</p>
                  <p>Ngày khởi hành: %s</p>
                  <p><strong>Thành tiền: %sđ</strong></p>
                  <br>
                  <h4>Thông tin khách hàng</h4>
                  <p>Họ tên: %s</p>
                  <p>Số điện thoại: %s</p>
                  <p>Địa chỉ: %s</p>
                  <br>
                  <i>Cảm ơn quý khách đã tin tưởng TravelGo!</i>
                </div>
                """.formatted(
                item.getTitleTour(),
                amountTicket,
                item.getDateTour(),
                NumberFormat.getInstance(new Locale("vi", "VN"))
                        .format(BigDecimal.valueOf(amountTicket).multiply(item.getPrice())),
                user.getFullname(),
                user.getPhoneNumber(),
                address);
        emailService.sendHtmlMail(account.getEmail(), "Xác nhận đặt tour du lịch", message);
    }

    public List<Order> getAllByUserId(Integer userId) {
        return repo.findAllByUserId(userId);
    }

    public Page<Order> getAllByUserId(Integer userId, Pageable pageable) {
        return repo.findAllByUserId(userId, pageable);
    }
}
