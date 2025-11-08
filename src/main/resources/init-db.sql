-- Создание таблиц согласно ER-модели

-- Таблица account
CREATE TABLE IF NOT EXISTS account (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    email VARCHAR(255) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Таблица group (в кавычках потому что group - зарезервированное слово)
CREATE TABLE IF NOT EXISTS "group" (
    id SERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description TEXT
);

-- Таблица card
CREATE TABLE IF NOT EXISTS card (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(255) NOT NULL,
    mana_cost VARCHAR(50),
    card_type TEXT,
    set_title VARCHAR(100),
    oracle_text TEXT,
    power INTEGER,
    toughness INTEGER,
    abilities JSONB,
    equipment JSONB,
    inventory JSONB,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Таблица student
CREATE TABLE IF NOT EXISTS student (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    account_id UUID REFERENCES account(id),
    username VARCHAR(100) UNIQUE NOT NULL,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    group_id INTEGER REFERENCES "group"(id),
    card_id UUID REFERENCES card(id),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Заполняем таблицу групп
INSERT INTO "group" (id, name, description) VALUES
(1, 'IKBO-01-21', 'Группа 1'),
(2, 'IKBO-02-21', 'Группа 2'),
(3, 'IKBO-03-21', 'Группа 3')
ON CONFLICT (id) DO NOTHING;

-- Создаем тестового пользователя
INSERT INTO account (id, email, password) VALUES
('11111111-1111-1111-1111-111111111111', 'test@mail.ru', 'hashed_password')
ON CONFLICT (id) DO NOTHING;

-- Создаем тестовую карту
INSERT INTO card (id, name, mana_cost, card_type, set_title, oracle_text, power, toughness, abilities) VALUES
('22222222-2222-2222-2222-222222222222',
 'Dark Knight',
 '{2}{B}{B}',
 'Legendary Creature - Vampire Knight',
 'CBR',
 'First strike, deathtouch',
 3,
 2,
 '[{"ability": "FirstStrike"}, {"ability": "Deathtouch"}]')
ON CONFLICT (id) DO NOTHING;

-- Создаем тестового студента
INSERT INTO student (id, account_id, username, first_name, last_name, group_id, card_id) VALUES
('33333333-3333-3333-3333-333333333333',
 '11111111-1111-1111-1111-111111111111',
 'ivanov',
 'Ivan',
 'Ivanov',
 1,
 '22222222-2222-2222-2222-222222222222')
ON CONFLICT (id) DO NOTHING;