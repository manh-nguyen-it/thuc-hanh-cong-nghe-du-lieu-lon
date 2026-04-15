val users = sc.textFile("users.txt")

val userOcc = users.map(line => {
  val parts = line.split(",")
  (parts(0).toInt, parts(3))
})

val r1 = sc.textFile("ratings_1.txt")
val r2 = sc.textFile("ratings_2.txt")

val ratings = r1.union(r2)

val ratingMap = ratings.map(line => {
  val parts = line.split(",")
  (parts(0).toInt, parts(2).toDouble)
})

val joined = ratingMap.join(userOcc)

val occRating = joined.map(x => {
  val rating = x._2._1
  val occ = x._2._2
  (occ, (rating, 1))
})

val result = occRating
  .reduceByKey((a, b) => (a._1 + b._1, a._2 + b._2))
  .mapValues(x => (x._1 / x._2, x._2))

result.collect().foreach(println)
