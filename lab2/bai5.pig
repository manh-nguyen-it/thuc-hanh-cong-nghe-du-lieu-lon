-- =========================
-- 1. LOAD DATA
-- =========================
data = LOAD 'hotel-review.csv'
USING PigStorage(';')
AS (id:chararray, review:chararray, category:chararray, aspect:chararray, sentiment:chararray);

-- =========================
-- 2. TÁCH TỪ
-- =========================
words = FOREACH data GENERATE 
    category,
    FLATTEN(TOKENIZE(review)) AS word;

-- =========================
-- 3. LỌC TỪ RỖNG
-- =========================
words_clean = FILTER words BY word IS NOT NULL AND word != '';

-- =========================
-- 4. ĐẾM THEO (category, word)
-- =========================
grp = GROUP words_clean BY (category, word);

cnt = FOREACH grp GENERATE 
    FLATTEN(group) AS (category, word), 
    COUNT(words_clean) AS total;

-- =========================
-- 5. LẤY TOP 5 CHO MỖI CATEGORY
-- =========================
grp_cat = GROUP cnt BY category;

top5_words = FOREACH grp_cat {
    sorted = ORDER cnt BY total DESC;
    top5 = LIMIT sorted 5;
    GENERATE group AS category, top5;
};

-- =========================
-- 6. LƯU KẾT QUẢ
-- =========================
STORE top5_words INTO 'output_bai5' USING PigStorage(',');
