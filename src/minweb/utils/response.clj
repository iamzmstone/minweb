(ns minweb.utils.response
  (:require
   [clojure.string :as str]
   [ring.util.codec :as codec]))

(defn redirect
  "Creates redirection response for a given url"
  [path]
  {:status 303
   :headers {"Location" path}})

(defn flash-msg
  "Adds a flash message to the current session"
  [res severity msg]
  (assoc res :flash
         {:message {:severity severity
                    :message msg}}))

(defn url-encode
  "URL encode one query string component."
  [s]
  (java.net.URLEncoder/encode (str s) "UTF-8"))

(defn query-params->url
  "Query parameters as a URL query string. Keys and values are URL encoded."
  [params]
  (str/join "&"
            (map (fn [[k v]]
                   (str (url-encode k) "=" (url-encode v)))
                 params)))

(defn request-query-params
  "Query parameters of `req`. Uses the parsed parameters when the request has
   them, otherwise parses the raw query string, so links keep every parameter
   the page was opened with."
  [req]
  (or (not-empty (:query-params req))
      (when-let [qs (:query-string req)]
        (let [parsed (codec/form-decode-map qs "UTF-8")]
          (if (map? parsed) parsed {})))
      {}))
