(ns conveyor.core-test
  (:require [clojure.test :refer :all]
            [conveyor.core :as c4]))

(deftest collects-partial-wares
  (let [target (c4/storage "Product" 0)
        storage (atom 2 :validator #(>= % 0))
        state {:amount 1
               :duration 0
               :target-storage target
               :bill {"Ore" 5}
               :buffer {"Ore" 0}}
        new-state (c4/notify-msg state "Ore" storage 2)]
    (is (= 2 (get-in new-state [:buffer "Ore"])))
    (is (zero? @storage))))

(deftest produces-when-ready
  (let [target (c4/storage "Gadget" 0)
        storage (atom 1 :validator #(>= % 0))
        state {:amount 2
               :duration 0
               :target-storage target
               :bill {"Ore" 2}
               :buffer {"Ore" 1}}
        new-state (c4/notify-msg state "Ore" storage 1)]
    (is (true? (await-for 100 (target :worker))))
    (is (= 0 (get-in new-state [:buffer "Ore"])))
    (is (= 2 @(target :storage)))))

(deftest ignores-irrelevant-wares
  (let [target (c4/storage "Widget" 0)
        storage (atom 3 :validator #(>= % 0))
        state {:amount 1
               :duration 0
               :target-storage target
               :bill {"Ore" 2}
               :buffer {"Ore" 1}}
        new-state (c4/notify-msg state "Lumber" storage 3)]
    (is (= state new-state))
    (is (= 3 @storage))))
