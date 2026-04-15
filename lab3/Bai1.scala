val movies = sc.textFile("movies.txt")

val movieMap = movies.map(line => {
  val firstComma = line.indexOf(",")
  val id = line.substring(0, firstComma).toInt
  val title = line.substring(firstComma + 1)
  (id, title)
})

val r1 = sc.textFile("ratings_1.txt")
val r2 = sc.textFile("ratings_2.txt")

val ratings = r1.union(r2)

val ratingMap = ratings.map(line => {
  val parts = line.split(",")
  (parts(1).toInt, (parts(2).toDouble, 1))
})

val reduced = ratingMap.reduceByKey((a, b) =>
  (a._1 + b._1, a._2 + b._2)
)

val avgRatings = reduced.mapValues(x => (x._1 / x._2, x._2))

val filtered = avgRatings.filter(x => x._2._2 >= 50)

val joined = filtered.join(movieMap)

val result = joined.map(x => (x._2._2, x._2._1._1, x._2._1._2))

val top = result.sortBy(_._2, ascending = false).take(1)

println("Top movie:")
top.foreach(println)
