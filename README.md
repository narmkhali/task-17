# Bean Scope-ları və Dependency Injection

`UserInfoController → UserInfoService → UserRepository` layihəsinin genişləndirilmiş variantı.

İşə salmaq: `TestDersApplication` sinfini IntelliJ-də işə salın. Ünvan: `http://localhost:8080/test-demo/api/v1/user-info`

| Metod | Ünvan |
|---|---|
| GET | /api/v1/user-info/{id} |
| GET | /api/v1/user-info/all |
| POST | /api/v1/user-info/create |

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
