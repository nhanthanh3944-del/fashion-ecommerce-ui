<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt"  prefix="fmt" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>
<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Fashop – Fashion E-commerce</title>
  <link rel="stylesheet" href="<c:url value='/assets/css/styles.css'/>?v=sort-only">
</head>
<body>
<fmt:setLocale value="vi_VN"/>

  <%@ include file="_layout/header.jspf" %>

  <section class="hero">
    <div class="container hero-inner">
      <div class="hero-text">
        <h1>New Season Arrivals</h1>
        <p>Phong cách tối giản, chất liệu mát – sẵn sàng cho mọi cuộc hẹn.</p>
        <div class="hero-actions">
          <a class="btn primary" href="#products">Mua ngay</a>
          <a class="btn ghost" href="<c:url value='/lookbook'/>">Xem giới thiệu</a>
        </div>
      </div>
      <div class="hero-media">
        <img src="<c:url value='/assets/img/banner.jpg'/>" alt="Banner">
      </div>
    </div>
  </section>

  <main class="container content">
    <!-- Bộ lọc: chỉ còn Sắp xếp -->
    <aside class="filters">
      <h3>Bộ lọc</h3>
      <form method="get" action="${pageContext.request.contextPath}/home" id="filterForm">
        <div class="filter-block">
          <div class="label">Sắp xếp</div>
          <select name="sort" onchange="this.form.submit()">
            <option value="">Mặc định</option>
            <option value="price-asc"  ${param.sort == 'price-asc' ? 'selected' : ''}>Giá tăng dần</option>
            <option value="price-desc" ${param.sort == 'price-desc' ? 'selected' : ''}>Giá giảm dần</option>
            <option value="newest"     ${param.sort == 'newest' ? 'selected' : ''}>Hàng mới</option>
          </select>
        </div>
      </form>
    </aside>

    <!-- Chỉ hiện ở trang chủ “thuần” -->
    <c:if test="${showNewSection}">
      <section id="new-products" class="section-block">
        <h2 class="section-title">Sản phẩm mới</h2>
        <c:choose>
          <c:when test="${empty newProducts}">
            <div>Chưa có dữ liệu sản phẩm mới.</div>
          </c:when>
          <c:otherwise>
            <div class="grid-products">
              <c:forEach items="${newProducts}" var="p">
                <div class="card">
                  <div class="thumb">
                    <img src="${pageContext.request.contextPath}${p.imageUrl}"
                         alt="${p.name}"
                         onerror="this.onerror=null;this.src='${pageContext.request.contextPath}/assets/img/placeholder.jpg';">
                    <c:if test="${p.newArrival}">
                      <span class="badge">NEW</span>
                    </c:if>
                  </div>
                  <div class="info">
                    <div class="brand">${p.brand}</div>
                    <div class="name">${p.name}</div>
                    <div class="price">
                      <span class="current"><fmt:formatNumber value="${p.price}" type="number"/></span>
                      <c:if test="${p.oldPrice > 0}">
                        <span class="old"><fmt:formatNumber value="${p.oldPrice}" type="number"/></span>
                      </c:if>
                    </div>
                  </div>
                  <form class="add-to-cart" method="post" action="${pageContext.request.contextPath}/cart/add">
                    <input type="hidden" name="id" value="${p.id}">
                    <input type="hidden" name="qty" value="1">
                    <button class="btn">Thêm vào giỏ</button>
                  </form>
                </div>
              </c:forEach>
            </div>
          </c:otherwise>
        </c:choose>
      </section>
    </c:if>

    <!-- Lưới chính (áp dụng sắp xếp từ CSDL) -->
    <section id="products" class="section-block">
      <div class="grid-products">
        <c:forEach items="${products}" var="p">
          <div class="card">
            <div class="thumb">
              <img src="${pageContext.request.contextPath}${p.imageUrl}"
                   alt="${p.name}"
                   onerror="this.onerror=null;this.src='${pageContext.request.contextPath}/assets/img/placeholder.jpg';">
              <c:if test="${p.newArrival}">
                <span class="badge">NEW</span>
              </c:if>
            </div>
            <div class="info">
              <div class="brand">${p.brand}</div>
              <div class="name">${p.name}</div>
              <div class="price">
                <span class="current"><fmt:formatNumber value="${p.price}" type="number"/></span>
                <c:if test="${p.oldPrice > 0}">
                  <span class="old"><fmt:formatNumber value="${p.oldPrice}" type="number"/></span>
                </c:if>
              </div>
            </div>
            <form class="add-to-cart" method="post" action="${pageContext.request.contextPath}/cart/add">
              <input type="hidden" name="id" value="${p.id}">
              <input type="hidden" name="qty" value="1">
              <button class="btn">Thêm vào giỏ</button>
            </form>
          </div>
        </c:forEach>
      </div>
    </section>
  </main>

  <%@ include file="_layout/footer.jspf" %>
  <%@ include file="_components/cart-shell.jspf" %>

  <script>window.APP_CTX='${pageContext.request.contextPath}';</script>
  <script src="${pageContext.request.contextPath}/assets/js/cart.js"></script>
</body>
</html>
