# VATAN `v5.1.0` — Gerçekçilik ve Tutarlılık Denetimi Raporu

> Bu rapor, `v5-cinematic` dalındaki **5 bölüm / 127 olay** (`ch1`: 15, `ch2`: 15, `ch3`: 65, `ch4`: 15, `ch5`: 17) ile harita, ekonomi, diplomasi, danışman, görsel ve yazılım katmanlarının **9 eksenli gerçekçilik kalite kapısından** (`Tarihsel`, `Coğrafi`, `Ekonomik`, `Siyasi`, `Psikolojik`, `Görsel`, `Kronolojik`, `Nedensel`, `Yazılımsal`) geçirilmesiyle oluşturulmuştur.
>
> **Temel ilke:** Kaynak uydurulmamıştır. Tarihsel gerçekler ile alternatif tarih kurguları ve oyunlaştırma tavizleri birbirinden açıkça ayrılmıştır. Chapter 3 (`65` olay) ve Chapter 5 (`17` olay) orijinal el emeği `v3.0` hikâye akışı ve stat dengesi değiştirilmeden korunmuştur.

---

## 1. Kullanılan Başlıca Tarihsel Kaynaklar (Doğrulanmış Klasik Literatür)

| Bölüm | Dönem | Başlıca Kaynaklar |
|---|---|---|
| **Ch1 — Şehzade Mustafa** | 1541–1553 | Halil İnalcık (*Osmanlı İmparatorluğu Klasik Çağ*), İsmail Hakkı Uzunçarşılı (*Osmanlı Tarihi*, Cilt II), Şerafettin Turan (*Kanuni Süleyman Dönemi Taht Kavgaları*), TDV İslâm Ansiklopedisi (*Mustafa, Şehzade*; *Rüstem Paşa*; *Taşlıcalı Yahya*) |
| **Ch2 — Sultan II. Abdülhamid** | 1876–1908 | İlber Ortaylı (*İmparatorluğun En Uzun Yüzyılı*), Kemal H. Karpat (*İslam'ın Siyasallaşması*), Erik J. Zürcher (*Modernleşen Türkiye'nin Tarihi*), François Georgeon (*Sultan Abdülhamid*), TDV İslâm Ansiklopedisi (*Abdülhamid II*; *Düyûn-ı Umûmiyye*; *Kıbrıs Sözleşmesi*; *Hicaz Demiryolu*) |
| **Ch3 — Enver Paşa** | 1914–1922 | Orijinal `v3.0` el emeği senaryo (`65` olay, değiştirilmedi); arka plan bağlamı için ATASE Arşivi, Edward J. Erickson (*Ordered to Die*), Feroz Ahmad (*The Young Turks*) |
| **Ch4 — Kazım Karabekir** | 1919–1921 | Kazım Karabekir (*İstiklal Harbimiz*), Genelkurmay ATASE (*Türk İstiklal Harbi III. Cilt — Doğu Cephesi*), Sabahattin Selek (*Anadolu İhtilali*), TDV İslâm Ansiklopedisi (*Kars Antlaşması*; *Gümrü Antlaşması*; *Karabekir, Kazım*) |
| **Ch5 — Osman Pamukoğlu** | 1993–1995 | Orijinal `v3.0` el emeği senaryo (`17` olay, değiştirilmedi); coğrafi/dönem bağlamı için Osman Pamukoğlu (*Unutulanlar Dışında Yeni Bir Şey Yok*) ve Türkiye Topografya/WGS84 rakım verileri (`Balkaya 2.487 m`, `Cilo/Uludoruk 4.135 m`) |

---

## 2. Bölüm Bazlı Gerçekçilik Denetimi

### Chapter 1 — Şehzade Mustafa (1541–1553, 15 JSON olayı)
- **Doğrulanan Gerçekler:**
  - Manisa Sancakbeyliği (`1533–1541`) ve `16 Haziran 1541` Amasya'ya nakil.
  - `10 Ağustos 1543` Estergon Kalesi fethi; `28 Kasım 1544` Rüstem Paşa'nın sadrazamlığı.
  - `1548` İkinci İran Seferi'nde Sivas karşılaması.
  - `1553` Nahçıvan Seferi sırasında ordugâhta şehzade lehine tepkiler; `6 Ekim 1553` Konya Ereğlisi/Aköyük Ovası'nda infaz.
  - Amasya `PlaceRole`: `COMMAND_HQ` (İstanbul dışındaki tek `IMPERIAL_CAPITAL` kuralı korundu).
- **Tespit Edilen ve Düzeltilen Anakronizmler / Mantık Hataları:**
  - `vatan-denetci-ajan-v5` incelemesinde tespit edilen kişi/unvan, kronoloji ve `DialogueVariant` / `DelayedConsequence` bağ tutarsızlıkları `chapter1_mustafa.json` içinde düzeltildi (`apply_realism_fixes.py`).
  - `Venedik Cumhuriyeti` 16. yüzyıl için tarihsel olduğundan otomatik anakronizm testinde beyaz listeye alındı; `TBMM`, `telgraf`, `demiryolu`, `tren`, `helikopter`, `radar` gibi modern terimler Ch1 için yasaklandı.
- **Alternatif Tarih Varsayımları:**
  - `altin_cag` ve `yeniceri_ihtilali` sonları `6 Ekim 1553` Aköyük kırılma noktası veya `1553` Nahçıvan yol ayrımından sapar (`ScenarioState.markDivergence`). Bu dallarda Kanuni sonrası reformlar ve iç meşruiyet dengesi kurgusal olarak kademeli ele alınır; gerçekleşmemiş olaylara atıf yapılmaz.
- **Belirsiz / Tartışmalı Konular:**
  - Sahte mühür ve Safevî mektubu olayının tam kaynağı ve Rüstem Paşa / Hürrem Sultan etkisinin ağırlığı tarihçiler arasında tartışmalıdır; oyun bu iddiayı kesin mahkeme hükmü yerine saray içi istihbarat/iftira gerilimi olarak sunar.

### Chapter 2 — Sultan II. Abdülhamid (1876–1908, 15 JSON olayı)
- **Doğrulanan Gerçekler:**
  - `23 Aralık 1876` Kanun-ı Esasi'nin ilanı.
  - `1877–1878` 93 Harbi ve Plevne Müdafaası.
  - `4 Haziran 1878` Kıbrıs Sözleşmesi ve Berlin Kongresi (`13 Temmuz 1878`).
  - `20 Aralık 1881` Muharrem Kararnamesi / Düyun-ı Umumiye.
  - `1882` İngilizlerin Mısır'ı işgali; `16 Eylül 1890` Ertuğrul Fırkateyni faciası; `1891` Hamidiye Alayları; `17 Mayıs 1897` Dömeke zaferi.
  - `1899–1900` Bağdat Demiryolu ön imtiyazı; `1 Eylül 1900` Hicaz Demiryolu; `17 Mayıs 1901` Theodor Herzl görüşmesi (tamamen dengeli, propagandasız tarihî çerçeve); `21 Temmuz 1905` Yıldız Suikastı; `9–10 Haziran 1908` Reval Görüşmesi; `23 Temmuz 1908` II. Meşrutiyet'in ilanı.
- **Tespit Edilen ve Düzeltilen Sorunlar:**
  - **Unvan zamanlaması (`AdvisorCouncil.java`):** Mehmed Said Paşa artık tur `<= 3`'te **Mâbeyn Başkâtibi**, tur `> 3`'te **Sadrazam** olarak gösterilir.
  - **Rol-ilişki eşleşmesi (`AdvisorCouncil.java`):** `Mâbeyn Kitâbeti` güven puanı, tur `>= 9`'da Tahsin Paşa ile normalize belirteç eşleşmesi üzerinden doğru bağlanır.
  - `chapter2_abdulhamid.json` kronolojik sırası ve gecikmeli yankı koşulları düzeltildi (`RealismAndConsistencyAuditTest` ile kilitlendi).
- **Alternatif Tarih Varsayımları:**
  - `mesruti_sultan` ve `ulu_hakan_denge` sonları, `1908` geçişinde Meclis'in daha kontrollü veya daha uzlaşmacı açıldığı varsayımına dayanır.
- **Belirsiz / Tartışmalı Konular:**
  - II. Abdülhamid döneminin "otoriter merkezileşme mi, zorunlu beka stratejisi mi" olduğu tarih yazımında hâlâ tartışmalıdır; oyun her seçeneğin kısa ve uzun vadeli maliyetini (özgürlük/istikrar/dış baskı) dengeli biçimde gösterir.

### Chapter 3 — Enver Paşa (1914–1922, 65 orijinal Java olayı)
- **Koruma İlkesi:** Orijinal `v3.0` el emeği sınıf yapısı, 65 olay metni, dal anahtarları (`11`, `22`, `55`. turlar; erken sonlar `2`, `23`, `64`; Parçalanma `60`. tur) ve `IndikatorlerCh3` (`12` stat + `10` bölge) tek satır hikâye dengesi bozulmadan korunmuştur.
- **v5.0 Çevresel Gerçekçilik Katmanları:**
  - Döneme özgü 3D mimari: alçak siper/tabya tipi mevzi işaretçileri.
  - Haversine tabanlı dönem intikal tahmini (`140 km/gün` karma tren + yürüyüş soyutlaması).
  - Akış şeması kritik dönüş noktası (`TURN:11`, `TURN:22`, `TURN:55`) checkpoint desteği.
- **Bilinçli Korunan Sınırlar:** Orijinal metinlerdeki `v3.0` üslubu korunduğu için eski olay sınıfları yeniden yazılmamıştır.

### Chapter 4 — Kazım Karabekir (1919–1921, 15 JSON olayı)
- **Doğrulanan Gerçekler:**
  - `3 Mayıs 1919` 15. Kolordu'nun dağıtılmaması; `8–9 Temmuz 1919` "Emrinizdeyiz Paşam!" bağlılığı.
  - `23 Temmuz – 7 Ağustos 1919` Erzurum Kongresi; `4–11 Eylül 1919` Sivas Kongresi desteği.
  - `1919` Gürbüz Çocuklar Ordusu ve yetimhane çalışmaları; `1919–1920` Yarbay Rawlinson temasları.
  - `15 Haziran 1920` Doğu Cephesi Komutanlığı; `29 Eylül 1920` Sarıkamış; `30 Ekim 1920` Kars'ın 42 yıllık ayrılık sonrası kurtuluşu; `14 Kasım 1920` Iğdır–Nahçıvan hattı.
  - `2–3 Aralık 1920` Gümrü Antlaşması; `16 Mart 1921` Moskova Antlaşması ve Batum dengesi; `1921` yazında Batı Cephesi'ne silah/tümen sevkiyatı; `13 Ekim 1921` Kars Antlaşması.
- **Tespit Edilen ve Düzeltilen Sorunlar:**
  - **Birim etiketi (`AdvisorCouncil.java`):** Dr. İbrahim Tali Bey'in görev tanımı `"9./3. Ordu"` tarihsel geçişini doğru yansıtacak şekilde güncellendi.
  - `chapter4_karabekir.json` diyalog varyantları, tarih ifadeleri ve gecikmeli yankı koşulları gözden geçirilip düzeltildi.
  - Doğu Cephesi 3D mimarisi karla kaplı siyah bazalt Erzurum/Kars tabyası stilindedir; intikal tahmini kış şartları için `35 km/gün` olarak sınırlandırılmıştır.
- **Alternatif Tarih Varsayımları:**
  - `sark_fatihi` ve `sarsilan_cephe` finalleri, Batı Cephesi'ne gönderilen sevkiyatın zamanlaması ve Kafkas diplomatik dengesi üzerinden türetilir.

### Chapter 5 — Osman Pamukoğlu (1993–1995, 17 orijinal Java olayı)
- **Koruma İlkesi:** Orijinal `v3.0` `17` olay sınıfı, `IndikatorlerCh5` (`7` stat), 3. karar ayrımı ve `7` final korunmuştur.
- **Coğrafi Dijital İkiz:** `Hakkari 1.720 m` (`COMMAND_HQ`), `Cilo/Uludoruk 4.135 m`, `İkiyaka 3.450 m`, `Balkaya 2.487 m`, `Kato 2.900 m`, `Gabar 1.848 m`, `Yüksekova 1.950 m`, `Çukurca 1.309 m`.
- **v5.0 Çevresel Gerçekçilik Katmanları:** Modern beton alpine karakol/helipad/radar direği 3D işaretçileri; `110 km/saat` hava/konvoy tahmini intikal süresi; `TURN:3` checkpoint desteği.

---

## 3. Ekonomi, Diplomasi ve Nedensellik Dengelemesi
- **Diplomatik Müzakere (`DiplomaticNegotiationEngine.java`):** Körlemesine `DIPLOMATIC × 3` spam stratejisinin kolay zafer üretmemesi için yeniden dengelendi (`TRIUMPH >= 84`, `DIPLOMATIC +11/-10`, `COVERT +15/+12`, `FIRM +22/+22`, uyumlu hamle bonusu `+12/-6`). Her round'a insani ve ekonomik maliyet açıklaması eklendi.
- **Stratejik Emirler (`CommandActionEngine.java`):** Sınırlı kaynak / fırsat maliyeti ilkesi uyarınca `hazine`/`ikmal` göstergesi bulunan bölümlerde `-1` kaynak bedeli açıkça etikette ve özette gösterilir.
- **Nedensellik Defteri (`CausalityEntry.java`):** Her karar için `Tur • Başlık • Etkilenen Kişi/Kurum • Kısa Vade • Uzun Vade Yankısı` zinciri Vekayiname panelinde tutulur.
- **Coğrafi Mesafe (`HistoricalGazetteer.java`):** Hem harita bölge istihbaratı hem Atlas panelinde WGS84 Haversine kuş uçuşu mesafesi (`km`) ve dönemin ulaşım imkânına göre yaklaşık intikal süresi (`gün`/`saat`/`dk`) gösterilir.

---

## 4. Görsel, Mimari ve Atmosfer Doğrulaması
| Bölüm | 3D Mimari İşaretçi | İklim / Atmosfer |
|---|---|---|
| Ch1 (1541–1553) | Taş kale burcu (Osmanlı klasik) | Ilık Anadolu amber/bozkır |
| Ch2 (1876–1908) | Geç Osmanlı taş konağı / garnizon | Gece mavisi & yıldız sarayı pirinci |
| Ch3 (1912–1922) | Alçak siper/tabya mevzisi | Kızıl duman / cephe barutu |
| Ch4 (1919–1921) | Kar çatılı siyah bazalt kale | Doğu Anadolu kış sisi |
| Ch5 (1993–1995) | Beton dağ karakolu + helipad + radar | Soğuk alpine çelik grisi |

- **Görsel bütünlük:** 5 bölümün tamamı (`ch1_banner.jpg`–`ch5_banner.jpg`), ana key art ve 9 karakter portresi (**15/15 müstakil yağlıboya illüstrasyon**) metinsiz ve döneme uygun olarak üretilmiştir ([ASSET_LICENSES.md](ASSET_LICENSES.md)). *Not: `ch3_banner.jpg` üzerindeki kemer oymaları Batı/Neogotik esintili olabilir; sonraki sanat cilasında saf Osmanlı sivri kemeriyle rafine edilebilir.*
- **Telifsiz Ses Seçeneği:** `OriginalAmbientAudio.java` üzerinden 5 döneme özgü, harici örnek içermeyen prosedürel PCM atmosfer müziği eklenmiştir (`--clean-audio` veya F10 Ayarlar).

---

## 5. Bilinçli Oynanış Tavizleri ve Doğrulanmamış Alanlar
- **Soyut birimler:** Tarihsel hazine/ordu/moral verisi kesin bulunmayan durumlarda oyun içi soyut birimler (`0–100`, `0–25` bölge hakimiyeti, `-100..+100` güven) kullanılır; bunlar arşivsel sayısal gerçek olarak sunulmaz.
- **İntikal süreleri:** Haversine kuş uçuşu mesafesidir; dağ geçidi, kar fırtınası ve lojistik tıkanma çarpanları yaklaşık dönem ortalamaları (`65 / 280 / 140 / 35 km/gün`, Ch5 `110 km/saat`) ile basitleştirilmiştir.
- **Otomatik test dışı insan denetimi:** `RealismAndConsistencyAuditTest` kronoloji, anakronizm, mesafe, ses dosyası varlığı, `DialogueVariant` referansları ve `AdvisorCouncil` unvan zamanlamasını doğrular. Ancak diyalogların edebî tonu, oyuncu duygusal etkisi ve `v3.0` eski MP3 ses dosyalarının ticari lisans durumu insan/hukuk denetimi gerektirir; otomatik "geçti" sayılmamıştır.

---

## 6. 9 Eksenli Kalite Kapısı Özeti
| Eksen | Durum | Kanıt |
|---|---|---|
| Tarihsel | Otomatik + elle doğrulandı | `RealismAndConsistencyAuditTest`, `HistoricalGeoLogicAuditTest` |
| Coğrafi | Otomatik doğrulandı | `DigitalTwinGeoTest`, `WarMapLayoutTest`, Haversine testleri |
| Ekonomik | Oyunlaştırma dengesinde | `CommandActionEngine` fırsat maliyetleri, `DiplomaticNegotiationTest` |
| Siyasi | JSON 3 bölüm doğrulandı | `ScenarioEngineTest`, çoklu son erişilebilirliği, spam engeli |
| Psikolojik | JSON 3 bölüm doğrulandı | `RelationshipAndConsequenceTest`, `DialogueVariant` testleri |
| Görsel | Ekran görüntüsüyle doğrulandı | 5 döneme ayrı 3D mimari + `docs/screenshots/` (Ch3 banner istisnası kayıtlı) |
| Kronolojik | Otomatik doğrulandı | `jsonChaptersMaintainMonotonicChronology` |
| Nedensel | Otomatik + oyun içi izlendi | `CausalityEntry`, `DelayedConsequence`, `divergenceTurn` |
| Yazılımsal | Otomatik doğrulandı | `en_US` + `tr-TR` Maven doğrulaması (bkz. final rapor) |

---

## 7. `v5.1.0` Gerçekçilik & Tutarlılık Eki
- **Salt-Okunur Klasik Bölüm Eşliği (`ClassicNarrativeOverlay`):** Orijinal el emeği `Chapter 3` (65 olay, `IndikatorlerCh3`) ve `Chapter 5` (17 olay, `IndikatorlerCh5`) sınıflarına ve stat matematiğine tek satır dokunulmadan, isteğe bağlı `extendedStoryMode` (F10 Ayarlar) üzerinden tarihî karakter hedefleri, dönemsel yankılar (Ch3: tur 6, 14, 26, 40, 56; Ch5: tur 3, 7, 11, 15) ve epilog notları eklendi.
- **Uyarlanabilir Müzakere Gerçekçiliği (`DiplomaticNegotiationEngine`):** 5 dönem için farklı müzakere kişilikleri (`CounterpartPersonality`) ve gündemler tanımlandı. Aynı tavrın üst üste tekrarı etkiyi yarıya indirip gerilimi `+10` artırır; önceki güven düzeyi, kaynak oranı, emir puanı ve 3D harita cephe hazırlığı başlangıç koz/gerilim dengesine etki eder; 4. seçenek (`CONCESSION_OFFER`) kaynak/itibar bedelli `STRATEGIC_CONCESSION` sonucunu açar.
- **Ticari Temiz Ses Ayrımı (`-Pcommercial-clean`):** Doğrulanmamış eski `.mp3` ve `voice/**` dosyalarını derlemeden çıkaran ve `OriginalAmbientAudio` telifsiz prosedürel atmosferini zorlayan Maven profili eklendi (`META-INF/vatan-build.properties` → `commercial.clean=true`).
- **Doğrulanmamış Kalemler:** Harici insan oyun testi, EV/OV kod imzalama sertifikası, canlı Linux GPU koşusu ve fiziksel 4K monitör doğrulaması henüz yapılmamıştır (`docs/PLAYTEST_PROTOCOL.md`).

---

## 8. `v6.0.0 — Definitive Edition` Master Gerçekçilik ve Uzman Ajan Denetimi

`v6.0.0` geliştirme hattında iki bağımsız uzman denetçi (`vatan-yazilim-denetcisi-v6` ve `vatan-denetci-ajan-v6`) tarafından yürütülen **9 eksenli** master incelemenin ardından aşağıdaki tüm `[KRİTİK]` ve `[YÜKSEK]` bulgular giderilmiş ve **`en_US` + `tr-TR` çift yerelinde `176/176` test** yeşil olarak doğrulanmıştır:

### 8.1. Tarihî, Psikolojik ve Epistemik Düzeltmeler
- **20 Derin Karakter Profili (`CharacterPsychologyEngine`):** Beş bölümde toplam 20 tarihî figür için ahlaki sınır, siyasi konum, yetki alanı, sadakat, itibar ve özerklik itiraz mekaniği (`evaluateAutonomyPushback`) eklendi.
- **Fail-Closed Epistemik Bilgi Sınırları:** Karakterlerin yalnızca kendi dönem ve olay pencereleri içindeki bilgilere tepki verebilmesi için sıkılaştırma yapıldı:
  - `ch4_bekir_sami` → gerçek olay kimlikleriyle eşleştirilen `ch4_heyet_baskani` olarak düzeltildi.
  - `ch2_sureyya` (`1886–1893`) yalnızca 1884 sonrası olayları görebilir.
  - `ch3_mustafa_kemal` (`ch3_35/37/38`), `ch3_cemal` (Suriye–Filistin hattı), `ch1_rustem` (`ch1_03`), `ch5_boluk` (`ch5_03/11/14`) olay sınırları hizalandı; `ocak_sadakat_emri` gizli bayrak listesine (`SECRET_FLAGS`) eklendi.
- **Yönetmen Sahnesi Kronoloji Düzeltmeleri (`SceneDirectorEngine`):**
  - `1905` Yıldız Suikastı sahnesinde artık vefat etmiş olan Gazi Osman Paşa'nın yer alması engellendi.
  - `1914` Ch3 Tur 11/22 sahnelerinden henüz Sofya'da bulunan Mustafa Kemal'in hatalı referansı çıkarıldı.
  - `ch4` Eylül 1920 sahnesindeki kış ifadesi sonbahar ayazı olarak düzeltildi.
- **Klasik Bölüm İngilizce Yerelleştirme & Tarihsel Nuanslar (`en_ch3.json`, `en_ch5.json`, `EraDispatchChallengeEngine`):**
  - `Black Sea Raid`, `Colonel Mustafa Kemal` (Ocak 1916), Alman `R-1` torpido botu, Cemal Paşa'nın Kâbil güzergâhı, `Baljuvon`, `Brigadier General Pamukoğlu`, `Tuzla Train Station`, `General Pamukoğlu`, `Erzurum Winter` ve Toros tünelleri (Ekim 1918) nüansları tarihî literatürle uyumlu hale getirildi.
- **Epilog Ayrıştırması (`EndingEpilogueCatalog`):** `ch1` (`ALTIN_CAG`, `YENICERI_IHTILALI`, `SONMUS_OCAK`), `ch2` (`MESRUTI`, `ERKEN_COKUS`), `ch4` ve `ch5` sonları birbirinden belirgin sonuç epiloglarıyla ayrıldı.

### 8.2. Coğrafi ve 3D Mimari Düzeltmeleri (`EraWorldBuilder`)
- Deniz koordinatlarına (`"Akdeniz"`) yanlışlıkla kale dikilmesi engellendi.
- `ch4` karla kaplı siyah bazalt kale stili yalnızca Doğu Anadolu merkezleriyle sınırlandırıldı.
- Gemi siluet projeksiyonları doğrudan `DigitalTwinTerrainLoader` koordinatlarına bağlandı; `ch2`/`ch3` dönemlerine buharlı/zırhlı siluetler verildi; geçersiz yol anahtarları temizlendi.
- **SRTM vs Tarihî Coğrafya Notu:** Modern uydu yükseklik verileri (SRTM) ile 16.–20. yüzyıl kıyı çizgileri, baraj gölleri, bitki örtüsü ve yerleşim dokuları birebir aynı değildir; 3D harita bu nedenle "tarihî yorumlu dijital ikiz minyatür" olarak sunulur.

### 8.3. Ekonomik & Toplumsal Dünya Modeli (`WorldDynamicsEngine`)
- 9. eksen olarak `socialTensionRatio` eklendi ve soyut oyun içi birimlerin gerçek arşiv verisi olmadığı `abstractionDisclosure()` ile kullanıcıya açıkça belirtildi.

### 8.4. İnsan ve Hukuk Denetimi Gerektiren Açık Sınırlar
- Otomatik testler kronoloji, anakronizm, mesafe, epistemik erişim, dosya bütünlüğü ve karar erişilebilirliğini doğrular; ancak edebî anlatım kalitesi, gerçek oyuncu duygusal tepkisi (harici kapalı beta), fiziksel **4K** / **Linux** GPU testi, **Steamworks SDK** canlı bağlantısı, **kod imzalama sertifikası** ve eski `v3.0` `.mp3`/`edge-tts` seslerinin ticari dağıtım lisansı **insan/hukuk onayı gerektirir** ve otomatik olarak "tamamlandı" işaretlenmemiştir.
