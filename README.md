# GoHealth Backend API (Spring Boot) ⚕️

> ⚠️ **Not:** Bu proje, Kotlin’e geçmeden önce geliştirdiğim eski bir Java Spring Boot backend projesidir.  
> Aktif geliştirme yapılmamaktadır — yalnızca backend mimarisi ve kod yapısını örnek olarak paylaşmak amacıyla yüklenmiştir.

## 🧩 Genel Bilgi
GoHealth, sağlık hizmetleri odaklı bir backend uygulamasıdır.  
Proje, **Spring Boot**, **PostgreSQL**, **Redis**, ve **Docker** teknolojileri ile geliştirilmiştir.  
Kullanıcı doğrulama, rol bazlı yetkilendirme ve bildirim mekanizmalarını içerir.

## 👨‍💻 Katkım
Bu projenin **backend tarafının büyük kısmını** tek başıma geliştirdim:
- `Controller`, `Service`, `Entity`, `Repository` katmanları
- JWT tabanlı kimlik doğrulama
- Unit ve integration test altyapısı
- Docker Compose yapılandırması (PostgreSQL, Redis servisleri ile birlikte)

## ⚙️ Teknolojiler
- Java 17  
- Spring Boot 3  
- PostgreSQL  
- Redis  
- Docker / Docker Compose  
- Maven  
- JUnit 5  

## 📦 Kurulum ve Çalıştırma
### 1. Install dependencies
```bash
mvn clean install

### Run project
bash
mvn spring-boot:run
### Build project
bash
mvn clean package
