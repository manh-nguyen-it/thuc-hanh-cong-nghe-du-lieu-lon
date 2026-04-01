data = LOAD 'hotel-review.csv'
USING PigStorage(';')
AS (id:chararray, review:chararray, category:chararray, aspect:chararray, sentiment:chararray);

words = FOREACH data GENERATE 
    category, 
    sentiment, 
    FLATTEN(TOKENIZE(review)) AS word;

words_clean = FILTER words BY word IS NOT NULL AND word != '';

grp = GROUP words_clean BY (category, sentiment, word);

cnt = FOREACH grp GENERATE 
    FLATTEN(group) AS (category, sentiment, word), 
    COUNT(words_clean) AS total;

pos = FILTER cnt BY sentiment == 'positive';
grp_pos = GROUP pos BY category;

top_pos = FOREACH grp_pos {
    sorted = ORDER pos BY total DESC;
    top5 = LIMIT sorted 5;
    GENERATE group AS category, top5;
};

neg = FILTER cnt BY sentiment == 'negative';
grp_neg = GROUP neg BY category;

top_neg = FOREACH grp_neg {
    sorted = ORDER neg BY total DESC;
    top5 = LIMIT sorted 5;
    GENERATE group AS category, top5;
};

STORE top_pos INTO 'output_bai4/top_positive_words' USING PigStorage(',');
STORE top_neg INTO 'output_bai4/top_negative_words' USING PigStorage(',');
