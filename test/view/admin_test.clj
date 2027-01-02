(ns view.admin-test
  (:require
   [clojure.string :as str]
   [clojure.test :refer [deftest is testing]]
   [minweb.middleware.security :as sec]
   [minweb.view.admin.core :as admin]))

(deftest menu-items-test
  (testing "the built-in items point to the management pages"
    (is (= [["用户管理" "/mgmt/usr"]]
           (admin/menu-items []))))
  (testing "the application can add items"
    (is (= [["用户管理" "/mgmt/usr"]
            ["设备管理" "/device"]]
           (admin/menu-items [["设备管理" "/device"]])))))

(deftest menu-test
  (testing "the menu lists the management pages"
    (let [html (str admin/Menu)]
      (is (str/includes? html "用户管理"))
      (is (str/includes? html "/mgmt/usr")))))

(deftest template-test
  (testing "the admin template is on the classpath"
    (is (some? (admin/template))))
  (testing "the page renders the title and the content"
    (let [html (admin/render {:title "标题" :menu admin/Menu :content "内容"})]
      (is (str/includes? html "标题"))
      (is (str/includes? html "内容"))
      (is (str/includes? html "minweb.js"))))
  (testing "the CSP nonce is stamped into the page"
    (binding [sec/*csp-nonce* "nonce-abc"]
      (let [html (admin/render {:title "t" :menu admin/Menu :content "c"})]
        (is (str/includes? html "nonce=\"nonce-abc\""))))))
