<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt"  prefix="fmt" %>
<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Giỏ hàng</title>
  <!-- DÙNG c:url để đảm bảo đúng context path -->
  <link rel="stylesheet" href="<c:url value='/assets/css/styles.css'/>">
</head>
<body>
  <%@ include file="_layout/header.jspf" %>
  <!-- Đặt trước khi dùng fmt:formatNumber -->
  <fmt:setLocale value="vi_VN"/>

  <section class="container cart">
    <h1>Giỏ hàng</h1>

    <c:choose>
      <c:when test="${empty items}">
        <p>Giỏ hàng của bạn đang trống.</p>
        <p><a class="btn" href="${pageContext.request.contextPath}/home">Tiếp tục mua sắm</a></p>
      </c:when>

      <c:otherwise>
        <form method="post" action="${pageContext.request.contextPath}/cart/update">
          <table class="cart-table">
            <thead>
              <tr>
                <th style="width:72px"></th>
                <th>Sản phẩm</th>
                <th>Đơn giá</th>
                <th>Số lượng</th>
                <th>Thành tiền</th>
                <th></th>
              </tr>
            </thead>
            <tbody>
              <c:forEach items="${items}" var="it">
                <tr>
                  <td>
                    <img class="thumb-sm"
                         src="${pageContext.request.contextPath}${it.product.imageUrl}"
                         alt="${it.product.name}">
                  </td>
                  <td>
                    <div class="name">${it.product.name}</div>
                    <div class="brand">${it.product.brand}</div>
                    <input type="hidden" name="id" value="${it.product.id}">
                  </td>
                  <td><strong><fmt:formatNumber value="${it.product.price}" type="currency" currencySymbol="₫"/></strong></td>
                  <td><input class="qty" type="number" name="qty" value="${it.quantity}" min="1"></td>
                  <td><strong><fmt:formatNumber value="${it.lineTotal}" type="currency" currencySymbol="₫"/></strong></td>
                  <td><a class="link danger" href="${pageContext.request.contextPath}/cart/remove?id=${it.product.id}">Xóa</a></td>
                </tr>
              </c:forEach>
            </tbody>
          </table>

		<div class="cart-actions">
		  <a class="btn" href="${pageContext.request.contextPath}/home">← Tiếp tục mua sắm</a>
	  <div class="spacer"></div>
	  <div class="total">Tạm tính:
	    <strong><fmt:formatNumber value="${subtotal}" type="currency" currencySymbol="₫"/></strong>
	  </div>

		  <form method="post" action="${pageContext.request.contextPath}/cart/update" style="display:inline">
		    <button class="btn" type="submit">Cập nhật giỏ</button>
		  </form>

 		 <form method="post" action="${pageContext.request.contextPath}/checkout" style="display:inline">
 		   <button class="btn primary" type="submit"
            <c:if test="${empty items}">disabled</c:if>>Thanh toán</button>
		  </form>
		</div>
        </form>
      </c:otherwise>
    </c:choose>
  </section>

  <%@ include file="_layout/footer.jspf" %>
</body>
</html>
