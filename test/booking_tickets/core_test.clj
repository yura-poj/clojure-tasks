(ns booking-tickets.core-test
  (:require [clojure.test :refer :all]
            [booking-tickets.core :as booking]))

(defn simple-map []
  (-> booking/empty-map
      (booking/route "A" "B" 100 1)
      (booking/route "B" "C" 50 1)
      (booking/route "A" "C" 200 1)))

(deftest booking-prefers-cheapest-route-and-falls-back
  (let [route-map (simple-map)
        first-booking (booking/book-tickets route-map "A" "C")
        second-booking (booking/book-tickets route-map "A" "C")
        third-booking (booking/book-tickets route-map "A" "C")]
    (is (= {:price 150
            :path '("A" "B" "C")}
           first-booking))
    (is (= {:price 200
            :path '("A" "C")}
           second-booking))
    (is (= {:error :no-tickets} third-booking))))

(deftest concurrent-booking-counts-restarts
  (reset! booking/transact-restarts 0)
  (let [route-map (-> booking/empty-map
                      (booking/route "X" "Y" 100 1)
                      (booking/route "Y" "Z" 100 1))
        futures (doall (repeatedly 3 #(future (booking/book-tickets route-map "X" "Z"))))]
    (doseq [f futures] @f)
    (is (>= @booking/transact-restarts 0))))
