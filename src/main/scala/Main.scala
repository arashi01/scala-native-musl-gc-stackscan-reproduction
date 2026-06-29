object Main:

  private def churn(depth: Int, iters: Int): Long =
    if depth <= 0 then
      var acc = 0L
      var i = 0
      while i < iters do
        val b = new Array[Byte](256)
        b(0) = (i & 0xff).toByte
        b(b.length - 1) = (depth & 0xff).toByte
        acc += b(0).toLong + b(b.length - 1).toLong
        i += 1
      acc
    else churn(depth - 1, iters) + depth.toLong

  def main(args: Array[String]): Unit =
    val nThreads = if args.length > 0 then args(0).toInt else 32
    val rounds = if args.length > 1 then args(1).toInt else 60
    val iters = if args.length > 2 then args(2).toInt else 3000
    val depth = if args.length > 3 then args(3).toInt else 200
    var r = 0
    while r < rounds do
      val ts = (0 until nThreads).map { _ =>
        val t = Thread(() => { val _ = churn(depth, iters) })
        t.start()
        t
      }
      ts.foreach(_.join())
      r += 1
    println("REPRO-DONE")
