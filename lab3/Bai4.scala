val users = sc.textFile("users.txt")

val userAgeGroup = users.map(line => {
  val parts = line.split(",")
  val userID = parts(0).toInt
  val age = parts(2).toInt

  val group =
    if (age < 18) "Under18"
    else if (age <= 25) "18-25"
    else if (age <= 35) "26-35"
    else if (age <= 45) "36-45"
    else if (age <= 55) "46-55"
    else "56+"

  (userID, group)
})

val r1 = sc.textFile("ratings_1.txt")
val r2 = sc.textFile("ratings_2.txt")

val ratings = r1.union(r2)

val ratingMap = ratings.map(line => {
  val parts = line.split(",")
  (parts(0).toInt, (parts(1).toInt, parts(2).toDouble))
})

val joined = ratingMap.join(userAgeGroup)

val movieAgeRating = joined.map(x => {
  val movieID = x._2._1._1
  val rating = x._2._1._2
  val ageGroup = x._2._2
  ((movieID, ageGroup), rating)
})

val avg = movieAgeRating
  .mapValues(r => (r, 1))
  .reduceByKey((a, b) => (a._1 + b._1, a._2 + b._2))
  .mapValues(x => x._1 / x._2)

avg.collect().foreach(println)
