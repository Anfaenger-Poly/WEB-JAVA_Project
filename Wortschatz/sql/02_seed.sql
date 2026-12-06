-- =====================================================================
--  샘플 단어 (시험을 바로 해 볼 수 있도록 품사별로 여러 개)
-- =====================================================================
INSERT INTO word(word_no, word, pos, meaning, grammar, example) VALUES (seq_word_no.NEXTVAL, 'Haus', '명사', '집', 'das, ¨-er', 'Das Haus hat einen großen Garten.');
INSERT INTO word(word_no, word, pos, meaning, grammar, example) VALUES (seq_word_no.NEXTVAL, 'Hund', '명사', '개', 'der, -e', 'Der Hund schläft auf dem Sofa.');
INSERT INTO word(word_no, word, pos, meaning, grammar, example) VALUES (seq_word_no.NEXTVAL, 'Katze', '명사', '고양이', 'die, -n', 'Die Katze trinkt Milch.');
INSERT INTO word(word_no, word, pos, meaning, grammar, example) VALUES (seq_word_no.NEXTVAL, 'Buch', '명사', '책', 'das, ¨-er', 'Ich lese ein Buch.');
INSERT INTO word(word_no, word, pos, meaning, grammar, example) VALUES (seq_word_no.NEXTVAL, 'Straße', '명사', '길, 거리', 'die, -n', 'Die Straße ist lang.');
INSERT INTO word(word_no, word, pos, meaning, grammar, example) VALUES (seq_word_no.NEXTVAL, 'Brot', '명사', '빵', 'das, -e', 'Ich esse Brot zum Frühstück.');
INSERT INTO word(word_no, word, pos, meaning, grammar, example) VALUES (seq_word_no.NEXTVAL, 'Wasser', '명사', '물', 'das, (복수 없음)', 'Ich trinke jeden Tag viel Wasser.');
INSERT INTO word(word_no, word, pos, meaning, grammar, example) VALUES (seq_word_no.NEXTVAL, 'gehen', '동사', '가다', 'ging, ist gegangen', 'Ich gehe zur Schule.');
INSERT INTO word(word_no, word, pos, meaning, grammar, example) VALUES (seq_word_no.NEXTVAL, 'essen', '동사', '먹다', 'isst, aß, hat gegessen', 'Wir essen um zwölf Uhr.');
INSERT INTO word(word_no, word, pos, meaning, grammar, example) VALUES (seq_word_no.NEXTVAL, 'trinken', '동사', '마시다', 'trank, hat getrunken', 'Er trinkt einen Tee.');
INSERT INTO word(word_no, word, pos, meaning, grammar, example) VALUES (seq_word_no.NEXTVAL, 'lesen', '동사', '읽다', 'liest, las, hat gelesen', 'Er liest die Zeitung.');
INSERT INTO word(word_no, word, pos, meaning, grammar, example) VALUES (seq_word_no.NEXTVAL, 'schreiben', '동사', '쓰다', 'schrieb, hat geschrieben', 'Ich schreibe eine E-Mail.');
INSERT INTO word(word_no, word, pos, meaning, grammar, example) VALUES (seq_word_no.NEXTVAL, 'schlafen', '동사', '자다', 'schläft, schlief, hat geschlafen', 'Das Baby schläft.');
INSERT INTO word(word_no, word, pos, meaning, grammar, example) VALUES (seq_word_no.NEXTVAL, 'groß', '형용사', '큰, 키가 큰', 'größer, am größten', 'Mein Bruder ist sehr groß.');
INSERT INTO word(word_no, word, pos, meaning, grammar, example) VALUES (seq_word_no.NEXTVAL, 'klein', '형용사', '작은, 어린', 'kleiner, am kleinsten', 'Die Wohnung ist klein.');
INSERT INTO word(word_no, word, pos, meaning, grammar, example) VALUES (seq_word_no.NEXTVAL, 'schön', '형용사', '아름다운, 좋은', 'schöner, am schönsten', 'Die Blumen sind schön.');
INSERT INTO word(word_no, word, pos, meaning, grammar, example) VALUES (seq_word_no.NEXTVAL, 'schnell', '형용사', '빠른', 'schneller, am schnellsten', 'Der Zug ist sehr schnell.');
INSERT INTO word(word_no, word, pos, meaning, grammar, example) VALUES (seq_word_no.NEXTVAL, 'heute', '부사', '오늘', NULL, 'Heute habe ich frei.');
INSERT INTO word(word_no, word, pos, meaning, grammar, example) VALUES (seq_word_no.NEXTVAL, 'morgen', '부사', '내일', NULL, 'Morgen fahre ich nach München.');
INSERT INTO word(word_no, word, pos, meaning, grammar, example) VALUES (seq_word_no.NEXTVAL, 'oft', '부사', '자주', NULL, 'Ich gehe oft ins Kino.');
COMMIT;

-- =====================================================================
--  기본 관리자 계정 (실습용)
--   아이디 : admin   비밀번호 : 1234
--   password_hash 는 PasswordUtil.hash("1234") 로 만든 PBKDF2 값 (반복횟수:솔트:해시)
--   보안 질문은 비워 두었으므로, 로그인하면 '내 정보 수정'에서 등록하라는 안내가 나옴
--   ※ 실제 서버에 배포할 때는 로그인 후 '내 정보 수정'에서 반드시 비밀번호를 바꿀 것
-- =====================================================================
INSERT INTO member(member_no, id, password_hash, name, email, role)
VALUES (seq_member_no.NEXTVAL, 'admin',
        '120000:MDXDeyiQKJK+viv5xtNX4A==:YpEWD2Mkf7QlBW+VcxfcWSVQ9RAAJBpGKLSYTY/Ctd8=',
        '관리자', 'admin@wortschatz.local', 'ADMIN');
COMMIT;

-- 다른 회원을 관리자로 바꾸려면
-- UPDATE member SET role = 'ADMIN' WHERE id = '아이디';
-- COMMIT;
