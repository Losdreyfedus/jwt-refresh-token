# 🛡️ Spring Boot JWT & Refresh Token Mimarisi

Bu proje, Spring Boot temel alınarak **JWT (JSON Web Token)** kullanılarak güvenli bir kimlik doğrulama (authentication) mekanizmasının kurulmasını ve bu yapının daha gelişmiş, gerçek dünya standartlarında bir **Refresh Token Mimarisi** ile kurgulanmasını amaçlayan kapsamlı bir ödev çalışmasıdır.

Sistem; kısa ömürlü **Access Token** ve uzun ömürlü, daha güvenli bir altyapıda (Redis) saklanan **Refresh Token** yaklaşımını benimser.

---

## 🎯 Proje Hedefleri
- **Kapsamlı Kimlik Doğrulama:** JWT tabanlı güvenli authentication altyapısının kurulması.
- **Refresh Token Mimarisi:** Süresi dolan Access Token'ların, kullanıcı tarafında şifreye gerek kalmadan yenilenebilmesinin sağlanması.
- **Mimaride Güvenlik:** Refresh Token'ların bellek içi (In-Memory / Redis) veritabanında yönetilmesi ile anında geçersiz kılma (Revoke/Logout) kontrolü.
- **Mühendislik Prensipleri:** Modern **SOLID**, **Clean Code** ve **OOP** prensiplerine harfiyen uyumlu, sürdürülebilir bir proje tasarımı oluşturmak.

---

## 🏗️ Temel Mühendislik Prensipleri ve Mimari Tasarım

Proje; Clean Architecture hedeflenerek Çok Katmanlı Mimari (N-Tier Architecture) yaklaşımıyla inşa edilmiştir.

### 🌟 S.O.L.I.D. Prensipleri Uygulamaları
* **Single Responsibility Principle (SRP):** Sınıflar yalnızca kendi sorumluluklarını yerine getirir. Örneğin `JwtUtils` sadece token oluşturma ve doğrulama yapar. `AuthService` sadece kullanıcı kayıt/giriş işlemlerinden sorumludur; token üretim detayıyla ilgilenmez. HTTP trafiğini yalnızca `Controller` katmanı yönetir.
* **Open/Closed Principle (OCP):** Mevcut kodu değiştirmeden yeni özellik eklenebilir yapıdadır. Spring Security'nin sağladığı `UserDetails` arayüzü `UserDetailsImpl` olarak genişletilmiş, standart filtre yetenekleri `OncePerRequestFilter` sınıfından türetilen özel `AuthTokenFilter` ile esnetilmiştir.
* **Liskov Substitution Principle (LSP):** Spring Data JPA/Redis altındaki sınıflar ve `Authentication` implementasyonları ana arayüzlerinin beklentisine her an uygundur. Ata nesnelerin kullanıldığı her yerde, projeye özgü türetilmiş nesneler problemsiz çalışır.
* **Interface Segregation Principle (ISP):** Servis ve veritabanı kurgusunda doğrudan `CrudRepository` türetilerek sadece gerekli veritabanı davranışları projeye entegre edilmiştir. Gereksiz veya "dummy" metotlar override edilmemiştir.
* **Dependency Inversion Principle (DIP):** Servisler (örn. `AuthService`), Controller'lara doğrudan instance edilmek yerine (new anahtar kelimesi olmadan), **Constructor Injection** yöntemi ile abstraction (soyutlama) üzerinden Spring IoC container tarafından enjekte edilmiştir.

### 🎨 Clean Code & OOP Prensipleri
- **Anlamlı İsimlendirmeler:** Metotların (örn: `verifyExpiration`), DTO nesnelerinin (örn: `TokenRefreshRequest`) ne yaptığı sadece isminden dahi anlaşılabilir durumdadır.
- **Hata Yönetimi (Exception Handling):** Uygulama hiçbir zaman genel bir StackTrace fırlatmaz. `TokenRefreshException`, `UserNotFoundException` gibi custom (özel) hata tipleri oluşturulmuş ve bunlar `@RestControllerAdvice` (GlobalExceptionHandler) tarafından yakalanıp temiz, standartlaştırılmış bir JSON formatında kullanıcıya sunulmaktadır.
- **Encapsulation:** Tüm "Entity" ve özellikler `private` tanımlanarak, veriye yalnızca getter/setter erişim izinlerine bırakılmıştır.
- **Gevşek Bağlılık (Loose Coupling):** Katmanlar arası (Controller -> Service -> Repository) tek yönlü ve arayüzler kanalıyla haberleşme sağlandığı için bir bileşende yapılan değişiklik diğerini doğrudan bozmaz.

### 🧩 Kullanılan Tasarım Kalıpları (Design Patterns)
1. **Dependency Injection (DI) / Inversion of Control (IoC):** Sınıflar arası bağımlılıklar kontrol edilerek Spring'in Bean altyapısına bırakılmıştır.
2. **Data Transfer Object (DTO):** İstemciden (client) gelen veriler ve veritabanı (Entity) varlıkları birbirine doğrudan dokunmaz! Dışarıyla veri alışverişi `RegisterRequest`, `JwtResponse` vb. **DTO** yapısıyla sınırlandırılmıştır. 
3. **Repository Pattern:** Veritabanına ait SQL / Redis sorguları kod geneline saçılmaz, sadece `UserRepository` ve `RefreshTokenRepository` arayüzlerinde merkezileştirilmiştir.
4. **Singleton Kalıbı:** Tüm servisler ve repository bileşenleri Spring Container tarafından "Singleton" kalıbı ile bellekte tek bir kopyada tutulurlar, bu sayede sunucu performansı optimize edilmiştir.
5. **Builder (Yapıcı) Kalıbı:** `Jwts.builder()` altyapısı ile karmaşık JSON Web Token nesnelerinin adım adım (method-chaining) üretilmesi aşamasında kalıp mimariden faydalanılmıştır.

---

## 🛠️ Proje Yapısı (Package Structure)

Projede uygulanan tüm sınıfların ve hiyerarşik dağılımın detaylı dökümü aşağıdadır:

```text
src/main/java/com/n11bootcamp/jwtrefreshtokenodev/
 │── JwtrefreshtokenodevApplication.java
 │
 ├── config/
 │   └── SecurityConfig.java               # Security Filter-Chain ayarları
 │
 ├── controller/
 │   ├── AuthController.java               # Authentication (Giriş/Kayıt/Çıkış) endpointleri
 │   └── TestController.java               # Güvenliği test etmek için mock/test uçları
 │
 ├── dto/
 │   ├── request/
 │   │   ├── LoginRequest.java             # Giriş form modeli
 │   │   ├── RegisterRequest.java          # Kayıt form modeli
 │   │   └── TokenRefreshRequest.java      # Yenileme isteği modeli
 │   └── response/
 │       ├── ErrorResponse.java            # Hata JSON modelleme
 │       ├── JwtResponse.java              # Giriş başarılı cevap modeli
 │       ├── MessageResponse.java          # Basit string bildirim modeli
 │       └── TokenRefreshResponse.java     # Token yenilendi cevap modeli
 │
 ├── entity/
 │   ├── RefreshToken.java                 # Redis Refresh Token varlığı (@RedisHash)
 │   └── User.java                         # PostgreSQL Kullanıcı varlığı (@Entity)
 │
 ├── enums/
 │   └── RoleType.java                     # Spring Security Rollers (ROLE_USER, vs.)
 │
 ├── exception/
 │   ├── AuthenticationFailedException.java# Özelleştirilmiş giriş hatası
 │   ├── GlobalExceptionHandler.java       # (@RestControllerAdvice) Tüm hataların yöneticisi
 │   ├── TokenRefreshException.java        # Süresi dolan veya bulunamayan token hatası
 │   ├── UserAlreadyExistsException.java   # Kayıt olmaya çalışan çakışan spesifik hata
 │   └── UserNotFoundException.java        # Arama başarısız hatası
 │
 ├── repository/
 │   ├── RefreshTokenRepository.java       # Redis iletişimi
 │   └── UserRepository.java               # DBMS SQL iletişimi
 │
 ├── security/
 │   ├── jwt/
 │   │   ├── AuthTokenFilter.java          # Her isteği kontrol eden Interceptor/Filter
 │   │   └── JwtUtils.java                 # Jwts builder ve parser metodlar
 │   └── service/
 │       ├── UserDetailsImpl.java          # Spring Security için User implementasyonu
 │       └── UserDetailsServiceImpl.java   # İlgili kullanıcının UserDetailsService katmanı
 │
 └── service/
     ├── AuthService.java                  # Giriş ve kayıt mantığını işletir
     └── RefreshTokenService.java          # Token yaşam döngüsü yenilemelerini yapar
```

---

## 🚀 Teknolojik Altyapı ve Veri Saklama
* **Backend:** Java 21 & Spring Boot 3.5.14
* **Güvenlik Mimari:** Spring Security & JJWT (0.12.5) (`STATELESS` mimari)
* **Kalıcı Veritabanı:** PostgreSQL 17 (Kullanıcı bilgileri için `users` tablosu)
* **Süratli / Geçici Veritabanı (Cache):** Redis 7 (Refresh token yönetimi için `RefreshToken` Hashes. Böylece token anında Revoke/İptal edilebilir)

### 📌 Token Yaşam Döngüsü & Akış Akıllı Tahtası
1. **Register & Login:** Kullanıcı başarıyla girer, sistem iki token üretir: (A) 15 dk geçerli JWT **Access Token**, (B) Redis üzerinde 7 gün saklanacak UUID tabanlı **Refresh Token**.
2. **Korumalı Engeller (Guard):** Kullanıcı HTTP Header içine JWT ekleyerek dolaşır (`Authorization: Bearer <TOKEN>`).
3. **Senaryo - Süre Dolumu:** Access token süresi bittiğinde, client `/api/auth/refreshtoken` yoluna elindeki valid Refresh Token'i atar.
4. **Mekanizma - Yenileme:** Refresh token kontrol edilir (Redis'te var mı? Süresi dolmuş mu?). Valid ise kullanıcıya şifre sorulmadan taze bir Access Token teslim edilir.
5. **Güvenli Çıkış (Logout):** Çıkış anında Redis üzerindeki ilgili kullanıcının refresh token'ı fiziksel olarak veri tabanından silinir (**Revoke**). Bu dakikadan sonra, eski bir refresh token yeniden kullanılarak sisteme kaçak giriş yapılamaz.

---

## 💻 API Kullanım Senaryoları (Endpoints)
*(Sistem genel olarak `http://localhost:8080` portu üzerinden dinlenmektedir.)*

| Metot  | Endpoint | Açıklama |
| ------------- | ------------- | ------------- |
| `POST`  | `/api/auth/register` | Sisteme yeni kullanıcı kaydeder (Username, email, password, role)  |
| `POST`  | `/api/auth/login` | Sisteme login olur. Olası sonuç: Dönüş içerisinde `accessToken` ve `refreshToken` bulunur. |
| `POST`  | `/api/auth/refreshtoken` | Erişimi kesilen (Access token'ı sönen) kullanıcının elindeki `refreshToken` ile yeni token diler. |
| `POST`  | `/api/auth/logout` | Sistemden çıkış yapar. (*Header içerisine AccessToken konulması zorunludur!*) |

### 🚀 Postman ile Kolay Test Entegrasyonu

Projenin kök dizininde yer alan **`postman_collection.json`** dosyası, tüm API test senaryolarınızı otomatize etmek üzere hazır olarak sunulmuştur.
Bu dosyayı Postman üzerindeki **Import** seçeneğinden içeri aktararak kullanabilirsiniz.

* **Otomatik Ortam (Environment) Yönetimi:** Login isteği (Login Request) atıldığında, geriye dönen JSON içerisindeki `accessToken`, `refreshToken` ve `user_id` değişkenleri collection üzerinden otomatik olarak yakalanır. Bir sonraki auth/refreshtoken veya auth/logout isteklerinde bu değerler token olarak header'a veya body'e *manuel hiçbir işlem yapmanıza gerek kalmadan* doğrudan enjekte edilir.
* **Test Akışı (Flow):** Register ol, Login ol, geçersiz token bekle (veya manuel refreshtoken bas) ve son olarak Logout yap şeklinde mantıksal bir sıra halinde kayıtlıdır.

---

## 🐳 Uygulamayı Ayaklandırma (Getting Started)

Proje container (Docker-Compose) mimarisine hazırdır, başka harici kurulumlara ihtiyacınız yoktur:

**1. Veritabanı ve Redis Konteynerlerini Kaldırın (Sadece Docker Engine gerektirir):**
```bash
docker-compose up -d
```
*(PostgreSQL localhost:5432, Redis localhost:6379 portunda odayı hazır eder.)*

**2. Projeyi Çalıştırın (Maven Wrapper kullanılarak):**
```bash
.\mvnw.cmd spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=local"
```

Projede Unit Testler, Service Integration Testleri ve Repository Testleri paket halinde mevcuttur.
Mevcut test skorlarını görmek için:
```bash
.\mvnw.cmd test
```

Başarılı tasarımlar ve kodlamalar dilerim. Projenin sunduğu mimari kalite sayesinde ileride kolaylıkla mikroservis platformlarına taşınabilir veya Horizontal Scaling (Yatay Büyüme) mimarisine yatkınlık gösterebilir (Tokenlar in-memory redis'te saklandığı için state sorunu barındırmaz).