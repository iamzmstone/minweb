(ns view.admin-test
  (:require
   [clojure.string :as str]
   [clojure.test :refer [deftest is testing]]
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
