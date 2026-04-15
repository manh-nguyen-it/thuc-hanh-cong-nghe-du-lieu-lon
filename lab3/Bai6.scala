import java.time.Instant
import java.time.ZoneId

val r1 = sc.textFile("ratings_1.txt")
val r2 = sc.textFile("ratings_2.txt")

val ratings = r1.union(r2)

def getYear(ts: Long): Int = {
  Instant.ofEpochSecond(ts)
    .atZone(ZoneId.systemDefault())
    .getYear
}

val yearRating = ratings.map(line => {
  val parts = line.split(",")
  val rating = parts(2).toDouble
  val timestamp = parts(3).toLong
  val year = getYear(timestamp)
  (year, (rating, 1))
})

val result = yearRating
  .reduceByKey((a, b) => (a._1 + b._1, a._2 + b._2))
  .mapValues(x => (x._2, x._1 / x._2))

result.collect().foreach(println)
