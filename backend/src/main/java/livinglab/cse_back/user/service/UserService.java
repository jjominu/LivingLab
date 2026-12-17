package livinglab.cse_back.user.service;

import livinglab.cse_back.user.dto.LoginDTO;
import livinglab.cse_back.order.dto.TodaySalesDTO;
import livinglab.cse_back.food_truck.entity.FoodTruck;
import livinglab.cse_back.food_truck.repository.FoodTruckRepository;
import livinglab.cse_back.menu.entity.Menu;
import livinglab.cse_back.menu.repository.MenuRepository;
import livinglab.cse_back.order.repository.OrderRepository;
import livinglab.cse_back.user.dto.PartnerDTO;
import livinglab.cse_back.user.dto.UserDTO;
import livinglab.cse_back.user.entity.User;
import livinglab.cse_back.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    private final UserRepository userRepository;
    private final FoodTruckRepository foodTruckRepository;
    private final MenuRepository menuRepository;
    private final OrderRepository orderRepository;

    // 회원가입
    public void signup(String name, String email, String password, User.Role role) {
        if (userRepository.findByEmail(email).isPresent()) {
            throw new RuntimeException("이미 존재하는 이메일입니다.");
        }
        User user = User.builder()
                .name(name)
                .email(email)
                .password(passwordEncoder.encode(password))
                .role(role)
                .build();
        userRepository.save(user);
    }

    // 로그인 후 응답
    public LoginDTO login(String email, String password) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("이메일이 존재하지 않습니다."));

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new RuntimeException("비밀번호가 일치하지 않습니다.");
        }

        UserDTO userDTO = UserDTO.from(user);
        PartnerDTO partnerDetails = null;

        // 사용자가 파트너(OPERATOR)인 경우에만 추가 정보 조회
        if (user.getRole() == User.Role.OPERATOR) {
            FoodTruck foodTruck = foodTruckRepository.findByOwnerId(user.getId()).orElse(null);
            List<Menu> menus = List.of();
            if (foodTruck != null) {
                menus = menuRepository.findByFoodTruckId(foodTruck.getId());
                userDTO.setTruckName(foodTruck.getName()); // UserDTO에 트럭 이름 설정
            }

            // 매출 정보 조회
            LocalDate today = LocalDate.now();
            long orderCount = orderRepository.countTodayOrders(today);
            int totalRevenue = Optional.ofNullable(orderRepository.sumTodayRevenue(today)).orElse(0);
            String topMenu = orderRepository.findTopMenuToday(today);
            TodaySalesDTO salesResponse = TodaySalesDTO.builder()
                    .orderCount(orderCount)
                    .totalRevenue(totalRevenue)
                    .topMenu(topMenu)
                    .build();

            partnerDetails = PartnerDTO.builder()
                    .foodTruck(foodTruck)
                    .menus(menus)
                    .todaySales(salesResponse)
                    .build();
        }

        return LoginDTO.builder()
                .user(userDTO)
                .partnerDetails(partnerDetails) // 파트너가 아니면 이 값은 null
                .build();
    }
}
