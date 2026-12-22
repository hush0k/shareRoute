-- Вход через Google: у таких пользователей нет пароля, зато есть стабильный идентификатор Google (sub)
ALTER TABLE auth.credentials ALTER COLUMN hashed_password DROP NOT NULL;
ALTER TABLE auth.credentials ADD COLUMN google_sub VARCHAR(255);
ALTER TABLE auth.credentials ADD CONSTRAINT uq_credentials_google_sub UNIQUE (google_sub);
