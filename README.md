# 📨 Spring Boot + RabbitMQ Message Publisher

Bu proje, **Spring Boot** ve **RabbitMQ** kullanarak hem düz metin (String) hem de JSON nesnelerini (User DTO) mesaj kuyruğuna göndermeyi gösteren basit bir örnektir.

---

##  Özellikler

- RabbitMQ ile **asenkron mesaj gönderimi**
- Hem **String** hem de **JSON (User nesnesi)** desteği
- `RabbitTemplate` ile otomatik **serileştirme**
- `Jackson2JsonMessageConverter` kullanımı
- **REST API** endpoint’leri üzerinden kolay test imkânı

---

##  Proje Yapısı

```
springboot_rabbitmq/
├── config/
│   └── RabbitMQConfig.java
├── controller/
│   ├── MessageController.java
│   └── MessageJsonController.java
├── dto/
│   └── User.java
├── publisher/
│   ├── RabbitMQProducer.java
│   └── RabbitMQJsonProducer.java
└── SpringbootRabbitmqApplication.java
```

---

##  Kurulum

### 1. RabbitMQ’yu çalıştır
Docker kullanıyorsan terminalde aşağıdaki komutu çalıştır:

```bash
docker run -d   --name rabbitmq   -p 5672:5672   -p 15672:15672   rabbitmq:3-management
```

🔹 Yönetim paneli: [http://localhost:15672](http://localhost:15672)  
🔹 Kullanıcı adı: `guest`  
🔹 Parola: `guest`

---

### 2️. `application.properties`

`src/main/resources/application.properties` dosyanı şu şekilde yapılandır:

```properties
spring.application.name=springboot-rabbitmq
spring.rabbitmq.host=localhost
spring.rabbitmq.port=5672
spring.rabbitmq.username=guest
spring.rabbitmq.password=guest

rabbitmq.queue.name=queue_demo
rabbitmq.exchange.name=exchange_demo
rabbitmq.routing.key=routing_key_demo
rabbitmq.jsonQueue.name=jsonQueue_demo
rabbitmq.routingJson.key=routingJson_key_demo
```

---

### 3. Projeyi çalıştır

```bash
mvn spring-boot:run
```

veya IntelliJ / Eclipse üzerinden ana sınıfı (`SpringbootRabbitmqApplication.java`) çalıştır.

---

##  Config Sınıfı: `RabbitMQConfig.java`

Bu sınıf, **exchange**, **queue**, **binding** ve **JSON message converter** bileşenlerini yapılandırır.

- `Jackson2JsonMessageConverter()` → JSON serileştirme
- `TopicExchange()` → mesaj yönlendirmesi
- `Queue()` → kuyruğu oluşturur
- `Binding()` → routing key ile eşleştirir

---

##  API Endpoint’leri

### 1️. Düz Mesaj Gönderimi

**Endpoint:**
```
GET /api/publish?message=Merhaba
```

**Açıklama:**  
Girilen metin RabbitMQ’ya gönderilir.

**RabbitMQ Kuyruğu:** `queue_demo`

---

### 2. JSON Mesaj Gönderimi

**Endpoint:**
```
POST /api/Json/publish
```

**Body (JSON):**
```json
{
  "id": 1,
  "firstName": "Beyza",
  "lastName": "Taylan"
}
```

**RabbitMQ Kuyruğu:** `jsonQueue_demo`

---

##  Log Çıktısı Örneği

Konsolda başarılı gönderim sonrası şu şekilde bir çıktı görülür:

```
INFO  c.b.springboot_rabbitmq.publisher.RabbitMQProducer : Mesaj gönderildi : Merhaba
INFO  c.b.springboot_rabbitmq.publisher.RabbitMQJsonProducer : Mesaj(json) gönderildi : User(id=1, firstName=Beyza, lastName=Taylan)
```

---

##  Geliştirme Fikirleri

- `@RabbitListener` ekleyerek **consumer** (dinleyici) tarafı oluşturabilirsin.
- Gönderilen mesajları veri tabanına kaydedip geçmiş oluşturabilirsin.
- Swagger/OpenAPI dokümantasyonu ile endpoint’leri görselleştirebilirsin.

---


##  Gereksinimler

- Java 17+
- Maven 3+
- Docker (isteğe bağlı)
- RabbitMQ 3.x (Management plugin etkin)

