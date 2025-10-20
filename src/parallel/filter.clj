(ns parallel.filter
  (:refer-clojure :exclude [filter]))

(defn- ensure-positive [value name]
  (when-not (pos? value)
    (throw (IllegalArgumentException. (str name " must be positive"))))
  value)

(defn- ensure-block-size [size]
  (when (< size 2)
    (throw (IllegalArgumentException. "chunk-size must be at least 2 to process blocks")))
  size)

(defn pfilter
  ([pred coll]
   (pfilter pred coll {}))
  ([pred coll {:keys [chunk-size parallelism]
               :or {chunk-size 64
                    parallelism (.availableProcessors (Runtime/getRuntime))}}]
   (ensure-block-size (ensure-positive chunk-size "chunk-size"))
   (ensure-positive parallelism "parallelism")
   (letfn [(fill-queue [chunks queue]
             (loop [remaining chunks
                    q queue]
               (if (and (< (count q) parallelism) (seq remaining))
                 (let [chunk (first remaining)
                       tail (rest remaining)
                       fut (future (vec (clojure.core/filter pred chunk)))]
                   (recur tail (conj q fut)))
                 [remaining q])))
           (step [chunks queue]
             (lazy-seq
               (let [[next-chunks next-queue] (fill-queue chunks queue)]
                 (when (pos? (count next-queue))
                   (let [fut (peek next-queue)
                         rest-queue (pop next-queue)
                         result @fut
                         tail (step next-chunks rest-queue)]
                      (if (seq result)
                        (concat result tail)
                        tail))))))]
     (step (partition-all chunk-size coll)
           clojure.lang.PersistentQueue/EMPTY))))

(defn demo []
  (let [data (range 15000)
        heavy? (fn [n]
                 (Thread/sleep 1)
                 (zero? (mod n 7)))]
    (println "Sequential filter:")
    (time (count (doall (clojure.core/filter heavy? data))))
    (println "Parallel filter:")
    (time (count (doall (pfilter heavy? data {:chunk-size 256 :parallelism 12}))))
    :done))
