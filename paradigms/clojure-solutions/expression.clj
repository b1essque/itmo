(def constant constantly)

(defn variable [name]
  (fn [vars] (get vars name)))

(defn create-operation [op]
  (fn [& exprs]
    (fn [variables]
      (apply op (mapv (fn [expr] (expr variables)) exprs)))))

(defn div
  ([x] (/ 1.0 (double x)))
  ([x & args]
   (reduce (fn [a b] (/ (double a) (double b))) x args)))

(def add (create-operation +))
(def subtract (create-operation -))
(def multiply (create-operation *))
(def divide (create-operation div))
(def negate (create-operation -))
(def arcSinh (create-operation (fn [x] (Math/log (+ x (Math/sqrt (+ (* x x) 1)))))))
(def arcCosh (create-operation (fn [x] (Math/log (+ x (Math/sqrt (- (* x x) 1)))))))

(def operations
  {'+ add
   '- subtract
   '* multiply
   '/ divide
   'negate negate
   'asinh arcSinh
   'acosh arcCosh
   })

(defn parser-constructor [tokens const vrbl]
  (letfn [(parse [token]
            (cond
              (number? token) (const token)
              (symbol? token) (vrbl (name token))
              (list? token) (apply (get tokens (first token))
                                   (mapv parse (rest token)))))]
    (fn [expr] (parse (read-string expr)))))

(def parseFunction (parser-constructor operations constant variable))

(defn proto-get
  ([this key] (proto-get this key nil))
  ([this key default]
   (cond 
     (contains? this key) (this key) 
     (contains? this :prototype) (proto-get (this :prototype) key default) 
     :else default)))

(defn proto-call 
  [this key & args]
  (apply (proto-get this key) this args))

(defn field 
  [key] (fn
    ([this] (proto-get this key))
    ([this default] (proto-get this key default))))

(defn method 
  [key] (fn [this & args] (apply proto-call this key args)))

(defn constructor [ctor prototype]
  (fn [& args] (apply ctor {:prototype prototype} args)))

(def evaluate (method :evaluate))
(def toString (method :toString))

(defn exprPrototype [eval toStr]
  {:evaluate eval
   :toString toStr})

(def Constant
  (constructor
   (fn [this value] (assoc this :value value))
   (exprPrototype
   (fn [this _] ((field :value) this))
   (fn [this] (str ((field :value) this))))))

(def Variable
  (constructor
   (fn [this name] (assoc this :name name))
   (exprPrototype
   (fn [this vars] (vars ((field :name) this)))
   (fn [this] ((field :name) this)))))

(defn create-op [op-symb op-fn]
  (constructor
   (fn [this & args] (assoc this :args args))
   (exprPrototype
    (fn [this vars]
      (apply op-fn (map (fn [x] (evaluate x vars)) ((field :args) this))))
    (fn [this]
      (str "(" op-symb 
           (apply str (map (fn [x] (str " " (toString x))) ((field :args) this))) ")"))))) 

(def Add (create-op "+" +))
(def Subtract (create-op "-" -))
(def Multiply (create-op "*" *))
(def Divide (create-op "/" div))
(def Negate (create-op "negate" -))
(def Cube (create-op "cube" (fn [x] (Math/pow x 3))))
(def Cbrt (create-op "cbrt" Math/cbrt))

(def object-operations 
  {'+ Add,
   '- Subtract,
   '* Multiply,
   '/ Divide,
   'negate Negate,
   'cube Cube,
   'cbrt Cbrt
  })

(def parseObject (parser-constructor object-operations Constant Variable))
