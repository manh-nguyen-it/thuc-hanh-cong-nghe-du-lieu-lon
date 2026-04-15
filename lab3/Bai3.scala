val users = sc.textFile("users.txt")

val userMap = users.map(line => {
  val parts = line.split(",")
  (parts(0).toInt, parts(1))   // (userID, gender)
})

val r1 = sc.textFile("ratings_1.txt")
val r2 = sc.textFile("ratings_2.txt")

val ratings = r1.union(r2)

val ratingMap = ratings.map(line => {
  val parts = line.split(",")
  (parts(0).toInt, (parts(1).toInt, parts(2).toDouble))
})

val joined = ratingMap.join(userMap)

val movieGenderRating = joined.map(x => {
  val movieID = x._2._1._1
  val rating = x._2._1._2
  val gender = x._2._2

  ((movieID, gender), rating)
})

val avg = movieGenderRating
  .mapValues(r => (r, 1))
  .reduceByKey((a, b) => (a._1 + b._1, a._2 + b._2))
  .mapValues(x => x._1 / x._2)

println("Average rating per movie by gender:")
avg.collect().foreach(println)
