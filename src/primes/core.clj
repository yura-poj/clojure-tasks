(ns primes.core)

(defn- sieve [table candidate]
  (lazy-seq
    (loop [table table
           candidate candidate]
      (if-let [factors (get table candidate)]
        (let [next-table (reduce (fn [acc prime]
                                   (let [next (+ candidate (* 2 prime))]
                                     (update acc next (fnil conj []) prime)))
                                 (dissoc table candidate)
                                 factors)]
          (recur next-table (+ candidate 2)))
        (cons candidate (sieve (assoc table (* candidate candidate) [candidate])
                               (+ candidate 2)))))))

(def primes
  (cons 2 (sieve {} 3)))
