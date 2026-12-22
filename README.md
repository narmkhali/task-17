# Bean Scope-ları və Dependency Injection

`UserInfoController → UserInfoService → UserRepository` layihəsinin genişləndirilmiş variantı.

İşə salmaq: `TestDersApplication` sinfini IntelliJ-də işə salın. Ünvan: `http://localhost:8080/test-demo/api/v1/user-info`

| Metod | Ünvan |
|---|---|
| GET | /api/v1/user-info/{id} |
| GET | /api/v1/user-info/all |
| POST | /api/v1/user-info/create |
| GET | /api/v1/user-info/recent |
| GET | /api/v1/scope-demo |
| GET | /api/v1/stats |

## Bölmə 1: Singleton

### Tapşırıq 6
10 sorğu göndərəndə `... yaradildi` log-u hər sinif üçün yalnız **1 dəfə** çıxdı, o da tətbiq açılanda. Bean-lər singleton-dur, bütün sorğular eyni obyekti istifadə edir.

```
UserRepository yaradildi: 698437724
UserRepository hazirdir, 3 user yuklendi
UserInfoService yaradildi: 1784908921
UserInfoController yaradildi: 1152488702
```

### Tapşırıq 7
`POST /create` id = 4 qaytardı, `GET /4` eyni user-i verdi. `GET /all` **4 user** qaytarır: açılışda yüklənən 3 user və yeni yaradılan.

### Tapşırıq 8
Singleton bean tək obyektdir, onu eyni anda bütün sorğu thread-ləri istifadə edir (Tomcat-da standart olaraq 200-ə qədər).
- `HashMap` thread-safe deyil: paralel yazmada məlumat itə və ya struktur pozula bilər.
- `counter++` üç addımdır (oxu, artır, yaz): iki thread eyni ID ala bilər.

Ona görə `ConcurrentHashMap` və `AtomicLong` istifadə olundu.

## Bölmə 2: Prototype

### Tapşırıq 11
`UserAuditLog` birbaşa konstruktora inject ediləndə 3 user üçün **1 fərqli auditId** göründü. Service singleton-dur, asılılığı yalnız bir dəfə, yaranarkən alır.

```
UserAuditLog yaradildi: 915495d6-2390-4a65-8638-306993b4c235
Audit: 915495d6-2390-4a65-8638-306993b4c235 CREATE_USER
Audit: 915495d6-2390-4a65-8638-306993b4c235 CREATE_USER
Audit: 915495d6-2390-4a65-8638-306993b4c235 CREATE_USER
```

### Tapşırıq 12
`ObjectProvider.getObject()` ilə hər çağırışda yeni obyekt yarandı, 3 user üçün **3 fərqli auditId** göründü.

```
Audit: 8b5bb4c1-9c66-4cf2-b563-e44eea9a0b60 CREATE_USER
Audit: ed46ffc3-d133-40e7-a744-7210c7e215bf CREATE_USER
Audit: ac55bce2-9016-4d6b-bc63-29c2e9daf072 CREATE_USER
```

### Tapşırıq 13
`UserAuditLog`-un `@PreDestroy` log-u **çıxmadı**. Spring prototype bean-i yaradıb verir, sonra onu izləmir, ona görə destroy mərhələsini çağırmır. Təmizləmə obyekti istifadə edən kodun məsuliyyətidir.

## Bölmə 3: Request

### Tapşırıq 16 və 17
Bir sorğuda üç qatın `requestId`-si eynidir, növbəti sorğuda fərqlidir.

```
[Controller] requestId=ca43036f
[Service] requestId=ca43036f
[Repository] requestId=ca43036f
[Controller] sorgu 3 ms cekdi
[Controller] requestId=a2170384
[Service] requestId=a2170384
[Repository] requestId=a2170384
[Controller] sorgu 0 ms cekdi
```

### Tapşırıq 18
`@Scope("request")` (proxyMode olmadan) yazanda tətbiq **açılmadı**:

```
UnsatisfiedDependencyException: Error creating bean with name 'requestContext':
Scope 'request' is not active for the current thread; consider defining a scoped proxy
for this bean if you intend to refer to it from a singleton
```

Səbəb: singleton bean-lər açılışda yaranır, o vaxt HTTP sorğusu yoxdur. Həll: `proxyMode = ScopedProxyMode.TARGET_CLASS`. (`@RequestScope` bunu özü edir.)

### Tapşırıq 19
```
class az.iktex.organization.structure.testders.component.RequestContext$$SpringCGLIB$$0
```
Singleton-a əsl obyekt yox, onun CGLIB proxy-si inject olunur. Proxy hər metod çağırışında cari sorğuya aid əsl `RequestContext`-i tapıb çağırışı ona ötürür.

## Bölmə 4: Session

### Tapşırıq 23
`server.servlet.session.timeout: 1m`. Sorğu göndərmədən gözlədikdə `@PreDestroy` log-u çıxdı. Tomcat bitmiş session-ları vaxtaşırı yoxlayır, ona görə log 1 dəqiqədən bir az gec gələ bilər.

```
RecentlyViewedUsers mehv edildi, session bitdi: [1, 2, 3]
```

### Tapşırıq 24
`/1, /3, /2, /1` açandan sonra `/recent` **1, 2, 3** ardıcıllığı ilə user-ləri qaytardı: təkrar yoxdur, ən yenisi əvvəldədir. Başqa session-da (incognito) `/recent` boş `[]` qaytardı.

Session `JSESSIONID` cookie-si ilə tanınır, incognito-nun cookie-ləri ayrıdır. Postman-da cookie saxlanmasa və ya sorğular fərqli klientdən gedərsə, hər sorğu yeni session açır, ona görə `/recent` boş gələ bilər.

### Tapşırıq 25
Request scope-da siyahı hər sorğuda yenidən yaranardı. `/1` sorğusunda əlavə olunan ID sorğu bitəndə silinərdi, `/recent` həmişə boş olardı.

## Bölmə 5: Dependency Injection

### Tapşırıq 27
İki implementasiya olanda tətbiq **açılmadı** (`NoUniqueBeanDefinitionException`):

```
Parameter 0 of constructor in UserInfoService required a single bean, but 2 were found:
	- inMemoryUserRepository
	- mockUserRepository
```

### Tapşırıq 28
`InMemoryUserRepository` üzərinə `@Primary` yazanda tətbiq açıldı, `/all` real user-ləri qaytardı.

### Tapşırıq 29
`@Primary` silindi, service konstruktorunda `@Qualifier("mockUserRepository")` yazıldı. `/all` 2 dənə `Mock User` qaytardı. (`task-5: di` commit-indəki vəziyyət.)

### Tapşırıq 30 və 31
Implementasiya olmadan tətbiq xətasız açıldı, çünki setter `@Autowired(required = false)`-dur. `ConsoleNotificationService` əlavə ediləndən sonra `createUser`-də `Xoş gəldin: ...` log-u çıxdı.

### Tapşırıq 32
Test: `UserInfoServiceTest`. Field injection-da konstruktor olmur, `new UserInfoService(mock)` kompilyasiya olunmur. Boş konstruktorla yaratsaq, field-ləri Spring doldurmadığı üçün `null` qalır və `NullPointerException` alınır. Ona görə constructor injection saxlanıldı.

### Tapşırıq 33
`List<UserRepository>` konstruktora **2 element** gətirdi: `inMemoryUserRepository` və `mockUserRepository`.

```
UserRepository sayi: 2
```

## Bölmə 6: Bonus

### Tapşırıq 34
`GET /api/v1/scope-demo` 3 dəfə çağırıldı:

| Çağırış | singleton hashCode | prototype auditId 1 | prototype auditId 2 | requestId |
|---|---|---|---|---|
| 1 | 1031780408 | daca4284-... | 448495aa-... | 64325738 |
| 2 | 1031780408 | efa30701-... | e48440cf-... | 60a93ba4 |
| 3 | 1031780408 | 2ff2c1f1-... | 399107dd-... | c57ec240 |

Singleton heç vaxt dəyişmir, prototype hər dəfə yenidir, requestId hər sorğuda dəyişir.

### Tapşırıq 35
`GET /api/v1/stats` bütün klientlər üçün eyni sayğacı göstərir, çünki `@ApplicationScope` bütün tətbiq üçün bir obyektdir.

### Tapşırıq 36
Repository `application.yaml`-dakı `app.repository-type` dəyərinə görə seçilir: `memory` və ya `mock`. `@ConditionalOnProperty` yalnız birini yaratdığı üçün `@Qualifier` artıq lazım deyil və `List<UserRepository>` 1 element verir.

### Tapşırıq 37
```
InMemoryUserRepository yaradildi: 1977508673
[BPP] before initialization: inMemoryUserRepository
UserRepository hazirdir, 3 user yuklendi
[BPP] after initialization: inMemoryUserRepository
```
Ardıcıllıq: konstruktor → `postProcessBeforeInitialization` → `@PostConstruct` → `postProcessAfterInitialization`. Proxy-lər sonuncu mərhələdə yaranır.
