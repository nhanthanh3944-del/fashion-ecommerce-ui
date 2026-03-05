// assets/js/app.js (ES5)
(function () {
  var ctx = window.APP_CTX || '';

  document.addEventListener('DOMContentLoaded', function () {
    var forms = document.querySelectorAll('form.add-to-cart, form[action$="/cart/add"]');

    // NodeList -> forEach ES5
    Array.prototype.forEach.call(forms, function (f) {
      f.addEventListener('submit', function (e) {
        e.preventDefault();

        var body = new URLSearchParams(new FormData(f));

        fetch(ctx + '/cart/add', {
          method: 'POST',
          headers: { 'X-Requested-With': 'XMLHttpRequest' },
          body: body
        })
          .then(function (res) {
            if (res.status === 401) {
              // chưa đăng nhập -> chuyển tới /auth và quay lại
              var next = encodeURIComponent(location.pathname + location.search + location.hash);
              location.href = ctx + '/auth?tab=login&next=' + next;
              return;
            }

            // đã đăng nhập -> mở drawer nếu có, không thì tới /cart
            if (window.CartDrawer && typeof window.CartDrawer.open === 'function') {
              window.CartDrawer.open();
            } else {
              location.href = ctx + '/cart';
            }
          })
          .catch(function (err) {
            console.error('add-to-cart failed', err);
            location.href = ctx + '/auth?tab=login';
          });
      });
    });
  });
})();
