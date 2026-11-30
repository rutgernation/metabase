(ns metabase.channel.render.pdf.typeset-test
  "Tests for the typesetting of the backend PDF renderer."
  (:require
   [clojure.test :refer :all]
   [metabase.channel.render.pdf.font :as font]
   [metabase.channel.render.pdf.typeset :as typeset])
  (:import
   (org.apache.pdfbox.pdmodel PDDocument)))

(defn- line-text [line]
  (apply str (mapcat #(map :text (:pieces %)) line)))

(deftest words->lines-breaks-over-wide-word-test
  (testing "a word wider than the line is broken inside the word, without losing a codepoint"
    (with-open [doc (PDDocument.)]
      (binding [font/*fonts* (font/load-fonts! doc)]
        (doseq [word ["Theaterabonnementhouderskortingsregeling" "abc😀defghij"]
                :let [lines (typeset/words->lines (typeset/runs->words [{:text word}]) 12.0 false 30.0)]]
          (is (< 1 (count lines)))
          (is (= word (apply str (map line-text lines)))))))))
