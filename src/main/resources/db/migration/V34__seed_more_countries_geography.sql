-- Seed additional countries (UAE, Vietnam, Thailand, USA, Europe, Russia, Caucasus, Saudi Arabia)
-- with major cities and translations in ru, en, kk.
-- Coordinates are approximate (city centres). kk city names follow the ru (Cyrillic) spelling and may be refined later.

-- United Arab Emirates
INSERT INTO geography.country (iso_code, phone_code, currency) VALUES ('AE', '+971', 'AED');

INSERT INTO geography.country_translation (country_id, language_code, name)
SELECT c.id, t.language_code, t.name
FROM (VALUES
    ('ru', 'ОАЭ'),
    ('en', 'United Arab Emirates'),
    ('kk', 'Біріккен Араб Әмірліктері')
) AS t(language_code, name)
JOIN geography.country c ON c.iso_code = 'AE';

INSERT INTO geography.city (country_id, original_name, city_type, latitude, longitude, timezone)
SELECT c.id, v.original_name, v.city_type, v.latitude, v.longitude, v.timezone
FROM (VALUES
    ('Dubai', 'CITY', 25.2048, 55.2708, 'Asia/Dubai'),
    ('Abu Dhabi', 'CITY', 24.4539, 54.3773, 'Asia/Dubai'),
    ('Sharjah', 'CITY', 25.3463, 55.4209, 'Asia/Dubai'),
    ('Ajman', 'CITY', 25.4052, 55.5136, 'Asia/Dubai'),
    ('Ras Al Khaimah', 'CITY', 25.8007, 55.9762, 'Asia/Dubai'),
    ('Fujairah', 'CITY', 25.1288, 56.3265, 'Asia/Dubai'),
    ('Al Ain', 'CITY', 24.2075, 55.7447, 'Asia/Dubai'),
    ('Umm Al Quwain', 'CITY', 25.5647, 55.5552, 'Asia/Dubai')
) AS v(original_name, city_type, latitude, longitude, timezone)
JOIN geography.country c ON c.iso_code = 'AE';

INSERT INTO geography.city_translation (city_id, language_code, name)
SELECT ci.id, t.language_code, t.name
FROM (VALUES
    ('Dubai', 'ru', 'Дубай'),
    ('Dubai', 'en', 'Dubai'),
    ('Dubai', 'kk', 'Дубай'),
    ('Abu Dhabi', 'ru', 'Абу-Даби'),
    ('Abu Dhabi', 'en', 'Abu Dhabi'),
    ('Abu Dhabi', 'kk', 'Абу-Даби'),
    ('Sharjah', 'ru', 'Шарджа'),
    ('Sharjah', 'en', 'Sharjah'),
    ('Sharjah', 'kk', 'Шарджа'),
    ('Ajman', 'ru', 'Аджман'),
    ('Ajman', 'en', 'Ajman'),
    ('Ajman', 'kk', 'Аджман'),
    ('Ras Al Khaimah', 'ru', 'Рас-эль-Хайма'),
    ('Ras Al Khaimah', 'en', 'Ras Al Khaimah'),
    ('Ras Al Khaimah', 'kk', 'Рас-эль-Хайма'),
    ('Fujairah', 'ru', 'Фуджейра'),
    ('Fujairah', 'en', 'Fujairah'),
    ('Fujairah', 'kk', 'Фуджейра'),
    ('Al Ain', 'ru', 'Эль-Айн'),
    ('Al Ain', 'en', 'Al Ain'),
    ('Al Ain', 'kk', 'Эль-Айн'),
    ('Umm Al Quwain', 'ru', 'Умм-эль-Кайвайн'),
    ('Umm Al Quwain', 'en', 'Umm Al Quwain'),
    ('Umm Al Quwain', 'kk', 'Умм-эль-Кайвайн')
) AS t(original_name, language_code, name)
JOIN geography.country c ON c.iso_code = 'AE'
JOIN geography.city ci ON ci.country_id = c.id AND ci.original_name = t.original_name;

-- Vietnam
INSERT INTO geography.country (iso_code, phone_code, currency) VALUES ('VN', '+84', 'VND');

INSERT INTO geography.country_translation (country_id, language_code, name)
SELECT c.id, t.language_code, t.name
FROM (VALUES
    ('ru', 'Вьетнам'),
    ('en', 'Vietnam'),
    ('kk', 'Вьетнам')
) AS t(language_code, name)
JOIN geography.country c ON c.iso_code = 'VN';

INSERT INTO geography.city (country_id, original_name, city_type, latitude, longitude, timezone)
SELECT c.id, v.original_name, v.city_type, v.latitude, v.longitude, v.timezone
FROM (VALUES
    ('Hanoi', 'CITY', 21.0278, 105.8342, 'Asia/Ho_Chi_Minh'),
    ('Ho Chi Minh City', 'CITY', 10.8231, 106.6297, 'Asia/Ho_Chi_Minh'),
    ('Da Nang', 'CITY', 16.0544, 108.2022, 'Asia/Ho_Chi_Minh'),
    ('Nha Trang', 'CITY', 12.2388, 109.1967, 'Asia/Ho_Chi_Minh'),
    ('Hoi An', 'CITY', 15.8801, 108.3380, 'Asia/Ho_Chi_Minh'),
    ('Hue', 'CITY', 16.4637, 107.5909, 'Asia/Ho_Chi_Minh'),
    ('Phu Quoc', 'CITY', 10.2899, 103.9840, 'Asia/Ho_Chi_Minh'),
    ('Da Lat', 'CITY', 11.9404, 108.4583, 'Asia/Ho_Chi_Minh'),
    ('Hai Phong', 'CITY', 20.8449, 106.6881, 'Asia/Ho_Chi_Minh'),
    ('Ha Long', 'CITY', 20.9101, 107.1839, 'Asia/Ho_Chi_Minh'),
    ('Sa Pa', 'CITY', 22.3363, 103.8438, 'Asia/Ho_Chi_Minh'),
    ('Mui Ne', 'CITY', 10.9333, 108.2833, 'Asia/Ho_Chi_Minh'),
    ('Vung Tau', 'CITY', 10.3460, 107.0843, 'Asia/Ho_Chi_Minh')
) AS v(original_name, city_type, latitude, longitude, timezone)
JOIN geography.country c ON c.iso_code = 'VN';

INSERT INTO geography.city_translation (city_id, language_code, name)
SELECT ci.id, t.language_code, t.name
FROM (VALUES
    ('Hanoi', 'ru', 'Ханой'),
    ('Hanoi', 'en', 'Hanoi'),
    ('Hanoi', 'kk', 'Ханой'),
    ('Ho Chi Minh City', 'ru', 'Хошимин'),
    ('Ho Chi Minh City', 'en', 'Ho Chi Minh City'),
    ('Ho Chi Minh City', 'kk', 'Хошимин'),
    ('Da Nang', 'ru', 'Дананг'),
    ('Da Nang', 'en', 'Da Nang'),
    ('Da Nang', 'kk', 'Дананг'),
    ('Nha Trang', 'ru', 'Нячанг'),
    ('Nha Trang', 'en', 'Nha Trang'),
    ('Nha Trang', 'kk', 'Нячанг'),
    ('Hoi An', 'ru', 'Хойан'),
    ('Hoi An', 'en', 'Hoi An'),
    ('Hoi An', 'kk', 'Хойан'),
    ('Hue', 'ru', 'Хюэ'),
    ('Hue', 'en', 'Hue'),
    ('Hue', 'kk', 'Хюэ'),
    ('Phu Quoc', 'ru', 'Фукуок'),
    ('Phu Quoc', 'en', 'Phu Quoc'),
    ('Phu Quoc', 'kk', 'Фукуок'),
    ('Da Lat', 'ru', 'Далат'),
    ('Da Lat', 'en', 'Da Lat'),
    ('Da Lat', 'kk', 'Далат'),
    ('Hai Phong', 'ru', 'Хайфон'),
    ('Hai Phong', 'en', 'Hai Phong'),
    ('Hai Phong', 'kk', 'Хайфон'),
    ('Ha Long', 'ru', 'Халонг'),
    ('Ha Long', 'en', 'Ha Long'),
    ('Ha Long', 'kk', 'Халонг'),
    ('Sa Pa', 'ru', 'Сапа'),
    ('Sa Pa', 'en', 'Sa Pa'),
    ('Sa Pa', 'kk', 'Сапа'),
    ('Mui Ne', 'ru', 'Муйне'),
    ('Mui Ne', 'en', 'Mui Ne'),
    ('Mui Ne', 'kk', 'Муйне'),
    ('Vung Tau', 'ru', 'Вунгтау'),
    ('Vung Tau', 'en', 'Vung Tau'),
    ('Vung Tau', 'kk', 'Вунгтау')
) AS t(original_name, language_code, name)
JOIN geography.country c ON c.iso_code = 'VN'
JOIN geography.city ci ON ci.country_id = c.id AND ci.original_name = t.original_name;

-- Thailand
INSERT INTO geography.country (iso_code, phone_code, currency) VALUES ('TH', '+66', 'THB');

INSERT INTO geography.country_translation (country_id, language_code, name)
SELECT c.id, t.language_code, t.name
FROM (VALUES
    ('ru', 'Таиланд'),
    ('en', 'Thailand'),
    ('kk', 'Тайланд')
) AS t(language_code, name)
JOIN geography.country c ON c.iso_code = 'TH';

INSERT INTO geography.city (country_id, original_name, city_type, latitude, longitude, timezone)
SELECT c.id, v.original_name, v.city_type, v.latitude, v.longitude, v.timezone
FROM (VALUES
    ('Bangkok', 'CITY', 13.7563, 100.5018, 'Asia/Bangkok'),
    ('Phuket', 'CITY', 7.8804, 98.3923, 'Asia/Bangkok'),
    ('Pattaya', 'CITY', 12.9236, 100.8825, 'Asia/Bangkok'),
    ('Chiang Mai', 'CITY', 18.7883, 98.9853, 'Asia/Bangkok'),
    ('Krabi', 'CITY', 8.0863, 98.9063, 'Asia/Bangkok'),
    ('Koh Samui', 'CITY', 9.5120, 100.0136, 'Asia/Bangkok'),
    ('Hua Hin', 'CITY', 12.5684, 99.9577, 'Asia/Bangkok'),
    ('Chiang Rai', 'CITY', 19.9105, 99.8406, 'Asia/Bangkok'),
    ('Ayutthaya', 'CITY', 14.3532, 100.5689, 'Asia/Bangkok'),
    ('Koh Phangan', 'CITY', 9.7500, 100.0333, 'Asia/Bangkok'),
    ('Koh Tao', 'CITY', 10.0956, 99.8403, 'Asia/Bangkok'),
    ('Kanchanaburi', 'CITY', 14.0228, 99.5328, 'Asia/Bangkok'),
    ('Pai', 'CITY', 19.3583, 98.4408, 'Asia/Bangkok')
) AS v(original_name, city_type, latitude, longitude, timezone)
JOIN geography.country c ON c.iso_code = 'TH';

INSERT INTO geography.city_translation (city_id, language_code, name)
SELECT ci.id, t.language_code, t.name
FROM (VALUES
    ('Bangkok', 'ru', 'Бангкок'),
    ('Bangkok', 'en', 'Bangkok'),
    ('Bangkok', 'kk', 'Бангкок'),
    ('Phuket', 'ru', 'Пхукет'),
    ('Phuket', 'en', 'Phuket'),
    ('Phuket', 'kk', 'Пхукет'),
    ('Pattaya', 'ru', 'Паттайя'),
    ('Pattaya', 'en', 'Pattaya'),
    ('Pattaya', 'kk', 'Паттайя'),
    ('Chiang Mai', 'ru', 'Чиангмай'),
    ('Chiang Mai', 'en', 'Chiang Mai'),
    ('Chiang Mai', 'kk', 'Чиангмай'),
    ('Krabi', 'ru', 'Краби'),
    ('Krabi', 'en', 'Krabi'),
    ('Krabi', 'kk', 'Краби'),
    ('Koh Samui', 'ru', 'Самуи'),
    ('Koh Samui', 'en', 'Koh Samui'),
    ('Koh Samui', 'kk', 'Самуи'),
    ('Hua Hin', 'ru', 'Хуахин'),
    ('Hua Hin', 'en', 'Hua Hin'),
    ('Hua Hin', 'kk', 'Хуахин'),
    ('Chiang Rai', 'ru', 'Чианграй'),
    ('Chiang Rai', 'en', 'Chiang Rai'),
    ('Chiang Rai', 'kk', 'Чианграй'),
    ('Ayutthaya', 'ru', 'Аюттхая'),
    ('Ayutthaya', 'en', 'Ayutthaya'),
    ('Ayutthaya', 'kk', 'Аюттхая'),
    ('Koh Phangan', 'ru', 'Пханган'),
    ('Koh Phangan', 'en', 'Koh Phangan'),
    ('Koh Phangan', 'kk', 'Пханган'),
    ('Koh Tao', 'ru', 'Ко Тао'),
    ('Koh Tao', 'en', 'Koh Tao'),
    ('Koh Tao', 'kk', 'Ко Тао'),
    ('Kanchanaburi', 'ru', 'Канчанабури'),
    ('Kanchanaburi', 'en', 'Kanchanaburi'),
    ('Kanchanaburi', 'kk', 'Канчанабури'),
    ('Pai', 'ru', 'Пай'),
    ('Pai', 'en', 'Pai'),
    ('Pai', 'kk', 'Пай')
) AS t(original_name, language_code, name)
JOIN geography.country c ON c.iso_code = 'TH'
JOIN geography.city ci ON ci.country_id = c.id AND ci.original_name = t.original_name;

-- United States
INSERT INTO geography.country (iso_code, phone_code, currency) VALUES ('US', '+1', 'USD');

INSERT INTO geography.country_translation (country_id, language_code, name)
SELECT c.id, t.language_code, t.name
FROM (VALUES
    ('ru', 'США'),
    ('en', 'United States'),
    ('kk', 'АҚШ')
) AS t(language_code, name)
JOIN geography.country c ON c.iso_code = 'US';

INSERT INTO geography.city (country_id, original_name, city_type, latitude, longitude, timezone)
SELECT c.id, v.original_name, v.city_type, v.latitude, v.longitude, v.timezone
FROM (VALUES
    ('New York', 'CITY', 40.7128, -74.0060, 'America/New_York'),
    ('Los Angeles', 'CITY', 34.0522, -118.2437, 'America/Los_Angeles'),
    ('San Francisco', 'CITY', 37.7749, -122.4194, 'America/Los_Angeles'),
    ('Las Vegas', 'CITY', 36.1699, -115.1398, 'America/Los_Angeles'),
    ('Miami', 'CITY', 25.7617, -80.1918, 'America/New_York'),
    ('Chicago', 'CITY', 41.8781, -87.6298, 'America/Chicago'),
    ('Washington', 'CITY', 38.9072, -77.0369, 'America/New_York'),
    ('Boston', 'CITY', 42.3601, -71.0589, 'America/New_York'),
    ('Seattle', 'CITY', 47.6062, -122.3321, 'America/Los_Angeles'),
    ('San Diego', 'CITY', 32.7157, -117.1611, 'America/Los_Angeles'),
    ('Orlando', 'CITY', 28.5383, -81.3792, 'America/New_York'),
    ('New Orleans', 'CITY', 29.9511, -90.0715, 'America/Chicago'),
    ('Honolulu', 'CITY', 21.3099, -157.8581, 'Pacific/Honolulu'),
    ('Houston', 'CITY', 29.7604, -95.3698, 'America/Chicago'),
    ('Denver', 'CITY', 39.7392, -104.9903, 'America/Denver'),
    ('Philadelphia', 'CITY', 39.9526, -75.1652, 'America/New_York')
) AS v(original_name, city_type, latitude, longitude, timezone)
JOIN geography.country c ON c.iso_code = 'US';

INSERT INTO geography.city_translation (city_id, language_code, name)
SELECT ci.id, t.language_code, t.name
FROM (VALUES
    ('New York', 'ru', 'Нью-Йорк'),
    ('New York', 'en', 'New York'),
    ('New York', 'kk', 'Нью-Йорк'),
    ('Los Angeles', 'ru', 'Лос-Анджелес'),
    ('Los Angeles', 'en', 'Los Angeles'),
    ('Los Angeles', 'kk', 'Лос-Анджелес'),
    ('San Francisco', 'ru', 'Сан-Франциско'),
    ('San Francisco', 'en', 'San Francisco'),
    ('San Francisco', 'kk', 'Сан-Франциско'),
    ('Las Vegas', 'ru', 'Лас-Вегас'),
    ('Las Vegas', 'en', 'Las Vegas'),
    ('Las Vegas', 'kk', 'Лас-Вегас'),
    ('Miami', 'ru', 'Майами'),
    ('Miami', 'en', 'Miami'),
    ('Miami', 'kk', 'Майами'),
    ('Chicago', 'ru', 'Чикаго'),
    ('Chicago', 'en', 'Chicago'),
    ('Chicago', 'kk', 'Чикаго'),
    ('Washington', 'ru', 'Вашингтон'),
    ('Washington', 'en', 'Washington'),
    ('Washington', 'kk', 'Вашингтон'),
    ('Boston', 'ru', 'Бостон'),
    ('Boston', 'en', 'Boston'),
    ('Boston', 'kk', 'Бостон'),
    ('Seattle', 'ru', 'Сиэтл'),
    ('Seattle', 'en', 'Seattle'),
    ('Seattle', 'kk', 'Сиэтл'),
    ('San Diego', 'ru', 'Сан-Диего'),
    ('San Diego', 'en', 'San Diego'),
    ('San Diego', 'kk', 'Сан-Диего'),
    ('Orlando', 'ru', 'Орландо'),
    ('Orlando', 'en', 'Orlando'),
    ('Orlando', 'kk', 'Орландо'),
    ('New Orleans', 'ru', 'Новый Орлеан'),
    ('New Orleans', 'en', 'New Orleans'),
    ('New Orleans', 'kk', 'Новый Орлеан'),
    ('Honolulu', 'ru', 'Гонолулу'),
    ('Honolulu', 'en', 'Honolulu'),
    ('Honolulu', 'kk', 'Гонолулу'),
    ('Houston', 'ru', 'Хьюстон'),
    ('Houston', 'en', 'Houston'),
    ('Houston', 'kk', 'Хьюстон'),
    ('Denver', 'ru', 'Денвер'),
    ('Denver', 'en', 'Denver'),
    ('Denver', 'kk', 'Денвер'),
    ('Philadelphia', 'ru', 'Филадельфия'),
    ('Philadelphia', 'en', 'Philadelphia'),
    ('Philadelphia', 'kk', 'Филадельфия')
) AS t(original_name, language_code, name)
JOIN geography.country c ON c.iso_code = 'US'
JOIN geography.city ci ON ci.country_id = c.id AND ci.original_name = t.original_name;

-- France
INSERT INTO geography.country (iso_code, phone_code, currency) VALUES ('FR', '+33', 'EUR');

INSERT INTO geography.country_translation (country_id, language_code, name)
SELECT c.id, t.language_code, t.name
FROM (VALUES
    ('ru', 'Франция'),
    ('en', 'France'),
    ('kk', 'Франция')
) AS t(language_code, name)
JOIN geography.country c ON c.iso_code = 'FR';

INSERT INTO geography.city (country_id, original_name, city_type, latitude, longitude, timezone)
SELECT c.id, v.original_name, v.city_type, v.latitude, v.longitude, v.timezone
FROM (VALUES
    ('Paris', 'CITY', 48.8566, 2.3522, 'Europe/Paris'),
    ('Nice', 'CITY', 43.7102, 7.2620, 'Europe/Paris'),
    ('Marseille', 'CITY', 43.2965, 5.3698, 'Europe/Paris'),
    ('Lyon', 'CITY', 45.7640, 4.8357, 'Europe/Paris'),
    ('Bordeaux', 'CITY', 44.8378, -0.5792, 'Europe/Paris'),
    ('Toulouse', 'CITY', 43.6047, 1.4442, 'Europe/Paris'),
    ('Strasbourg', 'CITY', 48.5734, 7.7521, 'Europe/Paris'),
    ('Cannes', 'CITY', 43.5528, 7.0174, 'Europe/Paris'),
    ('Lille', 'CITY', 50.6292, 3.0573, 'Europe/Paris'),
    ('Nantes', 'CITY', 47.2184, -1.5536, 'Europe/Paris'),
    ('Montpellier', 'CITY', 43.6108, 3.8767, 'Europe/Paris'),
    ('Avignon', 'CITY', 43.9493, 4.8055, 'Europe/Paris'),
    ('Chamonix', 'CITY', 45.9237, 6.8694, 'Europe/Paris'),
    ('Saint-Tropez', 'CITY', 43.2677, 6.6407, 'Europe/Paris'),
    ('Versailles', 'CITY', 48.8049, 2.1204, 'Europe/Paris')
) AS v(original_name, city_type, latitude, longitude, timezone)
JOIN geography.country c ON c.iso_code = 'FR';

INSERT INTO geography.city_translation (city_id, language_code, name)
SELECT ci.id, t.language_code, t.name
FROM (VALUES
    ('Paris', 'ru', 'Париж'),
    ('Paris', 'en', 'Paris'),
    ('Paris', 'kk', 'Париж'),
    ('Nice', 'ru', 'Ницца'),
    ('Nice', 'en', 'Nice'),
    ('Nice', 'kk', 'Ницца'),
    ('Marseille', 'ru', 'Марсель'),
    ('Marseille', 'en', 'Marseille'),
    ('Marseille', 'kk', 'Марсель'),
    ('Lyon', 'ru', 'Лион'),
    ('Lyon', 'en', 'Lyon'),
    ('Lyon', 'kk', 'Лион'),
    ('Bordeaux', 'ru', 'Бордо'),
    ('Bordeaux', 'en', 'Bordeaux'),
    ('Bordeaux', 'kk', 'Бордо'),
    ('Toulouse', 'ru', 'Тулуза'),
    ('Toulouse', 'en', 'Toulouse'),
    ('Toulouse', 'kk', 'Тулуза'),
    ('Strasbourg', 'ru', 'Страсбург'),
    ('Strasbourg', 'en', 'Strasbourg'),
    ('Strasbourg', 'kk', 'Страсбург'),
    ('Cannes', 'ru', 'Канны'),
    ('Cannes', 'en', 'Cannes'),
    ('Cannes', 'kk', 'Канны'),
    ('Lille', 'ru', 'Лилль'),
    ('Lille', 'en', 'Lille'),
    ('Lille', 'kk', 'Лилль'),
    ('Nantes', 'ru', 'Нант'),
    ('Nantes', 'en', 'Nantes'),
    ('Nantes', 'kk', 'Нант'),
    ('Montpellier', 'ru', 'Монпелье'),
    ('Montpellier', 'en', 'Montpellier'),
    ('Montpellier', 'kk', 'Монпелье'),
    ('Avignon', 'ru', 'Авиньон'),
    ('Avignon', 'en', 'Avignon'),
    ('Avignon', 'kk', 'Авиньон'),
    ('Chamonix', 'ru', 'Шамони'),
    ('Chamonix', 'en', 'Chamonix'),
    ('Chamonix', 'kk', 'Шамони'),
    ('Saint-Tropez', 'ru', 'Сен-Тропе'),
    ('Saint-Tropez', 'en', 'Saint-Tropez'),
    ('Saint-Tropez', 'kk', 'Сен-Тропе'),
    ('Versailles', 'ru', 'Версаль'),
    ('Versailles', 'en', 'Versailles'),
    ('Versailles', 'kk', 'Версаль')
) AS t(original_name, language_code, name)
JOIN geography.country c ON c.iso_code = 'FR'
JOIN geography.city ci ON ci.country_id = c.id AND ci.original_name = t.original_name;

-- Italy
INSERT INTO geography.country (iso_code, phone_code, currency) VALUES ('IT', '+39', 'EUR');

INSERT INTO geography.country_translation (country_id, language_code, name)
SELECT c.id, t.language_code, t.name
FROM (VALUES
    ('ru', 'Италия'),
    ('en', 'Italy'),
    ('kk', 'Италия')
) AS t(language_code, name)
JOIN geography.country c ON c.iso_code = 'IT';

INSERT INTO geography.city (country_id, original_name, city_type, latitude, longitude, timezone)
SELECT c.id, v.original_name, v.city_type, v.latitude, v.longitude, v.timezone
FROM (VALUES
    ('Rome', 'CITY', 41.9028, 12.4964, 'Europe/Rome'),
    ('Milan', 'CITY', 45.4642, 9.1900, 'Europe/Rome'),
    ('Venice', 'CITY', 45.4408, 12.3155, 'Europe/Rome'),
    ('Florence', 'CITY', 43.7696, 11.2558, 'Europe/Rome'),
    ('Naples', 'CITY', 40.8518, 14.2681, 'Europe/Rome'),
    ('Turin', 'CITY', 45.0703, 7.6869, 'Europe/Rome'),
    ('Bologna', 'CITY', 44.4949, 11.3426, 'Europe/Rome'),
    ('Verona', 'CITY', 45.4384, 10.9916, 'Europe/Rome'),
    ('Pisa', 'CITY', 43.7228, 10.4017, 'Europe/Rome'),
    ('Genoa', 'CITY', 44.4056, 8.9463, 'Europe/Rome'),
    ('Palermo', 'CITY', 38.1157, 13.3615, 'Europe/Rome'),
    ('Catania', 'CITY', 37.5079, 15.0830, 'Europe/Rome'),
    ('Bari', 'CITY', 41.1171, 16.8719, 'Europe/Rome'),
    ('Siena', 'CITY', 43.3188, 11.3308, 'Europe/Rome'),
    ('Como', 'CITY', 45.8081, 9.0852, 'Europe/Rome'),
    ('Sorrento', 'CITY', 40.6263, 14.3758, 'Europe/Rome'),
    ('Cagliari', 'CITY', 39.2238, 9.1217, 'Europe/Rome')
) AS v(original_name, city_type, latitude, longitude, timezone)
JOIN geography.country c ON c.iso_code = 'IT';

INSERT INTO geography.city_translation (city_id, language_code, name)
SELECT ci.id, t.language_code, t.name
FROM (VALUES
    ('Rome', 'ru', 'Рим'),
    ('Rome', 'en', 'Rome'),
    ('Rome', 'kk', 'Рим'),
    ('Milan', 'ru', 'Милан'),
    ('Milan', 'en', 'Milan'),
    ('Milan', 'kk', 'Милан'),
    ('Venice', 'ru', 'Венеция'),
    ('Venice', 'en', 'Venice'),
    ('Venice', 'kk', 'Венеция'),
    ('Florence', 'ru', 'Флоренция'),
    ('Florence', 'en', 'Florence'),
    ('Florence', 'kk', 'Флоренция'),
    ('Naples', 'ru', 'Неаполь'),
    ('Naples', 'en', 'Naples'),
    ('Naples', 'kk', 'Неаполь'),
    ('Turin', 'ru', 'Турин'),
    ('Turin', 'en', 'Turin'),
    ('Turin', 'kk', 'Турин'),
    ('Bologna', 'ru', 'Болонья'),
    ('Bologna', 'en', 'Bologna'),
    ('Bologna', 'kk', 'Болонья'),
    ('Verona', 'ru', 'Верона'),
    ('Verona', 'en', 'Verona'),
    ('Verona', 'kk', 'Верона'),
    ('Pisa', 'ru', 'Пиза'),
    ('Pisa', 'en', 'Pisa'),
    ('Pisa', 'kk', 'Пиза'),
    ('Genoa', 'ru', 'Генуя'),
    ('Genoa', 'en', 'Genoa'),
    ('Genoa', 'kk', 'Генуя'),
    ('Palermo', 'ru', 'Палермо'),
    ('Palermo', 'en', 'Palermo'),
    ('Palermo', 'kk', 'Палермо'),
    ('Catania', 'ru', 'Катания'),
    ('Catania', 'en', 'Catania'),
    ('Catania', 'kk', 'Катания'),
    ('Bari', 'ru', 'Бари'),
    ('Bari', 'en', 'Bari'),
    ('Bari', 'kk', 'Бари'),
    ('Siena', 'ru', 'Сиена'),
    ('Siena', 'en', 'Siena'),
    ('Siena', 'kk', 'Сиена'),
    ('Como', 'ru', 'Комо'),
    ('Como', 'en', 'Como'),
    ('Como', 'kk', 'Комо'),
    ('Sorrento', 'ru', 'Сорренто'),
    ('Sorrento', 'en', 'Sorrento'),
    ('Sorrento', 'kk', 'Сорренто'),
    ('Cagliari', 'ru', 'Кальяри'),
    ('Cagliari', 'en', 'Cagliari'),
    ('Cagliari', 'kk', 'Кальяри')
) AS t(original_name, language_code, name)
JOIN geography.country c ON c.iso_code = 'IT'
JOIN geography.city ci ON ci.country_id = c.id AND ci.original_name = t.original_name;

-- United Kingdom
INSERT INTO geography.country (iso_code, phone_code, currency) VALUES ('GB', '+44', 'GBP');

INSERT INTO geography.country_translation (country_id, language_code, name)
SELECT c.id, t.language_code, t.name
FROM (VALUES
    ('ru', 'Великобритания'),
    ('en', 'United Kingdom'),
    ('kk', 'Ұлыбритания')
) AS t(language_code, name)
JOIN geography.country c ON c.iso_code = 'GB';

INSERT INTO geography.city (country_id, original_name, city_type, latitude, longitude, timezone)
SELECT c.id, v.original_name, v.city_type, v.latitude, v.longitude, v.timezone
FROM (VALUES
    ('London', 'CITY', 51.5074, -0.1278, 'Europe/London'),
    ('Edinburgh', 'CITY', 55.9533, -3.1883, 'Europe/London'),
    ('Manchester', 'CITY', 53.4808, -2.2426, 'Europe/London'),
    ('Liverpool', 'CITY', 53.4084, -2.9916, 'Europe/London'),
    ('Birmingham', 'CITY', 52.4862, -1.8904, 'Europe/London'),
    ('Glasgow', 'CITY', 55.8642, -4.2518, 'Europe/London'),
    ('Oxford', 'CITY', 51.7520, -1.2577, 'Europe/London'),
    ('Cambridge', 'CITY', 52.2053, 0.1218, 'Europe/London'),
    ('Bath', 'CITY', 51.3811, -2.3590, 'Europe/London'),
    ('York', 'CITY', 53.9591, -1.0815, 'Europe/London'),
    ('Brighton', 'CITY', 50.8225, -0.1372, 'Europe/London'),
    ('Cardiff', 'CITY', 51.4816, -3.1791, 'Europe/London'),
    ('Belfast', 'CITY', 54.5973, -5.9301, 'Europe/London'),
    ('Bristol', 'CITY', 51.4545, -2.5879, 'Europe/London'),
    ('Leeds', 'CITY', 53.8008, -1.5491, 'Europe/London')
) AS v(original_name, city_type, latitude, longitude, timezone)
JOIN geography.country c ON c.iso_code = 'GB';

INSERT INTO geography.city_translation (city_id, language_code, name)
SELECT ci.id, t.language_code, t.name
FROM (VALUES
    ('London', 'ru', 'Лондон'),
    ('London', 'en', 'London'),
    ('London', 'kk', 'Лондон'),
    ('Edinburgh', 'ru', 'Эдинбург'),
    ('Edinburgh', 'en', 'Edinburgh'),
    ('Edinburgh', 'kk', 'Эдинбург'),
    ('Manchester', 'ru', 'Манчестер'),
    ('Manchester', 'en', 'Manchester'),
    ('Manchester', 'kk', 'Манчестер'),
    ('Liverpool', 'ru', 'Ливерпуль'),
    ('Liverpool', 'en', 'Liverpool'),
    ('Liverpool', 'kk', 'Ливерпуль'),
    ('Birmingham', 'ru', 'Бирмингем'),
    ('Birmingham', 'en', 'Birmingham'),
    ('Birmingham', 'kk', 'Бирмингем'),
    ('Glasgow', 'ru', 'Глазго'),
    ('Glasgow', 'en', 'Glasgow'),
    ('Glasgow', 'kk', 'Глазго'),
    ('Oxford', 'ru', 'Оксфорд'),
    ('Oxford', 'en', 'Oxford'),
    ('Oxford', 'kk', 'Оксфорд'),
    ('Cambridge', 'ru', 'Кембридж'),
    ('Cambridge', 'en', 'Cambridge'),
    ('Cambridge', 'kk', 'Кембридж'),
    ('Bath', 'ru', 'Бат'),
    ('Bath', 'en', 'Bath'),
    ('Bath', 'kk', 'Бат'),
    ('York', 'ru', 'Йорк'),
    ('York', 'en', 'York'),
    ('York', 'kk', 'Йорк'),
    ('Brighton', 'ru', 'Брайтон'),
    ('Brighton', 'en', 'Brighton'),
    ('Brighton', 'kk', 'Брайтон'),
    ('Cardiff', 'ru', 'Кардифф'),
    ('Cardiff', 'en', 'Cardiff'),
    ('Cardiff', 'kk', 'Кардифф'),
    ('Belfast', 'ru', 'Белфаст'),
    ('Belfast', 'en', 'Belfast'),
    ('Belfast', 'kk', 'Белфаст'),
    ('Bristol', 'ru', 'Бристоль'),
    ('Bristol', 'en', 'Bristol'),
    ('Bristol', 'kk', 'Бристоль'),
    ('Leeds', 'ru', 'Лидс'),
    ('Leeds', 'en', 'Leeds'),
    ('Leeds', 'kk', 'Лидс')
) AS t(original_name, language_code, name)
JOIN geography.country c ON c.iso_code = 'GB'
JOIN geography.city ci ON ci.country_id = c.id AND ci.original_name = t.original_name;

-- Germany
INSERT INTO geography.country (iso_code, phone_code, currency) VALUES ('DE', '+49', 'EUR');

INSERT INTO geography.country_translation (country_id, language_code, name)
SELECT c.id, t.language_code, t.name
FROM (VALUES
    ('ru', 'Германия'),
    ('en', 'Germany'),
    ('kk', 'Германия')
) AS t(language_code, name)
JOIN geography.country c ON c.iso_code = 'DE';

INSERT INTO geography.city (country_id, original_name, city_type, latitude, longitude, timezone)
SELECT c.id, v.original_name, v.city_type, v.latitude, v.longitude, v.timezone
FROM (VALUES
    ('Berlin', 'CITY', 52.5200, 13.4050, 'Europe/Berlin'),
    ('Munich', 'CITY', 48.1351, 11.5820, 'Europe/Berlin'),
    ('Hamburg', 'CITY', 53.5511, 9.9937, 'Europe/Berlin'),
    ('Frankfurt', 'CITY', 50.1109, 8.6821, 'Europe/Berlin'),
    ('Cologne', 'CITY', 50.9375, 6.9603, 'Europe/Berlin'),
    ('Düsseldorf', 'CITY', 51.2277, 6.7735, 'Europe/Berlin'),
    ('Stuttgart', 'CITY', 48.7758, 9.1829, 'Europe/Berlin'),
    ('Dresden', 'CITY', 51.0504, 13.7373, 'Europe/Berlin'),
    ('Leipzig', 'CITY', 51.3397, 12.3731, 'Europe/Berlin'),
    ('Nuremberg', 'CITY', 49.4521, 11.0767, 'Europe/Berlin'),
    ('Heidelberg', 'CITY', 49.3988, 8.6724, 'Europe/Berlin'),
    ('Bremen', 'CITY', 53.0793, 8.8017, 'Europe/Berlin'),
    ('Hanover', 'CITY', 52.3759, 9.7320, 'Europe/Berlin'),
    ('Freiburg', 'CITY', 47.9990, 7.8421, 'Europe/Berlin'),
    ('Garmisch-Partenkirchen', 'CITY', 47.4920, 11.0950, 'Europe/Berlin')
) AS v(original_name, city_type, latitude, longitude, timezone)
JOIN geography.country c ON c.iso_code = 'DE';

INSERT INTO geography.city_translation (city_id, language_code, name)
SELECT ci.id, t.language_code, t.name
FROM (VALUES
    ('Berlin', 'ru', 'Берлин'),
    ('Berlin', 'en', 'Berlin'),
    ('Berlin', 'kk', 'Берлин'),
    ('Munich', 'ru', 'Мюнхен'),
    ('Munich', 'en', 'Munich'),
    ('Munich', 'kk', 'Мюнхен'),
    ('Hamburg', 'ru', 'Гамбург'),
    ('Hamburg', 'en', 'Hamburg'),
    ('Hamburg', 'kk', 'Гамбург'),
    ('Frankfurt', 'ru', 'Франкфурт-на-Майне'),
    ('Frankfurt', 'en', 'Frankfurt'),
    ('Frankfurt', 'kk', 'Франкфурт-на-Майне'),
    ('Cologne', 'ru', 'Кёльн'),
    ('Cologne', 'en', 'Cologne'),
    ('Cologne', 'kk', 'Кёльн'),
    ('Düsseldorf', 'ru', 'Дюссельдорф'),
    ('Düsseldorf', 'en', 'Düsseldorf'),
    ('Düsseldorf', 'kk', 'Дюссельдорф'),
    ('Stuttgart', 'ru', 'Штутгарт'),
    ('Stuttgart', 'en', 'Stuttgart'),
    ('Stuttgart', 'kk', 'Штутгарт'),
    ('Dresden', 'ru', 'Дрезден'),
    ('Dresden', 'en', 'Dresden'),
    ('Dresden', 'kk', 'Дрезден'),
    ('Leipzig', 'ru', 'Лейпциг'),
    ('Leipzig', 'en', 'Leipzig'),
    ('Leipzig', 'kk', 'Лейпциг'),
    ('Nuremberg', 'ru', 'Нюрнберг'),
    ('Nuremberg', 'en', 'Nuremberg'),
    ('Nuremberg', 'kk', 'Нюрнберг'),
    ('Heidelberg', 'ru', 'Гейдельберг'),
    ('Heidelberg', 'en', 'Heidelberg'),
    ('Heidelberg', 'kk', 'Гейдельберг'),
    ('Bremen', 'ru', 'Бремен'),
    ('Bremen', 'en', 'Bremen'),
    ('Bremen', 'kk', 'Бремен'),
    ('Hanover', 'ru', 'Ганновер'),
    ('Hanover', 'en', 'Hanover'),
    ('Hanover', 'kk', 'Ганновер'),
    ('Freiburg', 'ru', 'Фрайбург'),
    ('Freiburg', 'en', 'Freiburg'),
    ('Freiburg', 'kk', 'Фрайбург'),
    ('Garmisch-Partenkirchen', 'ru', 'Гармиш-Партенкирхен'),
    ('Garmisch-Partenkirchen', 'en', 'Garmisch-Partenkirchen'),
    ('Garmisch-Partenkirchen', 'kk', 'Гармиш-Партенкирхен')
) AS t(original_name, language_code, name)
JOIN geography.country c ON c.iso_code = 'DE'
JOIN geography.city ci ON ci.country_id = c.id AND ci.original_name = t.original_name;

-- Austria
INSERT INTO geography.country (iso_code, phone_code, currency) VALUES ('AT', '+43', 'EUR');

INSERT INTO geography.country_translation (country_id, language_code, name)
SELECT c.id, t.language_code, t.name
FROM (VALUES
    ('ru', 'Австрия'),
    ('en', 'Austria'),
    ('kk', 'Австрия')
) AS t(language_code, name)
JOIN geography.country c ON c.iso_code = 'AT';

INSERT INTO geography.city (country_id, original_name, city_type, latitude, longitude, timezone)
SELECT c.id, v.original_name, v.city_type, v.latitude, v.longitude, v.timezone
FROM (VALUES
    ('Vienna', 'CITY', 48.2082, 16.3738, 'Europe/Vienna'),
    ('Salzburg', 'CITY', 47.8095, 13.0550, 'Europe/Vienna'),
    ('Innsbruck', 'CITY', 47.2692, 11.4041, 'Europe/Vienna'),
    ('Graz', 'CITY', 47.0707, 15.4395, 'Europe/Vienna'),
    ('Linz', 'CITY', 48.3069, 14.2858, 'Europe/Vienna'),
    ('Hallstatt', 'SETTLEMENT', 47.5622, 13.6493, 'Europe/Vienna'),
    ('Klagenfurt', 'CITY', 46.6247, 14.3050, 'Europe/Vienna'),
    ('Kitzbühel', 'CITY', 47.4464, 12.3925, 'Europe/Vienna'),
    ('Zell am See', 'CITY', 47.3250, 12.7940, 'Europe/Vienna'),
    ('Bad Gastein', 'CITY', 47.1167, 13.1333, 'Europe/Vienna'),
    ('Sölden', 'SETTLEMENT', 46.9660, 11.0090, 'Europe/Vienna')
) AS v(original_name, city_type, latitude, longitude, timezone)
JOIN geography.country c ON c.iso_code = 'AT';

INSERT INTO geography.city_translation (city_id, language_code, name)
SELECT ci.id, t.language_code, t.name
FROM (VALUES
    ('Vienna', 'ru', 'Вена'),
    ('Vienna', 'en', 'Vienna'),
    ('Vienna', 'kk', 'Вена'),
    ('Salzburg', 'ru', 'Зальцбург'),
    ('Salzburg', 'en', 'Salzburg'),
    ('Salzburg', 'kk', 'Зальцбург'),
    ('Innsbruck', 'ru', 'Инсбрук'),
    ('Innsbruck', 'en', 'Innsbruck'),
    ('Innsbruck', 'kk', 'Инсбрук'),
    ('Graz', 'ru', 'Грац'),
    ('Graz', 'en', 'Graz'),
    ('Graz', 'kk', 'Грац'),
    ('Linz', 'ru', 'Линц'),
    ('Linz', 'en', 'Linz'),
    ('Linz', 'kk', 'Линц'),
    ('Hallstatt', 'ru', 'Гальштат'),
    ('Hallstatt', 'en', 'Hallstatt'),
    ('Hallstatt', 'kk', 'Гальштат'),
    ('Klagenfurt', 'ru', 'Клагенфурт'),
    ('Klagenfurt', 'en', 'Klagenfurt'),
    ('Klagenfurt', 'kk', 'Клагенфурт'),
    ('Kitzbühel', 'ru', 'Китцбюэль'),
    ('Kitzbühel', 'en', 'Kitzbühel'),
    ('Kitzbühel', 'kk', 'Китцбюэль'),
    ('Zell am See', 'ru', 'Целль-ам-Зее'),
    ('Zell am See', 'en', 'Zell am See'),
    ('Zell am See', 'kk', 'Целль-ам-Зее'),
    ('Bad Gastein', 'ru', 'Бад-Гастайн'),
    ('Bad Gastein', 'en', 'Bad Gastein'),
    ('Bad Gastein', 'kk', 'Бад-Гастайн'),
    ('Sölden', 'ru', 'Зёльден'),
    ('Sölden', 'en', 'Sölden'),
    ('Sölden', 'kk', 'Зёльден')
) AS t(original_name, language_code, name)
JOIN geography.country c ON c.iso_code = 'AT'
JOIN geography.city ci ON ci.country_id = c.id AND ci.original_name = t.original_name;

-- Sweden
INSERT INTO geography.country (iso_code, phone_code, currency) VALUES ('SE', '+46', 'SEK');

INSERT INTO geography.country_translation (country_id, language_code, name)
SELECT c.id, t.language_code, t.name
FROM (VALUES
    ('ru', 'Швеция'),
    ('en', 'Sweden'),
    ('kk', 'Швеция')
) AS t(language_code, name)
JOIN geography.country c ON c.iso_code = 'SE';

INSERT INTO geography.city (country_id, original_name, city_type, latitude, longitude, timezone)
SELECT c.id, v.original_name, v.city_type, v.latitude, v.longitude, v.timezone
FROM (VALUES
    ('Stockholm', 'CITY', 59.3293, 18.0686, 'Europe/Stockholm'),
    ('Gothenburg', 'CITY', 57.7089, 11.9746, 'Europe/Stockholm'),
    ('Malmö', 'CITY', 55.6050, 13.0038, 'Europe/Stockholm'),
    ('Uppsala', 'CITY', 59.8586, 17.6389, 'Europe/Stockholm'),
    ('Visby', 'CITY', 57.6348, 18.2948, 'Europe/Stockholm'),
    ('Kiruna', 'CITY', 67.8558, 20.2253, 'Europe/Stockholm'),
    ('Lund', 'CITY', 55.7047, 13.1910, 'Europe/Stockholm'),
    ('Östersund', 'CITY', 63.1792, 14.6357, 'Europe/Stockholm')
) AS v(original_name, city_type, latitude, longitude, timezone)
JOIN geography.country c ON c.iso_code = 'SE';

INSERT INTO geography.city_translation (city_id, language_code, name)
SELECT ci.id, t.language_code, t.name
FROM (VALUES
    ('Stockholm', 'ru', 'Стокгольм'),
    ('Stockholm', 'en', 'Stockholm'),
    ('Stockholm', 'kk', 'Стокгольм'),
    ('Gothenburg', 'ru', 'Гётеборг'),
    ('Gothenburg', 'en', 'Gothenburg'),
    ('Gothenburg', 'kk', 'Гётеборг'),
    ('Malmö', 'ru', 'Мальмё'),
    ('Malmö', 'en', 'Malmö'),
    ('Malmö', 'kk', 'Мальмё'),
    ('Uppsala', 'ru', 'Уппсала'),
    ('Uppsala', 'en', 'Uppsala'),
    ('Uppsala', 'kk', 'Уппсала'),
    ('Visby', 'ru', 'Висбю'),
    ('Visby', 'en', 'Visby'),
    ('Visby', 'kk', 'Висбю'),
    ('Kiruna', 'ru', 'Кируна'),
    ('Kiruna', 'en', 'Kiruna'),
    ('Kiruna', 'kk', 'Кируна'),
    ('Lund', 'ru', 'Лунд'),
    ('Lund', 'en', 'Lund'),
    ('Lund', 'kk', 'Лунд'),
    ('Östersund', 'ru', 'Эстерсунд'),
    ('Östersund', 'en', 'Östersund'),
    ('Östersund', 'kk', 'Эстерсунд')
) AS t(original_name, language_code, name)
JOIN geography.country c ON c.iso_code = 'SE'
JOIN geography.city ci ON ci.country_id = c.id AND ci.original_name = t.original_name;

-- Switzerland
INSERT INTO geography.country (iso_code, phone_code, currency) VALUES ('CH', '+41', 'CHF');

INSERT INTO geography.country_translation (country_id, language_code, name)
SELECT c.id, t.language_code, t.name
FROM (VALUES
    ('ru', 'Швейцария'),
    ('en', 'Switzerland'),
    ('kk', 'Швейцария')
) AS t(language_code, name)
JOIN geography.country c ON c.iso_code = 'CH';

INSERT INTO geography.city (country_id, original_name, city_type, latitude, longitude, timezone)
SELECT c.id, v.original_name, v.city_type, v.latitude, v.longitude, v.timezone
FROM (VALUES
    ('Zurich', 'CITY', 47.3769, 8.5417, 'Europe/Zurich'),
    ('Geneva', 'CITY', 46.2044, 6.1432, 'Europe/Zurich'),
    ('Bern', 'CITY', 46.9480, 7.4474, 'Europe/Zurich'),
    ('Basel', 'CITY', 47.5596, 7.5886, 'Europe/Zurich'),
    ('Lucerne', 'CITY', 47.0502, 8.3093, 'Europe/Zurich'),
    ('Lausanne', 'CITY', 46.5197, 6.6323, 'Europe/Zurich'),
    ('Interlaken', 'CITY', 46.6863, 7.8632, 'Europe/Zurich'),
    ('Zermatt', 'CITY', 46.0207, 7.7491, 'Europe/Zurich'),
    ('Lugano', 'CITY', 46.0037, 8.9511, 'Europe/Zurich'),
    ('St. Moritz', 'CITY', 46.4908, 9.8355, 'Europe/Zurich'),
    ('Grindelwald', 'SETTLEMENT', 46.6242, 8.0414, 'Europe/Zurich'),
    ('Montreux', 'CITY', 46.4312, 6.9107, 'Europe/Zurich')
) AS v(original_name, city_type, latitude, longitude, timezone)
JOIN geography.country c ON c.iso_code = 'CH';

INSERT INTO geography.city_translation (city_id, language_code, name)
SELECT ci.id, t.language_code, t.name
FROM (VALUES
    ('Zurich', 'ru', 'Цюрих'),
    ('Zurich', 'en', 'Zurich'),
    ('Zurich', 'kk', 'Цюрих'),
    ('Geneva', 'ru', 'Женева'),
    ('Geneva', 'en', 'Geneva'),
    ('Geneva', 'kk', 'Женева'),
    ('Bern', 'ru', 'Берн'),
    ('Bern', 'en', 'Bern'),
    ('Bern', 'kk', 'Берн'),
    ('Basel', 'ru', 'Базель'),
    ('Basel', 'en', 'Basel'),
    ('Basel', 'kk', 'Базель'),
    ('Lucerne', 'ru', 'Люцерн'),
    ('Lucerne', 'en', 'Lucerne'),
    ('Lucerne', 'kk', 'Люцерн'),
    ('Lausanne', 'ru', 'Лозанна'),
    ('Lausanne', 'en', 'Lausanne'),
    ('Lausanne', 'kk', 'Лозанна'),
    ('Interlaken', 'ru', 'Интерлакен'),
    ('Interlaken', 'en', 'Interlaken'),
    ('Interlaken', 'kk', 'Интерлакен'),
    ('Zermatt', 'ru', 'Церматт'),
    ('Zermatt', 'en', 'Zermatt'),
    ('Zermatt', 'kk', 'Церматт'),
    ('Lugano', 'ru', 'Лугано'),
    ('Lugano', 'en', 'Lugano'),
    ('Lugano', 'kk', 'Лугано'),
    ('St. Moritz', 'ru', 'Санкт-Мориц'),
    ('St. Moritz', 'en', 'St. Moritz'),
    ('St. Moritz', 'kk', 'Санкт-Мориц'),
    ('Grindelwald', 'ru', 'Гриндельвальд'),
    ('Grindelwald', 'en', 'Grindelwald'),
    ('Grindelwald', 'kk', 'Гриндельвальд'),
    ('Montreux', 'ru', 'Монтрё'),
    ('Montreux', 'en', 'Montreux'),
    ('Montreux', 'kk', 'Монтрё')
) AS t(original_name, language_code, name)
JOIN geography.country c ON c.iso_code = 'CH'
JOIN geography.city ci ON ci.country_id = c.id AND ci.original_name = t.original_name;

-- Spain
INSERT INTO geography.country (iso_code, phone_code, currency) VALUES ('ES', '+34', 'EUR');

INSERT INTO geography.country_translation (country_id, language_code, name)
SELECT c.id, t.language_code, t.name
FROM (VALUES
    ('ru', 'Испания'),
    ('en', 'Spain'),
    ('kk', 'Испания')
) AS t(language_code, name)
JOIN geography.country c ON c.iso_code = 'ES';

INSERT INTO geography.city (country_id, original_name, city_type, latitude, longitude, timezone)
SELECT c.id, v.original_name, v.city_type, v.latitude, v.longitude, v.timezone
FROM (VALUES
    ('Madrid', 'CITY', 40.4168, -3.7038, 'Europe/Madrid'),
    ('Barcelona', 'CITY', 41.3874, 2.1686, 'Europe/Madrid'),
    ('Valencia', 'CITY', 39.4699, -0.3763, 'Europe/Madrid'),
    ('Seville', 'CITY', 37.3891, -5.9845, 'Europe/Madrid'),
    ('Malaga', 'CITY', 36.7213, -4.4214, 'Europe/Madrid'),
    ('Granada', 'CITY', 37.1773, -3.5986, 'Europe/Madrid'),
    ('Bilbao', 'CITY', 43.2630, -2.9350, 'Europe/Madrid'),
    ('San Sebastián', 'CITY', 43.3183, -1.9812, 'Europe/Madrid'),
    ('Alicante', 'CITY', 38.3452, -0.4810, 'Europe/Madrid'),
    ('Marbella', 'CITY', 36.5101, -4.8825, 'Europe/Madrid'),
    ('Palma', 'CITY', 39.5696, 2.6502, 'Europe/Madrid'),
    ('Toledo', 'CITY', 39.8628, -4.0273, 'Europe/Madrid'),
    ('Córdoba', 'CITY', 37.8882, -4.7794, 'Europe/Madrid'),
    ('Ibiza', 'CITY', 38.9067, 1.4206, 'Europe/Madrid'),
    ('Salou', 'CITY', 41.0765, 1.1417, 'Europe/Madrid'),
    ('Tenerife', 'CITY', 28.2916, -16.6291, 'Atlantic/Canary')
) AS v(original_name, city_type, latitude, longitude, timezone)
JOIN geography.country c ON c.iso_code = 'ES';

INSERT INTO geography.city_translation (city_id, language_code, name)
SELECT ci.id, t.language_code, t.name
FROM (VALUES
    ('Madrid', 'ru', 'Мадрид'),
    ('Madrid', 'en', 'Madrid'),
    ('Madrid', 'kk', 'Мадрид'),
    ('Barcelona', 'ru', 'Барселона'),
    ('Barcelona', 'en', 'Barcelona'),
    ('Barcelona', 'kk', 'Барселона'),
    ('Valencia', 'ru', 'Валенсия'),
    ('Valencia', 'en', 'Valencia'),
    ('Valencia', 'kk', 'Валенсия'),
    ('Seville', 'ru', 'Севилья'),
    ('Seville', 'en', 'Seville'),
    ('Seville', 'kk', 'Севилья'),
    ('Malaga', 'ru', 'Малага'),
    ('Malaga', 'en', 'Malaga'),
    ('Malaga', 'kk', 'Малага'),
    ('Granada', 'ru', 'Гранада'),
    ('Granada', 'en', 'Granada'),
    ('Granada', 'kk', 'Гранада'),
    ('Bilbao', 'ru', 'Бильбао'),
    ('Bilbao', 'en', 'Bilbao'),
    ('Bilbao', 'kk', 'Бильбао'),
    ('San Sebastián', 'ru', 'Сан-Себастьян'),
    ('San Sebastián', 'en', 'San Sebastián'),
    ('San Sebastián', 'kk', 'Сан-Себастьян'),
    ('Alicante', 'ru', 'Аликанте'),
    ('Alicante', 'en', 'Alicante'),
    ('Alicante', 'kk', 'Аликанте'),
    ('Marbella', 'ru', 'Марбелья'),
    ('Marbella', 'en', 'Marbella'),
    ('Marbella', 'kk', 'Марбелья'),
    ('Palma', 'ru', 'Пальма-де-Майорка'),
    ('Palma', 'en', 'Palma'),
    ('Palma', 'kk', 'Пальма-де-Майорка'),
    ('Toledo', 'ru', 'Толедо'),
    ('Toledo', 'en', 'Toledo'),
    ('Toledo', 'kk', 'Толедо'),
    ('Córdoba', 'ru', 'Кордова'),
    ('Córdoba', 'en', 'Córdoba'),
    ('Córdoba', 'kk', 'Кордова'),
    ('Ibiza', 'ru', 'Ибица'),
    ('Ibiza', 'en', 'Ibiza'),
    ('Ibiza', 'kk', 'Ибица'),
    ('Salou', 'ru', 'Салоу'),
    ('Salou', 'en', 'Salou'),
    ('Salou', 'kk', 'Салоу'),
    ('Tenerife', 'ru', 'Тенерифе'),
    ('Tenerife', 'en', 'Tenerife'),
    ('Tenerife', 'kk', 'Тенерифе')
) AS t(original_name, language_code, name)
JOIN geography.country c ON c.iso_code = 'ES'
JOIN geography.city ci ON ci.country_id = c.id AND ci.original_name = t.original_name;

-- Portugal
INSERT INTO geography.country (iso_code, phone_code, currency) VALUES ('PT', '+351', 'EUR');

INSERT INTO geography.country_translation (country_id, language_code, name)
SELECT c.id, t.language_code, t.name
FROM (VALUES
    ('ru', 'Португалия'),
    ('en', 'Portugal'),
    ('kk', 'Португалия')
) AS t(language_code, name)
JOIN geography.country c ON c.iso_code = 'PT';

INSERT INTO geography.city (country_id, original_name, city_type, latitude, longitude, timezone)
SELECT c.id, v.original_name, v.city_type, v.latitude, v.longitude, v.timezone
FROM (VALUES
    ('Lisbon', 'CITY', 38.7223, -9.1393, 'Europe/Lisbon'),
    ('Porto', 'CITY', 41.1579, -8.6291, 'Europe/Lisbon'),
    ('Faro', 'CITY', 37.0194, -7.9304, 'Europe/Lisbon'),
    ('Sintra', 'CITY', 38.8029, -9.3817, 'Europe/Lisbon'),
    ('Coimbra', 'CITY', 40.2033, -8.4103, 'Europe/Lisbon'),
    ('Braga', 'CITY', 41.5454, -8.4265, 'Europe/Lisbon'),
    ('Lagos', 'CITY', 37.1028, -8.6730, 'Europe/Lisbon'),
    ('Albufeira', 'CITY', 37.0891, -8.2479, 'Europe/Lisbon'),
    ('Funchal', 'CITY', 32.6669, -16.9241, 'Atlantic/Madeira'),
    ('Évora', 'CITY', 38.5714, -7.9135, 'Europe/Lisbon'),
    ('Cascais', 'CITY', 38.6979, -9.4215, 'Europe/Lisbon'),
    ('Ponta Delgada', 'CITY', 37.7412, -25.6756, 'Atlantic/Azores')
) AS v(original_name, city_type, latitude, longitude, timezone)
JOIN geography.country c ON c.iso_code = 'PT';

INSERT INTO geography.city_translation (city_id, language_code, name)
SELECT ci.id, t.language_code, t.name
FROM (VALUES
    ('Lisbon', 'ru', 'Лиссабон'),
    ('Lisbon', 'en', 'Lisbon'),
    ('Lisbon', 'kk', 'Лиссабон'),
    ('Porto', 'ru', 'Порту'),
    ('Porto', 'en', 'Porto'),
    ('Porto', 'kk', 'Порту'),
    ('Faro', 'ru', 'Фару'),
    ('Faro', 'en', 'Faro'),
    ('Faro', 'kk', 'Фару'),
    ('Sintra', 'ru', 'Синтра'),
    ('Sintra', 'en', 'Sintra'),
    ('Sintra', 'kk', 'Синтра'),
    ('Coimbra', 'ru', 'Коимбра'),
    ('Coimbra', 'en', 'Coimbra'),
    ('Coimbra', 'kk', 'Коимбра'),
    ('Braga', 'ru', 'Брага'),
    ('Braga', 'en', 'Braga'),
    ('Braga', 'kk', 'Брага'),
    ('Lagos', 'ru', 'Лагуш'),
    ('Lagos', 'en', 'Lagos'),
    ('Lagos', 'kk', 'Лагуш'),
    ('Albufeira', 'ru', 'Албуфейра'),
    ('Albufeira', 'en', 'Albufeira'),
    ('Albufeira', 'kk', 'Албуфейра'),
    ('Funchal', 'ru', 'Фуншал'),
    ('Funchal', 'en', 'Funchal'),
    ('Funchal', 'kk', 'Фуншал'),
    ('Évora', 'ru', 'Эвора'),
    ('Évora', 'en', 'Évora'),
    ('Évora', 'kk', 'Эвора'),
    ('Cascais', 'ru', 'Кашкайш'),
    ('Cascais', 'en', 'Cascais'),
    ('Cascais', 'kk', 'Кашкайш'),
    ('Ponta Delgada', 'ru', 'Понта-Делгада'),
    ('Ponta Delgada', 'en', 'Ponta Delgada'),
    ('Ponta Delgada', 'kk', 'Понта-Делгада')
) AS t(original_name, language_code, name)
JOIN geography.country c ON c.iso_code = 'PT'
JOIN geography.city ci ON ci.country_id = c.id AND ci.original_name = t.original_name;

-- Hungary
INSERT INTO geography.country (iso_code, phone_code, currency) VALUES ('HU', '+36', 'HUF');

INSERT INTO geography.country_translation (country_id, language_code, name)
SELECT c.id, t.language_code, t.name
FROM (VALUES
    ('ru', 'Венгрия'),
    ('en', 'Hungary'),
    ('kk', 'Венгрия')
) AS t(language_code, name)
JOIN geography.country c ON c.iso_code = 'HU';

INSERT INTO geography.city (country_id, original_name, city_type, latitude, longitude, timezone)
SELECT c.id, v.original_name, v.city_type, v.latitude, v.longitude, v.timezone
FROM (VALUES
    ('Budapest', 'CITY', 47.4979, 19.0402, 'Europe/Budapest'),
    ('Debrecen', 'CITY', 47.5316, 21.6273, 'Europe/Budapest'),
    ('Szeged', 'CITY', 46.2530, 20.1414, 'Europe/Budapest'),
    ('Pécs', 'CITY', 46.0727, 18.2323, 'Europe/Budapest'),
    ('Eger', 'CITY', 47.9025, 20.3772, 'Europe/Budapest'),
    ('Győr', 'CITY', 47.6875, 17.6504, 'Europe/Budapest'),
    ('Hévíz', 'CITY', 46.7907, 17.1881, 'Europe/Budapest'),
    ('Siófok', 'CITY', 46.9041, 18.0580, 'Europe/Budapest'),
    ('Szentendre', 'CITY', 47.6694, 19.0756, 'Europe/Budapest')
) AS v(original_name, city_type, latitude, longitude, timezone)
JOIN geography.country c ON c.iso_code = 'HU';

INSERT INTO geography.city_translation (city_id, language_code, name)
SELECT ci.id, t.language_code, t.name
FROM (VALUES
    ('Budapest', 'ru', 'Будапешт'),
    ('Budapest', 'en', 'Budapest'),
    ('Budapest', 'kk', 'Будапешт'),
    ('Debrecen', 'ru', 'Дебрецен'),
    ('Debrecen', 'en', 'Debrecen'),
    ('Debrecen', 'kk', 'Дебрецен'),
    ('Szeged', 'ru', 'Сегед'),
    ('Szeged', 'en', 'Szeged'),
    ('Szeged', 'kk', 'Сегед'),
    ('Pécs', 'ru', 'Печ'),
    ('Pécs', 'en', 'Pécs'),
    ('Pécs', 'kk', 'Печ'),
    ('Eger', 'ru', 'Эгер'),
    ('Eger', 'en', 'Eger'),
    ('Eger', 'kk', 'Эгер'),
    ('Győr', 'ru', 'Дьёр'),
    ('Győr', 'en', 'Győr'),
    ('Győr', 'kk', 'Дьёр'),
    ('Hévíz', 'ru', 'Хевиз'),
    ('Hévíz', 'en', 'Hévíz'),
    ('Hévíz', 'kk', 'Хевиз'),
    ('Siófok', 'ru', 'Шиофок'),
    ('Siófok', 'en', 'Siófok'),
    ('Siófok', 'kk', 'Шиофок'),
    ('Szentendre', 'ru', 'Сентендре'),
    ('Szentendre', 'en', 'Szentendre'),
    ('Szentendre', 'kk', 'Сентендре')
) AS t(original_name, language_code, name)
JOIN geography.country c ON c.iso_code = 'HU'
JOIN geography.city ci ON ci.country_id = c.id AND ci.original_name = t.original_name;

-- Poland
INSERT INTO geography.country (iso_code, phone_code, currency) VALUES ('PL', '+48', 'PLN');

INSERT INTO geography.country_translation (country_id, language_code, name)
SELECT c.id, t.language_code, t.name
FROM (VALUES
    ('ru', 'Польша'),
    ('en', 'Poland'),
    ('kk', 'Польша')
) AS t(language_code, name)
JOIN geography.country c ON c.iso_code = 'PL';

INSERT INTO geography.city (country_id, original_name, city_type, latitude, longitude, timezone)
SELECT c.id, v.original_name, v.city_type, v.latitude, v.longitude, v.timezone
FROM (VALUES
    ('Warsaw', 'CITY', 52.2297, 21.0122, 'Europe/Warsaw'),
    ('Krakow', 'CITY', 50.0647, 19.9450, 'Europe/Warsaw'),
    ('Gdańsk', 'CITY', 54.3520, 18.6466, 'Europe/Warsaw'),
    ('Wrocław', 'CITY', 51.1079, 17.0385, 'Europe/Warsaw'),
    ('Poznań', 'CITY', 52.4064, 16.9252, 'Europe/Warsaw'),
    ('Łódź', 'CITY', 51.7592, 19.4560, 'Europe/Warsaw'),
    ('Lublin', 'CITY', 51.2465, 22.5684, 'Europe/Warsaw'),
    ('Zakopane', 'CITY', 49.2992, 19.9496, 'Europe/Warsaw'),
    ('Toruń', 'CITY', 53.0138, 18.5984, 'Europe/Warsaw'),
    ('Sopot', 'CITY', 54.4418, 18.5601, 'Europe/Warsaw'),
    ('Szczecin', 'CITY', 53.4285, 14.5528, 'Europe/Warsaw')
) AS v(original_name, city_type, latitude, longitude, timezone)
JOIN geography.country c ON c.iso_code = 'PL';

INSERT INTO geography.city_translation (city_id, language_code, name)
SELECT ci.id, t.language_code, t.name
FROM (VALUES
    ('Warsaw', 'ru', 'Варшава'),
    ('Warsaw', 'en', 'Warsaw'),
    ('Warsaw', 'kk', 'Варшава'),
    ('Krakow', 'ru', 'Краков'),
    ('Krakow', 'en', 'Krakow'),
    ('Krakow', 'kk', 'Краков'),
    ('Gdańsk', 'ru', 'Гданьск'),
    ('Gdańsk', 'en', 'Gdańsk'),
    ('Gdańsk', 'kk', 'Гданьск'),
    ('Wrocław', 'ru', 'Вроцлав'),
    ('Wrocław', 'en', 'Wrocław'),
    ('Wrocław', 'kk', 'Вроцлав'),
    ('Poznań', 'ru', 'Познань'),
    ('Poznań', 'en', 'Poznań'),
    ('Poznań', 'kk', 'Познань'),
    ('Łódź', 'ru', 'Лодзь'),
    ('Łódź', 'en', 'Łódź'),
    ('Łódź', 'kk', 'Лодзь'),
    ('Lublin', 'ru', 'Люблин'),
    ('Lublin', 'en', 'Lublin'),
    ('Lublin', 'kk', 'Люблин'),
    ('Zakopane', 'ru', 'Закопане'),
    ('Zakopane', 'en', 'Zakopane'),
    ('Zakopane', 'kk', 'Закопане'),
    ('Toruń', 'ru', 'Торунь'),
    ('Toruń', 'en', 'Toruń'),
    ('Toruń', 'kk', 'Торунь'),
    ('Sopot', 'ru', 'Сопот'),
    ('Sopot', 'en', 'Sopot'),
    ('Sopot', 'kk', 'Сопот'),
    ('Szczecin', 'ru', 'Щецин'),
    ('Szczecin', 'en', 'Szczecin'),
    ('Szczecin', 'kk', 'Щецин')
) AS t(original_name, language_code, name)
JOIN geography.country c ON c.iso_code = 'PL'
JOIN geography.city ci ON ci.country_id = c.id AND ci.original_name = t.original_name;

-- Bulgaria
INSERT INTO geography.country (iso_code, phone_code, currency) VALUES ('BG', '+359', 'EUR');

INSERT INTO geography.country_translation (country_id, language_code, name)
SELECT c.id, t.language_code, t.name
FROM (VALUES
    ('ru', 'Болгария'),
    ('en', 'Bulgaria'),
    ('kk', 'Болгария')
) AS t(language_code, name)
JOIN geography.country c ON c.iso_code = 'BG';

INSERT INTO geography.city (country_id, original_name, city_type, latitude, longitude, timezone)
SELECT c.id, v.original_name, v.city_type, v.latitude, v.longitude, v.timezone
FROM (VALUES
    ('Sofia', 'CITY', 42.6977, 23.3219, 'Europe/Sofia'),
    ('Plovdiv', 'CITY', 42.1354, 24.7453, 'Europe/Sofia'),
    ('Varna', 'CITY', 43.2141, 27.9147, 'Europe/Sofia'),
    ('Burgas', 'CITY', 42.5048, 27.4626, 'Europe/Sofia'),
    ('Veliko Tarnovo', 'CITY', 43.0757, 25.6172, 'Europe/Sofia'),
    ('Nessebar', 'CITY', 42.6592, 27.7360, 'Europe/Sofia'),
    ('Sunny Beach', 'SETTLEMENT', 42.6950, 27.7100, 'Europe/Sofia'),
    ('Bansko', 'CITY', 41.8383, 23.4883, 'Europe/Sofia'),
    ('Sozopol', 'CITY', 42.4178, 27.6959, 'Europe/Sofia'),
    ('Golden Sands', 'SETTLEMENT', 43.2833, 28.0333, 'Europe/Sofia'),
    ('Borovets', 'SETTLEMENT', 42.2667, 23.6000, 'Europe/Sofia')
) AS v(original_name, city_type, latitude, longitude, timezone)
JOIN geography.country c ON c.iso_code = 'BG';

INSERT INTO geography.city_translation (city_id, language_code, name)
SELECT ci.id, t.language_code, t.name
FROM (VALUES
    ('Sofia', 'ru', 'София'),
    ('Sofia', 'en', 'Sofia'),
    ('Sofia', 'kk', 'София'),
    ('Plovdiv', 'ru', 'Пловдив'),
    ('Plovdiv', 'en', 'Plovdiv'),
    ('Plovdiv', 'kk', 'Пловдив'),
    ('Varna', 'ru', 'Варна'),
    ('Varna', 'en', 'Varna'),
    ('Varna', 'kk', 'Варна'),
    ('Burgas', 'ru', 'Бургас'),
    ('Burgas', 'en', 'Burgas'),
    ('Burgas', 'kk', 'Бургас'),
    ('Veliko Tarnovo', 'ru', 'Велико-Тырново'),
    ('Veliko Tarnovo', 'en', 'Veliko Tarnovo'),
    ('Veliko Tarnovo', 'kk', 'Велико-Тырново'),
    ('Nessebar', 'ru', 'Несебыр'),
    ('Nessebar', 'en', 'Nessebar'),
    ('Nessebar', 'kk', 'Несебыр'),
    ('Sunny Beach', 'ru', 'Солнечный берег'),
    ('Sunny Beach', 'en', 'Sunny Beach'),
    ('Sunny Beach', 'kk', 'Солнечный берег'),
    ('Bansko', 'ru', 'Банско'),
    ('Bansko', 'en', 'Bansko'),
    ('Bansko', 'kk', 'Банско'),
    ('Sozopol', 'ru', 'Созополь'),
    ('Sozopol', 'en', 'Sozopol'),
    ('Sozopol', 'kk', 'Созополь'),
    ('Golden Sands', 'ru', 'Золотые пески'),
    ('Golden Sands', 'en', 'Golden Sands'),
    ('Golden Sands', 'kk', 'Золотые пески'),
    ('Borovets', 'ru', 'Боровец'),
    ('Borovets', 'en', 'Borovets'),
    ('Borovets', 'kk', 'Боровец')
) AS t(original_name, language_code, name)
JOIN geography.country c ON c.iso_code = 'BG'
JOIN geography.city ci ON ci.country_id = c.id AND ci.original_name = t.original_name;

-- Russia
INSERT INTO geography.country (iso_code, phone_code, currency) VALUES ('RU', '+7', 'RUB');

INSERT INTO geography.country_translation (country_id, language_code, name)
SELECT c.id, t.language_code, t.name
FROM (VALUES
    ('ru', 'Россия'),
    ('en', 'Russia'),
    ('kk', 'Ресей')
) AS t(language_code, name)
JOIN geography.country c ON c.iso_code = 'RU';

INSERT INTO geography.city (country_id, original_name, city_type, latitude, longitude, timezone)
SELECT c.id, v.original_name, v.city_type, v.latitude, v.longitude, v.timezone
FROM (VALUES
    ('Moscow', 'CITY', 55.7558, 37.6173, 'Europe/Moscow'),
    ('Saint Petersburg', 'CITY', 59.9343, 30.3351, 'Europe/Moscow'),
    ('Kazan', 'CITY', 55.8304, 49.0661, 'Europe/Moscow'),
    ('Sochi', 'CITY', 43.5855, 39.7231, 'Europe/Moscow'),
    ('Nizhny Novgorod', 'CITY', 56.2965, 43.9361, 'Europe/Moscow'),
    ('Yekaterinburg', 'CITY', 56.8389, 60.6057, 'Asia/Yekaterinburg'),
    ('Novosibirsk', 'CITY', 55.0084, 82.9357, 'Asia/Novosibirsk'),
    ('Vladivostok', 'CITY', 43.1155, 131.8855, 'Asia/Vladivostok'),
    ('Kaliningrad', 'CITY', 54.7104, 20.4522, 'Europe/Kaliningrad'),
    ('Irkutsk', 'CITY', 52.2870, 104.3050, 'Asia/Irkutsk'),
    ('Murmansk', 'CITY', 68.9585, 33.0827, 'Europe/Moscow'),
    ('Krasnodar', 'CITY', 45.0355, 38.9753, 'Europe/Moscow'),
    ('Kislovodsk', 'CITY', 43.9050, 42.7167, 'Europe/Moscow'),
    ('Sergiev Posad', 'CITY', 56.3000, 38.1333, 'Europe/Moscow'),
    ('Veliky Novgorod', 'CITY', 58.5228, 31.2699, 'Europe/Moscow'),
    ('Samara', 'CITY', 53.1959, 50.1002, 'Europe/Samara'),
    ('Omsk', 'CITY', 54.9885, 73.3242, 'Asia/Omsk'),
    ('Petropavlovsk-Kamchatsky', 'CITY', 53.0452, 158.6483, 'Asia/Kamchatka')
) AS v(original_name, city_type, latitude, longitude, timezone)
JOIN geography.country c ON c.iso_code = 'RU';

INSERT INTO geography.city_translation (city_id, language_code, name)
SELECT ci.id, t.language_code, t.name
FROM (VALUES
    ('Moscow', 'ru', 'Москва'),
    ('Moscow', 'en', 'Moscow'),
    ('Moscow', 'kk', 'Москва'),
    ('Saint Petersburg', 'ru', 'Санкт-Петербург'),
    ('Saint Petersburg', 'en', 'Saint Petersburg'),
    ('Saint Petersburg', 'kk', 'Санкт-Петербург'),
    ('Kazan', 'ru', 'Казань'),
    ('Kazan', 'en', 'Kazan'),
    ('Kazan', 'kk', 'Казань'),
    ('Sochi', 'ru', 'Сочи'),
    ('Sochi', 'en', 'Sochi'),
    ('Sochi', 'kk', 'Сочи'),
    ('Nizhny Novgorod', 'ru', 'Нижний Новгород'),
    ('Nizhny Novgorod', 'en', 'Nizhny Novgorod'),
    ('Nizhny Novgorod', 'kk', 'Нижний Новгород'),
    ('Yekaterinburg', 'ru', 'Екатеринбург'),
    ('Yekaterinburg', 'en', 'Yekaterinburg'),
    ('Yekaterinburg', 'kk', 'Екатеринбург'),
    ('Novosibirsk', 'ru', 'Новосибирск'),
    ('Novosibirsk', 'en', 'Novosibirsk'),
    ('Novosibirsk', 'kk', 'Новосибирск'),
    ('Vladivostok', 'ru', 'Владивосток'),
    ('Vladivostok', 'en', 'Vladivostok'),
    ('Vladivostok', 'kk', 'Владивосток'),
    ('Kaliningrad', 'ru', 'Калининград'),
    ('Kaliningrad', 'en', 'Kaliningrad'),
    ('Kaliningrad', 'kk', 'Калининград'),
    ('Irkutsk', 'ru', 'Иркутск'),
    ('Irkutsk', 'en', 'Irkutsk'),
    ('Irkutsk', 'kk', 'Иркутск'),
    ('Murmansk', 'ru', 'Мурманск'),
    ('Murmansk', 'en', 'Murmansk'),
    ('Murmansk', 'kk', 'Мурманск'),
    ('Krasnodar', 'ru', 'Краснодар'),
    ('Krasnodar', 'en', 'Krasnodar'),
    ('Krasnodar', 'kk', 'Краснодар'),
    ('Kislovodsk', 'ru', 'Кисловодск'),
    ('Kislovodsk', 'en', 'Kislovodsk'),
    ('Kislovodsk', 'kk', 'Кисловодск'),
    ('Sergiev Posad', 'ru', 'Сергиев Посад'),
    ('Sergiev Posad', 'en', 'Sergiev Posad'),
    ('Sergiev Posad', 'kk', 'Сергиев Посад'),
    ('Veliky Novgorod', 'ru', 'Великий Новгород'),
    ('Veliky Novgorod', 'en', 'Veliky Novgorod'),
    ('Veliky Novgorod', 'kk', 'Великий Новгород'),
    ('Samara', 'ru', 'Самара'),
    ('Samara', 'en', 'Samara'),
    ('Samara', 'kk', 'Самара'),
    ('Omsk', 'ru', 'Омск'),
    ('Omsk', 'en', 'Omsk'),
    ('Omsk', 'kk', 'Омск'),
    ('Petropavlovsk-Kamchatsky', 'ru', 'Петропавловск-Камчатский'),
    ('Petropavlovsk-Kamchatsky', 'en', 'Petropavlovsk-Kamchatsky'),
    ('Petropavlovsk-Kamchatsky', 'kk', 'Петропавловск-Камчатский')
) AS t(original_name, language_code, name)
JOIN geography.country c ON c.iso_code = 'RU'
JOIN geography.city ci ON ci.country_id = c.id AND ci.original_name = t.original_name;

-- Georgia
INSERT INTO geography.country (iso_code, phone_code, currency) VALUES ('GE', '+995', 'GEL');

INSERT INTO geography.country_translation (country_id, language_code, name)
SELECT c.id, t.language_code, t.name
FROM (VALUES
    ('ru', 'Грузия'),
    ('en', 'Georgia'),
    ('kk', 'Грузия')
) AS t(language_code, name)
JOIN geography.country c ON c.iso_code = 'GE';

INSERT INTO geography.city (country_id, original_name, city_type, latitude, longitude, timezone)
SELECT c.id, v.original_name, v.city_type, v.latitude, v.longitude, v.timezone
FROM (VALUES
    ('Tbilisi', 'CITY', 41.7151, 44.8271, 'Asia/Tbilisi'),
    ('Batumi', 'CITY', 41.6168, 41.6367, 'Asia/Tbilisi'),
    ('Kutaisi', 'CITY', 42.2679, 42.6946, 'Asia/Tbilisi'),
    ('Mtskheta', 'CITY', 41.8453, 44.7208, 'Asia/Tbilisi'),
    ('Kazbegi', 'SETTLEMENT', 42.6590, 44.6430, 'Asia/Tbilisi'),
    ('Telavi', 'CITY', 41.9198, 45.4735, 'Asia/Tbilisi'),
    ('Sighnaghi', 'CITY', 41.6192, 45.9221, 'Asia/Tbilisi'),
    ('Borjomi', 'CITY', 41.8400, 43.3800, 'Asia/Tbilisi'),
    ('Mestia', 'CITY', 43.0450, 42.7290, 'Asia/Tbilisi'),
    ('Gori', 'CITY', 41.9842, 44.1098, 'Asia/Tbilisi'),
    ('Poti', 'CITY', 42.1462, 41.6719, 'Asia/Tbilisi'),
    ('Sarpi', 'SETTLEMENT', 41.5189, 41.5461, 'Asia/Tbilisi')
) AS v(original_name, city_type, latitude, longitude, timezone)
JOIN geography.country c ON c.iso_code = 'GE';

INSERT INTO geography.city_translation (city_id, language_code, name)
SELECT ci.id, t.language_code, t.name
FROM (VALUES
    ('Tbilisi', 'ru', 'Тбилиси'),
    ('Tbilisi', 'en', 'Tbilisi'),
    ('Tbilisi', 'kk', 'Тбилиси'),
    ('Batumi', 'ru', 'Батуми'),
    ('Batumi', 'en', 'Batumi'),
    ('Batumi', 'kk', 'Батуми'),
    ('Kutaisi', 'ru', 'Кутаиси'),
    ('Kutaisi', 'en', 'Kutaisi'),
    ('Kutaisi', 'kk', 'Кутаиси'),
    ('Mtskheta', 'ru', 'Мцхета'),
    ('Mtskheta', 'en', 'Mtskheta'),
    ('Mtskheta', 'kk', 'Мцхета'),
    ('Kazbegi', 'ru', 'Казбеги'),
    ('Kazbegi', 'en', 'Kazbegi'),
    ('Kazbegi', 'kk', 'Казбеги'),
    ('Telavi', 'ru', 'Телави'),
    ('Telavi', 'en', 'Telavi'),
    ('Telavi', 'kk', 'Телави'),
    ('Sighnaghi', 'ru', 'Сигнахи'),
    ('Sighnaghi', 'en', 'Sighnaghi'),
    ('Sighnaghi', 'kk', 'Сигнахи'),
    ('Borjomi', 'ru', 'Боржоми'),
    ('Borjomi', 'en', 'Borjomi'),
    ('Borjomi', 'kk', 'Боржоми'),
    ('Mestia', 'ru', 'Местиа'),
    ('Mestia', 'en', 'Mestia'),
    ('Mestia', 'kk', 'Местиа'),
    ('Gori', 'ru', 'Гори'),
    ('Gori', 'en', 'Gori'),
    ('Gori', 'kk', 'Гори'),
    ('Poti', 'ru', 'Поти'),
    ('Poti', 'en', 'Poti'),
    ('Poti', 'kk', 'Поти'),
    ('Sarpi', 'ru', 'Сарпи'),
    ('Sarpi', 'en', 'Sarpi'),
    ('Sarpi', 'kk', 'Сарпи')
) AS t(original_name, language_code, name)
JOIN geography.country c ON c.iso_code = 'GE'
JOIN geography.city ci ON ci.country_id = c.id AND ci.original_name = t.original_name;

-- Azerbaijan
INSERT INTO geography.country (iso_code, phone_code, currency) VALUES ('AZ', '+994', 'AZN');

INSERT INTO geography.country_translation (country_id, language_code, name)
SELECT c.id, t.language_code, t.name
FROM (VALUES
    ('ru', 'Азербайджан'),
    ('en', 'Azerbaijan'),
    ('kk', 'Әзірбайжан')
) AS t(language_code, name)
JOIN geography.country c ON c.iso_code = 'AZ';

INSERT INTO geography.city (country_id, original_name, city_type, latitude, longitude, timezone)
SELECT c.id, v.original_name, v.city_type, v.latitude, v.longitude, v.timezone
FROM (VALUES
    ('Baku', 'CITY', 40.4093, 49.8671, 'Asia/Baku'),
    ('Ganja', 'CITY', 40.6828, 46.3606, 'Asia/Baku'),
    ('Sheki', 'CITY', 41.1919, 47.1706, 'Asia/Baku'),
    ('Gabala', 'CITY', 40.9814, 47.8458, 'Asia/Baku'),
    ('Lankaran', 'CITY', 38.7529, 48.8475, 'Asia/Baku'),
    ('Quba', 'CITY', 41.3611, 48.5126, 'Asia/Baku'),
    ('Sumqayit', 'CITY', 40.5855, 49.6317, 'Asia/Baku'),
    ('Nakhchivan', 'CITY', 39.2090, 45.4122, 'Asia/Baku'),
    ('Shamakhi', 'CITY', 40.6319, 48.6364, 'Asia/Baku'),
    ('Gusar', 'CITY', 41.4275, 48.4306, 'Asia/Baku')
) AS v(original_name, city_type, latitude, longitude, timezone)
JOIN geography.country c ON c.iso_code = 'AZ';

INSERT INTO geography.city_translation (city_id, language_code, name)
SELECT ci.id, t.language_code, t.name
FROM (VALUES
    ('Baku', 'ru', 'Баку'),
    ('Baku', 'en', 'Baku'),
    ('Baku', 'kk', 'Баку'),
    ('Ganja', 'ru', 'Гянджа'),
    ('Ganja', 'en', 'Ganja'),
    ('Ganja', 'kk', 'Гянджа'),
    ('Sheki', 'ru', 'Шеки'),
    ('Sheki', 'en', 'Sheki'),
    ('Sheki', 'kk', 'Шеки'),
    ('Gabala', 'ru', 'Габала'),
    ('Gabala', 'en', 'Gabala'),
    ('Gabala', 'kk', 'Габала'),
    ('Lankaran', 'ru', 'Ленкорань'),
    ('Lankaran', 'en', 'Lankaran'),
    ('Lankaran', 'kk', 'Ленкорань'),
    ('Quba', 'ru', 'Куба'),
    ('Quba', 'en', 'Quba'),
    ('Quba', 'kk', 'Куба'),
    ('Sumqayit', 'ru', 'Сумгаит'),
    ('Sumqayit', 'en', 'Sumqayit'),
    ('Sumqayit', 'kk', 'Сумгаит'),
    ('Nakhchivan', 'ru', 'Нахичевань'),
    ('Nakhchivan', 'en', 'Nakhchivan'),
    ('Nakhchivan', 'kk', 'Нахичевань'),
    ('Shamakhi', 'ru', 'Шемаха'),
    ('Shamakhi', 'en', 'Shamakhi'),
    ('Shamakhi', 'kk', 'Шемаха'),
    ('Gusar', 'ru', 'Гусар'),
    ('Gusar', 'en', 'Gusar'),
    ('Gusar', 'kk', 'Гусар')
) AS t(original_name, language_code, name)
JOIN geography.country c ON c.iso_code = 'AZ'
JOIN geography.city ci ON ci.country_id = c.id AND ci.original_name = t.original_name;

-- Saudi Arabia
INSERT INTO geography.country (iso_code, phone_code, currency) VALUES ('SA', '+966', 'SAR');

INSERT INTO geography.country_translation (country_id, language_code, name)
SELECT c.id, t.language_code, t.name
FROM (VALUES
    ('ru', 'Саудовская Аравия'),
    ('en', 'Saudi Arabia'),
    ('kk', 'Сауд Арабиясы')
) AS t(language_code, name)
JOIN geography.country c ON c.iso_code = 'SA';

INSERT INTO geography.city (country_id, original_name, city_type, latitude, longitude, timezone)
SELECT c.id, v.original_name, v.city_type, v.latitude, v.longitude, v.timezone
FROM (VALUES
    ('Riyadh', 'CITY', 24.7136, 46.6753, 'Asia/Riyadh'),
    ('Jeddah', 'CITY', 21.4858, 39.1925, 'Asia/Riyadh'),
    ('Mecca', 'CITY', 21.3891, 39.8579, 'Asia/Riyadh'),
    ('Medina', 'CITY', 24.5247, 39.5692, 'Asia/Riyadh'),
    ('Dammam', 'CITY', 26.4207, 50.0888, 'Asia/Riyadh'),
    ('AlUla', 'CITY', 26.6085, 37.9232, 'Asia/Riyadh'),
    ('Abha', 'CITY', 18.2164, 42.5053, 'Asia/Riyadh'),
    ('Taif', 'CITY', 21.2854, 40.4150, 'Asia/Riyadh'),
    ('Tabuk', 'CITY', 28.3835, 36.5662, 'Asia/Riyadh'),
    ('Khobar', 'CITY', 26.2172, 50.1971, 'Asia/Riyadh'),
    ('NEOM', 'SETTLEMENT', 28.0000, 35.2000, 'Asia/Riyadh')
) AS v(original_name, city_type, latitude, longitude, timezone)
JOIN geography.country c ON c.iso_code = 'SA';

INSERT INTO geography.city_translation (city_id, language_code, name)
SELECT ci.id, t.language_code, t.name
FROM (VALUES
    ('Riyadh', 'ru', 'Эр-Рияд'),
    ('Riyadh', 'en', 'Riyadh'),
    ('Riyadh', 'kk', 'Эр-Рияд'),
    ('Jeddah', 'ru', 'Джидда'),
    ('Jeddah', 'en', 'Jeddah'),
    ('Jeddah', 'kk', 'Джидда'),
    ('Mecca', 'ru', 'Мекка'),
    ('Mecca', 'en', 'Mecca'),
    ('Mecca', 'kk', 'Мекка'),
    ('Medina', 'ru', 'Медина'),
    ('Medina', 'en', 'Medina'),
    ('Medina', 'kk', 'Медина'),
    ('Dammam', 'ru', 'Даммам'),
    ('Dammam', 'en', 'Dammam'),
    ('Dammam', 'kk', 'Даммам'),
    ('AlUla', 'ru', 'Эль-Ула'),
    ('AlUla', 'en', 'AlUla'),
    ('AlUla', 'kk', 'Эль-Ула'),
    ('Abha', 'ru', 'Абха'),
    ('Abha', 'en', 'Abha'),
    ('Abha', 'kk', 'Абха'),
    ('Taif', 'ru', 'Таиф'),
    ('Taif', 'en', 'Taif'),
    ('Taif', 'kk', 'Таиф'),
    ('Tabuk', 'ru', 'Табук'),
    ('Tabuk', 'en', 'Tabuk'),
    ('Tabuk', 'kk', 'Табук'),
    ('Khobar', 'ru', 'Эль-Хобар'),
    ('Khobar', 'en', 'Khobar'),
    ('Khobar', 'kk', 'Эль-Хобар'),
    ('NEOM', 'ru', 'Неом'),
    ('NEOM', 'en', 'NEOM'),
    ('NEOM', 'kk', 'Неом')
) AS t(original_name, language_code, name)
JOIN geography.country c ON c.iso_code = 'SA'
JOIN geography.city ci ON ci.country_id = c.id AND ci.original_name = t.original_name;

-- Greece
INSERT INTO geography.country (iso_code, phone_code, currency) VALUES ('GR', '+30', 'EUR');

INSERT INTO geography.country_translation (country_id, language_code, name)
SELECT c.id, t.language_code, t.name
FROM (VALUES
    ('ru', 'Греция'),
    ('en', 'Greece'),
    ('kk', 'Греция')
) AS t(language_code, name)
JOIN geography.country c ON c.iso_code = 'GR';

INSERT INTO geography.city (country_id, original_name, city_type, latitude, longitude, timezone)
SELECT c.id, v.original_name, v.city_type, v.latitude, v.longitude, v.timezone
FROM (VALUES
    ('Athens', 'CITY', 37.9838, 23.7275, 'Europe/Athens'),
    ('Thessaloniki', 'CITY', 40.6401, 22.9444, 'Europe/Athens'),
    ('Heraklion', 'CITY', 35.3387, 25.1442, 'Europe/Athens'),
    ('Chania', 'CITY', 35.5138, 24.0180, 'Europe/Athens'),
    ('Rhodes', 'CITY', 36.4349, 28.2176, 'Europe/Athens'),
    ('Corfu', 'CITY', 39.6243, 19.9217, 'Europe/Athens'),
    ('Santorini', 'CITY', 36.3932, 25.4615, 'Europe/Athens'),
    ('Mykonos', 'CITY', 37.4467, 25.3289, 'Europe/Athens'),
    ('Patras', 'CITY', 38.2466, 21.7346, 'Europe/Athens'),
    ('Kalambaka', 'CITY', 39.7050, 21.6300, 'Europe/Athens'),
    ('Nafplio', 'CITY', 37.5673, 22.8037, 'Europe/Athens'),
    ('Zakynthos', 'CITY', 37.7870, 20.8990, 'Europe/Athens')
) AS v(original_name, city_type, latitude, longitude, timezone)
JOIN geography.country c ON c.iso_code = 'GR';

INSERT INTO geography.city_translation (city_id, language_code, name)
SELECT ci.id, t.language_code, t.name
FROM (VALUES
    ('Athens', 'ru', 'Афины'),
    ('Athens', 'en', 'Athens'),
    ('Athens', 'kk', 'Афины'),
    ('Thessaloniki', 'ru', 'Салоники'),
    ('Thessaloniki', 'en', 'Thessaloniki'),
    ('Thessaloniki', 'kk', 'Салоники'),
    ('Heraklion', 'ru', 'Ираклион'),
    ('Heraklion', 'en', 'Heraklion'),
    ('Heraklion', 'kk', 'Ираклион'),
    ('Chania', 'ru', 'Ханья'),
    ('Chania', 'en', 'Chania'),
    ('Chania', 'kk', 'Ханья'),
    ('Rhodes', 'ru', 'Родос'),
    ('Rhodes', 'en', 'Rhodes'),
    ('Rhodes', 'kk', 'Родос'),
    ('Corfu', 'ru', 'Корфу'),
    ('Corfu', 'en', 'Corfu'),
    ('Corfu', 'kk', 'Корфу'),
    ('Santorini', 'ru', 'Санторини'),
    ('Santorini', 'en', 'Santorini'),
    ('Santorini', 'kk', 'Санторини'),
    ('Mykonos', 'ru', 'Миконос'),
    ('Mykonos', 'en', 'Mykonos'),
    ('Mykonos', 'kk', 'Миконос'),
    ('Patras', 'ru', 'Патры'),
    ('Patras', 'en', 'Patras'),
    ('Patras', 'kk', 'Патры'),
    ('Kalambaka', 'ru', 'Каламбака'),
    ('Kalambaka', 'en', 'Kalambaka'),
    ('Kalambaka', 'kk', 'Каламбака'),
    ('Nafplio', 'ru', 'Нафплион'),
    ('Nafplio', 'en', 'Nafplio'),
    ('Nafplio', 'kk', 'Нафплион'),
    ('Zakynthos', 'ru', 'Закинф'),
    ('Zakynthos', 'en', 'Zakynthos'),
    ('Zakynthos', 'kk', 'Закинф')
) AS t(original_name, language_code, name)
JOIN geography.country c ON c.iso_code = 'GR'
JOIN geography.city ci ON ci.country_id = c.id AND ci.original_name = t.original_name;

-- Czechia
INSERT INTO geography.country (iso_code, phone_code, currency) VALUES ('CZ', '+420', 'CZK');

INSERT INTO geography.country_translation (country_id, language_code, name)
SELECT c.id, t.language_code, t.name
FROM (VALUES
    ('ru', 'Чехия'),
    ('en', 'Czechia'),
    ('kk', 'Чехия')
) AS t(language_code, name)
JOIN geography.country c ON c.iso_code = 'CZ';

INSERT INTO geography.city (country_id, original_name, city_type, latitude, longitude, timezone)
SELECT c.id, v.original_name, v.city_type, v.latitude, v.longitude, v.timezone
FROM (VALUES
    ('Prague', 'CITY', 50.0755, 14.4378, 'Europe/Prague'),
    ('Brno', 'CITY', 49.1951, 16.6068, 'Europe/Prague'),
    ('Český Krumlov', 'CITY', 48.8127, 14.3175, 'Europe/Prague'),
    ('Karlovy Vary', 'CITY', 50.2319, 12.8720, 'Europe/Prague'),
    ('Plzeň', 'CITY', 49.7384, 13.3736, 'Europe/Prague'),
    ('Olomouc', 'CITY', 49.5938, 17.2509, 'Europe/Prague'),
    ('Kutná Hora', 'CITY', 49.9484, 15.2680, 'Europe/Prague'),
    ('Mariánské Lázně', 'CITY', 49.9647, 12.7014, 'Europe/Prague'),
    ('Ostrava', 'CITY', 49.8209, 18.2625, 'Europe/Prague')
) AS v(original_name, city_type, latitude, longitude, timezone)
JOIN geography.country c ON c.iso_code = 'CZ';

INSERT INTO geography.city_translation (city_id, language_code, name)
SELECT ci.id, t.language_code, t.name
FROM (VALUES
    ('Prague', 'ru', 'Прага'),
    ('Prague', 'en', 'Prague'),
    ('Prague', 'kk', 'Прага'),
    ('Brno', 'ru', 'Брно'),
    ('Brno', 'en', 'Brno'),
    ('Brno', 'kk', 'Брно'),
    ('Český Krumlov', 'ru', 'Чески-Крумлов'),
    ('Český Krumlov', 'en', 'Český Krumlov'),
    ('Český Krumlov', 'kk', 'Чески-Крумлов'),
    ('Karlovy Vary', 'ru', 'Карловы-Вары'),
    ('Karlovy Vary', 'en', 'Karlovy Vary'),
    ('Karlovy Vary', 'kk', 'Карловы-Вары'),
    ('Plzeň', 'ru', 'Пльзень'),
    ('Plzeň', 'en', 'Plzeň'),
    ('Plzeň', 'kk', 'Пльзень'),
    ('Olomouc', 'ru', 'Оломоуц'),
    ('Olomouc', 'en', 'Olomouc'),
    ('Olomouc', 'kk', 'Оломоуц'),
    ('Kutná Hora', 'ru', 'Кутна-Гора'),
    ('Kutná Hora', 'en', 'Kutná Hora'),
    ('Kutná Hora', 'kk', 'Кутна-Гора'),
    ('Mariánské Lázně', 'ru', 'Марианские-Лазни'),
    ('Mariánské Lázně', 'en', 'Mariánské Lázně'),
    ('Mariánské Lázně', 'kk', 'Марианские-Лазни'),
    ('Ostrava', 'ru', 'Острава'),
    ('Ostrava', 'en', 'Ostrava'),
    ('Ostrava', 'kk', 'Острава')
) AS t(original_name, language_code, name)
JOIN geography.country c ON c.iso_code = 'CZ'
JOIN geography.city ci ON ci.country_id = c.id AND ci.original_name = t.original_name;

-- Netherlands
INSERT INTO geography.country (iso_code, phone_code, currency) VALUES ('NL', '+31', 'EUR');

INSERT INTO geography.country_translation (country_id, language_code, name)
SELECT c.id, t.language_code, t.name
FROM (VALUES
    ('ru', 'Нидерланды'),
    ('en', 'Netherlands'),
    ('kk', 'Нидерланд')
) AS t(language_code, name)
JOIN geography.country c ON c.iso_code = 'NL';

INSERT INTO geography.city (country_id, original_name, city_type, latitude, longitude, timezone)
SELECT c.id, v.original_name, v.city_type, v.latitude, v.longitude, v.timezone
FROM (VALUES
    ('Amsterdam', 'CITY', 52.3676, 4.9041, 'Europe/Amsterdam'),
    ('Rotterdam', 'CITY', 51.9244, 4.4777, 'Europe/Amsterdam'),
    ('The Hague', 'CITY', 52.0705, 4.3007, 'Europe/Amsterdam'),
    ('Utrecht', 'CITY', 52.0907, 5.1214, 'Europe/Amsterdam'),
    ('Eindhoven', 'CITY', 51.4416, 5.4697, 'Europe/Amsterdam'),
    ('Haarlem', 'CITY', 52.3874, 4.6462, 'Europe/Amsterdam'),
    ('Delft', 'CITY', 52.0116, 4.3571, 'Europe/Amsterdam'),
    ('Leiden', 'CITY', 52.1601, 4.4970, 'Europe/Amsterdam'),
    ('Maastricht', 'CITY', 50.8514, 5.6910, 'Europe/Amsterdam'),
    ('Groningen', 'CITY', 53.2194, 6.5665, 'Europe/Amsterdam')
) AS v(original_name, city_type, latitude, longitude, timezone)
JOIN geography.country c ON c.iso_code = 'NL';

INSERT INTO geography.city_translation (city_id, language_code, name)
SELECT ci.id, t.language_code, t.name
FROM (VALUES
    ('Amsterdam', 'ru', 'Амстердам'),
    ('Amsterdam', 'en', 'Amsterdam'),
    ('Amsterdam', 'kk', 'Амстердам'),
    ('Rotterdam', 'ru', 'Роттердам'),
    ('Rotterdam', 'en', 'Rotterdam'),
    ('Rotterdam', 'kk', 'Роттердам'),
    ('The Hague', 'ru', 'Гаага'),
    ('The Hague', 'en', 'The Hague'),
    ('The Hague', 'kk', 'Гаага'),
    ('Utrecht', 'ru', 'Утрехт'),
    ('Utrecht', 'en', 'Utrecht'),
    ('Utrecht', 'kk', 'Утрехт'),
    ('Eindhoven', 'ru', 'Эйндховен'),
    ('Eindhoven', 'en', 'Eindhoven'),
    ('Eindhoven', 'kk', 'Эйндховен'),
    ('Haarlem', 'ru', 'Харлем'),
    ('Haarlem', 'en', 'Haarlem'),
    ('Haarlem', 'kk', 'Харлем'),
    ('Delft', 'ru', 'Делфт'),
    ('Delft', 'en', 'Delft'),
    ('Delft', 'kk', 'Делфт'),
    ('Leiden', 'ru', 'Лейден'),
    ('Leiden', 'en', 'Leiden'),
    ('Leiden', 'kk', 'Лейден'),
    ('Maastricht', 'ru', 'Маастрихт'),
    ('Maastricht', 'en', 'Maastricht'),
    ('Maastricht', 'kk', 'Маастрихт'),
    ('Groningen', 'ru', 'Гронинген'),
    ('Groningen', 'en', 'Groningen'),
    ('Groningen', 'kk', 'Гронинген')
) AS t(original_name, language_code, name)
JOIN geography.country c ON c.iso_code = 'NL'
JOIN geography.city ci ON ci.country_id = c.id AND ci.original_name = t.original_name;

-- Belgium
INSERT INTO geography.country (iso_code, phone_code, currency) VALUES ('BE', '+32', 'EUR');

INSERT INTO geography.country_translation (country_id, language_code, name)
SELECT c.id, t.language_code, t.name
FROM (VALUES
    ('ru', 'Бельгия'),
    ('en', 'Belgium'),
    ('kk', 'Бельгия')
) AS t(language_code, name)
JOIN geography.country c ON c.iso_code = 'BE';

INSERT INTO geography.city (country_id, original_name, city_type, latitude, longitude, timezone)
SELECT c.id, v.original_name, v.city_type, v.latitude, v.longitude, v.timezone
FROM (VALUES
    ('Brussels', 'CITY', 50.8503, 4.3517, 'Europe/Brussels'),
    ('Bruges', 'CITY', 51.2093, 3.2247, 'Europe/Brussels'),
    ('Antwerp', 'CITY', 51.2194, 4.4025, 'Europe/Brussels'),
    ('Ghent', 'CITY', 51.0543, 3.7174, 'Europe/Brussels'),
    ('Liège', 'CITY', 50.6326, 5.5797, 'Europe/Brussels'),
    ('Leuven', 'CITY', 50.8798, 4.7005, 'Europe/Brussels'),
    ('Namur', 'CITY', 50.4674, 4.8720, 'Europe/Brussels'),
    ('Ostend', 'CITY', 51.2154, 2.9287, 'Europe/Brussels'),
    ('Dinant', 'CITY', 50.2606, 4.9122, 'Europe/Brussels')
) AS v(original_name, city_type, latitude, longitude, timezone)
JOIN geography.country c ON c.iso_code = 'BE';

INSERT INTO geography.city_translation (city_id, language_code, name)
SELECT ci.id, t.language_code, t.name
FROM (VALUES
    ('Brussels', 'ru', 'Брюссель'),
    ('Brussels', 'en', 'Brussels'),
    ('Brussels', 'kk', 'Брюссель'),
    ('Bruges', 'ru', 'Брюгге'),
    ('Bruges', 'en', 'Bruges'),
    ('Bruges', 'kk', 'Брюгге'),
    ('Antwerp', 'ru', 'Антверпен'),
    ('Antwerp', 'en', 'Antwerp'),
    ('Antwerp', 'kk', 'Антверпен'),
    ('Ghent', 'ru', 'Гент'),
    ('Ghent', 'en', 'Ghent'),
    ('Ghent', 'kk', 'Гент'),
    ('Liège', 'ru', 'Льеж'),
    ('Liège', 'en', 'Liège'),
    ('Liège', 'kk', 'Льеж'),
    ('Leuven', 'ru', 'Лёвен'),
    ('Leuven', 'en', 'Leuven'),
    ('Leuven', 'kk', 'Лёвен'),
    ('Namur', 'ru', 'Намюр'),
    ('Namur', 'en', 'Namur'),
    ('Namur', 'kk', 'Намюр'),
    ('Ostend', 'ru', 'Остенде'),
    ('Ostend', 'en', 'Ostend'),
    ('Ostend', 'kk', 'Остенде'),
    ('Dinant', 'ru', 'Динан'),
    ('Dinant', 'en', 'Dinant'),
    ('Dinant', 'kk', 'Динан')
) AS t(original_name, language_code, name)
JOIN geography.country c ON c.iso_code = 'BE'
JOIN geography.city ci ON ci.country_id = c.id AND ci.original_name = t.original_name;

-- Croatia
INSERT INTO geography.country (iso_code, phone_code, currency) VALUES ('HR', '+385', 'EUR');

INSERT INTO geography.country_translation (country_id, language_code, name)
SELECT c.id, t.language_code, t.name
FROM (VALUES
    ('ru', 'Хорватия'),
    ('en', 'Croatia'),
    ('kk', 'Хорватия')
) AS t(language_code, name)
JOIN geography.country c ON c.iso_code = 'HR';

INSERT INTO geography.city (country_id, original_name, city_type, latitude, longitude, timezone)
SELECT c.id, v.original_name, v.city_type, v.latitude, v.longitude, v.timezone
FROM (VALUES
    ('Zagreb', 'CITY', 45.8150, 15.9819, 'Europe/Zagreb'),
    ('Dubrovnik', 'CITY', 42.6507, 18.0944, 'Europe/Zagreb'),
    ('Split', 'CITY', 43.5081, 16.4402, 'Europe/Zagreb'),
    ('Zadar', 'CITY', 44.1194, 15.2314, 'Europe/Zagreb'),
    ('Pula', 'CITY', 44.8666, 13.8496, 'Europe/Zagreb'),
    ('Rovinj', 'CITY', 45.0812, 13.6387, 'Europe/Zagreb'),
    ('Hvar', 'CITY', 43.1729, 16.4411, 'Europe/Zagreb'),
    ('Šibenik', 'CITY', 43.7350, 15.8952, 'Europe/Zagreb'),
    ('Rijeka', 'CITY', 45.3271, 14.4422, 'Europe/Zagreb'),
    ('Plitvice Lakes', 'SETTLEMENT', 44.8654, 15.5820, 'Europe/Zagreb')
) AS v(original_name, city_type, latitude, longitude, timezone)
JOIN geography.country c ON c.iso_code = 'HR';

INSERT INTO geography.city_translation (city_id, language_code, name)
SELECT ci.id, t.language_code, t.name
FROM (VALUES
    ('Zagreb', 'ru', 'Загреб'),
    ('Zagreb', 'en', 'Zagreb'),
    ('Zagreb', 'kk', 'Загреб'),
    ('Dubrovnik', 'ru', 'Дубровник'),
    ('Dubrovnik', 'en', 'Dubrovnik'),
    ('Dubrovnik', 'kk', 'Дубровник'),
    ('Split', 'ru', 'Сплит'),
    ('Split', 'en', 'Split'),
    ('Split', 'kk', 'Сплит'),
    ('Zadar', 'ru', 'Задар'),
    ('Zadar', 'en', 'Zadar'),
    ('Zadar', 'kk', 'Задар'),
    ('Pula', 'ru', 'Пула'),
    ('Pula', 'en', 'Pula'),
    ('Pula', 'kk', 'Пула'),
    ('Rovinj', 'ru', 'Ровинь'),
    ('Rovinj', 'en', 'Rovinj'),
    ('Rovinj', 'kk', 'Ровинь'),
    ('Hvar', 'ru', 'Хвар'),
    ('Hvar', 'en', 'Hvar'),
    ('Hvar', 'kk', 'Хвар'),
    ('Šibenik', 'ru', 'Шибеник'),
    ('Šibenik', 'en', 'Šibenik'),
    ('Šibenik', 'kk', 'Шибеник'),
    ('Rijeka', 'ru', 'Риека'),
    ('Rijeka', 'en', 'Rijeka'),
    ('Rijeka', 'kk', 'Риека'),
    ('Plitvice Lakes', 'ru', 'Плитвицкие озёра'),
    ('Plitvice Lakes', 'en', 'Plitvice Lakes'),
    ('Plitvice Lakes', 'kk', 'Плитвицкие озёра')
) AS t(original_name, language_code, name)
JOIN geography.country c ON c.iso_code = 'HR'
JOIN geography.city ci ON ci.country_id = c.id AND ci.original_name = t.original_name;

-- Norway
INSERT INTO geography.country (iso_code, phone_code, currency) VALUES ('NO', '+47', 'NOK');

INSERT INTO geography.country_translation (country_id, language_code, name)
SELECT c.id, t.language_code, t.name
FROM (VALUES
    ('ru', 'Норвегия'),
    ('en', 'Norway'),
    ('kk', 'Норвегия')
) AS t(language_code, name)
JOIN geography.country c ON c.iso_code = 'NO';

INSERT INTO geography.city (country_id, original_name, city_type, latitude, longitude, timezone)
SELECT c.id, v.original_name, v.city_type, v.latitude, v.longitude, v.timezone
FROM (VALUES
    ('Oslo', 'CITY', 59.9139, 10.7522, 'Europe/Oslo'),
    ('Bergen', 'CITY', 60.3913, 5.3221, 'Europe/Oslo'),
    ('Tromsø', 'CITY', 69.6492, 18.9553, 'Europe/Oslo'),
    ('Trondheim', 'CITY', 63.4305, 10.3951, 'Europe/Oslo'),
    ('Stavanger', 'CITY', 58.9700, 5.7331, 'Europe/Oslo'),
    ('Ålesund', 'CITY', 62.4722, 6.1549, 'Europe/Oslo'),
    ('Lofoten', 'SETTLEMENT', 68.2093, 13.6086, 'Europe/Oslo'),
    ('Bodø', 'CITY', 67.2804, 14.4049, 'Europe/Oslo'),
    ('Kristiansand', 'CITY', 58.1599, 8.0182, 'Europe/Oslo')
) AS v(original_name, city_type, latitude, longitude, timezone)
JOIN geography.country c ON c.iso_code = 'NO';

INSERT INTO geography.city_translation (city_id, language_code, name)
SELECT ci.id, t.language_code, t.name
FROM (VALUES
    ('Oslo', 'ru', 'Осло'),
    ('Oslo', 'en', 'Oslo'),
    ('Oslo', 'kk', 'Осло'),
    ('Bergen', 'ru', 'Берген'),
    ('Bergen', 'en', 'Bergen'),
    ('Bergen', 'kk', 'Берген'),
    ('Tromsø', 'ru', 'Тромсё'),
    ('Tromsø', 'en', 'Tromsø'),
    ('Tromsø', 'kk', 'Тромсё'),
    ('Trondheim', 'ru', 'Тронхейм'),
    ('Trondheim', 'en', 'Trondheim'),
    ('Trondheim', 'kk', 'Тронхейм'),
    ('Stavanger', 'ru', 'Ставангер'),
    ('Stavanger', 'en', 'Stavanger'),
    ('Stavanger', 'kk', 'Ставангер'),
    ('Ålesund', 'ru', 'Олесунн'),
    ('Ålesund', 'en', 'Ålesund'),
    ('Ålesund', 'kk', 'Олесунн'),
    ('Lofoten', 'ru', 'Лофотены'),
    ('Lofoten', 'en', 'Lofoten'),
    ('Lofoten', 'kk', 'Лофотены'),
    ('Bodø', 'ru', 'Будё'),
    ('Bodø', 'en', 'Bodø'),
    ('Bodø', 'kk', 'Будё'),
    ('Kristiansand', 'ru', 'Кристиансанн'),
    ('Kristiansand', 'en', 'Kristiansand'),
    ('Kristiansand', 'kk', 'Кристиансанн')
) AS t(original_name, language_code, name)
JOIN geography.country c ON c.iso_code = 'NO'
JOIN geography.city ci ON ci.country_id = c.id AND ci.original_name = t.original_name;

-- Denmark
INSERT INTO geography.country (iso_code, phone_code, currency) VALUES ('DK', '+45', 'DKK');

INSERT INTO geography.country_translation (country_id, language_code, name)
SELECT c.id, t.language_code, t.name
FROM (VALUES
    ('ru', 'Дания'),
    ('en', 'Denmark'),
    ('kk', 'Дания')
) AS t(language_code, name)
JOIN geography.country c ON c.iso_code = 'DK';

INSERT INTO geography.city (country_id, original_name, city_type, latitude, longitude, timezone)
SELECT c.id, v.original_name, v.city_type, v.latitude, v.longitude, v.timezone
FROM (VALUES
    ('Copenhagen', 'CITY', 55.6761, 12.5683, 'Europe/Copenhagen'),
    ('Aarhus', 'CITY', 56.1629, 10.2039, 'Europe/Copenhagen'),
    ('Odense', 'CITY', 55.4038, 10.4024, 'Europe/Copenhagen'),
    ('Aalborg', 'CITY', 57.0488, 9.9217, 'Europe/Copenhagen'),
    ('Roskilde', 'CITY', 55.6415, 12.0803, 'Europe/Copenhagen'),
    ('Billund', 'CITY', 55.7300, 9.1170, 'Europe/Copenhagen'),
    ('Helsingør', 'CITY', 56.0361, 12.6136, 'Europe/Copenhagen'),
    ('Skagen', 'CITY', 57.7209, 10.5839, 'Europe/Copenhagen')
) AS v(original_name, city_type, latitude, longitude, timezone)
JOIN geography.country c ON c.iso_code = 'DK';

INSERT INTO geography.city_translation (city_id, language_code, name)
SELECT ci.id, t.language_code, t.name
FROM (VALUES
    ('Copenhagen', 'ru', 'Копенгаген'),
    ('Copenhagen', 'en', 'Copenhagen'),
    ('Copenhagen', 'kk', 'Копенгаген'),
    ('Aarhus', 'ru', 'Орхус'),
    ('Aarhus', 'en', 'Aarhus'),
    ('Aarhus', 'kk', 'Орхус'),
    ('Odense', 'ru', 'Оденсе'),
    ('Odense', 'en', 'Odense'),
    ('Odense', 'kk', 'Оденсе'),
    ('Aalborg', 'ru', 'Ольборг'),
    ('Aalborg', 'en', 'Aalborg'),
    ('Aalborg', 'kk', 'Ольборг'),
    ('Roskilde', 'ru', 'Роскилле'),
    ('Roskilde', 'en', 'Roskilde'),
    ('Roskilde', 'kk', 'Роскилле'),
    ('Billund', 'ru', 'Биллунн'),
    ('Billund', 'en', 'Billund'),
    ('Billund', 'kk', 'Биллунн'),
    ('Helsingør', 'ru', 'Хельсингёр'),
    ('Helsingør', 'en', 'Helsingør'),
    ('Helsingør', 'kk', 'Хельсингёр'),
    ('Skagen', 'ru', 'Скаген'),
    ('Skagen', 'en', 'Skagen'),
    ('Skagen', 'kk', 'Скаген')
) AS t(original_name, language_code, name)
JOIN geography.country c ON c.iso_code = 'DK'
JOIN geography.city ci ON ci.country_id = c.id AND ci.original_name = t.original_name;

-- Finland
INSERT INTO geography.country (iso_code, phone_code, currency) VALUES ('FI', '+358', 'EUR');

INSERT INTO geography.country_translation (country_id, language_code, name)
SELECT c.id, t.language_code, t.name
FROM (VALUES
    ('ru', 'Финляндия'),
    ('en', 'Finland'),
    ('kk', 'Финляндия')
) AS t(language_code, name)
JOIN geography.country c ON c.iso_code = 'FI';

INSERT INTO geography.city (country_id, original_name, city_type, latitude, longitude, timezone)
SELECT c.id, v.original_name, v.city_type, v.latitude, v.longitude, v.timezone
FROM (VALUES
    ('Helsinki', 'CITY', 60.1699, 24.9384, 'Europe/Helsinki'),
    ('Tampere', 'CITY', 61.4978, 23.7610, 'Europe/Helsinki'),
    ('Turku', 'CITY', 60.4518, 22.2666, 'Europe/Helsinki'),
    ('Rovaniemi', 'CITY', 66.5039, 25.7294, 'Europe/Helsinki'),
    ('Oulu', 'CITY', 65.0121, 25.4651, 'Europe/Helsinki'),
    ('Porvoo', 'CITY', 60.3923, 25.6651, 'Europe/Helsinki'),
    ('Levi', 'SETTLEMENT', 67.8040, 24.8020, 'Europe/Helsinki'),
    ('Savonlinna', 'CITY', 61.8690, 28.8800, 'Europe/Helsinki'),
    ('Lahti', 'CITY', 60.9827, 25.6612, 'Europe/Helsinki')
) AS v(original_name, city_type, latitude, longitude, timezone)
JOIN geography.country c ON c.iso_code = 'FI';

INSERT INTO geography.city_translation (city_id, language_code, name)
SELECT ci.id, t.language_code, t.name
FROM (VALUES
    ('Helsinki', 'ru', 'Хельсинки'),
    ('Helsinki', 'en', 'Helsinki'),
    ('Helsinki', 'kk', 'Хельсинки'),
    ('Tampere', 'ru', 'Тампере'),
    ('Tampere', 'en', 'Tampere'),
    ('Tampere', 'kk', 'Тампере'),
    ('Turku', 'ru', 'Турку'),
    ('Turku', 'en', 'Turku'),
    ('Turku', 'kk', 'Турку'),
    ('Rovaniemi', 'ru', 'Рованиеми'),
    ('Rovaniemi', 'en', 'Rovaniemi'),
    ('Rovaniemi', 'kk', 'Рованиеми'),
    ('Oulu', 'ru', 'Оулу'),
    ('Oulu', 'en', 'Oulu'),
    ('Oulu', 'kk', 'Оулу'),
    ('Porvoo', 'ru', 'Порвоо'),
    ('Porvoo', 'en', 'Porvoo'),
    ('Porvoo', 'kk', 'Порвоо'),
    ('Levi', 'ru', 'Леви'),
    ('Levi', 'en', 'Levi'),
    ('Levi', 'kk', 'Леви'),
    ('Savonlinna', 'ru', 'Савонлинна'),
    ('Savonlinna', 'en', 'Savonlinna'),
    ('Savonlinna', 'kk', 'Савонлинна'),
    ('Lahti', 'ru', 'Лахти'),
    ('Lahti', 'en', 'Lahti'),
    ('Lahti', 'kk', 'Лахти')
) AS t(original_name, language_code, name)
JOIN geography.country c ON c.iso_code = 'FI'
JOIN geography.city ci ON ci.country_id = c.id AND ci.original_name = t.original_name;

-- Ireland
INSERT INTO geography.country (iso_code, phone_code, currency) VALUES ('IE', '+353', 'EUR');

INSERT INTO geography.country_translation (country_id, language_code, name)
SELECT c.id, t.language_code, t.name
FROM (VALUES
    ('ru', 'Ирландия'),
    ('en', 'Ireland'),
    ('kk', 'Ирландия')
) AS t(language_code, name)
JOIN geography.country c ON c.iso_code = 'IE';

INSERT INTO geography.city (country_id, original_name, city_type, latitude, longitude, timezone)
SELECT c.id, v.original_name, v.city_type, v.latitude, v.longitude, v.timezone
FROM (VALUES
    ('Dublin', 'CITY', 53.3498, -6.2603, 'Europe/Dublin'),
    ('Cork', 'CITY', 51.8985, -8.4756, 'Europe/Dublin'),
    ('Galway', 'CITY', 53.2707, -9.0568, 'Europe/Dublin'),
    ('Limerick', 'CITY', 52.6638, -8.6267, 'Europe/Dublin'),
    ('Killarney', 'CITY', 52.0599, -9.5044, 'Europe/Dublin'),
    ('Kilkenny', 'CITY', 52.6541, -7.2448, 'Europe/Dublin'),
    ('Dingle', 'CITY', 52.1409, -10.2686, 'Europe/Dublin'),
    ('Waterford', 'CITY', 52.2593, -7.1101, 'Europe/Dublin')
) AS v(original_name, city_type, latitude, longitude, timezone)
JOIN geography.country c ON c.iso_code = 'IE';

INSERT INTO geography.city_translation (city_id, language_code, name)
SELECT ci.id, t.language_code, t.name
FROM (VALUES
    ('Dublin', 'ru', 'Дублин'),
    ('Dublin', 'en', 'Dublin'),
    ('Dublin', 'kk', 'Дублин'),
    ('Cork', 'ru', 'Корк'),
    ('Cork', 'en', 'Cork'),
    ('Cork', 'kk', 'Корк'),
    ('Galway', 'ru', 'Голуэй'),
    ('Galway', 'en', 'Galway'),
    ('Galway', 'kk', 'Голуэй'),
    ('Limerick', 'ru', 'Лимерик'),
    ('Limerick', 'en', 'Limerick'),
    ('Limerick', 'kk', 'Лимерик'),
    ('Killarney', 'ru', 'Килларни'),
    ('Killarney', 'en', 'Killarney'),
    ('Killarney', 'kk', 'Килларни'),
    ('Kilkenny', 'ru', 'Килкенни'),
    ('Kilkenny', 'en', 'Kilkenny'),
    ('Kilkenny', 'kk', 'Килкенни'),
    ('Dingle', 'ru', 'Дингл'),
    ('Dingle', 'en', 'Dingle'),
    ('Dingle', 'kk', 'Дингл'),
    ('Waterford', 'ru', 'Уотерфорд'),
    ('Waterford', 'en', 'Waterford'),
    ('Waterford', 'kk', 'Уотерфорд')
) AS t(original_name, language_code, name)
JOIN geography.country c ON c.iso_code = 'IE'
JOIN geography.city ci ON ci.country_id = c.id AND ci.original_name = t.original_name;

-- Montenegro
INSERT INTO geography.country (iso_code, phone_code, currency) VALUES ('ME', '+382', 'EUR');

INSERT INTO geography.country_translation (country_id, language_code, name)
SELECT c.id, t.language_code, t.name
FROM (VALUES
    ('ru', 'Черногория'),
    ('en', 'Montenegro'),
    ('kk', 'Черногория')
) AS t(language_code, name)
JOIN geography.country c ON c.iso_code = 'ME';

INSERT INTO geography.city (country_id, original_name, city_type, latitude, longitude, timezone)
SELECT c.id, v.original_name, v.city_type, v.latitude, v.longitude, v.timezone
FROM (VALUES
    ('Podgorica', 'CITY', 42.4304, 19.2594, 'Europe/Podgorica'),
    ('Kotor', 'CITY', 42.4247, 18.7712, 'Europe/Podgorica'),
    ('Budva', 'CITY', 42.2864, 18.8400, 'Europe/Podgorica'),
    ('Herceg Novi', 'CITY', 42.4531, 18.5375, 'Europe/Podgorica'),
    ('Tivat', 'CITY', 42.4364, 18.6961, 'Europe/Podgorica'),
    ('Bar', 'CITY', 42.0937, 19.1003, 'Europe/Podgorica'),
    ('Ulcinj', 'CITY', 41.9294, 19.2244, 'Europe/Podgorica'),
    ('Cetinje', 'CITY', 42.3931, 18.9115, 'Europe/Podgorica'),
    ('Žabljak', 'CITY', 43.1544, 19.1221, 'Europe/Podgorica')
) AS v(original_name, city_type, latitude, longitude, timezone)
JOIN geography.country c ON c.iso_code = 'ME';

INSERT INTO geography.city_translation (city_id, language_code, name)
SELECT ci.id, t.language_code, t.name
FROM (VALUES
    ('Podgorica', 'ru', 'Подгорица'),
    ('Podgorica', 'en', 'Podgorica'),
    ('Podgorica', 'kk', 'Подгорица'),
    ('Kotor', 'ru', 'Котор'),
    ('Kotor', 'en', 'Kotor'),
    ('Kotor', 'kk', 'Котор'),
    ('Budva', 'ru', 'Будва'),
    ('Budva', 'en', 'Budva'),
    ('Budva', 'kk', 'Будва'),
    ('Herceg Novi', 'ru', 'Херцег-Нови'),
    ('Herceg Novi', 'en', 'Herceg Novi'),
    ('Herceg Novi', 'kk', 'Херцег-Нови'),
    ('Tivat', 'ru', 'Тиват'),
    ('Tivat', 'en', 'Tivat'),
    ('Tivat', 'kk', 'Тиват'),
    ('Bar', 'ru', 'Бар'),
    ('Bar', 'en', 'Bar'),
    ('Bar', 'kk', 'Бар'),
    ('Ulcinj', 'ru', 'Улцинь'),
    ('Ulcinj', 'en', 'Ulcinj'),
    ('Ulcinj', 'kk', 'Улцинь'),
    ('Cetinje', 'ru', 'Цетине'),
    ('Cetinje', 'en', 'Cetinje'),
    ('Cetinje', 'kk', 'Цетине'),
    ('Žabljak', 'ru', 'Жабляк'),
    ('Žabljak', 'en', 'Žabljak'),
    ('Žabljak', 'kk', 'Жабляк')
) AS t(original_name, language_code, name)
JOIN geography.country c ON c.iso_code = 'ME'
JOIN geography.city ci ON ci.country_id = c.id AND ci.original_name = t.original_name;
