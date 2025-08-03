-- ChatGPT Clone adatbázis inicializálás
-- PostgreSQL script

-- Adatbázis létrehozása (ha nem létezik)
-- FIGYELEM: Ezt a parancsot postgres superuser-rel kell futtatni
-- CREATE DATABASE chatgpt_clone;

-- Felhasználó és jogosultságok beállítása
-- CREATE USER chatgpt_user WITH PASSWORD 'strong_password_here';
-- GRANT ALL PRIVILEGES ON DATABASE chatgpt_clone TO chatgpt_user;

-- Kapcsolódás a chatgpt_clone adatbázishoz
\c chatgpt_clone;

-- Chats tábla létrehozása
CREATE TABLE IF NOT EXISTS chats (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Messages tábla létrehozása
CREATE TABLE IF NOT EXISTS messages (
    id BIGSERIAL PRIMARY KEY,
    type VARCHAR(20) NOT NULL CHECK (type IN ('USER', 'ASSISTANT')),
    content TEXT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    chat_id BIGINT NOT NULL,
    FOREIGN KEY (chat_id) REFERENCES chats(id) ON DELETE CASCADE
);

-- Indexek létrehozása a jobb teljesítményért
CREATE INDEX IF NOT EXISTS idx_messages_chat_id ON messages(chat_id);
CREATE INDEX IF NOT EXISTS idx_messages_created_at ON messages(created_at);
CREATE INDEX IF NOT EXISTS idx_chats_created_at ON chats(created_at);
CREATE INDEX IF NOT EXISTS idx_chats_updated_at ON chats(updated_at);

-- Updated_at automatikus frissítése trigger-rel
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- Trigger hozzáadása a chats táblához
DROP TRIGGER IF EXISTS update_chats_updated_at ON chats;
CREATE TRIGGER update_chats_updated_at
    BEFORE UPDATE ON chats
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

-- Minta adatok beszúrása (opcionális)
INSERT INTO chats (title, created_at, updated_at) VALUES
('Első beszélgetés', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Programozásról', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Spring Boot tanulás', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
ON CONFLICT DO NOTHING;

-- Minta üzenetek (ha vannak chatok)
INSERT INTO messages (type, content, chat_id, created_at) 
SELECT 'USER', 'Szia! Ez egy teszt üzenet.', c.id, CURRENT_TIMESTAMP
FROM chats c 
WHERE c.title = 'Első beszélgetés'
AND NOT EXISTS (SELECT 1 FROM messages WHERE chat_id = c.id);

INSERT INTO messages (type, content, chat_id, created_at) 
SELECT 'ASSISTANT', 'Helló! Szuper, hogy kipróbálod a ChatGPT klónt. Miben segíthetek?', c.id, CURRENT_TIMESTAMP + INTERVAL '1 second'
FROM chats c 
WHERE c.title = 'Első beszélgetés'
AND EXISTS (SELECT 1 FROM messages WHERE chat_id = c.id AND type = 'USER');

-- Statisztikák megtekintése
SELECT 
    'Chats' as table_name, 
    COUNT(*) as record_count 
FROM chats
UNION ALL
SELECT 
    'Messages' as table_name, 
    COUNT(*) as record_count 
FROM messages;

-- Jogosultságok beállítása (ha külön felhasználót használunk)
-- GRANT SELECT, INSERT, UPDATE, DELETE ON chats TO chatgpt_user;
-- GRANT SELECT, INSERT, UPDATE, DELETE ON messages TO chatgpt_user;
-- GRANT USAGE, SELECT ON SEQUENCE chats_id_seq TO chatgpt_user;
-- GRANT USAGE, SELECT ON SEQUENCE messages_id_seq TO chatgpt_user;

COMMIT;