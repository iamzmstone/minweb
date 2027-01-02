// minweb.js - shared page behaviour.
//
// The CSP uses a nonce, so inline event handlers (onchange="...") are ignored
// by the browser. Page behaviour that needs a file input lives here.

(function () {
  "use strict";

  // Read the selected file as base64 and put it into the target field.
  function base64Upload(input) {
    var file = input.files && input.files[0];
    if (!file) {
      return;
    }
    var target = document.getElementById(input.getAttribute("data-base64-target"));
    if (!target) {
      return;
    }
    var reader = new FileReader();
    reader.onload = function (event) {
      target.value = event.target.result;
    };
    reader.readAsDataURL(file);
  }

  document.addEventListener("change", function (event) {
    var input = event.target;
    if (input && input.matches &&
        input.matches("input[type=file][data-base64-target]")) {
      base64Upload(input);
    }
  });
})();
