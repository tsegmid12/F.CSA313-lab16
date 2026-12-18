# Лаб 16 — Тест дизайны (spec-first)

Энэ хүснэгтийг TicketPricing.java Javadoc спецификациас тестийн код бичихээс өмнө гаргав.

## 1. Equivalence partitioning

| ID | Функц/оролт | Анги | Муж / утга | Хүлээгдэх үр дүн |
|---|---|---|---|---|
| E1 | basePrice age | Доод хүчингүй | age < 0 | IllegalArgumentException |
| E2 | basePrice age | Багачууд | 0..5 | 0₮ |
| E3 | basePrice age | Хүүхэд | 6..17 | 5000₮ |
| E4 | basePrice age | Том хүн | 18..64 | 10000₮ |
| E5 | basePrice age | Ахмад | 65..120 | 4000₮ |
| E6 | basePrice age | Дээд хүчингүй | age > 120 | IllegalArgumentException |
| F1 | finalPrice groupSize | Хүчингүй бүлэг | groupSize < 1 | IllegalArgumentException |
| F2 | finalPrice groupSize | Хөнгөлөлтгүй бүлэг | 1..9 | бүлгийн хөнгөлөлтгүй |
| F3 | finalPrice groupSize | Хөнгөлөлттэй бүлэг | >= 10 | нэмэгдлийн дараах үнээс 15% хасна |
| F4 | finalPrice weekend | Ажлын өдөр | false | нэмэгдэлгүй |
| F5 | finalPrice weekend | Амралтын өдөр | true | суурь үнийг 20% нэмнэ |

Бүх хувийн тооцоог int-аар гүйцэтгэнэ; туршилтууд сонгосон үнүүд дээр яг бүхэл үр дүнтэй.

## 2. Boundary value analysis

| Зааг | Оролтын утгууд | Хүлээгдэх үр дүн / зорилго |
|---|---|---|
| насны доод хязгаар 0 | -1, 0, 1 | exception, 0, 0 |
| багачууд/хүүхэд 5/6 | 4, 5, 6, 7 | 0, 0, 5000, 5000 |
| хүүхэд/том хүн 17/18 | 16, 17, 18, 19 | 5000, 5000, 10000, 10000 |
| том хүн/ахмад 64/65 | 63, 64, 65, 66 | 10000, 10000, 4000, 4000 |
| насны дээд хязгаар 120 | 119, 120, 121 | 4000, 4000, exception |
| бүлгийн доод хязгаар 1 | 0, 1, 2 | exception, 10000 (weekday adult), 10000 |
| бүлгийн хөнгөлөлт 9/10 | 9, 10, 11 | 10000, 8500, 8500 (weekday adult) |
| weekend | false, true | 10000, 12000 (adult, group 1) |
| нэмэгдэл + хөнгөлөлтийн дараалал | weekend true, group 10 | 10200 (12000 × 85%) |

## 3. Тестийн төлөвлөгөө

| ID | Дуудлага | Хүлээгдэх үр дүн | EP/BVA эх |
|---|---|---|---|
| T1 | basePrice(-1) | IllegalArgumentException | E1 |
| T2 | basePrice(-1), basePrice(0), basePrice(1) | exception, 0, 0 | E1/E2 доод |
| T3 | basePrice(4), (5), (6), (7) | 0, 0, 5000, 5000 | E2/E3 зааг |
| T4 | basePrice(16), (17), (18), (19) | 5000, 5000, 10000, 10000 | E3/E4 зааг |
| T5 | basePrice(63), (64), (65), (66) | 10000, 10000, 4000, 4000 | E4/E5 зааг |
| T6 | basePrice(119), (120), (121) | 4000, 4000, exception | E5/E6 дээд |
| T7 | finalPrice(30,false,0) | IllegalArgumentException | F1 |
| T8 | finalPrice(30,false,1), (..,2), (..,9) | 10000 тус бүр | F2 / F3 заагийн өмнө |
| T9 | finalPrice(30,false,10), (..,11) | 8500 тус бүр | F3 зааг |
| T10 | finalPrice(30,false,1), (30,true,1) | 10000, 12000 | F4/F5 |
| T11 | finalPrice(30,true,10) | 10200 | F3/F5; үйлдлийн дараалал |
| T12 | finalPrice age 121 | IllegalArgumentException | E6 дамжуулалт |
