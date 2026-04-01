data = LOAD 'hotel-review.csv'
USING PigStorage(';')
AS (id:chararray, review:chararray, category:chararray, aspect:chararray, sentiment:chararray);

pos = FILTER data BY sentiment == 'positive';
grp_pos = GROUP pos BY aspect;
count_pos = FOREACH grp_pos 
GENERATE group AS aspect, COUNT(pos) AS total;
sorted_pos = ORDER count_pos BY total DESC;
top_pos = LIMIT sorted_pos 1;
neg = FILTER data BY sentiment == 'negative';
grp_neg = GROUP neg BY aspect;
count_neg = FOREACH grp_neg 
GENERATE group AS aspect, COUNT(neg) AS total;
sorted_neg = ORDER count_neg BY total DESC;
top_neg = LIMIT sorted_neg 1;
result = UNION top_pos, top_neg;
STORE result INTO 'output_bai3' USING PigStorage(',');
