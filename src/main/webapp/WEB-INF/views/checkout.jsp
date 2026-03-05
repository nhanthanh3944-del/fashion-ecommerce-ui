<%@page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@taglib prefix="c"   uri="http://java.sun.com/jsp/jstl/core" %>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"  %>
<fmt:setLocale value="vi_VN"/>

<%@ include file="_layout/header.jspf" %>

<!-- CSS riêng cho trang checkout (đặt sau header để ưu tiên cao) -->
<style>
  /* bố cục 2 cột: trái 1 phần, phải 3 phần */
  main.checkout-page .grid.grid-2{
    display: grid;
    grid-template-columns: 1fr 3fr !important;
    gap: 24px;
    align-items: start;
  }
  /* container rộng hơn */
  .container{ max-width: 1360px !important; }
  /* form trái đừng quá hẹp */
  main.checkout-page section.card{ min-width: 420px; max-width: 560px; }
  /* bảng bên phải full phần còn lại */
  main.checkout-page aside.card{ width: 100%; }
  @media (max-width: 900px){
    main.checkout-page .grid.grid-2{ grid-template-columns: 1fr !important; }
  }
</style>

<main class="container py-32 checkout-page">
  <h1 class="page-title">Thanh toán</h1>

  <!-- Thông báo lỗi -->
  <c:if test="${not empty error}">
    <div class="alert" style="margin-bottom:16px">${error}</div>
  </c:if>

  <!-- layout 2 cột (trái: form / phải: tóm tắt) -->
  <div class="grid grid-2 gap-24">
    <!-- Cột trái: Form thông tin người nhận & thanh toán -->
    <section class="card p-24">
      <h2 class="section-title">Thông tin giao hàng</h2>
      <form action="${pageContext.request.contextPath}/checkout" method="post" accept-charset="UTF-8" id="checkoutForm">
        <label>Họ tên <span class="req">*</span></label>
        <input type="text" name="fullName" required placeholder="Nguyễn Văn A">

        <label>Số điện thoại <span class="req">*</span></label>
        <input type="text" name="phone" required placeholder="09xx xxx xxx">

        <label>Email <span class="req">*</span></label>
        <input type="email" name="email" required placeholder="you@example.com">

        <label>Địa chỉ <span class="req">*</span></label>
        <textarea name="address" required placeholder="Số nhà, đường, phường/xã, quận/huyện, tỉnh/thành"></textarea>

        <label>Phương thức thanh toán</label>
        <select name="paymentMethod">
          <option value="COD">Thanh toán khi nhận hàng (COD)</option>
          <option value="VNPAY">VNPAY</option>
          <option value="MOMO">MOMO</option>
        </select>
      </form>
    </section>

    <!-- Cột phải: Tóm tắt đơn hàng -->
    <aside class="card p-24">
      <h2 class="section-title">Đơn hàng của bạn</h2>

      <c:choose>
        <c:when test="${not empty items}">
          <table class="cart-table">
            <thead>
              <tr>
                <th>Sản phẩm</th>
                <th class="right">Đơn giá</th>
                <th class="right">SL</th>
                <th class="right">Thành tiền</th>
              </tr>
            </thead>
            <tbody>
              <c:forEach var="it" items="${items}">
                <tr>
                  <td><c:out value="${it.product.name}"/></td>
                  <!-- Đổi sang định dạng tiền tệ VND -->
                  <td class="right">
                    <fmt:formatNumber value="${it.unitPrice}" type="currency" maxFractionDigits="0"/>
                  </td>
                  <td class="right"><c:out value="${it.quantity}"/></td>
                  <td class="right">
                    <fmt:formatNumber value="${it.lineTotal}" type="currency" maxFractionDigits="0"/>
                  </td>
                </tr>
              </c:forEach>
            </tbody>
          </table>

          <div class="summary mt-16">
            <div class="row">
              <span>Tạm tính</span>
              <strong>
                <fmt:formatNumber value="${total}" type="currency" maxFractionDigits="0"/>
              </strong>
            </div>
            <div class="row">
              <span>Phí vận chuyển</span>
              <strong>Miễn phí</strong>
            </div>
            <hr/>
            <div class="row total">
              <span>Tổng cộng</span>
              <strong class="money">
                <fmt:formatNumber value="${total}" type="currency" maxFractionDigits="0"/>
              </strong>
            </div>
          </div>

          <button form="checkoutForm" type="submit" class="btn primary w-100 mt-16">Xác nhận thanh toán</button>
          <div class="mt-12">
            <a href="${pageContext.request.contextPath}/cart" class="btn ghost w-100">Quay lại giỏ hàng</a>
          </div>
        </c:when>
        <c:otherwise>
          <p>Giỏ hàng trống. <a href="${pageContext.request.contextPath}/home">Tiếp tục mua sắm</a></p>
        </c:otherwise>
      </c:choose>
    </aside>
  </div>
</main>

<%@ include file="_layout/footer.jspf" %>
