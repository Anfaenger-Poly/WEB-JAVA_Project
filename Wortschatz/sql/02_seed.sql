-- =====================================================================
--  샘플 단어 (시험을 바로 해 볼 수 있도록 품사별로 여러 개)
-- =====================================================================
INSERT INTO word(word_no, word, pos, meaning, grammar, example) VALUES (seq_word_no.NEXTVAL, 'Haus', '명사', '집', 'das, -er', 'Das Haus ist groß.');
INSERT INTO word(word_no, word, pos, meaning, grammar, example) VALUES (seq_word_no.NEXTVAL, 'Hund', '명사', '개', 'der, -e', 'Der Hund bellt.');
INSERT INTO word(word_no, word, pos, meaning, grammar, example) VALUES (seq_word_no.NEXTVAL, 'Katze', '명사', '고양이', 'die, -n', 'Die Katze schläft.');
INSERT INTO word(word_no, word, pos, meaning, grammar, example) VALUES (seq_word_no.NEXTVAL, 'Buch', '명사', '책', 'das, -er', 'Ich lese ein Buch.');
INSERT INTO word(word_no, word, pos, meaning, grammar, example) VALUES (seq_word_no.NEXTVAL, 'Straße', '명사', '거리, 도로', 'die, -n', 'Die Straße ist lang.');
INSERT INTO word(word_no, word, pos, meaning, grammar, example) VALUES (seq_word_no.NEXTVAL, 'Brot', '명사', '빵', 'das, -e', 'Ich esse Brot.');
INSERT INTO word(word_no, word, pos, meaning, grammar, example) VALUES (seq_word_no.NEXTVAL, 'Wasser', '명사', '물', 'das, -', 'Ich trinke Wasser.');
INSERT INTO word(word_no, word, pos, meaning, grammar, example) VALUES (seq_word_no.NEXTVAL, 'gehen', '동사', '가다, 걷다', 'ging, ist gegangen', 'Ich gehe nach Hause.');
INSERT INTO word(word_no, word, pos, meaning, grammar, example) VALUES (seq_word_no.NEXTVAL, 'essen', '동사', '먹다', 'aß, hat gegessen', 'Wir essen zusammen.');
INSERT INTO word(word_no, word, pos, meaning, grammar, example) VALUES (seq_word_no.NEXTVAL, 'trinken', '동사', '마시다', 'trank, hat getrunken', 'Er trinkt Kaffee.');
INSERT INTO word(word_no, word, pos, meaning, grammar, example) VALUES (seq_word_no.NEXTVAL, 'lesen', '동사', '읽다', 'las, hat gelesen', 'Sie liest gern.');
INSERT INTO word(word_no, word, pos, meaning, grammar, example) VALUES (seq_word_no.NEXTVAL, 'schreiben', '동사', '쓰다', 'schrieb, hat geschrieben', 'Ich schreibe einen Brief.');
INSERT INTO word(word_no, word, pos, meaning, grammar, example) VALUES (seq_word_no.NEXTVAL, 'schlafen', '동사', '자다', 'schlief, hat geschlafen', 'Das Baby schläft.');
INSERT INTO word(word_no, word, pos, meaning, grammar, example) VALUES (seq_word_no.NEXTVAL, 'groß', '형용사', '큰', 'größer, am größten', 'Der Baum ist groß.');
INSERT INTO word(word_no, word, pos, meaning, grammar, example) VALUES (seq_word_no.NEXTVAL, 'klein', '형용사', '작은', 'kleiner, am kleinsten', 'Die Maus ist klein.');
INSERT INTO word(word_no, word, pos, meaning, grammar, example) VALUES (seq_word_no.NEXTVAL, 'schön', '형용사', '아름다운, 예쁜', 'schöner, am schönsten', 'Das Wetter ist schön.');
INSERT INTO word(word_no, word, pos, meaning, grammar, example) VALUES (seq_word_no.NEXTVAL, 'schnell', '형용사', '빠른', 'schneller, am schnellsten', 'Das Auto ist schnell.');
INSERT INTO word(word_no, word, pos, meaning, grammar, example) VALUES (seq_word_no.NEXTVAL, 'heute', '부사', '오늘', NULL, 'Heute ist Montag.');
INSERT INTO word(word_no, word, pos, meaning, grammar, example) VALUES (seq_word_no.NEXTVAL, 'morgen', '부사', '내일', NULL, 'Morgen fahre ich weg.');
INSERT INTO word(word_no, word, pos, meaning, grammar, example) VALUES (seq_word_no.NEXTVAL, 'oft', '부사', '자주', NULL, 'Ich koche oft.');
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
