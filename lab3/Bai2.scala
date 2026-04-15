val movies = sc.textFile("movies.txt")

val movieGenres = movies.map(line => {
  val firstComma = line.indexOf(",")
  val id = line.substring(0, firstComma).toInt
  val rest = line.substring(firstComma + 1)

  val lastComma = rest.lastIndexOf(",")
  val genres = rest.substring(lastComma + 1).split("\\|")

  (id, genres)
})

val r1 = sc.textFile("ratings_1.txt")
val r2 = sc.textFile("ratings_2.txt")

val ratings = r1.union(r2)

val ratingMap = ratings.map(line => {
  val parts = line.split(",")
  (parts(1).toInt, parts(2).toDouble)
})

val joined = ratingMap.join(movieGenres)
// (movieID, (rating, genres[]))

val genreRatings = joined.flatMap(x => {
  val rating = x._2._1
  val genres = x._2._2

  genres.map(g => (g, rating))
})

val reduced = genreRatings.reduceByKey((a, b) => (a + b))

val count = genreRatings.mapValues(_ => 1)
                        .reduceByKey(_ + _)

val avg = reduced.join(count)
                 .mapValues(x => x._1 / x._2)

println("Average rating per genre:")
avg.collect().foreach(println)
