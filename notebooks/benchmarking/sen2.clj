^{:clay {:title "SEN2 Benchmarking" :hide-ui-header true}}
^:kindly/hide-code
(ns benchmarking.sen2
  (:require
   [scicloj.clay.v2.api :as clay]
   [fastmath.core :as m]
   [scicloj.plotje.api :as pj]
   [scicloj.kindly.v4.kind :as kind]
   [tablecloth.api :as tc]
   [tech.v3.datatype.functional :as dfn]
   [witan.send.benchmarking.population :as population]
   [witan.send.benchmarking.neighbours.statistical :as sn]
   [witan.send.benchmarking.sen2.assessments-2026 :as ehcna]
   [witan.send.benchmarking.sen2.requests-2026 :as ehcnar]
   [witan.send.benchmarking.sen2.caseload-2026 :as caseload]
   [witan.send.benchmarking.sen2.newplans-2026 :as newplans]
   [witan.send.benchmarking.sen2.ceased-plans-2026 :as ceased-plans]
   [witan.send.benchmarking.sen2.timeliness-20-week :as timeliness]
   [witan.send.benchmarking.sen2.needs-caseload :as needs-caseload]
   [witan.send.benchmarking.sen2.needs-newplans-2026 :as needs-newplans]
   [witan.send.benchmarking.age-groupings :as age-groupings]))

^:kindly/hide-code
(comment (clay/make! {:source-path *file*}))

^:kindly/hide-code
(def la-name "Hertfordshire")

^:kindly/hide-code
(def sweet-column-names
  {:academic-year "Academic Year"
   :geo-name "Local Authority"
   :calendar-year "Calendar Year"
   :population "0-25 Population"
   :la_code "LA Code"
   :sn "Neighbour Rank"
   :sn_name "Local Authority"
   :sn_prox "Proximity"
   :ehcplans "EHC Plans"})

^:kindly/hide-code
(kind/hiccup [:h1 (format "SEN2 Benchmarking for %s" la-name)])

;;; ## LA and Neighbours

^:kindly/hide-code
(def neighbours (sn/neighbours la-name))
^:kindly/hide-code
(def neighbours-pred (sn/neighbours-name-pred la-name))

^:kindly/hide-code
(def geo-domain
  (into [la-name] (:sn_name neighbours)))

^:kindly/hide-code
(kind/hiccup [:h3 (format "Statistical Neighbours for %s" la-name)])

^:kindly/hide-code
(kind/table
 (-> neighbours
     (tc/select-columns [:sn :sn_name :sn_prox])
     (tc/rename-columns sweet-column-names)))

^:kindly/hide-code
(def colors
  ;; "Tableau 20 palette, excluding the red."
  ;; [
  ;;  ;; tableau 10
  ;;  "#1f77b4"                            ; [ 31 119 180 255]
  ;;  "#ff7f0e"                            ; [255 127  14 255]
  ;;  "#2ca02c"                            ; [ 44 160  44 255]
  ;;  #_"#d62728"                          ; [214  39  40 255]
  ;;  "#9467bd"                            ; [148 103 189 255]
  ;;  "#8c564b"                            ; [140  86  75 255]
  ;;  "#e377c2"                            ; [227 119 194 255]
  ;;  ;; "#7f7f7f"                            ; [127 127 127 255]
  ;;  "#bcbd22"                            ; [188 189  34 255]
  ;;  "#17becf"                            ; [ 23 190 207 255]
  ;;  ;; tableau 20 lighter shades
  ;;  "#aec7e8"                            ; [174 199 232 255]
  ;;  "#ffbb78"                            ; [255 187 120 255]
  ;;  "#98df8a"                            ; [152 223 138 255]
  ;;  "#ff9896"                            ; [255 152 150 255]
  ;;  "#c5b0d5"                            ; [197 176 213 255]
  ;;  "#c49c94"                            ; [196 156 148 255]
  ;;  "#f7b6d2"                            ; [247 182 210 255]
  ;;  "#c7c7c7"                            ; [199 199 199 255]
  ;;  "#dbdb8d"                            ; [219 219 141 255]
  ;;  "#9edae5"                            ; [158 218 229 255]
  ;;  ]
  ;; Partial lcars_series
  ;; (sort (map clojure2d.color/format-hex (clojure2d.color/palette :trekcolors/lcars_series)))
  #_["#000088" "#ffcc99" "#006699" "#ff9933" "#4455bb" "#cc99cc" "#664466" "#cc6666" "#9999ff" "#bbaa55" "#99ccff" "#bb4411"]

  ;; (map clojure2d.color/format-hex (clojure2d.color/palette :MoMAColors/Warhol))
  ["#ff0066" "#328c97"
   (-> "#d1aac2" (clojure2d.color/darken 0.5) clojure2d.color/format-hex)
   "#a5506d"
   (-> "#b3e0bf" (clojure2d.color/darken 0.5) clojure2d.color/format-hex)
   "#2a9d3d"
   (-> "#edf181" (clojure2d.color/darken 2.0) clojure2d.color/format-hex)
   "#db7003" "#fba600" "#f8c1a6" "#a30000" "#ff3200" "#011a51" "#97d1d9" "#916c37"])

^:kindly/hide-code
(def shapes [:diamond :circle :square :triangle :cross])

^:kindly/hide-code
(def geo-domain-lookup
  (tc/dataset
   {:domain geo-domain
    :shapes (cycle shapes)
    :colors (cycle colors)}))

^:kindly/hide-code
(defn geo-color-and-shape-scale [pose]
  (-> pose
      (pj/scale :shape {:domain (:domain geo-domain-lookup)
                        :values (:shapes geo-domain-lookup)})
      (pj/scale :color {:domain (:domain geo-domain-lookup)
                        :values (:colors geo-domain-lookup)})))

^:kindly/hide-code
(def age-group-domain-lookup
  (tc/dataset
   {:domain ["Under 5" "Age 5 to 10" "Age 11 to 15" "Age 16 to 19" "Age 20 to 25"]
    :shapes (cycle shapes)
    :colors (cycle (drop 1 colors))}))

^:kindly/hide-code
(defn age-color-and-shape-scale [pose]
  (-> pose
      (pj/scale :shape {:domain (:domain age-group-domain-lookup)
                        :values (:shapes age-group-domain-lookup)})
      (pj/scale :color {:domain (:domain age-group-domain-lookup)
                        :values (:colors age-group-domain-lookup)})))

^:kindly/hide-code
(def default-chart-options
  {:title-font-size 26
   :label-font-size 18
   :label-offset 50
   ;; :legend-entry-height 50 ; this doesn't work here
   :tooltip true
   :thousands-separator ","
   :point-opacity 1.0
   :width 1400
   :theme {:bg "#fff" :grid "#ddd" :font-size 14}})

^:kindly/hide-code
(def default-home-line-options
  {:color "Local Authority"
   :x-type :categorical})

^:kindly/hide-code
(def default-neighbour-point-options
  {:color "Local Authority" :shape "Local Authority"
   :tooltip :hover
   :size 7
   :alpha 1.0
   :x-type :categorical})

^:kindly/hide-code
(def subject-point-options
  {:color "Local Authority" :shape "Local Authority"
   :tooltip :hover
   :size 9
   :alpha 1.0
   :x-type :categorical})

^:kindly/hide-code
(def neighbour-points-options
  {:color "Local Authority" :shape "Local Authority"
   :tooltip :hover
   :alpha 0.9
   :size 5
   :offset-x -40
   :x-type :categorical})

^:kindly/hide-code
(def box-plot-options
  {:x-type :categorical
   :alpha 0.2 :box-width 0.3})

;;; ## Total Population
^:kindly/hide-code
(def population-by-age
  (population/table
   :la-name-f (conj neighbours-pred la-name)
   :pipeline-f
   #(-> %
        (tc/select-rows (fn [r] (< 2018 (:calendar-year r) 2027)))
        (tc/order-by [:geo-name :age :calendar-year]))))

^:kindly/hide-code
(def population-total
  (-> (population/pop-total-by-year population-by-age :calendar-year :population)
      (tc/add-column
       :hover
       #(map
         (fn [calendar-year geo-name population]
           (format "%s %s: %,d" calendar-year geo-name (m/round population)))
         (:calendar-year %) (:geo-name %) (:population %)))
      (tc/order-by [:geo-name :calendar-year])))

^:kindly/hide-code
(-> population-total
    (tc/select-rows #(= (:geo-name %) la-name))
    (tc/rename-columns sweet-column-names)
    (pj/lay-line "Calendar Year" "0-25 Population"
                 default-home-line-options)
    (pj/lay-point "Calendar Year" "0-25 Population" subject-point-options)
    geo-color-and-shape-scale
    (pj/options default-chart-options)
    (pj/options {:title "0-25 Population"}))

^:kindly/hide-code
(let [neighbours (-> population-total
                     (tc/rename-columns sweet-column-names)
                     (tc/drop-rows #(= (% "Local Authority") la-name)))
      subject (-> population-total
                  (tc/rename-columns sweet-column-names)
                  (tc/select-rows #(= (% "Local Authority") la-name)))]
  (-> neighbours
      (pj/lay-boxplot "Calendar Year" "0-25 Population"
                      box-plot-options)
      (pj/lay-point neighbour-points-options)
      (pj/lay-point (assoc subject-point-options :data subject))
      geo-color-and-shape-scale
      (pj/scale :y {:include 0})
      (pj/options default-chart-options)
      (pj/options {:title "0-25 Population"})))

;;; ## Population by Age Group
^:kindly/hide-code
(def population-by-age-group
  (-> (population/pop-total-by-age-group population-by-age :calendar-year :population :age :age-group)
      (tc/add-column
       :hover
       #(map
         (fn [calendar-year geo-name age-group population]
           (format "%s %s %s: %,d" calendar-year geo-name age-group (m/round population)))
         (:calendar-year %) (:geo-name %) (:age-group %) (:population %)))
      (tc/order-by [:geo-name :calendar-year :age-group-order])))

^:kindly/hide-code
(-> population-by-age-group
    (tc/select-rows #(= (:geo-name %) la-name))
    (tc/rename-columns {:calendar-year "Calendar Year" :population "0-25 Population" :age-group "Age Group"})
    (pj/lay-line "Calendar Year" "0-25 Population" {:color "Age Group" :x-type :categorical})
    (pj/lay-point {:shape "Age Group" :color "Age Group" :x-type :categorical
                   :tooltip :hover
                   :alpha 1.0
                   :size 5})
    (pj/scale :shape {:domain (:domain age-group-domain-lookup)
                      :values (:shapes age-group-domain-lookup)})
    (pj/scale :color {:domain (:domain age-group-domain-lookup)
                      :values (:colors age-group-domain-lookup)})
    (pj/options default-chart-options)
    (pj/options {:title "0-25 Population by Age Group"}))

^:kindly/hide-code
(defn population-by-age-group-chart [age-group]
  (let [base (-> population-by-age-group
                 (tc/select-rows #(#{age-group} (:age-group %)))
                 (tc/rename-columns {:calendar-year "Calendar Year" :population "Population" :geo-name "Local Authority"}))
        neighbours (-> base
                       (tc/drop-rows #(= (% "Local Authority") la-name)))
        subject (-> base
                    (tc/select-rows #(= (% "Local Authority") la-name)))]
    (-> neighbours
        (pj/lay-boxplot "Calendar Year" "Population" box-plot-options)
        (pj/lay-point neighbour-points-options)
        (pj/lay-point (assoc subject-point-options :data subject))
        geo-color-and-shape-scale
        (pj/options {:title (format "%s Population" age-group)})
        (pj/options default-chart-options))))

^:kindly/hide-code
(population-by-age-group-chart "Under 5")

^:kindly/hide-code
(population-by-age-group-chart "Age 5 to 10")

^:kindly/hide-code
(population-by-age-group-chart "Age 11 to 15")

^:kindly/hide-code
(population-by-age-group-chart "Age 16 to 19")

^:kindly/hide-code
(population-by-age-group-chart "Age 20 to 25")

^:kindly/hide-code
(defn calculate [& {:keys [numerator-ds
                           denominator-ds
                           join-keys
                           input-fields
                           value-fn
                           output-field]
                    :or {value-fn #(when (and (number? %1) (number? %2))
                                     (m/approx (dfn/* 10000 (dfn// %1 %2))))}}]
  (-> numerator-ds
      (tc/inner-join denominator-ds join-keys)
      (tc/map-columns output-field input-fields value-fn)
      ;; FIXME: This is a hack. Need a way to consitently sort the output for charting.
      (tc/order-by [:calendar-year])))

;;; # EHCP analysis

^:kindly/hide-code
(defn caseload-by-setting [setting]
  (calculate
   :numerator-ds
   (-> @caseload/table
       (tc/map-columns :calendar-year [:time_period] caseload/time_period->calendar-year)
       (tc/map-columns :academic-year [:time_period] caseload/time_period->academic-year)
       (tc/select-rows (fn [r] ((conj neighbours-pred la-name) (:la_name r))))
       (tc/rename-columns {:la_name :geo-name})
       (tc/select-rows (fn [r] (= "All EHC plans" (:breakdown_topic r))))
       (tc/select-columns [:time_period :calendar-year :academic-year :geo-name setting]))
   :denominator-ds
   population-total
   ;; When we have background populations by AY we should change the join
   :join-keys [:geo-name :calendar-year]
   :output-field "EHCPs per 10k"
   :input-fields [setting :population]))

^:kindly/hide-code
;; Hover column for Academic Year charts
(defn AY-hover-fn [{:keys [ehcplan-field y-col]}]
  (fn [ds]
    (map
     (fn [geo-name academic-year population ehcplans ehcp-per-10k]
       [:div [:b geo-name]
        [:br]
        "AY " academic-year
        [:br]
        "EHC Plans: " (format "%,d" ehcplans)
        [:br]
        "Population: " (format "%,d" (m/round population))
        [:br]
        "EHCP per 10k: " (format "%,.2f" ehcp-per-10k)])
     (:geo-name ds) (:academic-year ds) (:population ds) (ehcplan-field ds) (ds y-col))))

^:kindly/hide-code
;; Hover column for Calendar Year charts
(defn CY-hover-fn [{:keys [ehcplan-field y-col count-label per-10k-label]
                    :or {count-label "EHC Plans: " per-10k-label "EHCP per 10k: "}}]
  (fn [ds]
    (map
     (fn [geo-name calendar-year population ehcplans ehcp-per-10k]
       [:div [:b geo-name]
        [:br]
        "Calendar Year " calendar-year
        [:br]
        count-label (format "%,d" ehcplans)
        [:br]
        "Population: " (format "%,d" (m/round population))
        [:br]
        per-10k-label (format "%,.2f" ehcp-per-10k)])
     (:geo-name ds) (:calendar-year ds) (:population ds) (ehcplan-field ds) (ds y-col))))

^:kindly/hide-code
(defn benchmark-chart [{:keys [ds title offset-x box-width x-col y-col hover-fn]
                        :or {offset-x -40
                             box-width 0.3
                             x-col "Academic Year"
                             y-col "EHCPs per 10k"}}]
  (let [base       (-> ds
                       (tc/add-column
                        :hover hover-fn)
                       (tc/rename-columns sweet-column-names))
        neighbours (-> base
                       (tc/drop-rows #(= (% "Local Authority") la-name)))
        subject    (-> base
                       (tc/select-rows #(= (% "Local Authority") la-name)))]
    (-> neighbours
        (pj/lay-boxplot x-col y-col {:x-type :categorical :alpha 0.2 :box-width box-width})
        (pj/lay-point {:color    "Local Authority" :shape "Local Authority"
                       :tooltip  :hover
                       :alpha    1.0
                       :size     5
                       :offset-x offset-x
                       :x-type   :categorical})
        (pj/lay-point {:data    subject
                       :tooltip :hover
                       :color   "Local Authority" :shape "Local Authority"
                       :size    9
                       :alpha   1.0
                       :x-type  :categorical})
        geo-color-and-shape-scale
        (pj/options {:title title})
        ;; (pj/scale :y {:include 0})
        (pj/options default-chart-options))))

^:kindly/hide-code
(def overall-ehcp-per-10k (caseload-by-setting :ehcplans))

^:kindly/hide-code
(benchmark-chart {:ds overall-ehcp-per-10k
                  :title "Overall Rate of EHCPs"
                  :hover-fn (AY-hover-fn {:ehcplan-field :ehcplans :y-col "EHCPs per 10k"})})

^:kindly/hide-code
(def special-ehcp-per-10k
  (caseload-by-setting :special_total))

^:kindly/hide-code
(benchmark-chart {:ds special-ehcp-per-10k
                  :title "Specialist Rate of EHCPs"
                  :hover-fn (AY-hover-fn {:ehcplan-field :special_total
                                          :y-col "EHCPs per 10k"})})

^:kindly/hide-code
(def mainstream-ehcp-per-10k
  (caseload-by-setting :mainstream_total))

^:kindly/hide-code
(benchmark-chart {:ds mainstream-ehcp-per-10k
                  :title "Mainstream Rate of EHCPs"
                  :hover-fn (AY-hover-fn {:ehcplan-field :mainstream_total
                                          :y-col "EHCPs per 10k"})})

^:kindly/hide-code
(def ap_pru-ehcp-per-10k
  (caseload-by-setting :ap_pru_total))

^:kindly/hide-code
(benchmark-chart {:ds ap_pru-ehcp-per-10k
                  :title "AP and PRU Rate of EHCPs"
                  :hover-fn (AY-hover-fn {:ehcplan-field :ap_pru_total
                                          :y-col "EHCPs per 10k"})})

^:kindly/hide-code
(def fe-ehcp-per-10k
  (caseload-by-setting :fe_total))

^:kindly/hide-code
(benchmark-chart {:ds fe-ehcp-per-10k
                  :title "Further Education Rate of EHCPs"
                  :hover-fn (AY-hover-fn {:ehcplan-field :fe_total
                                          :y-col "EHCPs per 10k"})})

(-> @caseload/table
    (tc/select-rows (fn [r] ((conj neighbours-pred la-name) (:la_name r))))
    (tc/select-rows (fn [r] (= "All EHC plans" (:breakdown_topic r))))
    (tc/group-by [:time_period])
    (tc/aggregate {:ehe-missing     #(count (filter nil? (% :elective_home_education)))
                   :parents-missing #(count (filter nil? (% :other_arrangements_parents)))
                   :la-missing      #(count (filter nil? (% :other_arrangements_la)))}))

(def non-school-per-10k
  (calculate
   :numerator-ds
   (-> @caseload/table
       (tc/map-columns :calendar-year [:time_period] caseload/time_period->calendar-year)
       (tc/map-columns :academic-year [:time_period] caseload/time_period->academic-year)
       (tc/select-rows (fn [r] ((conj neighbours-pred la-name) (:la_name r))))
       (tc/rename-columns {:la_name :geo-name})
       (tc/select-rows (fn [r] (= "All EHC plans" (:breakdown_topic r))))
       (tc/map-columns :non_school [:elective_home_education
                                    :other_arrangements_parents
                                    :other_arrangements_la] +)
       (tc/select-columns [:time_period :calendar-year :academic-year :geo-name :non_school]))
   :denominator-ds
   population-total
   ;; When we have background populations by AY we should change the join
   :join-keys [:geo-name :calendar-year]
   :output-field "EHCPs per 10k"
   :input-fields [:population :non_school]))

^:kindly/hide-code
(def non-school-per-10k
  (non-school-setting :non-school))

^:kindly/hide-code
(benchmark-chart {:ds non-school-per-10k
                  :title "Non School Based Education Rate of EHCPs"
                  :hover-fn (AY-hover-fn {:ehcplan-field :elective_home_education
                                          :y-col "EHCPs per 10k"})})

^:kindly/hide-code
(def ehe-ehcp-per-10k
  (caseload-by-setting :elective_home_education))

^:kindly/hide-code
(benchmark-chart {:ds ehe-ehcp-per-10k
                  :title "Elective Home Education Rate of EHCPs"
                  :hover-fn (AY-hover-fn {:ehcplan-field :elective_home_education
                                          :y-col "EHCPs per 10k"})})

^:kindly/hide-code
(def opr-ehcp-per-10k
  (caseload-by-setting :other_arrangements_parents))

^:kindly/hide-code
(benchmark-chart {:ds opr-ehcp-per-10k
                  :title "Other Arrangements by Parents Rate of EHCPs"
                  :hover-fn (AY-hover-fn {:ehcplan-field :other_arrangements_parents
                                          :y-col "EHCPs per 10k"})})

^:kindly/hide-code
(def ola-ehcp-per-10k
  (caseload-by-setting :other_arrangements_la))

^:kindly/hide-code
(benchmark-chart {:ds ola-ehcp-per-10k
                  :title "Other Arrangements by LA Rate of EHCPs"
                  :hover-fn (AY-hover-fn {:ehcplan-field :other_arrangements_la
                                          :y-col "EHCPs per 10k"})})

;;; ## New Plan Analysis

^:kindly/hide-code
(defn newplans-by-setting [setting]
  (calculate
   :numerator-ds
   (-> @newplans/table
       (tc/select-rows (fn [r] ((conj neighbours-pred la-name) (:la_name r))))
       (tc/rename-columns {:la_name :geo-name :time_period :calendar-year})
       (tc/select-rows (fn [r] (= "All new EHC plans" (:breakdown_topic r))))
       (tc/select-columns [:calendar-year :geo-name setting]))
   :denominator-ds
   population-total
   :join-keys [:geo-name :calendar-year]
   :output-field "New EHCPs per 10k"
   :input-fields [setting :population]))

^:kindly/hide-code
(def overall-new-ehcp-per-10k (newplans-by-setting :new_ehc_plans))

^:kindly/hide-code
(benchmark-chart {:ds overall-new-ehcp-per-10k
                  :title "Overall Rate of New EHCPs"
                  :x-col "Calendar Year"
                  :y-col "New EHCPs per 10k"
                  :hover-fn (CY-hover-fn {:ehcplan-field :new_ehc_plans
                                          :y-col "New EHCPs per 10k"
                                          :count-label   "New EHC Plans: "
                                          :per-10k-label "New EHCPs per 10k: "})})

^:kindly/hide-code
(def special-new-ehcp-per-10k (newplans-by-setting :special_total))

^:kindly/hide-code
(benchmark-chart {:ds special-new-ehcp-per-10k
                  :title "Overall Rate of New EHCPs in Specialist Settings"
                  :x-col "Calendar Year"
                  :y-col "New EHCPs per 10k"
                  :hover-fn (CY-hover-fn {:ehcplan-field :special_total
                                          :y-col "New EHCPs per 10k"
                                          :count-label   "New EHC Plans: "
                                          :per-10k-label "New EHCPs per 10k: "})})

^:kindly/hide-code
(def mainstream-new-ehcp-per-10k (newplans-by-setting :mainstream_total))

^:kindly/hide-code
(benchmark-chart {:ds mainstream-new-ehcp-per-10k
                  :title "Overall Rate of New EHCPs in Mainstream Settings"
                  :x-col "Calendar Year"
                  :y-col "New EHCPs per 10k"
                  :hover-fn (CY-hover-fn {:ehcplan-field :mainstream_total
                                          :y-col "New EHCPs per 10k"
                                          :count-label   "New EHC Plans: "
                                          :per-10k-label "New EHCPs per 10k: "})})

^:kindly/hide-code
(def ap_pru-new-ehcp-per-10k (newplans-by-setting :ap_pru_total))

^:kindly/hide-code
(benchmark-chart {:ds ap_pru-new-ehcp-per-10k
                  :title "Overall Rate of New EHCPs in AP & PRU Settings"
                  :x-col "Calendar Year"
                  :y-col "New EHCPs per 10k"
                  :hover-fn (CY-hover-fn {:ehcplan-field :ap_pru_total
                                          :y-col "New EHCPs per 10k"
                                          :count-label   "New EHC Plans: "
                                          :per-10k-label "New EHCPs per 10k: "})})

^:kindly/hide-code
(def fe-new-ehcp-per-10k (newplans-by-setting :fe_total))

^:kindly/hide-code
(benchmark-chart {:ds fe-new-ehcp-per-10k
                  :title "Overall Rate of New EHCPs in Further Education Settings"
                  :x-col "Calendar Year"
                  :y-col "New EHCPs per 10k"
                  :hover-fn (CY-hover-fn {:ehcplan-field :fe_total
                                          :y-col "New EHCPs per 10k"
                                          :count-label   "New EHC Plans: "
                                          :per-10k-label "New EHCPs per 10k: "})})

^:kindly/hide-code
(def ehe-new-ehcp-per-10k (newplans-by-setting :elective_home_education))

^:kindly/hide-code
(benchmark-chart {:ds ehe-new-ehcp-per-10k
                  :title "Overall Rate of New EHCPs in Elective Home Education Settings"
                  :x-col "Calendar Year"
                  :y-col "New EHCPs per 10k"
                  :hover-fn (CY-hover-fn {:ehcplan-field :elective_home_education
                                          :y-col "New EHCPs per 10k"
                                          :count-label   "New EHC Plans: "
                                          :per-10k-label "New EHCPs per 10k: "})})

^:kindly/hide-code
(def opr-new-ehcp-per-10k (newplans-by-setting :other_arrangements_parents))

^:kindly/hide-code
(benchmark-chart {:ds opr-new-ehcp-per-10k
                  :title "Overall Rate of New EHCPs in Other Arrangements by Parents Settings"
                  :x-col "Calendar Year"
                  :y-col "New EHCPs per 10k"
                  :hover-fn (CY-hover-fn {:ehcplan-field :other_arrangements_parents
                                          :y-col "New EHCPs per 10k"
                                          :count-label   "New EHC Plans: "
                                          :per-10k-label "New EHCPs per 10k: "})})

^:kindly/hide-code
(def ola-new-ehcp-per-10k (newplans-by-setting :other_arrangements_la))

^:kindly/hide-code
(benchmark-chart {:ds ola-new-ehcp-per-10k
                  :title "Overall Rate of New EHCPs in Other Arrangements by LA Settings"
                  :x-col "Calendar Year"
                  :y-col "New EHCPs per 10k"
                  :hover-fn (CY-hover-fn {:ehcplan-field :other_arrangements_la
                                          :y-col "New EHCPs per 10k"
                                          :count-label   "New EHC Plans: "
                                          :per-10k-label "New EHCPs per 10k: "})})

;;; ## Ceased Plan Analysis

^:kindly/hide-code
(defn ceasedplans-by-reason [reason]
  (calculate
   :numerator-ds
   (-> @ceased-plans/table
       (tc/select-rows (fn [r] ((conj neighbours-pred la-name) (:la_name r))))
       (tc/rename-columns {:la_name :geo-name :time_period :calendar-year})
       (tc/select-rows (fn [r] (= "All ceased EHC plans" (:breakdown_topic r))))
       (tc/select-columns [:calendar-year :geo-name reason]))
   :denominator-ds
   population-total
   :join-keys [:geo-name :calendar-year]
   :output-field "Ceased EHCPs per 10k"
   :input-fields [reason :population]))

^:kindly/hide-code
(def overall-ceased-ehcp-per-10k
  (ceasedplans-by-reason :total_ceased))

^:kindly/hide-code
(benchmark-chart {:ds overall-ceased-ehcp-per-10k
                  :title "Overall Rate of Ceased Plans"
                  :x-col "Calendar Year"
                  :y-col "Ceased EHCPs per 10k"
                  :offset-x -70
                  :hover-fn (CY-hover-fn {:ehcplan-field :total_ceased
                                          :y-col "Ceased EHCPs per 10k"
                                          :count-label   "Ceased EHC Plans: "
                                          :per-10k-label "Ceased EHCPs per 10k: "})})

^:kindly/hide-code
(def reason-labels
  {:max_age           "Reached max age"
   :needs_met         "Needs met"
   :he                "Higher education"
   :employ            "Employment"
   :transfer          "Transferred to other LA"
   :no_engage         "No longer engaging"
   :moved_outside_eng "Moved outside England"
   :deceased          "Deceased"
   :other             "Other"})

^:kindly/hide-code
(def ceased-reasons-per-10k
  (calculate
   :numerator-ds
   (-> @ceased-plans/table
       (tc/select-rows (fn [r] ((conj neighbours-pred la-name) (:la_name r))))
       (tc/rename-columns {:la_name :geo-name :time_period :calendar-year})
       (tc/select-rows (fn [r] (= "All ceased EHC plans" (:breakdown_topic r))))
       (tc/select-columns [:calendar-year :geo-name
                           :max_age :needs_met :he :employ :transfer
                           :no_engage :moved_outside_eng :deceased :other])
       (tc/pivot->longer [:max_age :needs_met :he :employ :transfer
                          :no_engage :moved_outside_eng :deceased :other]
                         {:target-columns :reason :value-column-name :ceased-plans})
       (tc/map-columns :reason [:reason] reason-labels))
   :denominator-ds population-total
   ;; When we have background populations by AY we should change the join
   :join-keys [:geo-name :calendar-year]
   :output-field "Ceased EHCPs per 10k"
   :input-fields [:ceased-plans :population]))

^:kindly/hide-code
(defn ceased-reason [reason-label]
  (tc/select-rows ceased-reasons-per-10k #(= reason-label (:reason %))))

^:kindly/hide-code
(benchmark-chart {:ds (ceased-reason "Reached max age")
                  :title "Ceased Plans per 10k: Reached Max Age"
                  :x-col "Calendar Year"
                  :y-col "Ceased EHCPs per 10k"
                  :offset-x -70
                  :hover-fn (CY-hover-fn {:ehcplan-field :ceased-plans
                                          :y-col "Ceased EHCPs per 10k"
                                          :count-label   "Ceased EHC Plans: "
                                          :per-10k-label "Ceased EHCPs per 10k: "})})

^:kindly/hide-code
(benchmark-chart {:ds (ceased-reason "Needs met")
                  :title "Ceased Plans per 10k: Needs Met"
                  :x-col "Calendar Year"
                  :y-col "Ceased EHCPs per 10k"
                  :offset-x -70
                  :hover-fn (CY-hover-fn {:ehcplan-field :ceased-plans
                                          :y-col "Ceased EHCPs per 10k"
                                          :count-label   "Ceased EHC Plans: "
                                          :per-10k-label "Ceased EHCPs per 10k: "})})

^:kindly/hide-code
(benchmark-chart {:ds (ceased-reason "Higher education")
                  :title "Ceased Plans per 10k: Higher Education"
                  :x-col "Calendar Year"
                  :y-col "Ceased EHCPs per 10k"
                  :offset-x -70
                  :hover-fn (CY-hover-fn {:ehcplan-field :ceased-plans
                                          :y-col "Ceased EHCPs per 10k"
                                          :count-label   "Ceased EHC Plans: "
                                          :per-10k-label "Ceased EHCPs per 10k: "})})

^:kindly/hide-code
(benchmark-chart {:ds (ceased-reason "Employment")
                  :title "Ceased Plans per 10k: Employment"
                  :x-col "Calendar Year"
                  :y-col "Ceased EHCPs per 10k"
                  :offset-x -70
                  :hover-fn (CY-hover-fn {:ehcplan-field :ceased-plans
                                          :y-col "Ceased EHCPs per 10k"
                                          :count-label   "Ceased EHC Plans: "
                                          :per-10k-label "Ceased EHCPs per 10k: "})})
^:kindly/hide-code
(benchmark-chart {:ds (ceased-reason "Transferred to other LA")
                  :title "Ceased Plans per 10k: Transferred to other LA"
                  :x-col "Calendar Year"
                  :y-col "Ceased EHCPs per 10k"
                  :offset-x -70
                  :hover-fn (CY-hover-fn {:ehcplan-field :ceased-plans
                                          :y-col "Ceased EHCPs per 10k"
                                          :count-label   "Ceased EHC Plans: "
                                          :per-10k-label "Ceased EHCPs per 10k: "})})

^:kindly/hide-code
(benchmark-chart {:ds (ceased-reason "No longer engaging")
                  :title "Ceased Plans per 10k: No Longer Engaging"
                  :x-col "Calendar Year"
                  :y-col "Ceased EHCPs per 10k"
                  :offset-x -70
                  :hover-fn (CY-hover-fn {:ehcplan-field :ceased-plans
                                          :y-col "Ceased EHCPs per 10k"
                                          :count-label   "Ceased EHC Plans: "
                                          :per-10k-label "Ceased EHCPs per 10k: "})})

^:kindly/hide-code
(benchmark-chart {:ds (ceased-reason "Moved outside England")
                  :title "Ceased Plans per 10k: Moved Outside England"
                  :x-col "Calendar Year"
                  :y-col "Ceased EHCPs per 10k"
                  :offset-x -70
                  :hover-fn (CY-hover-fn {:ehcplan-field :ceased-plans
                                          :y-col "Ceased EHCPs per 10k"
                                          :count-label   "Ceased EHC Plans: "
                                          :per-10k-label "Ceased EHCPs per 10k: "})})

^:kindly/hide-code
(benchmark-chart {:ds (ceased-reason "Deceased")
                  :title "Ceased Plans per 10k: Deceased"
                  :x-col "Calendar Year"
                  :y-col "Ceased EHCPs per 10k"
                  :offset-x -70
                  :hover-fn (CY-hover-fn {:ehcplan-field :ceased-plans
                                          :y-col "Ceased EHCPs per 10k"
                                          :count-label   "Ceased EHC Plans: "
                                          :per-10k-label "Ceased EHCPs per 10k: "})})

^:kindly/hide-code
(benchmark-chart {:ds (ceased-reason "Other")
                  :title "Ceased Plans per 10k: Other"
                  :x-col "Calendar Year"
                  :y-col "Ceased EHCPs per 10k"
                  :offset-x -70
                  :hover-fn (CY-hover-fn {:ehcplan-field :ceased-plans
                                          :y-col "Ceased EHCPs per 10k"
                                          :count-label   "Ceased EHC Plans: "
                                          :per-10k-label "Ceased EHCPs per 10k: "})})

;;; ## Timeliness Analysis

^:kindly/hide-code
(def timeliness-percentages
  (-> @timeliness/table
      (tc/select-rows (fn [r] ((conj neighbours-pred la-name) (:la_name r))))
      (tc/rename-columns {:la_name :geo-name :time_period :calendar-year})
      (tc/select-columns
       [:calendar-year :geo-name :breakdown_topic :breakdown
        :plans_issued_den
        :pc_plans_issued_within_20_weeks :pc_plans_issued_gt20weeks_ltyear :pc_plans_issued_gt_1_year
        :plans_issued_within_20_weeks :plans_issued_gt20weeks_ltyear :plans_issued_gt_1_year])
      (tc/select-rows (fn [r] (= "All EHC plans" (:breakdown_topic r))))
      (tc/order-by [:geo-name :calendar-year])))

^:kindly/hide-code
(defn timeliness-percentages-chart [ds title timeliness-field count-field]
  (let [base (-> ds
                 (tc/rename-columns
                  (assoc sweet-column-names
                         :pc_plans_issued_within_20_weeks "Pct Plans Issued w/in 20 Weeks"
                         :pc_plans_issued_gt20weeks_ltyear "Pct Plans Between 20 Weeks and 1 Year"
                         :pc_plans_issued_gt_1_year "Pct Plans Issued After 1 Year"
                         :plans_issued_within_20_weeks "Plans Issued w/in 20 Weeks"
                         :plans_issued_gt20weeks_ltyear "Plans Between 20 Weeks and 1 Year"
                         :plans_issued_gt_1_year "Plans Issued After 1 Year"))
                 (tc/add-column
                  :hover
                  (fn [ds] (map
                            (fn [geo-name calendar-year timeliness-value timeliness-number]
                              [:div [:b geo-name]
                               [:br]
                               "Calendar Year " calendar-year
                               [:br]
                               (str timeliness-field ": " timeliness-value)
                               [:br]
                               "Number of plans: " timeliness-number])
                            (ds "Local Authority") (ds "Calendar Year") (ds timeliness-field) (ds count-field)))))
        neighbours
        (-> base
            (tc/drop-rows #(= (% "Local Authority") la-name)))
        subject (-> base
                    (tc/select-rows #(= (% "Local Authority") la-name)))]
    (-> neighbours
        (pj/lay-boxplot "Calendar Year" timeliness-field box-plot-options)
        (pj/lay-point neighbour-points-options)
        (pj/lay-point (assoc subject-point-options :data subject))
        geo-color-and-shape-scale
        (pj/scale :y {:include 0})
        (pj/options {:title title})
        (pj/options default-chart-options))))

^:kindly/hide-code
;; The "20 weeks to 1 year" and "over 1 year" breakdowns are only published
;; from 2023 onwards; "within 20 weeks" goes back to 2019.
(timeliness-percentages-chart timeliness-percentages 
                              "Plans within 20 weeks" 
                              "Pct Plans Issued w/in 20 Weeks"
                              "Plans Issued w/in 20 Weeks")

^:kindly/hide-code
(-> (timeliness-percentages-chart timeliness-percentages 
                                  "Plans between 20 weeks and 1 Year" 
                                  "Pct Plans Between 20 Weeks and 1 Year"
                                  "Plans Between 20 Weeks and 1 Year")
    (assoc-in [:layers 0 :mapping :box-width] 0.2)
    (assoc-in [:layers 1 :mapping :offset-x] -70))

^:kindly/hide-code
(-> (timeliness-percentages-chart timeliness-percentages 
                                  "Plans Issued after 1 Year" 
                                  "Pct Plans Issued After 1 Year"
                                  "Plans Issued After 1 Year")
    (assoc-in [:layers 0 :mapping :box-width] 0.2)
    (assoc-in [:layers 1 :mapping :offset-x] -70))

;;; ## Assessments

^:kindly/hide-code
(defn assessments-by-category [category]
  (calculate
   :numerator-ds
   (-> @ehcna/table
       (tc/select-rows (fn [r] ((conj neighbours-pred la-name) (:la_name r))))
       (tc/rename-columns {:la_name :geo-name :time_period :calendar-year})
       (tc/select-rows (fn [r] (= "All EHC needs assessments" (:breakdown_topic r))))
       (tc/select-columns [:calendar-year :geo-name category])
       (tc/drop-missing [category]))
   :denominator-ds
   population-total
   :join-keys [:geo-name :calendar-year]
   :output-field "EHCNAs per 10k"
   :input-fields [category :population]))

^:kindly/hide-code
(def assessments-in-year (assessments-by-category :assess_in_year))

^:kindly/hide-code
(benchmark-chart {:ds assessments-in-year
                  :title "Assessments in Year"
                  :x-col "Calendar Year"
                  :y-col "EHCNAs per 10k"
                  :offset-x -70
                  :hover-fn (CY-hover-fn {:ehcplan-field :assess_in_year
                                          :y-col "EHCNAs per 10k"
                                          :count-label   "EHCNAs: "
                                          :per-10k-label "EHCNAs per 10k: "})})

^:kindly/hide-code
(def number_assess_tribunal-in-year (assessments-by-category :number_assess_tribunal))

^:kindly/hide-code
(benchmark-chart {:ds number_assess_tribunal-in-year
                  :title "Tribunals Related to Assessment Decisions in Year"
                  :x-col "Calendar Year"
                  :y-col "EHCNAs per 10k"
                  :offset-x -70
                  :hover-fn (CY-hover-fn {:ehcplan-field :number_assess_tribunal
                                          :y-col "EHCNAs per 10k"
                                          :count-label   "EHCNAs: "
                                          :per-10k-label "EHCNAs per 10k: "})})

;;; ## Requests

^:kindly/hide-code
(defn requests-by-category [category]
  (calculate
   :numerator-ds
   (-> @ehcnar/table
       (tc/select-rows (fn [r] ((conj neighbours-pred la-name) (:la_name r))))
       (tc/rename-columns {:la_name :geo-name :time_period :calendar-year})
       (tc/select-rows (fn [r] (= "All requests for an EHC needs assessment" (:breakdown_topic r))))
       (tc/select-columns [:calendar-year :geo-name category])
       (tc/drop-missing [category]))
   :denominator-ds
   population-total
   :join-keys [:geo-name :calendar-year]
   :output-field "EHCNARs per 10k"
   :input-fields [category :population]))

^:kindly/hide-code
(def requests-in-year (requests-by-category :requests_received_in_year))

^:kindly/hide-code
(benchmark-chart {:ds requests-in-year
                  :title "Requests in Year"
                  :x-col "Calendar Year"
                  :y-col "EHCNARs per 10k"
                  :offset-x -70
                  :hover-fn (CY-hover-fn {:ehcplan-field :requests_received_in_year
                                          :y-col "EHCNARs per 10k"
                                          :count-label   "EHCNARs: "
                                          :per-10k-label "EHCNARs per 10k: "})})

^:kindly/hide-code
(def tribunal_related_request-in-year (requests-by-category :tribunal_related_request))

^:kindly/hide-code
(benchmark-chart {:ds tribunal_related_request-in-year
                  :title "Requests Subject to a Tribunal in Year"
                  :x-col "Calendar Year"
                  :y-col "EHCNARs per 10k"
                  :offset-x -70
                  :box-width 0.2
                  :hover-fn (CY-hover-fn {:ehcplan-field :tribunal_related_request
                                          :y-col "EHCNARs per 10k"
                                          :count-label   "EHCNARs: "
                                          :per-10k-label "EHCNARs per 10k: "})})

;;; ## Needs analysis

^:kindly/hide-code
(def needs-per-10k
  (calculate
   :numerator-ds
   (-> @needs-caseload/table
       (tc/map-columns :calendar-year [:time_period] caseload/time_period->calendar-year)
       (tc/map-columns :academic-year [:time_period] caseload/time_period->academic-year)
       (tc/select-rows (fn [r] ((conj neighbours-pred la-name) (:la_name r))))
       (tc/rename-columns {:la_name :geo-name})
       (tc/select-rows (fn [r] (= "All EHC plans" (:breakdown_topic r))))
       (tc/select-columns [:time_period :calendar-year :academic-year :geo-name
                           :number_asd :number_ds :number_hi :number_mld :number_msi
                           :number_oth :number_pd :number_pmld :number_semh
                           :number_slcn :number_sld  :number_spld :number_vi
                           :number_need_unknown])
       (tc/pivot->longer [:number_asd :number_ds :number_hi :number_mld :number_msi
                          :number_oth :number_pd :number_pmld :number_semh
                          :number_slcn :number_sld  :number_spld :number_vi
                          :number_need_unknown]
                         {:target-columns [:need] :value-column-name :ehc-plans :splitter #"number_(.+)"})
       (tc/map-columns :need [:need] #(if (= % "need_unknown") "Unknown" (clojure.string/upper-case %))))
   :denominator-ds
   population-total
   ;; When we have background populations by AY we should change the join
   :join-keys [:geo-name :calendar-year]
   :output-field "EHCPs per 10k"
   :input-fields [:ehc-plans :population]))

^:kindly/hide-code
(def needs-2026-per-10k
  (-> needs-per-10k
      (tc/select-rows #(= 2026 (:calendar-year %)))))

^:kindly/hide-code
(def top-5-needs
  (into (sorted-set) (-> needs-2026-per-10k
                         (tc/select-rows (fn [r] (= la-name (:geo-name r))))
                         (tc/order-by [:ehc-plans] [:desc])
                         (tc/head 5)
                         (:need))))

^:kindly/hide-code
(def top5-needs-2026-per-10k
  (-> needs-2026-per-10k
      (tc/select-rows (fn [r] (top-5-needs (:need r))))))

^:kindly/hide-code
(defn needs-2026-chart [ds title]
  (let [base       (-> ds
                       (tc/add-column
                        :hover
                        #(map
                          (fn [geo-name need population ehcplans ehcp-per-10k]
                            [:div [:b geo-name]
                             [:br]
                             need " plans: " (format "%,d" ehcplans)
                             [:br]
                             "Population: " (format "%,d" (m/round population))
                             [:br]
                             "EHCP per 10k: " (format "%,.2f" ehcp-per-10k)])
                          (:geo-name %) (:need %) (:population %) (:ehc-plans %) (% "EHCPs per 10k")))
                       (tc/rename-columns sweet-column-names)
                       (tc/rename-columns {:need "Need"}))
        neighbours (-> base
                       (tc/drop-rows #(= (% "Local Authority") la-name)))
        subject    (-> base
                       (tc/select-rows #(= (% "Local Authority") la-name)))]
    (-> neighbours
        (pj/lay-boxplot "Need" "EHCPs per 10k" {:x-type :categorical :alpha 0.2 :box-width 0.3})
        (pj/lay-point {:data    subject
                       :tooltip :hover
                       :color   "Local Authority" :shape "Local Authority"
                       :size    9
                       :alpha   1.0
                       :x-type  :categorical})
        geo-color-and-shape-scale
        (pj/options {:title title})
        ;; (pj/scale :y {:include 0})
        (pj/options default-chart-options))))

^:kindly/hide-code
(defn needs5-2026-chart [ds title]
  (let [base       (-> ds
                       (tc/add-column
                        :hover
                        #(map
                          (fn [geo-name need population ehcplans ehcp-per-10k]
                            [:div [:b geo-name]
                             [:br]
                             need " plans: " (format "%,d" ehcplans)
                             [:br]
                             "Population: " (format "%,d" (m/round population))
                             [:br]
                             "EHCP per 10k: " (format "%,.2f" ehcp-per-10k)])
                          (:geo-name %) (:need %) (:population %) (:ehc-plans %) (% "EHCPs per 10k")))
                       (tc/rename-columns sweet-column-names)
                       (tc/rename-columns {:need "Need"}))
        neighbours (-> base
                       (tc/drop-rows #(= (% "Local Authority") la-name)))
        subject    (-> base
                       (tc/select-rows #(= (% "Local Authority") la-name)))]
    (-> neighbours
        (pj/lay-boxplot "Need" "EHCPs per 10k" {:x-type :categorical :alpha 0.2 :box-width 0.25})
        (pj/lay-point {:color    "Local Authority" :shape "Local Authority"
                       :tooltip  :hover
                       :alpha    1.0
                       :size     5
                       :offset-x -60
                       :x-type   :categorical})
        (pj/lay-point {:data    subject
                       :tooltip :hover
                       :color   "Local Authority" :shape "Local Authority"
                       :size    9
                       :alpha   1.0
                       :x-type  :categorical})
        geo-color-and-shape-scale
        (pj/options {:title title})
        ;; (pj/scale :y {:include 0})
        (pj/options default-chart-options))))


^:kindly/hide-code
(needs-2026-chart needs-2026-per-10k "EHC Plans per 10k by Primary Need, 2025/26")

^:kindly/hide-code
(needs5-2026-chart top5-needs-2026-per-10k "EHC Plans per 10k, Main Primary Needs, 2025/26")

;;; ## Needs analysis, New Plans

^:kindly/hide-code
(def newplans-needs-per-10k
  (calculate
   :numerator-ds
   (-> @needs-newplans/table
       (tc/select-rows (fn [r] ((conj neighbours-pred la-name) (:la_name r))))
       (tc/rename-columns {:la_name :geo-name})
       (tc/select-rows (fn [r] (= "All EHC plans" (:breakdown_topic r))))
       (tc/select-columns [:calendar-year :geo-name :number_asd :number_ds :number_hi :number_mld
                           :number_msi :number_oth :number_pd :number_pmld
                           :number_semh :number_slcn :number_sld :number_spld
                           :number_vi :number_need_unknown])
       (tc/pivot->longer [:number_asd :number_ds :number_hi :number_mld
                          :number_msi :number_oth :number_pd :number_pmld
                          :number_semh :number_slcn :number_sld :number_spld
                          :number_vi :number_need_unknown]
                         {:target-columns [:need] :value-column-name :ehc-plans :splitter #"number_(.+)"})
       (tc/map-columns :need [:need] #(if (= % "need_unknown") "Unknown" (clojure.string/upper-case %))))
   :denominator-ds
   population-total
   ;; When we have background populations by AY we should change the join
   :join-keys [:geo-name :calendar-year]
   :output-field "EHCPs per 10k"
   :input-fields [:ehc-plans :population]))

^:kindly/hide-code
(def newplans-needs-2025-per-10k
  (-> newplans-needs-per-10k
      (tc/select-rows #(= 2025 (:calendar-year %)))))

^:kindly/hide-code
(def newplans-top-5-needs
  (into (sorted-set) (-> newplans-needs-2025-per-10k
                         (tc/select-rows (fn [r] (= la-name (:geo-name r))))
                         (tc/order-by [:ehc-plans] [:desc])
                         (tc/head 5)
                         (:need))))

^:kindly/hide-code
(def newplans-top5-needs-2025-per-10k
  (-> newplans-needs-2025-per-10k
      (tc/select-rows (fn [r] (top-5-needs (:need r))))))

^:kindly/hide-code
(needs5-2026-chart newplans-top5-needs-2025-per-10k "New EHC Plans per 10k, Main Primary Needs, 2025")

;;; ## Settings Analysis, By Age

^:kindly/hide-code
(def setting-labels
  {:ehcplans                   "Overall"
   :special_total              "Specialist"
   :mainstream_total           "Mainstream"
   :ap_pru_total               "AP and PRU"
   :fe_total                   "Further Education"
   :elective_home_education    "Elective Home Education"
   :other_arrangements_parents "Other Arrangements by Parents"
   :other_arrangements_la      "Other Arrangements by LA"})

^:kindly/hide-code
;; Age breakdown ("Age at start of academic year") is published from 2023/24 onwards
(def caseload-by-setting-and-age
  (calculate
   :numerator-ds
   (-> @caseload/table
       (tc/map-columns :calendar-year [:time_period] caseload/time_period->calendar-year)
       (tc/map-columns :academic-year [:time_period] caseload/time_period->academic-year)
       (tc/select-rows (fn [r] ((conj neighbours-pred la-name) (:la_name r))))
       (tc/rename-columns {:la_name :geo-name :breakdown :age})
       (tc/select-rows (fn [r] (= "Age at start of academic year" (:breakdown_topic r))))
       (tc/select-columns [:time_period :calendar-year :academic-year :geo-name :age
                           :ehcplans :special_total :mainstream_total :ap_pru_total
                           :fe_total :elective_home_education
                           :other_arrangements_parents :other_arrangements_la])
       (tc/pivot->longer [:ehcplans :special_total :mainstream_total :ap_pru_total
                          :fe_total :elective_home_education
                          :other_arrangements_parents :other_arrangements_la]
                         {:target-columns :setting :value-column-name :ehc-plans})
       (tc/map-columns :setting [:setting] setting-labels))
   :denominator-ds
   population-total
   ;; When we have background populations by AY we should change the join
   :join-keys [:geo-name :calendar-year]
   :output-field "EHCPs per 10k"
   :input-fields [:ehc-plans :population]))

^:kindly/hide-code
(defn setting-and-age [setting-label age]
  (-> caseload-by-setting-and-age
      (tc/select-rows #(= setting-label (:setting %)))
      (tc/select-rows #(= age (:age %)))))

^:kindly/hide-code
(benchmark-chart {:ds (setting-and-age "Specialist" "age 4")
                  :title "Specialist Rate of EHCPs, Age 4"
                  :box-width 0.2
                  :offset-x -70
                  :hover-fn (AY-hover-fn {:ehcplan-field :ehc-plans
                                          :y-col "EHCPs per 10k"})})

^:kindly/hide-code
(benchmark-chart {:ds (setting-and-age "Specialist" "age 6")
                  :title "Specialist Rate of EHCPs, Age 6"
                  :box-width 0.2
                  :offset-x -70
                  :hover-fn (AY-hover-fn {:ehcplan-field :ehc-plans
                                          :y-col "EHCPs per 10k"})})

;;; ## Settings Analysis, By Age Group

^:kindly/hide-code
(def caseload-by-setting-and-agegroup
  (calculate
   :numerator-ds
   (-> @caseload/table
       (tc/map-columns :calendar-year [:time_period] caseload/time_period->calendar-year)
       (tc/map-columns :academic-year [:time_period] caseload/time_period->academic-year)
       (tc/select-rows (fn [r] ((conj neighbours-pred la-name) (:la_name r))))
       (tc/rename-columns {:la_name :geo-name :breakdown :age})
       (tc/select-rows (fn [r] (= "Age at start of academic year" (:breakdown_topic r))))
       (tc/select-columns [:time_period :calendar-year :academic-year :geo-name :age
                           :ehcplans :special_total :mainstream_total :ap_pru_total
                           :fe_total :elective_home_education
                           :other_arrangements_parents :other_arrangements_la])
       (tc/pivot->longer [:ehcplans :special_total :mainstream_total :ap_pru_total
                          :fe_total :elective_home_education
                          :other_arrangements_parents :other_arrangements_la]
                         {:target-columns :setting :value-column-name :ehc-plans})
       (tc/map-columns :setting [:setting] setting-labels)
       (tc/map-columns :age-group [:age] #(-> (re-find #"\d+" %) parse-long age-groupings/age->lsrp-age-group))
       ;; calendar year is needed for the join-keys
       (tc/group-by [:time_period :calendar-year :academic-year :geo-name :setting :age-group])
       (tc/aggregate {:ehc-plans #(reduce + (% :ehc-plans))}))
   :denominator-ds
   population-total
   ;; When we have background populations by AY we should change the join
   :join-keys [:geo-name :calendar-year]
   :output-field "EHCPs per 10k"
   :input-fields [:ehc-plans :population]))

^:kindly/hide-code
(defn setting-and-agegroup [setting-label age-group]
  (-> caseload-by-setting-and-agegroup
      (tc/select-rows #(= setting-label (:setting %)))
      (tc/select-rows #(= age-group (:age-group %)))))

^:kindly/hide-code
(benchmark-chart {:ds (setting-and-agegroup "Specialist" "Under 5")
                  :title "Specialist Rate of EHCPs, Under 5"
                  :box-width 0.2
                  :offset-x -70
                  :hover-fn (AY-hover-fn {:ehcplan-field :ehc-plans
                                          :y-col "EHCPs per 10k"})})

^:kindly/hide-code
(benchmark-chart {:ds (setting-and-agegroup "Specialist" "Age 5 to 10")
                  :title "Specialist Rate of EHCPs, Age 5 to 10"
                  :box-width 0.2
                  :offset-x -70
                  :hover-fn (AY-hover-fn {:ehcplan-field :ehc-plans
                                          :y-col "EHCPs per 10k"})})

^:kindly/hide-code
(benchmark-chart {:ds (setting-and-agegroup "Specialist" "Age 11 to 15")
                  :title "Specialist Rate of EHCPs, Age 11 to 15"
                  :box-width 0.2
                  :offset-x -70
                  :hover-fn (AY-hover-fn {:ehcplan-field :ehc-plans
                                          :y-col "EHCPs per 10k"})})

^:kindly/hide-code
(benchmark-chart {:ds (setting-and-agegroup "Specialist" "Age 16 to 19")
                  :title "Specialist Rate of EHCPs, Age 16 to 19"
                  :box-width 0.2
                  :offset-x -70
                  :hover-fn (AY-hover-fn {:ehcplan-field :ehc-plans
                                          :y-col "EHCPs per 10k"})})

^:kindly/hide-code
(benchmark-chart {:ds (setting-and-agegroup "Mainstream" "Age 11 to 15")
                  :title "Mainstream Rate of EHCPs, Age 11 to 15"
                  :box-width 0.2
                  :offset-x -70
                  :hover-fn (AY-hover-fn {:ehcplan-field :ehc-plans
                                          :y-col "EHCPs per 10k"})})

;;; ## Needs Analysis, By Age Group

^:kindly/hide-code
(def needs-per-10k-agegroup
  (calculate
   :numerator-ds
   (-> @needs-caseload/table
       (tc/map-columns :calendar-year [:time_period] caseload/time_period->calendar-year)
       (tc/map-columns :academic-year [:time_period] caseload/time_period->academic-year)
       (tc/select-rows (fn [r] ((conj neighbours-pred la-name) (:la_name r))))
       (tc/rename-columns {:la_name :geo-name :breakdown :age})
       (tc/select-rows (fn [r] (= "Child or young persons age" (:breakdown_topic r))))
       (tc/select-columns [:time_period :calendar-year :academic-year :geo-name :age
                           :number_asd :number_ds :number_hi :number_mld :number_msi
                           :number_oth :number_pd :number_pmld :number_semh
                           :number_slcn :number_sld  :number_spld :number_vi
                           :number_need_unknown])
       (tc/pivot->longer [:number_asd :number_ds :number_hi :number_mld :number_msi
                          :number_oth :number_pd :number_pmld :number_semh
                          :number_slcn :number_sld  :number_spld :number_vi
                          :number_need_unknown]
                         {:target-columns [:need] :value-column-name :ehc-plans :splitter #"number_(.+)"})
       (tc/map-columns :need [:need] #(if (= % "need_unknown") "Unknown" (clojure.string/upper-case %)))
       (tc/map-columns :age-group [:age] #(-> (re-find #"\d+" %) parse-long age-groupings/age->lsrp-age-group))
       ;; calendar year is needed for the join-keys
       (tc/group-by [:time_period :calendar-year :academic-year :geo-name :need :age-group])
       (tc/aggregate {:ehc-plans #(reduce + (% :ehc-plans))}))
   :denominator-ds
   population-total
   ;; When we have background populations by AY we should change the join
   :join-keys [:geo-name :calendar-year]
   :output-field "EHCPs per 10k"
   :input-fields [:ehc-plans :population]))

^:kindly/hide-code
;; A function becuase we need to specify age-group
(defn needs-2026-per-10k-agegroup [age-group]
  (-> needs-per-10k-agegroup
      (tc/select-rows #(= 2026 (:calendar-year %)))
      (tc/select-rows #(= age-group (:age-group %)))))

^:kindly/hide-code
(defn top-5-needs-agegroup [age-group]
  (into (sorted-set) (-> (needs-2026-per-10k-agegroup age-group)
                         (tc/select-rows (fn [r] (= la-name (:geo-name r))))
                         (tc/order-by [:ehc-plans] [:desc])
                         (tc/head 5)
                         (:need))))

^:kindly/hide-code
(defn top5-needs-2026-per-10k-agegroup [age-group]
  (-> (needs-2026-per-10k-agegroup age-group)
      (tc/select-rows (fn [r] ((top-5-needs-agegroup age-group) (:need r))))))

^:kindly/hide-code
(needs-2026-chart (needs-2026-per-10k-agegroup "Age 5 to 10")
                  "EHC Plans per 10k by Primary Need, Age 5 to 10, 2025/26")

^:kindly/hide-code
(needs5-2026-chart (top5-needs-2026-per-10k-agegroup "Age 5 to 10")
                   "EHC Plans per 10k, Main Primary Needs, Age 5 to 10, 2025/26")

^:kindly/hide-code
(comment (clay/make! {:source-path *file*}))