package com.ebookstore.service;

import com.ebookstore.dto.GiftPointsDTO;
import com.ebookstore.entity.GiftPoints;
import com.ebookstore.entity.User;
import com.ebookstore.exception.ResourceNotFoundException;
import com.ebookstore.repository.GiftPointsRepository;
import com.ebookstore.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class GiftPointsService {

    private final GiftPointsRepository giftPointsRepository;
    private final UserRepository userRepository;

    // 1 Gift Point = $0.10 discount
    public static final BigDecimal POINTS_RATE = BigDecimal.valueOf(0.10);

    public GiftPointsDTO getBalance(Long userId) {
        GiftPoints points = giftPointsRepository.findByUserId(userId)
                .orElseGet(() -> {
                    User user = userRepository.findById(userId)
                            .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));
                    GiftPoints newPoints = GiftPoints.builder().user(user).balance(150).build();
                    return giftPointsRepository.save(newPoints);
                });

        BigDecimal maxValue = BigDecimal.valueOf(points.getBalance()).multiply(POINTS_RATE).setScale(2, RoundingMode.HALF_UP);

        return GiftPointsDTO.builder()
                .pointsBalance(points.getBalance())
                .pointsRate(POINTS_RATE)
                .maxRedeemableValue(maxValue)
                .build();
    }

    @Transactional
    public void deductPoints(Long userId, int pointsToDeduct) {
        if (pointsToDeduct <= 0) return;

        GiftPoints points = giftPointsRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Points not found for user: " + userId));

        int newBalance = Math.max(0, points.getBalance() - pointsToDeduct);
        points.setBalance(newBalance);
        points.setLastUpdated(LocalDateTime.now());
        giftPointsRepository.save(points);
    }

    @Transactional
    public void addPoints(Long userId, int pointsToAdd) {
        if (pointsToAdd <= 0) return;

        GiftPoints points = giftPointsRepository.findByUserId(userId)
                .orElseGet(() -> {
                    User user = userRepository.findById(userId)
                            .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));
                    return GiftPoints.builder().user(user).balance(0).build();
                });

        points.setBalance(points.getBalance() + pointsToAdd);
        points.setLastUpdated(LocalDateTime.now());
        giftPointsRepository.save(points);
    }
}
