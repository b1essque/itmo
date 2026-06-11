(defn operations [op]
  (fn [a b]
    (if (number? a)
      (op a b)
      (mapv (operations op) a b))))

(defn scalar-operation [op]
  (fn [v s] (mapv (fn [x] (op x s)) v)))

(def v+ (operations +))
(def v- (operations -))
(def v* (operations *))
(def vd (operations /))

(def m+ (operations v+))
(def m- (operations v-))
(def m* (operations v*))
(def md (operations vd))

(def t+ (operations +))
(def t- (operations -))
(def t* (operations *))
(def td (operations /))

(def v*s (scalar-operation *))
(def m*s (scalar-operation v*s))

(defn scalar [a b]
  (apply + (mapv * a b)))

(defn vect [[x1 y1 z1] [x2 y2 z2]]
  [(- (* y1 z2) (* z1 y2))
   (- (* z1 x2) (* x1 z2))
   (- (* x1 y2) (* y1 x2))])

(defn m*v [m v]
  (mapv (fn [row] (scalar row v)) m))

(defn transpose [m]
  (apply mapv vector m))

(defn m*m [a b]
  (let [bt (transpose b)]
    (mapv (fn [row] (mapv (partial scalar row) bt)) a)))
