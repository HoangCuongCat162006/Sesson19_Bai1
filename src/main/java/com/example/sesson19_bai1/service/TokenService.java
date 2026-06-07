package com.example.sesson19_bai1.service;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;

import java.util.Date;
import java.util.concurrent.TimeUnit;

public class TokenService {

    private final String SECRET_KEY = "superSecretKey";

    // Sửa: dùng TimeUnit.MINUTES.toMillis(15) thay vì SECONDS.toMillis(30)
    // 15 phút × 60 giây × 1000 ms = 900.000 ms
    private final long ACCESS_TOKEN_EXPIRATION_MS = TimeUnit.MINUTES.toMillis(15);

    // Hàm tạo Access Token cho người dùng
    public String generateAccessToken(String username) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + ACCESS_TOKEN_EXPIRATION_MS);

        return Jwts.builder()
                .setSubject(username)
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .signWith(SignatureAlgorithm.HS256, SECRET_KEY)
                .compact();
    }

    // Hàm kiểm tra token còn hợp lệ không
    public boolean validateToken(String token) {
        try {
            Jwts.parser().setSigningKey(SECRET_KEY).parseClaimsJws(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    // Hàm lấy thời điểm token hết hạn (để in ra kiểm tra)
    public Date getExpirationDate(String token) {
        return Jwts.parser()
                .setSigningKey(SECRET_KEY)
                .parseClaimsJws(token)
                .getBody()
                .getExpiration();
    }

    // Main method: chứng minh token hết hạn đúng sau 15 phút
    public static void main(String[] args) {
        TokenService service = new TokenService();

        // Tạo token cho user "testUser"
        String token = service.generateAccessToken("testUser");

        // Lấy thời điểm tạo và thời điểm hết hạn
        Date now = new Date();
        Date expiry = service.getExpirationDate(token);

        // Tính khoảng cách thời gian (đổi ra phút)
        long diffMs = expiry.getTime() - now.getTime();
        long diffMinutes = TimeUnit.MILLISECONDS.toMinutes(diffMs);
        long diffSeconds = TimeUnit.MILLISECONDS.toSeconds(diffMs);

        System.out.println("Kiểm tra Access Token");
        System.out.println("Thời điểm tạo token : " + now);
        System.out.println("Thời điểm hết hạn   : " + expiry);
        System.out.println("Thời gian còn lại   : ~" + diffMinutes + " phút (" + diffSeconds + " giây)");
        System.out.println("Token hợp lệ ngay lúc tạo: " + service.validateToken(token));

        // Xác nhận thời hạn đúng 15 phút
        if (diffMinutes == 14 || diffMinutes == 15) {
            System.out.println(" PASS: Token hết hạn đúng sau ~15 phút!");
        } else {
            System.out.println(" FAIL: Thời hạn không đúng, kiểm tra lại cấu hình.");
        }
    }
}
