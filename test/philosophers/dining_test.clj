(ns philosophers.dining-test
  (:require [clojure.test :refer :all]
            [philosophers.dining :as dining]))

(deftest simulation-completes-and-tracks-usage
  (let [philosophers 5
        iterations 3
        result (dining/simulation {:philosophers philosophers
                                   :iterations iterations
                                   :think-ms 0
                                   :eat-ms 0
                                   :strategy :alternating})]
    (is (= :completed (:status result)))
    (is (= (* philosophers iterations 2)
           (reduce + (:fork-usage result))))
    (is (= (* philosophers iterations)
           (:total-meals result)))
    (is (every? #(= iterations (:meals %))
                (:philosophers result)))))

(deftest records-restart-counts
  (let [baseline (dining/simulation {:philosophers 4
                                     :iterations 40
                                     :think-ms 0
                                     :eat-ms 0
                                     :strategy :alternating})
        contended (dining/simulation {:philosophers 4
                                      :iterations 40
                                      :think-ms 0
                                      :eat-ms 0
                                      :strategy :left-right})]
    (is (= :completed (:status baseline) (:status contended)))
    (is (integer? (:restart-count baseline)))
    (is (integer? (:restart-count contended)))
    (is (>= (:restart-count baseline) 0))
    (is (>= (:restart-count contended) 0))
    (is (or (> (:restart-count baseline) 0)
            (> (:restart-count contended) 0)))))

(deftest timeout-detects-stall
  (let [result (dining/simulation {:philosophers 6
                                   :iterations 200
                                   :think-ms 0
                                   :eat-ms 2
                                   :strategy :left-right
                                   :timeout-ms 30})]
    (is (= :timeout (:status result)))
    (is (pos? (:restart-count result)))))
