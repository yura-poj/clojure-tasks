(ns parallel.filter-test
  (:require [clojure.test :refer :all]
            [parallel.filter :as pf]))

(deftest matches-regular-filter
  (let [data (range 1000)]
    (is (= (filter odd? data)
           (pf/pfilter odd? data {:chunk-size 32 :parallelism 4})))))

(deftest supports-infinite-seqs
  (is (= (take 10 (filter #(zero? (mod % 5)) (range)))
         (take 10 (pf/pfilter #(zero? (mod % 5)) (range) {:chunk-size 20 :parallelism 2})))))

(deftest lazy-consumption
  (let [observed (atom 0)
        source (map #(do (swap! observed inc) %) (range))
        result (pf/pfilter even? source {:chunk-size 8 :parallelism 2})]
    (is (<= @observed 24))
    (is (= 0 (first result)))
    (is (<= @observed 24))))

(deftest invalid-configuration
  (is (thrown? IllegalArgumentException
               (pf/pfilter odd? [1 2 3] {:chunk-size 1})))
  (is (thrown? IllegalArgumentException
               (pf/pfilter odd? [1 2 3] {:parallelism 0}))))
