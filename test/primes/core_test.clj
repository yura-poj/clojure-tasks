(ns primes.core-test
  (:require [clojure.test :refer :all]
            [primes.core :as primes]))

(deftest first-primes
  (is (= (take 10 primes/primes)
         [2 3 5 7 11 13 17 19 23 29])))

(deftest primes-up-to-100
  (is (= (take-while #(<= % 100) primes/primes)
         [2 3 5 7 11 13 17 19 23 29
          31 37 41 43 47 53 59 61 67 71
          73 79 83 89 97])))

(deftest thousandth-prime
  (is (= 7919 (nth primes/primes 999))))

(deftest primes-are-unique
  (is (= (count (take 200 primes/primes))
         (count (distinct (take 200 primes/primes))))))
