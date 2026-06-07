# Phần 1 - Phân tích logic

## Phân tích đoạn mã TokenService

Trong lớp `TokenService`, thời gian sống của Access Token được khai báo bằng hằng số:

```java
private final long ACCESS_TOKEN_EXPIRATION_MS = TimeUnit.SECONDS.toMillis(30);
```

Phương thức `TimeUnit.SECONDS.toMillis(30)` sẽ chuyển đổi 30 giây sang mili giây, tương đương:

```text
30 giây = 30.000 mili giây
```

Khi người dùng đăng nhập, phương thức `generateAccessToken()` sẽ tạo thời gian hết hạn cho token như sau:

```java
Date now = new Date();
Date expiryDate = new Date(now.getTime() + ACCESS_TOKEN_EXPIRATION_MS);
```

Điều này có nghĩa là thời gian hết hạn của token sẽ được tính bằng:

```text
Thời điểm hiện tại + 30 giây
```

Sau khi hết 30 giây, Access Token sẽ không còn hợp lệ. Khi người dùng gửi yêu cầu đến các API được bảo vệ, phương thức `validateToken()` sẽ kiểm tra token:

```java
Jwts.parser()
    .setSigningKey(SECRET_KEY)
    .parseClaimsJws(token);
```

Nếu token đã hết hạn, thư viện JWT sẽ phát sinh ngoại lệ và phương thức sẽ trả về:

```java
return false;
```

Khi đó hệ thống từ chối truy cập và yêu cầu người dùng đăng nhập lại để lấy Access Token mới.

## Nguyên nhân gốc rễ của vấn đề

Theo yêu cầu nghiệp vụ, Access Token phải có thời hạn sử dụng là **15 phút** nhằm đảm bảo cân bằng giữa bảo mật và trải nghiệm người dùng.

Tuy nhiên, trong đoạn mã hiện tại, thời gian hết hạn lại được cấu hình là:

```java
TimeUnit.SECONDS.toMillis(30)
```

tức chỉ **30 giây** thay vì **15 phút**.

So sánh:

| Yêu cầu nghiệp vụ | Cấu hình hiện tại |
| ----------------- | ----------------- |
| 15 phút           | 30 giây           |

Quy đổi:

```text
15 phút = 900 giây
30 giây = 0,5 phút
```

Như vậy token đang hết hạn sớm hơn yêu cầu tới 30 lần.

## Kết luận

Nguyên nhân khiến người dùng phải liên tục đăng nhập lại là do giá trị `ACCESS_TOKEN_EXPIRATION_MS` được cấu hình sai. Thay vì thiết lập thời gian sống của Access Token là 15 phút theo yêu cầu nghiệp vụ, hệ thống chỉ cấp token có thời hạn 30 giây. Vì vậy token nhanh chóng hết hạn, quá trình xác thực thất bại và người dùng bị yêu cầu đăng nhập lại nhiều lần, làm gián đoạn trải nghiệm sử dụng ứng dụng.
