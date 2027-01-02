(ns view.layout-test
  (:require
   [clojure.string :as str]
   [clojure.test :refer [deftest is testing]]
   [hiccup2.core :as h]
   [minweb.view.layout :as l]))

(deftest modal-test
  (testing "renders modal structure"
    (let [result (l/modal :id "test"
                          :title "Title"
                          :content "Content"
                          :actions "Actions")]
      (is (vector? result)))))

(deftest change-page-size-test
  (testing "an Htmx request gets a redirect header and stores the size"
    (let [resp (l/change-page-size {:params {"page-size" "40"}
                                    :headers {"referer" "/admin"
                                              "hx-request" "true"}
                                    :session {}})]
      (is (= 200 (:status resp)))
      (is (= "/admin" (get-in resp [:headers "HX-Redirect"])))
      (is (= 40 (get-in resp [:session :page-size])))))
  (testing "a plain form post jumps back to the referer"
    (let [resp (l/change-page-size {:params {"page-size" "60"}
                                    :headers {"referer" "/admin"}
                                    :session {}})]
      (is (= 302 (:status resp)))
      (is (= "/admin" (get-in resp [:headers "Location"])))
      (is (= 60 (get-in resp [:session :page-size])))))
  (testing "the header lookup ignores the case"
    (let [resp (l/change-page-size {:params {"page-size" "80"}
                                    :headers {"Referer" "/admin"}
                                    :session {}})]
      (is (= "/admin" (get-in resp [:headers "Location"])))))
  (testing "a size that is not a number keeps the session as it is"
    (let [resp (l/change-page-size {:params {"page-size" "abc"}
                                    :headers {}
                                    :session {:page-size 20}})]
      (is (= 20 (get-in resp [:session :page-size]))))))

(deftest paginator-test
  (testing "the page size selector submits with Htmx, not an inline handler"
    (let [html (str (h/html (l/paginator {} 1 3 "/admin")))]
      (is (str/includes? html "hx-post"))
      (is (str/includes? html "change-page-size"))
      (is (str/includes? html "hx-trigger"))
      (is (not (str/includes? html "onchange")))))
  (testing "the selected size is the one from the session"
    (let [html (str (h/html (l/paginator {:session {:page-size 60}} 1 3 "/admin")))]
      (is (str/includes? html "selected"))))
  (testing "the links keep the query parameters of the request"
    (let [html (str (h/html (l/paginator {:query-params {"q" "abc" "x" "1"}}
                                         1 3 "/admin")))]
      (is (str/includes? html "q=abc"))
      (is (str/includes? html "x=1"))
      (is (str/includes? html "page=2"))))
  (testing "the links encode the query parameters"
    (let [html (str (h/html (l/paginator {:query-params {"q" "a b"}}
                                         1 3 "/admin")))]
      (is (str/includes? html "q=a+b"))
      (is (not (str/includes? html "q=a b")))))
  (testing "the links work without parsed query parameters"
    (let [html (str (h/html (l/paginator {:query-string "q=abc&x=1"}
                                         1 3 "/admin")))]
      (is (str/includes? html "q=abc"))
      (is (str/includes? html "x=1"))))
  (testing "the previous link appears on the second page"
    (let [html (str (h/html (l/paginator {:query-params {"q" "abc"}}
                                         2 3 "/admin")))]
      (is (str/includes? html "page=1"))
      (is (str/includes? html "page=3")))))
