(ns no-equal-subseq.core)

(defn no-equal-subseq-strings [alphabet n]
  (if (= n 1)
    alphabet
    (reduce
      (fn [acc _]
        (mapcat
          (fn [s]
            (filter
              (fn [new-s] (not= (last s) (last new-s)))
              (map #(str s %) alphabet)))
          acc))
      alphabet
      (range 1 n))))
