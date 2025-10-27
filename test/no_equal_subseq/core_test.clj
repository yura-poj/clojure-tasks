(ns no-equal-subseq.core-test
  (:require [clojure.test :refer :all]
            [no-equal-subseq.core :as alphabet]))

(deftest length-one-sequence
  (is (= ["a" "b" "c"]
         (alphabet/no-equal-subseq-strings ["a" "b" "c"] 1))))

(deftest length-two-without-repeats
  (is (= ["ab" "ba"]
         (alphabet/no-equal-subseq-strings ["a" "b"] 2))))

(deftest length-three-count
  (is (= 2
         (count (alphabet/no-equal-subseq-strings ["a" "b"] 3)))))
