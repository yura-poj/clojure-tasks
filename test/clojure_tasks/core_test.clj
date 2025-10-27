(ns clojure-tasks.core-test
  (:require [clojure.test :refer :all]
            [clojure-tasks.core :refer :all]))

(deftest main-returns-nil
  (is (nil? (-main))))
