# MinikAdimlar Backend API Guide

- Base URL (lokal): http://localhost:8080
- Content-Type: application/json (Baby add/update ve bazı uçlar: multipart/form-data)
- Kimlik Doğrulama: JWT
  - Header: Authorization: Bearer <token>
- Tarih/Zaman:
  - Body: ISO‑8601 Instant ("2025-12-14T09:30:00Z" | "2025-12-14T12:30:00+03:00")
  - Query date: yyyy-MM-dd veya dd.MM.yyyy

---

## 0) Hızlı Başlangıç (Lokal Test)

> Bu bölüm sadece **lokal geliştirme** içindir. Canlı (prod) sunucu bilgileri, şifreler ve gizli anahtarlar bu dosyaya yazılmaz.

### 0.1 Lokal test hesabı
| Alan | Değer |
| --- | --- |
| E-posta | `beyzatest2@test.com` |
| Şifre | `Test1234` |
| Lokal bebek id | `6` |

### 0.2 Swagger ile giriş (token alma)
1. Uygulamayı IntelliJ'den çalıştır (Environment variables dolu olmalı).
2. Tarayıcıda aç: http://localhost:8080/swagger-ui/index.html
3. `POST /api/auth/login` → **Try it out** → body:
```json
{ "email": "beyzatest2@test.com", "password": "Test1234" }
```
4. **Execute** → cevaptaki `accessToken` değerini kopyala (baştaki `eyJ...` dahil, eksik harf bırakma).
5. Sağ üstteki **Authorize** butonuna yapıştır → **Authorize**.
6. Token 1 saat geçerlidir; 401 alırsan 3–5. adımları tekrarla.

### 0.3 Terminalden token alma (alternatif)
```bash
curl -s -X POST http://localhost:8080/api/auth/login -H "Content-Type: application/json" -d '{"email":"beyzatest2@test.com","password":"Test1234"}'
```

### 0.4 Lokal veritabanı
```bash
/Library/PostgreSQL/18/bin/psql "postgresql://postgres:<lokal-db-şifren>@localhost:5432/postgres"
```

---

## 1) Auth
Base: /api/auth

### 1.1 Register
- URL: POST /api/auth/register
- E-posta doğrulama bir ayarla açılıp kapanır: `app.email-verification.enabled` (ortam değişkeni: `APP_EMAIL_VERIFICATION_ENABLED`). Kod içindeki varsayılan: kapalı. **Canlıda (prod) Aralık 2026'dan itibaren açıktır.**
  - **Kapalıyken** kullanıcı oluşturulur ve cevapta token'lar döner (lokalde varsayılan davranış).
  - **Açıkken** kayıt token döndürmez; kullanıcıya 6 haneli kod gönderilir ve token almak için 1.1.1 ile kod doğrulanır. Aynı e-posta ile doğrulanmamış bir kayıt varsa yeni bilgilerle güncellenir. Sunucuda mail ayarları (`MAIL_USERNAME`, `MAIL_PASSWORD`) tanımlı olmalıdır.
- Request
```json
{
  "userName": "ceyda",
  "email": "ceyda@example.com",
  "password": "Ceyda123",
  "phoneNumber": "+905551112233"
}
```
- Response 200 OK (doğrulama kapalı — varsayılan)
```json
{
  "accessToken": "<jwt>",
  "refreshToken": "<jwt>",
  "tokenType": "Bearer",
  "expiresIn": 1712345678
}
```
- Response 200 OK (doğrulama açık)
```json
{
  "email": "ceyda@example.com",
  "verificationRequired": true,
  "codeExpiresInSeconds": 600
}
```

### 1.1.1 Verify Email
- URL: POST /api/auth/verify-email
- Request
```json
{ "email": "ceyda@example.com", "code": "123456" }
```
- Response 200 OK
```json
{
  "accessToken": "<jwt>",
  "refreshToken": "<jwt>",
  "tokenType": "Bearer",
  "expiresIn": 1712345678
}
```
- Hatalar (400, `detail` alanında Türkçe mesaj): kod hatalı, kodun süresi dolmuş, çok fazla hatalı deneme (5), e-posta zaten doğrulanmış.
- Kod 10 dakika geçerlidir.

### 1.1.2 Resend Verification Code
- URL: POST /api/auth/resend-verification-code
- Request
```json
{ "email": "ceyda@example.com" }
```
- Response 200 OK (no body). Hesap yoksa veya zaten doğrulanmışsa da 200 döner.
- Aynı e-posta için 60 saniyede bir kod istenebilir; daha erken istenirse 400 döner.

> Not: Doğrulanmamış bir hesapla `login` çağrılırsa **403** ve "E-posta adresiniz henüz doğrulanmadı" mesajı döner. Mobil taraf bu durumda kod ekranına yönlendirebilir.
>
> Local geliştirme: mail ayarı yoksa `application.yml` içine `app.email-verification.log-code: true` eklenirse kod mail yerine konsola yazılır. **Prod'da kapalı olmalıdır.**

### 1.2 Login
- URL: POST /api/auth/login
- Request
```json
{ "email": "ceyda@example.com","password": "Ceyda123" }
```
- Response 200 OK
```json
{
  "accessToken": "<jwt>",
  "refreshToken": "<jwt>",
  "tokenType": "Bearer",
  "expiresIn": 1712345678
}
```

### 1.3 Refresh Token
- URL: POST /api/auth/refresh
- Request
```json
{ "refreshToken": "<jwt>" }
```
- Response 200 OK
```json
{
  "accessToken": "<jwt>",
  "refreshToken": "<jwt>",
  "tokenType": "Bearer",
  "expiresIn": 1712345678
}
```

### 1.4 Forgot Password
- URL: POST /api/auth/forgot-password
- Request
```json
{ "email": "ceyda@example.com" }
```
- Response 200 OK (no body)

### 1.5 Reset Password
- URL: POST /api/auth/reset-password
- Request
```json
{ "token": "<maildeki kod>", "newPassword": "NewP@ss1", "confirmPassword": "NewP@ss1" }
```
- Response 200 OK (no body)

### 1.6 Change Password (Auth gerekir)
- URL: POST /api/auth/change-password
- Header: Authorization: Bearer <accessToken>
- Request
```json
{ "currentPassword": "StrongP@ss1", "newPassword": "NewP@ss1", "confirmPassword": "NewP@ss1" }
```
- Response 200 OK (no body)

### 1.7 Delete Account (Auth gerekir)

- URL: DELETE /api/auth/account
- Header: Authorization: Bearer <accessToken>

- Response 204 No Content

---

## 2) Users
Base: /api/users

### 2.1 Mevcut Kullanıcı Bilgileri
- URL: GET /api/users/me
- Header: Authorization: Bearer <accessToken>
- Response 200 OK (örnek)
```json
{
  "id": 1,
  "userName": "Ceyda Selamet",
  "email": "ceyda@gmail.com",
  "phoneNumber": "+905551112233"
}
```

### 2.2 Profil Güncelle (Kısmi)
- URL: PATCH /api/users/me
- Header: Authorization: Bearer <accessToken>
- Not: Sadece gönderilen alanlar güncellenir.
- Request (örnek)
```json
{
  "userName": "Ceyda Selamet",
  "email": "ceyda@gmail.com",
  "phoneNumber": "+905551112233"
}
```
- Response 200 OK (örnek)
```json
{
  "id": 1,
  "userName": "Ceyda Selamet",
  "email": "ceyda@gmail.com",
  "phoneNumber": "+905551112233"
}
```

---

## 3) Baby
Base: /api/baby

> Çoğu istek kimlik doğrulama ister: Authorization: Bearer <accessToken>

### 3.1 Bebek Ekle (Fotoğraflı)
- URL: POST /api/baby/addBaby
- Content-Type: multipart/form-data
- Form alanları:
  - request: JSON (AddBabyRequest)
  - photo: opsiyonel binary (image)
- request JSON örneği (AddBabyRequest)
```json
{
  "name": "Azra",
  "birthDate": "2025-01-10",
  "gender": "FEMALE",
  "relationship": "MOTHER"
}
```
- Response 201 Created (örnek)
```json
{
  "id": 5,
  "userId": 12,
  "name": "Azra",
  "gender": "FEMALE",
  "birthDate": "2025-01-10",
  "photo": "https://.../photos/5.jpg"
}
```
- Seçenekler
  - gender: FEMALE, MALE
  - relationship: MOTHER, FATHER, CAREGIVER, OTHER

### 3.2 Bebek Getir (ID)
- URL: GET /api/baby/getById/{id}
- Response 200 OK
```json
{
  "id": 5,
  "userId": 12,
  "name": "Azra",
  "gender": "FEMALE",
  "birthDate": "2025-01-10",
  "photo": "https://.../photos/5.jpg"
}
```

### 3.3 Kullanıcıya Ait Bebekler
- URL: GET /api/baby/user/{userId}
- Response 200 OK
```json
[
  { "id": 5, "name": "Azra", "gender": "FEMALE", "birthDate": "2025-01-10" }
]
```

### 3.4 Bebek Güncelle (Fotoğraf opsiyonel)
- URL: PUT /api/baby/{id}
- Content-Type: multipart/form-data
- Form alanları:
  - request: JSON (UpdateBabyRequest)
  - photo: opsiyonel binary
- request örneği (tüm alanlar zorunludur: name, birthDate, gender, relationship)
```json
{
  "name": "Azra Nur",
  "gender": "FEMALE",
  "birthDate": "2025-01-10",
  "relationship": "MOTHER"
}
```
- Response 200 OK
```json
{
  "id": 5,
  "name": "Azra Nur",
  "gender": "FEMALE",
  "birthDate": "2025-01-10",
  "photo": "https://.../photos/5_new.jpg"
}
```

### 3.5 Bebek Sil
- URL: DELETE /api/baby/{id}
- Response 204 No Content

---

## 4) Sleep Tracking
Base: /api/sleep-tracking

### 4.1 Liste
- URL: GET /api/sleep-tracking/babies/{babyId}
- Response 200 OK
```json
[
  {
    "babyId": 1,
    "data": [
      { "id": 10, "startedAt": "2025-12-14T09:30:00Z", "endedAt": "2025-12-14T11:00:00Z", "durationMinutes": 90 }
    ]
  }
]
```

### 4.2 Belirli Gün
- URL: GET /api/sleep-tracking/babies/{babyId}/by-date?date=2025-12-14
- Response 200 OK (yukarıdaki liste formatı)

### 4.3 Manuel Ekle
- URL: POST /api/sleep-tracking/manual
- Request
```json
{ "babyId": 1, "startedAt": "2025-12-14T09:30:00Z", "endedAt": "2025-12-14T11:00:00Z" }
```
- Response 201 Created
```json
{ "id": 10, "startedAt": "2025-12-14T09:30:00Z", "endedAt": "2025-12-14T11:00:00Z", "durationMinutes": 90 }
```

### 4.4 Başlat
- URL: POST /api/sleep-tracking/start
- Request
```json
{ "babyId": 1, "startedAt": "2025-12-14T09:30:00Z" }
```
- Response 201 Created
```json
{ "id": 11, "startedAt": "2025-12-14T09:30:00Z", "endedAt": null, "durationMinutes": null }
```

### 4.5 Bitir
- URL: PATCH /api/sleep-tracking/end
- Request
```json
{ "id": 11, "endedAt": "2025-12-14T11:00:00Z" }
```
- Response 200 OK
```json
{ "id": 11, "startedAt": "2025-12-14T09:30:00Z", "endedAt": "2025-12-14T11:00:00Z", "durationMinutes": 90 }
```

### 4.6 Uyku Kaydı Sil
- URL: DELETE /api/sleep-tracking/{id}
- Response 204 No Content

---

## 5) Nutrition Tracking
Base: /api/nutrition-tracking

### 5.1 Liste
- URL: GET /api/nutrition-tracking/babies/{babyId}
- Response 200 OK
```json
[
  {
    "babyId": 1,
    "data": [
      { "type": "BOTTLE", "startedAt": "2025-12-14T12:00:00Z", "amountMl": 120 }
    ],
    "totalBreastMinutes": 45
  }
]
```

### 5.2 Belirli Gün
- URL: GET /api/nutrition-tracking/babies/{babyId}/by-date?date=2025-12-14
- Response 200 OK (yukarıdaki liste formatı)

### 5.3 Biberon Ekle
- URL: POST /api/nutrition-tracking/bottle/manual
- Request
```json
{ "babyId": 1, "startedAt": "2025-12-14T12:00:00Z", "amountMl": 120 }
```
- Response 201 Created
```json
{ "id": 30, "type": "BOTTLE", "startedAt": "2025-12-14T12:00:00Z", "amountMl": 120 }
```

### 5.4 Emzirme Manuel
- URL: POST /api/nutrition-tracking/breast/manual
- Request (CreateBreastFeedingTrackingManuelRequest)
```json
{ "babyId": 1, "startedAt": "2025-12-14T12:00:00Z", "endedAt": "2025-12-14T12:20:00Z", "side": "LEFT" }
```
- Response 201 Created
```json
{
  "id": 31,
  "type": "BREAST",
  "startedAt": "2025-12-14T12:00:00Z",
  "endedAt": "2025-12-14T12:20:00Z",
  "durationMinutes": 20,
  "amountMl": null,
  "breastSide": "LEFT"
}
```

### 5.5 Emzirme Başlat
- URL: POST /api/nutrition-tracking/breast/start
- Request (StartBreastFeedingTrackingRequest)
```json
{ "babyId": 1, "startedAt": "2025-12-14T12:00:00Z", "side": "LEFT" }
```
- Response 201 Created
```json
{ "id": 32, "type": "BREAST", "startedAt": "2025-12-14T12:00:00Z", "endedAt": null, "durationMinutes": null, "breastSide": "LEFT" }
```
- Seçenekler
  - side: RIGHT, LEFT

### 5.6 Emzirme Bitir
- URL: PATCH /api/nutrition-tracking/breast/end
- Request
```json
{ "id": 32, "endedAt": "2025-12-14T12:20:00Z" }
```
- Response 200 OK
```json
{ "id": 32, "type": "BREAST", "startedAt": "2025-12-14T12:00:00Z", "endedAt": "2025-12-14T12:20:00Z", "durationMinutes": 20, "breastSide": "LEFT" }
```

### 5.7 Beslenme Kaydı Sil
- URL: DELETE /api/nutrition-tracking/{id}
- Response 204 No Content

---

## 6) Growth Tracking
Base: /api/growth-tracking

### 6.1 Boy Listesi
- URL: GET /api/growth-tracking/heights/babies/{babyId}
- Response 200 OK
```json
[
  {
    "babyId": 1,
    "data": [ { "height": 62.5, "heightDate": "2025-12-14T00:00:00Z" } ]
  }
]
```

### 6.2 Kilo Listesi
- URL: GET /api/growth-tracking/weights/babies/{babyId}
- Response 200 OK
```json
[
  {
    "babyId": 1,
    "data": [ { "weight": 7.1, "weightDate": "2025-12-14T00:00:00Z" } ]
  }
]
```

### 6.3 Baş Çevresi Listesi
- URL: GET /api/growth-tracking/heads/babies/{babyId}
- Response 200 OK
```json
[
  {
    "babyId": 1,
    "data": [ { "headCircumference": 41.2, "headCircumferenceDate": "2025-12-14T00:00:00Z" } ]
  }
]
```

### 6.4 Boy Ekle
- URL: POST /api/growth-tracking/height
- Request
```json
{ "babyId": 1, "height": 62.5, "heightDate": "2025-12-14T00:00:00Z" }
```
- Response 201 Created
```json
{ "id": 40, "height": 62.5, "heightDate": "2025-12-14T00:00:00Z" }
```

### 6.5 Kilo Ekle
- URL: POST /api/growth-tracking/weight
- Request
```json
{ "babyId": 1, "weight": 7.1, "weightDate": "2025-12-14T00:00:00Z" }
```
- Response 201 Created
```json
{ "id": 41, "weight": 7.1, "weightDate": "2025-12-14T00:00:00Z" }
```

### 6.6 Baş Çevresi Ekle
- URL: POST /api/growth-tracking/head-circumference
- Request
```json
{ "babyId": 1, "headCircumference": 41.2, "headCircumferenceDate": "2025-12-14T00:00:00Z" }
```
- Response 201 Created
```json
{ "id": 42, "headCircumference": 41.2, "headCircumferenceDate": "2025-12-14T00:00:00Z" }
```

### 6.7 Boy Kaydı Sil
- URL: DELETE /api/growth-tracking/height/{id}
- Response 204 No Content

### 6.8 Kilo Kaydı Sil
- URL: DELETE /api/growth-tracking/weight/{id}
- Response 204 No Content

### 6.9 Baş Çevresi Kaydı Sil
- URL: DELETE /api/growth-tracking/head-circumference/{id}
- Response 204 No Content

---

### 6.10 Boy Kaydı Güncelle
- URL: PUT /api/growth-tracking/height/{id}
- Request
```json
{ "height": 63.0, "heightDate": "2025-12-14T00:00:00Z" }
```
- Response 200 OK
```json
{ "id": 40, "height": 63.0, "heightDate": "2025-12-14T00:00:00Z" }
```

### 6.11 Kilo Kaydı Güncelle
- URL: PUT /api/growth-tracking/weight/{id}
- Request
```json
{ "weight": 7.2, "weightDate": "2025-12-14T00:00:00Z" }
```
- Response 200 OK (WeightResponse)

### 6.12 Baş Çevresi Kaydı Güncelle
- URL: PUT /api/growth-tracking/head-circumference/{id}
- Request
```json
{ "headCircumference": 41.5, "headCircumferenceDate": "2025-12-14T00:00:00Z" }
```
- Response 200 OK (HeadCircumferenceResponse)

> Not: Ekleme ve güncellemede ölçüm değeri pozitif olmalı; tarih gelecekte veya bebeğin doğum tarihinden önce olamaz (400). Düzenlenecek kaydın `id` değeri liste uçlarındaki `data[].id` alanından alınır.

## 7) Diaper Tracking
Base: /api/diaper-tracking

### 7.1 Liste
- URL: GET /api/diaper-tracking/babies/{babyId}
- Response 200 OK
```json
[
  {
    "babyId": 1,
    "data": [ { "id": 50, "date": "2025-12-14T09:00:00Z" } ]
  }
]
```

### 7.2 Belirli Gün
- URL: GET /api/diaper-tracking/babies/{babyId}/by-date?date=2025-12-14
- Response 200 OK (liste formatı)

### 7.3 Kayıt Ekle
- URL: POST /api/diaper-tracking/add-diaper-tracking
- Request (CreateDiaperTrackingRequest)
```json
{ "babyId": 1, "date": "2025-12-14T09:00:00Z" }
```
- Response 201 Created (DiaperTrackingResponse)
```json
{ "id": 50, "date": "2025-12-14T09:00:00Z" }
```

> Not (geçmişe dönük ekleme): `date` alanına geçmiş bir tarih/saat gönderilerek geriye dönük bez kaydı eklenebilir. Gelecek tarih ve bebeğin doğum tarihinden önceki tarih kabul edilmez (400).

### 7.4 Bez Kaydı Sil
- URL: DELETE /api/diaper-tracking/{id}
- Response 204 No Content

---

## 8) Health Tracking
Base: /api/health-tracking

### 8.1 Kayıt Oluştur
- URL: POST /api/health-tracking
- Request (CreateHealthTrackingRequest)
```json
{ "babyId": 1, "category": "vaccine", "trackingDate": "2025-12-14T09:00:00Z", "notes": "1. doz" }
```
- Response 201 Created (örnek)
```json
{ "id": 70, "category": "vaccine", "trackingDate": "2025-12-14T09:00:00Z", "notes": "1. doz" }
```
- Seçenekler
  - category: tooth, fever, vaccine, medicine

### 8.2 Bebek Bazında Liste
- URL: GET /api/health-tracking/babies/{babyId}
- Response 200 OK
```json
[
  { "id": 70, "category": "vaccine", "trackingDate": "2025-12-14T09:00:00Z", "notes": "1. doz" }
]
```

### 8.3 Kategoriye Göre Liste
- URL: GET /api/health-tracking/babies/{babyId}/by-category?category=vaccine
- Response 200 OK (liste formatı)

### 8.4 Sağlık Kaydı Sil
- URL: DELETE /api/health-tracking/{id}
- Response 204 No Content

---

## 9) First Moments
Base: /api/first-moments

### 9.1 İlk An Oluştur (Fotoğraf opsiyonel)
- URL: POST /api/first-moments
- Content-Type: multipart/form-data
- Form alanları:
  - request: JSON (CreateFirstMomentRequest)
  - photo: opsiyonel binary
- request örneği (CreateFirstMomentRequest)
```json
{ "babyId": 1, "title": "İlk Gülüş", "notes": "9. hafta", "date": "2025-12-14T00:00:00Z" }
```
- Response 201 Created (örnek)
```json
{ "id": 80, "babyId": 1, "title": "İlk Gülüş", "notes": "9. hafta", "date": "2025-12-14T00:00:00Z", "photo": "https://.../first-moments/80.jpg" }
```

### 9.2 İlk An Güncelle (Fotoğraf opsiyonel)
- URL: PUT /api/first-moments/{id}
- Content-Type: multipart/form-data
- Form alanları:
  - request: JSON (UpdateFirstMomentRequest)
  - photo: opsiyonel binary
- request örneği
```json
{ "title": "İlk Kahkaha", "notes": "10. hafta", "date": "2025-12-21T00:00:00Z" }
```
- Response 200 OK (örnek)
```json
{ "id": 80, "babyId": 1, "title": "İlk Kahkaha", "notes": "10. hafta", "date": "2025-12-21T00:00:00Z", "photo": "https://.../first-moments/80-new.jpg" }
```

### 9.3 Bebek Bazında Liste
- URL: GET /api/first-moments/babies/{babyId}
- Response 200 OK
```json
{ "babyId": 1, "data": [ { "id": 80, "title": "İlk Gülüş", "date": "2025-12-14T00:00:00Z", "photo": "..." } ] }
```

### 9.4 İlk An Detay
- URL: GET /api/first-moments/{id}
- Response 200 OK (örnek)
```json
{ "id": 80, "babyId": 1, "title": "İlk Gülüş", "notes": "9. hafta", "date": "2025-12-14T00:00:00Z", "photo": "https://.../first-moments/80.jpg" }
```

### 9.5 İlk An Sil
- URL: DELETE /api/first-moments/{id}
- Response 204 No Content

---

## 10) Content
Base: /api/content

### 10.1 İçerik Oluştur (Fotoğraflı)
- URL: POST /api/content
- Content-Type: multipart/form-data
- Form alanları:
  - request: JSON (CreateContentRequest)
  - photo: opsiyonel binary (image)
- request JSON örneği (CreateContentRequest)
```json
{
  "contentAudience": "PARENT",
  "title": "Uyku Rutini",
  "summary": "Kısa özet",
  "text": "..."
}
```
- Response 201 Created (ContentResponse)
```json
{
  "id": 1,
  "title": "Uyku Rutini",
  "summary": "Kısa özet",
  "text": "...",
  "photo": "https://<supabase-url>/storage/v1/object/public/<bucket>/contents/<file>",
  "contentAudience": "PARENT",
  "readingTime": 2
}
```

### 10.2 İçerik Detay
- URL: GET /api/content/{id}
- Response 200 OK (ContentResponse)
```json
{ "id": 1, "title": "Uyku Rutini", "summary": "Kısa özet", "text": "...", "photo": "https://.../content/1.jpg", "contentAudience": "BABY", "readingTime": 6 }
```

### 10.3 İçerik Listesi
- URL: GET /api/content
- Response 200 OK (ContentListResponse[])
```json
[
  { "data": [ { "id": 1, "title": "Uyku Rutini", "summary": "Kısa özet", "text": "...", "photo": "https://.../content/1.jpg", "contentAudience": "BABY", "readingTime": 6 } ] }
]
```

### 10.4 Hedef Kitleye Göre Liste
- URL: GET /api/content/by-audience?audience=BABY
- Response 200 OK (liste formatı)
```json
[
  { "data": [ { "id": 1, "title": "Uyku Rutini", "summary": "Kısa özet", "text": "...", "photo": "https://.../content/1.jpg", "contentAudience": "BABY", "readingTime": 6 } ] }
]
```
- Seçenekler
  - audience: BABY, PARENT

### 10.5 Arama
- URL: GET /api/content/search?keyword=uyku
- Response 200 OK (liste formatı)
```json
[
  { "data": [ { "id": 1, "title": "Uyku Rutini", "summary": "Kısa özet", "text": "...", "photo": "https://.../content/1.jpg", "contentAudience": "BABY", "readingTime": 6 } ] }
]
```

### 10.6 İçerik Sil
- URL: DELETE /api/content/{id}
- Response 204 No Content

---

## 11) Reading List
Base: /api/reading-list

### 11.1 Listeye Ekle
- URL: POST /api/reading-list
- Request (CreateReadingListRequest)
```json
{ "contentId": 1 }
```
- Response 201 Created (ReadingListResponse)
```json
{ "userId": 12, "contentId": 1 }
```

### 11.2 Listeden Çıkar
- URL: DELETE /api/reading-list
- Request (DeleteReadingListRequest)
```json
{ "contentId": 1 }
```
- Response 204 No Content

### 11.3 Kullanıcı + Audience Bazlı Liste
- URL: GET /api/reading-list?audience=BABY
- Response 200 OK (ReadingListListResponse)
```json
{ "userId": 12, "data": [ { "userId": 12, "contentId": 1 } ] }
```
- Seçenekler
  - audience: BABY, PARENT

---

## 12) Events
Base: /api/events

### 12.1 Randevu Oluştur
- URL: POST /api/events/appointments
- Request (CreateAppointmentRequest)
```json
{ "babyId": 1, "title": "Aşı Randevusu", "notes": "3. ay kontrol", "date": "2025-12-14T09:00:00Z" }
```
- Response 201 Created (AppointmentResponse)
```json
{ "id": 101, "babyId": 1, "title": "Aşı Randevusu", "notes": "3. ay kontrol", "date": "2025-12-14T09:00:00Z" }
```

### 12.2 Randevu Liste (Bebek)
- URL: GET /api/events/appointments/babies/{babyId}
- Response 200 OK (AppointmentListResponse)
```json
{ "babyId": 1, "data": [ { "id": 101, "babyId": 1, "title": "Aşı Randevusu", "notes": "3. ay kontrol", "date": "2025-12-14T09:00:00Z" } ] }
```

### 12.3 Randevu Liste (Belirli Gün)
- URL: GET /api/events/appointments/babies/{babyId}/by-date?date=2025-12-14
- Response 200 OK (AppointmentListResponse)
```json
{ "babyId": 1, "data": [ { "id": 101, "babyId": 1, "title": "Aşı Randevusu", "notes": "3. ay kontrol", "date": "2025-12-14T09:00:00Z" } ] }
```

### 12.4 Hatırlatıcı Oluştur
- URL: POST /api/events/reminders
- Request (CreateReminderRequest)
```json
{ "babyId": 1, "title": "D Vitamini", "notes": "Her pazar", "date": "2025-12-14T08:00:00Z" }
```
- Response 201 Created (ReminderResponse)
```json
{ "id": 201, "babyId": 1, "title": "D Vitamini", "notes": "Her pazar", "date": "2025-12-14T08:00:00Z" }
```

### 12.5 Hatırlatıcı Liste (Bebek)
- URL: GET /api/events/reminders/babies/{babyId}
- Response 200 OK (ReminderListResponse)
```json
{ "babyId": 1, "data": [ { "id": 201, "babyId": 1, "title": "D Vitamini", "notes": "Her pazar", "date": "2025-12-14T08:00:00Z" } ] }
```

### 12.6 Hatırlatıcı Liste (Belirli Gün)
- URL: GET /api/events/reminders/babies/{babyId}/by-date?date=2025-12-14
- Response 200 OK (ReminderListResponse)
```json
{ "babyId": 1, "data": [ { "id": 201, "babyId": 1, "title": "D Vitamini", "notes": "Her pazar", "date": "2025-12-14T08:00:00Z" } ] }
```

### 12.7 Event Sil
- URL: DELETE /api/events/{id}
- Response 204 No Content

### 12.8 Event Güncelle
- URL: PUT /api/events/{id}
- Request (UpdateEventRequest)
```json
{ "title": "Aşı Randevusu", "notes": "Not güncellendi", "date": "2025-12-14T09:00:00Z" }
```
- Response 200 OK (EventResponse)
```json
{ "id": 101, "babyId": 1, "eventType": "APPOINTMENT", "title": "Aşı Randevusu", "notes": "Not güncellendi", "date": "2025-12-14T09:00:00Z" }
```

---

## 13) Calendar
Base: /api/calendar

### 13.1 Günlük Özet
- URL: GET /api/calendar/babies/{babyId}/by-date?date=2025-12-14


- Response 200 OK (CalendarDayResponse)
- Şema
  - babyId: Long
  - date: Date (UTC gün başlangıcı)
  - items: CalendarItem[]
    - CalendarItem
      - category: CalendarCategory
      - lines: String[]
      - events: CalendarEventDetail[] | null
        - CalendarEventDetail
          - id: Long
          - eventType: REMINDER | APPOINTMENT
          - title: String
          - notes: String
          - date: Date (ISO-8601)
    - CalendarCategory: REMINDER, APPOINTMENT, DIAPER, NUTRITION, SLEEP, GROWTH, HEALTH, FIRST_MOMENT
- Örnek
```json
{
  "babyId": 1,
  "date": "2025-12-14T00:00:00Z",
  "items": [
    {
      "category": "REMINDER",
      "lines": ["D Vitamini", "08:00"],
      "events": [
        { "id": 201, "eventType": "REMINDER", "title": "D Vitamini", "notes": "Her pazar", "date": "2025-12-14T08:00:00Z" }
      ]
    },
    {
      "category": "APPOINTMENT",
      "lines": ["Aşı Randevusu", "09:00"],
      "events": [
        { "id": 101, "eventType": "APPOINTMENT", "title": "Aşı Randevusu", "notes": "3. ay kontrol", "date": "2025-12-14T09:00:00Z" }
      ]
    },
    { "category": "DIAPER", "lines": ["Bez Değişimi", "3 adet"] },
    { "category": "NUTRITION", "lines": ["Beslenme", "Emzirme: 45 dk", "Biberon: 240 ml"] },
    { "category": "SLEEP", "lines": ["Uyku", "Toplam: 2 saat 15 dk"] },
    { "category": "GROWTH", "lines": ["Büyüme", "Kilo: 7.10 kg", "Boy: 62.5 cm", "Baş çevresi: 41.2 cm"] },
    { "category": "HEALTH", "lines": ["Sağlık", "Aşı"] },
    { "category": "FIRST_MOMENT", "lines": ["İlk Anlar", "İlk Gülüş"] }
  ]
}
```
- Not: date query `yyyy-MM-dd` veya `dd.MM.yyyy`; yanıt gün aralığı UTC’ye göre hesaplanır.
- Not: Event `date` alanını ISO‑8601 olarak gönderin. Backend kayıtları UTC gün sınırıyla gruplayıp gösterdiği için mobil tarafın UTC (`Z`) göndermesi önerilir.

---


## 14) Recap (Quarterly Recap)
Base: /api/recap

### 14.1 Bebek 3 Aylık / N Aylık Recap
- URL: GET /api/recap/babies/{babyId}?months=3
- Query
  - months: opsiyonel (default: 3, min: 1)
- Response 200 OK (QuarterlyRecapResponse)
```json
{
  "babyId": 1,
  "title": "Azra'nın 3 Aylık Gelişimi",
  "periodStart": "2026-01-19T00:00:00Z",
  "periodEnd": "2026-04-19T23:59:59.999Z",
  "sleepDays": 2,
  "sleepText": "Toplam 2 gün uyuyarak geçirdi",
  "totalFedMl": 1060,
  "totalFedText": "Toplam 1 L beslendi",
  "totalFedHour": 2.0,
  "totalFedHourText": "2 saatini süt emerek geçirdi",
  "weightGainKg": 3.0,
  "weightGainText": "Toplam 3 kg aldı",
  "heightGainCm": 6.0,
  "heightGainText": "Toplam 6 cm uzadı"
}
```

---
## 15) Notifications
Base: /api

> Bu bölüm, mobil tarafta push + uygulama içi bildirim ekranı için gereken entegrasyonu anlatır.

### 15.1 Cihaz Token Kaydı (OneSignal)
- Amaç: Uygulama kapalıyken de bildirim gelebilmesi için cihazın OneSignal kimliğini backend’e kaydetmek.
- Not: Mobil taraf OneSignal SDK ile cihazın "subscription id" değerini üretir. Bu değer backend’e gönderilir.
- Auth gerekir: Authorization: Bearer <accessToken>
- URL: POST /api/device-tokens/register
- Request (RegisterDeviceTokenRequest)
```json
{
  "token": "<onesignal_subscription_id>",
  "platform": "ios" 
}
```
- Response 201 Created (DeviceTokenResponse)
```json
{
  "id": 1,
  "provider": "onesignal",
  "token": "<onesignal_subscription_id>",
  "platform": "ios",
  "active": true,
  "lastSeenAt": "2025-12-14T09:30:00"
}
```

### 15.2 Bildirim Listeleme (Uygulama İçi Bildirimler)
- Auth gerekir: Authorization: Bearer <accessToken>
- URL: GET /api/notifications
- Query Params:
  - unreadOnly: true|false (default false)
- Response 200 OK (NotificationListResponse)
```json
{
  "notifications": [
    {
      "id": 10,
      "title": "Aşı Randevusu",
      "body": "3. ay kontrol",
      "type": "APPOINTMENT",
      "data": null,
      "read": false,
      "createdAt": "2025-12-14T09:30:00"
    }
  ]
}
```

### 15.3 Bildirimi Okundu İşaretleme
- Auth gerekir: Authorization: Bearer <accessToken>
- URL: PATCH /api/notifications/{id}/read
- Response 200 OK (NotificationResponse)

### 15.4 Push Bildirimler Nasıl Üretilir?
- Backend belirli aralıklarla (scheduler) yaklaşan Event kayıtlarını tarar:
  - /api/events altında oluşturulan APPOINTMENT ve REMINDER kayıtları
- Zamanı gelen event için:
  - notifications tablosuna kayıt atılır (uygulama içi liste için)
  - ilgili kullanıcının device_tokens kayıtlarına push gönderilir (OneSignal)
- Randevu bildirim zamanları (örnek):
  - 7 gün önce
  - 2 gün önce
  - 1 gün önce
  - aynı gün
- Tekrarı engelleme:
  - notifications kaydı kaynak bilgisiyle tutulur: sourceType="EVENT", sourceId=<eventId>
  - aynı event için farklı zamanlar için sourceKey kullanılır (örn. "D-7", "D-2", "D-1", "D-0")
  - aynı event + aynı sourceKey için tekrar kayıt atılmaya çalışılırsa unique kısıt nedeniyle tekrar oluşmaz.

---

## 16) Chatbot (Bilgi Tabanı – A Sürümü)
Base: /api/chatbot

> Yapay zeka kullanılmaz; cevaplar onaylı bilgi tabanından gelir. Sağlık ve beslenme soruları kapsam dışıdır.
> Henüz son kullanıcıya açık değildir (`feature/chatbot` dalı).

### 16.1 Soru Sor (Arama)
- URL: GET /api/chatbot/search?q=<soru>&limit=3
- Auth gerekir
- Response 200 OK (ChatbotSearchResponse)
```json
{
  "status": "OK",
  "message": null,
  "results": [
    { "id": 1, "question": "Kucağa Almak Güven Verir", "answer": "...", "ageRange": null, "source": "Minik Adımlar içerik", "urgent": false, "score": 1.0 }
  ]
}
```
- status değerleri (mobil ekranı buna göre gösterir)
  - OK: uygun içerik bulundu, `results` dolu
  - EMERGENCY: acil durum kelimesi (ateş, nefes, havale, düşme...) → sadece `message` (112 / sağlık kuruluşu) gösterilir
  - OUT_OF_SCOPE: sağlık veya beslenme sorusu → sadece `message` (doktora danış) gösterilir
  - NO_RESULT: kapsam içinde ama içerik yok → `message` gösterilir; soru içerik ekibi için kaydedilir
- Not: Uygulama kullanımı soruları ("beslenme kaydı nasıl eklenir") kapsam dışı sayılmaz.
- Not: EMERGENCY ve OUT_OF_SCOPE soruları kaydedilmez (sağlık verisi tutulmaz).

### 16.2 Geri Bildirim ("Bu cevap faydalı mı?")
- URL: POST /api/chatbot/feedback
- Auth gerekir
- Request
```json
{ "knowledgeId": 1, "helpful": true }
```
- Response 204 No Content (içerik yoksa 404)

### 16.3 Bilgi Ekle (ADMIN)
- URL: POST /api/chatbot/knowledge
- Request
```json
{ "question": "Soru başlığı", "answer": "Cevap metni", "keywords": "kelime çeşitleri", "ageRange": null, "source": "Kaynak", "urgent": false, "approved": false }
```
- Response 201 Created
```json
{ "id": 25 }
```

### 16.4 Cevapsız Sorular (ADMIN)
- URL: GET /api/chatbot/unanswered?days=30
- Response 200 OK
```json
[ { "query": "bebek arabası önerir misin", "count": 3, "lastAskedAt": "2026-12-09T23:20:00" } ]
```

### 16.5 Geri Bildirim Özeti (ADMIN)
- URL: GET /api/chatbot/feedback/summary
- Response 200 OK
```json
[ { "knowledgeId": 1, "question": "Kucağa Almak Güven Verir", "helpfulCount": 4, "notHelpfulCount": 1 } ]
```

---

## Notlar
- Body’de ISO‑8601 Instant kullanın (örn. 2025-12-14T09:30:00Z)
- Multipart isteklerde request JSON string, photo binary dosyadır
- Query date iki formatı destekler: yyyy-MM-dd veya dd.MM.yyyy
- Sunucu tarafı hesaplamalarda UTC kullanılır

---

## Hata Yanıt Formatı

> Hata durumlarında backend `ProblemDetails` tabanlı bir JSON döner.
> Tüm hata yanıtlarında ortak alanlar:
> - title
> - detail
> - status
> - type

### 1) Validation Hatası (400 Bad Request)
- Örnek senaryo: body validation (örn. zorunlu alan eksik)
- Response Body (ValidationProblemDetails)
```json
{
  "title": "Validation Exception",
  "detail": "Validation Rule Problems",
  "status": "400 BAD_REQUEST",
  "type": "https://minikadimlar.com/problems/validation",
  "errors": {
    "email": "Geçerli bir e-posta adresi giriniz",
    "password": "{0} zorunludur"
  }
}
```

### 2) Business Hatası (400 Bad Request)
- Örnek senaryo: iş kuralı ihlali (BusinessException)
- Response Body (BusinessProblemDetails)
```json
{
  "title": "Business Rule Violation",
  "detail": "Past dates are not allowed.",
  "status": "400 BAD_REQUEST",
  "type": "https://minikadimlar.com/problems/business"
}
```

### 3) Authentication Hatası (401 Unauthorized)
- Örnek senaryo: token yok/geçersiz
- Response Body (AuthorizationProblemDetails)
```json
{
  "title": "Authorization Error",
  "detail": "Auth unauthorized.",
  "status": "401 UNAUTHORIZED",
  "type": "https://minikadimlar.com/problems/authorization"
}
```

### 4) Authorization Hatası (403 Forbidden)
- Örnek senaryo: kullanıcı ilgili bebeğe erişemez
- Response Body (AuthorizationProblemDetails)
```json
{
  "title": "Authorization Error",
  "detail": "Bu bebeğe erişemezsiniz",
  "status": "403 FORBIDDEN",
  "type": "https://minikadimlar.com/problems/authorization"
}
```

### 5) Not Found (404 Not Found)
- Örnek senaryo: id ile kayıt bulunamadı (NotFoundException)
- Response Body (NotFoundProblemDetails)
```json
{
  "title": "Not Found",
  "detail": "Event not found.",
  "status": "404 NOT_FOUND",
  "type": "https://minikadimlar.com/problems/not-found"
}
```

### 6) Internal Server Error (500)
- Örnek senaryo: beklenmeyen hata (InternalServerException)
- Response Body (InternalServerProblemDetails)
```json
{
  "title": "Internal Server Error",
  "detail": "Unexpected error",
  "status": "500 INTERNAL_SERVER_ERROR",
  "type": "https://minikadimlar.com/problems/internal"
}
```