data = LOAD 'hotel-review.csv'
USING PigStorage(';')
AS (id:int, review:chararray, category:chararray, aspect:chararray, sentiment:chararray);

-- Thống kê tần số xuất hiện của các từ. Chỉ ra 5 từ có tần số xuất hiện nhiều nhất.
reviews_only = FOREACH data GENERATE review;
words = FOREACH reviews_only GENERATE FLATTEN(TOKENIZE(review)) AS word;
words_lower = FOREACH words GENERATE LOWER(word) AS word;
group_words = GROUP words_lower BY word;
word_count = FOREACH group_words GENERATE group AS word, COUNT(words_lower) AS count;
sorted_words = ORDER word_count BY count DESC;
top5_words = LIMIT sorted_words 5;
STORE top5_words INTO 'output/top5_words' USING PigStorage(',');

-- Thống kê số bình luận theo từng phân loại (category).
group_category = GROUP data BY category;
count_category = FOREACH group_category 
GENERATE group AS category, COUNT(data) AS total;
STORE count_category INTO 'output/category_count' USING PigStorage(',');

-- Thống kê số bình luận theo từng khía cạnh đánh giá (aspect).
group_aspect = GROUP data BY aspect;
count_aspect = FOREACH group_aspect 
GENERATE group AS aspect, COUNT(data) AS total;
STORE count_aspect INTO 'output/aspect_count' USING PigStorage(',');



