-- Seed tourist places (landmarks, resorts, natural attractions) for Kazakhstan, Turkey and the countries from V34.
-- Stored as SETTLEMENT cities so they can be picked as route/post locations. Coordinates are approximate.
-- kk names follow the ru spelling unless a Kazakh name is known.

-- KZ
INSERT INTO geography.city (country_id, original_name, city_type, latitude, longitude, timezone)
SELECT c.id, v.original_name, v.city_type, v.latitude, v.longitude, v.timezone
FROM (VALUES
    ('Кольсай', 'SETTLEMENT', 42.9890, 78.3290, 'Asia/Almaty'),
    ('Каинды', 'SETTLEMENT', 42.9886, 78.4694, 'Asia/Almaty'),
    ('Чарын', 'SETTLEMENT', 43.3500, 79.0833, 'Asia/Almaty'),
    ('Алаколь', 'SETTLEMENT', 46.1667, 81.7667, 'Asia/Almaty'),
    ('Капшагай', 'SETTLEMENT', 43.8833, 77.0833, 'Asia/Almaty'),
    ('Медеу', 'SETTLEMENT', 43.1572, 77.0589, 'Asia/Almaty'),
    ('Шымбулак', 'SETTLEMENT', 43.1272, 77.0806, 'Asia/Almaty'),
    ('Большое Алматинское озеро', 'SETTLEMENT', 43.0522, 76.9906, 'Asia/Almaty'),
    ('Кок-Жайляу', 'SETTLEMENT', 43.0900, 77.0300, 'Asia/Almaty'),
    ('Тургень', 'SETTLEMENT', 43.3500, 77.7667, 'Asia/Almaty'),
    ('Алтын-Эмель', 'SETTLEMENT', 44.0000, 78.5000, 'Asia/Almaty'),
    ('Тамгалы', 'SETTLEMENT', 43.8617, 75.6039, 'Asia/Almaty'),
    ('Бозжыра', 'SETTLEMENT', 43.3667, 55.0833, 'Asia/Aqtau'),
    ('Устюрт', 'SETTLEMENT', 44.0000, 55.0000, 'Asia/Aqtau'),
    ('Катон-Карагай', 'SETTLEMENT', 49.1700, 85.6000, 'Asia/Almaty'),
    ('Рахмановские ключи', 'SETTLEMENT', 49.3167, 86.2500, 'Asia/Almaty'),
    ('Аксу-Жабаглы', 'SETTLEMENT', 42.3833, 70.5833, 'Asia/Almaty'),
    ('Сайрам', 'SETTLEMENT', 42.3000, 70.0000, 'Asia/Almaty'),
    ('Отрар', 'SETTLEMENT', 42.8500, 68.3000, 'Asia/Almaty'),
    ('Маркаколь', 'SETTLEMENT', 48.7500, 85.7500, 'Asia/Almaty'),
    ('Нарынкол', 'SETTLEMENT', 42.7000, 80.2000, 'Asia/Almaty')
) AS v(original_name, city_type, latitude, longitude, timezone)
JOIN geography.country c ON c.iso_code = 'KZ';

INSERT INTO geography.city_translation (city_id, language_code, name)
SELECT ci.id, t.language_code, t.name
FROM (VALUES
    ('Кольсай', 'ru', 'Кольсайские озёра'),
    ('Кольсай', 'en', 'Kolsai Lakes'),
    ('Кольсай', 'kk', 'Көлсай көлдері'),
    ('Каинды', 'ru', 'Озеро Каинды'),
    ('Каинды', 'en', 'Kaindy Lake'),
    ('Каинды', 'kk', 'Қайыңды көлі'),
    ('Чарын', 'ru', 'Чарынский каньон'),
    ('Чарын', 'en', 'Charyn Canyon'),
    ('Чарын', 'kk', 'Шарын шатқалы'),
    ('Алаколь', 'ru', 'Озеро Алаколь'),
    ('Алаколь', 'en', 'Alakol Lake'),
    ('Алаколь', 'kk', 'Алакөл'),
    ('Капшагай', 'ru', 'Капшагайское водохранилище'),
    ('Капшагай', 'en', 'Kapchagay Reservoir'),
    ('Капшагай', 'kk', 'Қапшағай'),
    ('Медеу', 'ru', 'Медеу'),
    ('Медеу', 'en', 'Medeu'),
    ('Медеу', 'kk', 'Медеу'),
    ('Шымбулак', 'ru', 'Шымбулак'),
    ('Шымбулак', 'en', 'Shymbulak'),
    ('Шымбулак', 'kk', 'Шымбұлақ'),
    ('Большое Алматинское озеро', 'ru', 'Большое Алматинское озеро'),
    ('Большое Алматинское озеро', 'en', 'Big Almaty Lake'),
    ('Большое Алматинское озеро', 'kk', 'Үлкен Алматы көлі'),
    ('Кок-Жайляу', 'ru', 'Кок-Жайляу'),
    ('Кок-Жайляу', 'en', 'Kok-Zhailau'),
    ('Кок-Жайляу', 'kk', 'Көкжайлау'),
    ('Тургень', 'ru', 'Тургеньские водопады'),
    ('Тургень', 'en', 'Turgen Gorge'),
    ('Тургень', 'kk', 'Түрген шатқалы'),
    ('Алтын-Эмель', 'ru', 'Алтын-Эмель'),
    ('Алтын-Эмель', 'en', 'Altyn-Emel'),
    ('Алтын-Эмель', 'kk', 'Алтынемел'),
    ('Тамгалы', 'ru', 'Тамгалы'),
    ('Тамгалы', 'en', 'Tamgaly'),
    ('Тамгалы', 'kk', 'Тамғалы'),
    ('Бозжыра', 'ru', 'Урочище Бозжыра'),
    ('Бозжыра', 'en', 'Bozzhyra Tract'),
    ('Бозжыра', 'kk', 'Бозжыра'),
    ('Устюрт', 'ru', 'Плато Устюрт'),
    ('Устюрт', 'en', 'Ustyurt Plateau'),
    ('Устюрт', 'kk', 'Үстірт'),
    ('Катон-Карагай', 'ru', 'Катон-Карагай'),
    ('Катон-Карагай', 'en', 'Katon-Karagay'),
    ('Катон-Карагай', 'kk', 'Қатонқарағай'),
    ('Рахмановские ключи', 'ru', 'Рахмановские ключи'),
    ('Рахмановские ключи', 'en', 'Rakhmanovskiye Klyuchi'),
    ('Рахмановские ключи', 'kk', 'Рахман қайнары'),
    ('Аксу-Жабаглы', 'ru', 'Аксу-Жабаглы'),
    ('Аксу-Жабаглы', 'en', 'Aksu-Zhabagly'),
    ('Аксу-Жабаглы', 'kk', 'Ақсу-Жабағылы'),
    ('Сайрам', 'ru', 'Сайрам'),
    ('Сайрам', 'en', 'Sayram'),
    ('Сайрам', 'kk', 'Сайрам'),
    ('Отрар', 'ru', 'Городище Отрар'),
    ('Отрар', 'en', 'Otrar'),
    ('Отрар', 'kk', 'Отырар'),
    ('Маркаколь', 'ru', 'Озеро Маркаколь'),
    ('Маркаколь', 'en', 'Markakol Lake'),
    ('Маркаколь', 'kk', 'Марқакөл'),
    ('Нарынкол', 'ru', 'Нарынкол'),
    ('Нарынкол', 'en', 'Narynkol'),
    ('Нарынкол', 'kk', 'Нарынқол')
) AS t(original_name, language_code, name)
JOIN geography.country c ON c.iso_code = 'KZ'
JOIN geography.city ci ON ci.country_id = c.id AND ci.original_name = t.original_name;

-- TR
INSERT INTO geography.city (country_id, original_name, city_type, latitude, longitude, timezone)
SELECT c.id, v.original_name, v.city_type, v.latitude, v.longitude, v.timezone
FROM (VALUES
    ('Alaçatı', 'SETTLEMENT', 38.2833, 26.3667, 'Europe/Istanbul'),
    ('Efes', 'SETTLEMENT', 37.9411, 27.3419, 'Europe/Istanbul'),
    ('Truva', 'SETTLEMENT', 39.9575, 26.2389, 'Europe/Istanbul'),
    ('Nemrut', 'SETTLEMENT', 37.9808, 38.7408, 'Europe/Istanbul'),
    ('Bozcaada', 'SETTLEMENT', 39.8350, 26.0710, 'Europe/Istanbul'),
    ('Abant', 'SETTLEMENT', 40.6000, 31.2800, 'Europe/Istanbul'),
    ('Sümela', 'SETTLEMENT', 40.6892, 39.6561, 'Europe/Istanbul'),
    ('Ayder', 'SETTLEMENT', 40.9667, 41.1000, 'Europe/Istanbul')
) AS v(original_name, city_type, latitude, longitude, timezone)
JOIN geography.country c ON c.iso_code = 'TR';

INSERT INTO geography.city_translation (city_id, language_code, name)
SELECT ci.id, t.language_code, t.name
FROM (VALUES
    ('Alaçatı', 'ru', 'Аласата'),
    ('Alaçatı', 'en', 'Alacati'),
    ('Alaçatı', 'kk', 'Аласата'),
    ('Efes', 'ru', 'Эфес'),
    ('Efes', 'en', 'Ephesus'),
    ('Efes', 'kk', 'Эфес'),
    ('Truva', 'ru', 'Троя'),
    ('Truva', 'en', 'Troy'),
    ('Truva', 'kk', 'Троя'),
    ('Nemrut', 'ru', 'Гора Немрут'),
    ('Nemrut', 'en', 'Mount Nemrut'),
    ('Nemrut', 'kk', 'Гора Немрут'),
    ('Bozcaada', 'ru', 'Бозджаада'),
    ('Bozcaada', 'en', 'Bozcaada'),
    ('Bozcaada', 'kk', 'Бозджаада'),
    ('Abant', 'ru', 'Озеро Абант'),
    ('Abant', 'en', 'Lake Abant'),
    ('Abant', 'kk', 'Озеро Абант'),
    ('Sümela', 'ru', 'Монастырь Сумела'),
    ('Sümela', 'en', 'Sumela Monastery'),
    ('Sümela', 'kk', 'Монастырь Сумела'),
    ('Ayder', 'ru', 'Айдер'),
    ('Ayder', 'en', 'Ayder'),
    ('Ayder', 'kk', 'Айдер')
) AS t(original_name, language_code, name)
JOIN geography.country c ON c.iso_code = 'TR'
JOIN geography.city ci ON ci.country_id = c.id AND ci.original_name = t.original_name;

-- AE
INSERT INTO geography.city (country_id, original_name, city_type, latitude, longitude, timezone)
SELECT c.id, v.original_name, v.city_type, v.latitude, v.longitude, v.timezone
FROM (VALUES
    ('Palm Jumeirah', 'SETTLEMENT', 25.1124, 55.1390, 'Asia/Dubai'),
    ('Hatta', 'SETTLEMENT', 24.8000, 56.1167, 'Asia/Dubai'),
    ('Liwa Oasis', 'SETTLEMENT', 23.1333, 53.7667, 'Asia/Dubai'),
    ('Jebel Jais', 'SETTLEMENT', 25.9500, 56.1167, 'Asia/Dubai'),
    ('Yas Island', 'SETTLEMENT', 24.4672, 54.6031, 'Asia/Dubai'),
    ('Saadiyat Island', 'SETTLEMENT', 24.5333, 54.4333, 'Asia/Dubai'),
    ('Sir Bani Yas Island', 'SETTLEMENT', 24.3333, 52.6000, 'Asia/Dubai'),
    ('Khor Fakkan', 'SETTLEMENT', 25.3411, 56.3556, 'Asia/Dubai')
) AS v(original_name, city_type, latitude, longitude, timezone)
JOIN geography.country c ON c.iso_code = 'AE';

INSERT INTO geography.city_translation (city_id, language_code, name)
SELECT ci.id, t.language_code, t.name
FROM (VALUES
    ('Palm Jumeirah', 'ru', 'Пальма Джумейра'),
    ('Palm Jumeirah', 'en', 'Palm Jumeirah'),
    ('Palm Jumeirah', 'kk', 'Пальма Джумейра'),
    ('Hatta', 'ru', 'Хатта'),
    ('Hatta', 'en', 'Hatta'),
    ('Hatta', 'kk', 'Хатта'),
    ('Liwa Oasis', 'ru', 'Оазис Лива'),
    ('Liwa Oasis', 'en', 'Liwa Oasis'),
    ('Liwa Oasis', 'kk', 'Оазис Лива'),
    ('Jebel Jais', 'ru', 'Джебель-Джайс'),
    ('Jebel Jais', 'en', 'Jebel Jais'),
    ('Jebel Jais', 'kk', 'Джебель-Джайс'),
    ('Yas Island', 'ru', 'Остров Яс'),
    ('Yas Island', 'en', 'Yas Island'),
    ('Yas Island', 'kk', 'Остров Яс'),
    ('Saadiyat Island', 'ru', 'Остров Саадият'),
    ('Saadiyat Island', 'en', 'Saadiyat Island'),
    ('Saadiyat Island', 'kk', 'Остров Саадият'),
    ('Sir Bani Yas Island', 'ru', 'Остров Сир-Бани-Яс'),
    ('Sir Bani Yas Island', 'en', 'Sir Bani Yas Island'),
    ('Sir Bani Yas Island', 'kk', 'Остров Сир-Бани-Яс'),
    ('Khor Fakkan', 'ru', 'Хор-Факкан'),
    ('Khor Fakkan', 'en', 'Khor Fakkan'),
    ('Khor Fakkan', 'kk', 'Хор-Факкан')
) AS t(original_name, language_code, name)
JOIN geography.country c ON c.iso_code = 'AE'
JOIN geography.city ci ON ci.country_id = c.id AND ci.original_name = t.original_name;

-- VN
INSERT INTO geography.city (country_id, original_name, city_type, latitude, longitude, timezone)
SELECT c.id, v.original_name, v.city_type, v.latitude, v.longitude, v.timezone
FROM (VALUES
    ('Ha Giang', 'SETTLEMENT', 22.8233, 104.9836, 'Asia/Ho_Chi_Minh'),
    ('Ninh Binh', 'SETTLEMENT', 20.2506, 105.9745, 'Asia/Ho_Chi_Minh'),
    ('Tam Coc', 'SETTLEMENT', 20.2160, 105.9380, 'Asia/Ho_Chi_Minh'),
    ('Cat Ba', 'SETTLEMENT', 20.7270, 107.0480, 'Asia/Ho_Chi_Minh'),
    ('Phong Nha', 'SETTLEMENT', 17.5917, 106.2833, 'Asia/Ho_Chi_Minh'),
    ('Mai Chau', 'SETTLEMENT', 20.6580, 105.0610, 'Asia/Ho_Chi_Minh'),
    ('Con Dao', 'SETTLEMENT', 8.6833, 106.6000, 'Asia/Ho_Chi_Minh'),
    ('Ba Na Hills', 'SETTLEMENT', 15.9970, 107.9880, 'Asia/Ho_Chi_Minh'),
    ('My Son', 'SETTLEMENT', 15.7640, 108.1240, 'Asia/Ho_Chi_Minh'),
    ('Moc Chau', 'SETTLEMENT', 20.8500, 104.6833, 'Asia/Ho_Chi_Minh'),
    ('Quy Nhon', 'SETTLEMENT', 13.7830, 109.2197, 'Asia/Ho_Chi_Minh'),
    ('Can Tho', 'SETTLEMENT', 10.0452, 105.7469, 'Asia/Ho_Chi_Minh'),
    ('Ban Gioc Waterfall', 'SETTLEMENT', 22.8550, 106.7240, 'Asia/Ho_Chi_Minh')
) AS v(original_name, city_type, latitude, longitude, timezone)
JOIN geography.country c ON c.iso_code = 'VN';

INSERT INTO geography.city_translation (city_id, language_code, name)
SELECT ci.id, t.language_code, t.name
FROM (VALUES
    ('Ha Giang', 'ru', 'Хазянг'),
    ('Ha Giang', 'en', 'Ha Giang'),
    ('Ha Giang', 'kk', 'Хазянг'),
    ('Ninh Binh', 'ru', 'Ниньбинь'),
    ('Ninh Binh', 'en', 'Ninh Binh'),
    ('Ninh Binh', 'kk', 'Ниньбинь'),
    ('Tam Coc', 'ru', 'Там Кок'),
    ('Tam Coc', 'en', 'Tam Coc'),
    ('Tam Coc', 'kk', 'Там Кок'),
    ('Cat Ba', 'ru', 'Остров Катба'),
    ('Cat Ba', 'en', 'Cat Ba'),
    ('Cat Ba', 'kk', 'Остров Катба'),
    ('Phong Nha', 'ru', 'Фонгня'),
    ('Phong Nha', 'en', 'Phong Nha'),
    ('Phong Nha', 'kk', 'Фонгня'),
    ('Mai Chau', 'ru', 'Май Тяу'),
    ('Mai Chau', 'en', 'Mai Chau'),
    ('Mai Chau', 'kk', 'Май Тяу'),
    ('Con Dao', 'ru', 'Кондао'),
    ('Con Dao', 'en', 'Con Dao'),
    ('Con Dao', 'kk', 'Кондао'),
    ('Ba Na Hills', 'ru', 'Ба На Хиллс'),
    ('Ba Na Hills', 'en', 'Ba Na Hills'),
    ('Ba Na Hills', 'kk', 'Ба На Хиллс'),
    ('My Son', 'ru', 'Мишон'),
    ('My Son', 'en', 'My Son'),
    ('My Son', 'kk', 'Мишон'),
    ('Moc Chau', 'ru', 'Мокчау'),
    ('Moc Chau', 'en', 'Moc Chau'),
    ('Moc Chau', 'kk', 'Мокчау'),
    ('Quy Nhon', 'ru', 'Куинён'),
    ('Quy Nhon', 'en', 'Quy Nhon'),
    ('Quy Nhon', 'kk', 'Куинён'),
    ('Can Tho', 'ru', 'Кантхо'),
    ('Can Tho', 'en', 'Can Tho'),
    ('Can Tho', 'kk', 'Кантхо'),
    ('Ban Gioc Waterfall', 'ru', 'Водопад Бангьок'),
    ('Ban Gioc Waterfall', 'en', 'Ban Gioc Waterfall'),
    ('Ban Gioc Waterfall', 'kk', 'Водопад Бангьок')
) AS t(original_name, language_code, name)
JOIN geography.country c ON c.iso_code = 'VN'
JOIN geography.city ci ON ci.country_id = c.id AND ci.original_name = t.original_name;

-- TH
INSERT INTO geography.city (country_id, original_name, city_type, latitude, longitude, timezone)
SELECT c.id, v.original_name, v.city_type, v.latitude, v.longitude, v.timezone
FROM (VALUES
    ('Phi Phi Islands', 'SETTLEMENT', 7.7407, 98.7784, 'Asia/Bangkok'),
    ('Koh Lanta', 'SETTLEMENT', 7.6500, 99.0833, 'Asia/Bangkok'),
    ('Koh Chang', 'SETTLEMENT', 12.0500, 102.3500, 'Asia/Bangkok'),
    ('Railay Beach', 'SETTLEMENT', 8.0100, 98.8360, 'Asia/Bangkok'),
    ('Khao Sok', 'SETTLEMENT', 8.9167, 98.5333, 'Asia/Bangkok'),
    ('Sukhothai', 'SETTLEMENT', 17.0078, 99.8230, 'Asia/Bangkok'),
    ('Koh Lipe', 'SETTLEMENT', 6.4833, 99.3000, 'Asia/Bangkok'),
    ('Koh Samet', 'SETTLEMENT', 12.5667, 101.4500, 'Asia/Bangkok'),
    ('Phang Nga Bay', 'SETTLEMENT', 8.2700, 98.5000, 'Asia/Bangkok'),
    ('Doi Inthanon', 'SETTLEMENT', 18.5883, 98.4867, 'Asia/Bangkok'),
    ('Mae Hong Son', 'SETTLEMENT', 19.3010, 97.9685, 'Asia/Bangkok'),
    ('Khao Yai', 'SETTLEMENT', 14.4380, 101.3720, 'Asia/Bangkok'),
    ('Koh Kood', 'SETTLEMENT', 11.6500, 102.5500, 'Asia/Bangkok')
) AS v(original_name, city_type, latitude, longitude, timezone)
JOIN geography.country c ON c.iso_code = 'TH';

INSERT INTO geography.city_translation (city_id, language_code, name)
SELECT ci.id, t.language_code, t.name
FROM (VALUES
    ('Phi Phi Islands', 'ru', 'Острова Пхи-Пхи'),
    ('Phi Phi Islands', 'en', 'Phi Phi Islands'),
    ('Phi Phi Islands', 'kk', 'Острова Пхи-Пхи'),
    ('Koh Lanta', 'ru', 'Ко Ланта'),
    ('Koh Lanta', 'en', 'Koh Lanta'),
    ('Koh Lanta', 'kk', 'Ко Ланта'),
    ('Koh Chang', 'ru', 'Ко Чанг'),
    ('Koh Chang', 'en', 'Koh Chang'),
    ('Koh Chang', 'kk', 'Ко Чанг'),
    ('Railay Beach', 'ru', 'Пляж Рейли'),
    ('Railay Beach', 'en', 'Railay Beach'),
    ('Railay Beach', 'kk', 'Пляж Рейли'),
    ('Khao Sok', 'ru', 'Кхао Сок'),
    ('Khao Sok', 'en', 'Khao Sok'),
    ('Khao Sok', 'kk', 'Кхао Сок'),
    ('Sukhothai', 'ru', 'Сукхотай'),
    ('Sukhothai', 'en', 'Sukhothai'),
    ('Sukhothai', 'kk', 'Сукхотай'),
    ('Koh Lipe', 'ru', 'Ко Липе'),
    ('Koh Lipe', 'en', 'Koh Lipe'),
    ('Koh Lipe', 'kk', 'Ко Липе'),
    ('Koh Samet', 'ru', 'Ко Самет'),
    ('Koh Samet', 'en', 'Koh Samet'),
    ('Koh Samet', 'kk', 'Ко Самет'),
    ('Phang Nga Bay', 'ru', 'Залив Пхангнга'),
    ('Phang Nga Bay', 'en', 'Phang Nga Bay'),
    ('Phang Nga Bay', 'kk', 'Залив Пхангнга'),
    ('Doi Inthanon', 'ru', 'Дой-Интанон'),
    ('Doi Inthanon', 'en', 'Doi Inthanon'),
    ('Doi Inthanon', 'kk', 'Дой-Интанон'),
    ('Mae Hong Son', 'ru', 'Мэхонгсон'),
    ('Mae Hong Son', 'en', 'Mae Hong Son'),
    ('Mae Hong Son', 'kk', 'Мэхонгсон'),
    ('Khao Yai', 'ru', 'Кхао Яй'),
    ('Khao Yai', 'en', 'Khao Yai'),
    ('Khao Yai', 'kk', 'Кхао Яй'),
    ('Koh Kood', 'ru', 'Ко Кут'),
    ('Koh Kood', 'en', 'Koh Kood'),
    ('Koh Kood', 'kk', 'Ко Кут')
) AS t(original_name, language_code, name)
JOIN geography.country c ON c.iso_code = 'TH'
JOIN geography.city ci ON ci.country_id = c.id AND ci.original_name = t.original_name;

-- US
INSERT INTO geography.city (country_id, original_name, city_type, latitude, longitude, timezone)
SELECT c.id, v.original_name, v.city_type, v.latitude, v.longitude, v.timezone
FROM (VALUES
    ('Grand Canyon', 'SETTLEMENT', 36.1069, -112.1129, 'America/Phoenix'),
    ('Yellowstone', 'SETTLEMENT', 44.4280, -110.5885, 'America/Denver'),
    ('Yosemite', 'SETTLEMENT', 37.8651, -119.5383, 'America/Los_Angeles'),
    ('Niagara Falls', 'SETTLEMENT', 43.0962, -79.0377, 'America/New_York'),
    ('Zion', 'SETTLEMENT', 37.2982, -113.0263, 'America/Denver'),
    ('Page', 'SETTLEMENT', 36.9147, -111.4558, 'America/Phoenix'),
    ('Monument Valley', 'SETTLEMENT', 36.9980, -110.0985, 'America/Denver'),
    ('Key West', 'SETTLEMENT', 24.5551, -81.7800, 'America/New_York'),
    ('Sedona', 'SETTLEMENT', 34.8697, -111.7610, 'America/Phoenix'),
    ('Napa Valley', 'SETTLEMENT', 38.5025, -122.2654, 'America/Los_Angeles'),
    ('Maui', 'SETTLEMENT', 20.7984, -156.3319, 'Pacific/Honolulu'),
    ('Glacier National Park', 'SETTLEMENT', 48.7596, -113.7870, 'America/Denver'),
    ('Moab', 'SETTLEMENT', 38.5733, -109.5498, 'America/Denver'),
    ('Big Sur', 'SETTLEMENT', 36.2704, -121.8081, 'America/Los_Angeles'),
    ('Savannah', 'SETTLEMENT', 32.0809, -81.0912, 'America/New_York'),
    ('Lake Tahoe', 'SETTLEMENT', 39.0968, -120.0324, 'America/Los_Angeles'),
    ('Everglades', 'SETTLEMENT', 25.2866, -80.8987, 'America/New_York'),
    ('Anchorage', 'SETTLEMENT', 61.2181, -149.9003, 'America/Anchorage'),
    ('Mount Rushmore', 'SETTLEMENT', 43.8791, -103.4591, 'America/Denver')
) AS v(original_name, city_type, latitude, longitude, timezone)
JOIN geography.country c ON c.iso_code = 'US';

INSERT INTO geography.city_translation (city_id, language_code, name)
SELECT ci.id, t.language_code, t.name
FROM (VALUES
    ('Grand Canyon', 'ru', 'Гранд-Каньон'),
    ('Grand Canyon', 'en', 'Grand Canyon'),
    ('Grand Canyon', 'kk', 'Гранд-Каньон'),
    ('Yellowstone', 'ru', 'Йеллоустон'),
    ('Yellowstone', 'en', 'Yellowstone'),
    ('Yellowstone', 'kk', 'Йеллоустон'),
    ('Yosemite', 'ru', 'Йосемити'),
    ('Yosemite', 'en', 'Yosemite'),
    ('Yosemite', 'kk', 'Йосемити'),
    ('Niagara Falls', 'ru', 'Ниагарский водопад'),
    ('Niagara Falls', 'en', 'Niagara Falls'),
    ('Niagara Falls', 'kk', 'Ниагарский водопад'),
    ('Zion', 'ru', 'Зайон'),
    ('Zion', 'en', 'Zion'),
    ('Zion', 'kk', 'Зайон'),
    ('Page', 'ru', 'Пейдж (Антилоп-Каньон)'),
    ('Page', 'en', 'Page'),
    ('Page', 'kk', 'Пейдж (Антилоп-Каньон)'),
    ('Monument Valley', 'ru', 'Долина монументов'),
    ('Monument Valley', 'en', 'Monument Valley'),
    ('Monument Valley', 'kk', 'Долина монументов'),
    ('Key West', 'ru', 'Ки-Уэст'),
    ('Key West', 'en', 'Key West'),
    ('Key West', 'kk', 'Ки-Уэст'),
    ('Sedona', 'ru', 'Седона'),
    ('Sedona', 'en', 'Sedona'),
    ('Sedona', 'kk', 'Седона'),
    ('Napa Valley', 'ru', 'Долина Напа'),
    ('Napa Valley', 'en', 'Napa Valley'),
    ('Napa Valley', 'kk', 'Долина Напа'),
    ('Maui', 'ru', 'Мауи'),
    ('Maui', 'en', 'Maui'),
    ('Maui', 'kk', 'Мауи'),
    ('Glacier National Park', 'ru', 'Национальный парк Глейшер'),
    ('Glacier National Park', 'en', 'Glacier National Park'),
    ('Glacier National Park', 'kk', 'Национальный парк Глейшер'),
    ('Moab', 'ru', 'Моаб (Арчес)'),
    ('Moab', 'en', 'Moab'),
    ('Moab', 'kk', 'Моаб (Арчес)'),
    ('Big Sur', 'ru', 'Биг-Сур'),
    ('Big Sur', 'en', 'Big Sur'),
    ('Big Sur', 'kk', 'Биг-Сур'),
    ('Savannah', 'ru', 'Саванна'),
    ('Savannah', 'en', 'Savannah'),
    ('Savannah', 'kk', 'Саванна'),
    ('Lake Tahoe', 'ru', 'Озеро Тахо'),
    ('Lake Tahoe', 'en', 'Lake Tahoe'),
    ('Lake Tahoe', 'kk', 'Озеро Тахо'),
    ('Everglades', 'ru', 'Эверглейдс'),
    ('Everglades', 'en', 'Everglades'),
    ('Everglades', 'kk', 'Эверглейдс'),
    ('Anchorage', 'ru', 'Анкоридж'),
    ('Anchorage', 'en', 'Anchorage'),
    ('Anchorage', 'kk', 'Анкоридж'),
    ('Mount Rushmore', 'ru', 'Гора Рашмор'),
    ('Mount Rushmore', 'en', 'Mount Rushmore'),
    ('Mount Rushmore', 'kk', 'Гора Рашмор')
) AS t(original_name, language_code, name)
JOIN geography.country c ON c.iso_code = 'US'
JOIN geography.city ci ON ci.country_id = c.id AND ci.original_name = t.original_name;

-- FR
INSERT INTO geography.city (country_id, original_name, city_type, latitude, longitude, timezone)
SELECT c.id, v.original_name, v.city_type, v.latitude, v.longitude, v.timezone
FROM (VALUES
    ('Mont-Saint-Michel', 'SETTLEMENT', 48.6361, -1.5115, 'Europe/Paris'),
    ('Amboise', 'SETTLEMENT', 47.4130, 0.9840, 'Europe/Paris'),
    ('Carcassonne', 'SETTLEMENT', 43.2130, 2.3491, 'Europe/Paris'),
    ('Colmar', 'SETTLEMENT', 48.0794, 7.3585, 'Europe/Paris'),
    ('Annecy', 'SETTLEMENT', 45.8992, 6.1294, 'Europe/Paris'),
    ('Étretat', 'SETTLEMENT', 49.7070, 0.2058, 'Europe/Paris'),
    ('Biarritz', 'SETTLEMENT', 43.4832, -1.5586, 'Europe/Paris'),
    ('Gordes', 'SETTLEMENT', 43.9117, 5.2006, 'Europe/Paris'),
    ('Lourdes', 'SETTLEMENT', 43.0933, -0.0467, 'Europe/Paris'),
    ('Courchevel', 'SETTLEMENT', 45.4147, 6.6342, 'Europe/Paris'),
    ('Bayeux', 'SETTLEMENT', 49.2764, -0.7024, 'Europe/Paris'),
    ('Reims', 'SETTLEMENT', 49.2583, 4.0317, 'Europe/Paris'),
    ('Moustiers-Sainte-Marie', 'SETTLEMENT', 43.8467, 6.2217, 'Europe/Paris')
) AS v(original_name, city_type, latitude, longitude, timezone)
JOIN geography.country c ON c.iso_code = 'FR';

INSERT INTO geography.city_translation (city_id, language_code, name)
SELECT ci.id, t.language_code, t.name
FROM (VALUES
    ('Mont-Saint-Michel', 'ru', 'Мон-Сен-Мишель'),
    ('Mont-Saint-Michel', 'en', 'Mont-Saint-Michel'),
    ('Mont-Saint-Michel', 'kk', 'Мон-Сен-Мишель'),
    ('Amboise', 'ru', 'Амбуаз (долина Луары)'),
    ('Amboise', 'en', 'Amboise'),
    ('Amboise', 'kk', 'Амбуаз (долина Луары)'),
    ('Carcassonne', 'ru', 'Каркассон'),
    ('Carcassonne', 'en', 'Carcassonne'),
    ('Carcassonne', 'kk', 'Каркассон'),
    ('Colmar', 'ru', 'Кольмар'),
    ('Colmar', 'en', 'Colmar'),
    ('Colmar', 'kk', 'Кольмар'),
    ('Annecy', 'ru', 'Анси'),
    ('Annecy', 'en', 'Annecy'),
    ('Annecy', 'kk', 'Анси'),
    ('Étretat', 'ru', 'Этрета'),
    ('Étretat', 'en', 'Étretat'),
    ('Étretat', 'kk', 'Этрета'),
    ('Biarritz', 'ru', 'Биарриц'),
    ('Biarritz', 'en', 'Biarritz'),
    ('Biarritz', 'kk', 'Биарриц'),
    ('Gordes', 'ru', 'Горд'),
    ('Gordes', 'en', 'Gordes'),
    ('Gordes', 'kk', 'Горд'),
    ('Lourdes', 'ru', 'Лурд'),
    ('Lourdes', 'en', 'Lourdes'),
    ('Lourdes', 'kk', 'Лурд'),
    ('Courchevel', 'ru', 'Куршевель'),
    ('Courchevel', 'en', 'Courchevel'),
    ('Courchevel', 'kk', 'Куршевель'),
    ('Bayeux', 'ru', 'Байё'),
    ('Bayeux', 'en', 'Bayeux'),
    ('Bayeux', 'kk', 'Байё'),
    ('Reims', 'ru', 'Реймс'),
    ('Reims', 'en', 'Reims'),
    ('Reims', 'kk', 'Реймс'),
    ('Moustiers-Sainte-Marie', 'ru', 'Мутье-Сент-Мари'),
    ('Moustiers-Sainte-Marie', 'en', 'Moustiers-Sainte-Marie'),
    ('Moustiers-Sainte-Marie', 'kk', 'Мутье-Сент-Мари')
) AS t(original_name, language_code, name)
JOIN geography.country c ON c.iso_code = 'FR'
JOIN geography.city ci ON ci.country_id = c.id AND ci.original_name = t.original_name;

-- IT
INSERT INTO geography.city (country_id, original_name, city_type, latitude, longitude, timezone)
SELECT c.id, v.original_name, v.city_type, v.latitude, v.longitude, v.timezone
FROM (VALUES
    ('Cinque Terre', 'SETTLEMENT', 44.1270, 9.7106, 'Europe/Rome'),
    ('Amalfi', 'SETTLEMENT', 40.6340, 14.6027, 'Europe/Rome'),
    ('Positano', 'SETTLEMENT', 40.6280, 14.4850, 'Europe/Rome'),
    ('Capri', 'SETTLEMENT', 40.5532, 14.2222, 'Europe/Rome'),
    ('Cortina d''Ampezzo', 'SETTLEMENT', 46.5369, 12.1357, 'Europe/Rome'),
    ('Sirmione', 'SETTLEMENT', 45.4912, 10.6076, 'Europe/Rome'),
    ('Matera', 'SETTLEMENT', 40.6663, 16.6043, 'Europe/Rome'),
    ('Pompeii', 'SETTLEMENT', 40.7462, 14.4989, 'Europe/Rome'),
    ('Taormina', 'SETTLEMENT', 37.8516, 15.2853, 'Europe/Rome'),
    ('San Gimignano', 'SETTLEMENT', 43.4677, 11.0433, 'Europe/Rome'),
    ('Bellagio', 'SETTLEMENT', 45.9856, 9.2610, 'Europe/Rome'),
    ('Alberobello', 'SETTLEMENT', 40.7840, 17.2368, 'Europe/Rome'),
    ('Tropea', 'SETTLEMENT', 38.6764, 15.8977, 'Europe/Rome'),
    ('Polignano a Mare', 'SETTLEMENT', 40.9965, 17.2190, 'Europe/Rome'),
    ('Orvieto', 'SETTLEMENT', 42.7185, 12.1107, 'Europe/Rome'),
    ('Assisi', 'SETTLEMENT', 43.0707, 12.6196, 'Europe/Rome'),
    ('Lecce', 'SETTLEMENT', 40.3516, 18.1718, 'Europe/Rome')
) AS v(original_name, city_type, latitude, longitude, timezone)
JOIN geography.country c ON c.iso_code = 'IT';

INSERT INTO geography.city_translation (city_id, language_code, name)
SELECT ci.id, t.language_code, t.name
FROM (VALUES
    ('Cinque Terre', 'ru', 'Чинкве-Терре'),
    ('Cinque Terre', 'en', 'Cinque Terre'),
    ('Cinque Terre', 'kk', 'Чинкве-Терре'),
    ('Amalfi', 'ru', 'Амальфи'),
    ('Amalfi', 'en', 'Amalfi'),
    ('Amalfi', 'kk', 'Амальфи'),
    ('Positano', 'ru', 'Позитано'),
    ('Positano', 'en', 'Positano'),
    ('Positano', 'kk', 'Позитано'),
    ('Capri', 'ru', 'Капри'),
    ('Capri', 'en', 'Capri'),
    ('Capri', 'kk', 'Капри'),
    ('Cortina d''Ampezzo', 'ru', 'Кортина-д''Ампеццо'),
    ('Cortina d''Ampezzo', 'en', 'Cortina d''Ampezzo'),
    ('Cortina d''Ampezzo', 'kk', 'Кортина-д''Ампеццо'),
    ('Sirmione', 'ru', 'Сирмионе'),
    ('Sirmione', 'en', 'Sirmione'),
    ('Sirmione', 'kk', 'Сирмионе'),
    ('Matera', 'ru', 'Матера'),
    ('Matera', 'en', 'Matera'),
    ('Matera', 'kk', 'Матера'),
    ('Pompeii', 'ru', 'Помпеи'),
    ('Pompeii', 'en', 'Pompeii'),
    ('Pompeii', 'kk', 'Помпеи'),
    ('Taormina', 'ru', 'Таормина'),
    ('Taormina', 'en', 'Taormina'),
    ('Taormina', 'kk', 'Таормина'),
    ('San Gimignano', 'ru', 'Сан-Джиминьяно'),
    ('San Gimignano', 'en', 'San Gimignano'),
    ('San Gimignano', 'kk', 'Сан-Джиминьяно'),
    ('Bellagio', 'ru', 'Белладжо'),
    ('Bellagio', 'en', 'Bellagio'),
    ('Bellagio', 'kk', 'Белладжо'),
    ('Alberobello', 'ru', 'Альберобелло'),
    ('Alberobello', 'en', 'Alberobello'),
    ('Alberobello', 'kk', 'Альберобелло'),
    ('Tropea', 'ru', 'Тропеа'),
    ('Tropea', 'en', 'Tropea'),
    ('Tropea', 'kk', 'Тропеа'),
    ('Polignano a Mare', 'ru', 'Полиньяно-а-Маре'),
    ('Polignano a Mare', 'en', 'Polignano a Mare'),
    ('Polignano a Mare', 'kk', 'Полиньяно-а-Маре'),
    ('Orvieto', 'ru', 'Орвието'),
    ('Orvieto', 'en', 'Orvieto'),
    ('Orvieto', 'kk', 'Орвието'),
    ('Assisi', 'ru', 'Ассизи'),
    ('Assisi', 'en', 'Assisi'),
    ('Assisi', 'kk', 'Ассизи'),
    ('Lecce', 'ru', 'Лечче'),
    ('Lecce', 'en', 'Lecce'),
    ('Lecce', 'kk', 'Лечче')
) AS t(original_name, language_code, name)
JOIN geography.country c ON c.iso_code = 'IT'
JOIN geography.city ci ON ci.country_id = c.id AND ci.original_name = t.original_name;

-- GB
INSERT INTO geography.city (country_id, original_name, city_type, latitude, longitude, timezone)
SELECT c.id, v.original_name, v.city_type, v.latitude, v.longitude, v.timezone
FROM (VALUES
    ('Stonehenge', 'SETTLEMENT', 51.1789, -1.8262, 'Europe/London'),
    ('Windermere', 'SETTLEMENT', 54.3800, -2.9070, 'Europe/London'),
    ('Inverness', 'SETTLEMENT', 57.4778, -4.2247, 'Europe/London'),
    ('Portree', 'SETTLEMENT', 57.4130, -6.1950, 'Europe/London'),
    ('Bourton-on-the-Water', 'SETTLEMENT', 51.8860, -1.7580, 'Europe/London'),
    ('Llanberis', 'SETTLEMENT', 53.1170, -4.1370, 'Europe/London'),
    ('Giant''s Causeway', 'SETTLEMENT', 55.2408, -6.5116, 'Europe/London'),
    ('Stratford-upon-Avon', 'SETTLEMENT', 52.1917, -1.7083, 'Europe/London'),
    ('Dover', 'SETTLEMENT', 51.1279, 1.3134, 'Europe/London'),
    ('St Ives', 'SETTLEMENT', 50.2111, -5.4800, 'Europe/London'),
    ('Windsor', 'SETTLEMENT', 51.4816, -0.6044, 'Europe/London'),
    ('Durdle Door', 'SETTLEMENT', 50.6213, -2.2767, 'Europe/London'),
    ('Glencoe', 'SETTLEMENT', 56.6800, -5.1000, 'Europe/London')
) AS v(original_name, city_type, latitude, longitude, timezone)
JOIN geography.country c ON c.iso_code = 'GB';

INSERT INTO geography.city_translation (city_id, language_code, name)
SELECT ci.id, t.language_code, t.name
FROM (VALUES
    ('Stonehenge', 'ru', 'Стоунхендж'),
    ('Stonehenge', 'en', 'Stonehenge'),
    ('Stonehenge', 'kk', 'Стоунхендж'),
    ('Windermere', 'ru', 'Уиндермир (Озёрный край)'),
    ('Windermere', 'en', 'Windermere'),
    ('Windermere', 'kk', 'Уиндермир (Озёрный край)'),
    ('Inverness', 'ru', 'Инвернесс (Лох-Несс)'),
    ('Inverness', 'en', 'Inverness'),
    ('Inverness', 'kk', 'Инвернесс (Лох-Несс)'),
    ('Portree', 'ru', 'Портри (остров Скай)'),
    ('Portree', 'en', 'Portree'),
    ('Portree', 'kk', 'Портри (остров Скай)'),
    ('Bourton-on-the-Water', 'ru', 'Бортон-он-зе-Уотер (Котсуолдс)'),
    ('Bourton-on-the-Water', 'en', 'Bourton-on-the-Water'),
    ('Bourton-on-the-Water', 'kk', 'Бортон-он-зе-Уотер (Котсуолдс)'),
    ('Llanberis', 'ru', 'Лланберис (Сноудония)'),
    ('Llanberis', 'en', 'Llanberis'),
    ('Llanberis', 'kk', 'Лланберис (Сноудония)'),
    ('Giant''s Causeway', 'ru', 'Дорога гигантов'),
    ('Giant''s Causeway', 'en', 'Giant''s Causeway'),
    ('Giant''s Causeway', 'kk', 'Дорога гигантов'),
    ('Stratford-upon-Avon', 'ru', 'Стратфорд-на-Эйвоне'),
    ('Stratford-upon-Avon', 'en', 'Stratford-upon-Avon'),
    ('Stratford-upon-Avon', 'kk', 'Стратфорд-на-Эйвоне'),
    ('Dover', 'ru', 'Дувр'),
    ('Dover', 'en', 'Dover'),
    ('Dover', 'kk', 'Дувр'),
    ('St Ives', 'ru', 'Сент-Айвс'),
    ('St Ives', 'en', 'St Ives'),
    ('St Ives', 'kk', 'Сент-Айвс'),
    ('Windsor', 'ru', 'Виндзор'),
    ('Windsor', 'en', 'Windsor'),
    ('Windsor', 'kk', 'Виндзор'),
    ('Durdle Door', 'ru', 'Дарделл-Дор'),
    ('Durdle Door', 'en', 'Durdle Door'),
    ('Durdle Door', 'kk', 'Дарделл-Дор'),
    ('Glencoe', 'ru', 'Гленко'),
    ('Glencoe', 'en', 'Glencoe'),
    ('Glencoe', 'kk', 'Гленко')
) AS t(original_name, language_code, name)
JOIN geography.country c ON c.iso_code = 'GB'
JOIN geography.city ci ON ci.country_id = c.id AND ci.original_name = t.original_name;

-- DE
INSERT INTO geography.city (country_id, original_name, city_type, latitude, longitude, timezone)
SELECT c.id, v.original_name, v.city_type, v.latitude, v.longitude, v.timezone
FROM (VALUES
    ('Füssen', 'SETTLEMENT', 47.5700, 10.7000, 'Europe/Berlin'),
    ('Rothenburg ob der Tauber', 'SETTLEMENT', 49.3772, 10.1790, 'Europe/Berlin'),
    ('Triberg', 'SETTLEMENT', 48.1300, 8.2330, 'Europe/Berlin'),
    ('Rüdesheim am Rhein', 'SETTLEMENT', 49.9810, 7.9230, 'Europe/Berlin'),
    ('Bamberg', 'SETTLEMENT', 49.8988, 10.9028, 'Europe/Berlin'),
    ('Lübeck', 'SETTLEMENT', 53.8655, 10.6866, 'Europe/Berlin'),
    ('Binz', 'SETTLEMENT', 54.4010, 13.6030, 'Europe/Berlin'),
    ('Quedlinburg', 'SETTLEMENT', 51.7900, 11.1500, 'Europe/Berlin'),
    ('Berchtesgaden', 'SETTLEMENT', 47.6300, 13.0000, 'Europe/Berlin'),
    ('Trier', 'SETTLEMENT', 49.7499, 6.6371, 'Europe/Berlin'),
    ('Weimar', 'SETTLEMENT', 50.9795, 11.3235, 'Europe/Berlin'),
    ('Baden-Baden', 'SETTLEMENT', 48.7606, 8.2398, 'Europe/Berlin'),
    ('Potsdam', 'SETTLEMENT', 52.3906, 13.0645, 'Europe/Berlin'),
    ('Cochem', 'SETTLEMENT', 50.1470, 7.1650, 'Europe/Berlin')
) AS v(original_name, city_type, latitude, longitude, timezone)
JOIN geography.country c ON c.iso_code = 'DE';

INSERT INTO geography.city_translation (city_id, language_code, name)
SELECT ci.id, t.language_code, t.name
FROM (VALUES
    ('Füssen', 'ru', 'Фюссен (Нойшванштайн)'),
    ('Füssen', 'en', 'Füssen'),
    ('Füssen', 'kk', 'Фюссен (Нойшванштайн)'),
    ('Rothenburg ob der Tauber', 'ru', 'Ротенбург-об-дер-Таубер'),
    ('Rothenburg ob der Tauber', 'en', 'Rothenburg ob der Tauber'),
    ('Rothenburg ob der Tauber', 'kk', 'Ротенбург-об-дер-Таубер'),
    ('Triberg', 'ru', 'Триберг (Шварцвальд)'),
    ('Triberg', 'en', 'Triberg'),
    ('Triberg', 'kk', 'Триберг (Шварцвальд)'),
    ('Rüdesheim am Rhein', 'ru', 'Рюдесхайм-на-Рейне'),
    ('Rüdesheim am Rhein', 'en', 'Rüdesheim am Rhein'),
    ('Rüdesheim am Rhein', 'kk', 'Рюдесхайм-на-Рейне'),
    ('Bamberg', 'ru', 'Бамберг'),
    ('Bamberg', 'en', 'Bamberg'),
    ('Bamberg', 'kk', 'Бамберг'),
    ('Lübeck', 'ru', 'Любек'),
    ('Lübeck', 'en', 'Lübeck'),
    ('Lübeck', 'kk', 'Любек'),
    ('Binz', 'ru', 'Бинц (остров Рюген)'),
    ('Binz', 'en', 'Binz'),
    ('Binz', 'kk', 'Бинц (остров Рюген)'),
    ('Quedlinburg', 'ru', 'Кведлинбург'),
    ('Quedlinburg', 'en', 'Quedlinburg'),
    ('Quedlinburg', 'kk', 'Кведлинбург'),
    ('Berchtesgaden', 'ru', 'Берхтесгаден'),
    ('Berchtesgaden', 'en', 'Berchtesgaden'),
    ('Berchtesgaden', 'kk', 'Берхтесгаден'),
    ('Trier', 'ru', 'Трир'),
    ('Trier', 'en', 'Trier'),
    ('Trier', 'kk', 'Трир'),
    ('Weimar', 'ru', 'Веймар'),
    ('Weimar', 'en', 'Weimar'),
    ('Weimar', 'kk', 'Веймар'),
    ('Baden-Baden', 'ru', 'Баден-Баден'),
    ('Baden-Baden', 'en', 'Baden-Baden'),
    ('Baden-Baden', 'kk', 'Баден-Баден'),
    ('Potsdam', 'ru', 'Потсдам'),
    ('Potsdam', 'en', 'Potsdam'),
    ('Potsdam', 'kk', 'Потсдам'),
    ('Cochem', 'ru', 'Кохем'),
    ('Cochem', 'en', 'Cochem'),
    ('Cochem', 'kk', 'Кохем')
) AS t(original_name, language_code, name)
JOIN geography.country c ON c.iso_code = 'DE'
JOIN geography.city ci ON ci.country_id = c.id AND ci.original_name = t.original_name;

-- AT
INSERT INTO geography.city (country_id, original_name, city_type, latitude, longitude, timezone)
SELECT c.id, v.original_name, v.city_type, v.latitude, v.longitude, v.timezone
FROM (VALUES
    ('Bad Ischl', 'SETTLEMENT', 47.7117, 13.6200, 'Europe/Vienna'),
    ('Melk', 'SETTLEMENT', 48.2282, 15.3300, 'Europe/Vienna'),
    ('Dürnstein', 'SETTLEMENT', 48.3950, 15.5200, 'Europe/Vienna'),
    ('Lech am Arlberg', 'SETTLEMENT', 47.2090, 10.1410, 'Europe/Vienna'),
    ('St. Anton am Arlberg', 'SETTLEMENT', 47.1290, 10.2640, 'Europe/Vienna'),
    ('Schladming', 'SETTLEMENT', 47.3930, 13.6890, 'Europe/Vienna'),
    ('Mayrhofen', 'SETTLEMENT', 47.1620, 11.8590, 'Europe/Vienna'),
    ('Ischgl', 'SETTLEMENT', 46.9690, 10.2970, 'Europe/Vienna'),
    ('Kaprun', 'SETTLEMENT', 47.2700, 12.7570, 'Europe/Vienna'),
    ('Velden am Wörthersee', 'SETTLEMENT', 46.6140, 14.0400, 'Europe/Vienna')
) AS v(original_name, city_type, latitude, longitude, timezone)
JOIN geography.country c ON c.iso_code = 'AT';

INSERT INTO geography.city_translation (city_id, language_code, name)
SELECT ci.id, t.language_code, t.name
FROM (VALUES
    ('Bad Ischl', 'ru', 'Бад-Ишль'),
    ('Bad Ischl', 'en', 'Bad Ischl'),
    ('Bad Ischl', 'kk', 'Бад-Ишль'),
    ('Melk', 'ru', 'Мельк'),
    ('Melk', 'en', 'Melk'),
    ('Melk', 'kk', 'Мельк'),
    ('Dürnstein', 'ru', 'Дюрнштайн (Вахау)'),
    ('Dürnstein', 'en', 'Dürnstein'),
    ('Dürnstein', 'kk', 'Дюрнштайн (Вахау)'),
    ('Lech am Arlberg', 'ru', 'Лех'),
    ('Lech am Arlberg', 'en', 'Lech am Arlberg'),
    ('Lech am Arlberg', 'kk', 'Лех'),
    ('St. Anton am Arlberg', 'ru', 'Санкт-Антон'),
    ('St. Anton am Arlberg', 'en', 'St. Anton am Arlberg'),
    ('St. Anton am Arlberg', 'kk', 'Санкт-Антон'),
    ('Schladming', 'ru', 'Шладминг'),
    ('Schladming', 'en', 'Schladming'),
    ('Schladming', 'kk', 'Шладминг'),
    ('Mayrhofen', 'ru', 'Майрхофен'),
    ('Mayrhofen', 'en', 'Mayrhofen'),
    ('Mayrhofen', 'kk', 'Майрхофен'),
    ('Ischgl', 'ru', 'Ишгль'),
    ('Ischgl', 'en', 'Ischgl'),
    ('Ischgl', 'kk', 'Ишгль'),
    ('Kaprun', 'ru', 'Капрун'),
    ('Kaprun', 'en', 'Kaprun'),
    ('Kaprun', 'kk', 'Капрун'),
    ('Velden am Wörthersee', 'ru', 'Фельден-ам-Вёртерзее'),
    ('Velden am Wörthersee', 'en', 'Velden am Wörthersee'),
    ('Velden am Wörthersee', 'kk', 'Фельден-ам-Вёртерзее')
) AS t(original_name, language_code, name)
JOIN geography.country c ON c.iso_code = 'AT'
JOIN geography.city ci ON ci.country_id = c.id AND ci.original_name = t.original_name;

-- SE
INSERT INTO geography.city (country_id, original_name, city_type, latitude, longitude, timezone)
SELECT c.id, v.original_name, v.city_type, v.latitude, v.longitude, v.timezone
FROM (VALUES
    ('Abisko', 'SETTLEMENT', 68.3500, 18.8300, 'Europe/Stockholm'),
    ('Åre', 'SETTLEMENT', 63.3990, 13.0810, 'Europe/Stockholm'),
    ('Gamla Stan', 'SETTLEMENT', 59.3250, 18.0710, 'Europe/Stockholm'),
    ('Jukkasjärvi', 'SETTLEMENT', 67.8500, 20.6000, 'Europe/Stockholm'),
    ('Borgholm', 'SETTLEMENT', 56.8780, 16.6560, 'Europe/Stockholm'),
    ('Smögen', 'SETTLEMENT', 58.3560, 11.2200, 'Europe/Stockholm'),
    ('Ystad', 'SETTLEMENT', 55.4296, 13.8200, 'Europe/Stockholm'),
    ('Falun', 'SETTLEMENT', 60.6070, 15.6260, 'Europe/Stockholm'),
    ('Sigtuna', 'SETTLEMENT', 59.6170, 17.7230, 'Europe/Stockholm')
) AS v(original_name, city_type, latitude, longitude, timezone)
JOIN geography.country c ON c.iso_code = 'SE';

INSERT INTO geography.city_translation (city_id, language_code, name)
SELECT ci.id, t.language_code, t.name
FROM (VALUES
    ('Abisko', 'ru', 'Абиско'),
    ('Abisko', 'en', 'Abisko'),
    ('Abisko', 'kk', 'Абиско'),
    ('Åre', 'ru', 'Оре'),
    ('Åre', 'en', 'Åre'),
    ('Åre', 'kk', 'Оре'),
    ('Gamla Stan', 'ru', 'Гамла-Стан'),
    ('Gamla Stan', 'en', 'Gamla Stan'),
    ('Gamla Stan', 'kk', 'Гамла-Стан'),
    ('Jukkasjärvi', 'ru', 'Юккасъярви (Ледяной отель)'),
    ('Jukkasjärvi', 'en', 'Jukkasjärvi'),
    ('Jukkasjärvi', 'kk', 'Юккасъярви (Ледяной отель)'),
    ('Borgholm', 'ru', 'Боргхольм (остров Эланд)'),
    ('Borgholm', 'en', 'Borgholm'),
    ('Borgholm', 'kk', 'Боргхольм (остров Эланд)'),
    ('Smögen', 'ru', 'Смёген'),
    ('Smögen', 'en', 'Smögen'),
    ('Smögen', 'kk', 'Смёген'),
    ('Ystad', 'ru', 'Истад'),
    ('Ystad', 'en', 'Ystad'),
    ('Ystad', 'kk', 'Истад'),
    ('Falun', 'ru', 'Фалун'),
    ('Falun', 'en', 'Falun'),
    ('Falun', 'kk', 'Фалун'),
    ('Sigtuna', 'ru', 'Сигтуна'),
    ('Sigtuna', 'en', 'Sigtuna'),
    ('Sigtuna', 'kk', 'Сигтуна')
) AS t(original_name, language_code, name)
JOIN geography.country c ON c.iso_code = 'SE'
JOIN geography.city ci ON ci.country_id = c.id AND ci.original_name = t.original_name;

-- CH
INSERT INTO geography.city (country_id, original_name, city_type, latitude, longitude, timezone)
SELECT c.id, v.original_name, v.city_type, v.latitude, v.longitude, v.timezone
FROM (VALUES
    ('Jungfraujoch', 'SETTLEMENT', 46.5472, 7.9853, 'Europe/Zurich'),
    ('Lauterbrunnen', 'SETTLEMENT', 46.5933, 7.9091, 'Europe/Zurich'),
    ('Verbier', 'SETTLEMENT', 46.0967, 7.2286, 'Europe/Zurich'),
    ('Davos', 'SETTLEMENT', 46.8027, 9.8360, 'Europe/Zurich'),
    ('Gruyères', 'SETTLEMENT', 46.5840, 7.0820, 'Europe/Zurich'),
    ('Appenzell', 'SETTLEMENT', 47.3310, 9.4090, 'Europe/Zurich'),
    ('Bellinzona', 'SETTLEMENT', 46.1946, 9.0235, 'Europe/Zurich'),
    ('Engelberg', 'SETTLEMENT', 46.8190, 8.4060, 'Europe/Zurich'),
    ('Wengen', 'SETTLEMENT', 46.6080, 7.9220, 'Europe/Zurich'),
    ('Ascona', 'SETTLEMENT', 46.1560, 8.7710, 'Europe/Zurich'),
    ('Chur', 'SETTLEMENT', 46.8499, 9.5329, 'Europe/Zurich'),
    ('Locarno', 'SETTLEMENT', 46.1700, 8.7950, 'Europe/Zurich'),
    ('Mürren', 'SETTLEMENT', 46.5590, 7.8920, 'Europe/Zurich')
) AS v(original_name, city_type, latitude, longitude, timezone)
JOIN geography.country c ON c.iso_code = 'CH';

INSERT INTO geography.city_translation (city_id, language_code, name)
SELECT ci.id, t.language_code, t.name
FROM (VALUES
    ('Jungfraujoch', 'ru', 'Юнгфрауйох'),
    ('Jungfraujoch', 'en', 'Jungfraujoch'),
    ('Jungfraujoch', 'kk', 'Юнгфрауйох'),
    ('Lauterbrunnen', 'ru', 'Лаутербруннен'),
    ('Lauterbrunnen', 'en', 'Lauterbrunnen'),
    ('Lauterbrunnen', 'kk', 'Лаутербруннен'),
    ('Verbier', 'ru', 'Вербье'),
    ('Verbier', 'en', 'Verbier'),
    ('Verbier', 'kk', 'Вербье'),
    ('Davos', 'ru', 'Давос'),
    ('Davos', 'en', 'Davos'),
    ('Davos', 'kk', 'Давос'),
    ('Gruyères', 'ru', 'Грюйер'),
    ('Gruyères', 'en', 'Gruyères'),
    ('Gruyères', 'kk', 'Грюйер'),
    ('Appenzell', 'ru', 'Аппенцелль'),
    ('Appenzell', 'en', 'Appenzell'),
    ('Appenzell', 'kk', 'Аппенцелль'),
    ('Bellinzona', 'ru', 'Беллинцона'),
    ('Bellinzona', 'en', 'Bellinzona'),
    ('Bellinzona', 'kk', 'Беллинцона'),
    ('Engelberg', 'ru', 'Энгельберг'),
    ('Engelberg', 'en', 'Engelberg'),
    ('Engelberg', 'kk', 'Энгельберг'),
    ('Wengen', 'ru', 'Венген'),
    ('Wengen', 'en', 'Wengen'),
    ('Wengen', 'kk', 'Венген'),
    ('Ascona', 'ru', 'Аскона'),
    ('Ascona', 'en', 'Ascona'),
    ('Ascona', 'kk', 'Аскона'),
    ('Chur', 'ru', 'Кур'),
    ('Chur', 'en', 'Chur'),
    ('Chur', 'kk', 'Кур'),
    ('Locarno', 'ru', 'Локарно'),
    ('Locarno', 'en', 'Locarno'),
    ('Locarno', 'kk', 'Локарно'),
    ('Mürren', 'ru', 'Мюррен'),
    ('Mürren', 'en', 'Mürren'),
    ('Mürren', 'kk', 'Мюррен')
) AS t(original_name, language_code, name)
JOIN geography.country c ON c.iso_code = 'CH'
JOIN geography.city ci ON ci.country_id = c.id AND ci.original_name = t.original_name;

-- ES
INSERT INTO geography.city (country_id, original_name, city_type, latitude, longitude, timezone)
SELECT c.id, v.original_name, v.city_type, v.latitude, v.longitude, v.timezone
FROM (VALUES
    ('Lloret de Mar', 'SETTLEMENT', 41.6990, 2.8450, 'Europe/Madrid'),
    ('Benidorm', 'SETTLEMENT', 38.5411, -0.1225, 'Europe/Madrid'),
    ('Ronda', 'SETTLEMENT', 36.7420, -5.1670, 'Europe/Madrid'),
    ('Santiago de Compostela', 'SETTLEMENT', 42.8782, -8.5448, 'Europe/Madrid'),
    ('Segovia', 'SETTLEMENT', 40.9429, -4.1088, 'Europe/Madrid'),
    ('Cuenca', 'SETTLEMENT', 40.0704, -2.1374, 'Europe/Madrid'),
    ('Pamplona', 'SETTLEMENT', 42.8125, -1.6458, 'Europe/Madrid'),
    ('Ciutadella', 'SETTLEMENT', 40.0010, 3.8390, 'Europe/Madrid'),
    ('Formentera', 'SETTLEMENT', 38.7050, 1.4500, 'Europe/Madrid'),
    ('Maspalomas', 'SETTLEMENT', 27.7600, -15.5860, 'Atlantic/Canary'),
    ('Arrecife', 'SETTLEMENT', 28.9630, -13.5477, 'Atlantic/Canary'),
    ('Sitges', 'SETTLEMENT', 41.2370, 1.8050, 'Europe/Madrid'),
    ('Nerja', 'SETTLEMENT', 36.7460, -3.8750, 'Europe/Madrid'),
    ('Sóller', 'SETTLEMENT', 39.7660, 2.7150, 'Europe/Madrid'),
    ('Cádiz', 'SETTLEMENT', 36.5271, -6.2886, 'Europe/Madrid'),
    ('Salamanca', 'SETTLEMENT', 40.9701, -5.6635, 'Europe/Madrid'),
    ('Covadonga', 'SETTLEMENT', 43.3080, -5.0570, 'Europe/Madrid')
) AS v(original_name, city_type, latitude, longitude, timezone)
JOIN geography.country c ON c.iso_code = 'ES';

INSERT INTO geography.city_translation (city_id, language_code, name)
SELECT ci.id, t.language_code, t.name
FROM (VALUES
    ('Lloret de Mar', 'ru', 'Льорет-де-Мар'),
    ('Lloret de Mar', 'en', 'Lloret de Mar'),
    ('Lloret de Mar', 'kk', 'Льорет-де-Мар'),
    ('Benidorm', 'ru', 'Бенидорм'),
    ('Benidorm', 'en', 'Benidorm'),
    ('Benidorm', 'kk', 'Бенидорм'),
    ('Ronda', 'ru', 'Ронда'),
    ('Ronda', 'en', 'Ronda'),
    ('Ronda', 'kk', 'Ронда'),
    ('Santiago de Compostela', 'ru', 'Сантьяго-де-Компостела'),
    ('Santiago de Compostela', 'en', 'Santiago de Compostela'),
    ('Santiago de Compostela', 'kk', 'Сантьяго-де-Компостела'),
    ('Segovia', 'ru', 'Сеговия'),
    ('Segovia', 'en', 'Segovia'),
    ('Segovia', 'kk', 'Сеговия'),
    ('Cuenca', 'ru', 'Куэнка'),
    ('Cuenca', 'en', 'Cuenca'),
    ('Cuenca', 'kk', 'Куэнка'),
    ('Pamplona', 'ru', 'Памплона'),
    ('Pamplona', 'en', 'Pamplona'),
    ('Pamplona', 'kk', 'Памплона'),
    ('Ciutadella', 'ru', 'Сьюдадела (Менорка)'),
    ('Ciutadella', 'en', 'Ciutadella'),
    ('Ciutadella', 'kk', 'Сьюдадела (Менорка)'),
    ('Formentera', 'ru', 'Форментера'),
    ('Formentera', 'en', 'Formentera'),
    ('Formentera', 'kk', 'Форментера'),
    ('Maspalomas', 'ru', 'Маспаломас'),
    ('Maspalomas', 'en', 'Maspalomas'),
    ('Maspalomas', 'kk', 'Маспаломас'),
    ('Arrecife', 'ru', 'Арресифе (Лансароте)'),
    ('Arrecife', 'en', 'Arrecife'),
    ('Arrecife', 'kk', 'Арресифе (Лансароте)'),
    ('Sitges', 'ru', 'Ситжес'),
    ('Sitges', 'en', 'Sitges'),
    ('Sitges', 'kk', 'Ситжес'),
    ('Nerja', 'ru', 'Нерха'),
    ('Nerja', 'en', 'Nerja'),
    ('Nerja', 'kk', 'Нерха'),
    ('Sóller', 'ru', 'Сольер (Майорка)'),
    ('Sóller', 'en', 'Sóller'),
    ('Sóller', 'kk', 'Сольер (Майорка)'),
    ('Cádiz', 'ru', 'Кадис'),
    ('Cádiz', 'en', 'Cádiz'),
    ('Cádiz', 'kk', 'Кадис'),
    ('Salamanca', 'ru', 'Саламанка'),
    ('Salamanca', 'en', 'Salamanca'),
    ('Salamanca', 'kk', 'Саламанка'),
    ('Covadonga', 'ru', 'Ковадонга'),
    ('Covadonga', 'en', 'Covadonga'),
    ('Covadonga', 'kk', 'Ковадонга')
) AS t(original_name, language_code, name)
JOIN geography.country c ON c.iso_code = 'ES'
JOIN geography.city ci ON ci.country_id = c.id AND ci.original_name = t.original_name;

-- PT
INSERT INTO geography.city (country_id, original_name, city_type, latitude, longitude, timezone)
SELECT c.id, v.original_name, v.city_type, v.latitude, v.longitude, v.timezone
FROM (VALUES
    ('Benagil', 'SETTLEMENT', 37.0870, -8.4250, 'Europe/Lisbon'),
    ('Óbidos', 'SETTLEMENT', 39.3600, -9.1570, 'Europe/Lisbon'),
    ('Nazaré', 'SETTLEMENT', 39.6010, -9.0710, 'Europe/Lisbon'),
    ('Guimarães', 'SETTLEMENT', 41.4444, -8.2962, 'Europe/Lisbon'),
    ('Pinhão', 'SETTLEMENT', 41.1900, -7.5500, 'Europe/Lisbon'),
    ('Tomar', 'SETTLEMENT', 39.6030, -8.4100, 'Europe/Lisbon'),
    ('Fátima', 'SETTLEMENT', 39.6200, -8.6400, 'Europe/Lisbon'),
    ('Peneda-Gerês', 'SETTLEMENT', 41.7200, -8.1500, 'Europe/Lisbon'),
    ('Porto Moniz', 'SETTLEMENT', 32.8680, -17.1650, 'Atlantic/Madeira'),
    ('Aveiro', 'SETTLEMENT', 40.6405, -8.6538, 'Europe/Lisbon'),
    ('Peniche', 'SETTLEMENT', 39.3558, -9.3811, 'Europe/Lisbon'),
    ('Sagres', 'SETTLEMENT', 37.0080, -8.9400, 'Europe/Lisbon'),
    ('Furnas', 'SETTLEMENT', 37.7690, -25.3180, 'Atlantic/Azores')
) AS v(original_name, city_type, latitude, longitude, timezone)
JOIN geography.country c ON c.iso_code = 'PT';

INSERT INTO geography.city_translation (city_id, language_code, name)
SELECT ci.id, t.language_code, t.name
FROM (VALUES
    ('Benagil', 'ru', 'Бенагил'),
    ('Benagil', 'en', 'Benagil'),
    ('Benagil', 'kk', 'Бенагил'),
    ('Óbidos', 'ru', 'Обидуш'),
    ('Óbidos', 'en', 'Óbidos'),
    ('Óbidos', 'kk', 'Обидуш'),
    ('Nazaré', 'ru', 'Назаре'),
    ('Nazaré', 'en', 'Nazaré'),
    ('Nazaré', 'kk', 'Назаре'),
    ('Guimarães', 'ru', 'Гимарайнш'),
    ('Guimarães', 'en', 'Guimarães'),
    ('Guimarães', 'kk', 'Гимарайнш'),
    ('Pinhão', 'ru', 'Пиньян (долина Дору)'),
    ('Pinhão', 'en', 'Pinhão'),
    ('Pinhão', 'kk', 'Пиньян (долина Дору)'),
    ('Tomar', 'ru', 'Томар'),
    ('Tomar', 'en', 'Tomar'),
    ('Tomar', 'kk', 'Томар'),
    ('Fátima', 'ru', 'Фатима'),
    ('Fátima', 'en', 'Fátima'),
    ('Fátima', 'kk', 'Фатима'),
    ('Peneda-Gerês', 'ru', 'Пенеда-Жереш'),
    ('Peneda-Gerês', 'en', 'Peneda-Gerês'),
    ('Peneda-Gerês', 'kk', 'Пенеда-Жереш'),
    ('Porto Moniz', 'ru', 'Порту-Мониш'),
    ('Porto Moniz', 'en', 'Porto Moniz'),
    ('Porto Moniz', 'kk', 'Порту-Мониш'),
    ('Aveiro', 'ru', 'Авейру'),
    ('Aveiro', 'en', 'Aveiro'),
    ('Aveiro', 'kk', 'Авейру'),
    ('Peniche', 'ru', 'Пенише'),
    ('Peniche', 'en', 'Peniche'),
    ('Peniche', 'kk', 'Пенише'),
    ('Sagres', 'ru', 'Сагреш'),
    ('Sagres', 'en', 'Sagres'),
    ('Sagres', 'kk', 'Сагреш'),
    ('Furnas', 'ru', 'Фурнаш (Азорские острова)'),
    ('Furnas', 'en', 'Furnas'),
    ('Furnas', 'kk', 'Фурнаш (Азорские острова)')
) AS t(original_name, language_code, name)
JOIN geography.country c ON c.iso_code = 'PT'
JOIN geography.city ci ON ci.country_id = c.id AND ci.original_name = t.original_name;

-- HU
INSERT INTO geography.city (country_id, original_name, city_type, latitude, longitude, timezone)
SELECT c.id, v.original_name, v.city_type, v.latitude, v.longitude, v.timezone
FROM (VALUES
    ('Tihany', 'SETTLEMENT', 46.9120, 17.8900, 'Europe/Budapest'),
    ('Tokaj', 'SETTLEMENT', 48.1180, 21.4090, 'Europe/Budapest'),
    ('Visegrád', 'SETTLEMENT', 47.7850, 18.9700, 'Europe/Budapest'),
    ('Esztergom', 'SETTLEMENT', 47.7928, 18.7400, 'Europe/Budapest'),
    ('Hollókő', 'SETTLEMENT', 47.9970, 19.5900, 'Europe/Budapest'),
    ('Sopron', 'SETTLEMENT', 47.6850, 16.5900, 'Europe/Budapest'),
    ('Veszprém', 'SETTLEMENT', 47.0930, 17.9120, 'Europe/Budapest'),
    ('Gyula', 'SETTLEMENT', 46.6500, 21.2800, 'Europe/Budapest'),
    ('Hortobágy', 'SETTLEMENT', 47.5870, 21.1500, 'Europe/Budapest'),
    ('Keszthely', 'SETTLEMENT', 46.7680, 17.2430, 'Europe/Budapest'),
    ('Balatonfüred', 'SETTLEMENT', 46.9590, 17.8890, 'Europe/Budapest')
) AS v(original_name, city_type, latitude, longitude, timezone)
JOIN geography.country c ON c.iso_code = 'HU';

INSERT INTO geography.city_translation (city_id, language_code, name)
SELECT ci.id, t.language_code, t.name
FROM (VALUES
    ('Tihany', 'ru', 'Тихань'),
    ('Tihany', 'en', 'Tihany'),
    ('Tihany', 'kk', 'Тихань'),
    ('Tokaj', 'ru', 'Токай'),
    ('Tokaj', 'en', 'Tokaj'),
    ('Tokaj', 'kk', 'Токай'),
    ('Visegrád', 'ru', 'Вишеград'),
    ('Visegrád', 'en', 'Visegrád'),
    ('Visegrád', 'kk', 'Вишеград'),
    ('Esztergom', 'ru', 'Эстергом'),
    ('Esztergom', 'en', 'Esztergom'),
    ('Esztergom', 'kk', 'Эстергом'),
    ('Hollókő', 'ru', 'Холлокё'),
    ('Hollókő', 'en', 'Hollókő'),
    ('Hollókő', 'kk', 'Холлокё'),
    ('Sopron', 'ru', 'Шопрон'),
    ('Sopron', 'en', 'Sopron'),
    ('Sopron', 'kk', 'Шопрон'),
    ('Veszprém', 'ru', 'Веспрем'),
    ('Veszprém', 'en', 'Veszprém'),
    ('Veszprém', 'kk', 'Веспрем'),
    ('Gyula', 'ru', 'Дьюла'),
    ('Gyula', 'en', 'Gyula'),
    ('Gyula', 'kk', 'Дьюла'),
    ('Hortobágy', 'ru', 'Хортобадь'),
    ('Hortobágy', 'en', 'Hortobágy'),
    ('Hortobágy', 'kk', 'Хортобадь'),
    ('Keszthely', 'ru', 'Кестхей'),
    ('Keszthely', 'en', 'Keszthely'),
    ('Keszthely', 'kk', 'Кестхей'),
    ('Balatonfüred', 'ru', 'Балатонфюред'),
    ('Balatonfüred', 'en', 'Balatonfüred'),
    ('Balatonfüred', 'kk', 'Балатонфюред')
) AS t(original_name, language_code, name)
JOIN geography.country c ON c.iso_code = 'HU'
JOIN geography.city ci ON ci.country_id = c.id AND ci.original_name = t.original_name;

-- PL
INSERT INTO geography.city (country_id, original_name, city_type, latitude, longitude, timezone)
SELECT c.id, v.original_name, v.city_type, v.latitude, v.longitude, v.timezone
FROM (VALUES
    ('Oświęcim', 'SETTLEMENT', 50.0344, 19.2098, 'Europe/Warsaw'),
    ('Wieliczka', 'SETTLEMENT', 49.9870, 20.0550, 'Europe/Warsaw'),
    ('Malbork', 'SETTLEMENT', 54.0356, 19.0283, 'Europe/Warsaw'),
    ('Białowieża', 'SETTLEMENT', 52.7000, 23.8670, 'Europe/Warsaw'),
    ('Karpacz', 'SETTLEMENT', 50.7760, 15.7500, 'Europe/Warsaw'),
    ('Kazimierz Dolny', 'SETTLEMENT', 51.3200, 21.9500, 'Europe/Warsaw'),
    ('Hel', 'SETTLEMENT', 54.6080, 18.8030, 'Europe/Warsaw'),
    ('Mikołajki', 'SETTLEMENT', 53.8000, 21.5700, 'Europe/Warsaw'),
    ('Zamość', 'SETTLEMENT', 50.7230, 23.2520, 'Europe/Warsaw'),
    ('Gdynia', 'SETTLEMENT', 54.5189, 18.5305, 'Europe/Warsaw'),
    ('Szklarska Poręba', 'SETTLEMENT', 50.8290, 15.5230, 'Europe/Warsaw'),
    ('Ustrzyki Dolne', 'SETTLEMENT', 49.4300, 22.5900, 'Europe/Warsaw'),
    ('Sandomierz', 'SETTLEMENT', 50.6820, 21.7490, 'Europe/Warsaw')
) AS v(original_name, city_type, latitude, longitude, timezone)
JOIN geography.country c ON c.iso_code = 'PL';

INSERT INTO geography.city_translation (city_id, language_code, name)
SELECT ci.id, t.language_code, t.name
FROM (VALUES
    ('Oświęcim', 'ru', 'Освенцим'),
    ('Oświęcim', 'en', 'Oświęcim'),
    ('Oświęcim', 'kk', 'Освенцим'),
    ('Wieliczka', 'ru', 'Величка'),
    ('Wieliczka', 'en', 'Wieliczka'),
    ('Wieliczka', 'kk', 'Величка'),
    ('Malbork', 'ru', 'Мальборк'),
    ('Malbork', 'en', 'Malbork'),
    ('Malbork', 'kk', 'Мальборк'),
    ('Białowieża', 'ru', 'Беловежа'),
    ('Białowieża', 'en', 'Białowieża'),
    ('Białowieża', 'kk', 'Беловежа'),
    ('Karpacz', 'ru', 'Карпач'),
    ('Karpacz', 'en', 'Karpacz'),
    ('Karpacz', 'kk', 'Карпач'),
    ('Kazimierz Dolny', 'ru', 'Казимеж-Дольный'),
    ('Kazimierz Dolny', 'en', 'Kazimierz Dolny'),
    ('Kazimierz Dolny', 'kk', 'Казимеж-Дольный'),
    ('Hel', 'ru', 'Хель'),
    ('Hel', 'en', 'Hel'),
    ('Hel', 'kk', 'Хель'),
    ('Mikołajki', 'ru', 'Миколайки (Мазуры)'),
    ('Mikołajki', 'en', 'Mikołajki'),
    ('Mikołajki', 'kk', 'Миколайки (Мазуры)'),
    ('Zamość', 'ru', 'Замосць'),
    ('Zamość', 'en', 'Zamość'),
    ('Zamość', 'kk', 'Замосць'),
    ('Gdynia', 'ru', 'Гдыня'),
    ('Gdynia', 'en', 'Gdynia'),
    ('Gdynia', 'kk', 'Гдыня'),
    ('Szklarska Poręba', 'ru', 'Шклярска-Поремба'),
    ('Szklarska Poręba', 'en', 'Szklarska Poręba'),
    ('Szklarska Poręba', 'kk', 'Шклярска-Поремба'),
    ('Ustrzyki Dolne', 'ru', 'Устшики-Дольне (Бещады)'),
    ('Ustrzyki Dolne', 'en', 'Ustrzyki Dolne'),
    ('Ustrzyki Dolne', 'kk', 'Устшики-Дольне (Бещады)'),
    ('Sandomierz', 'ru', 'Сандомир'),
    ('Sandomierz', 'en', 'Sandomierz'),
    ('Sandomierz', 'kk', 'Сандомир')
) AS t(original_name, language_code, name)
JOIN geography.country c ON c.iso_code = 'PL'
JOIN geography.city ci ON ci.country_id = c.id AND ci.original_name = t.original_name;

-- BG
INSERT INTO geography.city (country_id, original_name, city_type, latitude, longitude, timezone)
SELECT c.id, v.original_name, v.city_type, v.latitude, v.longitude, v.timezone
FROM (VALUES
    ('Rila Monastery', 'SETTLEMENT', 42.1336, 23.3400, 'Europe/Sofia'),
    ('Melnik', 'SETTLEMENT', 41.5230, 23.3930, 'Europe/Sofia'),
    ('Koprivshtitsa', 'SETTLEMENT', 42.6370, 24.3500, 'Europe/Sofia'),
    ('Pamporovo', 'SETTLEMENT', 41.6560, 24.6900, 'Europe/Sofia'),
    ('Sveti Vlas', 'SETTLEMENT', 42.7117, 27.7700, 'Europe/Sofia'),
    ('Arbanasi', 'SETTLEMENT', 43.0900, 25.6700, 'Europe/Sofia'),
    ('Tryavna', 'SETTLEMENT', 42.8650, 25.4950, 'Europe/Sofia'),
    ('Belogradchik', 'SETTLEMENT', 43.6200, 22.6800, 'Europe/Sofia'),
    ('Kazanlak', 'SETTLEMENT', 42.6190, 25.3930, 'Europe/Sofia'),
    ('Shiroka Laka', 'SETTLEMENT', 41.6700, 24.5800, 'Europe/Sofia'),
    ('Seven Rila Lakes', 'SETTLEMENT', 42.2000, 23.3200, 'Europe/Sofia'),
    ('Albena', 'SETTLEMENT', 43.3667, 28.0833, 'Europe/Sofia'),
    ('Primorsko', 'SETTLEMENT', 42.2600, 27.7600, 'Europe/Sofia')
) AS v(original_name, city_type, latitude, longitude, timezone)
JOIN geography.country c ON c.iso_code = 'BG';

INSERT INTO geography.city_translation (city_id, language_code, name)
SELECT ci.id, t.language_code, t.name
FROM (VALUES
    ('Rila Monastery', 'ru', 'Рильский монастырь'),
    ('Rila Monastery', 'en', 'Rila Monastery'),
    ('Rila Monastery', 'kk', 'Рильский монастырь'),
    ('Melnik', 'ru', 'Мелник'),
    ('Melnik', 'en', 'Melnik'),
    ('Melnik', 'kk', 'Мелник'),
    ('Koprivshtitsa', 'ru', 'Копривштица'),
    ('Koprivshtitsa', 'en', 'Koprivshtitsa'),
    ('Koprivshtitsa', 'kk', 'Копривштица'),
    ('Pamporovo', 'ru', 'Пампорово'),
    ('Pamporovo', 'en', 'Pamporovo'),
    ('Pamporovo', 'kk', 'Пампорово'),
    ('Sveti Vlas', 'ru', 'Святой Влас'),
    ('Sveti Vlas', 'en', 'Sveti Vlas'),
    ('Sveti Vlas', 'kk', 'Святой Влас'),
    ('Arbanasi', 'ru', 'Арбанаси'),
    ('Arbanasi', 'en', 'Arbanasi'),
    ('Arbanasi', 'kk', 'Арбанаси'),
    ('Tryavna', 'ru', 'Трявна'),
    ('Tryavna', 'en', 'Tryavna'),
    ('Tryavna', 'kk', 'Трявна'),
    ('Belogradchik', 'ru', 'Белоградчик'),
    ('Belogradchik', 'en', 'Belogradchik'),
    ('Belogradchik', 'kk', 'Белоградчик'),
    ('Kazanlak', 'ru', 'Казанлык'),
    ('Kazanlak', 'en', 'Kazanlak'),
    ('Kazanlak', 'kk', 'Казанлык'),
    ('Shiroka Laka', 'ru', 'Широка Лыка'),
    ('Shiroka Laka', 'en', 'Shiroka Laka'),
    ('Shiroka Laka', 'kk', 'Широка Лыка'),
    ('Seven Rila Lakes', 'ru', 'Семь Рильских озёр'),
    ('Seven Rila Lakes', 'en', 'Seven Rila Lakes'),
    ('Seven Rila Lakes', 'kk', 'Семь Рильских озёр'),
    ('Albena', 'ru', 'Албена'),
    ('Albena', 'en', 'Albena'),
    ('Albena', 'kk', 'Албена'),
    ('Primorsko', 'ru', 'Приморско'),
    ('Primorsko', 'en', 'Primorsko'),
    ('Primorsko', 'kk', 'Приморско')
) AS t(original_name, language_code, name)
JOIN geography.country c ON c.iso_code = 'BG'
JOIN geography.city ci ON ci.country_id = c.id AND ci.original_name = t.original_name;

-- RU
INSERT INTO geography.city (country_id, original_name, city_type, latitude, longitude, timezone)
SELECT c.id, v.original_name, v.city_type, v.latitude, v.longitude, v.timezone
FROM (VALUES
    ('Listvyanka', 'SETTLEMENT', 51.8530, 104.8650, 'Asia/Irkutsk'),
    ('Olkhon', 'SETTLEMENT', 53.1500, 107.3500, 'Asia/Irkutsk'),
    ('Terskol', 'SETTLEMENT', 43.2500, 42.5000, 'Europe/Moscow'),
    ('Gorno-Altaysk', 'SETTLEMENT', 51.9581, 85.9603, 'Asia/Barnaul'),
    ('Suzdal', 'SETTLEMENT', 56.4190, 40.4490, 'Europe/Moscow'),
    ('Kizhi', 'SETTLEMENT', 62.0670, 35.2330, 'Europe/Moscow'),
    ('Valaam', 'SETTLEMENT', 61.3830, 30.9500, 'Europe/Moscow'),
    ('Peterhof', 'SETTLEMENT', 59.8830, 29.9080, 'Europe/Moscow'),
    ('Veliky Ustyug', 'SETTLEMENT', 60.7600, 46.3050, 'Europe/Moscow'),
    ('Yaroslavl', 'SETTLEMENT', 57.6261, 39.8845, 'Europe/Moscow'),
    ('Sviyazhsk', 'SETTLEMENT', 55.7700, 48.6600, 'Europe/Moscow'),
    ('Rosa Khutor', 'SETTLEMENT', 43.6400, 40.3100, 'Europe/Moscow'),
    ('Yelizovo', 'SETTLEMENT', 53.1833, 158.3833, 'Asia/Kamchatka'),
    ('Derbent', 'SETTLEMENT', 42.0580, 48.2900, 'Europe/Moscow'),
    ('Teriberka', 'SETTLEMENT', 69.1620, 35.1330, 'Europe/Moscow'),
    ('Dombay', 'SETTLEMENT', 43.2870, 41.6320, 'Europe/Moscow'),
    ('Arkhyz', 'SETTLEMENT', 43.5500, 41.2800, 'Europe/Moscow'),
    ('Sortavala', 'SETTLEMENT', 61.7030, 30.6910, 'Europe/Moscow'),
    ('Vyborg', 'SETTLEMENT', 60.7090, 28.7530, 'Europe/Moscow'),
    ('Gelendzhik', 'SETTLEMENT', 44.5610, 38.0770, 'Europe/Moscow'),
    ('Anapa', 'SETTLEMENT', 44.8940, 37.3160, 'Europe/Moscow')
) AS v(original_name, city_type, latitude, longitude, timezone)
JOIN geography.country c ON c.iso_code = 'RU';

INSERT INTO geography.city_translation (city_id, language_code, name)
SELECT ci.id, t.language_code, t.name
FROM (VALUES
    ('Listvyanka', 'ru', 'Листвянка (Байкал)'),
    ('Listvyanka', 'en', 'Listvyanka'),
    ('Listvyanka', 'kk', 'Листвянка (Байкал)'),
    ('Olkhon', 'ru', 'Остров Ольхон'),
    ('Olkhon', 'en', 'Olkhon'),
    ('Olkhon', 'kk', 'Остров Ольхон'),
    ('Terskol', 'ru', 'Терскол (Эльбрус)'),
    ('Terskol', 'en', 'Terskol'),
    ('Terskol', 'kk', 'Терскол (Эльбрус)'),
    ('Gorno-Altaysk', 'ru', 'Горно-Алтайск'),
    ('Gorno-Altaysk', 'en', 'Gorno-Altaysk'),
    ('Gorno-Altaysk', 'kk', 'Горно-Алтайск'),
    ('Suzdal', 'ru', 'Суздаль'),
    ('Suzdal', 'en', 'Suzdal'),
    ('Suzdal', 'kk', 'Суздаль'),
    ('Kizhi', 'ru', 'Кижи'),
    ('Kizhi', 'en', 'Kizhi'),
    ('Kizhi', 'kk', 'Кижи'),
    ('Valaam', 'ru', 'Валаам'),
    ('Valaam', 'en', 'Valaam'),
    ('Valaam', 'kk', 'Валаам'),
    ('Peterhof', 'ru', 'Петергоф'),
    ('Peterhof', 'en', 'Peterhof'),
    ('Peterhof', 'kk', 'Петергоф'),
    ('Veliky Ustyug', 'ru', 'Великий Устюг'),
    ('Veliky Ustyug', 'en', 'Veliky Ustyug'),
    ('Veliky Ustyug', 'kk', 'Великий Устюг'),
    ('Yaroslavl', 'ru', 'Ярославль'),
    ('Yaroslavl', 'en', 'Yaroslavl'),
    ('Yaroslavl', 'kk', 'Ярославль'),
    ('Sviyazhsk', 'ru', 'Свияжск'),
    ('Sviyazhsk', 'en', 'Sviyazhsk'),
    ('Sviyazhsk', 'kk', 'Свияжск'),
    ('Rosa Khutor', 'ru', 'Роза Хутор'),
    ('Rosa Khutor', 'en', 'Rosa Khutor'),
    ('Rosa Khutor', 'kk', 'Роза Хутор'),
    ('Yelizovo', 'ru', 'Елизово (Камчатка)'),
    ('Yelizovo', 'en', 'Yelizovo'),
    ('Yelizovo', 'kk', 'Елизово (Камчатка)'),
    ('Derbent', 'ru', 'Дербент'),
    ('Derbent', 'en', 'Derbent'),
    ('Derbent', 'kk', 'Дербент'),
    ('Teriberka', 'ru', 'Териберка'),
    ('Teriberka', 'en', 'Teriberka'),
    ('Teriberka', 'kk', 'Териберка'),
    ('Dombay', 'ru', 'Домбай'),
    ('Dombay', 'en', 'Dombay'),
    ('Dombay', 'kk', 'Домбай'),
    ('Arkhyz', 'ru', 'Архыз'),
    ('Arkhyz', 'en', 'Arkhyz'),
    ('Arkhyz', 'kk', 'Архыз'),
    ('Sortavala', 'ru', 'Сортавала'),
    ('Sortavala', 'en', 'Sortavala'),
    ('Sortavala', 'kk', 'Сортавала'),
    ('Vyborg', 'ru', 'Выборг'),
    ('Vyborg', 'en', 'Vyborg'),
    ('Vyborg', 'kk', 'Выборг'),
    ('Gelendzhik', 'ru', 'Геленджик'),
    ('Gelendzhik', 'en', 'Gelendzhik'),
    ('Gelendzhik', 'kk', 'Геленджик'),
    ('Anapa', 'ru', 'Анапа'),
    ('Anapa', 'en', 'Anapa'),
    ('Anapa', 'kk', 'Анапа')
) AS t(original_name, language_code, name)
JOIN geography.country c ON c.iso_code = 'RU'
JOIN geography.city ci ON ci.country_id = c.id AND ci.original_name = t.original_name;

-- GE
INSERT INTO geography.city (country_id, original_name, city_type, latitude, longitude, timezone)
SELECT c.id, v.original_name, v.city_type, v.latitude, v.longitude, v.timezone
FROM (VALUES
    ('Ushguli', 'SETTLEMENT', 42.9170, 43.0170, 'Asia/Tbilisi'),
    ('Gudauri', 'SETTLEMENT', 42.4780, 44.4880, 'Asia/Tbilisi'),
    ('David Gareja', 'SETTLEMENT', 41.4400, 45.3700, 'Asia/Tbilisi'),
    ('Uplistsikhe', 'SETTLEMENT', 41.9650, 44.2050, 'Asia/Tbilisi'),
    ('Vardzia', 'SETTLEMENT', 41.3800, 43.2830, 'Asia/Tbilisi'),
    ('Martvili', 'SETTLEMENT', 42.4440, 42.3770, 'Asia/Tbilisi'),
    ('Tskaltubo', 'SETTLEMENT', 42.3400, 42.6000, 'Asia/Tbilisi'),
    ('Kvareli', 'SETTLEMENT', 41.9500, 45.8100, 'Asia/Tbilisi'),
    ('Ananuri', 'SETTLEMENT', 42.1600, 44.7000, 'Asia/Tbilisi'),
    ('Shatili', 'SETTLEMENT', 42.6700, 45.1700, 'Asia/Tbilisi'),
    ('Bakuriani', 'SETTLEMENT', 41.7500, 43.5300, 'Asia/Tbilisi'),
    ('Akhaltsikhe', 'SETTLEMENT', 41.6400, 42.9820, 'Asia/Tbilisi'),
    ('Omalo', 'SETTLEMENT', 42.3830, 45.6330, 'Asia/Tbilisi'),
    ('Anaklia', 'SETTLEMENT', 42.3860, 41.5560, 'Asia/Tbilisi')
) AS v(original_name, city_type, latitude, longitude, timezone)
JOIN geography.country c ON c.iso_code = 'GE';

INSERT INTO geography.city_translation (city_id, language_code, name)
SELECT ci.id, t.language_code, t.name
FROM (VALUES
    ('Ushguli', 'ru', 'Ушгули'),
    ('Ushguli', 'en', 'Ushguli'),
    ('Ushguli', 'kk', 'Ушгули'),
    ('Gudauri', 'ru', 'Гудаури'),
    ('Gudauri', 'en', 'Gudauri'),
    ('Gudauri', 'kk', 'Гудаури'),
    ('David Gareja', 'ru', 'Давид-Гареджи'),
    ('David Gareja', 'en', 'David Gareja'),
    ('David Gareja', 'kk', 'Давид-Гареджи'),
    ('Uplistsikhe', 'ru', 'Уплисцихе'),
    ('Uplistsikhe', 'en', 'Uplistsikhe'),
    ('Uplistsikhe', 'kk', 'Уплисцихе'),
    ('Vardzia', 'ru', 'Вардзия'),
    ('Vardzia', 'en', 'Vardzia'),
    ('Vardzia', 'kk', 'Вардзия'),
    ('Martvili', 'ru', 'Мартвили'),
    ('Martvili', 'en', 'Martvili'),
    ('Martvili', 'kk', 'Мартвили'),
    ('Tskaltubo', 'ru', 'Цхалтубо'),
    ('Tskaltubo', 'en', 'Tskaltubo'),
    ('Tskaltubo', 'kk', 'Цхалтубо'),
    ('Kvareli', 'ru', 'Кварели'),
    ('Kvareli', 'en', 'Kvareli'),
    ('Kvareli', 'kk', 'Кварели'),
    ('Ananuri', 'ru', 'Ананури'),
    ('Ananuri', 'en', 'Ananuri'),
    ('Ananuri', 'kk', 'Ананури'),
    ('Shatili', 'ru', 'Шатили'),
    ('Shatili', 'en', 'Shatili'),
    ('Shatili', 'kk', 'Шатили'),
    ('Bakuriani', 'ru', 'Бакуриани'),
    ('Bakuriani', 'en', 'Bakuriani'),
    ('Bakuriani', 'kk', 'Бакуриани'),
    ('Akhaltsikhe', 'ru', 'Ахалцихе'),
    ('Akhaltsikhe', 'en', 'Akhaltsikhe'),
    ('Akhaltsikhe', 'kk', 'Ахалцихе'),
    ('Omalo', 'ru', 'Омало (Тушети)'),
    ('Omalo', 'en', 'Omalo'),
    ('Omalo', 'kk', 'Омало (Тушети)'),
    ('Anaklia', 'ru', 'Анаклия'),
    ('Anaklia', 'en', 'Anaklia'),
    ('Anaklia', 'kk', 'Анаклия')
) AS t(original_name, language_code, name)
JOIN geography.country c ON c.iso_code = 'GE'
JOIN geography.city ci ON ci.country_id = c.id AND ci.original_name = t.original_name;

-- AZ
INSERT INTO geography.city (country_id, original_name, city_type, latitude, longitude, timezone)
SELECT c.id, v.original_name, v.city_type, v.latitude, v.longitude, v.timezone
FROM (VALUES
    ('Gobustan', 'SETTLEMENT', 40.1100, 49.3800, 'Asia/Baku'),
    ('Khinalug', 'SETTLEMENT', 41.1700, 48.1200, 'Asia/Baku'),
    ('Shahdag', 'SETTLEMENT', 41.3200, 48.1700, 'Asia/Baku'),
    ('Nabran', 'SETTLEMENT', 41.7800, 48.7000, 'Asia/Baku'),
    ('Ismayilli', 'SETTLEMENT', 40.7870, 48.1520, 'Asia/Baku'),
    ('Lahij', 'SETTLEMENT', 40.8500, 48.4000, 'Asia/Baku'),
    ('Yanar Dag', 'SETTLEMENT', 40.5000, 50.0000, 'Asia/Baku'),
    ('Naftalan', 'SETTLEMENT', 40.5000, 46.8200, 'Asia/Baku'),
    ('Goygol', 'SETTLEMENT', 40.5800, 46.3200, 'Asia/Baku'),
    ('Qakh', 'SETTLEMENT', 41.4190, 46.9230, 'Asia/Baku'),
    ('Zaqatala', 'SETTLEMENT', 41.6320, 46.6430, 'Asia/Baku'),
    ('Astara', 'SETTLEMENT', 38.4560, 48.8700, 'Asia/Baku'),
    ('Ordubad', 'SETTLEMENT', 38.9080, 46.0230, 'Asia/Baku')
) AS v(original_name, city_type, latitude, longitude, timezone)
JOIN geography.country c ON c.iso_code = 'AZ';

INSERT INTO geography.city_translation (city_id, language_code, name)
SELECT ci.id, t.language_code, t.name
FROM (VALUES
    ('Gobustan', 'ru', 'Гобустан'),
    ('Gobustan', 'en', 'Gobustan'),
    ('Gobustan', 'kk', 'Гобустан'),
    ('Khinalug', 'ru', 'Хыналыг'),
    ('Khinalug', 'en', 'Khinalug'),
    ('Khinalug', 'kk', 'Хыналыг'),
    ('Shahdag', 'ru', 'Шахдаг'),
    ('Shahdag', 'en', 'Shahdag'),
    ('Shahdag', 'kk', 'Шахдаг'),
    ('Nabran', 'ru', 'Набрань'),
    ('Nabran', 'en', 'Nabran'),
    ('Nabran', 'kk', 'Набрань'),
    ('Ismayilli', 'ru', 'Исмаиллы'),
    ('Ismayilli', 'en', 'Ismayilli'),
    ('Ismayilli', 'kk', 'Исмаиллы'),
    ('Lahij', 'ru', 'Лагич'),
    ('Lahij', 'en', 'Lahij'),
    ('Lahij', 'kk', 'Лагич'),
    ('Yanar Dag', 'ru', 'Янардаг'),
    ('Yanar Dag', 'en', 'Yanar Dag'),
    ('Yanar Dag', 'kk', 'Янардаг'),
    ('Naftalan', 'ru', 'Нафталан'),
    ('Naftalan', 'en', 'Naftalan'),
    ('Naftalan', 'kk', 'Нафталан'),
    ('Goygol', 'ru', 'Гёйгёль'),
    ('Goygol', 'en', 'Goygol'),
    ('Goygol', 'kk', 'Гёйгёль'),
    ('Qakh', 'ru', 'Гах'),
    ('Qakh', 'en', 'Qakh'),
    ('Qakh', 'kk', 'Гах'),
    ('Zaqatala', 'ru', 'Загатала'),
    ('Zaqatala', 'en', 'Zaqatala'),
    ('Zaqatala', 'kk', 'Загатала'),
    ('Astara', 'ru', 'Астара'),
    ('Astara', 'en', 'Astara'),
    ('Astara', 'kk', 'Астара'),
    ('Ordubad', 'ru', 'Ордубад'),
    ('Ordubad', 'en', 'Ordubad'),
    ('Ordubad', 'kk', 'Ордубад')
) AS t(original_name, language_code, name)
JOIN geography.country c ON c.iso_code = 'AZ'
JOIN geography.city ci ON ci.country_id = c.id AND ci.original_name = t.original_name;

-- SA
INSERT INTO geography.city (country_id, original_name, city_type, latitude, longitude, timezone)
SELECT c.id, v.original_name, v.city_type, v.latitude, v.longitude, v.timezone
FROM (VALUES
    ('Diriyah', 'SETTLEMENT', 24.7340, 46.5760, 'Asia/Riyadh'),
    ('Al-Ahsa', 'SETTLEMENT', 25.3800, 49.5870, 'Asia/Riyadh'),
    ('Edge of the World', 'SETTLEMENT', 24.8500, 46.1700, 'Asia/Riyadh'),
    ('Yanbu', 'SETTLEMENT', 24.0890, 38.0637, 'Asia/Riyadh'),
    ('Hegra', 'SETTLEMENT', 26.8089, 37.9540, 'Asia/Riyadh'),
    ('Farasan Islands', 'SETTLEMENT', 16.7000, 42.1000, 'Asia/Riyadh'),
    ('Al-Balad', 'SETTLEMENT', 21.4850, 39.1870, 'Asia/Riyadh'),
    ('Rijal Almaa', 'SETTLEMENT', 18.2000, 42.0000, 'Asia/Riyadh'),
    ('Jazan', 'SETTLEMENT', 16.8892, 42.5511, 'Asia/Riyadh'),
    ('Buraydah', 'SETTLEMENT', 26.3260, 43.9750, 'Asia/Riyadh'),
    ('Sharma', 'SETTLEMENT', 27.9000, 35.2400, 'Asia/Riyadh'),
    ('Hail', 'SETTLEMENT', 27.5114, 41.7208, 'Asia/Riyadh'),
    ('Al Baha', 'SETTLEMENT', 20.0129, 41.4677, 'Asia/Riyadh'),
    ('Dumat al-Jandal', 'SETTLEMENT', 29.8100, 39.8700, 'Asia/Riyadh'),
    ('Najran', 'SETTLEMENT', 17.4917, 44.1322, 'Asia/Riyadh')
) AS v(original_name, city_type, latitude, longitude, timezone)
JOIN geography.country c ON c.iso_code = 'SA';

INSERT INTO geography.city_translation (city_id, language_code, name)
SELECT ci.id, t.language_code, t.name
FROM (VALUES
    ('Diriyah', 'ru', 'Эд-Дирия'),
    ('Diriyah', 'en', 'Diriyah'),
    ('Diriyah', 'kk', 'Эд-Дирия'),
    ('Al-Ahsa', 'ru', 'Аль-Ахса'),
    ('Al-Ahsa', 'en', 'Al-Ahsa'),
    ('Al-Ahsa', 'kk', 'Аль-Ахса'),
    ('Edge of the World', 'ru', 'Край света (Джебель-Фихрейн)'),
    ('Edge of the World', 'en', 'Edge of the World'),
    ('Edge of the World', 'kk', 'Край света (Джебель-Фихрейн)'),
    ('Yanbu', 'ru', 'Янбу'),
    ('Yanbu', 'en', 'Yanbu'),
    ('Yanbu', 'kk', 'Янбу'),
    ('Hegra', 'ru', 'Хегра (Мадаин-Салих)'),
    ('Hegra', 'en', 'Hegra'),
    ('Hegra', 'kk', 'Хегра (Мадаин-Салих)'),
    ('Farasan Islands', 'ru', 'Острова Фарасан'),
    ('Farasan Islands', 'en', 'Farasan Islands'),
    ('Farasan Islands', 'kk', 'Острова Фарасан'),
    ('Al-Balad', 'ru', 'Аль-Балад (Старая Джидда)'),
    ('Al-Balad', 'en', 'Al-Balad'),
    ('Al-Balad', 'kk', 'Аль-Балад (Старая Джидда)'),
    ('Rijal Almaa', 'ru', 'Риджаль-Альма'),
    ('Rijal Almaa', 'en', 'Rijal Almaa'),
    ('Rijal Almaa', 'kk', 'Риджаль-Альма'),
    ('Jazan', 'ru', 'Джазан'),
    ('Jazan', 'en', 'Jazan'),
    ('Jazan', 'kk', 'Джазан'),
    ('Buraydah', 'ru', 'Бурайда'),
    ('Buraydah', 'en', 'Buraydah'),
    ('Buraydah', 'kk', 'Бурайда'),
    ('Sharma', 'ru', 'Шарма'),
    ('Sharma', 'en', 'Sharma'),
    ('Sharma', 'kk', 'Шарма'),
    ('Hail', 'ru', 'Хаиль'),
    ('Hail', 'en', 'Hail'),
    ('Hail', 'kk', 'Хаиль'),
    ('Al Baha', 'ru', 'Аль-Баха'),
    ('Al Baha', 'en', 'Al Baha'),
    ('Al Baha', 'kk', 'Аль-Баха'),
    ('Dumat al-Jandal', 'ru', 'Думат-эль-Джандаль'),
    ('Dumat al-Jandal', 'en', 'Dumat al-Jandal'),
    ('Dumat al-Jandal', 'kk', 'Думат-эль-Джандаль'),
    ('Najran', 'ru', 'Наджран'),
    ('Najran', 'en', 'Najran'),
    ('Najran', 'kk', 'Наджран')
) AS t(original_name, language_code, name)
JOIN geography.country c ON c.iso_code = 'SA'
JOIN geography.city ci ON ci.country_id = c.id AND ci.original_name = t.original_name;

-- GR
INSERT INTO geography.city (country_id, original_name, city_type, latitude, longitude, timezone)
SELECT c.id, v.original_name, v.city_type, v.latitude, v.longitude, v.timezone
FROM (VALUES
    ('Meteora', 'SETTLEMENT', 39.7217, 21.6306, 'Europe/Athens'),
    ('Delphi', 'SETTLEMENT', 38.4824, 22.5010, 'Europe/Athens'),
    ('Olympia', 'SETTLEMENT', 37.6380, 21.6300, 'Europe/Athens'),
    ('Mycenae', 'SETTLEMENT', 37.7300, 22.7560, 'Europe/Athens'),
    ('Epidaurus', 'SETTLEMENT', 37.5960, 23.0790, 'Europe/Athens'),
    ('Naxos', 'SETTLEMENT', 37.1036, 25.3763, 'Europe/Athens'),
    ('Paros', 'SETTLEMENT', 37.0850, 25.1500, 'Europe/Athens'),
    ('Milos', 'SETTLEMENT', 36.7260, 24.4250, 'Europe/Athens'),
    ('Argostoli', 'SETTLEMENT', 38.1750, 20.4890, 'Europe/Athens'),
    ('Lefkada', 'SETTLEMENT', 38.8300, 20.7000, 'Europe/Athens'),
    ('Hydra', 'SETTLEMENT', 37.3500, 23.4670, 'Europe/Athens'),
    ('Monemvasia', 'SETTLEMENT', 36.6870, 23.0390, 'Europe/Athens'),
    ('Litochoro', 'SETTLEMENT', 40.1030, 22.5030, 'Europe/Athens'),
    ('Elafonisi', 'SETTLEMENT', 35.2720, 23.5410, 'Europe/Athens'),
    ('Skiathos', 'SETTLEMENT', 39.1630, 23.4900, 'Europe/Athens'),
    ('Kos', 'SETTLEMENT', 36.8930, 27.2880, 'Europe/Athens')
) AS v(original_name, city_type, latitude, longitude, timezone)
JOIN geography.country c ON c.iso_code = 'GR';

INSERT INTO geography.city_translation (city_id, language_code, name)
SELECT ci.id, t.language_code, t.name
FROM (VALUES
    ('Meteora', 'ru', 'Метеоры'),
    ('Meteora', 'en', 'Meteora'),
    ('Meteora', 'kk', 'Метеоры'),
    ('Delphi', 'ru', 'Дельфы'),
    ('Delphi', 'en', 'Delphi'),
    ('Delphi', 'kk', 'Дельфы'),
    ('Olympia', 'ru', 'Олимпия'),
    ('Olympia', 'en', 'Olympia'),
    ('Olympia', 'kk', 'Олимпия'),
    ('Mycenae', 'ru', 'Микены'),
    ('Mycenae', 'en', 'Mycenae'),
    ('Mycenae', 'kk', 'Микены'),
    ('Epidaurus', 'ru', 'Эпидавр'),
    ('Epidaurus', 'en', 'Epidaurus'),
    ('Epidaurus', 'kk', 'Эпидавр'),
    ('Naxos', 'ru', 'Наксос'),
    ('Naxos', 'en', 'Naxos'),
    ('Naxos', 'kk', 'Наксос'),
    ('Paros', 'ru', 'Парос'),
    ('Paros', 'en', 'Paros'),
    ('Paros', 'kk', 'Парос'),
    ('Milos', 'ru', 'Милос'),
    ('Milos', 'en', 'Milos'),
    ('Milos', 'kk', 'Милос'),
    ('Argostoli', 'ru', 'Аргостолион (Кефалония)'),
    ('Argostoli', 'en', 'Argostoli'),
    ('Argostoli', 'kk', 'Аргостолион (Кефалония)'),
    ('Lefkada', 'ru', 'Лефкада'),
    ('Lefkada', 'en', 'Lefkada'),
    ('Lefkada', 'kk', 'Лефкада'),
    ('Hydra', 'ru', 'Идра'),
    ('Hydra', 'en', 'Hydra'),
    ('Hydra', 'kk', 'Идра'),
    ('Monemvasia', 'ru', 'Монемвасия'),
    ('Monemvasia', 'en', 'Monemvasia'),
    ('Monemvasia', 'kk', 'Монемвасия'),
    ('Litochoro', 'ru', 'Литохоро (Олимп)'),
    ('Litochoro', 'en', 'Litochoro'),
    ('Litochoro', 'kk', 'Литохоро (Олимп)'),
    ('Elafonisi', 'ru', 'Элафониси'),
    ('Elafonisi', 'en', 'Elafonisi'),
    ('Elafonisi', 'kk', 'Элафониси'),
    ('Skiathos', 'ru', 'Скиатос'),
    ('Skiathos', 'en', 'Skiathos'),
    ('Skiathos', 'kk', 'Скиатос'),
    ('Kos', 'ru', 'Кос'),
    ('Kos', 'en', 'Kos'),
    ('Kos', 'kk', 'Кос')
) AS t(original_name, language_code, name)
JOIN geography.country c ON c.iso_code = 'GR'
JOIN geography.city ci ON ci.country_id = c.id AND ci.original_name = t.original_name;

-- CZ
INSERT INTO geography.city (country_id, original_name, city_type, latitude, longitude, timezone)
SELECT c.id, v.original_name, v.city_type, v.latitude, v.longitude, v.timezone
FROM (VALUES
    ('Telč', 'SETTLEMENT', 49.1840, 15.4540, 'Europe/Prague'),
    ('Karlštejn', 'SETTLEMENT', 49.9390, 14.1880, 'Europe/Prague'),
    ('Hřensko', 'SETTLEMENT', 50.8770, 14.2270, 'Europe/Prague'),
    ('Špindlerův Mlýn', 'SETTLEMENT', 50.7280, 15.6100, 'Europe/Prague'),
    ('Lednice', 'SETTLEMENT', 48.8000, 16.8070, 'Europe/Prague'),
    ('Kroměříž', 'SETTLEMENT', 49.2980, 17.3930, 'Europe/Prague'),
    ('Třebíč', 'SETTLEMENT', 49.2150, 15.8810, 'Europe/Prague'),
    ('Znojmo', 'SETTLEMENT', 48.8556, 16.0488, 'Europe/Prague'),
    ('Liberec', 'SETTLEMENT', 50.7663, 15.0543, 'Europe/Prague'),
    ('Jeseník', 'SETTLEMENT', 50.2250, 17.2000, 'Europe/Prague'),
    ('Konopiště', 'SETTLEMENT', 49.7820, 14.6870, 'Europe/Prague'),
    ('Terezín', 'SETTLEMENT', 50.5100, 14.1500, 'Europe/Prague'),
    ('Železná Ruda', 'SETTLEMENT', 49.1340, 13.2340, 'Europe/Prague'),
    ('Mikulov', 'SETTLEMENT', 48.8050, 16.6380, 'Europe/Prague'),
    ('Hluboká nad Vltavou', 'SETTLEMENT', 49.0540, 14.4400, 'Europe/Prague')
) AS v(original_name, city_type, latitude, longitude, timezone)
JOIN geography.country c ON c.iso_code = 'CZ';

INSERT INTO geography.city_translation (city_id, language_code, name)
SELECT ci.id, t.language_code, t.name
FROM (VALUES
    ('Telč', 'ru', 'Тельч'),
    ('Telč', 'en', 'Telč'),
    ('Telč', 'kk', 'Тельч'),
    ('Karlštejn', 'ru', 'Карлштейн'),
    ('Karlštejn', 'en', 'Karlštejn'),
    ('Karlštejn', 'kk', 'Карлштейн'),
    ('Hřensko', 'ru', 'Гренско (Богемская Швейцария)'),
    ('Hřensko', 'en', 'Hřensko'),
    ('Hřensko', 'kk', 'Гренско (Богемская Швейцария)'),
    ('Špindlerův Mlýn', 'ru', 'Шпиндлерув-Млын'),
    ('Špindlerův Mlýn', 'en', 'Špindlerův Mlýn'),
    ('Špindlerův Mlýn', 'kk', 'Шпиндлерув-Млын'),
    ('Lednice', 'ru', 'Леднице'),
    ('Lednice', 'en', 'Lednice'),
    ('Lednice', 'kk', 'Леднице'),
    ('Kroměříž', 'ru', 'Кромержиж'),
    ('Kroměříž', 'en', 'Kroměříž'),
    ('Kroměříž', 'kk', 'Кромержиж'),
    ('Třebíč', 'ru', 'Тршебич'),
    ('Třebíč', 'en', 'Třebíč'),
    ('Třebíč', 'kk', 'Тршебич'),
    ('Znojmo', 'ru', 'Зноймо'),
    ('Znojmo', 'en', 'Znojmo'),
    ('Znojmo', 'kk', 'Зноймо'),
    ('Liberec', 'ru', 'Либерец'),
    ('Liberec', 'en', 'Liberec'),
    ('Liberec', 'kk', 'Либерец'),
    ('Jeseník', 'ru', 'Есеник'),
    ('Jeseník', 'en', 'Jeseník'),
    ('Jeseník', 'kk', 'Есеник'),
    ('Konopiště', 'ru', 'Конопиште'),
    ('Konopiště', 'en', 'Konopiště'),
    ('Konopiště', 'kk', 'Конопиште'),
    ('Terezín', 'ru', 'Терезин'),
    ('Terezín', 'en', 'Terezín'),
    ('Terezín', 'kk', 'Терезин'),
    ('Železná Ruda', 'ru', 'Железна-Руда (Шумава)'),
    ('Železná Ruda', 'en', 'Železná Ruda'),
    ('Železná Ruda', 'kk', 'Железна-Руда (Шумава)'),
    ('Mikulov', 'ru', 'Микулов'),
    ('Mikulov', 'en', 'Mikulov'),
    ('Mikulov', 'kk', 'Микулов'),
    ('Hluboká nad Vltavou', 'ru', 'Глубока-над-Влтавой'),
    ('Hluboká nad Vltavou', 'en', 'Hluboká nad Vltavou'),
    ('Hluboká nad Vltavou', 'kk', 'Глубока-над-Влтавой')
) AS t(original_name, language_code, name)
JOIN geography.country c ON c.iso_code = 'CZ'
JOIN geography.city ci ON ci.country_id = c.id AND ci.original_name = t.original_name;

-- NL
INSERT INTO geography.city (country_id, original_name, city_type, latitude, longitude, timezone)
SELECT c.id, v.original_name, v.city_type, v.latitude, v.longitude, v.timezone
FROM (VALUES
    ('Lisse', 'SETTLEMENT', 52.2700, 4.5460, 'Europe/Amsterdam'),
    ('Giethoorn', 'SETTLEMENT', 52.7390, 6.0800, 'Europe/Amsterdam'),
    ('Zaanse Schans', 'SETTLEMENT', 52.4750, 4.8180, 'Europe/Amsterdam'),
    ('Kinderdijk', 'SETTLEMENT', 51.8840, 4.6370, 'Europe/Amsterdam'),
    ('Texel', 'SETTLEMENT', 53.0900, 4.7800, 'Europe/Amsterdam'),
    ('Volendam', 'SETTLEMENT', 52.4950, 5.0700, 'Europe/Amsterdam'),
    ('Edam', 'SETTLEMENT', 52.5130, 5.0480, 'Europe/Amsterdam'),
    ('Alkmaar', 'SETTLEMENT', 52.6324, 4.7534, 'Europe/Amsterdam'),
    ('Arnhem', 'SETTLEMENT', 51.9851, 5.8987, 'Europe/Amsterdam'),
    ('Otterlo', 'SETTLEMENT', 52.0900, 5.7800, 'Europe/Amsterdam'),
    ('Zandvoort', 'SETTLEMENT', 52.3710, 4.5330, 'Europe/Amsterdam'),
    ('Scheveningen', 'SETTLEMENT', 52.1080, 4.2740, 'Europe/Amsterdam'),
    ('''s-Hertogenbosch', 'SETTLEMENT', 51.6978, 5.3037, 'Europe/Amsterdam'),
    ('Valkenburg', 'SETTLEMENT', 50.8650, 5.8320, 'Europe/Amsterdam'),
    ('Leeuwarden', 'SETTLEMENT', 53.2012, 5.7999, 'Europe/Amsterdam')
) AS v(original_name, city_type, latitude, longitude, timezone)
JOIN geography.country c ON c.iso_code = 'NL';

INSERT INTO geography.city_translation (city_id, language_code, name)
SELECT ci.id, t.language_code, t.name
FROM (VALUES
    ('Lisse', 'ru', 'Лиссе (Кёкенхоф)'),
    ('Lisse', 'en', 'Lisse'),
    ('Lisse', 'kk', 'Лиссе (Кёкенхоф)'),
    ('Giethoorn', 'ru', 'Хитхорн'),
    ('Giethoorn', 'en', 'Giethoorn'),
    ('Giethoorn', 'kk', 'Хитхорн'),
    ('Zaanse Schans', 'ru', 'Заансе-Сханс'),
    ('Zaanse Schans', 'en', 'Zaanse Schans'),
    ('Zaanse Schans', 'kk', 'Заансе-Сханс'),
    ('Kinderdijk', 'ru', 'Киндердейк'),
    ('Kinderdijk', 'en', 'Kinderdijk'),
    ('Kinderdijk', 'kk', 'Киндердейк'),
    ('Texel', 'ru', 'Тексел'),
    ('Texel', 'en', 'Texel'),
    ('Texel', 'kk', 'Тексел'),
    ('Volendam', 'ru', 'Волендам'),
    ('Volendam', 'en', 'Volendam'),
    ('Volendam', 'kk', 'Волендам'),
    ('Edam', 'ru', 'Эдам'),
    ('Edam', 'en', 'Edam'),
    ('Edam', 'kk', 'Эдам'),
    ('Alkmaar', 'ru', 'Алкмар'),
    ('Alkmaar', 'en', 'Alkmaar'),
    ('Alkmaar', 'kk', 'Алкмар'),
    ('Arnhem', 'ru', 'Арнем'),
    ('Arnhem', 'en', 'Arnhem'),
    ('Arnhem', 'kk', 'Арнем'),
    ('Otterlo', 'ru', 'Оттерло (Хоге-Велюве)'),
    ('Otterlo', 'en', 'Otterlo'),
    ('Otterlo', 'kk', 'Оттерло (Хоге-Велюве)'),
    ('Zandvoort', 'ru', 'Зандворт'),
    ('Zandvoort', 'en', 'Zandvoort'),
    ('Zandvoort', 'kk', 'Зандворт'),
    ('Scheveningen', 'ru', 'Схевенинген'),
    ('Scheveningen', 'en', 'Scheveningen'),
    ('Scheveningen', 'kk', 'Схевенинген'),
    ('''s-Hertogenbosch', 'ru', 'Хертогенбос'),
    ('''s-Hertogenbosch', 'en', '''s-Hertogenbosch'),
    ('''s-Hertogenbosch', 'kk', 'Хертогенбос'),
    ('Valkenburg', 'ru', 'Валкенбург'),
    ('Valkenburg', 'en', 'Valkenburg'),
    ('Valkenburg', 'kk', 'Валкенбург'),
    ('Leeuwarden', 'ru', 'Леуварден'),
    ('Leeuwarden', 'en', 'Leeuwarden'),
    ('Leeuwarden', 'kk', 'Леуварден')
) AS t(original_name, language_code, name)
JOIN geography.country c ON c.iso_code = 'NL'
JOIN geography.city ci ON ci.country_id = c.id AND ci.original_name = t.original_name;

-- BE
INSERT INTO geography.city (country_id, original_name, city_type, latitude, longitude, timezone)
SELECT c.id, v.original_name, v.city_type, v.latitude, v.longitude, v.timezone
FROM (VALUES
    ('Durbuy', 'SETTLEMENT', 50.3520, 5.4580, 'Europe/Brussels'),
    ('Mechelen', 'SETTLEMENT', 51.0259, 4.4776, 'Europe/Brussels'),
    ('Ypres', 'SETTLEMENT', 50.8503, 2.8785, 'Europe/Brussels'),
    ('Spa', 'SETTLEMENT', 50.4920, 5.8630, 'Europe/Brussels'),
    ('Bouillon', 'SETTLEMENT', 49.7950, 5.0660, 'Europe/Brussels'),
    ('Mons', 'SETTLEMENT', 50.4542, 3.9523, 'Europe/Brussels'),
    ('Tournai', 'SETTLEMENT', 50.6060, 3.3880, 'Europe/Brussels'),
    ('Knokke-Heist', 'SETTLEMENT', 51.3480, 3.2900, 'Europe/Brussels'),
    ('De Haan', 'SETTLEMENT', 51.2740, 3.0340, 'Europe/Brussels'),
    ('Waterloo', 'SETTLEMENT', 50.7150, 4.3990, 'Europe/Brussels'),
    ('Rochefort', 'SETTLEMENT', 50.1600, 5.2220, 'Europe/Brussels'),
    ('Han-sur-Lesse', 'SETTLEMENT', 50.1250, 5.1870, 'Europe/Brussels'),
    ('Bastogne', 'SETTLEMENT', 50.0000, 5.7170, 'Europe/Brussels')
) AS v(original_name, city_type, latitude, longitude, timezone)
JOIN geography.country c ON c.iso_code = 'BE';

INSERT INTO geography.city_translation (city_id, language_code, name)
SELECT ci.id, t.language_code, t.name
FROM (VALUES
    ('Durbuy', 'ru', 'Дюрбюи'),
    ('Durbuy', 'en', 'Durbuy'),
    ('Durbuy', 'kk', 'Дюрбюи'),
    ('Mechelen', 'ru', 'Мехелен'),
    ('Mechelen', 'en', 'Mechelen'),
    ('Mechelen', 'kk', 'Мехелен'),
    ('Ypres', 'ru', 'Ипр'),
    ('Ypres', 'en', 'Ypres'),
    ('Ypres', 'kk', 'Ипр'),
    ('Spa', 'ru', 'Спа'),
    ('Spa', 'en', 'Spa'),
    ('Spa', 'kk', 'Спа'),
    ('Bouillon', 'ru', 'Буйон'),
    ('Bouillon', 'en', 'Bouillon'),
    ('Bouillon', 'kk', 'Буйон'),
    ('Mons', 'ru', 'Монс'),
    ('Mons', 'en', 'Mons'),
    ('Mons', 'kk', 'Монс'),
    ('Tournai', 'ru', 'Турне'),
    ('Tournai', 'en', 'Tournai'),
    ('Tournai', 'kk', 'Турне'),
    ('Knokke-Heist', 'ru', 'Кнокке-Хейст'),
    ('Knokke-Heist', 'en', 'Knokke-Heist'),
    ('Knokke-Heist', 'kk', 'Кнокке-Хейст'),
    ('De Haan', 'ru', 'Де-Хан'),
    ('De Haan', 'en', 'De Haan'),
    ('De Haan', 'kk', 'Де-Хан'),
    ('Waterloo', 'ru', 'Ватерлоо'),
    ('Waterloo', 'en', 'Waterloo'),
    ('Waterloo', 'kk', 'Ватерлоо'),
    ('Rochefort', 'ru', 'Рошфор'),
    ('Rochefort', 'en', 'Rochefort'),
    ('Rochefort', 'kk', 'Рошфор'),
    ('Han-sur-Lesse', 'ru', 'Хан-сюр-Лесс'),
    ('Han-sur-Lesse', 'en', 'Han-sur-Lesse'),
    ('Han-sur-Lesse', 'kk', 'Хан-сюр-Лесс'),
    ('Bastogne', 'ru', 'Бастонь'),
    ('Bastogne', 'en', 'Bastogne'),
    ('Bastogne', 'kk', 'Бастонь')
) AS t(original_name, language_code, name)
JOIN geography.country c ON c.iso_code = 'BE'
JOIN geography.city ci ON ci.country_id = c.id AND ci.original_name = t.original_name;

-- HR
INSERT INTO geography.city (country_id, original_name, city_type, latitude, longitude, timezone)
SELECT c.id, v.original_name, v.city_type, v.latitude, v.longitude, v.timezone
FROM (VALUES
    ('Korčula', 'SETTLEMENT', 42.9600, 17.1350, 'Europe/Zagreb'),
    ('Mljet', 'SETTLEMENT', 42.7500, 17.5330, 'Europe/Zagreb'),
    ('Vis', 'SETTLEMENT', 43.0620, 16.1840, 'Europe/Zagreb'),
    ('Bol', 'SETTLEMENT', 43.2610, 16.6550, 'Europe/Zagreb'),
    ('Skradin', 'SETTLEMENT', 43.8170, 15.9230, 'Europe/Zagreb'),
    ('Trogir', 'SETTLEMENT', 43.5170, 16.2510, 'Europe/Zagreb'),
    ('Makarska', 'SETTLEMENT', 43.2970, 17.0170, 'Europe/Zagreb'),
    ('Motovun', 'SETTLEMENT', 45.3370, 13.8280, 'Europe/Zagreb'),
    ('Opatija', 'SETTLEMENT', 45.3380, 14.3050, 'Europe/Zagreb'),
    ('Cavtat', 'SETTLEMENT', 42.5800, 18.2170, 'Europe/Zagreb'),
    ('Starigrad-Paklenica', 'SETTLEMENT', 44.2900, 15.4400, 'Europe/Zagreb'),
    ('Murter', 'SETTLEMENT', 43.8100, 15.6000, 'Europe/Zagreb'),
    ('Pag', 'SETTLEMENT', 44.4440, 15.0560, 'Europe/Zagreb'),
    ('Krk', 'SETTLEMENT', 45.0260, 14.5750, 'Europe/Zagreb')
) AS v(original_name, city_type, latitude, longitude, timezone)
JOIN geography.country c ON c.iso_code = 'HR';

INSERT INTO geography.city_translation (city_id, language_code, name)
SELECT ci.id, t.language_code, t.name
FROM (VALUES
    ('Korčula', 'ru', 'Корчула'),
    ('Korčula', 'en', 'Korčula'),
    ('Korčula', 'kk', 'Корчула'),
    ('Mljet', 'ru', 'Млет'),
    ('Mljet', 'en', 'Mljet'),
    ('Mljet', 'kk', 'Млет'),
    ('Vis', 'ru', 'Вис'),
    ('Vis', 'en', 'Vis'),
    ('Vis', 'kk', 'Вис'),
    ('Bol', 'ru', 'Бол (остров Брач)'),
    ('Bol', 'en', 'Bol'),
    ('Bol', 'kk', 'Бол (остров Брач)'),
    ('Skradin', 'ru', 'Скрадин (Крка)'),
    ('Skradin', 'en', 'Skradin'),
    ('Skradin', 'kk', 'Скрадин (Крка)'),
    ('Trogir', 'ru', 'Трогир'),
    ('Trogir', 'en', 'Trogir'),
    ('Trogir', 'kk', 'Трогир'),
    ('Makarska', 'ru', 'Макарска'),
    ('Makarska', 'en', 'Makarska'),
    ('Makarska', 'kk', 'Макарска'),
    ('Motovun', 'ru', 'Мотовун'),
    ('Motovun', 'en', 'Motovun'),
    ('Motovun', 'kk', 'Мотовун'),
    ('Opatija', 'ru', 'Опатия'),
    ('Opatija', 'en', 'Opatija'),
    ('Opatija', 'kk', 'Опатия'),
    ('Cavtat', 'ru', 'Цавтат'),
    ('Cavtat', 'en', 'Cavtat'),
    ('Cavtat', 'kk', 'Цавтат'),
    ('Starigrad-Paklenica', 'ru', 'Старигард-Пакленица'),
    ('Starigrad-Paklenica', 'en', 'Starigrad-Paklenica'),
    ('Starigrad-Paklenica', 'kk', 'Старигард-Пакленица'),
    ('Murter', 'ru', 'Муртер (Корнаты)'),
    ('Murter', 'en', 'Murter'),
    ('Murter', 'kk', 'Муртер (Корнаты)'),
    ('Pag', 'ru', 'Паг'),
    ('Pag', 'en', 'Pag'),
    ('Pag', 'kk', 'Паг'),
    ('Krk', 'ru', 'Крк'),
    ('Krk', 'en', 'Krk'),
    ('Krk', 'kk', 'Крк')
) AS t(original_name, language_code, name)
JOIN geography.country c ON c.iso_code = 'HR'
JOIN geography.city ci ON ci.country_id = c.id AND ci.original_name = t.original_name;

-- NO
INSERT INTO geography.city (country_id, original_name, city_type, latitude, longitude, timezone)
SELECT c.id, v.original_name, v.city_type, v.latitude, v.longitude, v.timezone
FROM (VALUES
    ('Geiranger', 'SETTLEMENT', 62.1010, 7.2060, 'Europe/Oslo'),
    ('Flåm', 'SETTLEMENT', 60.8630, 7.1140, 'Europe/Oslo'),
    ('Preikestolen', 'SETTLEMENT', 58.9863, 6.1900, 'Europe/Oslo'),
    ('Odda', 'SETTLEMENT', 60.0690, 6.5470, 'Europe/Oslo'),
    ('Senja', 'SETTLEMENT', 69.3000, 17.5000, 'Europe/Oslo'),
    ('Nordkapp', 'SETTLEMENT', 71.1692, 25.7838, 'Europe/Oslo'),
    ('Longyearbyen', 'SETTLEMENT', 78.2232, 15.6267, 'Arctic/Longyearbyen'),
    ('Lillehammer', 'SETTLEMENT', 61.1153, 10.4662, 'Europe/Oslo'),
    ('Åndalsnes', 'SETTLEMENT', 62.5675, 7.6870, 'Europe/Oslo'),
    ('Henningsvær', 'SETTLEMENT', 68.1530, 14.2030, 'Europe/Oslo'),
    ('Narvik', 'SETTLEMENT', 68.4385, 17.4272, 'Europe/Oslo'),
    ('Alta', 'SETTLEMENT', 69.9689, 23.2717, 'Europe/Oslo'),
    ('Kirkenes', 'SETTLEMENT', 69.7270, 30.0450, 'Europe/Oslo'),
    ('Eidfjord', 'SETTLEMENT', 60.4670, 7.0700, 'Europe/Oslo'),
    ('Røros', 'SETTLEMENT', 62.5740, 11.3860, 'Europe/Oslo'),
    ('Gudvangen', 'SETTLEMENT', 60.8780, 6.8420, 'Europe/Oslo'),
    ('Lom', 'SETTLEMENT', 61.8390, 8.5670, 'Europe/Oslo')
) AS v(original_name, city_type, latitude, longitude, timezone)
JOIN geography.country c ON c.iso_code = 'NO';

INSERT INTO geography.city_translation (city_id, language_code, name)
SELECT ci.id, t.language_code, t.name
FROM (VALUES
    ('Geiranger', 'ru', 'Гейрангер'),
    ('Geiranger', 'en', 'Geiranger'),
    ('Geiranger', 'kk', 'Гейрангер'),
    ('Flåm', 'ru', 'Фломе'),
    ('Flåm', 'en', 'Flåm'),
    ('Flåm', 'kk', 'Фломе'),
    ('Preikestolen', 'ru', 'Прекестулен'),
    ('Preikestolen', 'en', 'Preikestolen'),
    ('Preikestolen', 'kk', 'Прекестулен'),
    ('Odda', 'ru', 'Одда (Трольтунга)'),
    ('Odda', 'en', 'Odda'),
    ('Odda', 'kk', 'Одда (Трольтунга)'),
    ('Senja', 'ru', 'Остров Сенья'),
    ('Senja', 'en', 'Senja'),
    ('Senja', 'kk', 'Остров Сенья'),
    ('Nordkapp', 'ru', 'Нордкап'),
    ('Nordkapp', 'en', 'Nordkapp'),
    ('Nordkapp', 'kk', 'Нордкап'),
    ('Longyearbyen', 'ru', 'Лонгйир (Шпицберген)'),
    ('Longyearbyen', 'en', 'Longyearbyen'),
    ('Longyearbyen', 'kk', 'Лонгйир (Шпицберген)'),
    ('Lillehammer', 'ru', 'Лиллехаммер'),
    ('Lillehammer', 'en', 'Lillehammer'),
    ('Lillehammer', 'kk', 'Лиллехаммер'),
    ('Åndalsnes', 'ru', 'Олесунн-Ондалснес'),
    ('Åndalsnes', 'en', 'Åndalsnes'),
    ('Åndalsnes', 'kk', 'Олесунн-Ондалснес'),
    ('Henningsvær', 'ru', 'Хеннингсвер'),
    ('Henningsvær', 'en', 'Henningsvær'),
    ('Henningsvær', 'kk', 'Хеннингсвер'),
    ('Narvik', 'ru', 'Нарвик'),
    ('Narvik', 'en', 'Narvik'),
    ('Narvik', 'kk', 'Нарвик'),
    ('Alta', 'ru', 'Альта'),
    ('Alta', 'en', 'Alta'),
    ('Alta', 'kk', 'Альта'),
    ('Kirkenes', 'ru', 'Киркенес'),
    ('Kirkenes', 'en', 'Kirkenes'),
    ('Kirkenes', 'kk', 'Киркенес'),
    ('Eidfjord', 'ru', 'Эйдфьорд'),
    ('Eidfjord', 'en', 'Eidfjord'),
    ('Eidfjord', 'kk', 'Эйдфьорд'),
    ('Røros', 'ru', 'Рёрус'),
    ('Røros', 'en', 'Røros'),
    ('Røros', 'kk', 'Рёрус'),
    ('Gudvangen', 'ru', 'Гудванген'),
    ('Gudvangen', 'en', 'Gudvangen'),
    ('Gudvangen', 'kk', 'Гудванген'),
    ('Lom', 'ru', 'Лом (Йотунхеймен)'),
    ('Lom', 'en', 'Lom'),
    ('Lom', 'kk', 'Лом (Йотунхеймен)')
) AS t(original_name, language_code, name)
JOIN geography.country c ON c.iso_code = 'NO'
JOIN geography.city ci ON ci.country_id = c.id AND ci.original_name = t.original_name;

-- DK
INSERT INTO geography.city (country_id, original_name, city_type, latitude, longitude, timezone)
SELECT c.id, v.original_name, v.city_type, v.latitude, v.longitude, v.timezone
FROM (VALUES
    ('Møns Klint', 'SETTLEMENT', 54.9510, 12.5440, 'Europe/Copenhagen'),
    ('Ribe', 'SETTLEMENT', 55.3280, 8.7610, 'Europe/Copenhagen'),
    ('Rønne', 'SETTLEMENT', 55.1000, 14.7000, 'Europe/Copenhagen'),
    ('Svendborg', 'SETTLEMENT', 55.0590, 10.6070, 'Europe/Copenhagen'),
    ('Ærøskøbing', 'SETTLEMENT', 54.8900, 10.4120, 'Europe/Copenhagen'),
    ('Humlebæk', 'SETTLEMENT', 55.9660, 12.5400, 'Europe/Copenhagen'),
    ('Hillerød', 'SETTLEMENT', 55.9270, 12.3010, 'Europe/Copenhagen'),
    ('Nordby', 'SETTLEMENT', 55.4400, 8.4030, 'Europe/Copenhagen'),
    ('Jelling', 'SETTLEMENT', 55.7560, 9.4190, 'Europe/Copenhagen'),
    ('Esbjerg', 'SETTLEMENT', 55.4760, 8.4590, 'Europe/Copenhagen')
) AS v(original_name, city_type, latitude, longitude, timezone)
JOIN geography.country c ON c.iso_code = 'DK';

INSERT INTO geography.city_translation (city_id, language_code, name)
SELECT ci.id, t.language_code, t.name
FROM (VALUES
    ('Møns Klint', 'ru', 'Мёнс-Клинт'),
    ('Møns Klint', 'en', 'Møns Klint'),
    ('Møns Klint', 'kk', 'Мёнс-Клинт'),
    ('Ribe', 'ru', 'Рибе'),
    ('Ribe', 'en', 'Ribe'),
    ('Ribe', 'kk', 'Рибе'),
    ('Rønne', 'ru', 'Рённе (Борнхольм)'),
    ('Rønne', 'en', 'Rønne'),
    ('Rønne', 'kk', 'Рённе (Борнхольм)'),
    ('Svendborg', 'ru', 'Свеннборг'),
    ('Svendborg', 'en', 'Svendborg'),
    ('Svendborg', 'kk', 'Свеннборг'),
    ('Ærøskøbing', 'ru', 'Эрёскёбинг'),
    ('Ærøskøbing', 'en', 'Ærøskøbing'),
    ('Ærøskøbing', 'kk', 'Эрёскёбинг'),
    ('Humlebæk', 'ru', 'Хумлебек (музей Луизиана)'),
    ('Humlebæk', 'en', 'Humlebæk'),
    ('Humlebæk', 'kk', 'Хумлебек (музей Луизиана)'),
    ('Hillerød', 'ru', 'Хиллерёд (Фредериксборг)'),
    ('Hillerød', 'en', 'Hillerød'),
    ('Hillerød', 'kk', 'Хиллерёд (Фредериксборг)'),
    ('Nordby', 'ru', 'Нордбю (остров Фанё)'),
    ('Nordby', 'en', 'Nordby'),
    ('Nordby', 'kk', 'Нордбю (остров Фанё)'),
    ('Jelling', 'ru', 'Еллинг'),
    ('Jelling', 'en', 'Jelling'),
    ('Jelling', 'kk', 'Еллинг'),
    ('Esbjerg', 'ru', 'Эсбьерг'),
    ('Esbjerg', 'en', 'Esbjerg'),
    ('Esbjerg', 'kk', 'Эсбьерг')
) AS t(original_name, language_code, name)
JOIN geography.country c ON c.iso_code = 'DK'
JOIN geography.city ci ON ci.country_id = c.id AND ci.original_name = t.original_name;

-- FI
INSERT INTO geography.city (country_id, original_name, city_type, latitude, longitude, timezone)
SELECT c.id, v.original_name, v.city_type, v.latitude, v.longitude, v.timezone
FROM (VALUES
    ('Saariselkä', 'SETTLEMENT', 68.4150, 27.4170, 'Europe/Helsinki'),
    ('Ylläs', 'SETTLEMENT', 67.5700, 24.1700, 'Europe/Helsinki'),
    ('Kuusamo', 'SETTLEMENT', 66.1650, 29.1500, 'Europe/Helsinki'),
    ('Mariehamn', 'SETTLEMENT', 60.1000, 19.9400, 'Europe/Helsinki'),
    ('Suomenlinna', 'SETTLEMENT', 60.1450, 24.9880, 'Europe/Helsinki'),
    ('Nuuksio', 'SETTLEMENT', 60.3000, 24.5000, 'Europe/Helsinki'),
    ('Koli', 'SETTLEMENT', 63.0950, 29.8030, 'Europe/Helsinki'),
    ('Inari', 'SETTLEMENT', 68.9060, 27.0230, 'Europe/Helsinki'),
    ('Kemi', 'SETTLEMENT', 65.7360, 24.5630, 'Europe/Helsinki'),
    ('Naantali', 'SETTLEMENT', 60.4680, 22.0240, 'Europe/Helsinki'),
    ('Rauma', 'SETTLEMENT', 61.1290, 21.5090, 'Europe/Helsinki'),
    ('Kuopio', 'SETTLEMENT', 62.8924, 27.6770, 'Europe/Helsinki'),
    ('Hanko', 'SETTLEMENT', 59.8230, 22.9510, 'Europe/Helsinki'),
    ('Luosto', 'SETTLEMENT', 67.1670, 26.9000, 'Europe/Helsinki')
) AS v(original_name, city_type, latitude, longitude, timezone)
JOIN geography.country c ON c.iso_code = 'FI';

INSERT INTO geography.city_translation (city_id, language_code, name)
SELECT ci.id, t.language_code, t.name
FROM (VALUES
    ('Saariselkä', 'ru', 'Сааренселькя'),
    ('Saariselkä', 'en', 'Saariselkä'),
    ('Saariselkä', 'kk', 'Сааренселькя'),
    ('Ylläs', 'ru', 'Юллас'),
    ('Ylläs', 'en', 'Ylläs'),
    ('Ylläs', 'kk', 'Юллас'),
    ('Kuusamo', 'ru', 'Куусамо (Рука)'),
    ('Kuusamo', 'en', 'Kuusamo'),
    ('Kuusamo', 'kk', 'Куусамо (Рука)'),
    ('Mariehamn', 'ru', 'Мариехамн (Аландские острова)'),
    ('Mariehamn', 'en', 'Mariehamn'),
    ('Mariehamn', 'kk', 'Мариехамн (Аландские острова)'),
    ('Suomenlinna', 'ru', 'Суоменлинна'),
    ('Suomenlinna', 'en', 'Suomenlinna'),
    ('Suomenlinna', 'kk', 'Суоменлинна'),
    ('Nuuksio', 'ru', 'Нууксио'),
    ('Nuuksio', 'en', 'Nuuksio'),
    ('Nuuksio', 'kk', 'Нууксио'),
    ('Koli', 'ru', 'Коли'),
    ('Koli', 'en', 'Koli'),
    ('Koli', 'kk', 'Коли'),
    ('Inari', 'ru', 'Инари'),
    ('Inari', 'en', 'Inari'),
    ('Inari', 'kk', 'Инари'),
    ('Kemi', 'ru', 'Кеми'),
    ('Kemi', 'en', 'Kemi'),
    ('Kemi', 'kk', 'Кеми'),
    ('Naantali', 'ru', 'Нантали'),
    ('Naantali', 'en', 'Naantali'),
    ('Naantali', 'kk', 'Нантали'),
    ('Rauma', 'ru', 'Раума'),
    ('Rauma', 'en', 'Rauma'),
    ('Rauma', 'kk', 'Раума'),
    ('Kuopio', 'ru', 'Куопио'),
    ('Kuopio', 'en', 'Kuopio'),
    ('Kuopio', 'kk', 'Куопио'),
    ('Hanko', 'ru', 'Ханко'),
    ('Hanko', 'en', 'Hanko'),
    ('Hanko', 'kk', 'Ханко'),
    ('Luosto', 'ru', 'Луосто'),
    ('Luosto', 'en', 'Luosto'),
    ('Luosto', 'kk', 'Луосто')
) AS t(original_name, language_code, name)
JOIN geography.country c ON c.iso_code = 'FI'
JOIN geography.city ci ON ci.country_id = c.id AND ci.original_name = t.original_name;

-- IE
INSERT INTO geography.city (country_id, original_name, city_type, latitude, longitude, timezone)
SELECT c.id, v.original_name, v.city_type, v.latitude, v.longitude, v.timezone
FROM (VALUES
    ('Doolin', 'SETTLEMENT', 52.9715, -9.4309, 'Europe/Dublin'),
    ('Kenmare', 'SETTLEMENT', 51.8800, -9.5800, 'Europe/Dublin'),
    ('Kilronan', 'SETTLEMENT', 53.1180, -9.6670, 'Europe/Dublin'),
    ('Clifden', 'SETTLEMENT', 53.4890, -10.0200, 'Europe/Dublin'),
    ('Glendalough', 'SETTLEMENT', 53.0100, -6.3270, 'Europe/Dublin'),
    ('Kinsale', 'SETTLEMENT', 51.7050, -8.5230, 'Europe/Dublin'),
    ('Blarney', 'SETTLEMENT', 51.9300, -8.5700, 'Europe/Dublin'),
    ('Glencolumbkille', 'SETTLEMENT', 54.7160, -8.7110, 'Europe/Dublin'),
    ('Newgrange', 'SETTLEMENT', 53.6947, -6.4756, 'Europe/Dublin'),
    ('Westport', 'SETTLEMENT', 53.8000, -9.5170, 'Europe/Dublin'),
    ('Howth', 'SETTLEMENT', 53.3880, -6.0660, 'Europe/Dublin'),
    ('Portmagee', 'SETTLEMENT', 51.8900, -10.3600, 'Europe/Dublin'),
    ('Achill Island', 'SETTLEMENT', 53.9690, -10.0000, 'Europe/Dublin')
) AS v(original_name, city_type, latitude, longitude, timezone)
JOIN geography.country c ON c.iso_code = 'IE';

INSERT INTO geography.city_translation (city_id, language_code, name)
SELECT ci.id, t.language_code, t.name
FROM (VALUES
    ('Doolin', 'ru', 'Дулин (Скалы Мохер)'),
    ('Doolin', 'en', 'Doolin'),
    ('Doolin', 'kk', 'Дулин (Скалы Мохер)'),
    ('Kenmare', 'ru', 'Кенмар (Кольцо Керри)'),
    ('Kenmare', 'en', 'Kenmare'),
    ('Kenmare', 'kk', 'Кенмар (Кольцо Керри)'),
    ('Kilronan', 'ru', 'Килронан (острова Аран)'),
    ('Kilronan', 'en', 'Kilronan'),
    ('Kilronan', 'kk', 'Килронан (острова Аран)'),
    ('Clifden', 'ru', 'Клифден (Коннемара)'),
    ('Clifden', 'en', 'Clifden'),
    ('Clifden', 'kk', 'Клифден (Коннемара)'),
    ('Glendalough', 'ru', 'Глендалох'),
    ('Glendalough', 'en', 'Glendalough'),
    ('Glendalough', 'kk', 'Глендалох'),
    ('Kinsale', 'ru', 'Кинсейл'),
    ('Kinsale', 'en', 'Kinsale'),
    ('Kinsale', 'kk', 'Кинсейл'),
    ('Blarney', 'ru', 'Бларни'),
    ('Blarney', 'en', 'Blarney'),
    ('Blarney', 'kk', 'Бларни'),
    ('Glencolumbkille', 'ru', 'Гленколумбкилл'),
    ('Glencolumbkille', 'en', 'Glencolumbkille'),
    ('Glencolumbkille', 'kk', 'Гленколумбкилл'),
    ('Newgrange', 'ru', 'Ньюгрейндж'),
    ('Newgrange', 'en', 'Newgrange'),
    ('Newgrange', 'kk', 'Ньюгрейндж'),
    ('Westport', 'ru', 'Уэстпорт'),
    ('Westport', 'en', 'Westport'),
    ('Westport', 'kk', 'Уэстпорт'),
    ('Howth', 'ru', 'Хоут'),
    ('Howth', 'en', 'Howth'),
    ('Howth', 'kk', 'Хоут'),
    ('Portmagee', 'ru', 'Портмаги (Скеллиг-Майкл)'),
    ('Portmagee', 'en', 'Portmagee'),
    ('Portmagee', 'kk', 'Портмаги (Скеллиг-Майкл)'),
    ('Achill Island', 'ru', 'Остров Эчилл'),
    ('Achill Island', 'en', 'Achill Island'),
    ('Achill Island', 'kk', 'Остров Эчилл')
) AS t(original_name, language_code, name)
JOIN geography.country c ON c.iso_code = 'IE'
JOIN geography.city ci ON ci.country_id = c.id AND ci.original_name = t.original_name;

-- ME
INSERT INTO geography.city (country_id, original_name, city_type, latitude, longitude, timezone)
SELECT c.id, v.original_name, v.city_type, v.latitude, v.longitude, v.timezone
FROM (VALUES
    ('Sveti Stefan', 'SETTLEMENT', 42.2570, 18.8920, 'Europe/Podgorica'),
    ('Perast', 'SETTLEMENT', 42.4870, 18.6990, 'Europe/Podgorica'),
    ('Virpazar', 'SETTLEMENT', 42.2450, 19.0950, 'Europe/Podgorica'),
    ('Ostrog Monastery', 'SETTLEMENT', 42.6750, 19.0310, 'Europe/Podgorica'),
    ('Đurđevića Tara', 'SETTLEMENT', 43.1450, 19.2970, 'Europe/Podgorica'),
    ('Kolašin', 'SETTLEMENT', 42.8230, 19.5230, 'Europe/Podgorica'),
    ('Lovćen', 'SETTLEMENT', 42.4000, 18.8300, 'Europe/Podgorica'),
    ('Bečići', 'SETTLEMENT', 42.2830, 18.8670, 'Europe/Podgorica'),
    ('Petrovac', 'SETTLEMENT', 42.2060, 18.9460, 'Europe/Podgorica'),
    ('Rijeka Crnojevića', 'SETTLEMENT', 42.3590, 19.0170, 'Europe/Podgorica'),
    ('Plav', 'SETTLEMENT', 42.5970, 19.9420, 'Europe/Podgorica'),
    ('Risan', 'SETTLEMENT', 42.5150, 18.7000, 'Europe/Podgorica'),
    ('Dobrota', 'SETTLEMENT', 42.4500, 18.7650, 'Europe/Podgorica')
) AS v(original_name, city_type, latitude, longitude, timezone)
JOIN geography.country c ON c.iso_code = 'ME';

INSERT INTO geography.city_translation (city_id, language_code, name)
SELECT ci.id, t.language_code, t.name
FROM (VALUES
    ('Sveti Stefan', 'ru', 'Свети-Стефан'),
    ('Sveti Stefan', 'en', 'Sveti Stefan'),
    ('Sveti Stefan', 'kk', 'Свети-Стефан'),
    ('Perast', 'ru', 'Пераст'),
    ('Perast', 'en', 'Perast'),
    ('Perast', 'kk', 'Пераст'),
    ('Virpazar', 'ru', 'Вирпазар (Скадарское озеро)'),
    ('Virpazar', 'en', 'Virpazar'),
    ('Virpazar', 'kk', 'Вирпазар (Скадарское озеро)'),
    ('Ostrog Monastery', 'ru', 'Монастырь Острог'),
    ('Ostrog Monastery', 'en', 'Ostrog Monastery'),
    ('Ostrog Monastery', 'kk', 'Монастырь Острог'),
    ('Đurđevića Tara', 'ru', 'Мост Джурджевича на Таре'),
    ('Đurđevića Tara', 'en', 'Đurđevića Tara'),
    ('Đurđevića Tara', 'kk', 'Мост Джурджевича на Таре'),
    ('Kolašin', 'ru', 'Колашин (Биоградска-Гора)'),
    ('Kolašin', 'en', 'Kolašin'),
    ('Kolašin', 'kk', 'Колашин (Биоградска-Гора)'),
    ('Lovćen', 'ru', 'Ловчен'),
    ('Lovćen', 'en', 'Lovćen'),
    ('Lovćen', 'kk', 'Ловчен'),
    ('Bečići', 'ru', 'Бечичи'),
    ('Bečići', 'en', 'Bečići'),
    ('Bečići', 'kk', 'Бечичи'),
    ('Petrovac', 'ru', 'Петровац'),
    ('Petrovac', 'en', 'Petrovac'),
    ('Petrovac', 'kk', 'Петровац'),
    ('Rijeka Crnojevića', 'ru', 'Риека-Црноевича'),
    ('Rijeka Crnojevića', 'en', 'Rijeka Crnojevića'),
    ('Rijeka Crnojevića', 'kk', 'Риека-Црноевича'),
    ('Plav', 'ru', 'Плав'),
    ('Plav', 'en', 'Plav'),
    ('Plav', 'kk', 'Плав'),
    ('Risan', 'ru', 'Рисан'),
    ('Risan', 'en', 'Risan'),
    ('Risan', 'kk', 'Рисан'),
    ('Dobrota', 'ru', 'Доброта'),
    ('Dobrota', 'en', 'Dobrota'),
    ('Dobrota', 'kk', 'Доброта')
) AS t(original_name, language_code, name)
JOIN geography.country c ON c.iso_code = 'ME'
JOIN geography.city ci ON ci.country_id = c.id AND ci.original_name = t.original_name;
