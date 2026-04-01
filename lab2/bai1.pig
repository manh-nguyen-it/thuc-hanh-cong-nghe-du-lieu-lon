data = LOAD 'hotel-review.csv' USING PigStorage(',') 
       AS (id:int, review:chararray);

-- Đưa tất cả ký tự về chữ thường (lowercase)
lower_data = FOREACH data GENERATE LOWER(review) AS review;
STORE lower_data INTO 'output1_lowercase' USING PigStorage(',');


-- Tách các dòng bình luận thành dãy các từ (từ được tách ra từ câu theo khoảng trắng).
tokens = FOREACH lower_data GENERATE FLATTEN(TOKENIZE(review)) AS word;
STORE tokens INTO 'output2_tokens' USING PigStorage(',');

-- Loại bỏ các stop word (dựa vào danh sách stopword.txt)
stopwords = LOAD 'stopwords.txt' USING PigStorage('\n') 
            AS (stopword:chararray);

joined = JOIN tokens BY word LEFT OUTER, stopwords BY stopword;

filtered = FILTER joined BY stopwords::stopword IS NULL;

final = FOREACH filtered GENERATE tokens::word;

STORE final INTO 'output3_clean' USING PigStorage(',');
